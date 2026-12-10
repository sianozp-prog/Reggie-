package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.OnlyCfcPreferencesStore
import com.example.data.local.UserAppPreferences
import com.example.data.model.ArticleItem
import com.example.data.model.BookmarkItem
import com.example.data.model.CommentItem
import com.example.data.model.CommunityPostItem
import com.example.data.model.DataFeedState
import com.example.data.model.EditorialConfig
import com.example.data.model.LeagueRow
import com.example.data.model.MatchOverrideItem
import com.example.data.model.MatchPredictionItem
import com.example.data.model.MatchSummary
import com.example.data.model.NotificationItem
import com.example.data.model.PlayerRatingItem
import com.example.data.model.PlayerStatOverrideItem
import com.example.data.model.PollItem
import com.example.data.model.ReportItem
import com.example.data.model.SquadPlayer
import com.example.data.model.TransferItem
import com.example.data.model.UserProfile
import com.example.data.repository.AiChatTurn
import com.example.data.repository.AiStreamState
import com.example.data.repository.ChelseaMediaBundle
import com.example.data.repository.DemoEditorialCatalog
import com.example.data.repository.FootballDataRepository
import com.example.data.repository.GeminiAiRepository
import com.example.data.repository.OnlyCfcRepository
import com.example.data.repository.SportsMediaRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@OptIn(ExperimentalCoroutinesApi::class)
class OnlyCfcViewModel(
    private val repo: OnlyCfcRepository,
    private val footballRepo: FootballDataRepository,
    val currentUserId: String,
    private val isBootstrappedOwnerEmail: Boolean,
    private val prefsStore: OnlyCfcPreferencesStore? = null,
    private val aiRepo: GeminiAiRepository = GeminiAiRepository(),
    private val mediaRepo: SportsMediaRepository = SportsMediaRepository()
) : ViewModel() {

    private val fallbackPrefs = MutableStateFlow(UserAppPreferences())

    val appPreferences: StateFlow<UserAppPreferences> = (prefsStore?.preferencesFlow ?: fallbackPrefs)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UserAppPreferences()
        )

    val darkTheme: StateFlow<Boolean> = appPreferences
        .map { it.darkTheme }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), true)

    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

    private val _matchesState = MutableStateFlow<DataFeedState<List<MatchSummary>>>(DataFeedState.Loading)
    val matchesState: StateFlow<DataFeedState<List<MatchSummary>>> = _matchesState.asStateFlow()

    private val _standingsState = MutableStateFlow<DataFeedState<Map<String, List<LeagueRow>>>>(DataFeedState.Loading)
    val standingsState: StateFlow<DataFeedState<Map<String, List<LeagueRow>>>> = _standingsState.asStateFlow()

    private val _competitionStandings = MutableStateFlow<Map<String, DataFeedState<Map<String, List<LeagueRow>>>>>(
        mapOf("PL" to DataFeedState.Loading)
    )
    val competitionStandings: StateFlow<Map<String, DataFeedState<Map<String, List<LeagueRow>>>>> = _competitionStandings.asStateFlow()

    private val _squadState = MutableStateFlow<DataFeedState<List<SquadPlayer>>>(DataFeedState.Loading)
    val squadState: StateFlow<DataFeedState<List<SquadPlayer>>> = _squadState.asStateFlow()

    private val _selectedMatchDetail = MutableStateFlow<DataFeedState<MatchSummary>>(DataFeedState.Loading)
    val selectedMatchDetail: StateFlow<DataFeedState<MatchSummary>> = _selectedMatchDetail.asStateFlow()
    private val activeMatchDetailId = MutableStateFlow<String?>(null)

    private val _chelseaMediaGallery = MutableStateFlow<List<String>>(emptyList())
    val chelseaMediaGallery: StateFlow<List<String>> = _chelseaMediaGallery.asStateFlow()

    @Volatile
    private var cachedMediaBundle = ChelseaMediaBundle()

    private val _userPollVotes = MutableStateFlow<Map<String, Int>>(emptyMap())
    val userPollVotes: StateFlow<Map<String, Int>> = _userPollVotes.asStateFlow()

    private val _activeComments = MutableStateFlow<UiState<List<CommentItem>>>(UiState.Loading)
    val activeComments: StateFlow<UiState<List<CommentItem>>> = _activeComments.asStateFlow()
    private var commentsJob: Job? = null

    private val _matchAiBriefState = MutableStateFlow<AiStreamState>(AiStreamState.Idle)
    val matchAiBriefState: StateFlow<AiStreamState> = _matchAiBriefState.asStateFlow()

    private val _aiChatHistory = MutableStateFlow<List<AiChatTurn>>(emptyList())
    val aiChatHistory: StateFlow<List<AiChatTurn>> = _aiChatHistory.asStateFlow()

    private val _aiChatStreamState = MutableStateFlow<AiStreamState>(AiStreamState.Idle)
    val aiChatStreamState: StateFlow<AiStreamState> = _aiChatStreamState.asStateFlow()

    private val _adminDraftAiState = MutableStateFlow<AiStreamState>(AiStreamState.Idle)
    val adminDraftAiState: StateFlow<AiStreamState> = _adminDraftAiState.asStateFlow()

    val isSignedIn: Boolean
        get() = currentUserId.isNotBlank()

    val userProfile: StateFlow<UiState<UserProfile?>> = if (isSignedIn) {
        repo.observeUserProfile(currentUserId).toUiStateFlow("Failed to load profile")
    } else {
        MutableStateFlow<UiState<UserProfile?>>(UiState.Success(null)).asStateFlow()
    }

    val isAdmin: StateFlow<Boolean> = userProfile
        .map { state ->
            when {
                !isSignedIn -> false
                state is UiState.Success -> state.data?.role == "admin" || isBootstrappedOwnerEmail
                else -> isBootstrappedOwnerEmail
            }
        }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            isSignedIn && isBootstrappedOwnerEmail
        )

    val bookmarks: StateFlow<UiState<List<BookmarkItem>>> = if (isSignedIn) {
        repo.observeBookmarks(currentUserId).toUiStateFlow("Failed to load saved articles")
    } else {
        MutableStateFlow<UiState<List<BookmarkItem>>>(UiState.Success(emptyList())).asStateFlow()
    }

    val articles: StateFlow<UiState<List<ArticleItem>>> = repo.observeArticles()
        .map { list -> list.ifEmpty { DemoEditorialCatalog.demoArticles } }
        .toUiStateFlow("Failed to load Chelsea news")

    val transfers: StateFlow<UiState<List<TransferItem>>> = repo.observeTransfers()
        .map { list -> list.ifEmpty { DemoEditorialCatalog.demoTransfers } }
        .toUiStateFlow("Failed to load transfer updates")

    val polls: StateFlow<UiState<List<PollItem>>> = repo.observePolls()
        .map { list -> list.ifEmpty { DemoEditorialCatalog.demoPolls } }
        .toUiStateFlow("Failed to load fan polls")

    val communityPosts: StateFlow<UiState<List<CommunityPostItem>>> = repo.observeCommunityPosts()
        .map { list -> list.ifEmpty { DemoEditorialCatalog.demoPosts } }
        .toUiStateFlow("Failed to load community discussions")

    val likedPostIds: StateFlow<Set<String>> = if (isSignedIn) {
        repo.observeLikedPostIds(currentUserId)
            .catch { e ->
                val fs = findFirestoreException(e)
                if (fs == null && e is CancellationException) throw e
                emit(emptySet())
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptySet())
    } else {
        MutableStateFlow(emptySet<String>()).asStateFlow()
    }

    val notifications: StateFlow<UiState<List<NotificationItem>>> = repo.observeNotifications()
        .map { list -> list.ifEmpty { DemoEditorialCatalog.demoNotifications } }
        .toUiStateFlow("Failed to load alerts")

    val editorialConfig: StateFlow<EditorialConfig> = repo.observeEditorialConfig()
        .map { it ?: DemoEditorialCatalog.demoEditorialConfig }
        .catch { e ->
            val fs = findFirestoreException(e)
            if (fs == null && e is CancellationException) throw e
            emit(DemoEditorialCatalog.demoEditorialConfig)
        }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            DemoEditorialCatalog.demoEditorialConfig
        )

    val matchOverrides: StateFlow<List<MatchOverrideItem>> = repo.observeMatchOverrides()
        .catch { e ->
            val fs = findFirestoreException(e)
            if (fs == null && e is CancellationException) throw e
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

    val playerStatOverrides: StateFlow<List<PlayerStatOverrideItem>> = repo.observePlayerStatOverrides()
        .catch { e ->
            val fs = findFirestoreException(e)
            if (fs == null && e is CancellationException) throw e
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

    val matchPredictions: StateFlow<List<MatchPredictionItem>> = repo.observeMatchPredictions()
        .catch { e ->
            val fs = findFirestoreException(e)
            if (fs == null && e is CancellationException) throw e
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

    val playerRatings: StateFlow<List<PlayerRatingItem>> = repo.observePlayerRatings()
        .catch { e ->
            val fs = findFirestoreException(e)
            if (fs == null && e is CancellationException) throw e
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

    // Non-monetary Predict & Win + Community supporter points
    val communityPoints: StateFlow<Int> = combine(
        matchPredictions,
        matchesState,
        communityPosts,
        userPollVotes
    ) { preds, matchesFeed, postsState, votes ->
        val matchesById = (matchesFeed as? DataFeedState.Ready)?.data?.associateBy { it.id }.orEmpty()
        val myPreds = preds.filter { it.userId == currentUserId }
        val predictionPoints = myPreds.sumOf { pred ->
            val match = matchesById[pred.matchId]
            val actualHome = match?.homeScore
            val actualAway = match?.awayScore
            if (match != null && match.isFinished && actualHome != null && actualAway != null) {
                when {
                    pred.homeGoals.toInt() == actualHome && pred.awayGoals.toInt() == actualAway -> 30
                    Integer.compare(pred.homeGoals.toInt(), pred.awayGoals.toInt()) ==
                        Integer.compare(actualHome, actualAway) -> 10
                    else -> 5
                }
            } else {
                5
            }
        }
        val myPostsCount = (postsState as? UiState.Success)?.data?.count { it.authorId == currentUserId && !it.demoData } ?: 0
        val votesCount = votes.size
        predictionPoints + (myPostsCount * 3) + (votesCount * 2)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), 0)

    val reports: StateFlow<UiState<List<ReportItem>>> = if (isSignedIn) {
        isAdmin
            .flatMapLatest { admin ->
                repo.observeReports(isAdmin = admin, userId = currentUserId)
            }
            .toUiStateFlow("Failed to load reports")
    } else {
        MutableStateFlow<UiState<List<ReportItem>>>(UiState.Success(emptyList())).asStateFlow()
    }

    init {
        if (isSignedIn) {
            viewModelScope.launch {
                repo.ensureUserProfile()
            }
            viewModelScope.launch {
                polls.collect { state ->
                    if (state is UiState.Success) {
                        val ids = state.data.filter { !it.demoData }.map { it.id }
                        if (ids.isNotEmpty()) {
                            _userPollVotes.value = repo.getUserPollVotes(ids, currentUserId)
                        }
                    }
                }
            }
        }
        refreshFootballData()
        viewModelScope.launch {
            while (true) {
                delay(45_000L)
                val matches = (_matchesState.value as? DataFeedState.Ready)?.data.orEmpty()
                val activeDetail = (_selectedMatchDetail.value as? DataFeedState.Ready)?.data
                val hasLiveMatch = matches.any { it.isLive } || activeDetail?.isLive == true
                if (hasLiveMatch) {
                    val refreshed = footballRepo.fetchMatches(matchOverrides.value)
                    _matchesState.value = enrichMatchFeed(refreshed)
                    val detailId = activeMatchDetailId.value
                    if (!detailId.isNullOrBlank() && activeDetail?.id == detailId && activeDetail.isLive) {
                        val updatedDetail = footballRepo.fetchMatchDetail(detailId, matchOverrides.value)
                        if (updatedDetail is DataFeedState.Ready) {
                            val bundle = ensureMediaBundle()
                            val enriched = mediaRepo.enrichMatchPhotos(listOf(updatedDetail.data), bundle).firstOrNull() ?: updatedDetail.data
                            _selectedMatchDetail.value = updatedDetail.copy(data = enriched)
                        }
                    }
                }
            }
        }
        viewModelScope.launch(Dispatchers.IO) {
            matchOverrides.collect { overrides ->
                val raw = footballRepo.fetchMatches(overrides)
                _matchesState.value = enrichMatchFeed(raw)
            }
        }
        viewModelScope.launch(Dispatchers.IO) {
            playerStatOverrides.collect { overrides ->
                val raw = footballRepo.fetchSquad(overrides)
                _squadState.value = raw
                if (raw is DataFeedState.Ready) {
                    val bundle = ensureMediaBundle()
                    val enriched = mediaRepo.enrichSquadPhotos(raw.data, bundle)
                    _squadState.value = raw.copy(data = enriched)
                }
            }
        }
    }

    fun toggleDarkTheme() {
        val next = !darkTheme.value
        viewModelScope.launch {
            if (prefsStore != null) {
                prefsStore.setDarkTheme(next)
            } else {
                fallbackPrefs.value = fallbackPrefs.value.copy(darkTheme = next)
            }
        }
    }

    fun completeOnboarding(
        favoritePlayer: String,
        topics: Set<String>,
        matchdayAlerts: Boolean,
        transferAlerts: Boolean
    ) {
        viewModelScope.launch {
            if (prefsStore != null) {
                prefsStore.setMyChelseaTopics(topics)
                prefsStore.setAlertPreferences(matchdayAlerts, transferAlerts)
                prefsStore.setOnboardingCompleted(true)
            } else {
                fallbackPrefs.value = fallbackPrefs.value.copy(
                    myChelseaTopics = topics,
                    matchdayAlerts = matchdayAlerts,
                    transferAlerts = transferAlerts,
                    onboardingCompleted = true
                )
            }
            if (isSignedIn) {
                val currentName = (userProfile.value as? UiState.Success)?.data?.displayName
                    ?.takeIf { it.isNotBlank() } ?: "Chelsea Supporter"
                repo.updateUserProfile(currentName, favoritePlayer.takeIf { it.isNotBlank() }, matchdayAlerts)
            }
            _snackbarEvents.tryEmit("My Chelsea feed personalized")
        }
    }

    fun acceptCommunityGuidelines() {
        viewModelScope.launch {
            if (prefsStore != null) {
                prefsStore.setCommunityGuidelinesAccepted(true)
            } else {
                fallbackPrefs.value = fallbackPrefs.value.copy(communityGuidelinesAccepted = true)
            }
        }
    }

    suspend fun deleteMyAccountFirestoreData(): Result<Unit> {
        val result = repo.deleteMyAccountData()
        if (result.isSuccess) {
            prefsStore?.clearFeedCache()
        }
        return result
    }

    fun updateMyChelseaTopics(topics: Set<String>) {
        viewModelScope.launch {
            if (prefsStore != null) {
                prefsStore.setMyChelseaTopics(topics)
            } else {
                fallbackPrefs.value = fallbackPrefs.value.copy(myChelseaTopics = topics)
            }
            _snackbarEvents.tryEmit("My Chelsea topics updated")
        }
    }

    fun updateAlertPreferences(matchdayAlerts: Boolean, transferAlerts: Boolean) {
        viewModelScope.launch {
            if (prefsStore != null) {
                prefsStore.setAlertPreferences(matchdayAlerts, transferAlerts)
            } else {
                fallbackPrefs.value = fallbackPrefs.value.copy(
                    matchdayAlerts = matchdayAlerts,
                    transferAlerts = transferAlerts
                )
            }
            _snackbarEvents.tryEmit("Alert settings updated")
        }
    }

    fun clearLocalFeedCache() {
        viewModelScope.launch {
            prefsStore?.clearFeedCache()
            _snackbarEvents.tryEmit("Local feed cache cleared")
            refreshFootballData()
        }
    }

    private suspend fun ensureMediaBundle(): ChelseaMediaBundle {
        val current = cachedMediaBundle
        if (current.playerPhotosByName.isNotEmpty() || current.galleryPhotos.isNotEmpty()) {
            return current
        }
        val fetched = runCatching { mediaRepo.fetchChelseaMediaBundle() }.getOrDefault(ChelseaMediaBundle())
        cachedMediaBundle = fetched
        if (fetched.galleryPhotos.isNotEmpty()) {
            _chelseaMediaGallery.value = fetched.galleryPhotos
        }
        return fetched
    }

    private fun enrichMatchFeed(raw: DataFeedState<List<MatchSummary>>): DataFeedState<List<MatchSummary>> {
        if (raw !is DataFeedState.Ready) return raw
        val bundle = cachedMediaBundle
        if (bundle.eventPhotos.isEmpty() && bundle.galleryPhotos.isEmpty()) return raw
        return raw.copy(data = mediaRepo.enrichMatchPhotos(raw.data, bundle))
    }

    fun loadCompetitionStandings(competitionCode: String, forceRefresh: Boolean = false) {
        if (!forceRefresh && _competitionStandings.value[competitionCode] is DataFeedState.Ready) {
            return
        }
        viewModelScope.launch {
            _competitionStandings.value = _competitionStandings.value + (competitionCode to DataFeedState.Loading)
            val result = footballRepo.fetchStandings(competitionCode)
            _competitionStandings.value = _competitionStandings.value + (competitionCode to result)
            if (competitionCode == "PL") {
                _standingsState.value = result
            }
        }
    }

    fun refreshFootballData() {
        viewModelScope.launch(Dispatchers.IO) {
            _matchesState.value = DataFeedState.Loading
            _standingsState.value = DataFeedState.Loading
            _competitionStandings.value = _competitionStandings.value + ("PL" to DataFeedState.Loading)
            _squadState.value = DataFeedState.Loading
            coroutineScope {
                val bundleDeferred = async {
                    runCatching { mediaRepo.fetchChelseaMediaBundle() }.getOrDefault(ChelseaMediaBundle())
                }
                val matchesDeferred = async { footballRepo.fetchMatches(matchOverrides.value) }
                val standingsDeferred = async { footballRepo.fetchStandings("PL") }
                val clStandingsDeferred = async { footballRepo.fetchStandings("CL") }
                val squadDeferred = async { footballRepo.fetchSquad(playerStatOverrides.value) }

                val rawMatches = matchesDeferred.await()
                val rawStandings = standingsDeferred.await()
                val rawClStandings = clStandingsDeferred.await()
                val rawSquad = squadDeferred.await()
                val bundle = bundleDeferred.await()

                cachedMediaBundle = bundle
                if (bundle.galleryPhotos.isNotEmpty()) {
                    _chelseaMediaGallery.value = bundle.galleryPhotos
                }

                _standingsState.value = rawStandings
                _competitionStandings.value = _competitionStandings.value + mapOf(
                    "PL" to rawStandings,
                    "CL" to rawClStandings
                )
                _matchesState.value = if (rawMatches is DataFeedState.Ready) {
                    rawMatches.copy(data = mediaRepo.enrichMatchPhotos(rawMatches.data, bundle))
                } else {
                    rawMatches
                }
                _squadState.value = rawSquad
                if (rawSquad is DataFeedState.Ready) {
                    val enrichedSquad = mediaRepo.enrichSquadPhotos(rawSquad.data, bundle)
                    _squadState.value = rawSquad.copy(data = enrichedSquad)
                }
            }
        }
    }

    fun loadMatchDetail(matchId: String) {
        activeMatchDetailId.value = matchId
        viewModelScope.launch {
            _matchAiBriefState.value = AiStreamState.Idle
            _selectedMatchDetail.value = DataFeedState.Loading
            val detail = footballRepo.fetchMatchDetail(matchId, matchOverrides.value)
            if (detail is DataFeedState.Ready) {
                val bundle = ensureMediaBundle()
                val enriched = mediaRepo.enrichMatchPhotos(listOf(detail.data), bundle).firstOrNull() ?: detail.data
                _selectedMatchDetail.value = detail.copy(data = enriched)
            } else {
                _selectedMatchDetail.value = detail
            }
        }
    }

    fun generateMatchTacticalBrief(match: MatchSummary) {
        val chelseaRow = (_standingsState.value as? DataFeedState.Ready)
            ?.data
            ?.get("TOTAL")
            ?.firstOrNull { it.isChelsea }
        viewModelScope.launch {
            _matchAiBriefState.value = AiStreamState.Loading
            try {
                val fullText = aiRepo.streamMatchTacticalBrief(match, chelseaRow) { partial ->
                    _matchAiBriefState.value = AiStreamState.Streaming(partial)
                }
                _matchAiBriefState.value = if (fullText.isNotBlank()) {
                    AiStreamState.Success(fullText)
                } else {
                    AiStreamState.Error("Gemini returned an empty tactical brief.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI match brief timed out", e)
                _matchAiBriefState.value = AiStreamState.Error("Tactical brief timed out. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI match brief failed", e)
                _matchAiBriefState.value = AiStreamState.Error(e.localizedMessage ?: "Unable to generate tactical brief.")
            }
        }
    }

    fun sendSupporterAiQuestion(question: String) {
        val trimmed = question.trim()
        if (trimmed.isBlank()) return

        val priorHistory = _aiChatHistory.value
        _aiChatHistory.value = priorHistory + AiChatTurn(isUser = true, text = trimmed)
        _aiChatStreamState.value = AiStreamState.Loading

        val matches = (_matchesState.value as? DataFeedState.Ready)?.data.orEmpty()
        val nextMatch = matches.firstOrNull { it.isLive } ?: matches.filter { it.isUpcoming }.minByOrNull { it.utcDateIso }
        val latestMatch = matches.filter { it.isFinished }.maxByOrNull { it.utcDateIso }
        val chelseaRow = (_standingsState.value as? DataFeedState.Ready)?.data?.get("TOTAL")?.firstOrNull { it.isChelsea }

        val contextSummary = buildString {
            chelseaRow?.let {
                appendLine("Premier League Table: Chelsea #${it.position}, ${it.points} pts (W${it.won} D${it.draw} L${it.lost}, GD ${it.goalDifference}).")
            }
            nextMatch?.let {
                appendLine("Next/Live Match: ${it.homeTeamName} vs ${it.awayTeamName} (${it.competitionName}, ${it.status}, kickoff ${it.utcDateIso}).")
            }
            latestMatch?.let {
                appendLine("Latest Result: ${it.homeTeamName} ${it.homeScore ?: "-"}:${it.awayScore ?: "-"} ${it.awayTeamName} (${it.competitionName}).")
            }
        }

        viewModelScope.launch {
            try {
                val reply = aiRepo.streamSupporterChat(
                    userMessage = trimmed,
                    history = priorHistory,
                    chelseaContext = contextSummary
                ) { partial ->
                    _aiChatStreamState.value = AiStreamState.Streaming(partial)
                }
                if (reply.isNotBlank()) {
                    _aiChatHistory.value = _aiChatHistory.value + AiChatTurn(isUser = false, text = reply)
                    _aiChatStreamState.value = AiStreamState.Success(reply)
                } else {
                    _aiChatStreamState.value = AiStreamState.Error("Gemini returned an empty reply.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI chat timed out", e)
                _aiChatStreamState.value = AiStreamState.Error("Request timed out. Please retry.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI chat failed", e)
                _aiChatStreamState.value = AiStreamState.Error(e.localizedMessage ?: "Failed to reach Gemini AI.")
            }
        }
    }

    fun clearSupporterAiChat() {
        _aiChatHistory.value = emptyList()
        _aiChatStreamState.value = AiStreamState.Idle
    }

    fun generateAdminArticleDraft(rawNotes: String, category: String) {
        if (rawNotes.trim().length < 5) {
            _adminDraftAiState.value = AiStreamState.Error("Enter at least a short sentence of editorial notes first.")
            return
        }
        viewModelScope.launch {
            _adminDraftAiState.value = AiStreamState.Loading
            try {
                val draft = aiRepo.streamAdminArticleDraft(rawNotes, category) { partial ->
                    _adminDraftAiState.value = AiStreamState.Streaming(partial)
                }
                _adminDraftAiState.value = if (draft.isNotBlank()) {
                    AiStreamState.Success(draft)
                } else {
                    AiStreamState.Error("Empty editorial draft returned.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Admin AI draft timed out", e)
                _adminDraftAiState.value = AiStreamState.Error("Editorial draft timed out. Try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Admin AI draft failed", e)
                _adminDraftAiState.value = AiStreamState.Error(e.localizedMessage ?: "Editorial draft failed.")
            }
        }
    }

    fun clearAdminArticleDraftState() {
        _adminDraftAiState.value = AiStreamState.Idle
    }

    fun observeCommentsForPost(postId: String, includeHidden: Boolean = false) {
        commentsJob?.cancel()
        if (postId.startsWith("demo_")) {
            _activeComments.value = UiState.Success(emptyList())
            return
        }
        _activeComments.value = UiState.Loading
        commentsJob = viewModelScope.launch {
            repo.observeComments(postId, includeHidden = includeHidden)
                .map<List<CommentItem>, UiState<List<CommentItem>>> { UiState.Success(it) }
                .catch { error ->
                    val fsErr = findFirestoreException(error)
                    if (fsErr == null && error is CancellationException) throw error
                    emit(UiState.Error((fsErr ?: error).localizedMessage ?: "Failed to load comments"))
                }
                .collect { _activeComments.value = it }
        }
    }

    fun toggleBookmark(article: ArticleItem, currentlySaved: Boolean) {
        viewModelScope.launch {
            val res = repo.toggleBookmark(article, currentlySaved)
            emitResultToast(
                res,
                if (currentlySaved) "Removed from saved articles" else "Saved to bookmarks"
            )
        }
    }

    fun updateProfile(displayName: String, favoritePlayer: String?, notificationsEnabled: Boolean) {
        viewModelScope.launch {
            val res = repo.updateUserProfile(displayName, favoritePlayer, notificationsEnabled)
            emitResultToast(res, "Profile preferences updated")
        }
    }

    fun createCommunityPost(title: String, body: String, topicTag: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            val res = repo.createCommunityPost(title, body, topicTag)
            if (res.isSuccess) {
                _snackbarEvents.tryEmit("Discussion thread posted")
                onSuccess()
            } else {
                _snackbarEvents.tryEmit(res.exceptionOrNull()?.localizedMessage ?: "Could not publish post")
            }
        }
    }

    fun togglePostLike(post: CommunityPostItem, currentlyLiked: Boolean) {
        if (post.demoData && post.id.startsWith("demo_")) {
            _snackbarEvents.tryEmit("Sample preview post — create or seed live posts in Admin Control Room to interact.")
            return
        }
        viewModelScope.launch {
            val res = repo.togglePostLike(post, currentlyLiked)
            if (res.isFailure) {
                _snackbarEvents.tryEmit(res.exceptionOrNull()?.localizedMessage ?: "Could not update like")
            }
        }
    }

    fun addComment(post: CommunityPostItem, body: String, replyToAuthor: String? = null, onSuccess: () -> Unit) {
        if (post.demoData && post.id.startsWith("demo_")) {
            _snackbarEvents.tryEmit("Sample preview post — seed live posts in Admin Control Room to comment.")
            return
        }
        viewModelScope.launch {
            val res = repo.addComment(post, body, replyToAuthor)
            if (res.isSuccess) {
                _snackbarEvents.tryEmit(if (replyToAuthor != null) "Reply to $replyToAuthor posted" else "Comment posted")
                onSuccess()
            } else {
                _snackbarEvents.tryEmit(res.exceptionOrNull()?.localizedMessage ?: "Failed to post reply")
            }
        }
    }

    fun castVote(poll: PollItem, optionIndex: Int) {
        if (poll.demoData && poll.id.startsWith("demo_")) {
            _snackbarEvents.tryEmit("Sample poll — seed or create a live poll in Admin Control Room to vote.")
            return
        }
        viewModelScope.launch {
            val res = repo.castPollVote(poll, optionIndex)
            if (res.isSuccess) {
                _userPollVotes.value = _userPollVotes.value + (poll.id to optionIndex)
                _snackbarEvents.tryEmit("Vote recorded (+2 Community pts)")
            } else {
                _snackbarEvents.tryEmit(res.exceptionOrNull()?.localizedMessage ?: "Unable to submit vote")
            }
        }
    }

    fun submitReport(
        targetType: String,
        targetId: String,
        parentPostId: String?,
        snippet: String,
        reason: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            val res = repo.submitReport(targetType, targetId, parentPostId, snippet, reason)
            if (res.isSuccess) {
                _snackbarEvents.tryEmit("Report submitted to moderators")
                onSuccess()
            } else {
                _snackbarEvents.tryEmit(res.exceptionOrNull()?.localizedMessage ?: "Failed to submit report")
            }
        }
    }

    fun saveMatchPrediction(matchId: String, homeGoals: Int, awayGoals: Int) {
        viewModelScope.launch {
            val res = repo.saveMatchPrediction(matchId, homeGoals, awayGoals)
            emitResultToast(res, "Predict & Win entry saved ($homeGoals - $awayGoals)")
        }
    }

    fun savePlayerRating(matchId: String, playerId: String, playerName: String, rating: Int) {
        viewModelScope.launch {
            val res = repo.savePlayerRating(matchId, playerId, playerName, rating)
            emitResultToast(res, "Rated $playerName $rating/10")
        }
    }

    // --- ADMIN ACTIONS ---

    fun adminSaveArticle(
        articleId: String?,
        title: String,
        summary: String,
        body: String,
        imageUrl: String?,
        category: String,
        featured: Boolean,
        sourceName: String = "ONLYCFC Editorial Desk",
        sourceUrl: String? = null,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            val res = repo.saveArticle(
                articleId = articleId,
                title = title,
                summary = summary,
                body = body,
                imageUrl = imageUrl,
                category = category,
                featured = featured,
                demoData = false,
                sourceName = sourceName,
                sourceUrl = sourceUrl
            )
            if (res.isSuccess) {
                _snackbarEvents.tryEmit(if (articleId == null) "Article published" else "Article updated")
                onSuccess()
            } else {
                _snackbarEvents.tryEmit(res.exceptionOrNull()?.localizedMessage ?: "Failed to save article")
            }
        }
    }

    fun adminDeleteArticle(articleId: String) {
        viewModelScope.launch {
            emitResultToast(repo.deleteArticle(articleId), "Article deleted")
        }
    }

    fun adminSaveTransfer(item: TransferItem, onSuccess: () -> Unit) {
        viewModelScope.launch {
            val res = repo.saveTransfer(item.copy(demoData = false))
            if (res.isSuccess) {
                _snackbarEvents.tryEmit("Transfer story saved")
                onSuccess()
            } else {
                _snackbarEvents.tryEmit(res.exceptionOrNull()?.localizedMessage ?: "Failed to save transfer")
            }
        }
    }

    fun adminDeleteTransfer(transferId: String) {
        viewModelScope.launch {
            emitResultToast(repo.deleteTransfer(transferId), "Transfer deleted")
        }
    }

    fun adminCreatePoll(question: String, options: List<String>, onSuccess: () -> Unit) {
        viewModelScope.launch {
            val res = repo.createPoll(question, options, demoData = false)
            if (res.isSuccess) {
                _snackbarEvents.tryEmit("Poll published")
                onSuccess()
            } else {
                _snackbarEvents.tryEmit(res.exceptionOrNull()?.localizedMessage ?: "Failed to create poll")
            }
        }
    }

    fun adminTogglePollActive(poll: PollItem) {
        viewModelScope.launch {
            emitResultToast(repo.setPollActive(poll, !poll.active), if (poll.active) "Poll closed" else "Poll reopened")
        }
    }

    fun adminModeratePost(postId: String, hide: Boolean) {
        viewModelScope.launch {
            emitResultToast(
                repo.moderatePostStatus(postId, if (hide) "HIDDEN" else "ACTIVE"),
                if (hide) "Post hidden from feed" else "Post restored"
            )
        }
    }

    fun adminModerateComment(postId: String, commentId: String, hide: Boolean) {
        viewModelScope.launch {
            emitResultToast(
                repo.moderateCommentStatus(postId, commentId, if (hide) "HIDDEN" else "ACTIVE"),
                if (hide) "Comment hidden" else "Comment restored"
            )
        }
    }

    fun adminDeletePost(postId: String) {
        viewModelScope.launch {
            emitResultToast(repo.deleteCommunityPost(postId), "Post deleted")
        }
    }

    fun adminResolveReport(report: ReportItem, status: String, alsoHideContent: Boolean) {
        viewModelScope.launch {
            if (alsoHideContent) {
                if (report.targetType == "POST") {
                    repo.moderatePostStatus(report.targetId, "HIDDEN")
                } else if (report.targetType == "COMMENT" && !report.parentPostId.isNullOrBlank()) {
                    repo.moderateCommentStatus(report.parentPostId, report.targetId, "HIDDEN")
                }
            }
            emitResultToast(repo.resolveReport(report.id, status), "Report marked $status")
        }
    }

    fun adminSaveEditorialConfig(config: EditorialConfig, onSuccess: () -> Unit) {
        viewModelScope.launch {
            val res = repo.saveEditorialConfig(config.copy(demoData = false))
            if (res.isSuccess) {
                _snackbarEvents.tryEmit("Editorial spotlight updated")
                onSuccess()
            } else {
                _snackbarEvents.tryEmit(res.exceptionOrNull()?.localizedMessage ?: "Failed to update spotlight")
            }
        }
    }

    fun adminSaveMatchOverride(item: MatchOverrideItem, onSuccess: () -> Unit) {
        viewModelScope.launch {
            val res = repo.saveMatchOverride(item)
            if (res.isSuccess) {
                _snackbarEvents.tryEmit("Match override saved")
                onSuccess()
            } else {
                _snackbarEvents.tryEmit(res.exceptionOrNull()?.localizedMessage ?: "Failed to save match override")
            }
        }
    }

    fun adminSavePlayerOverride(item: PlayerStatOverrideItem, onSuccess: () -> Unit) {
        viewModelScope.launch {
            val res = repo.savePlayerStatOverride(item)
            if (res.isSuccess) {
                _snackbarEvents.tryEmit("Squad player saved")
                onSuccess()
            } else {
                _snackbarEvents.tryEmit(res.exceptionOrNull()?.localizedMessage ?: "Failed to save player")
            }
        }
    }

    fun adminPublishNotification(title: String, message: String, category: String, targetRoute: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            val res = repo.publishNotification(title, message, category, targetRoute)
            if (res.isSuccess) {
                _snackbarEvents.tryEmit("Notification alert published")
                onSuccess()
            } else {
                _snackbarEvents.tryEmit(res.exceptionOrNull()?.localizedMessage ?: "Failed to publish notification")
            }
        }
    }

    fun adminSeedDemoContent() {
        viewModelScope.launch {
            emitResultToast(repo.seedDemoEditorialData(), "Demonstration editorial content seeded to Firestore")
        }
    }

    private fun emitResultToast(result: Result<Unit>, successMsg: String) {
        if (result.isSuccess) {
            _snackbarEvents.tryEmit(successMsg)
        } else {
            _snackbarEvents.tryEmit(result.exceptionOrNull()?.localizedMessage ?: "Operation failed")
        }
    }

    private fun <T> Flow<T>.toUiStateFlow(fallbackError: String): StateFlow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = findFirestoreException(error)
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, fallbackError, rootError)
                emit(UiState.Error(rootError.message ?: fallbackError))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    private fun findFirestoreException(error: Throwable): FirebaseFirestoreException? =
        generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()

    private companion object {
        const val TAG = "OnlyCfcVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
