package com.example.data

import com.example.data.model.BetMarketType
import com.example.data.model.BettingTip
import com.example.data.model.MatchEventItem
import com.example.data.model.PackageResultLeg
import com.example.data.model.PackageResultSummary
import com.example.data.model.ResultOutcome
import com.example.data.model.TipPackageBundle
import com.example.data.model.TipPackageTier
import kotlin.math.abs
import kotlin.math.roundToInt

object TipEngine {

    fun buildPackages(matches: List<MatchEventItem>): List<TipPackageBundle> {
        if (matches.isEmpty()) return emptyList()

        val ordered = matches.sortedBy { it.kickoffIso }

        return TipPackageTier.entries.map { tier ->
            buildBundleForTier(tier, ordered)
        }
    }

    fun buildTierResults(finishedMatches: List<MatchEventItem>): List<PackageResultSummary> {
        val validFinished = finishedMatches.filter {
            it.isFinished && it.homeScore != null && it.awayScore != null
        }
        if (validFinished.isEmpty()) return emptyList()

        return TipPackageTier.entries.map { tier ->
            val bundle = buildBundleForTier(tier, validFinished)
            val legs = bundle.tips.map { tip ->
                val h = tip.match.homeScore ?: 0
                val a = tip.match.awayScore ?: 0
                val outcome = evaluateFinishedOutcome(tip.marketType, h, a)
                PackageResultLeg(
                    id = "res_${tip.id}",
                    match = tip.match,
                    marketTitle = tip.marketTitle,
                    marketType = tip.marketType,
                    odds = tip.odds,
                    outcome = outcome
                )
            }
            PackageResultSummary(
                tier = tier,
                legs = legs,
                combinedOdds = bundle.combinedOdds,
                wonCount = legs.count { it.outcome == ResultOutcome.WON },
                totalLegs = legs.size
            )
        }
    }

    enum class LivePickStatus {
        PENDING,
        LEADING,
        IN_PLAY
    }

    fun evaluateLivePickStatus(
        marketType: BetMarketType,
        homeScore: Int,
        awayScore: Int
    ): LivePickStatus {
        return if (evaluateFinishedOutcome(marketType, homeScore, awayScore) == ResultOutcome.WON) {
            LivePickStatus.LEADING
        } else {
            LivePickStatus.IN_PLAY
        }
    }

    fun evaluateFinishedOutcome(
        marketType: BetMarketType,
        homeScore: Int,
        awayScore: Int
    ): ResultOutcome {
        val total = homeScore + awayScore
        val won = when (marketType) {
            BetMarketType.HOME_WIN -> homeScore > awayScore
            BetMarketType.AWAY_WIN -> awayScore > homeScore
            BetMarketType.DRAW -> homeScore == awayScore
            BetMarketType.HOME_OR_DRAW -> homeScore >= awayScore
            BetMarketType.AWAY_OR_DRAW -> awayScore >= homeScore
            BetMarketType.OVER_1_5 -> total >= 2
            BetMarketType.OVER_2_5 -> total >= 3
            BetMarketType.UNDER_3_5 -> total <= 3
            BetMarketType.BTTS_YES -> homeScore >= 1 && awayScore >= 1
            BetMarketType.HOME_AND_OVER_1_5 -> homeScore > awayScore && total >= 2
        }
        return if (won) ResultOutcome.WON else ResultOutcome.LOST
    }

    private fun buildBundleForTier(
        tier: TipPackageTier,
        matches: List<MatchEventItem>
    ): TipPackageBundle {
        val count = minOf(tier.legCount, matches.size)
        val startOffset = when (tier) {
            TipPackageTier.FREE -> 0
            TipPackageTier.ODD2 -> 1
            TipPackageTier.ODD4 -> 2
            TipPackageTier.ODD10 -> 0
            TipPackageTier.MEGA50 -> 0
        }

        val selectedMatches = List(count) { idx ->
            matches[(startOffset + idx) % matches.size]
        }.distinctBy { it.id }.let { unique ->
            if (unique.size < count) {
                (unique + matches).distinctBy { it.id }.take(count)
            } else {
                unique
            }
        }

        val tips = selectedMatches.mapIndexed { index, match ->
            createTipForMatch(tier, match, index, selectedMatches.size)
        }

        val rawCombined = tips.fold(1.0) { acc, tip -> acc * tip.odds }
        val combinedOdds = (rawCombined * 100.0).roundToInt() / 100.0
        val avgConfidence = if (tips.isNotEmpty()) {
            tips.sumOf { it.confidencePercent } / tips.size
        } else 0

        return TipPackageBundle(
            tier = tier,
            tips = tips,
            combinedOdds = combinedOdds,
            avgConfidence = avgConfidence
        )
    }

