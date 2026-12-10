package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.LeagueRow
import com.example.data.model.MatchSummary
import com.example.data.model.SquadPlayer
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

private val Context.onlyCfcDataStore: DataStore<Preferences> by preferencesDataStore(name = "onlycfc_prefs")

data class UserAppPreferences(
    val darkTheme: Boolean = true,
    val onboardingCompleted: Boolean = false,
    val myChelseaTopics: Set<String> = setOf("NEWS", "MATCH_REPORT", "FEATURE"),
    val matchdayAlerts: Boolean = true,
    val transferAlerts: Boolean = true,
    val communityGuidelinesAccepted: Boolean = false,
    val lastFeedSyncMillis: Long = 0L,
    val isLoaded: Boolean = false
)

class OnlyCfcPreferencesStore(context: Context) {
    private val dataStore = context.applicationContext.onlyCfcDataStore

    private val moshi: Moshi by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        Moshi.Builder().build()
    }

    private val matchesAdapter by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        val matchListType = Types.newParameterizedType(List::class.java, MatchSummary::class.java)
        moshi.adapter<List<MatchSummary>>(matchListType)
    }
    private val squadAdapter by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        val squadListType = Types.newParameterizedType(List::class.java, SquadPlayer::class.java)
        moshi.adapter<List<SquadPlayer>>(squadListType)
    }
    private val standingsAdapter by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        val leagueListType = Types.newParameterizedType(List::class.java, LeagueRow::class.java)
        val standingsMapType = Types.newParameterizedType(
            Map::class.java,
            String::class.java,
            leagueListType
        )
        moshi.adapter<Map<String, List<LeagueRow>>>(standingsMapType)
    }

    val preferencesFlow: Flow<UserAppPreferences> = dataStore.data.map { prefs ->
        UserAppPreferences(
            darkTheme = prefs[KEY_DARK_THEME] ?: true,
            onboardingCompleted = prefs[KEY_ONBOARDING_DONE] ?: false,
            myChelseaTopics = prefs[KEY_MY_CHELSEA_TOPICS] ?: setOf("NEWS", "MATCH_REPORT", "FEATURE"),
            matchdayAlerts = prefs[KEY_MATCHDAY_ALERTS] ?: true,
            transferAlerts = prefs[KEY_TRANSFER_ALERTS] ?: true,
            communityGuidelinesAccepted = prefs[KEY_GUIDELINES_ACCEPTED] ?: false,
            lastFeedSyncMillis = prefs[KEY_LAST_SYNC] ?: 0L,
            isLoaded = true
        )
    }

    suspend fun setDarkTheme(enabled: Boolean) {
        dataStore.edit { it[KEY_DARK_THEME] = enabled }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        dataStore.edit { it[KEY_ONBOARDING_DONE] = completed }
    }

    suspend fun setMyChelseaTopics(topics: Set<String>) {
        dataStore.edit { it[KEY_MY_CHELSEA_TOPICS] = topics.ifEmpty { setOf("NEWS") } }
    }

    suspend fun setAlertPreferences(matchday: Boolean, transfers: Boolean) {
        dataStore.edit {
            it[KEY_MATCHDAY_ALERTS] = matchday
            it[KEY_TRANSFER_ALERTS] = transfers
        }
    }

    suspend fun setCommunityGuidelinesAccepted(accepted: Boolean) {
        dataStore.edit { it[KEY_GUIDELINES_ACCEPTED] = accepted }
    }

    suspend fun cacheMatches(matches: List<MatchSummary>) = withContext(Dispatchers.IO) {
        val json = matchesAdapter.toJson(matches)
        dataStore.edit {
            it[KEY_CACHED_MATCHES] = json
            it[KEY_LAST_SYNC] = System.currentTimeMillis()
        }
    }

    suspend fun readCachedMatches(): List<MatchSummary>? = withContext(Dispatchers.IO) {
        val raw = dataStore.data.first()[KEY_CACHED_MATCHES] ?: return@withContext null
        runCatching { matchesAdapter.fromJson(raw) }.getOrNull()
    }

    suspend fun cacheSquad(players: List<SquadPlayer>) = withContext(Dispatchers.IO) {
        val json = squadAdapter.toJson(players)
        dataStore.edit {
            it[KEY_CACHED_SQUAD] = json
            it[KEY_LAST_SYNC] = System.currentTimeMillis()
        }
    }

    suspend fun readCachedSquad(): List<SquadPlayer>? = withContext(Dispatchers.IO) {
        val raw = dataStore.data.first()[KEY_CACHED_SQUAD] ?: return@withContext null
        runCatching { squadAdapter.fromJson(raw) }.getOrNull()
    }

    suspend fun cacheStandings(standings: Map<String, List<LeagueRow>>) = withContext(Dispatchers.IO) {
        val json = standingsAdapter.toJson(standings)
        dataStore.edit {
            it[KEY_CACHED_STANDINGS] = json
            it[KEY_LAST_SYNC] = System.currentTimeMillis()
        }
    }

    suspend fun readCachedStandings(): Map<String, List<LeagueRow>>? = withContext(Dispatchers.IO) {
        val raw = dataStore.data.first()[KEY_CACHED_STANDINGS] ?: return@withContext null
        runCatching { standingsAdapter.fromJson(raw) }.getOrNull()
    }

    suspend fun clearFeedCache() {
        dataStore.edit {
            it.remove(KEY_CACHED_MATCHES)
            it.remove(KEY_CACHED_SQUAD)
            it.remove(KEY_CACHED_STANDINGS)
            it.remove(KEY_LAST_SYNC)
        }
    }

    private companion object {
        val KEY_DARK_THEME = booleanPreferencesKey("dark_theme")
        val KEY_ONBOARDING_DONE = booleanPreferencesKey("onboarding_completed")
        val KEY_MY_CHELSEA_TOPICS = stringSetPreferencesKey("my_chelsea_topics")
        val KEY_MATCHDAY_ALERTS = booleanPreferencesKey("matchday_alerts")
        val KEY_TRANSFER_ALERTS = booleanPreferencesKey("transfer_alerts")
        val KEY_GUIDELINES_ACCEPTED = booleanPreferencesKey("community_guidelines_accepted")
        val KEY_LAST_SYNC = longPreferencesKey("last_feed_sync_millis")
        val KEY_CACHED_MATCHES = stringPreferencesKey("cached_matches_json")
        val KEY_CACHED_SQUAD = stringPreferencesKey("cached_squad_json")
        val KEY_CACHED_STANDINGS = stringPreferencesKey("cached_standings_json")
    }
}
