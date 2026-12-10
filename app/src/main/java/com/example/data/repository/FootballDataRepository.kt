package com.example.data.repository

import com.example.data.local.OnlyCfcPreferencesStore
import com.example.data.model.DataFeedState
import com.example.data.model.LeagueRow
import com.example.data.model.MatchDto
import com.example.data.model.MatchOverrideItem
import com.example.data.model.MatchStatRow
import com.example.data.model.MatchSummary
import com.example.data.model.MatchTimelineEvent
import com.example.data.model.PlayerStatOverrideItem
import com.example.data.model.SquadMemberDto
import com.example.data.model.SquadPositionGroup
import com.example.data.model.SquadPlayer
import com.example.data.model.StandingBlockDto
import com.example.data.remote.FootballDataClient
import com.example.data.remote.FootballDataOrgProvider
import com.example.data.remote.FootballDataProvider
import com.example.data.remote.FootballDataService
import com.example.data.remote.ProviderResult
import java.time.LocalDate
import java.time.Period
import java.time.format.DateTimeFormatter
import java.util.Locale

class FootballDataRepository(
    private val provider: FootballDataProvider = FootballDataOrgProvider(),
    private val cacheStore: OnlyCfcPreferencesStore? = null
) {
    constructor(
        service: FootballDataService,
        cacheStore: OnlyCfcPreferencesStore? = null
    ) : this(
        provider = FootballDataOrgProvider(service = service),
        cacheStore = cacheStore
    )

    suspend fun fetchMatches(overrides: List<MatchOverrideItem>): DataFeedState<List<MatchSummary>> {
        val overrideMap = overrides.associateBy { it.matchId }

        when (val result = provider.getMatches(limit = 50)) {
            is ProviderResult.NotConfigured -> {
                return if (overrides.isNotEmpty()) {
                    DataFeedState.Ready(
                        data = overrides.map { it.toMatchSummary() }.sortedByDescending { it.utcDateIso },
                        fromAdminOverride = true,
                        notice = "Showing admin-managed match records. Add FOOTBALL_DATA_API_KEY in AI Studio Secrets for live feeds."
                    )
                } else {
                    DataFeedState.Unavailable(
                        reason = "Live ${provider.providerName()} API key is not configured. Add FOOTBALL_DATA_API_KEY in AI Studio Secrets or publish manual match records in Admin Dashboard.",
                        isApiKeyMissing = true
                    )
                }
            }
            is ProviderResult.Success -> {
                val apiMatches = result.value.map { dto ->
                    val override = overrideMap[dto.id.toString()]
                    dto.toMatchSummary(override)
                }
                val existingIds = apiMatches.map { it.id }.toSet()
                val extraOverrides = overrides.filter { it.matchId !in existingIds }.map { it.toMatchSummary() }
                val merged = (apiMatches + extraOverrides).sortedByDescending { it.utcDateIso }
                return if (merged.isEmpty()) {
                    DataFeedState.Unavailable("No Chelsea matches returned by ${provider.providerName()}.")
                } else {
                    cacheStore?.cacheMatches(merged)
                    DataFeedState.Ready(data = merged)
                }
            }
            is ProviderResult.HttpFailure -> {
                val cached = cacheStore?.readCachedMatches()
                val msg = httpErrorMessage(result.code, "Chelsea matches")
                return when {
                    overrides.isNotEmpty() -> DataFeedState.Ready(
                        data = overrides.map { it.toMatchSummary() }.sortedByDescending { it.utcDateIso },
                        fromAdminOverride = true,
                        notice = "$msg Showing admin-managed match records."
                    )
                    !cached.isNullOrEmpty() -> DataFeedState.Ready(
                        data = cached,
                        notice = "$msg Showing cached fixtures."
                    )
                    else -> DataFeedState.Unavailable(msg)
                }
            }
            is ProviderResult.NetworkFailure -> {
                val cached = cacheStore?.readCachedMatches()
                return when {
                    overrides.isNotEmpty() -> DataFeedState.Ready(
                        data = overrides.map { it.toMatchSummary() }.sortedByDescending { it.utcDateIso },
                        fromAdminOverride = true,
                        notice = "${provider.providerName()} unreachable (${result.message}). Showing admin-managed records."
                    )
                    !cached.isNullOrEmpty() -> DataFeedState.Ready(
                        data = cached,
                        notice = "Offline cache shown — pull/retry to refresh live fixtures."
                    )
                    else -> DataFeedState.Unavailable("Could not reach ${provider.providerName()}: ${result.message}")
                }
            }
        }
    }

    suspend fun fetchMatchDetail(matchId: String, overrides: List<MatchOverrideItem>): DataFeedState<MatchSummary> {
        val override = overrides.firstOrNull { it.matchId == matchId }
        return when (val result = provider.getMatchDetail(matchId)) {
            is ProviderResult.NotConfigured -> {
                if (override != null) {
                    DataFeedState.Ready(
                        data = override.toMatchSummary(),
                        fromAdminOverride = true,
                        notice = "Admin-curated match sheet (API key not configured)."
                    )
                } else {
                    DataFeedState.Unavailable(
                        reason = "Match details require FOOTBALL_DATA_API_KEY or an Admin match sheet override.",
                        isApiKeyMissing = true
                    )
                }
            }
            is ProviderResult.Success -> DataFeedState.Ready(data = result.value.toMatchSummary(override))
            is ProviderResult.HttpFailure -> {
                if (override != null) {
                    DataFeedState.Ready(
                        data = override.toMatchSummary(),
                        fromAdminOverride = true,
                        notice = "Showing admin match sheet (${httpErrorMessage(result.code, "match details")})."
                    )
                } else {
                    DataFeedState.Unavailable(httpErrorMessage(result.code, "match details"))
                }
            }
            is ProviderResult.NetworkFailure -> {
                if (override != null) {
                    DataFeedState.Ready(
                        data = override.toMatchSummary(),
                        fromAdminOverride = true,
                        notice = "Showing admin match sheet while offline."
                    )
                } else {
                    DataFeedState.Unavailable("Unable to load match detail: ${result.message}")
                }
            }
        }
    }

    suspend fun fetchStandings(competitionCode: String = "PL"): DataFeedState<Map<String, List<LeagueRow>>> {
        return when (val result = provider.getCompetitionStandings(competitionCode)) {
            is ProviderResult.NotConfigured -> {
                DataFeedState.Unavailable(
                    reason = "Competition tables require FOOTBALL_DATA_API_KEY in AI Studio Secrets. Live standings are never fabricated.",
                    isApiKeyMissing = true
                )
            }
            is ProviderResult.Success -> {
                val blocks = result.value.standings
                val mapped = blocks.associate { block: StandingBlockDto ->
                    block.type to block.table.map { row ->
                        LeagueRow(
                            position = row.position,
                            teamId = row.team.id ?: 0,
                            teamName = row.team.name ?: "Club",
                            shortName = row.team.shortName ?: row.team.name ?: "Club",
                            tla = row.team.tla ?: (row.team.shortName?.take(3)?.uppercase() ?: "CLB"),
                            crestUrl = row.team.crest,
                            played = row.playedGames,
                            won = row.won,
                            draw = row.draw,
                            lost = row.lost,
                            goalsFor = row.goalsFor,
                            goalsAgainst = row.goalsAgainst,
                            goalDifference = row.goalDifference,
                            points = row.points,
                            form = row.form
                        )
                    }
                }
                if (mapped.isEmpty()) {
                    DataFeedState.Unavailable("No standings table available for $competitionCode.")
                } else {
                    if (competitionCode == "PL") {
                        cacheStore?.cacheStandings(mapped)
                    }
                    DataFeedState.Ready(data = mapped)
                }
            }
            is ProviderResult.HttpFailure -> {
                val cached = if (competitionCode == "PL") cacheStore?.readCachedStandings() else null
                if (!cached.isNullOrEmpty()) {
                    DataFeedState.Ready(
                        data = cached,
                        notice = "${httpErrorMessage(result.code, "$competitionCode standings")} Showing cached table."
                    )
                } else {
                    DataFeedState.Unavailable(httpErrorMessage(result.code, "$competitionCode standings"))
                }
            }
            is ProviderResult.NetworkFailure -> {
                val cached = if (competitionCode == "PL") cacheStore?.readCachedStandings() else null
                if (!cached.isNullOrEmpty()) {
                    DataFeedState.Ready(
                        data = cached,
                        notice = "Offline cached table shown — retry when online."
                    )
                } else {
                    DataFeedState.Unavailable("Standings unavailable: ${result.message}")
                }
            }
        }
    }

    suspend fun fetchSquad(statOverrides: List<PlayerStatOverrideItem>): DataFeedState<List<SquadPlayer>> {
        val overrideById = statOverrides.associateBy { it.playerId }
        val overrideByName = statOverrides.associateBy { SportsMediaRepository.normalizeName(it.playerName) }

        return when (val result = provider.getTeamSquad()) {
            is ProviderResult.NotConfigured -> {
                if (statOverrides.isNotEmpty()) {
                    DataFeedState.Ready(
                        data = deduplicatePlayers(statOverrides.map { it.toSquadPlayer() }).sortedBy { it.shirtNumber ?: 99 },
                        fromAdminOverride = true,
                        notice = "Showing admin-managed squad database. Configure FOOTBALL_DATA_API_KEY for live Football-Data.org roster sync."
                    )
                } else {
                    DataFeedState.Unavailable(
                        reason = "Live Chelsea squad roster requires FOOTBALL_DATA_API_KEY in AI Studio Secrets, or add squad records in Admin Dashboard.",
                        isApiKeyMissing = true
                    )
                }
            }
            is ProviderResult.Success -> {
                val squad = result.value.squad
                val mapped = squad.map { dto ->
                    val norm = SportsMediaRepository.normalizeName(dto.name)
                    val override = overrideById[dto.id.toString()] ?: overrideByName[norm]
                    dto.toSquadPlayer(override)
                }
                val usedIds = mapped.map { it.id }.toSet()
                val usedNames = mapped.map { SportsMediaRepository.normalizeName(it.name) }.toSet()
                val extraOverrides = statOverrides
                    .filter { it.playerId !in usedIds && SportsMediaRepository.normalizeName(it.playerName) !in usedNames }
                    .map { it.toSquadPlayer() }
                val combined = deduplicatePlayers(mapped + extraOverrides).sortedBy { it.shirtNumber ?: 99 }
                if (combined.isEmpty()) {
                    DataFeedState.Unavailable("Squad roster unavailable on current ${provider.providerName()} plan.")
                } else {
                    cacheStore?.cacheSquad(combined)
                    DataFeedState.Ready(data = combined)
                }
            }
            is ProviderResult.HttpFailure -> {
                val cached = cacheStore?.readCachedSquad()
                val msg = httpErrorMessage(result.code, "Chelsea squad")
                when {
                    statOverrides.isNotEmpty() -> DataFeedState.Ready(
                        data = deduplicatePlayers(statOverrides.map { it.toSquadPlayer() }).sortedBy { it.shirtNumber ?: 99 },
                        fromAdminOverride = true,
                        notice = "Showing admin-managed squad ($msg)."
                    )
                    !cached.isNullOrEmpty() -> DataFeedState.Ready(
                        data = deduplicatePlayers(cached),
                        notice = "$msg Showing cached roster."
                    )
                    else -> DataFeedState.Unavailable(msg)
                }
            }
            is ProviderResult.NetworkFailure -> {
                val cached = cacheStore?.readCachedSquad()
                when {
                    statOverrides.isNotEmpty() -> DataFeedState.Ready(
                        data = deduplicatePlayers(statOverrides.map { it.toSquadPlayer() }).sortedBy { it.shirtNumber ?: 99 },
                        fromAdminOverride = true,
                        notice = "Showing admin-managed squad while offline."
                    )
                    !cached.isNullOrEmpty() -> DataFeedState.Ready(
                        data = deduplicatePlayers(cached),
                        notice = "Offline cached Chelsea squad shown — retry when online."
                    )
                    else -> DataFeedState.Unavailable("Squad unavailable: ${result.message}")
                }
            }
        }
    }

    private fun deduplicatePlayers(players: List<SquadPlayer>): List<SquadPlayer> {
        val seenIds = mutableSetOf<String>()
        val seenNames = mutableSetOf<String>()
        val result = mutableListOf<SquadPlayer>()
        for (p in players) {
            val normName = SportsMediaRepository.normalizeName(p.name)
            if (p.id.isNotBlank() && !seenIds.add(p.id)) continue
            if (normName.isNotBlank() && !seenNames.add(normName)) continue
            result.add(p)
        }
        return result
    }

    private fun httpErrorMessage(code: Int, subject: String): String = when (code) {
        401, 403 -> "${provider.providerName()} rejected access for $subject (HTTP $code). Verify FOOTBALL_DATA_API_KEY or tier access."
        404 -> "No standings table published by ${provider.providerName()} for $subject."
        429 -> "${provider.providerName()} rate limit reached (HTTP 429). Please retry in a moment."
        else -> "${provider.providerName()} returned HTTP $code for $subject."
    }

    private fun MatchDto.toMatchSummary(override: MatchOverrideItem?): MatchSummary {
        val events = mutableListOf<MatchTimelineEvent>()
        goals.orEmpty().forEach { g ->
            val min = buildString {
                append(g.minute ?: 0)
                if ((g.injuryTime ?: 0) > 0) append("+${g.injuryTime}")
                append("'")
            }
            val typeTag = when (g.type) {
                "PENALTY" -> "PENALTY"
                "OWN" -> "OWN GOAL"
                else -> "GOAL"
            }
            events.add(
                MatchTimelineEvent(
                    minuteLabel = min,
                    teamName = g.team?.name.orEmpty(),
                    type = typeTag,
                    primaryText = g.scorer?.name ?: "Goal",
                    secondaryText = g.assist?.name?.let { "Assist: $it" }
                )
            )
        }
        bookings.orEmpty().forEach { b ->
            events.add(
                MatchTimelineEvent(
                    minuteLabel = "${b.minute ?: 0}'",
                    teamName = b.team?.name.orEmpty(),
                    type = b.card ?: "YELLOW",
                    primaryText = b.player?.name ?: "Booking"
                )
            )
        }
        substitutions.orEmpty().forEach { s ->
            events.add(
                MatchTimelineEvent(
                    minuteLabel = "${s.minute ?: 0}'",
                    teamName = s.team?.name.orEmpty(),
                    type = "SUB",
                    primaryText = "In: ${s.playerIn?.name ?: "Sub"}",
                    secondaryText = "Out: ${s.playerOut?.name ?: ""}"
                )
            )
        }
        val sortedEvents = events.sortedBy {
            it.minuteLabel.substringBefore("+").substringBefore("'").toIntOrNull() ?: 0
        }

        val statsRows = mutableListOf<MatchStatRow>()
        val hs = homeTeam.statistics
        val aw = awayTeam.statistics
        if (hs != null && aw != null) {
            hs.ball_possession?.let { h -> aw.ball_possession?.let { a -> statsRows.add(MatchStatRow("Possession", "$h%", "$a%")) } }
            hs.expected_goals?.let { h ->
                aw.expected_goals?.let { a ->
                    statsRows.add(MatchStatRow("Expected Goals (xG)", String.format(Locale.US, "%.2f", h), String.format(Locale.US, "%.2f", a)))
                }
            }
            hs.total_shots?.let { h -> aw.total_shots?.let { a -> statsRows.add(MatchStatRow("Total Shots", "$h", "$a")) } }
            hs.shots_on_goal?.let { h -> aw.shots_on_goal?.let { a -> statsRows.add(MatchStatRow("Shots on Target", "$h", "$a")) } }
            hs.big_chances?.let { h -> aw.big_chances?.let { a -> statsRows.add(MatchStatRow("Big Chances", "$h", "$a")) } }
            hs.pass_accuracy?.let { h -> aw.pass_accuracy?.let { a -> statsRows.add(MatchStatRow("Pass Accuracy", "$h%", "$a%")) } }
            hs.tackles?.let { h -> aw.tackles?.let { a -> statsRows.add(MatchStatRow("Tackles", "$h", "$a")) } }
            hs.corner_kicks?.let { h -> aw.corner_kicks?.let { a -> statsRows.add(MatchStatRow("Corners", "$h", "$a")) } }
            hs.fouls?.let { h -> aw.fouls?.let { a -> statsRows.add(MatchStatRow("Fouls", "$h", "$a")) } }
            hs.offsides?.let { h -> aw.offsides?.let { a -> statsRows.add(MatchStatRow("Offsides", "$h", "$a")) } }
            hs.saves?.let { h -> aw.saves?.let { a -> statsRows.add(MatchStatRow("Saves", "$h", "$a")) } }
        }
        val parsedOverrideStats = parseStructuredStats(override?.statsSummary)
        if (statsRows.isEmpty() && parsedOverrideStats.isNotEmpty()) {
            statsRows.addAll(parsedOverrideStats)
        }

        val overrideNote = listOfNotNull(
            override?.lineupSummary?.takeIf { it.isNotBlank() },
            override?.statsSummary?.takeIf { it.isNotBlank() },
            override?.timelineSummary?.takeIf { it.isNotBlank() }
        ).joinToString("\n\n").ifBlank { null }

        return MatchSummary(
            id = id.toString(),
            homeTeamId = homeTeam.id ?: 0,
            awayTeamId = awayTeam.id ?: 0,
            homeTeamName = override?.homeTeamName?.takeIf { it.isNotBlank() } ?: (homeTeam.shortName ?: homeTeam.name ?: "Home"),
            awayTeamName = override?.awayTeamName?.takeIf { it.isNotBlank() } ?: (awayTeam.shortName ?: awayTeam.name ?: "Away"),
            homeTla = homeTeam.tla ?: (homeTeam.shortName?.take(3)?.uppercase() ?: "HOM"),
            awayTla = awayTeam.tla ?: (awayTeam.shortName?.take(3)?.uppercase() ?: "AWY"),
            homeCrestUrl = homeTeam.crest,
            awayCrestUrl = awayTeam.crest,
            competitionName = override?.competitionName?.takeIf { it.isNotBlank() } ?: (competition?.name ?: "Competition"),
            matchday = matchday,
            utcDateIso = utcDate,
            status = override?.status?.takeIf { it.isNotBlank() } ?: status,
            liveMinute = minute,
            homeScore = override?.homeScore?.toInt() ?: score?.fullTime?.home,
            awayScore = override?.awayScore?.toInt() ?: score?.fullTime?.away,
            venue = override?.venue?.takeIf { it.isNotBlank() } ?: (venue ?: "Stadium TBC"),
            formationHome = override?.formationHome ?: homeTeam.formation,
            formationAway = override?.formationAway ?: awayTeam.formation,
            homeLineup = homeTeam.lineup.orEmpty(),
            awayLineup = awayTeam.lineup.orEmpty(),
            homeBench = homeTeam.bench.orEmpty(),
            awayBench = awayTeam.bench.orEmpty(),
            events = sortedEvents,
            stats = statsRows,
            overrideNote = overrideNote,
            isOverride = override != null,
            competitionCode = competition?.code
        )
    }

    private fun MatchOverrideItem.toMatchSummary(): MatchSummary {
        val summaryNote = listOfNotNull(
            lineupSummary?.takeIf { it.isNotBlank() },
            statsSummary?.takeIf { it.isNotBlank() },
            timelineSummary?.takeIf { it.isNotBlank() }
        ).joinToString("\n\n").ifBlank { null }

        return MatchSummary(
            id = matchId,
            homeTeamId = if (homeTeamName.contains("Chelsea", ignoreCase = true)) 61 else 0,
            awayTeamId = if (awayTeamName.contains("Chelsea", ignoreCase = true)) 61 else 0,
            homeTeamName = homeTeamName,
            awayTeamName = awayTeamName,
            homeTla = homeTeamName.take(3).uppercase(),
            awayTla = awayTeamName.take(3).uppercase(),
            homeCrestUrl = null,
            awayCrestUrl = null,
            competitionName = competitionName,
            matchday = null,
            utcDateIso = utcDateIso,
            status = status,
            liveMinute = null,
            homeScore = homeScore?.toInt(),
            awayScore = awayScore?.toInt(),
            venue = venue,
            formationHome = formationHome,
            formationAway = formationAway,
            homeLineup = emptyList(),
            awayLineup = emptyList(),
            homeBench = emptyList(),
            awayBench = emptyList(),
            events = emptyList(),
            stats = parseStructuredStats(statsSummary),
            overrideNote = summaryNote,
            isOverride = true
        )
    }

    private fun parseStructuredStats(raw: String?): List<MatchStatRow> {
        if (raw.isNullOrBlank()) return emptyList()
        return raw.lines().mapNotNull { line ->
            val parts = line.split(":", limit = 2)
            if (parts.size != 2) return@mapNotNull null
            val values = parts[1].split("|", "/").map { it.trim() }
            if (values.size != 2) return@mapNotNull null
            MatchStatRow(
                label = parts[0].trim(),
                homeValue = values[0],
                awayValue = values[1]
            )
        }
    }

    private fun SquadMemberDto.toSquadPlayer(override: PlayerStatOverrideItem?): SquadPlayer {
        val resolvedPosition = override?.position?.takeIf { it.isNotBlank() } ?: (position ?: "Squad")
        return SquadPlayer(
            id = id.toString(),
            name = name,
            shirtNumber = override?.shirtNumber?.toInt()?.takeIf { it > 0 } ?: shirtNumber,
            position = resolvedPosition,
            positionGroup = classifyPosition(resolvedPosition),
            nationality = override?.nationality?.takeIf { it.isNotBlank() } ?: (nationality ?: "—"),
            age = override?.age?.toInt() ?: calculateAge(dateOfBirth),
            dateOfBirth = dateOfBirth,
            appearances = override?.appearances?.toInt(),
            goals = override?.goals?.toInt(),
            assists = override?.assists?.toInt(),
            cleanSheets = override?.cleanSheets?.toInt(),
            minutesPlayed = override?.minutesPlayed?.toInt(),
            averageRating = override?.averageRating,
            bio = override?.bio,
            photoUrl = override?.photoUrl,
            isDemoOrOverrideStats = override?.demoData == true,
            heightCm = override?.heightCm?.toInt(),
            preferredFoot = override?.preferredFoot,
            contractUntil = override?.contractUntil,
            starts = override?.starts?.toInt(),
            expectedGoals = override?.expectedGoals,
            expectedAssists = override?.expectedAssists,
            shots = override?.shots?.toInt(),
            shotsOnTarget = override?.shotsOnTarget?.toInt(),
            chancesCreated = override?.chancesCreated?.toInt(),
            keyPasses = override?.keyPasses?.toInt(),
            passAccuracy = override?.passAccuracy?.toInt(),
            successfulDribbles = override?.successfulDribbles?.toInt(),
            tackles = override?.tackles?.toInt(),
            interceptions = override?.interceptions?.toInt(),
            clearances = override?.clearances?.toInt(),
            duelsWon = override?.duelsWon?.toInt(),
            yellowCards = override?.yellowCards?.toInt(),
            redCards = override?.redCards?.toInt()
        )
    }

    private fun PlayerStatOverrideItem.toSquadPlayer(): SquadPlayer {
        return SquadPlayer(
            id = playerId,
            name = playerName,
            shirtNumber = shirtNumber.toInt().takeIf { it > 0 },
            position = position,
            positionGroup = classifyPosition(position),
            nationality = nationality,
            age = age.toInt(),
            dateOfBirth = null,
            appearances = appearances.toInt(),
            goals = goals.toInt(),
            assists = assists.toInt(),
            cleanSheets = cleanSheets.toInt(),
            minutesPlayed = minutesPlayed.toInt(),
            averageRating = averageRating,
            bio = bio,
            photoUrl = photoUrl,
            isDemoOrOverrideStats = demoData,
            heightCm = heightCm?.toInt(),
            preferredFoot = preferredFoot,
            contractUntil = contractUntil,
            starts = starts?.toInt(),
            expectedGoals = expectedGoals,
            expectedAssists = expectedAssists,
            shots = shots?.toInt(),
            shotsOnTarget = shotsOnTarget?.toInt(),
            chancesCreated = chancesCreated?.toInt(),
            keyPasses = keyPasses?.toInt(),
            passAccuracy = passAccuracy?.toInt(),
            successfulDribbles = successfulDribbles?.toInt(),
            tackles = tackles?.toInt(),
            interceptions = interceptions?.toInt(),
            clearances = clearances?.toInt(),
            duelsWon = duelsWon?.toInt(),
            yellowCards = yellowCards?.toInt(),
            redCards = redCards?.toInt()
        )
    }

    private fun classifyPosition(position: String): SquadPositionGroup {
        val lower = position.lowercase()
        return when {
            "goal" in lower || "keeper" in lower || lower == "gk" -> SquadPositionGroup.GOALKEEPER
            "back" in lower || "defen" in lower -> SquadPositionGroup.DEFENDER
            "mid" in lower -> SquadPositionGroup.MIDFIELDER
            "wing" in lower || "forw" in lower || "strik" in lower || "offence" in lower -> SquadPositionGroup.FORWARD
            else -> SquadPositionGroup.MIDFIELDER
        }
    }

    private fun calculateAge(dob: String?): Int? {
        if (dob.isNullOrBlank()) return null
        return try {
            val birth = LocalDate.parse(dob.take(10), DateTimeFormatter.ISO_LOCAL_DATE)
            Period.between(birth, LocalDate.now()).years
        } catch (_: Exception) {
            null
        }
    }
}
