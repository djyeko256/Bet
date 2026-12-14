package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.PackageResultLeg
import com.example.data.model.PackageResultSummary
import com.example.data.model.ResultOutcome
import com.example.data.model.TipPackageTier
import com.example.ui.PitchEdgeUiState
import com.example.ui.components.CountryCodePill
import com.example.ui.components.TeamCrestLogo
import com.example.ui.components.tierAccentColor
import com.example.ui.theme.LiveCrimson
import com.example.ui.theme.TurfEmerald
import java.util.Locale

@Composable
fun ResultsScreen(
    uiState: PitchEdgeUiState,
    onSelectResultFilter: (TipPackageTier?) -> Unit,
    onRefresh: () -> Unit,
    onNavigateBackToPackages: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onNavigateBackToPackages)

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("results_screen")
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.results_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = stringResource(R.string.results_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(
                onClick = onRefresh,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("results_refresh_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.Refresh,
                    contentDescription = stringResource(R.string.refresh_tips)
                )
            }
        }

        // Filter Chips: All, FREE, ODD2+, ODD4+, ODD10+, ODD50+
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                FilterChip(
                    selected = uiState.selectedResultTierFilter == null,
                    onClick = { onSelectResultFilter(null) },
                    label = { Text("All") },
                    modifier = Modifier.testTag("results_filter_all")
                )
            }
            items(TipPackageTier.entries, key = { it.id }) { tier ->
                FilterChip(
                    selected = uiState.selectedResultTierFilter == tier,
                    onClick = { onSelectResultFilter(tier) },
                    label = { Text(if (tier == TipPackageTier.FREE) "FREE TIPS" else tier.badge) },
                    modifier = Modifier.testTag("results_filter_${tier.badge.lowercase()}")
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        when {
            uiState.isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            uiState.errorMessage != null && uiState.results.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.offline_notice),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.error
                        )
                        Button(
                            onClick = onRefresh,
                            modifier = Modifier.testTag("results_retry_button")
                        ) {
                            Text(stringResource(R.string.retry))
                        }
                    }
                }
            }

            uiState.filteredResults.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.EmojiEvents,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(44.dp)
                        )
                        Text(
                            text = "No settled results available yet",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Button(onClick = onRefresh) {
                            Text("Refresh Results")
                        }
                    }
                }
            }

            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    if (uiState.selectedResultTierFilter == null && uiState.results.isNotEmpty()) {
                        item {
                            TierOverviewStrip(results = uiState.results)
                        }
                    }

                    items(uiState.filteredResults, key = { it.tier.id }) { summary ->
                        PackageResultCard(summary = summary)
                    }
                }
            }
        }
    }
}

@Composable
private fun TierOverviewStrip(results: List<PackageResultSummary>) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(results, key = { "overview_${it.tier.id}" }) { summary ->
            val accent = tierAccentColor(summary.tier)
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = MaterialTheme.shapes.medium,
                border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
                modifier = Modifier.width(138.dp)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = summary.tier.badge,
                        style = MaterialTheme.typography.labelLarge,
                        color = accent
                    )
                    Text(
                        text = "${summary.wonCount}/${summary.totalLegs} Won",
                        style = MaterialTheme.typography.titleMedium,
                        color = if (summary.isFullWin) TurfEmerald else MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = String.format(Locale.US, "%.2fx Odds", summary.combinedOdds),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun PackageResultCard(summary: PackageResultSummary) {
    val accent = tierAccentColor(summary.tier)
    val statusColor = if (summary.isFullWin) TurfEmerald else accent

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("result_card_${summary.tier.badge.lowercase()}"),
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, statusColor.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            color = accent.copy(alpha = 0.18f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = summary.tier.badge,
                                style = MaterialTheme.typography.labelLarge,
                                color = accent,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = String.format(Locale.US, "%.2fx Combined", summary.combinedOdds),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = summary.tier.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Surface(
                    color = (if (summary.isFullWin) TurfEmerald else MaterialTheme.colorScheme.surfaceContainerHigh).copy(alpha = 0.20f),
                    shape = RoundedCornerShape(999.dp)
                ) {
                    Text(
                        text = if (summary.isFullWin) {
                            "TICKET WON"
                        } else {
                            "${summary.wonCount}/${summary.totalLegs} WON"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (summary.isFullWin) TurfEmerald else MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            summary.legs.forEachIndexed { index, leg ->
                ResultLegRow(leg = leg, accent = accent)
                if (index < summary.legs.lastIndex) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                }
            }
        }
    }
}

@Composable
private fun ResultLegRow(
    leg: PackageResultLeg,
    accent: androidx.compose.ui.graphics.Color
) {
    val won = leg.outcome == ResultOutcome.WON
    val outcomeColor = if (won) TurfEmerald else LiveCrimson

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                CountryCodePill(
                    countryCode = leg.match.originCountryCode,
                    accent = accent
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "${leg.match.originCountry} • ${leg.match.leagueName} • ${leg.match.kickoffDisplay}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(8.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = if (won) Icons.Filled.CheckCircle else Icons.Filled.Cancel,
                    contentDescription = if (won) "Won" else "Lost",
                    tint = outcomeColor,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = if (won) "WON" else "LOST",
                    style = MaterialTheme.typography.labelSmall,
                    color = outcomeColor,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TeamCrestLogo(team = leg.match.homeTeam, size = 20.dp)
            Spacer(Modifier.width(6.dp))
            Text(
                text = "${leg.match.homeTeam.shortName} ${leg.match.homeScore ?: 0} - ${leg.match.awayScore ?: 0} ${leg.match.awayTeam.shortName}",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(6.dp))
            TeamCrestLogo(team = leg.match.awayTeam, size = 20.dp)
        }

        val homeLeagueLabel = "${leg.match.homeTeam.originCountryCode ?: leg.match.originCountryCode} ${leg.match.homeTeam.domesticLeagueName ?: leg.match.leagueName}"
        val awayLeagueLabel = "${leg.match.awayTeam.originCountryCode ?: leg.match.originCountryCode} ${leg.match.awayTeam.domesticLeagueName ?: leg.match.leagueName}"
        val originLine = if (homeLeagueLabel == awayLeagueLabel) {
            "Teams from: $homeLeagueLabel"
        } else {
            "${leg.match.homeTeam.shortName} ($homeLeagueLabel) • ${leg.match.awayTeam.shortName} ($awayLeagueLabel)"
        }
        Text(
            text = originLine,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = leg.marketTitle,
                style = MaterialTheme.typography.bodySmall,
                color = accent,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = String.format(Locale.US, "@ %.2f", leg.odds),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