    private fun createTipForMatch(
        tier: TipPackageTier,
        match: MatchEventItem,
        legIndex: Int,
        totalLegs: Int
    ): BettingTip {
        val homeStrength = estimateTeamStrength(match.homeTeam.recordSummary) + 0.08
        val awayStrength = estimateTeamStrength(match.awayTeam.recordSummary)
        val diff = homeStrength - awayStrength
        val hashSeed = abs((match.id + tier.id).hashCode())

        val selection: Triple<BetMarketType, String, Double> = when (tier) {
            TipPackageTier.FREE -> {
                when {
                    diff > 0.14 -> Triple(
                        BetMarketType.HOME_OR_DRAW,
                        "1X (Home or Draw)",
                        roundOdds(1.24 + (hashSeed % 12) * 0.01)
                    )
                    diff < -0.14 -> Triple(
                        BetMarketType.AWAY_OR_DRAW,
                        "X2 (Away or Draw)",
                        roundOdds(1.28 + (hashSeed % 14) * 0.01)
                    )
                    else -> Triple(
                        BetMarketType.OVER_1_5,
                        "Over 1.5 Goals",
                        roundOdds(1.26 + (hashSeed % 16) * 0.01)
                    )
                }
            }

            TipPackageTier.ODD2 -> {
                when {
                    diff > 0.10 -> Triple(
                        BetMarketType.HOME_WIN,
                        "${match.homeTeam.shortName} Win (1)",
                        roundOdds(match.homeOddsDecimal?.coerceIn(1.40, 1.95) ?: (1.48 + (hashSeed % 22) * 0.01))
                    )
                    diff < -0.10 -> Triple(
                        BetMarketType.AWAY_WIN,
                        "${match.awayTeam.shortName} Win (2)",
                        roundOdds(match.awayOddsDecimal?.coerceIn(1.45, 2.05) ?: (1.55 + (hashSeed % 25) * 0.01))
                    )
                    else -> Triple(
                        BetMarketType.BTTS_YES,
                        "Both Teams to Score (GG)",
                        roundOdds(1.52 + (hashSeed % 20) * 0.01)
                    )
                }
            }

            TipPackageTier.ODD4 -> {
                when (legIndex % 3) {
                    0 -> Triple(
                        BetMarketType.OVER_2_5,
                        "Over 2.5 Goals",
                        roundOdds(1.72 + (hashSeed % 18) * 0.01)
                    )
                    1 -> if (diff >= 0) {
                        Triple(
                            BetMarketType.HOME_WIN,
                            "${match.homeTeam.shortName} Win (1)",
                            roundOdds(match.homeOddsDecimal?.coerceIn(1.60, 2.25) ?: (1.68 + (hashSeed % 24) * 0.01))
                        )
                    } else {
                        Triple(
                            BetMarketType.AWAY_WIN,
                            "${match.awayTeam.shortName} Win (2)",
                            roundOdds(match.awayOddsDecimal?.coerceIn(1.65, 2.35) ?: (1.76 + (hashSeed % 24) * 0.01))
                        )
                    }
                    else -> Triple(
                        BetMarketType.BTTS_YES,
                        "Both Teams to Score (GG)",
                        roundOdds(1.66 + (hashSeed % 22) * 0.01)
                    )
                }
            }

            TipPackageTier.ODD10 -> {
                val targetLegOdds = Math.pow(11.5, 1.0 / totalLegs.coerceAtLeast(1))
                when (legIndex % 4) {
                    0 -> Triple(
                        BetMarketType.HOME_AND_OVER_1_5,
                        "${match.homeTeam.shortName} Win & Over 1.5",
                        roundOdds(maxOf(targetLegOdds, 1.95 + (hashSeed % 30) * 0.01))
                    )
                    1 -> Triple(
                        BetMarketType.OVER_2_5,
                        "Over 2.5 Match Goals",
                        roundOdds(maxOf(targetLegOdds - 0.1, 1.82 + (hashSeed % 25) * 0.01))
                    )
                    2 -> Triple(
                        BetMarketType.BTTS_YES,
                        "Both Teams to Score (GG)",
                        roundOdds(maxOf(targetLegOdds - 0.05, 1.85 + (hashSeed % 22) * 0.01))
                    )
                    else -> if (diff >= 0.05) {
                        Triple(
                            BetMarketType.HOME_WIN,
                            "${match.homeTeam.shortName} Win (1)",
                            roundOdds(match.homeOddsDecimal?.coerceIn(1.80, 2.60) ?: (1.92 + (hashSeed % 35) * 0.01))
                        )
                    } else {
                        Triple(
                            BetMarketType.AWAY_OR_DRAW,
                            "X2 & Controlled Tempo",
                            roundOdds(1.86 + (hashSeed % 28) * 0.01)
                        )
                    }
                }
            }

            TipPackageTier.MEGA50 -> {
                val targetLegOdds = Math.pow(58.0, 1.0 / totalLegs.coerceAtLeast(1))
                when (legIndex % 5) {
                    0 -> Triple(
                        BetMarketType.HOME_AND_OVER_1_5,
                        "${match.homeTeam.shortName} & Over 1.5",
                        roundOdds(maxOf(targetLegOdds, 2.15 + (hashSeed % 35) * 0.01))
                    )
                    1 -> Triple(
                        BetMarketType.DRAW,
                        "Full Time Draw (X)",
                        roundOdds(maxOf(targetLegOdds + 0.45, match.drawOddsDecimal?.coerceIn(2.85, 3.60) ?: (3.05 + (hashSeed % 30) * 0.01)))
                    )
                    2 -> Triple(
                        BetMarketType.OVER_2_5,
                        "Over 2.5 Goals",
                        roundOdds(maxOf(targetLegOdds - 0.1, 1.96 + (hashSeed % 28) * 0.01))
                    )
                    3 -> Triple(
                        BetMarketType.BTTS_YES,
                        "Both Teams to Score (GG)",
                        roundOdds(maxOf(targetLegOdds - 0.05, 1.98 + (hashSeed % 25) * 0.01))
                    )
                    else -> Triple(
                        BetMarketType.AWAY_WIN,
                        "${match.awayTeam.shortName} Away Win (2)",
                        roundOdds(maxOf(targetLegOdds + 0.15, match.awayOddsDecimal?.coerceIn(2.10, 3.30) ?: (2.25 + (hashSeed % 45) * 0.01)))
                    )
                }
            }
        }

        val confidence = when (tier) {
            TipPackageTier.FREE -> 84 + (hashSeed % 9)
            TipPackageTier.ODD2 -> 76 + (hashSeed % 9)
            TipPackageTier.ODD4 -> 67 + (hashSeed % 10)
            TipPackageTier.ODD10 -> 56 + (hashSeed % 10)
            TipPackageTier.MEGA50 -> 41 + (hashSeed % 12)
        }

        val rationale = buildRationale(match, selection.first)

        return BettingTip(
            id = "${tier.id}_${match.id}_$legIndex",
            matchId = match.id,
            tier = tier,
            match = match,
            marketTitle = selection.second,
            marketType = selection.first,
            odds = selection.third,
            confidencePercent = confidence,
            rationale = rationale
        )
    }

