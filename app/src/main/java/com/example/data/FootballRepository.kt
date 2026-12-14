package com.example.data

import com.example.data.model.GoalEventItem
import com.example.data.model.MatchEventItem
import com.example.data.model.TeamInfo
import com.example.data.remote.EspnCompetitor
import com.example.data.remote.EspnEvent
import com.example.data.remote.EspnSoccerApi
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withTimeoutOrNull
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.abs
import kotlin.math.roundToInt

data class FootballFeedData(
    val upcomingFixtures: List<MatchEventItem>,
    val finishedMatches: List<MatchEventItem>
)

object LeagueOriginResolver {

    data class OriginInfo(
        val country: String,
        val countryCode: String,
        val leagueName: String
    )

    private val slugPrefixToOrigin = mapOf(
        "eng" to ("England" to "ENG"),
        "esp" to ("Spain" to "ESP"),
        "ger" to ("Germany" to "GER"),
        "ita" to ("Italy" to "ITA"),
        "fra" to ("France" to "FRA"),
        "ned" to ("Netherlands" to "NED"),
        "por" to ("Portugal" to "POR"),
        "sco" to ("Scotland" to "SCO"),
        "bel" to ("Belgium" to "BEL"),
        "tur" to ("Turkey" to "TUR"),
        "bra" to ("Brazil" to "BRA"),
        "arg" to ("Argentina" to "ARG"),
        "mex" to ("Mexico" to "MEX"),
        "usa" to ("United States" to "USA"),
        "aus" to ("Australia" to "AUS"),
        "jpn" to ("Japan" to "JPN"),
        "ksa" to ("Saudi Arabia" to "KSA"),
        "rsa" to ("South Africa" to "RSA"),
        "uga" to ("Uganda" to "UGA"),
        "ken" to ("Kenya" to "KEN"),
        "uefa" to ("Europe" to "EUR"),
        "conmebol" to ("South America" to "SAM"),
        "concacaf" to ("North America" to "NAM"),
        "caf" to ("Africa" to "AFR"),
        "afc" to ("Asia" to "ASI"),
        "fifa" to ("International" to "INT")
    )

    private val knownLeagueFallbackNames = mapOf(
        "eng.1" to "Premier League",
        "eng.2" to "EFL Championship",
        "esp.1" to "La Liga",
        "ger.1" to "Bundesliga",
        "ita.1" to "Serie A",
        "fra.1" to "Ligue 1",
        "ned.1" to "Eredivisie",
        "por.1" to "Primeira Liga",
        "tur.1" to "Süper Lig",
        "sco.1" to "Scottish Premiership",
        "bra.1" to "Brasileirão Série A",
        "arg.1" to "Liga Profesional",
        "mex.1" to "Liga MX",
        "usa.1" to "Major League Soccer",
        "uefa.champions" to "UEFA Champions League",
        "uefa.europa" to "UEFA Europa League",
        "uefa.europa.conf" to "UEFA Conference League"
    )

    private val continentalPrefixes = setOf("uefa", "conmebol", "concacaf", "caf", "afc", "fifa", "all")

    fun isContinentalOrGeneric(leagueCode: String): Boolean {
        val prefix = leagueCode.lowercase(Locale.US).trim().substringBefore(".")
        return prefix.isBlank() || prefix in continentalPrefixes
    }

