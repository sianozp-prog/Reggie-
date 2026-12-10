package com.example.data.remote

import com.example.BuildConfig
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class SportsDbPlayersResponse(
    val player: List<SportsDbPlayerDto>? = null
)

@JsonClass(generateAdapter = true)
data class SportsDbPlayerDto(
    val idPlayer: String? = null,
    val strPlayer: String? = null,
    val strPosition: String? = null,
    val strTeam: String? = null,
    val strThumb: String? = null,
    val strCutout: String? = null,
    val strRender: String? = null,
    val strFanart1: String? = null
)

@JsonClass(generateAdapter = true)
data class SportsDbTeamsResponse(
    val teams: List<SportsDbTeamDto>? = null
)

@JsonClass(generateAdapter = true)
data class SportsDbTeamDto(
    val idTeam: String? = null,
    val strTeam: String? = null,
    val strStadium: String? = null,
    val strStadiumThumb: String? = null,
    val strBanner: String? = null,
    val strFanart1: String? = null,
    val strFanart2: String? = null,
    val strFanart3: String? = null,
    val strFanart4: String? = null
)

@JsonClass(generateAdapter = true)
data class SportsDbEventsResponse(
    val results: List<SportsDbEventDto>? = null,
    val events: List<SportsDbEventDto>? = null
)

@JsonClass(generateAdapter = true)
data class SportsDbEventDto(
    val idEvent: String? = null,
    val strEvent: String? = null,
    val strHomeTeam: String? = null,
    val strAwayTeam: String? = null,
    val dateEvent: String? = null,
    val strThumb: String? = null,
    val strPoster: String? = null,
    val strBanner: String? = null,
    val strFanart: String? = null
)

@JsonClass(generateAdapter = true)
data class WikiSummaryDto(
    val type: String? = null,
    val title: String? = null,
    val description: String? = null,
    val extract: String? = null,
    val thumbnail: WikiImageDto? = null,
    val originalimage: WikiImageDto? = null
)

@JsonClass(generateAdapter = true)
data class WikiImageDto(
    val source: String? = null,
    val width: Int? = null,
    val height: Int? = null
)

interface TheSportsDbService {
    @GET("lookup_all_players.php")
    suspend fun lookupAllPlayers(
        @Query("id") teamId: String = CHELSEA_TEAM_ID
    ): Response<SportsDbPlayersResponse>

    @GET("lookupteam.php")
    suspend fun lookupTeam(
        @Query("id") teamId: String = CHELSEA_TEAM_ID
    ): Response<SportsDbTeamsResponse>

    @GET("eventslast.php")
    suspend fun getLastEvents(
        @Query("id") teamId: String = CHELSEA_TEAM_ID
    ): Response<SportsDbEventsResponse>

    @GET("eventsnext.php")
    suspend fun getNextEvents(
        @Query("id") teamId: String = CHELSEA_TEAM_ID
    ): Response<SportsDbEventsResponse>

    @GET("searchplayers.php")
    suspend fun searchPlayers(
        @Query("p") playerName: String
    ): Response<SportsDbPlayersResponse>

    companion object {
        const val CHELSEA_TEAM_ID = "133610"
    }
}

interface WikipediaSummaryService {
    @GET("page/summary/{title}")
    suspend fun getPageSummary(
        @Path("title") title: String
    ): Response<WikiSummaryDto>
}

object SportsMediaClient {
    private const val SPORTS_DB_BASE_URL = "https://www.thesportsdb.com/api/v1/json/3/"
    private const val WIKI_BASE_URL = "https://en.wikipedia.org/api/rest_v1/"
    const val APP_USER_AGENT = "ONLYCFC/3.0 (Chelsea FC Supporter App; https://onlycfc.app)"

    val sharedHttpClient: OkHttpClient by lazy {
        val logging = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BASIC else HttpLoggingInterceptor.Level.NONE
        }
        OkHttpClient.Builder()
            .connectTimeout(12, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .addInterceptor { chain ->
                val req = chain.request().newBuilder()
                    .header("User-Agent", APP_USER_AGENT)
                    .build()
                chain.proceed(req)
            }
            .addInterceptor(logging)
            .build()
    }

    private val moshi: Moshi by lazy {
        Moshi.Builder().build()
    }

    val sportsDbService: TheSportsDbService by lazy {
        Retrofit.Builder()
            .baseUrl(SPORTS_DB_BASE_URL)
            .client(sharedHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(TheSportsDbService::class.java)
    }

    val wikiService: WikipediaSummaryService by lazy {
        Retrofit.Builder()
            .baseUrl(WIKI_BASE_URL)
            .client(sharedHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(WikipediaSummaryService::class.java)
    }
}
