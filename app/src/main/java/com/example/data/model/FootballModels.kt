package com.example.data.model

data class TeamInfo(
    val id: String,
    val name: String,
    val shortName: String,
    val abbreviation: String,
    val logoUrl: String?,
    val recordSummary: String?,
    val colorHex: String?
)

data class MatchEventItem(
    val id: String,
    val leagueCode: String,
    val leagueName: String,
    val kickoffIso: String,
    val kickoffDisplay: String,
    val venue: String?,
    val homeTeam: TeamInfo,
    val awayTeam: TeamInfo,
    val homeOddsDecimal: Double?,
    val drawOddsDecimal: Double?,
    val awayOddsDecimal: Double?,
    val homeScore: Int? = null,
    val awayScore: Int? = null,
    val isFinished: Boolean = false
)

enum class TipPackageTier(
    val id: String,
    val packageNumber: Int,
    val badge: String,
    val title: String,
    val subtitle: String,
    val targetOddsLabel: String,
    val targetMinOdds: Double,
    val riskLabel: String,
    val legCount: Int,
    val accessPassword: String?
) {
    FREE(
        id = "pkg_free",
        packageNumber = 1,
        badge = "FREE",
        title = "FREE Package",
        subtitle = "Daily Safe Picks",
        targetOddsLabel = "1.45 - 1.95",
        targetMinOdds = 1.45,
        riskLabel = "Low Risk",
        legCount = 2,
        accessPassword = null
    ),
    ODD2(
        id = "pkg_odd2",
        packageNumber = 2,
        badge = "ODD2+",
        title = "ODD2+ Package",
        subtitle = "Smart 2+ Odds Double",
        targetOddsLabel = "2.00+",
        targetMinOdds = 2.00,
        riskLabel = "Balanced",
        legCount = 2,
        accessPassword = "yeko2026"
    ),
    ODD4(
        id = "pkg_odd4",
        packageNumber = 3,
        badge = "ODD4+",
        title = "ODD4+ Package",
        subtitle = "Value 4+ Odds Treble",
        targetOddsLabel = "4.00+",
        targetMinOdds = 4.00,
        riskLabel = "Medium",
        legCount = 3,
        accessPassword = "yeko2027"
    ),
    ODD10(
        id = "pkg_odd10",
        packageNumber = 4,
        badge = "ODD10+",
        title = "ODD10+ Package",
        subtitle = "Pro 10+ Accumulator",
        targetOddsLabel = "10.00+",
        targetMinOdds = 10.00,
        riskLabel = "High Value",
        legCount = 4,
        accessPassword = "yeko2028"
    ),
    MEGA50(
        id = "pkg_mega50",
        packageNumber = 5,
        badge = "ODD50+",
        title = "ODD50+ (MEGA50+)",
        subtitle = "50+ Mega Jackpot Slip",
        targetOddsLabel = "50.00+",
        targetMinOdds = 50.00,
        riskLabel = "Mega Longshot",
        legCount = 6,
        accessPassword = "yeko2029"
    );

    val requiresPassword: Boolean
        get() = accessPassword != null

    fun verifyPassword(input: String): Boolean {
        val required = accessPassword ?: return true
        return input.trim() == required
    }
}

enum class BetMarketType {
    HOME_WIN,
    AWAY_WIN,
    DRAW,
    HOME_OR_DRAW,
    AWAY_OR_DRAW,
    OVER_1_5,
    OVER_2_5,
    UNDER_3_5,
    BTTS_YES,
    HOME_AND_OVER_1_5
}

data class BettingTip(
    val id: String,
    val matchId: String,
    val tier: TipPackageTier,
    val match: MatchEventItem,
    val marketTitle: String,
    val marketType: BetMarketType,
    val odds: Double,
    val confidencePercent: Int,
    val rationale: String
)

data class TipPackageBundle(
    val tier: TipPackageTier,
    val tips: List<BettingTip>,
    val combinedOdds: Double,
    val avgConfidence: Int
)

enum class ResultOutcome {
    WON,
    LOST
}

data class PackageResultLeg(
    val id: String,
    val match: MatchEventItem,
    val marketTitle: String,
    val marketType: BetMarketType,
    val odds: Double,
    val outcome: ResultOutcome
)

data class PackageResultSummary(
    val tier: TipPackageTier,
    val legs: List<PackageResultLeg>,
    val combinedOdds: Double,
    val wonCount: Int,
    val totalLegs: Int
) {
    val isFullWin: Boolean
        get() = totalLegs > 0 && wonCount == totalLegs
}
