package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import com.example.data.TipEngine
import com.example.data.model.BettingTip
import com.example.data.model.MatchEventItem
import com.example.data.model.TeamInfo
import com.example.data.model.TipPackageTier
import com.example.ui.theme.ChampionshipGold
import com.example.ui.theme.LiveCrimson
import com.example.ui.theme.SkyOddsBlue
import com.example.ui.theme.TurfEmerald
import com.example.ui.theme.VioletMega
import java.util.Locale

@Composable
fun tierAccentColor(tier: TipPackageTier): Color = when (tier) {
    TipPackageTier.FREE -> MaterialTheme.colorScheme.primary
    TipPackageTier.ODD2 -> SkyOddsBlue
    TipPackageTier.ODD4 -> ChampionshipGold
    TipPackageTier.ODD10 -> Color(0xFFFF8A3D)
    TipPackageTier.MEGA50 -> VioletMega
}

@Composable
fun CountryCodePill(
    countryCode: String,
    accent: Color = MaterialTheme.colorScheme.primary,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = accent.copy(alpha = 0.14f),
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f))
    ) {
        Text(
            text = countryCode.uppercase(Locale.US),
            style = MaterialTheme.typography.labelSmall,
            color = accent,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

@Composable
fun LiveBadgePill(
    clockText: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = LiveCrimson.copy(alpha = 0.18f),
        shape = RoundedCornerShape(999.dp),
        border = BorderStroke(1.dp, LiveCrimson.copy(alpha = 0.65f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(LiveCrimson)
            )
            Text(
                text = "LIVE • $clockText",
                style = MaterialTheme.typography.labelSmall,
                color = LiveCrimson,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun TeamCrestLogo(
    team: TeamInfo,
    size: Dp = 32.dp,
    modifier: Modifier = Modifier
) {
    if (!team.logoUrl.isNullOrBlank()) {
        SubcomposeAsyncImage(
            model = team.logoUrl,
            contentDescription = "${team.name} crest",
            contentScale = ContentScale.Fit,
            modifier = modifier
                .size(size)
                .clip(CircleShape),
            loading = {
                TeamMonogramCircle(team = team, size = size)
            },
            error = {
                TeamMonogramCircle(team = team, size = size)
            }
        )
    } else {
        TeamMonogramCircle(team = team, size = size, modifier = modifier)
    }
}

@Composable
private fun TeamMonogramCircle(
    team: TeamInfo,
    size: Dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = team.abbreviation.take(3),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1
        )
    }
}

@Composable
private fun TipCardTeamRow(
    team: TeamInfo,
    fallbackCountry: String,
    fallbackCountryCode: String,
    fallbackLeague: String,
    score: Int?,
    isLive: Boolean,
    accent: Color
) {
    val teamCountry = team.originCountry ?: fallbackCountry
    val teamCode = team.originCountryCode ?: fallbackCountryCode
    val teamLeague = team.domesticLeagueName ?: fallbackLeague
    val leagueSubtitle = if (isLive && !team.recordSummary.isNullOrBlank()) {
        "$teamCode • $teamCountry — $teamLeague (${team.recordSummary})"
    } else {
        "$teamCode • $teamCountry — $teamLeague"
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TeamCrestLogo(team = team, size = 26.dp)
        Spacer(Modifier.width(8.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = team.name,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = leagueSubtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (score != null && isLive) {
            Spacer(Modifier.width(8.dp))
            Surface(
                color = LiveCrimson.copy(alpha = 0.16f),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, LiveCrimson.copy(alpha = 0.50f))
            ) {
                Text(
                    text = score.toString(),
                    style = MaterialTheme.typography.titleMedium,
                    color = LiveCrimson,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                )
            }
        } else {
            team.recordSummary?.let { rec ->
                Spacer(Modifier.width(6.dp))
                Surface(
                    color = accent.copy(alpha = 0.10f),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = rec,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun TipPickCard(
    tip: BettingTip,
    onCardClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = tierAccentColor(tip.tier)
    val isLive = tip.match.isLive
    val borderColor = if (isLive) LiveCrimson.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outlineVariant

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onCardClick)
            .testTag("tip_card_${tip.id}"),
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(
            width = 1.dp,
            color = borderColor
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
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
                        countryCode = tip.match.originCountryCode,
                        accent = if (isLive) LiveCrimson else accent
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "${tip.match.originCountry} • ${tip.match.leagueName}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.width(8.dp))
                if (isLive) {
                    LiveBadgePill(
                        clockText = tip.match.matchClock ?: "IN PLAY",
                        modifier = Modifier.testTag("live_badge_${tip.id}")
                    )
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Schedule,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = tip.match.kickoffDisplay,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TipCardTeamRow(
                    team = tip.match.homeTeam,
                    fallbackCountry = tip.match.originCountry,
                    fallbackCountryCode = tip.match.originCountryCode,
                    fallbackLeague = tip.match.leagueName,
                    score = tip.match.homeScore,
                    isLive = isLive,
                    accent = accent
                )
                TipCardTeamRow(
                    team = tip.match.awayTeam,
                    fallbackCountry = tip.match.originCountry,
                    fallbackCountryCode = tip.match.originCountryCode,
                    fallbackLeague = tip.match.leagueName,
                    score = tip.match.awayScore,
                    isLive = isLive,
                    accent = accent
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = tip.marketTitle,
                        style = MaterialTheme.typography.titleSmall,
                        color = accent,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(2.dp))
                    if (isLive && tip.match.homeScore != null && tip.match.awayScore != null) {
                        val liveStatus = TipEngine.evaluateLivePickStatus(
                            marketType = tip.marketType,
                            homeScore = tip.match.homeScore,
                            awayScore = tip.match.awayScore
                        )
                        val isLeading = liveStatus == TipEngine.LivePickStatus.LEADING
                        Text(
                            text = "LIVE ${tip.match.homeScore}-${tip.match.awayScore} • ${if (isLeading) "Pick Leading" else "In Play"} • Tap for Review",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isLeading) TurfEmerald else LiveCrimson,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    } else {
                        Text(
                            text = "Confidence ${tip.confidencePercent}% • Tap for Team Review",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(Modifier.width(8.dp))

                Surface(
                    color = accent.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))
                ) {
                    Text(
                        text = String.format(Locale.US, "%.2f", tip.odds),
                        style = MaterialTheme.typography.labelLarge,
                        color = accent,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TipDetailBottomSheet(
    tip: BettingTip,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val accent = tierAccentColor(tip.tier)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = accent.copy(alpha = 0.18f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = "${tip.tier.badge} PICK",
                            style = MaterialTheme.typography.labelLarge,
                            color = accent,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                    CountryCodePill(
                        countryCode = tip.match.originCountryCode,
                        accent = TurfEmerald
                    )
                    if (tip.match.isLive) {
                        LiveBadgePill(clockText = tip.match.matchClock ?: "IN PLAY")
                    }
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("close_tip_sheet")
                ) {
                    Icon(Icons.Filled.Close, contentDescription = "Close tip details")
                }
            }

            Column {
                Text(
                    text = "${tip.match.homeTeam.shortName} vs ${tip.match.awayTeam.shortName}",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "${tip.match.originCountry} • ${tip.match.leagueName} • ${tip.match.kickoffDisplay}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (tip.match.isLive && tip.match.homeScore != null && tip.match.awayScore != null) {
                val liveStatus = TipEngine.evaluateLivePickStatus(
                    marketType = tip.marketType,
                    homeScore = tip.match.homeScore,
                    awayScore = tip.match.awayScore
                )
                val isLeading = liveStatus == TipEngine.LivePickStatus.LEADING
                val statusColor = if (isLeading) TurfEmerald else LiveCrimson

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("live_scoreboard_sheet_card"),
                    color = LiveCrimson.copy(alpha = 0.10f),
                    shape = MaterialTheme.shapes.medium,
                    border = BorderStroke(1.dp, LiveCrimson.copy(alpha = 0.45f))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            LiveBadgePill(clockText = tip.match.matchClock ?: "IN PLAY")
                            Surface(
                                color = statusColor.copy(alpha = 0.18f),
                                shape = RoundedCornerShape(999.dp)
                            ) {
                                Text(
                                    text = if (isLeading) "PICK LEADING" else "IN PLAY",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = statusColor,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                TeamCrestLogo(team = tip.match.homeTeam, size = 28.dp)
                                Text(
                                    text = tip.match.homeTeam.shortName,
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = "${tip.match.homeScore} - ${tip.match.awayScore}",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 12.dp)
                            )
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.End
                            ) {
                                Text(
                                    text = tip.match.awayTeam.shortName,
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.End,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                Spacer(Modifier.width(8.dp))
                                TeamCrestLogo(team = tip.match.awayTeam, size = 28.dp)
                            }
                        }

                        if (tip.match.goalScorers.isNotEmpty()) {
                            HorizontalDivider(color = LiveCrimson.copy(alpha = 0.25f))
                            val scorersText = tip.match.goalScorers.joinToString("  •  ") { g ->
                                val tag = when {
                                    g.isOwnGoal -> " (OG)"
                                    g.isPenalty -> " (P)"
                                    else -> ""
                                }
                                "${g.minute} ${g.scorerName}$tag".trim()
                            }
                            Text(
                                text = "Goals: $scorersText",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Tip Pick & Odds Card
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = MaterialTheme.shapes.medium,
                border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Recommended Selection",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = tip.marketTitle,
                                style = MaterialTheme.typography.titleLarge,
                                color = accent
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "Odds",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = String.format(Locale.US, "%.2f", tip.odds),
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.TrendingUp,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Model Confidence: ${tip.confidencePercent}%",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    LinearProgressIndicator(
                        progress = { tip.confidencePercent / 100f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(999.dp)),
                        color = accent,
                        trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
                    )

                    Text(
                        text = tip.rationale,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            // Team Review: Origin, Country & League Section
            Text(
                text = "Team Review • Origin, Country & League",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("team_review_origin_card"),
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = MaterialTheme.shapes.medium,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Public,
                            contentDescription = null,
                            tint = TurfEmerald,
                            modifier = Modifier.size(18.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Match Competition & Country",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${tip.match.originCountry} (${tip.match.originCountryCode}) • ${tip.match.leagueName}",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    val locationLine = listOfNotNull(
                        tip.match.venue?.takeIf { it.isNotBlank() },
                        tip.match.venueCity?.takeIf { it.isNotBlank() }
                    ).joinToString(" • ")

                    if (locationLine.isNotBlank()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.LocationOn,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Stadium & City",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = locationLine,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    TeamOriginReviewRow(
                        roleLabel = "HOME TEAM",
                        team = tip.match.homeTeam,
                        match = tip.match,
                        accent = TurfEmerald
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                    TeamOriginReviewRow(
                        roleLabel = "AWAY TEAM",
                        team = tip.match.awayTeam,
                        match = tip.match,
                        accent = SkyOddsBlue
                    )
                }
            }
        }
    }
}

@Composable
private fun TeamOriginReviewRow(
    roleLabel: String,
    team: TeamInfo,
    match: MatchEventItem,
    accent: Color
) {
    val formRatio = estimateFormRatio(team.recordSummary)
    val teamCountry = team.originCountry ?: match.originCountry
    val teamCountryCode = team.originCountryCode ?: match.originCountryCode
    val teamLeague = team.domesticLeagueName ?: match.leagueName

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            TeamCrestLogo(team = team, size = 36.dp)
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CountryCodePill(
                        countryCode = teamCountryCode,
                        accent = accent
                    )
                    Text(
                        text = "$roleLabel • $teamCountry",
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    text = team.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "From League: $teamLeague",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                team.standingSummary?.takeIf { it.isNotBlank() }?.let { standing ->
                    Text(
                        text = "Table: $standing",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "Record",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = team.recordSummary ?: "N/A",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        team.recentForm?.takeIf { it.isNotBlank() }?.let { formStr ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = "Recent Form:",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                formStr.takeLast(5).forEach { ch ->
                    val (badgeColor, label) = when (ch.uppercaseChar()) {
                        'W' -> TurfEmerald to "W"
                        'D' -> ChampionshipGold to "D"
                        'L' -> LiveCrimson to "L"
                        else -> MaterialTheme.colorScheme.outline to ch.toString()
                    }
                    Surface(
                        color = badgeColor.copy(alpha = 0.18f),
                        shape = RoundedCornerShape(4.dp),
                        border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.45f))
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            color = badgeColor,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                        )
                    }
                }
            }
        }

        LinearProgressIndicator(
            progress = { formRatio },
            modifier = Modifier
                .fillMaxWidth()
                .height(5.dp)
                .clip(RoundedCornerShape(999.dp)),
            color = accent,
            trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
        )
    }
}

private fun estimateFormRatio(record: String?): Float {
    if (record.isNullOrBlank()) return 0.5f
    val parts = record.split("-").mapNotNull { it.trim().toIntOrNull() }
    if (parts.size < 2) return 0.5f
    val wins = parts[0]
    val draws = if (parts.size >= 3) parts[1] else 0
    val losses = if (parts.size >= 3) parts[2] else parts[1]
    val total = (wins + draws + losses).coerceAtLeast(1)
    return ((wins + draws * 0.4f) / total.toFloat()).coerceIn(0.15f, 0.95f)
}
