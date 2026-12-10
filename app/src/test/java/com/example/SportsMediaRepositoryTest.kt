package com.example

import com.example.data.model.MatchSummary
import com.example.data.model.SquadPositionGroup
import com.example.data.model.SquadPlayer
import com.example.data.remote.SportsDbEventDto
import com.example.data.remote.SportsDbEventsResponse
import com.example.data.remote.SportsDbPlayerDto
import com.example.data.remote.SportsDbPlayersResponse
import com.example.data.remote.SportsDbTeamDto
import com.example.data.remote.SportsDbTeamsResponse
import com.example.data.remote.TheSportsDbService
import com.example.data.remote.WikiImageDto
import com.example.data.remote.WikiSummaryDto
import com.example.data.remote.WikipediaSummaryService
import com.example.data.repository.SportsMediaRepository
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Response

class SportsMediaRepositoryTest {

    private class FakeSportsDbService(
        var players: List<SportsDbPlayerDto> = emptyList(),
        var team: SportsDbTeamDto? = null,
        var lastEvents: List<SportsDbEventDto> = emptyList(),
        var nextEvents: List<SportsDbEventDto> = emptyList(),
        var searchResults: Map<String, List<SportsDbPlayerDto>> = emptyMap()
    ) : TheSportsDbService {
        override suspend fun lookupAllPlayers(teamId: String): Response<SportsDbPlayersResponse> =
            Response.success(SportsDbPlayersResponse(player = players))

        override suspend fun lookupTeam(teamId: String): Response<SportsDbTeamsResponse> =
            Response.success(SportsDbTeamsResponse(teams = listOfNotNull(team)))

        override suspend fun getLastEvents(teamId: String): Response<SportsDbEventsResponse> =
            Response.success(SportsDbEventsResponse(results = lastEvents))

        override suspend fun getNextEvents(teamId: String): Response<SportsDbEventsResponse> =
            Response.success(SportsDbEventsResponse(events = nextEvents))

        override suspend fun searchPlayers(playerName: String): Response<SportsDbPlayersResponse> =
            Response.success(SportsDbPlayersResponse(player = searchResults[playerName].orEmpty()))
    }

    private class FakeWikiService(
        val summaries: Map<String, WikiSummaryDto> = emptyMap()
    ) : WikipediaSummaryService {
        override suspend fun getPageSummary(title: String): Response<WikiSummaryDto> {
            val found = summaries[title]
            return if (found != null) {
                Response.success(found)
            } else {
                Response.error(404, "Not found".toResponseBody(null))
            }
        }
    }

    @Test
    fun `enrichSquadPhotos matches accented names, preserves overrides, and uses footballer-verified Wikipedia fallback`() = runTest {
        val fakeDb = FakeSportsDbService(
            players = listOf(
                SportsDbPlayerDto(
                    strPlayer = "Enzo Fernandez",
                    strThumb = "https://www.thesportsdb.com/images/media/player/thumb/enzo.jpg"
                ),
                SportsDbPlayerDto(
                    strPlayer = "Cole Palmer",
                    strCutout = "https://www.thesportsdb.com/images/media/player/cutout/palmer.png"
                )
            ),
            team = SportsDbTeamDto(
                strStadiumThumb = "https://www.thesportsdb.com/images/media/team/stadium/stamford.jpg",
                strFanart1 = "https://www.thesportsdb.com/images/media/team/fanart/chelsea1.jpg"
            )
        )
        val fakeWiki = FakeWikiService(
            summaries = mapOf(
                "Moises_Caicedo" to WikiSummaryDto(
                    title = "Moises Caicedo",
                    description = "Ecuadorian association football player",
                    thumbnail = WikiImageDto(source = "https://upload.wikimedia.org/caicedo.jpg")
                ),
                "John_Doe" to WikiSummaryDto(
                    title = "John Doe",
                    description = "Fictional character",
                    thumbnail = WikiImageDto(source = "https://upload.wikimedia.org/wrong.jpg")
                )
            )
        )

        val repo = SportsMediaRepository(sportsDb = fakeDb, wiki = fakeWiki)
        val bundle = repo.fetchChelseaMediaBundle()
        assertEquals(2, bundle.galleryPhotos.size)

        val squad = listOf(
            samplePlayer("1", "Enzo Fernández", photoUrl = null),
            samplePlayer("2", "Cole Palmer", photoUrl = "https://custom.cdn/admin_override.jpg"),
            samplePlayer("3", "Moises Caicedo", photoUrl = null),
            samplePlayer("4", "John Doe", photoUrl = null)
        )

        val enriched = repo.enrichSquadPhotos(squad, bundle)
        assertEquals("https://www.thesportsdb.com/images/media/player/thumb/enzo.jpg", enriched[0].photoUrl)
        assertEquals("https://custom.cdn/admin_override.jpg", enriched[1].photoUrl)
        assertEquals("https://upload.wikimedia.org/caicedo.jpg", enriched[2].photoUrl)
        assertNull(enriched[3].photoUrl)
    }

