package com.example.data.remote

import com.example.BuildConfig
import com.example.data.model.MatchDto
import com.example.data.model.MatchesResponseDto
import com.example.data.model.StandingsResponseDto
import com.example.data.model.TeamResponseDto
import com.squareup.moshi.Moshi
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Path
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

interface FootballDataService {
    @GET("teams/61")
    suspend fun getChelseaTeam(): Response<TeamResponseDto>

    @GET("teams/61/matches")
    suspend fun getChelseaMatches(
        @Query("limit") limit: Int = 40
    ): Response<MatchesResponseDto>

    @GET("matches/{matchId}")
    suspend fun getMatchDetail(
        @Path("matchId") matchId: String,
        @Header("X-Unfold-Lineups") unfoldLineups: String = "true",
        @Header("X-Unfold-Goals") unfoldGoals: String = "true"
    ): Response<MatchDto>

    @GET("competitions/{code}/standings")
    suspend fun getCompetitionStandings(
        @Path("code") competitionCode: String = "PL"
    ): Response<StandingsResponseDto>
}

object FootballDataClient {
    private const val BASE_URL = "https://api.football-data.org/v4/"

    fun configuredApiKey(): String {
        val raw = BuildConfig.FOOTBALL_DATA_API_KEY.trim()
        return if (raw.isBlank() || raw == "MY_FOOTBALL_DATA_API_KEY") "" else raw
    }

    fun hasApiKey(): Boolean = configuredApiKey().isNotEmpty()

    val service: FootballDataService by lazy {
        val logging = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BASIC else HttpLoggingInterceptor.Level.NONE
        }
        val client = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .addInterceptor { chain ->
                val apiKey = configuredApiKey()
                val reqBuilder = chain.request().newBuilder()
                if (apiKey.isNotEmpty()) {
                    reqBuilder.header("X-Auth-Token", apiKey)
                }
                chain.proceed(reqBuilder.build())
            }
            .addInterceptor(logging)
            .build()

        val moshi = Moshi.Builder().build()

        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(FootballDataService::class.java)
    }
}