    private fun buildRationale(match: MatchEventItem, market: BetMarketType): String {
        val homeRec = match.homeTeam.recordSummary?.let { " ($it)" } ?: ""
        val awayRec = match.awayTeam.recordSummary?.let { " ($it)" } ?: ""
        return when (market) {
            BetMarketType.HOME_WIN -> "${match.homeTeam.shortName}$homeRec holds strong home edge against ${match.awayTeam.shortName}$awayRec in ${match.leagueName}."
            BetMarketType.AWAY_WIN -> "${match.awayTeam.shortName}$awayRec enters with superior form metrics away from home in ${match.leagueName}."
            BetMarketType.DRAW -> "Evenly matched profile between ${match.homeTeam.shortName} and ${match.awayTeam.shortName} points to a tight stalemate."
            BetMarketType.HOME_OR_DRAW -> "${match.homeTeam.shortName}$homeRec rarely drops points on home turf; double chance protects against a draw."
            BetMarketType.AWAY_OR_DRAW -> "${match.awayTeam.shortName}$awayRec shows resilient away structure to avoid defeat."
            BetMarketType.OVER_1_5 -> "Both ${match.homeTeam.shortName} and ${match.awayTeam.shortName} average high attacking tempo for 2+ total goals."
            BetMarketType.OVER_2_5 -> "Open tactical matchup in ${match.leagueName} favors at least 3 total goals."
            BetMarketType.UNDER_3_5 -> "Disciplined defensive blocks suggest a controlled goal count under 4."
            BetMarketType.BTTS_YES -> "Both attacks create consistent xG chances while conceding on transitions."
            BetMarketType.HOME_AND_OVER_1_5 -> "${match.homeTeam.shortName}$homeRec projected to dictate play and score multiple goals at home."
        }
    }

    private fun estimateTeamStrength(record: String?): Double {
        if (record.isNullOrBlank()) return 0.50
        val parts = record.split("-").mapNotNull { it.trim().toIntOrNull() }
        if (parts.size < 2) return 0.50
        val wins = parts[0]
        val draws = if (parts.size >= 3) parts[1] else 0
        val losses = if (parts.size >= 3) parts[2] else parts[1]
        val total = (wins + draws + losses).coerceAtLeast(1)
        return (wins + draws * 0.4) / total.toDouble()
    }

    private fun roundOdds(value: Double): Double = (value * 100.0).roundToInt() / 100.0
}