    fun resolve(
        leagueCode: String,
        rawLeagueName: String?,
        venueCountry: String?,
        altGameNote: String? = null,
        seasonSlug: String? = null
    ): OriginInfo {
        val cleanSlug = leagueCode.lowercase(Locale.US).trim()
        val prefix = cleanSlug.substringBefore(".")
        val isGenericRaw = rawLeagueName.isNullOrBlank() ||
            rawLeagueName.equals("Global Football", ignoreCase = true) ||
            rawLeagueName.equals("World Football", ignoreCase = true)

        val resolvedLeagueName = altGameNote?.takeIf { it.isNotBlank() }
            ?: rawLeagueName?.takeIf { !isGenericRaw }
            ?: knownLeagueFallbackNames[cleanSlug]
            ?: formatSeasonSlugToLeague(seasonSlug)
            ?: rawLeagueName?.takeIf { it.isNotBlank() }
            ?: "Football League"

        val prefixMatch = slugPrefixToOrigin[prefix]
        if (prefixMatch != null) {
            return OriginInfo(
                country = prefixMatch.first,
                countryCode = prefixMatch.second,
                leagueName = resolvedLeagueName
            )
        }

        val nameLower = resolvedLeagueName.lowercase(Locale.US)
        val inferred = when {
            "premier league" in nameLower || "english" in nameLower || "efl" in nameLower || "fa cup" in nameLower || "championship" in nameLower -> "England" to "ENG"
            "laliga" in nameLower || "la liga" in nameLower || "spanish" in nameLower || "copa del rey" in nameLower -> "Spain" to "ESP"
            "bundesliga" in nameLower || "german" in nameLower || "dfb" in nameLower -> "Germany" to "GER"
            "serie a" in nameLower || "italian" in nameLower || "coppa italia" in nameLower -> "Italy" to "ITA"
            "ligue 1" in nameLower || "french" in nameLower || "coupe de france" in nameLower -> "France" to "FRA"
            "eredivisie" in nameLower || "dutch" in nameLower -> "Netherlands" to "NED"
            "primeira" in nameLower || "portugal" in nameLower || "portuguese" in nameLower -> "Portugal" to "POR"
            "scottish" in nameLower -> "Scotland" to "SCO"
            "süper lig" in nameLower || "super lig" in nameLower || "turkish" in nameLower -> "Turkey" to "TUR"
            "mls" in nameLower || "major league soccer" in nameLower || "us open" in nameLower -> "United States" to "USA"
            "liga mx" in nameLower || "mexican" in nameLower -> "Mexico" to "MEX"
            "brasileir" in nameLower || "brazil" in nameLower -> "Brazil" to "BRA"
            "argentin" in nameLower || "liga profesional" in nameLower -> "Argentina" to "ARG"
            "saudi" in nameLower -> "Saudi Arabia" to "KSA"
            "champions league" in nameLower || "europa" in nameLower || "conference league" in nameLower -> "Europe" to "EUR"
            "libertadores" in nameLower || "sudamericana" in nameLower -> "South America" to "SAM"
            !venueCountry.isNullOrBlank() -> venueCountry to venueCountry.take(3).uppercase(Locale.US)
            else -> "International" to "INT"
        }

        return OriginInfo(
            country = inferred.first,
            countryCode = inferred.second,
            leagueName = resolvedLeagueName
        )
    }

    private fun formatSeasonSlugToLeague(seasonSlug: String?): String? {
        if (seasonSlug.isNullOrBlank()) return null
        val cleaned = seasonSlug
            .replace(Regex("^\\d{4}(-\\d{2,4})?-"), "")
            .replace("-", " ")
            .trim()
        if (cleaned.isBlank() || cleaned.equals("league phase", ignoreCase = true)) return null
        return cleaned.split(" ").joinToString(" ") { word ->
            word.replaceFirstChar { ch -> if (ch.isLowerCase()) ch.titlecase(Locale.US) else ch.toString() }
        }
    }
}

