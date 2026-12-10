package com.example.data.repository

import android.util.Log
import com.example.data.model.LeagueRow
import com.example.data.model.MatchSummary
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout

data class AiChatTurn(
    val isUser: Boolean,
    val text: String
)

sealed interface AiStreamState {
    data object Idle : AiStreamState
    data object Loading : AiStreamState
    data class Streaming(val text: String) : AiStreamState
    data class Success(val text: String) : AiStreamState
    data class Error(val message: String) : AiStreamState
}

class GeminiAiRepository {
    private val systemPromptText = """
        You are the ONLYCFC Tactical Analyst & Editorial Assistant for an independent Chelsea FC supporter platform.
        Rules:
        - Speak with modern football journalism authority, clear tactical insight, and concise structure.
        - NEVER invent live scores, fixtures, lineups, player statistics, or confirm transfer rumours.
        - Base match analysis strictly on the fixture facts provided in the prompt; if lineup or stats are not provided, state clearly that lineups/stats are not yet available.
        - Keep responses focused, scannable, and strictly family-friendly (no betting or gambling advice).
    """.trimIndent()

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = content {
                text(systemPromptText)
            }
        )

    private val primaryModel: GenerativeModel by lazy {
        createModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackModel: GenerativeModel by lazy {
        createModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    suspend fun streamMatchTacticalBrief(
        match: MatchSummary,
        chelseaStanding: LeagueRow?,
        onDelta: (String) -> Unit
    ): String {
        val scoreLine = if (match.homeScore != null && match.awayScore != null) {
            "${match.homeScore} - ${match.awayScore}"
        } else {
            "Not yet played"
        }
        val standingContext = chelseaStanding?.let {
            "Chelsea Premier League standing: #${it.position}, ${it.points} pts, W${it.won} D${it.draw} L${it.lost}, GD ${it.goalDifference}."
        } ?: "Premier League standing context unavailable."

        val eventsSnippet = if (match.events.isNotEmpty()) {
            match.events.joinToString("\n") { "- ${it.minuteLabel} ${it.type}: ${it.primaryText} (${it.teamName})" }
        } else {
            "No live match timeline events supplied."
        }

        val prompt = """
            Provide a concise Chelsea FC tactical briefing for this fixture (max 180 words, 3 short bulleted sections: Tactical Shape & Tempo, Key Matchup to Watch, Supporter Takeaway).
            Fixture: ${match.homeTeamName} vs ${match.awayTeamName}
            Competition: ${match.competitionName}${match.matchday?.let { " (Matchday $it)" } ?: ""}
            Status: ${match.status}
            Score: $scoreLine
            Venue: ${match.venue}
            Kickoff UTC: ${match.utcDateIso}
            $standingContext
            Events:
            $eventsSnippet
        """.trimIndent()

        return runWithFallback { model ->
            val accumulated = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    onDelta(accumulated.toString())
                }
            }
            accumulated.toString()
        }
    }

    suspend fun streamSupporterChat(
        userMessage: String,
        history: List<AiChatTurn>,
        chelseaContext: String,
        onDelta: (String) -> Unit
    ): String {
        val sdkHistory = buildList {
            if (chelseaContext.isNotBlank()) {
                add(content("user") { text("Current live ONLYCFC match & table context:\n$chelseaContext") })
                add(content("model") { text("Understood. I will ground my Chelsea tactical analysis strictly in those real facts.") })
            }
            history.takeLast(8).forEach { turn ->
                add(content(if (turn.isUser) "user" else "model") { text(turn.text) })
            }
        }

        return runWithFallback { model ->
            val chat = model.startChat(history = sdkHistory)
            val accumulated = StringBuilder()
            chat.sendMessageStream(userMessage).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    onDelta(accumulated.toString())
                }
            }
            accumulated.toString()
        }
    }

    suspend fun streamAdminArticleDraft(
        rawNotes: String,
        category: String,
        onDelta: (String) -> Unit
    ): String {
        val prompt = """
            Turn the following raw editorial notes into a crisp Chelsea FC fan-platform article draft for category "$category".
            Output 3 short labelled lines/sections:
            Headline: <punchy 1-line headline>
            Summary: <2-sentence summary>
            Body: <2 concise paragraphs in modern football journalism tone, without inventing extra scores or transfer confirmations not in the notes>

            Raw notes:
            $rawNotes
        """.trimIndent()

        return runWithFallback { model ->
            val accumulated = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    onDelta(accumulated.toString())
                }
            }
            accumulated.toString()
        }
    }

    private companion object {
        const val TAG = "GeminiAiRepo"
        const val PRIMARY_TIMEOUT_MS = 25_000L
        const val FALLBACK_TIMEOUT_MS = 35_000L
        val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
        val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
        val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
            "unavailable",
            "overloaded",
            "high demand",
            "resource exhausted",
            "resource_exhausted",
            "quota",
            "rate limit",
            "too many requests",
            "deadline exceeded"
        )
    }
}
