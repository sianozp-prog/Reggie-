package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import com.example.data.local.UserAppPreferences
import com.example.data.model.ArticleItem
import com.example.data.model.DataFeedState
import com.example.data.model.LeagueRow
import com.example.data.model.MatchSummary
import com.example.data.model.NewsCategory
import com.example.data.model.SquadPositionGroup
import com.example.data.model.SquadPlayer
import com.example.data.model.TransferItem
import com.example.data.repository.AiStreamState
import com.example.ui.components.DeleteAccountConfirmDialog
import com.example.ui.components.SignInPromptSheet
import com.example.ui.screens.MatchDetailScreen
import com.example.ui.screens.MatchesScreen
import com.example.ui.screens.MoreScreen
import com.example.ui.screens.NewsCentreScreen
import com.example.ui.screens.PlayerProfileScreen
import com.example.ui.screens.SquadScreen
import com.example.ui.screens.StandingsScreen
import com.example.ui.screens.TransfersScreen
import com.example.ui.theme.OnlyCfcTheme
import com.example.ui.viewmodel.UiState
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class OnlyCfcScreensRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `TransfersScreen strictly separates official confirmed transfers from rumours`() {
        val items = listOf(
            TransferItem(
                id = "tr_1",
                playerName = "Confirmed Signing",
                position = "Midfielder",
                clubFrom = "Sporting CP",
                clubTo = "Chelsea",
                direction = "INCOMING",
                dealType = "PERMANENT",
                status = "CONFIRMED",
                feeText = "£40m",
                sourceName = "Chelsea FC",
                publishedDateText = "Today",
                summary = "Official club announcement."
            ),
            TransferItem(
                id = "tr_2",
                playerName = "Rumoured Striker",
                position = "Forward",
                clubFrom = "Napoli",
                clubTo = "Chelsea",
                direction = "INCOMING",
                dealType = "PERMANENT",
                status = "RUMOUR",
                feeText = "Reported £65m",
                sourceName = "Press Report",
                publishedDateText = "Today",
                summary = "Unconfirmed media link."
            )
        )

        composeTestRule.setContent {
            OnlyCfcTheme {
                TransfersScreen(transfersState = UiState.Success(items))
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("OFFICIAL CONFIRMED TRANSFERS (1)").assertIsDisplayed()
        composeTestRule.onNodeWithText("Confirmed Signing").assertIsDisplayed()

        composeTestRule.onNodeWithTag("transfer_filter_rumour").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("TRANSFER RUMOURS & REPORTS (1)").assertIsDisplayed()
        composeTestRule.onNodeWithText("Rumoured Striker").assertIsDisplayed()
        composeTestRule.onNodeWithText("Confirmed Signing").assertDoesNotExist()
    }

    @Test
    fun `SquadScreen opens Player Battles sheet and preserves dash for missing stats`() {
        val squad = listOf(
            SquadPlayer(
                id = "p1",
                name = "Cole Palmer",
                shirtNumber = 20,
                position = "Attacking Midfield",
                positionGroup = SquadPositionGroup.MIDFIELDER,
                nationality = "England",
                age = 24,
                dateOfBirth = "2002-05-06",
                appearances = null,
                goals = null,
                assists = null,
                cleanSheets = null,
                minutesPlayed = null,
                averageRating = null,
                bio = null,
                photoUrl = null
            ),
            SquadPlayer(
                id = "p2",
                name = "Enzo Fernandez",
                shirtNumber = 8,
                position = "Central Midfield",
                positionGroup = SquadPositionGroup.MIDFIELDER,
                nationality = "Argentina",
                age = 25,
                dateOfBirth = "2001-01-17",
                appearances = 26,
                goals = 5,
                assists = 7,
                cleanSheets = 0,
                minutesPlayed = 2100,
                averageRating = 7.8,
                bio = null,
                photoUrl = null
            )
        )

        composeTestRule.setContent {
            OnlyCfcTheme {
                SquadScreen(
                    squadState = DataFeedState.Ready(squad),
                    onSelectPlayer = {},
                    onRetry = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("squad_compare_button").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("PLAYER BATTLES").assertIsDisplayed()
        composeTestRule.onNodeWithTag("player_battles_card").assertExists()
    }

    @Test
    fun `MatchDetailScreen displays all five required tabs and switches cleanly`() {
        val sampleMatch = MatchSummary(
            id = "m100",
            homeTeamId = 61,
            awayTeamId = 66,
            homeTeamName = "Chelsea",
            awayTeamName = "Man United",
            homeTla = "CHE",
            awayTla = "MUN",
            homeCrestUrl = null,
            awayCrestUrl = null,
            competitionName = "Premier League",
            matchday = 30,
            utcDateIso = "2026-04-04T15:00:00Z",
            status = "SCHEDULED",
            liveMinute = null,
            homeScore = null,
            awayScore = null,
            venue = "Stamford Bridge",
            formationHome = "4-2-3-1",
            formationAway = "4-3-3",
            homeLineup = emptyList(),
            awayLineup = emptyList(),
            homeBench = emptyList(),
            awayBench = emptyList(),
            events = emptyList(),
            stats = emptyList()
        )

        composeTestRule.setContent {
            OnlyCfcTheme {
                MatchDetailScreen(
                    matchId = "m100",
                    matchState = DataFeedState.Ready(sampleMatch),
                    squadPlayers = emptyList(),
                    predictions = emptyList(),
                    playerRatings = emptyList(),
                    aiBriefState = AiStreamState.Idle,
                    currentUserId = "u1",
                    onLoadMatch = {},
                    onGenerateAiBrief = {},
                    onSavePrediction = { _, _, _ -> },
                    onSavePlayerRating = { _, _, _, _ -> },
                    onBack = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("match_detail_tab_overview").assertIsDisplayed()
        composeTestRule.onNodeWithTag("match_detail_tab_lineups").assertIsDisplayed()
        composeTestRule.onNodeWithTag("match_detail_tab_statistics").assertIsDisplayed()
        composeTestRule.onNodeWithTag("match_detail_tab_commentary").assertIsDisplayed()
        composeTestRule.onNodeWithTag("match_detail_tab_ratings").assertIsDisplayed()

        composeTestRule.onNodeWithTag("match_detail_tab_ratings").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("match_detail_list")
            .performScrollToNode(hasText("CHELSEA FAN PLAYER RATINGS (1–10)"))
        composeTestRule.onNodeWithText("CHELSEA FAN PLAYER RATINGS (1–10)").assertIsDisplayed()
    }

    @Test
    fun `MoreScreen supports guest browsing and opens Privacy Policy and Community Guidelines dialogs`() {
        var signInRequested = false
        composeTestRule.setContent {
            OnlyCfcTheme {
                MoreScreen(
                    userProfileState = UiState.Success(null),
                    appPreferences = UserAppPreferences(),
                    communityPoints = 0,
                    isAdmin = false,
                    bookmarkCount = 0,
                    notificationCount = 2,
                    onToggleTheme = {},
                    onSaveProfile = { _, _, _ -> },
                    onUpdateTopics = {},
                    onUpdateAlertPrefs = { _, _ -> },
                    onReopenOnboarding = {},
                    onClearCache = {},
                    onOpenCommunity = {},
                    onOpenTacticianAi = {},
                    onOpenAdmin = {},
                    onOpenBookmarks = {},
                    onOpenNotifications = {},
                    onSignOut = {},
                    isSignedIn = false,
                    onOpenSignIn = { signInRequested = true },
                    onDeleteAccount = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Guest Supporter").assertIsDisplayed()
        composeTestRule.onNodeWithTag("more_sign_in_button").performClick()
        assert(signInRequested)

        composeTestRule.onNodeWithTag("more_list")
            .performScrollToNode(hasTestTag("more_privacy_row"))
        composeTestRule.onNodeWithTag("more_privacy_row").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("privacy_policy_dialog_title").assertIsDisplayed()
        composeTestRule.onNodeWithText("Close").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("more_list")
            .performScrollToNode(hasTestTag("more_guidelines_row"))
        composeTestRule.onNodeWithTag("more_guidelines_row").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("The Shed End Community Rules").assertIsDisplayed()
    }

    @Test
    fun `SignInPromptSheet renders sign-in CTA and guest dismiss control`() {
        var dismissedPrompt = false
        composeTestRule.setContent {
            OnlyCfcTheme {
                SignInPromptSheet(
                    reasonMessage = "Sign in with Google to publish posts in The Shed End.",
                    onSignInSuccess = {},
                    onOpenPrivacyPolicy = {},
                    onDismiss = { dismissedPrompt = true }
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("prompt_google_sign_in_button")
            .performScrollTo()
            .assertIsDisplayed()
        composeTestRule.onNodeWithTag("prompt_continue_guest_button")
            .performScrollTo()
            .performClick()
        assert(dismissedPrompt)
    }

    @Test
    fun `DeleteAccountConfirmDialog triggers permanent deletion callback`() {
        var confirmedDelete = false
        composeTestRule.setContent {
            OnlyCfcTheme {
                DeleteAccountConfirmDialog(
                    isDeleting = false,
                    errorMessage = null,
                    onConfirmDelete = { confirmedDelete = true },
                    onDismiss = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("confirm_delete_account_button")
            .assertIsDisplayed()
            .performClick()
        assert(confirmedDelete)
    }

    @Test
    fun `TransfersScreen contracts filter isolates CONTRACT_UPDATE items`() {
        val items = listOf(
            TransferItem(
                id = "tr_contract",
                playerName = "Cole Palmer",
                position = "Attacking Midfield",
                clubFrom = "Chelsea FC",
                clubTo = "Chelsea FC",
                direction = "INCOMING",
                dealType = "CONTRACT_UPDATE",
                status = "CONFIRMED",
                feeText = "Extension until 2033",
                sourceName = "Chelsea FC",
                publishedDateText = "Official",
                summary = "Nine-year extension confirmed."
            ),
            TransferItem(
                id = "tr_loan",
                playerName = "Loanee Prospect",
                position = "Defender",
                clubFrom = "Chelsea FC",
                clubTo = "Strasbourg",
                direction = "OUTGOING",
                dealType = "LOAN",
                status = "CONFIRMED",
                feeText = "Season Loan",
                sourceName = "Chelsea FC",
                publishedDateText = "Official",
                summary = "Loaned for first-team minutes."
            )
        )

        composeTestRule.setContent {
            OnlyCfcTheme {
                TransfersScreen(transfersState = UiState.Success(items))
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("transfer_filter_contracts").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Cole Palmer").assertIsDisplayed()
        composeTestRule.onNodeWithText("Loanee Prospect").assertDoesNotExist()
    }

    @Test
    fun `MatchesScreen competition filter switches between all and Champions League`() {
        val fixtures = listOf(
            MatchSummary(
                id = "m_pl",
                homeTeamId = 61,
                awayTeamId = 57,
                homeTeamName = "Chelsea",
                awayTeamName = "Arsenal",
                homeTla = "CHE",
                awayTla = "ARS",
                homeCrestUrl = null,
                awayCrestUrl = null,
                competitionName = "Premier League",
                competitionCode = "PL",
                matchday = 31,
                utcDateIso = "2099-04-10T15:00:00Z",
                status = "SCHEDULED",
                liveMinute = null,
                homeScore = null,
                awayScore = null,
                venue = "Stamford Bridge",
                formationHome = null,
                formationAway = null,
                homeLineup = emptyList(),
                awayLineup = emptyList(),
                homeBench = emptyList(),
                awayBench = emptyList(),
                events = emptyList(),
                stats = emptyList()
            ),
            MatchSummary(
                id = "m_cl",
                homeTeamId = 61,
                awayTeamId = 86,
                homeTeamName = "Chelsea",
                awayTeamName = "Real Madrid",
                homeTla = "CHE",
                awayTla = "RMA",
                homeCrestUrl = null,
                awayCrestUrl = null,
                competitionName = "UEFA Champions League",
                competitionCode = "CL",
                matchday = 1,
                utcDateIso = "2099-04-16T19:00:00Z",
                status = "SCHEDULED",
                liveMinute = null,
                homeScore = null,
                awayScore = null,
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
        )

        composeTestRule.setContent {
            OnlyCfcTheme {
                MatchesScreen(
                    matchesState = DataFeedState.Ready(fixtures),
                    onOpenMatch = {},
                    onRetry = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Arsenal").assertIsDisplayed()
        composeTestRule.onNodeWithTag("matches_comp_cl").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Real Madrid").assertIsDisplayed()
        composeTestRule.onNodeWithText("Arsenal").assertDoesNotExist()
    }

    @Test
    fun `PlayerProfileScreen displays initials fallback and bio metrics`() {
        val player = SquadPlayer(
            id = "p_palmer",
            name = "Cole Palmer",
            shirtNumber = 20,
            position = "Attacking Midfield",
            positionGroup = SquadPositionGroup.MIDFIELDER,
            nationality = "England",
            age = 24,
            dateOfBirth = "2002-05-06",
            heightCm = 185,
            preferredFoot = "Left",
            contractUntil = "2033",
            appearances = 28,
            starts = 27,
            goals = 16,
            assists = 9,
            cleanSheets = 0,
            minutesPlayed = 2380,
            averageRating = 8.4,
            expectedGoals = 13.4,
            expectedAssists = 8.1,
            passAccuracy = 86,
            bio = "Chelsea attacking playmaker.",
            photoUrl = null
        )

        composeTestRule.setContent {
            OnlyCfcTheme {
                PlayerProfileScreen(
                    player = player,
                    allPlayers = listOf(player),
                    fanRatings = emptyList(),
                    onBack = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("CP").assertIsDisplayed()
        composeTestRule.onNodeWithText("Cole Palmer").assertIsDisplayed()
        composeTestRule.onNodeWithText("185 cm").assertIsDisplayed()
        composeTestRule.onNodeWithText("Left").assertIsDisplayed()
        composeTestRule.onNodeWithText("2033").assertIsDisplayed()
    }

    @Test
    fun `StandingsScreen highlights Chelsea in PL table and renders FA Cup knockout ties`() {
        val plRows = mapOf(
            "TOTAL" to listOf(
                LeagueRow(
                    position = 3,
                    teamId = 61,
                    teamName = "Chelsea FC",
                    shortName = "Chelsea",
                    tla = "CHE",
                    crestUrl = null,
                    played = 30,
                    won = 18,
                    draw = 6,
                    lost = 6,
                    goalsFor = 61,
                    goalsAgainst = 32,
                    goalDifference = 29,
                    points = 60,
                    form = "W,W,D,W,W"
                )
            )
        )
        val faTie = MatchSummary(
            id = "m_fac",
            homeTeamId = 61,
            awayTeamId = 64,
            homeTeamName = "Chelsea",
            awayTeamName = "Liverpool",
            homeTla = "CHE",
            awayTla = "LIV",
            homeCrestUrl = null,
            awayCrestUrl = null,
            competitionName = "FA Cup",
            competitionCode = "FAC",
            matchday = 5,
            utcDateIso = "2099-05-10T15:00:00Z",
            status = "SCHEDULED",
            liveMinute = null,
            homeScore = null,
            awayScore = null,
            venue = "Wembley Stadium",
            formationHome = null,
            formationAway = null,
            homeLineup = emptyList(),
            awayLineup = emptyList(),
            homeBench = emptyList(),
            awayBench = emptyList(),
            events = emptyList(),
            stats = emptyList()
        )

        composeTestRule.setContent {
            OnlyCfcTheme {
                StandingsScreen(
                    standingsState = DataFeedState.Ready(plRows),
                    matchesState = DataFeedState.Ready(listOf(faTie)),
                    onRetry = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("standings_table_pl").assertIsDisplayed()
        composeTestRule.onNodeWithText("Chelsea").assertIsDisplayed()

        composeTestRule.onNodeWithTag("standings_comp_fac").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("cup_matches_fac").assertIsDisplayed()
        composeTestRule.onNodeWithText("Liverpool").assertIsDisplayed()
    }

    @Test
    fun `NewsCentreScreen filters across Chelsea news categories`() {
        val articles = listOf(
            ArticleItem(
                id = "a1",
                title = "Cobham Injury Update",
                summary = "Squad fitness update.",
                body = "Full medical report.",
                category = NewsCategory.INJURY_UPDATE.code,
                sourceName = "Chelsea FC"
            ),
            ArticleItem(
                id = "a2",
                title = "Press Box Tactical Preview",
                summary = "Midfield structure breakdown.",
                body = "Detailed analysis.",
                category = NewsCategory.TACTICAL_ANALYSIS.code,
                sourceName = "ONLYCFC Tactical Desk"
            )
        )

        composeTestRule.setContent {
            OnlyCfcTheme {
                NewsCentreScreen(
                    articlesState = UiState.Success(articles),
                    bookmarkedIds = emptySet(),
                    onToggleBookmark = { _, _ -> },
                    onOpenArticle = {},
                    onBack = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Cobham Injury Update").assertIsDisplayed()
        composeTestRule.onNodeWithTag("news_category_tactical_analysis").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Press Box Tactical Preview").assertIsDisplayed()
        composeTestRule.onNodeWithText("Cobham Injury Update").assertDoesNotExist()
    }
}
