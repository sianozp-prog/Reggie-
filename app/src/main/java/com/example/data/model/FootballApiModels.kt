package com.example.data.model

import com.squareup.moshi.JsonClass

// Football-Data.org v4 DTOs

@JsonClass(generateAdapter = true)
data class TeamResponseDto(
    val id: Int = 61,
    val name: String = "Chelsea FC",
    val shortName: String? = "Chelsea",
    val tla: String? = "CHE",
    val crest: String? = null,
    val venue: String? = null,
    val coach: CoachDto? = null,
    val squad: List<SquadMemberDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class CoachDto(
    val id: Int? = null,
    val name: String? = null,
    val nationality: String? = null
)

@JsonClass(generateAdapter = true)
data class SquadMemberDto(
    val id: Int = 0,
    val name: String = "",
    val position: String? = null,
    val dateOfBirth: String? = null,
    val nationality: String? = null,
    val shirtNumber: Int? = null
)

@JsonClass(generateAdapter = true)
data class MatchesResponseDto(
    val matches: List<MatchDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class MatchDto(
    val id: Int = 0,
    val utcDate: String = "",
    val status: String = "SCHEDULED",
    val minute: Int? = null,
    val matchday: Int? = null,
    val stage: String? = null,
    val venue: String? = null,
    val competition: CompetitionDto? = null,
    val homeTeam: MatchTeamDto = MatchTeamDto(),
    val awayTeam: MatchTeamDto = MatchTeamDto(),
    val score: ScoreDto? = null,
    val goals: List<MatchGoalDto>? = null,
    val bookings: List<MatchBookingDto>? = null,
    val substitutions: List<MatchSubDto>? = null
)

@JsonClass(generateAdapter = true)
data class CompetitionDto(
    val id: Int? = null,
    val name: String? = null,
    val code: String? = null,
    val emblem: String? = null
)

@JsonClass(generateAdapter = true)
data class MatchTeamDto(
    val id: Int? = null,
    val name: String? = null,
    val shortName: String? = null,
    val tla: String? = null,
    val crest: String? = null,
    val formation: String? = null,
    val coach: CoachDto? = null,
    val lineup: List<LineupPlayerDto>? = null,
    val bench: List<LineupPlayerDto>? = null,
    val statistics: MatchStatisticsDto? = null
)

@JsonClass(generateAdapter = true)
data class LineupPlayerDto(
    val id: Int? = null,
    val name: String? = null,
    val position: String? = null,
    val shirtNumber: Int? = null
)

@JsonClass(generateAdapter = true)
data class MatchStatisticsDto(
    val corner_kicks: Int? = null,
    val free_kicks: Int? = null,
    val goal_kicks: Int? = null,
    val offsides: Int? = null,
    val fouls: Int? = null,
    val yellow_cards: Int? = null,
    val red_cards: Int? = null,
    val shots_on_goal: Int? = null,
    val total_shots: Int? = null,
    val ball_possession: Int? = null,
    val saves: Int? = null,
    val expected_goals: Double? = null,
    val pass_accuracy: Int? = null,
    val tackles: Int? = null,
    val big_chances: Int? = null
)

@JsonClass(generateAdapter = true)
data class ScoreDto(
    val winner: String? = null,
    val duration: String? = null,
    val fullTime: ScorePairDto? = null,
    val halfTime: ScorePairDto? = null
)

@JsonClass(generateAdapter = true)
data class ScorePairDto(
    val home: Int? = null,
    val away: Int? = null
)

@JsonClass(generateAdapter = true)
data class MatchGoalDto(
    val minute: Int? = null,
    val injuryTime: Int? = null,
    val type: String? = null,
    val team: SimpleRefDto? = null,
    val scorer: SimpleRefDto? = null,
    val assist: SimpleRefDto? = null
)

@JsonClass(generateAdapter = true)
data class MatchBookingDto(
    val minute: Int? = null,
    val team: SimpleRefDto? = null,
    val player: SimpleRefDto? = null,
    val card: String? = null
)

@JsonClass(generateAdapter = true)
data class MatchSubDto(
    val minute: Int? = null,
    val team: SimpleRefDto? = null,
    val playerOut: SimpleRefDto? = null,
    val playerIn: SimpleRefDto? = null
)

@JsonClass(generateAdapter = true)
data class SimpleRefDto(
    val id: Int? = null,
    val name: String? = null
)

@JsonClass(generateAdapter = true)
data class StandingsResponseDto(
    val competition: CompetitionDto? = null,
    val season: SeasonDto? = null,
    val standings: List<StandingBlockDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class SeasonDto(
    val id: Int? = null,
    val startDate: String? = null,
    val endDate: String? = null,
    val currentMatchday: Int? = null
)

@JsonClass(generateAdapter = true)
data class StandingBlockDto(
    val stage: String? = null,
    val type: String = "TOTAL",
    val table: List<StandingRowDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class StandingRowDto(
    val position: Int = 0,
    val team: MatchTeamDto = MatchTeamDto(),
    val playedGames: Int = 0,
    val form: String? = null,
    val won: Int = 0,
    val draw: Int = 0,
    val lost: Int = 0,
    val points: Int = 0,
    val goalsFor: Int = 0,
    val goalsAgainst: Int = 0,
    val goalDifference: Int = 0
)

// Unified Domain Models (API + Admin Overrides)

sealed interface DataFeedState<out T> {
    data object Loading : DataFeedState<Nothing>
    data class Ready<T>(
        val data: T,
        val fromAdminOverride: Boolean = false,
        val notice: String? = null
    ) : DataFeedState<T>
    data class Unavailable(
        val reason: String,
        val isApiKeyMissing: Boolean = false
    ) : DataFeedState<Nothing>
}

enum class SquadPositionGroup(val label: String) {
    ALL("All"),
    GOALKEEPER("Goalkeepers"),
    DEFENDER("Defenders"),
    MIDFIELDER("Midfielders"),
    FORWARD("Forwards")
}

enum class SupportedCompetition(
    val code: String,
    val displayName: String,
    val isLeagueTable: Boolean
) {
    PL("PL", "Premier League", true),
    CL("CL", "Champions League", true),
    FAC("FAC", "FA Cup", false),
    ELC("ELC", "Carabao Cup", false)
}

@JsonClass(generateAdapter = true)
data class MatchTimelineEvent(
    val minuteLabel: String,
    val teamName: String,
    val type: String, // GOAL, PENALTY, OWN GOAL, YELLOW, RED, SUB
    val primaryText: String,
    val secondaryText: String? = null
)

@JsonClass(generateAdapter = true)
data class MatchStatRow(
    val label: String,
    val homeValue: String,
    val awayValue: String
)

@JsonClass(generateAdapter = true)
data class MatchSummary(
    val id: String,
    val homeTeamId: Int,
    val awayTeamId: Int,
    val homeTeamName: String,
    val awayTeamName: String,
    val homeTla: String,
    val awayTla: String,
    val homeCrestUrl: String?,
    val awayCrestUrl: String?,
    val competitionName: String,
    val matchday: Int?,
    val utcDateIso: String,
    val status: String,
    val liveMinute: Int?,
    val homeScore: Int?,
    val awayScore: Int?,
    val venue: String,
    val formationHome: String?,
    val formationAway: String?,
    val homeLineup: List<LineupPlayerDto>,
    val awayLineup: List<LineupPlayerDto>,
    val homeBench: List<LineupPlayerDto>,
    val awayBench: List<LineupPlayerDto>,
    val events: List<MatchTimelineEvent>,
    val stats: List<MatchStatRow>,
    val overrideNote: String? = null,
    val isOverride: Boolean = false,
    val photoUrl: String? = null,
    val competitionCode: String? = null
) {
    val isLive: Boolean
        get() = status in setOf("IN_PLAY", "PAUSED", "EXTRA_TIME", "PENALTY_SHOOTOUT", "LIVE")

    val isFinished: Boolean
        get() = status in setOf("FINISHED", "AWARDED")

    val isUpcoming: Boolean
        get() = status in setOf("SCHEDULED", "TIMED", "POSTPONED", "SUSPENDED")

    fun matchesCompetitionCode(code: String): Boolean {
        if (code == "ALL") return true
        if (!competitionCode.isNullOrBlank()) {
            return competitionCode.equals(code, ignoreCase = true)
        }
        val lower = competitionName.lowercase()
        return when (code) {
            "PL" -> "premier" in lower
            "CL" -> "champions" in lower || "uefa" in lower
            "FAC" -> "fa cup" in lower
            "ELC" -> "carabao" in lower || "efl" in lower || "league cup" in lower
            else -> true
        }
    }
}

@JsonClass(generateAdapter = true)
data class PlayerCompetitionSplit(
    val competition: String,
    val appearances: Int,
    val goals: Int,
    val assists: Int,
    val minutes: Int,
    val rating: Double? = null
)

@JsonClass(generateAdapter = true)
data class PlayerRecentRatingPoint(
    val opponentLabel: String,
    val rating: Double,
    val minutes: Int? = null
)

@JsonClass(generateAdapter = true)
data class SquadPlayer(
    val id: String,
    val name: String,
    val shirtNumber: Int?,
    val position: String,
    val positionGroup: SquadPositionGroup,
    val nationality: String,
    val age: Int?,
    val dateOfBirth: String?,
    val appearances: Int?,
    val goals: Int?,
    val assists: Int?,
    val cleanSheets: Int?,
    val minutesPlayed: Int?,
    val averageRating: Double?,
    val bio: String?,
    val photoUrl: String?,
    val isDemoOrOverrideStats: Boolean = false,
    val heightCm: Int? = null,
    val preferredFoot: String? = null,
    val contractUntil: String? = null,
    val starts: Int? = null,
    val expectedGoals: Double? = null,
    val expectedAssists: Double? = null,
    val shots: Int? = null,
    val shotsOnTarget: Int? = null,
    val chancesCreated: Int? = null,
    val keyPasses: Int? = null,
    val passAccuracy: Int? = null,
    val successfulDribbles: Int? = null,
    val tackles: Int? = null,
    val interceptions: Int? = null,
    val clearances: Int? = null,
    val duelsWon: Int? = null,
    val yellowCards: Int? = null,
    val redCards: Int? = null,
    val careerAppearances: Int? = null,
    val careerGoals: Int? = null,
    val careerAssists: Int? = null,
    val competitionBreakdown: List<PlayerCompetitionSplit> = emptyList(),
    val recentPerformances: List<PlayerRecentRatingPoint> = emptyList()
)

@JsonClass(generateAdapter = true)
data class LeagueRow(
    val position: Int,
    val teamId: Int,
    val teamName: String,
    val shortName: String,
    val tla: String,
    val crestUrl: String?,
    val played: Int,
    val won: Int,
    val draw: Int,
    val lost: Int,
    val goalsFor: Int,
    val goalsAgainst: Int,
    val goalDifference: Int,
    val points: Int,
    val form: String?
) {
    val isChelsea: Boolean
        get() = teamId == 61 || tla.equals("CHE", ignoreCase = true) || teamName.contains("Chelsea", ignoreCase = true)
}
