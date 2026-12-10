package com.example.data.repository

import com.example.data.model.MatchSummary
import com.example.data.model.SquadPlayer
import com.example.data.remote.SportsDbEventDto
import com.example.data.remote.SportsMediaClient
import com.example.data.remote.TheSportsDbService
import com.example.data.remote.WikipediaSummaryService
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import java.text.Normalizer
import java.util.concurrent.ConcurrentHashMap

data class ChelseaMediaBundle(
    val playerPhotosByName: Map<String, String> = emptyMap(),
    val eventPhotos: List<SportsDbEventDto> = emptyList(),
    val galleryPhotos: List<String> = emptyList()
)

class SportsMediaRepository(
    private val sportsDb: TheSportsDbService = SportsMediaClient.sportsDbService,
    private val wiki: WikipediaSummaryService = SportsMediaClient.wikiService
) {
    private val playerPhotoCache = ConcurrentHashMap<String, String>()

    suspend fun fetchChelseaMediaBundle(): ChelseaMediaBundle = coroutineScope {
        val playersDeferred = async {
            runCatching { sportsDb.lookupAllPlayers() }.getOrNull()?.body()?.player.orEmpty()
        }
        val teamDeferred = async {
            runCatching { sportsDb.lookupTeam() }.getOrNull()?.body()?.teams.orEmpty().firstOrNull()
        }
        val lastEventsDeferred = async {
            runCatching { sportsDb.getLastEvents() }.getOrNull()?.body()?.results.orEmpty()
        }
        val nextEventsDeferred = async {
            runCatching { sportsDb.getNextEvents() }.getOrNull()?.body()?.events.orEmpty()
        }

        val players = playersDeferred.await()
        val team = teamDeferred.await()
        val events = (lastEventsDeferred.await() + nextEventsDeferred.await()).distinctBy {
            "${it.idEvent}_${it.dateEvent}"
        }

        val photoMap = mutableMapOf<String, String>()
        players.forEach { p ->
            val name = p.strPlayer?.trim().orEmpty()
            // Prefer close-up face/shoulders cutout or thumb headshot; avoid strRender/fanart full-body/action shots
            val bestPortrait = p.strCutout?.trim()?.takeIf { it.startsWith("http") }
                ?: p.strThumb?.trim()?.takeIf { it.startsWith("http") }
            if (name.isNotEmpty() && bestPortrait != null) {
                val key = normalizeName(name)
                photoMap[key] = bestPortrait
                playerPhotoCache[key] = bestPortrait
            }
        }

        val eventGallery = events.mapNotNull { ev ->
            ev.strThumb?.trim()?.takeIf { it.startsWith("http") }
                ?: ev.strBanner?.trim()?.takeIf { it.startsWith("http") }
                ?: ev.strPoster?.trim()?.takeIf { it.startsWith("http") }
                ?: ev.strFanart?.trim()?.takeIf { it.startsWith("http") }
        }
        val teamGallery = listOfNotNull(
            team?.strFanart1,
            team?.strFanart2,
            team?.strFanart3,
            team?.strFanart4,
            team?.strStadiumThumb,
            team?.strBanner
        ).map { it.trim() }.filter { it.startsWith("http") }

        ChelseaMediaBundle(
            playerPhotosByName = photoMap,
            eventPhotos = events,
            galleryPhotos = (eventGallery + teamGallery).distinct()
        )
    }

    suspend fun enrichSquadPhotos(
        players: List<SquadPlayer>,
        bundle: ChelseaMediaBundle
    ): List<SquadPlayer> = coroutineScope {
        val semaphore = Semaphore(4)
        players.map { player ->
            async {
                if (!player.photoUrl.isNullOrBlank()) {
                    return@async player
                }
                val norm = normalizeName(player.name)
                val fromBundle = findBestNameMatch(norm, bundle.playerPhotosByName)
                if (fromBundle != null) {
                    return@async player.copy(photoUrl = fromBundle)
                }
                playerPhotoCache[norm]?.let { cached ->
                    return@async player.copy(photoUrl = cached.takeIf { it != NO_PHOTO_SENTINEL })
                }
                val resolved = semaphore.withPermit {
                    resolveIndividualPlayerPortrait(player.name)
                }
                playerPhotoCache[norm] = resolved ?: NO_PHOTO_SENTINEL
                player.copy(photoUrl = resolved)
            }
        }.awaitAll()
    }

    fun enrichMatchPhotos(
        matches: List<MatchSummary>,
        bundle: ChelseaMediaBundle
    ): List<MatchSummary> {
        if (matches.isEmpty()) return matches
        return matches.mapIndexed { index, match ->
            if (!match.photoUrl.isNullOrBlank()) {
                match
            } else {
                val matchedEventPhoto = findMatchingEventPhoto(match, bundle.eventPhotos)
                val fallbackGallery = bundle.galleryPhotos
                    .takeIf { it.isNotEmpty() }
                    ?.let { list -> list[(kotlin.math.abs(match.id.hashCode()) + index) % list.size] }
                match.copy(photoUrl = matchedEventPhoto ?: fallbackGallery)
            }
        }
    }

    private suspend fun resolveIndividualPlayerPortrait(playerName: String): String? {
        try {
            val sdbResp = sportsDb.searchPlayers(playerName)
            if (sdbResp.isSuccessful) {
                val targetNorm = normalizeName(playerName)
                val candidates = sdbResp.body()?.player.orEmpty()
                val match = candidates.firstOrNull { dto ->
                    val dtoNorm = normalizeName(dto.strPlayer.orEmpty())
                    val teamMatches = dto.strTeam?.contains("Chelsea", ignoreCase = true) == true
                    val posFootball = !dto.strPosition.isNullOrBlank()
                    (dtoNorm == targetNorm || dtoNorm.contains(targetNorm) || targetNorm.contains(dtoNorm)) &&
                        (teamMatches || posFootball)
                }
                val sdbPortrait = match?.strCutout?.trim()?.takeIf { it.startsWith("http") }
                    ?: match?.strThumb?.trim()?.takeIf { it.startsWith("http") }
                if (sdbPortrait != null) return sdbPortrait
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // Fall through to Wikipedia REST summary
        }

        val wikiTitles = listOf(
            playerName.trim().replace(" ", "_"),
            "${playerName.trim().replace(" ", "_")}_(footballer)"
        )
        for (title in wikiTitles) {
            try {
                val wikiResp = wiki.getPageSummary(title)
                if (wikiResp.isSuccessful) {
                    val body = wikiResp.body()
                    val contextText = "${body?.description.orEmpty()} ${body?.extract.orEmpty()}".lowercase()
                    val isFootballer = "football" in contextText ||
                        "soccer" in contextText ||
                        "chelsea" in contextText ||
                        "goalkeeper" in contextText ||
                        "midfielder" in contextText ||
                        "defender" in contextText ||
                        "forward" in contextText ||
                        "winger" in contextText
                    if (isFootballer) {
                        val thumb = body?.thumbnail
                        val isPortraitOrientation = thumb?.height != null && thumb.width != null && thumb.height >= thumb.width * 0.85
                        val url = (thumb?.source?.takeIf { isPortraitOrientation || body?.originalimage == null }
                            ?: body?.originalimage?.source)
                            ?.trim()
                            ?.takeIf { it.startsWith("http") }
                        if (url != null) return url
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // Ignore and try next title
            }
        }
        return null
    }

    private fun findMatchingEventPhoto(
        match: MatchSummary,
        events: List<SportsDbEventDto>
    ): String? {
        if (events.isEmpty()) return null
        val matchDate = match.utcDateIso.take(10)
        val homeNorm = normalizeName(match.homeTeamName)
        val awayNorm = normalizeName(match.awayTeamName)

        val exact = events.firstOrNull { ev ->
            val evHome = normalizeName(ev.strHomeTeam.orEmpty())
            val evAway = normalizeName(ev.strAwayTeam.orEmpty())
            val sameDate = ev.dateEvent == matchDate
            val sameTeams = (teamsMatch(homeNorm, evHome) && teamsMatch(awayNorm, evAway)) ||
                (teamsMatch(homeNorm, evAway) && teamsMatch(awayNorm, evHome))
            sameDate && sameTeams
        } ?: events.firstOrNull { ev ->
            val evHome = normalizeName(ev.strHomeTeam.orEmpty())
            val evAway = normalizeName(ev.strAwayTeam.orEmpty())
            (teamsMatch(homeNorm, evHome) && teamsMatch(awayNorm, evAway))
        }

        return exact?.strThumb?.trim()?.takeIf { it.startsWith("http") }
            ?: exact?.strBanner?.trim()?.takeIf { it.startsWith("http") }
            ?: exact?.strPoster?.trim()?.takeIf { it.startsWith("http") }
            ?: exact?.strFanart?.trim()?.takeIf { it.startsWith("http") }
    }

    private fun teamsMatch(a: String, b: String): Boolean {
        if (a.isBlank() || b.isBlank()) return false
        val cleanA = a.replace("fc", "").replace("afc", "").trim()
        val cleanB = b.replace("fc", "").replace("afc", "").trim()
        return cleanA == cleanB || cleanA.contains(cleanB) || cleanB.contains(cleanA)
    }

    companion object {
        private const val NO_PHOTO_SENTINEL = "__NO_PHOTO__"

        fun normalizeName(input: String): String {
            val nfd = Normalizer.normalize(input.trim(), Normalizer.Form.NFD)
            return nfd
                .replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
                .lowercase()
                .replace(Regex("[^a-z0-9 ]"), " ")
                .replace(Regex("\\s+"), " ")
                .trim()
        }

        fun findBestNameMatch(
            normalizedTarget: String,
            photosByName: Map<String, String>
        ): String? {
            photosByName[normalizedTarget]?.let { return it }
            val targetParts = normalizedTarget.split(" ").filter { it.length > 1 }
            if (targetParts.isEmpty()) return null
            val lastName = targetParts.last()
            val firstInitial = targetParts.first().firstOrNull()
            return photosByName.entries.firstOrNull { (k, _) ->
                val parts = k.split(" ").filter { it.length > 1 }
                parts.isNotEmpty() &&
                    parts.last() == lastName &&
                    (firstInitial == null || parts.first().firstOrNull() == firstInitial)
            }?.value
        }
    }
}