class FootballRepository(
    private val api: EspnSoccerApi = EspnSoccerApi.create()
) {
    private data class TeamOriginProfile(
        val domesticLeagueName: String,
        val domesticLeagueCode: String?,
        val originCountry: String,
        val originCountryCode: String,
        val standingSummary: String?
    )

    private val teamProfileCache = ConcurrentHashMap<String, TeamOriginProfile>()

    private val leagueTargets = listOf(
        "all" to "Global Football",
        "eng.1" to "Premier League",
        "esp.1" to "La Liga",
        "ger.1" to "Bundesliga",
        "ita.1" to "Serie A",
        "fra.1" to "Ligue 1",
        "ned.1" to "Eredivisie",
        "por.1" to "Primeira Liga",
        "uefa.champions" to "UEFA Champions League",
        "usa.1" to "Major League Soccer"
    )

    suspend fun fetchFeedData(includeFinished: Boolean = true): Result<FootballFeedData> = runCatching {
        val yesterdayStr = formatEspnDateOffset(-1)
        val twoDaysAgoStr = formatEspnDateOffset(-2)
        val todayStr = formatEspnDateOffset(0)
        val tomorrowStr = formatEspnDateOffset(1)
        val dayAfterStr = formatEspnDateOffset(2)

        val upcomingCollected = mutableListOf<MatchEventItem>()
        val finishedCollected = mutableListOf<MatchEventItem>()

        coroutineScope {
            val upcomingJobs = (leagueTargets.drop(1).flatMap { (slug, fallbackName) ->
                listOf(todayStr, tomorrowStr).map { dateStr ->
                    slug to (fallbackName to dateStr)
                }
            } + listOf("all" to ("Global Football" to todayStr))).map { (slug, pair) ->
                val (fallbackName, dateStr) = pair
                async {
                    runCatching { api.getScoreboard(slug, dateStr) }.getOrNull()
                        ?.let { Triple(slug, fallbackName, it) }
                }
            }

            val finishedJobs = if (includeFinished) {
                listOf(todayStr, yesterdayStr, twoDaysAgoStr).flatMap { dateStr ->
                    listOf("eng.1", "esp.1", "ger.1", "ita.1", "fra.1", "ned.1", "por.1", "uefa.champions", "all").map { slug ->
                        async {
                            runCatching { api.getScoreboard(slug, dateStr) }.getOrNull()
                                ?.let {
                                    Triple(
                                        slug,
                                        leagueTargets.firstOrNull { t -> t.first == slug }?.second ?: "World Football",
                                        it
                                    )
                                }
                        }
                    }
                }
            } else {
                emptyList()
            }

            upcomingJobs.awaitAll().filterNotNull().forEach { (slug, fallbackName, resp) ->
                val leagueName = resp.leagues?.firstOrNull()?.name ?: fallbackName
                resp.events.orEmpty().forEach { event ->
                    val stateStr = (event.competitions?.firstOrNull()?.status ?: event.status)?.type?.state?.lowercase()
                    when (stateStr) {
                        "post" -> mapEvent(event, slug, leagueName, isLive = false, isFinished = true)?.let(finishedCollected::add)
                        "in" -> mapEvent(event, slug, leagueName, isLive = true, isFinished = false)?.let(upcomingCollected::add)
                        else -> mapEvent(event, slug, leagueName, isLive = false, isFinished = false)?.let(upcomingCollected::add)
                    }
                }
            }

            finishedJobs.awaitAll().filterNotNull().forEach { (slug, fallbackName, resp) ->
                val leagueName = resp.leagues?.firstOrNull()?.name ?: fallbackName
                resp.events.orEmpty().forEach { event ->
                    val stateStr = (event.competitions?.firstOrNull()?.status ?: event.status)?.type?.state?.lowercase()
                    if (stateStr == "post") {
                        mapEvent(event, slug, leagueName, isLive = false, isFinished = true)?.let(finishedCollected::add)
                    } else if (stateStr == "in") {
                        mapEvent(event, slug, leagueName, isLive = true, isFinished = false)?.let(upcomingCollected::add)
                    }
                }
            }
        }

        // Prefer live/explicit league entries over generic duplicates
        var upcomingDeduped = upcomingCollected
            .sortedByDescending { if (it.isLive) 1 else 0 }
            .distinctBy { it.id }

        if (upcomingDeduped.size < 8) {
            val extra = coroutineScope {
                listOf(todayStr, tomorrowStr, dayAfterStr).map { dateStr ->
                    async { runCatching { api.getScoreboard("all", dateStr) }.getOrNull() }
                }.awaitAll().filterNotNull().flatMap { resp ->
                    val leagueName = resp.leagues?.firstOrNull()?.name ?: "Global Football"
                    val slug = resp.leagues?.firstOrNull()?.slug ?: "all"
                    resp.events.orEmpty().mapNotNull { event ->
                        val stateStr = (event.competitions?.firstOrNull()?.status ?: event.status)?.type?.state?.lowercase()
                        if (stateStr == "post") null
                        else mapEvent(event, slug, leagueName, isLive = stateStr == "in", isFinished = false)
                    }
                }
            }
            upcomingDeduped = (upcomingDeduped + extra).distinctBy { it.id }
        }

        val finishedDeduped = finishedCollected
            .distinctBy { it.id }
            .sortedByDescending { it.kickoffIso }

        val rawFeed = if (upcomingDeduped.isEmpty() && finishedDeduped.isEmpty()) {
            val fallbackResp = api.getScoreboard("all", null)
            val fallbackLeague = fallbackResp.leagues?.firstOrNull()?.name ?: "World Football"
            val fallbackEvents = fallbackResp.events.orEmpty().mapNotNull { event ->
                val stateStr = (event.competitions?.firstOrNull()?.status ?: event.status)?.type?.state?.lowercase()
                mapEvent(
                    event = event,
                    leagueCode = "all",
                    leagueName = fallbackLeague,
                    isLive = stateStr == "in",
                    isFinished = stateStr == "post"
                )
            }
            FootballFeedData(
                upcomingFixtures = fallbackEvents.filter { !it.isFinished }.sortedBy { it.kickoffIso },
                finishedMatches = fallbackEvents.filter { it.isFinished }
            )
        } else {
            FootballFeedData(
                upcomingFixtures = upcomingDeduped.sortedBy { it.kickoffIso },
                finishedMatches = finishedDeduped
            )
        }

        enrichTeamsWithDomesticLeagues(rawFeed)
    }

    private suspend fun enrichTeamsWithDomesticLeagues(feed: FootballFeedData): FootballFeedData {
        val candidateMatches = feed.upcomingFixtures.take(14) + feed.finishedMatches.take(14)
        val teamIdsToFetch = candidateMatches
            .flatMap { listOf(it.homeTeam.id, it.awayTeam.id) }
            .distinct()
            .filter { id -> id.isNotBlank() && !teamProfileCache.containsKey(id) }
            .take(32)

        if (teamIdsToFetch.isNotEmpty()) {
            coroutineScope {
                val limiter = Semaphore(8)
                teamIdsToFetch.map { teamId ->
                    async {
                        limiter.withPermit {
                            val profile = withTimeoutOrNull(3500L) {
                                runCatching { api.getTeamProfile(teamId) }.getOrNull()?.team
                            }
                            val defLeague = profile?.defaultLeague
                            val leagueName = defLeague?.name?.takeIf { it.isNotBlank() }
                                ?: defLeague?.abbreviation?.takeIf { it.isNotBlank() }
                            if (leagueName != null) {
                                val resolved = LeagueOriginResolver.resolve(
                                    leagueCode = defLeague?.slug.orEmpty(),
                                    rawLeagueName = leagueName,
                                    venueCountry = null
                                )
                                teamProfileCache[teamId] = TeamOriginProfile(
                                    domesticLeagueName = resolved.leagueName,
                                    domesticLeagueCode = defLeague?.slug,
                                    originCountry = resolved.country,
                                    originCountryCode = resolved.countryCode,
                                    standingSummary = profile?.standingSummary?.takeIf { it.isNotBlank() }
                                )
                            }
                        }
                    }
                }.awaitAll()
            }
        }

        return FootballFeedData(
            upcomingFixtures = feed.upcomingFixtures.map(::applyTeamOriginToMatch),
            finishedMatches = feed.finishedMatches.map(::applyTeamOriginToMatch)
        )
    }

    private fun applyTeamOriginToMatch(match: MatchEventItem): MatchEventItem {
        return match.copy(
            homeTeam = applyOriginToTeam(match.homeTeam, match),
            awayTeam = applyOriginToTeam(match.awayTeam, match)
        )
    }

    private fun applyOriginToTeam(team: TeamInfo, match: MatchEventItem): TeamInfo {
        val cached = teamProfileCache[team.id]
        if (cached != null) {
            return team.copy(
                domesticLeagueName = cached.domesticLeagueName,
                domesticLeagueCode = cached.domesticLeagueCode,
                originCountry = cached.originCountry,
                originCountryCode = cached.originCountryCode,
                standingSummary = cached.standingSummary
            )
        }
        if (!LeagueOriginResolver.isContinentalOrGeneric(match.leagueCode)) {
            return team.copy(
                domesticLeagueName = match.leagueName,
                domesticLeagueCode = match.leagueCode,
                originCountry = match.originCountry,
                originCountryCode = match.originCountryCode
            )
        }
        return team
    }

    private fun mapEvent(
        event: EspnEvent,
        leagueCode: String,
        leagueName: String,
        isLive: Boolean,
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

        val statusObj = comp.status ?: event.status
        val homeScore = if (isLive || isFinished) homeComp.score?.toIntOrNull() ?: 0 else null
        val awayScore = if (isLive || isFinished) awayComp.score?.toIntOrNull() ?: 0 else null
        val matchClock = when {
            isLive -> statusObj?.type?.shortDetail?.takeIf {
                it.isNotBlank() && !it.equals("Scheduled", ignoreCase = true)
            } ?: statusObj?.displayClock?.takeIf { it.isNotBlank() } ?: "LIVE"
            isFinished -> statusObj?.type?.shortDetail?.takeIf { it.isNotBlank() } ?: "FT"
            else -> null
        }

        val goalScorers = if (isLive || isFinished) {
            comp.details.orEmpty()
                .filter { it.scoringPlay == true }
                .mapNotNull { detail ->
                    val athlete = detail.athletesInvolved?.firstOrNull()
                    val scorerName = athlete?.shortName ?: athlete?.displayName ?: return@mapNotNull null
                    GoalEventItem(
                        minute = detail.clock?.displayValue ?: "",
                        scorerName = scorerName,
                        teamId = detail.team?.id ?: "",
                        isPenalty = detail.penaltyKick == true,
                        isOwnGoal = detail.ownGoal == true
                    )
                }
        } else {
            emptyList()
        }

        val eventSlug = event.league?.slug ?: leagueCode
        val eventLeagueName = event.league?.name ?: leagueName
        val origin = LeagueOriginResolver.resolve(
            leagueCode = eventSlug,
            rawLeagueName = eventLeagueName,
            venueCountry = comp.venue?.address?.country,
            altGameNote = comp.altGameNote,
            seasonSlug = event.season?.slug
        )

        return MatchEventItem(
            id = id,
            leagueCode = eventSlug,
            leagueName = origin.leagueName,
            originCountry = origin.country,
            originCountryCode = origin.countryCode,
            kickoffIso = kickoffIso,
            kickoffDisplay = kickoffDisplay,
            venue = comp.venue?.fullName,
            venueCity = comp.venue?.address?.city,
            homeTeam = homeTeam,
            awayTeam = awayTeam,
            homeOddsDecimal = homeOdds,
            drawOddsDecimal = drawOdds,
            awayOddsDecimal = awayOdds,
            homeScore = homeScore,
            awayScore = awayScore,
            isLive = isLive,
            matchClock = matchClock,
            goalScorers = goalScorers,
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
            colorHex = team?.color,
            recentForm = comp.form?.takeIf { it.isNotBlank() }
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
