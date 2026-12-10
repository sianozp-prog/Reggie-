package com.example.data.remote

import com.example.data.model.MatchDto
import com.example.data.model.StandingsResponseDto
import com.example.data.model.TeamResponseDto
import kotlinx.coroutines.CancellationException

sealed interface ProviderResult<out T> {
    data class Success<T>(val value: T) : ProviderResult<T>
    data class HttpFailure(val code: Int, val message: String) : ProviderResult<Nothing>
    data class NetworkFailure(val message: String) : ProviderResult<Nothing>
    data object NotConfigured : ProviderResult<Nothing>
}

/**
 * Reusable football data provider abstraction so ONLYCFC can swap or add providers
 * (e.g. Football-Data.org, API-Football, Sportmonks) without touching ViewModels or UI.
 */
interface FootballDataProvider {
    fun providerName(): String
    fun isConfigured(): Boolean
    suspend fun getTeamSquad(): ProviderResult<TeamResponseDto>
    suspend fun getMatches(limit: Int = 40): ProviderResult<List<MatchDto>>
    suspend fun getMatchDetail(matchId: String): ProviderResult<MatchDto>
    suspend fun getCompetitionStandings(competitionCode: String): ProviderResult<StandingsResponseDto>
}

class FootballDataOrgProvider(
    private val service: FootballDataService = FootballDataClient.service,
    private val apiKeyCheck: () -> Boolean = { FootballDataClient.hasApiKey() }
) : FootballDataProvider {

    override fun providerName(): String = "Football-Data.org v4"

    override fun isConfigured(): Boolean = apiKeyCheck()

    override suspend fun getTeamSquad(): ProviderResult<TeamResponseDto> {
        if (!isConfigured()) return ProviderResult.NotConfigured
        return safeExecute {
            val response = service.getChelseaTeam()
            val body = response.body()
            if (response.isSuccessful && body != null) {
                ProviderResult.Success(body)
            } else {
                ProviderResult.HttpFailure(response.code(), "HTTP ${response.code()}")
            }
        }
    }

    override suspend fun getMatches(limit: Int): ProviderResult<List<MatchDto>> {
        if (!isConfigured()) return ProviderResult.NotConfigured
        return safeExecute {
            val response = service.getChelseaMatches(limit = limit)
            if (response.isSuccessful) {
                ProviderResult.Success(response.body()?.matches.orEmpty())
            } else {
                ProviderResult.HttpFailure(response.code(), "HTTP ${response.code()}")
            }
        }
    }

    override suspend fun getMatchDetail(matchId: String): ProviderResult<MatchDto> {
        if (!isConfigured()) return ProviderResult.NotConfigured
        return safeExecute {
            val response = service.getMatchDetail(matchId)
            val body = response.body()
            if (response.isSuccessful && body != null) {
                ProviderResult.Success(body)
            } else {
                ProviderResult.HttpFailure(response.code(), "HTTP ${response.code()}")
            }
        }
    }

    override suspend fun getCompetitionStandings(competitionCode: String): ProviderResult<StandingsResponseDto> {
        if (!isConfigured()) return ProviderResult.NotConfigured
        return safeExecute {
            val response = service.getCompetitionStandings(competitionCode = competitionCode)
            val body = response.body()
            if (response.isSuccessful && body != null) {
                ProviderResult.Success(body)
            } else {
                ProviderResult.HttpFailure(response.code(), "HTTP ${response.code()}")
            }
        }
    }

    private suspend fun <T> safeExecute(block: suspend () -> ProviderResult<T>): ProviderResult<T> {
        return try {
            block()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            ProviderResult.NetworkFailure(e.localizedMessage ?: "Network error")
        }
    }
}
