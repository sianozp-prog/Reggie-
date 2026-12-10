package com.example

import com.example.data.model.DataFeedState
import com.example.data.model.MatchDto
import com.example.data.model.MatchOverrideItem
import com.example.data.model.MatchTeamDto
import com.example.data.model.MatchesResponseDto
import com.example.data.model.PlayerStatOverrideItem
import com.example.data.model.ScoreDto
import com.example.data.model.ScorePairDto
import com.example.data.model.SquadMemberDto
import com.example.data.model.StandingsResponseDto
import com.example.data.model.TeamResponseDto
import com.example.data.remote.FootballDataClient
import com.example.data.remote.FootballDataService
import com.example.data.repository.FootballDataRepository
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Response

class FootballDataRepositoryTest {

    private class FakeFootballDataService(
        var teamResult: suspend () -> Response<TeamResponseDto> = {
            Response.error(503, "Unavailable".toResponseBody(null))
        },
        var matchesResult: suspend () -> Response<MatchesResponseDto> = {
            Response.error(503, "Unavailable".toResponseBody(null))
        },
        var matchDetailResult: suspend () -> Response<MatchDto> = {
            Response.error(503, "Unavailable".toResponseBody(null))
        },
        var standingsResult: suspend () -> Response<StandingsResponseDto> = {
            Response.error(503, "Unavailable".toResponseBody(null))
        }
    ) : FootballDataService {
        override suspend fun getChelseaTeam(): Response<TeamResponseDto> = teamResult()
        override suspend fun getChelseaMatches(limit: Int): Response<MatchesResponseDto> = matchesResult()
        override suspend fun getMatchDetail(
            matchId: String,
            unfoldLineups: String,
            unfoldGoals: String
        ): Response<MatchDto> = matchDetailResult()
        override suspend fun getCompetitionStandings(competitionCode: String): Response<StandingsResponseDto> = standingsResult()
    }

    @Test
    fun `fetchMatches returns Unavailable or admin override without fabricating scores`() = runTest {
        val repo = FootballDataRepository(service = FakeFootballDataService())
        val emptyState = repo.fetchMatches(emptyList())
        assertTrue(emptyState is DataFeedState.Unavailable)

        val adminOverride = MatchOverrideItem(
            matchId = "9901",
            homeTeamName = "Chelsea",
            awayTeamName = "Arsenal",
            competitionName = "Premier League",
            utcDateIso = "2026-03-15T16:30:00Z",
            status = "SCHEDULED",
            homeScore = null,
            awayScore = null,
            venue = "Stamford Bridge"
        )
        val overrideState = repo.fetchMatches(listOf(adminOverride))
        assertTrue(overrideState is DataFeedState.Ready)
        val ready = overrideState as DataFeedState.Ready
        assertTrue(ready.fromAdminOverride)
        assertEquals(1, ready.data.size)
        assertEquals("Chelsea", ready.data.first().homeTeamName)
        assertNull(ready.data.first().homeScore)
        assertNull(ready.data.first().awayScore)
    }

    @Test
    fun `fetchSquad merges admin stat overrides cleanly and never fabricates missing API stats`() = runTest {
        val fakeService = FakeFootballDataService(
            teamResult = {
                Response.success(
                    TeamResponseDto(
                        squad = listOf(
                            SquadMemberDto(
                                id = 10,
                                name = "Cole Palmer",
                                position = "Offence",
                                dateOfBirth = "2002-05-06",
                                nationality = "England",
                                shirtNumber = 20
                            )
                        )
                    )
                )
            }
        )
        val repo = FootballDataRepository(service = fakeService)
        val statOverride = PlayerStatOverrideItem(
            playerId = "10",
            playerName = "Cole Palmer",
            shirtNumber = 20L,
            position = "Attacking Midfield",
            nationality = "England",
            age = 24L,
            appearances = 28L,
            goals = 16L,
            assists = 9L,
            cleanSheets = 0L,
            minutesPlayed = 2410L,
            averageRating = 8.7,
            demoData = false
        )

        val result = repo.fetchSquad(listOf(statOverride))
        assertTrue(result is DataFeedState.Ready)
        val ready = result as DataFeedState.Ready
        assertEquals(1, ready.data.size)
        val palmer = ready.data.first()
        assertEquals("Cole Palmer", palmer.name)
        assertEquals(16, palmer.goals)
        if (!FootballDataClient.hasApiKey()) {
            assertTrue(ready.fromAdminOverride)
        }
    }

    @Test
    fun `MatchDto preserves real null scores and does not invent defaults`() {
        val dto = MatchDto(
            id = 555,
            utcDate = "2026-04-01T19:45:00Z",
            status = "TIMED",
            homeTeam = MatchTeamDto(id = 61, name = "Chelsea FC", shortName = "Chelsea", tla = "CHE"),
            awayTeam = MatchTeamDto(id = 57, name = "Arsenal FC", shortName = "Arsenal", tla = "ARS"),
            score = ScoreDto(fullTime = ScorePairDto(home = null, away = null))
        )
        assertEquals("TIMED", dto.status)
        assertNull(dto.score?.fullTime?.home)
        assertNull(dto.score?.fullTime?.away)
    }
}
