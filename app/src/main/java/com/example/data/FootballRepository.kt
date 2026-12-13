package com.example.data

import com.example.data.model.MatchEventItem
import com.example.data.model.TeamInfo
import com.example.data.remote.EspnCompetitor
import com.example.data.remote.EspnEvent
import com.example.data.remote.EspnSoccerApi
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs
import kotlin.math.roundToInt

data class FootballFeedData(
    val upcomingFixtures: List<MatchEventItem>,
    val finishedMatches: List<MatchEventItem>
)

class FootballRepository(
    private val api: EspnSoccerApi = EspnSoccerApi.create()
) {
    private val leagueTargets = listOf(
        "all" to "Global Football",
        "eng.1" to "Premier League",
        "esp.1" to "La Liga",
        "ger.1" to "Bundesliga",
        "ita.1" to "Serie A",
        "fra.1" to "Ligue 1",
        "uefa.champions" to "Champions League",
        "usa.1" to "MLS"
    )

    suspend fun fetchFeedData(): Result<FootballFeedData> = runCatching {
        val yesterdayStr = formatEspnDateOffset(-1)
        val twoDaysAgoStr = formatEspnDateOffset(-2)
        val todayStr = formatEspnDateOffset(0)
        val tomorrowStr = formatEspnDateOffset(1)
        val dayAfterStr = formatEspnDateOffset(2)

        val upcomingCollected = mutableListOf<MatchEventItem>()
        val finishedCollected = mutableListOf<MatchEventItem>()

        coroutineScope {
            val upcomingLeagueJobs = leagueTargets.drop(1).flatMap { (slug, fallbackName) ->
                listOf(todayStr, tomorrowStr).map { dateStr ->
                    async {
                        runCatching { api.getScoreboard(slug, dateStr) }.getOrNull()
                            ?.let { Triple(slug, fallbackName, it) }
                    }
                }
            }

            val finishedJobs = listOf(todayStr, yesterdayStr, twoDaysAgoStr).flatMap { dateStr ->
                listOf("all", "eng.1", "esp.1", "ger.1", "ita.1", "fra.1").map { slug ->
                    async {
                        runCatching { api.getScoreboard(slug, dateStr) }.getOrNull()
                            ?.let { Triple(slug, leagueTargets.firstOrNull { it.first == slug }?.second ?: "World Football", it) }
                    }
                }
            }

            upcomingLeagueJobs.awaitAll().filterNotNull().forEach { (slug, fallbackName, resp) ->
                val leagueName = resp.leagues?.firstOrNull()?.name ?: fallbackName
                resp.events.orEmpty().forEach { event ->
                    val stateStr = (event.competitions?.firstOrNull()?.status ?: event.status)?.type?.state?.lowercase()
                    if (stateStr == "post") {
                        mapEvent(event, slug, leagueName, isFinished = true)?.let(finishedCollected::add)
                    } else {
                        mapEvent(event, slug, leagueName, isFinished = false)?.let(upcomingCollected::add)
                    }
                }
            }

            finishedJobs.awaitAll().filterNotNull().forEach { (slug, fallbackName, resp) ->
                val leagueName = resp.leagues?.firstOrNull()?.name ?: fallbackName
                resp.events.orEmpty().forEach { event ->
                    val stateStr = (event.competitions?.firstOrNull()?.status ?: event.status)?.type?.state?.lowercase()
                    if (stateStr == "post") {
                        mapEvent(event, slug, leagueName, isFinished = true)?.let(finishedCollected::add)
                    }
                }
            }
        }

        var upcomingDeduped = upcomingCollected.distinctBy { it.id }
        if (upcomingDeduped.size < 8) {
            val extra = coroutineScope {
                listOf(todayStr, tomorrowStr, dayAfterStr).map { dateStr ->
                    async { runCatching { api.getScoreboard("all", dateStr) }.getOrNull() }
                }.awaitAll().filterNotNull().flatMap { resp ->
                    val leagueName = resp.leagues?.firstOrNull()?.name ?: "Global Football"
                    val slug = resp.leagues?.firstOrNull()?.slug ?: "all"
                    resp.events.orEmpty().mapNotNull { mapEvent(it, slug, leagueName, isFinished = false) }
                }
            }
            upcomingDeduped = (upcomingDeduped + extra).distinctBy { it.id }
        }

        val finishedDeduped = finishedCollected
            .distinctBy { it.id }
            .sortedByDescending { it.kickoffIso }

        if (upcomingDeduped.isEmpty() && finishedDeduped.isEmpty()) {
            val fallbackResp = api.getScoreboard("all", null)
            val fallbackLeague = fallbackResp.leagues?.firstOrNull()?.name ?: "World Football"
            val fallbackEvents = fallbackResp.events.orEmpty().mapNotNull { event ->
                val stateStr = (event.competitions?.firstOrNull()?.status ?: event.status)?.type?.state?.lowercase()
                mapEvent(event, "all", fallbackLeague, isFinished = stateStr == "post")
            }
            FootballFeedData(
                upcomingFixtures = fallbackEvents.filter { !it.isFinished },
                finishedMatches = fallbackEvents.filter { it.isFinished }
            )
        } else {
            FootballFeedData(
                upcomingFixtures = upcomingDeduped.sortedBy { it.kickoffIso },
                finishedMatches = finishedDeduped
            )
        }
    }

    private fun mapEvent(
        event: EspnEvent,
        leagueCode: String,
        leagueName: String,
        isFinished: Boolean
    ): MatchEventItem? {
        val id = event.id ?: return null
        val comp = event.competitions?.firstOrNull() ?: return null
        val competitors = comp.competitors.orEmpty()
        val homeComp = competitors.firstOrNull { it.homeAway.equals("home", ignoreCase = true) }
            ?: competitors.getOrNull(0)
            ?: return null
        val awayComp = competitors.firstOrNull { it.homeAway.equals("away", ignoreCase = true) }
            ?: competitors.getOrNull(1)
            ?: return null

        val homeTeam = mapTeam(homeComp, "HOME")
        val awayTeam = mapTeam(awayComp, "AWAY")

        val oddsObj = comp.odds?.firstOrNull()
        val homeOdds = moneyLineToDecimal(oddsObj?.homeTeamOdds?.moneyLine)
        val drawOdds = moneyLineToDecimal(oddsObj?.drawOdds?.moneyLine)
        val awayOdds = moneyLineToDecimal(oddsObj?.awayTeamOdds?.moneyLine)

        val kickoffIso = comp.date ?: event.date ?: ""
        val kickoffDisplay = formatKickoffTime(kickoffIso)

        val homeScore = if (isFinished) homeComp.score?.toIntOrNull() else null
        val awayScore = if (isFinished) awayComp.score?.toIntOrNull() else null

        return MatchEventItem(
            id = id,
            leagueCode = leagueCode,
            leagueName = leagueName,
            kickoffIso = kickoffIso,
            kickoffDisplay = kickoffDisplay,
            venue = comp.venue?.fullName,
            homeTeam = homeTeam,
            awayTeam = awayTeam,
            homeOddsDecimal = homeOdds,
            drawOddsDecimal = drawOdds,
            awayOddsDecimal = awayOdds,
            homeScore = homeScore,
            awayScore = awayScore,
            isFinished = isFinished && homeScore != null && awayScore != null
        )
    }

    private fun mapTeam(comp: EspnCompetitor, fallbackAbbr: String): TeamInfo {
        val team = comp.team
        val fullName = team?.displayName ?: team?.shortDisplayName ?: fallbackAbbr
        val shortName = team?.shortDisplayName ?: team?.displayName ?: fallbackAbbr
        val abbr = team?.abbreviation ?: shortName.take(3).uppercase(Locale.US)
        val record = comp.records?.firstOrNull()?.summary
        return TeamInfo(
            id = team?.id ?: comp.id ?: abbr,
            name = fullName,
            shortName = shortName,
            abbreviation = abbr,
            logoUrl = team?.logo,
            recordSummary = record,
            colorHex = team?.color
        )
    }

    private fun moneyLineToDecimal(moneyLine: Int?): Double? {
        if (moneyLine == null || moneyLine == 0) return null
        val raw = if (moneyLine > 0) {
            1.0 + moneyLine / 100.0
        } else {
            1.0 + 100.0 / abs(moneyLine).toDouble()
        }
        return (raw * 100.0).roundToInt() / 100.0
    }

    private fun formatEspnDateOffset(daysOffset: Int): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, daysOffset)
        val fmt = SimpleDateFormat("yyyyMMdd", Locale.US)
        return fmt.format(cal.time)
    }

    private fun formatKickoffTime(iso: String): String {
        if (iso.isBlank()) return "TBD"
        val patterns = listOf(
            "yyyy-MM-dd'T'HH:mm'Z'",
            "yyyy-MM-dd'T'HH:mm:ss'Z'"
        )
        for (pattern in patterns) {
            try {
                val parser = SimpleDateFormat(pattern, Locale.US).apply {
                    timeZone = TimeZone.getTimeZone("UTC")
                }
                val date = parser.parse(iso)
                if (date != null) {
                    val out = SimpleDateFormat("MMM d • HH:mm", Locale.getDefault())
                    return out.format(date)
                }
            } catch (_: Exception) {
            }
        }
        return iso.take(10)
    }
}
