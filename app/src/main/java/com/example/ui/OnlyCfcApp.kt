package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import com.example.ui.theme.Bookmark
import com.example.ui.theme.Groups
import androidx.compose.material.icons.filled.Home
import com.example.ui.theme.Leaderboard
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Search
import com.example.ui.theme.SportsSoccer
import com.example.ui.theme.SwapHoriz
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import coil.compose.AsyncImage
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.R
import com.example.data.local.OnlyCfcPreferencesStore
import com.example.data.local.UserAppPreferences
import com.example.data.model.ArticleItem
import com.example.data.model.CommunityPostItem
import com.example.data.model.DataFeedState
import com.example.data.model.NewsCategory
import com.example.data.model.PollItem
import com.example.data.repository.FootballDataRepository
import com.example.data.repository.OnlyCfcRepository
import com.example.ui.auth.attemptAutoSignIn
import com.example.ui.auth.deleteFirebaseAccountWithReauth
import com.example.ui.auth.signOutUser
import com.example.ui.components.ArticleReaderSheet
import com.example.ui.components.BookmarksSheet
import com.example.ui.components.CommunityGuidelinesDialog
import com.example.ui.components.DeleteAccountConfirmDialog
import com.example.ui.components.GlobalSearchSheet
import com.example.ui.components.MyChelseaOnboardingDialog
import com.example.ui.components.NotificationsSheet
import com.example.ui.components.OnlyCfcSplashOverlay
import com.example.ui.components.OnlyCfcWordmark
import com.example.ui.components.PrivacyPolicyDialog
import com.example.ui.components.SignInPromptSheet
import com.example.ui.components.TacticianAiSheet
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.CommunityScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MatchDetailScreen
import com.example.ui.screens.MatchesScreen
import com.example.ui.screens.MoreScreen
import com.example.ui.screens.NewsCentreScreen
import com.example.ui.screens.PlayerProfileScreen
import com.example.ui.screens.SquadScreen
import com.example.ui.screens.StandingsScreen
import com.example.ui.screens.TransfersScreen
import com.example.ui.theme.ChelseaBlueTint
import com.example.ui.theme.ChelseaRoyalBlue
import com.example.ui.theme.CoolSlate
import com.example.ui.theme.ElectricCobalt
import com.example.ui.theme.OnlyCfcTheme
import com.example.ui.viewmodel.OnlyCfcViewModel
import com.example.ui.viewmodel.UiState
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

object AppRoutes {
    const val HOME = "home"
    const val MATCHES = "matches"
    const val SQUAD = "squad"
    const val TRANSFERS = "transfers"
    const val STANDINGS = "standings"
    const val MORE = "more"
    const val COMMUNITY = "community"
    const val NEWS_CENTRE = "news_centre"
    const val ADMIN = "admin"
    const val MATCH_DETAIL = "match_detail/{matchId}"
    const val PLAYER_PROFILE = "player_profile/{playerId}"

    fun matchDetail(matchId: String): String = "match_detail/${Uri.encode(matchId)}"
    fun playerProfile(playerId: String): String = "player_profile/${Uri.encode(playerId)}"
}

enum class MainTab(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val testTag: String
) {
    HOME(AppRoutes.HOME, "Home", Icons.Filled.Home, "nav_home"),
    MATCHES(AppRoutes.MATCHES, "Matches", Icons.Filled.SportsSoccer, "nav_matches"),
    SQUAD(AppRoutes.SQUAD, "Squad", Icons.Filled.Groups, "nav_squad"),
    TRANSFERS(AppRoutes.TRANSFERS, "Transfers", Icons.Filled.SwapHoriz, "nav_transfers"),
    STANDINGS(AppRoutes.STANDINGS, "Standings", Icons.Filled.Leaderboard, "nav_standings"),
    MORE(AppRoutes.MORE, "More", Icons.Filled.Menu, "nav_more")
}

private fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
    val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
        trySend(firebaseAuth.currentUser)
    }
    addAuthStateListener(listener)
    trySend(currentUser)
    awaitClose { removeAuthStateListener(listener) }
}