    @Test
    fun `enrichMatchPhotos matches event thumbnail and falls back to Chelsea gallery photos`() = runTest {
        val fakeDb = FakeSportsDbService(
            team = SportsDbTeamDto(
                strStadiumThumb = "https://www.thesportsdb.com/images/media/team/stadium/stamford.jpg"
            ),
            lastEvents = listOf(
                SportsDbEventDto(
                    idEvent = "ev1",
                    strHomeTeam = "Chelsea",
                    strAwayTeam = "Arsenal",
                    dateEvent = "2026-11-10",
                    strThumb = "https://www.thesportsdb.com/images/media/event/chelsea_arsenal.jpg"
                )
            )
        )
        val repo = SportsMediaRepository(sportsDb = fakeDb, wiki = FakeWikiService())
        val bundle = repo.fetchChelseaMediaBundle()

        val matches = listOf(
            sampleMatch("101", "Chelsea FC", "Arsenal FC", "2026-11-10T16:30:00Z"),
            sampleMatch("102", "Chelsea FC", "Liverpool FC", "2026-12-20T15:00:00Z")
        )
        val enriched = repo.enrichMatchPhotos(matches, bundle)
        assertEquals("https://www.thesportsdb.com/images/media/event/chelsea_arsenal.jpg", enriched[0].photoUrl)
        assertTrue(enriched[1].photoUrl?.contains("thesportsdb.com") == true)
    }

    private fun samplePlayer(id: String, name: String, photoUrl: String?) = SquadPlayer(
        id = id,
        name = name,
        shirtNumber = 10,
        position = "Midfielder",
        positionGroup = SquadPositionGroup.MIDFIELDER,
        nationality = "England",
        age = 23,
        dateOfBirth = null,
        appearances = null,
        goals = null,
        assists = null,
        cleanSheets = null,
        minutesPlayed = null,
        averageRating = null,
        bio = null,
        photoUrl = photoUrl
    )

    private fun sampleMatch(id: String, home: String, away: String, utc: String) = MatchSummary(
        id = id,
        homeTeamId = 61,
        awayTeamId = 57,
        homeTeamName = home,
        awayTeamName = away,
        homeTla = "CHE",
        awayTla = "OPP",
        homeCrestUrl = null,
        awayCrestUrl = null,
        competitionName = "Premier League",
        matchday = 12,
        utcDateIso = utc,
        status = "FINISHED",
        liveMinute = null,
        homeScore = 2,
        awayScore = 1,
        venue = "Stamford Bridge",
        formationHome = null,
        formationAway = null,
        homeLineup = emptyList(),
        awayLineup = emptyList(),
        homeBench = emptyList(),
        awayBench = emptyList(),
        events = emptyList(),
        stats = emptyList()
    )
}
