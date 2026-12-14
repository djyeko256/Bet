package com.example

import com.example.data.LeagueOriginResolver
import com.example.data.TipEngine
import com.example.data.model.MatchEventItem
import com.example.data.model.ResultOutcome
import com.example.data.model.TeamInfo
import com.example.data.model.TipPackageTier
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TipEngineTest {

    private fun sampleMatches(
        count: Int = 8,
        isFinished: Boolean = false
    ): List<MatchEventItem> =
        (1..count).map { idx ->
            MatchEventItem(
                id = "m_$idx",
                leagueCode = "eng.1",
                leagueName = "Premier League",
                originCountry = "England",
                originCountryCode = "ENG",
                kickoffIso = "2026-12-13T18:00:00Z",
                kickoffDisplay = "Dec 13 • 18:00",
                venue = "Stadium $idx",
                venueCity = "London",
                homeTeam = TeamInfo(
                    id = "h_$idx",
                    name = "Home FC $idx",
                    shortName = "Home $idx",
                    abbreviation = "H$idx",
                    logoUrl = null,
                    recordSummary = "10-2-2",
                    colorHex = null
                ),
                awayTeam = TeamInfo(
                    id = "a_$idx",
                    name = "Away United $idx",
                    shortName = "Away $idx",
                    abbreviation = "A$idx",
                    logoUrl = null,
                    recordSummary = "5-4-5",
                    colorHex = null
                ),
                homeOddsDecimal = null,
                drawOddsDecimal = null,
                awayOddsDecimal = null,
                homeScore = if (isFinished) 2 else null,
                awayScore = if (isFinished) 1 else null,
                isFinished = isFinished
            )
        }

    @Test
    fun buildPackages_createsAllFiveTiersMeetingTargetOdds() {
        val bundles = TipEngine.buildPackages(sampleMatches(8))
        assertEquals(5, bundles.size)

        val byTier = bundles.associateBy { it.tier }
        assertTrue(byTier.containsKey(TipPackageTier.FREE))
        assertTrue(byTier.containsKey(TipPackageTier.ODD2))
        assertTrue(byTier.containsKey(TipPackageTier.ODD4))
        assertTrue(byTier.containsKey(TipPackageTier.ODD10))
        assertTrue(byTier.containsKey(TipPackageTier.MEGA50))

        assertTrue(byTier.getValue(TipPackageTier.ODD2).combinedOdds >= 2.0)
        assertTrue(byTier.getValue(TipPackageTier.ODD4).combinedOdds >= 4.0)
        assertTrue(byTier.getValue(TipPackageTier.ODD10).combinedOdds >= 10.0)
        assertTrue(byTier.getValue(TipPackageTier.MEGA50).combinedOdds >= 50.0)
    }

    @Test
    fun buildTierResults_evaluatesAllFiveTiers() {
        val results = TipEngine.buildTierResults(sampleMatches(8, isFinished = true))
        assertEquals(5, results.size)
        assertEquals(
            listOf(
                TipPackageTier.FREE,
                TipPackageTier.ODD2,
                TipPackageTier.ODD4,
                TipPackageTier.ODD10,
                TipPackageTier.MEGA50
            ),
            results.map { it.tier }
        )
        assertTrue(results.first().legs.all { it.outcome == ResultOutcome.WON })
    }

    @Test
    fun leagueOriginResolver_mapsCountryAndOriginalLeague() {
        val eng = LeagueOriginResolver.resolve("eng.1", null, null)
        assertEquals("England", eng.country)
        assertEquals("ENG", eng.countryCode)
        assertEquals("Premier League", eng.leagueName)

        val esp = LeagueOriginResolver.resolve("esp.1", "Spanish LaLiga", "Spain")
        assertEquals("Spain", esp.country)
        assertEquals("ESP", esp.countryCode)
        assertEquals("Spanish LaLiga", esp.leagueName)

        val fromAllAltNote = LeagueOriginResolver.resolve(
            leagueCode = "all",
            rawLeagueName = "Global Football",
            venueCountry = "England",
            altGameNote = "English Premier League",
            seasonSlug = "2026-27-english-premier-league"
        )
        assertEquals("England", fromAllAltNote.country)
        assertEquals("ENG", fromAllAltNote.countryCode)
        assertEquals("English Premier League", fromAllAltNote.leagueName)

        assertTrue(LeagueOriginResolver.isContinentalOrGeneric("uefa.champions"))
        assertFalse(LeagueOriginResolver.isContinentalOrGeneric("esp.1"))
    }

    @Test
    fun packagePasswords_validateExpectedPasswordsAndRejectInvalid() {
        assertFalse(TipPackageTier.FREE.requiresPassword)
        assertTrue(TipPackageTier.FREE.verifyPassword(""))

        assertTrue(TipPackageTier.ODD2.verifyPassword("yeko2026"))
        assertFalse(TipPackageTier.ODD2.verifyPassword("wrong"))

        assertTrue(TipPackageTier.ODD4.verifyPassword("yeko2027"))
        assertFalse(TipPackageTier.ODD4.verifyPassword("yeko2026"))

        assertTrue(TipPackageTier.ODD10.verifyPassword("yeko2028"))
        assertFalse(TipPackageTier.ODD10.verifyPassword("yeko2027"))

        assertTrue(TipPackageTier.MEGA50.verifyPassword("yeko2029"))
        assertFalse(TipPackageTier.MEGA50.verifyPassword("1234"))
    }

    @Test
    fun liveMatches_stayInAllPackagesWithLiveScoreAndStatus() {
        val liveFixtures = sampleMatches(8).map { match ->
            match.copy(
                homeScore = 2,
                awayScore = 1,
                isLive = true,
                matchClock = "64'",
                isFinished = false
            )
        }
        val bundles = TipEngine.buildPackages(liveFixtures)
        assertEquals(5, bundles.size)
        assertTrue(bundles.all { bundle -> bundle.tips.all { it.match.isLive && it.match.homeScore == 2 && it.match.awayScore == 1 } })

        assertEquals(
            TipEngine.LivePickStatus.LEADING,
            TipEngine.evaluateLivePickStatus(com.example.data.model.BetMarketType.OVER_1_5, 2, 1)
        )
        assertEquals(
            TipEngine.LivePickStatus.IN_PLAY,
            TipEngine.evaluateLivePickStatus(com.example.data.model.BetMarketType.AWAY_WIN, 2, 1)
        )
    }
}
