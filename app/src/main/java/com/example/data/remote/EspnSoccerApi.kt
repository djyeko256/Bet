package com.example.data.remote

import com.squareup.moshi.JsonClass
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

interface EspnSoccerApi {

    @GET("{league}/scoreboard")
    suspend fun getScoreboard(
        @Path("league") league: String,
        @Query("dates") dates: String? = null
    ): EspnScoreboardResponse

    @GET("all/teams/{teamId}")
    suspend fun getTeamProfile(
        @Path("teamId") teamId: String
    ): EspnTeamProfileResponse

    companion object {
        private const val BASE_URL = "https://site.api.espn.com/apis/site/v2/sports/soccer/"

        fun create(): EspnSoccerApi {
            val logging = HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BASIC
            }
            val client = OkHttpClient.Builder()
                .connectTimeout(12, TimeUnit.SECONDS)
                .readTimeout(12, TimeUnit.SECONDS)
                .addInterceptor(logging)
                .build()

            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(MoshiConverterFactory.create())
                .build()
                .create(EspnSoccerApi::class.java)
        }
    }
}

@JsonClass(generateAdapter = true)
data class EspnScoreboardResponse(
    val leagues: List<EspnLeague>? = null,
    val events: List<EspnEvent>? = null
)

@JsonClass(generateAdapter = true)
data class EspnTeamProfileResponse(
    val team: EspnTeamProfile? = null
)

@JsonClass(generateAdapter = true)
data class EspnTeamProfile(
    val id: String? = null,
    val displayName: String? = null,
    val location: String? = null,
    val standingSummary: String? = null,
    val defaultLeague: EspnLeague? = null
)

@JsonClass(generateAdapter = true)
data class EspnLeague(
    val id: String? = null,
    val name: String? = null,
    val shortName: String? = null,
    val abbreviation: String? = null,
    val slug: String? = null
)

@JsonClass(generateAdapter = true)
data class EspnSeason(
    val year: Int? = null,
    val slug: String? = null,
    val displayName: String? = null
)

@JsonClass(generateAdapter = true)
data class EspnEvent(
    val id: String? = null,
    val date: String? = null,
    val name: String? = null,
    val shortName: String? = null,
    val league: EspnLeague? = null,
    val season: EspnSeason? = null,
    val competitions: List<EspnCompetition>? = null,
    val status: EspnStatus? = null
)

@JsonClass(generateAdapter = true)
data class EspnCompetition(
    val id: String? = null,
    val date: String? = null,
    val altGameNote: String? = null,
    val venue: EspnVenue? = null,
    val competitors: List<EspnCompetitor>? = null,
    val status: EspnStatus? = null,
    val details: List<EspnMatchDetail>? = null,
    val odds: List<EspnOdds>? = null
)

@JsonClass(generateAdapter = true)
data class EspnVenue(
    val fullName: String? = null,
    val address: EspnAddress? = null
)

@JsonClass(generateAdapter = true)
data class EspnAddress(
    val city: String? = null,
    val country: String? = null
)

@JsonClass(generateAdapter = true)
data class EspnCompetitor(
    val id: String? = null,
    val homeAway: String? = null,
    val score: String? = null,
    val winner: Boolean? = null,
    val form: String? = null,
    val team: EspnTeam? = null,
    val records: List<EspnRecord>? = null,
    val statistics: List<EspnStatistic>? = null
)

@JsonClass(generateAdapter = true)
data class EspnTeam(
    val id: String? = null,
    val location: String? = null,
    val displayName: String? = null,
    val shortDisplayName: String? = null,
    val abbreviation: String? = null,
    val logo: String? = null,
    val color: String? = null
)

@JsonClass(generateAdapter = true)
data class EspnRecord(
    val name: String? = null,
    val type: String? = null,
    val summary: String? = null
)

@JsonClass(generateAdapter = true)
data class EspnStatistic(
    val name: String? = null,
    val displayValue: String? = null
)

@JsonClass(generateAdapter = true)
data class EspnStatus(
    val clock: Double? = null,
    val displayClock: String? = null,
    val period: Int? = null,
    val type: EspnStatusType? = null
)

@JsonClass(generateAdapter = true)
data class EspnStatusType(
    val id: String? = null,
    val name: String? = null,
    val state: String? = null,
    val completed: Boolean? = null,
    val description: String? = null,
    val detail: String? = null,
    val shortDetail: String? = null
)

@JsonClass(generateAdapter = true)
data class EspnMatchDetail(
    val type: EspnDetailType? = null,
    val clock: EspnClock? = null,
    val team: EspnDetailTeam? = null,
    val athletesInvolved: List<EspnAthlete>? = null,
    val scoringPlay: Boolean? = null,
    val penaltyKick: Boolean? = null,
    val ownGoal: Boolean? = null,
    val yellowCard: Boolean? = null,
    val redCard: Boolean? = null
)

@JsonClass(generateAdapter = true)
data class EspnDetailType(
    val id: String? = null,
    val text: String? = null
)

@JsonClass(generateAdapter = true)
data class EspnClock(
    val displayValue: String? = null
)

@JsonClass(generateAdapter = true)
data class EspnDetailTeam(
    val id: String? = null
)

@JsonClass(generateAdapter = true)
data class EspnAthlete(
    val displayName: String? = null,
    val shortName: String? = null
)

@JsonClass(generateAdapter = true)
data class EspnOdds(
    val details: String? = null,
    val overUnder: Double? = null,
    val homeTeamOdds: EspnTeamOdds? = null,
    val awayTeamOdds: EspnTeamOdds? = null,
    val drawOdds: EspnDrawOdds? = null
)

@JsonClass(generateAdapter = true)
data class EspnTeamOdds(
    val moneyLine: Int? = null
)

@JsonClass(generateAdapter = true)
data class EspnDrawOdds(
    val moneyLine: Int? = null
)