@Composable
fun OnlyCfcAppEntry() {
    val auth = remember { Firebase.auth }
    val currentUser by remember(auth) { auth.authStateFlow() }
        .collectAsStateWithLifecycle(initialValue = auth.currentUser)

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    LaunchedEffect(Unit) {
        if (auth.currentUser == null) {
            delay(650L)
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = {},
                onUnauthenticated = {},
                scope = scope
            )
        }
    }

    val user = currentUser
    val uid = user?.uid.orEmpty()
    key(uid) {
        val app = context.applicationContext as Application
        val prefsStore = remember(app) { OnlyCfcPreferencesStore(app) }
        val viewModel: OnlyCfcViewModel = androidx.lifecycle.viewmodel.compose.viewModel(
            key = uid.ifBlank { "guest" },
            factory = viewModelFactory {
                initializer {
                    val db = FirebaseFirestore.getInstance(app.getString(R.string.firestore_database_id))
                    val repo = OnlyCfcRepository(db = db, auth = Firebase.auth)
                    val footballRepo = FootballDataRepository(cacheStore = prefsStore)
                    val isOwner = user != null &&
                        user.isEmailVerified &&
                        user.email.equals("sianozp@gmail.com", ignoreCase = true)
                    OnlyCfcViewModel(
                        repo = repo,
                        footballRepo = footballRepo,
                        currentUserId = uid,
                        isBootstrappedOwnerEmail = isOwner,
                        prefsStore = prefsStore
                    )
                }
            }
        )
        val isDark by viewModel.darkTheme.collectAsStateWithLifecycle()
        OnlyCfcTheme(darkTheme = isDark) {
            OnlyCfcMainShell(
                viewModel = viewModel,
                isSignedIn = user != null
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun OnlyCfcMainShell(
    viewModel: OnlyCfcViewModel,
    isSignedIn: Boolean
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: AppRoutes.HOME
    val isPrimaryTab = MainTab.entries.any { it.route == currentRoute }

    val appPreferences by viewModel.appPreferences.collectAsStateWithLifecycle()
    val communityPoints by viewModel.communityPoints.collectAsStateWithLifecycle()
    val userProfileState by viewModel.userProfile.collectAsStateWithLifecycle()
    val isAdmin by viewModel.isAdmin.collectAsStateWithLifecycle()
    val articlesState by viewModel.articles.collectAsStateWithLifecycle()
    val matchesState by viewModel.matchesState.collectAsStateWithLifecycle()
    val standingsState by viewModel.standingsState.collectAsStateWithLifecycle()
    val competitionStandings by viewModel.competitionStandings.collectAsStateWithLifecycle()
    val squadState by viewModel.squadState.collectAsStateWithLifecycle()
    val selectedMatchDetail by viewModel.selectedMatchDetail.collectAsStateWithLifecycle()
    val transfersState by viewModel.transfers.collectAsStateWithLifecycle()
    val postsState by viewModel.communityPosts.collectAsStateWithLifecycle()
    val pollsState by viewModel.polls.collectAsStateWithLifecycle()
    val likedPostIds by viewModel.likedPostIds.collectAsStateWithLifecycle()
    val userPollVotes by viewModel.userPollVotes.collectAsStateWithLifecycle()
    val activeCommentsState by viewModel.activeComments.collectAsStateWithLifecycle()
    val bookmarksState by viewModel.bookmarks.collectAsStateWithLifecycle()
    val notificationsState by viewModel.notifications.collectAsStateWithLifecycle()
    val editorialConfig by viewModel.editorialConfig.collectAsStateWithLifecycle()
    val matchPredictions by viewModel.matchPredictions.collectAsStateWithLifecycle()
    val playerRatings by viewModel.playerRatings.collectAsStateWithLifecycle()
    val reportsState by viewModel.reports.collectAsStateWithLifecycle()
    val matchAiBriefState by viewModel.matchAiBriefState.collectAsStateWithLifecycle()
    val aiChatHistory by viewModel.aiChatHistory.collectAsStateWithLifecycle()
    val aiChatStreamState by viewModel.aiChatStreamState.collectAsStateWithLifecycle()
    val adminDraftAiState by viewModel.adminDraftAiState.collectAsStateWithLifecycle()
    val chelseaMediaGallery by viewModel.chelseaMediaGallery.collectAsStateWithLifecycle()

    var activeArticle by remember { mutableStateOf<ArticleItem?>(null) }
    var showSearchSheet by remember { mutableStateOf(false) }
    var showBookmarksSheet by remember { mutableStateOf(false) }
    var showNotificationsSheet by remember { mutableStateOf(false) }
    var showTacticianAiSheet by remember { mutableStateOf(false) }
    var showOnboardingModal by remember { mutableStateOf(false) }
    var onboardingDismissedThisSession by remember { mutableStateOf(false) }
    var showSplash by remember { mutableStateOf(true) }

    var signInPromptReason by remember { mutableStateOf<String?>(null) }
    var showPrivacyPolicyDialog by remember { mutableStateOf(false) }
    var pendingGuidelinesAction by remember { mutableStateOf<(() -> Unit)?>(null) }
    var showDeleteAccountDialog by remember { mutableStateOf(false) }
    var isDeletingAccount by remember { mutableStateOf(false) }
    var deleteAccountError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(appPreferences.isLoaded, appPreferences.onboardingCompleted, showSplash) {
        if (appPreferences.isLoaded && !appPreferences.onboardingCompleted && !onboardingDismissedThisSession && !showSplash) {
            delay(200L)
            showOnboardingModal = true
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.snackbarEvents.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val bookmarks = (bookmarksState as? UiState.Success)?.data.orEmpty()
    val bookmarkedIds = remember(bookmarks) { bookmarks.map { it.articleId }.toSet() }
    val notifications = (notificationsState as? UiState.Success)?.data.orEmpty()
    val articles = (articlesState as? UiState.Success)?.data.orEmpty()
    val squadPlayers = (squadState as? DataFeedState.Ready)?.data.orEmpty()
    val matchesList = (matchesState as? DataFeedState.Ready)?.data.orEmpty()
    val transfersList = (transfersState as? UiState.Success)?.data.orEmpty()
    val postsList = (postsState as? UiState.Success)?.data.orEmpty()
    val userProfile = (userProfileState as? UiState.Success)?.data

    fun navigateTopTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp

            Row(modifier = Modifier.fillMaxSize()) {
                if (useRail && isPrimaryTab) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        header = {
                            AsyncImage(
                                model = R.drawable.onlycfc_monogram_icon_1796571622959,
                                contentDescription = "ONLYCFC Monogram",
                                modifier = Modifier
                                    .padding(top = 12.dp, bottom = 8.dp)
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(10.dp)),
                                contentScale = ContentScale.Crop
                            )
                        },
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        Spacer(modifier = Modifier.padding(top = 4.dp))
                        MainTab.entries.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTopTab(tab.route) },
                                icon = { Icon(tab.icon, contentDescription = tab.label) },
                                label = {
                                    Text(
                                        text = tab.label,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = ElectricCobalt,
                                    selectedTextColor = ElectricCobalt,
                                    unselectedIconColor = CoolSlate,
                                    unselectedTextColor = CoolSlate,
                                    indicatorColor = ChelseaBlueTint
                                ),
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }

                Scaffold(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                    topBar = {
                        if (isPrimaryTab) {
                            TopAppBar(
                                title = {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        AsyncImage(
                                            model = R.drawable.onlycfc_monogram_icon_1796571622959,
                                            contentDescription = "ONLYCFC Monogram",
                                            modifier = Modifier
                                                .size(32.dp)
                                                .clip(RoundedCornerShape(8.dp)),
                                            contentScale = ContentScale.Crop
                                        )
                                        OnlyCfcWordmark()
                                    }
                                },
                                actions = {
                                    IconButton(
                                        onClick = { showSearchSheet = true },
                                        modifier = Modifier.testTag("top_search_button")
                                    ) {
                                        Icon(Icons.Filled.Search, contentDescription = "Search ONLYCFC")
                                    }
                                    IconButton(
                                        onClick = { showBookmarksSheet = true },
                                        modifier = Modifier.testTag("top_bookmarks_button")
                                    ) {
                                        BadgedBox(
                                            badge = {
                                                if (bookmarks.isNotEmpty()) {
                                                    Badge(containerColor = ElectricCobalt) {
                                                        Text("${bookmarks.size}")
                                                    }
                                                }
                                            }
                                        ) {
                                            Icon(Icons.Filled.Bookmark, contentDescription = "Saved Articles")
                                        }
                                    }
                                    IconButton(
                                        onClick = { showNotificationsSheet = true },
                                        modifier = Modifier.testTag("top_notifications_button")
                                    ) {
                                        BadgedBox(
                                            badge = {
                                                if (notifications.isNotEmpty()) {
                                                    Badge(containerColor = ChelseaRoyalBlue) {
                                                        Text("${notifications.size}")
                                                    }
                                                }
                                            }
                                        ) {
                                            Icon(Icons.Filled.Notifications, contentDescription = "ONLYCFC Alerts")
                                        }
                                    }
                                },
                                colors = TopAppBarDefaults.topAppBarColors(
                                    containerColor = MaterialTheme.colorScheme.surface
                                )
                            )
                        }
                    },
                    bottomBar = {
                        if (!useRail && isPrimaryTab) {
                            Column {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                                NavigationBar(
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    windowInsets = WindowInsets.navigationBars
                                ) {
                                    MainTab.entries.forEach { tab ->
                                        val selected = currentRoute == tab.route
                                        NavigationBarItem(
                                            selected = selected,
                                            onClick = { navigateTopTab(tab.route) },
                                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                                            label = {
                                                Text(
                                                    text = tab.label,
                                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                                    maxLines = 1,
                                                    softWrap = false,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            },
                                            alwaysShowLabel = true,
                                            colors = NavigationBarItemDefaults.colors(
                                                selectedIconColor = ElectricCobalt,
                                                selectedTextColor = ElectricCobalt,
                                                unselectedIconColor = CoolSlate,
                                                unselectedTextColor = CoolSlate,
                                                indicatorColor = ChelseaBlueTint
                                            ),
                                            modifier = Modifier.testTag(tab.testTag)
                                        )
                                    }
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        OnlyCfcNavGraph(
                            navController = navController,
                            viewModel = viewModel,
                            isSignedIn = isSignedIn,
                            appPreferences = appPreferences,
                            communityPoints = communityPoints,
                            isAdmin = isAdmin,
                            userProfileState = userProfileState,
                            articlesState = articlesState,
                            matchesState = matchesState,
                            standingsState = standingsState,
                            competitionStandings = competitionStandings,
                            squadState = squadState,
                            selectedMatchDetail = selectedMatchDetail,
                            transfersState = transfersState,
                            postsState = postsState,
                            pollsState = pollsState,
                            likedPostIds = likedPostIds,
                            userPollVotes = userPollVotes,
                            activeCommentsState = activeCommentsState,
                            editorialConfig = editorialConfig,
                            matchPredictions = matchPredictions,
                            playerRatings = playerRatings,
                            reportsState = reportsState,
                            matchAiBriefState = matchAiBriefState,
                            adminDraftAiState = adminDraftAiState,
                            chelseaMediaGallery = chelseaMediaGallery,
                            bookmarkedIds = bookmarkedIds,
                            bookmarkCount = bookmarks.size,
                            notificationCount = notifications.size,
                            onOpenArticle = { activeArticle = it },
                            onOpenBookmarks = {
                                if (isSignedIn) {
                                    showBookmarksSheet = true
                                } else {
                                    signInPromptReason = "Sign in with Google to save and read your bookmarked Chelsea articles across devices."
                                }
                            },
                            onOpenNotifications = { showNotificationsSheet = true },
                            onOpenTacticianAi = { showTacticianAiSheet = true },
                            onReopenOnboarding = { showOnboardingModal = true },
                            onNavigateTab = ::navigateTopTab,
                            onRequestSignIn = { reason -> signInPromptReason = reason },
                            onRequireGuidelines = { onAccepted ->
                                if (appPreferences.communityGuidelinesAccepted) {
                                    onAccepted()
                                } else {
                                    pendingGuidelinesAction = onAccepted
                                }
                            },
                            onOpenDeleteAccount = {
                                deleteAccountError = null
                                showDeleteAccountDialog = true
                            },
                            onSignOut = {
                                signOutUser(credentialManager = credentialManager, scope = scope)
                            }
                        )
                    }
                }
            }
        }

        if (showSplash) {
            OnlyCfcSplashOverlay(onFinished = { showSplash = false })
        }
    }

    if (showOnboardingModal) {
        MyChelseaOnboardingDialog(
            initialFavoritePlayer = userProfile?.favoritePlayer.orEmpty(),
            initialPrefs = appPreferences,
            squadPlayers = squadPlayers,
            onComplete = { fav, topics, matchAlerts, transferAlerts ->
                viewModel.completeOnboarding(fav, topics, matchAlerts, transferAlerts)
                onboardingDismissedThisSession = true
                showOnboardingModal = false
            },
            onDismiss = {
                onboardingDismissedThisSession = true
                showOnboardingModal = false
            }
        )
    }

    if (showTacticianAiSheet) {
        TacticianAiSheet(
            history = aiChatHistory,
            streamState = aiChatStreamState,
            onSendQuestion = viewModel::sendSupporterAiQuestion,
            onClearChat = viewModel::clearSupporterAiChat,
            onDismiss = { showTacticianAiSheet = false }
        )
    }

    activeArticle?.let { article ->
        ArticleReaderSheet(
            article = article,
            isBookmarked = article.id in bookmarkedIds,
            fallbackPhotoUrl = chelseaMediaGallery.firstOrNull(),
            onToggleBookmark = {
                if (isSignedIn) {
                    viewModel.toggleBookmark(article, article.id in bookmarkedIds)
                } else {
                    signInPromptReason = "Sign in with Google to bookmark Chelsea news and tactical pieces."
                }
            },
            onDismiss = { activeArticle = null }
        )
    }

    if (showSearchSheet) {
        GlobalSearchSheet(
            articles = articles,
            matches = matchesList,
            players = squadPlayers,
            transfers = transfersList,
            posts = postsList,
            onSelectArticle = { activeArticle = it },
            onSelectMatch = { matchId -> navController.navigate(AppRoutes.matchDetail(matchId)) },
            onSelectPlayer = { playerId -> navController.navigate(AppRoutes.playerProfile(playerId)) },
            onNavigateTransfers = { navigateTopTab(AppRoutes.TRANSFERS) },
            onDismiss = { showSearchSheet = false }
        )
    }

    if (showBookmarksSheet) {
        BookmarksSheet(
            bookmarks = bookmarks,
            articles = articles,
            onOpenArticle = { activeArticle = it },
            onRemoveBookmark = { article -> viewModel.toggleBookmark(article, currentlySaved = true) },
            onDismiss = { showBookmarksSheet = false }
        )
    }

    if (showNotificationsSheet) {
        NotificationsSheet(
            notifications = notifications,
            onDismiss = { showNotificationsSheet = false }
        )
    }

    signInPromptReason?.let { reason ->
        SignInPromptSheet(
            reasonMessage = reason,
            onSignInSuccess = { signInPromptReason = null },
            onOpenPrivacyPolicy = { showPrivacyPolicyDialog = true },
            onDismiss = { signInPromptReason = null }
        )
    }

    if (showPrivacyPolicyDialog) {
        PrivacyPolicyDialog(onDismiss = { showPrivacyPolicyDialog = false })
    }

    pendingGuidelinesAction?.let { pendingAction ->
        CommunityGuidelinesDialog(
            requireAcceptance = true,
            onAcceptAndContinue = {
                viewModel.acceptCommunityGuidelines()
                val run = pendingAction
                pendingGuidelinesAction = null
                run()
            },
            onDismiss = { pendingGuidelinesAction = null }
        )
    }

    if (showDeleteAccountDialog) {
        DeleteAccountConfirmDialog(
            isDeleting = isDeletingAccount,
            errorMessage = deleteAccountError,
            onConfirmDelete = {
                deleteAccountError = null
                isDeletingAccount = true
                deleteFirebaseAccountWithReauth(
                    context = context,
                    credentialManager = credentialManager,
                    scope = scope,
                    onDeleteFirestoreData = { viewModel.deleteMyAccountFirestoreData() },
                    onSuccess = {
                        isDeletingAccount = false
                        showDeleteAccountDialog = false
                    },
                    onError = { msg ->
                        isDeletingAccount = false
                        deleteAccountError = msg
                    }
                )
            },
            onDismiss = { showDeleteAccountDialog = false }
        )
    }
}

@Composable
private fun OnlyCfcNavGraph(
    navController: NavHostController,
    viewModel: OnlyCfcViewModel,
    isSignedIn: Boolean,
    appPreferences: UserAppPreferences,
    communityPoints: Int,
    isAdmin: Boolean,
    userProfileState: UiState<com.example.data.model.UserProfile?>,
    articlesState: UiState<List<ArticleItem>>,
    matchesState: DataFeedState<List<com.example.data.model.MatchSummary>>,
    standingsState: DataFeedState<Map<String, List<com.example.data.model.LeagueRow>>>,
    competitionStandings: Map<String, DataFeedState<Map<String, List<com.example.data.model.LeagueRow>>>>,
    squadState: DataFeedState<List<com.example.data.model.SquadPlayer>>,
    selectedMatchDetail: DataFeedState<com.example.data.model.MatchSummary>,
    transfersState: UiState<List<com.example.data.model.TransferItem>>,
    postsState: UiState<List<CommunityPostItem>>,
    pollsState: UiState<List<PollItem>>,
    likedPostIds: Set<String>,
    userPollVotes: Map<String, Int>,
    activeCommentsState: UiState<List<com.example.data.model.CommentItem>>,
    editorialConfig: com.example.data.model.EditorialConfig,
    matchPredictions: List<com.example.data.model.MatchPredictionItem>,
    playerRatings: List<com.example.data.model.PlayerRatingItem>,
    reportsState: UiState<List<com.example.data.model.ReportItem>>,
    matchAiBriefState: com.example.data.repository.AiStreamState,
    adminDraftAiState: com.example.data.repository.AiStreamState,
    chelseaMediaGallery: List<String>,
    bookmarkedIds: Set<String>,
    bookmarkCount: Int,
    notificationCount: Int,
    onOpenArticle: (ArticleItem) -> Unit,
    onOpenBookmarks: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenTacticianAi: () -> Unit,
    onReopenOnboarding: () -> Unit,
    onNavigateTab: (String) -> Unit,
    onRequestSignIn: (String) -> Unit,
    onRequireGuidelines: (() -> Unit) -> Unit,
    onOpenDeleteAccount: () -> Unit,
    onSignOut: () -> Unit
) {
    val squadPlayers = (squadState as? DataFeedState.Ready)?.data.orEmpty()
    val userProfile = (userProfileState as? UiState.Success)?.data

    fun runProtectedAction(
        signInReason: String,
        requiresGuidelines: Boolean = false,
        block: () -> Unit
    ) {
        if (!isSignedIn) {
            onRequestSignIn(signInReason)
        } else if (requiresGuidelines) {
            onRequireGuidelines(block)
        } else {
            block()
        }
    }

    NavHost(
        navController = navController,
        startDestination = AppRoutes.HOME
    ) {
        composable(AppRoutes.HOME) {
            HomeScreen(
                articlesState = articlesState,
                matchesState = matchesState,
                standingsState = standingsState,
                transfersState = transfersState,
                postsState = postsState,
                editorialConfig = editorialConfig,
                userProfile = userProfile,
                myChelseaTopics = appPreferences.myChelseaTopics,
                communityPoints = communityPoints,
                bookmarkedIds = bookmarkedIds,
                onToggleBookmark = { article, currentlySaved ->
                    runProtectedAction("Sign in with Google to save articles to your bookmarks.") {
                        viewModel.toggleBookmark(article, currentlySaved)
                    }
                },
                onOpenArticle = onOpenArticle,
                onOpenMatch = { matchId -> navController.navigate(AppRoutes.matchDetail(matchId)) },
                onNavigateSection = onNavigateTab,
                onOpenCommunity = { navController.navigate(AppRoutes.COMMUNITY) },
                onOpenBookmarks = onOpenBookmarks,
                onOpenTacticianAi = onOpenTacticianAi,
                onRetryFeeds = viewModel::refreshFootballData,
                squadState = squadState,
                chelseaMediaGallery = chelseaMediaGallery,
                onOpenNewsCentre = { navController.navigate(AppRoutes.NEWS_CENTRE) },
                onSelectPlayer = { playerId -> navController.navigate(AppRoutes.playerProfile(playerId)) }
            )
        }
        composable(AppRoutes.MATCHES) {
            MatchesScreen(
                matchesState = matchesState,
                onOpenMatch = { matchId -> navController.navigate(AppRoutes.matchDetail(matchId)) },
                onRetry = viewModel::refreshFootballData,
                galleryPhotos = chelseaMediaGallery
            )
        }
        composable(AppRoutes.SQUAD) {
            SquadScreen(
                squadState = squadState,
                fanRatings = playerRatings,
                onSelectPlayer = { playerId -> navController.navigate(AppRoutes.playerProfile(playerId)) },
                onRetry = viewModel::refreshFootballData
            )
        }
        composable(AppRoutes.TRANSFERS) {
            val allArticles = (articlesState as? UiState.Success)?.data.orEmpty()
            TransfersScreen(
                transfersState = transfersState,
                transferArticles = allArticles.filter {
                    NewsCategory.matchesFilter(it.category, NewsCategory.TRANSFERS.code)
                },
                bookmarkedIds = bookmarkedIds,
                onOpenArticle = onOpenArticle,
                onToggleBookmark = { article, currentlySaved ->
                    runProtectedAction("Sign in with Google to save articles to your bookmarks.") {
                        viewModel.toggleBookmark(article, currentlySaved)
                    }
                }
            )
        }
        composable(AppRoutes.STANDINGS) {
            StandingsScreen(
                standingsState = standingsState,
                competitionStandings = competitionStandings,
                matchesState = matchesState,
                onSelectCompetition = viewModel::loadCompetitionStandings,
                onOpenMatch = { matchId -> navController.navigate(AppRoutes.matchDetail(matchId)) },
                onRetry = viewModel::refreshFootballData
            )
        }
        composable(AppRoutes.NEWS_CENTRE) {
            NewsCentreScreen(
                articlesState = articlesState,
                bookmarkedIds = bookmarkedIds,
                chelseaMediaGallery = chelseaMediaGallery,
                onToggleBookmark = { article, currentlySaved ->
                    runProtectedAction("Sign in with Google to save articles to your bookmarks.") {
                        viewModel.toggleBookmark(article, currentlySaved)
                    }
                },
                onOpenArticle = onOpenArticle,
                onBack = { navController.popBackStack() }
            )
        }
        composable(AppRoutes.MORE) {
            MoreScreen(
                userProfileState = userProfileState,
                appPreferences = appPreferences,
                communityPoints = communityPoints,
                isAdmin = isAdmin,
                bookmarkCount = bookmarkCount,
                notificationCount = notificationCount,
                onToggleTheme = viewModel::toggleDarkTheme,
                onSaveProfile = { name, fav, notif ->
                    runProtectedAction("Sign in with Google to save your supporter profile.") {
                        viewModel.updateProfile(name, fav, notif)
                    }
                },
                onUpdateTopics = viewModel::updateMyChelseaTopics,
                onUpdateAlertPrefs = viewModel::updateAlertPreferences,
                onReopenOnboarding = onReopenOnboarding,
                onClearCache = viewModel::clearLocalFeedCache,
                onOpenCommunity = { navController.navigate(AppRoutes.COMMUNITY) },
                onOpenTacticianAi = onOpenTacticianAi,
                onOpenAdmin = { navController.navigate(AppRoutes.ADMIN) },
                onOpenBookmarks = onOpenBookmarks,
                onOpenNotifications = onOpenNotifications,
                onSignOut = onSignOut,
                isSignedIn = isSignedIn,
                onOpenSignIn = {
                    onRequestSignIn("Sign in with Google to unlock The Shed End community, bookmarks, predictions, and supporter points.")
                },
                onDeleteAccount = onOpenDeleteAccount
            )
        }
        composable(
            route = AppRoutes.MATCH_DETAIL,
            arguments = listOf(navArgument("matchId") { type = NavType.StringType })
        ) { entry ->
            val matchId = Uri.decode(entry.arguments?.getString("matchId").orEmpty())
            MatchDetailScreen(
                matchId = matchId,
                matchState = selectedMatchDetail,
                squadPlayers = squadPlayers,
                predictions = matchPredictions,
                playerRatings = playerRatings,
                aiBriefState = matchAiBriefState,
                currentUserId = viewModel.currentUserId,
                onLoadMatch = viewModel::loadMatchDetail,
                onGenerateAiBrief = viewModel::generateMatchTacticalBrief,
                onSavePrediction = { mId, home, away ->
                    runProtectedAction(
                        signInReason = "Sign in with Google to enter Predict & Win and earn supporter points.",
                        requiresGuidelines = true
                    ) {
                        viewModel.saveMatchPrediction(mId, home, away)
                    }
                },
                onSavePlayerRating = { mId, pId, pName, rating ->
                    runProtectedAction(
                        signInReason = "Sign in with Google to submit official Fan Player Ratings.",
                        requiresGuidelines = true
                    ) {
                        viewModel.savePlayerRating(mId, pId, pName, rating)
                    }
                },
                onBack = { navController.popBackStack() },
                galleryPhotos = chelseaMediaGallery
            )
        }
        composable(
            route = AppRoutes.PLAYER_PROFILE,
            arguments = listOf(navArgument("playerId") { type = NavType.StringType })
        ) { entry ->
            val playerId = Uri.decode(entry.arguments?.getString("playerId").orEmpty())
            val player = squadPlayers.firstOrNull { it.id == playerId }
            PlayerProfileScreen(
                player = player,
                allPlayers = squadPlayers,
                fanRatings = playerRatings,
                onBack = { navController.popBackStack() }
            )
        }
        composable(AppRoutes.COMMUNITY) {
            CommunityScreen(
                postsState = postsState,
                pollsState = pollsState,
                likedPostIds = likedPostIds,
                userPollVotes = userPollVotes,
                activeCommentsState = activeCommentsState,
                communityPoints = communityPoints,
                onCreatePost = { title, body, tag, onDone ->
                    runProtectedAction(
                        signInReason = "Sign in with Google to publish posts in The Shed End.",
                        requiresGuidelines = true
                    ) {
                        viewModel.createCommunityPost(title, body, tag, onDone)
                    }
                },
                onToggleLike = { post, liked ->
                    runProtectedAction("Sign in with Google to like supporter threads.") {
                        viewModel.togglePostLike(post, liked)
                    }
                },
                onOpenComments = { post -> viewModel.observeCommentsForPost(post.id) },
                onAddComment = { post, body, replyTo, onDone ->
                    runProtectedAction(
                        signInReason = "Sign in with Google to reply to supporter threads.",
                        requiresGuidelines = true
                    ) {
                        viewModel.addComment(post, body, replyTo, onDone)
                    }
                },
                onCastVote = { poll, idx ->
                    runProtectedAction("Sign in with Google to vote in supporter polls.") {
                        viewModel.castVote(poll, idx)
                    }
                },
                onSubmitReport = { type, id, parentId, snippet, reason, onDone ->
                    runProtectedAction("Sign in with Google to submit moderation reports.") {
                        viewModel.submitReport(type, id, parentId, snippet, reason, onDone)
                    }
                },
                onOpenTacticianAi = onOpenTacticianAi,
                isSignedIn = isSignedIn,
                onRequestSignIn = onRequestSignIn,
                onBack = { navController.popBackStack() }
            )
        }
        composable(AppRoutes.ADMIN) {
            AdminDashboardScreen(
                isAdmin = isAdmin,
                articlesState = articlesState,
                transfersState = transfersState,
                pollsState = pollsState,
                postsState = postsState,
                reportsState = reportsState,
                activeCommentsState = activeCommentsState,
                adminDraftAiState = adminDraftAiState,
                editorialConfig = editorialConfig,
                onGenerateAiDraft = viewModel::generateAdminArticleDraft,
                onClearAiDraft = viewModel::clearAdminArticleDraftState,
                onSaveArticle = viewModel::adminSaveArticle,
                onDeleteArticle = viewModel::adminDeleteArticle,
                onSaveTransfer = viewModel::adminSaveTransfer,
                onDeleteTransfer = viewModel::adminDeleteTransfer,
                onCreatePoll = viewModel::adminCreatePoll,
                onTogglePollActive = viewModel::adminTogglePollActive,
                onInspectPostComments = { postId -> viewModel.observeCommentsForPost(postId, includeHidden = true) },
                onModerateComment = viewModel::adminModerateComment,
                onModeratePost = viewModel::adminModeratePost,
                onDeletePost = viewModel::adminDeletePost,
                onResolveReport = viewModel::adminResolveReport,
                onSaveEditorialConfig = viewModel::adminSaveEditorialConfig,
                onSaveMatchOverride = viewModel::adminSaveMatchOverride,
                onSavePlayerOverride = viewModel::adminSavePlayerOverride,
                onPublishNotification = viewModel::adminPublishNotification,
                onSeedDemoContent = viewModel::adminSeedDemoContent,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
