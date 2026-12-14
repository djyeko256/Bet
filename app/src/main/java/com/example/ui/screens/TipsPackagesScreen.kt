package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.R
import com.example.data.model.BettingTip
import com.example.data.model.TipPackageBundle
import com.example.data.model.TipPackageTier
import androidx.compose.foundation.shape.CircleShape
import com.example.ui.PitchEdgeUiState
import com.example.ui.components.TipPickCard
import com.example.ui.components.tierAccentColor
import com.example.ui.theme.ChampionshipGold
import com.example.ui.theme.LiveCrimson
import com.example.ui.theme.TurfEmerald
import kotlinx.coroutines.launch
import java.util.Locale

@Composable
fun TipsPackagesScreen(
    uiState: PitchEdgeUiState,
    onSelectTier: (TipPackageTier) -> Unit,
    onRefresh: () -> Unit,
    onToggleTheme: () -> Unit,
    onOpenTipDetail: (BettingTip) -> Unit,
    onSubmitPassword: (TipPackageTier, String) -> Unit,
    onClearPasswordError: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activePackage = uiState.activePackage
    val selectedTier = uiState.selectedTier
    val isSelectedUnlocked = uiState.isTierUnlocked(selectedTier)
    val context = LocalContext.current
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    val whatsappDisplayNumber = stringResource(R.string.customer_care_whatsapp_number)

    LazyColumn(
        state = listState,
        modifier = modifier
            .fillMaxSize()
            .testTag("tips_packages_list"),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Atmospheric Floodlight Stadium Hero Header
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .height(188.dp)
                    .clip(MaterialTheme.shapes.large)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_stadium_hero),
                    contentDescription = "Football stadium under floodlights",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.25f),
                                    Color(0xFF0A0F14).copy(alpha = 0.92f)
                                )
                            )
                        )
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.22f),
                            shape = RoundedCornerShape(999.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.app_name),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(0.dp)) {
                            IconButton(
                                onClick = {
                                    coroutineScope.launch {
                                        val aboutIdx = (listState.layoutInfo.totalItemsCount - 2).coerceAtLeast(0)
                                        listState.animateScrollToItem(aboutIdx)
                                    }
                                },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("hero_about_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Info,
                                    contentDescription = stringResource(R.string.about_title),
                                    tint = Color.White
                                )
                            }
                            IconButton(
                                onClick = {
                                    coroutineScope.launch {
                                        val lastIdx = (listState.layoutInfo.totalItemsCount - 1).coerceAtLeast(0)
                                        listState.animateScrollToItem(lastIdx)
                                    }
                                },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("hero_support_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.SupportAgent,
                                    contentDescription = stringResource(R.string.customer_care_title),
                                    tint = Color.White
                                )
                            }
                            IconButton(
                                onClick = onToggleTheme,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("theme_toggle_button")
                            ) {
                                Icon(
                                    imageVector = if (uiState.isDarkTheme) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                                    contentDescription = "Toggle theme",
                                    tint = Color.White
                                )
                            }
                            IconButton(
                                onClick = onRefresh,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("hero_refresh_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Refresh,
                                    contentDescription = stringResource(R.string.refresh_tips),
                                    tint = Color.White
                                )
                            }
                        }
                    }

                    Column {
                        Text(
                            text = stringResource(R.string.about_motto),
                            style = MaterialTheme.typography.labelSmall,
                            color = ChampionshipGold,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = stringResource(R.string.hero_title),
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = stringResource(R.string.hero_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.82f)
                        )
                    }
                }
            }
        }

        // 2. Five Packages Selector Strip (FREE, ODD2+, ODD4+, ODD10+, MEGA50+)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Tipping Packages",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(TipPackageTier.entries, key = { it.id }) { tier ->
                        val isSelected = tier == selectedTier
                        val isUnlocked = uiState.isTierUnlocked(tier)
                        val bundle = uiState.packages.firstOrNull { it.tier == tier }
                        val liveCount = bundle?.tips?.count { it.match.isLive } ?: 0
                        val accent = tierAccentColor(tier)

                        Surface(
                            modifier = Modifier
                                .width(148.dp)
                                .clip(MaterialTheme.shapes.medium)
                                .clickable { onSelectTier(tier) }
                                .testTag("package_tab_${tier.badge.lowercase()}"),
                            color = if (isSelected) accent.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceContainer,
                            shape = MaterialTheme.shapes.medium,
                            border = BorderStroke(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = if (isSelected) accent else MaterialTheme.colorScheme.outlineVariant
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "#${tier.packageNumber} ${tier.badge}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (isSelected) accent else MaterialTheme.colorScheme.onSurface
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        if (liveCount > 0) {
                                            Surface(
                                                color = LiveCrimson.copy(alpha = 0.20f),
                                                shape = RoundedCornerShape(999.dp)
                                            ) {
                                                Text(
                                                    text = "${liveCount} LIVE",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = LiveCrimson,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                                )
                                            }
                                        }
                                        if (tier.requiresPassword) {
                                            Icon(
                                                imageVector = if (isUnlocked) Icons.Filled.LockOpen else Icons.Filled.Lock,
                                                contentDescription = if (isUnlocked) "Unlocked" else "Locked",
                                                tint = if (isUnlocked) TurfEmerald else accent,
                                                modifier = Modifier.size(15.dp)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = tier.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (!isUnlocked) {
                                        "Locked • ${tier.targetOddsLabel}"
                                    } else if (bundle != null) {
                                        "${String.format(Locale.US, "%.2f", bundle.combinedOdds)}x • ${bundle.tips.size} picks"
                                    } else {
                                        tier.targetOddsLabel
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = accent
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3. Password Gate for Locked VIP Tiers OR Unlocked Package Tips
        if (!isSelectedUnlocked) {
            item(key = "lock_gate_${selectedTier.id}") {
                LockedPackageGateCard(
                    tier = selectedTier,
                    showInvalidError = uiState.passwordErrorForTier == selectedTier,
                    whatsappNumber = whatsappDisplayNumber,
                    onSubmitPassword = { input -> onSubmitPassword(selectedTier, input) },
                    onClearError = onClearPasswordError,
                    onContactAdminWhatsApp = {
                        openWhatsAppSupport(
                            context = context,
                            localNumber = whatsappDisplayNumber,
                            customText = "Hello Admin, I need the access password for ${selectedTier.badge} package in SURE TIPS D."
                        )
                    },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        } else if (uiState.isLoading) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator()
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = "Loading football tip packages...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else if (uiState.errorMessage != null && uiState.packages.isEmpty()) {
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = MaterialTheme.shapes.medium
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = stringResource(R.string.offline_notice),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                        Button(
                            onClick = onRefresh,
                            modifier = Modifier.testTag("retry_fetch_button")
                        ) {
                            Text(stringResource(R.string.retry))
                        }
                    }
                }
            }
        } else if (activePackage != null) {
            item {
                PackageSpotlightCard(
                    bundle = activePackage,
                    lastUpdatedDisplay = uiState.lastUpdatedDisplay,
                    isLiveSyncing = uiState.isLiveSyncing,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            items(activePackage.tips, key = { it.id }) { tip ->
                TipPickCard(
                    tip = tip,
                    onCardClick = { onOpenTipDetail(tip) },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        } else {
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = MaterialTheme.shapes.medium
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.SportsSoccer,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(36.dp)
                        )
                        Text(
                            text = "No tips available right now",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Button(onClick = onRefresh) {
                            Text("Refresh Tips")
                        }
                    }
                }
            }
        }

        // 4. Customer Care WhatsApp Card
        item {
            CustomerCareCard(
                phoneNumber = whatsappDisplayNumber,
                onChatWhatsApp = {
                    openWhatsAppSupport(
                        context = context,
                        localNumber = whatsappDisplayNumber,
                        customText = "Hello Customer Care, I need assistance with SURE TIPS D."
                    )
                },
                onCopyNumber = { copySupportNumber(context, whatsappDisplayNumber) },
                onDialNumber = { dialSupportNumber(context, whatsappDisplayNumber) },
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        // 5. About SURE TIPS D Card
        item(key = "about_sure_tips_d") {
            AboutSureTipsCard(
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = stringResource(R.string.disclaimer_text),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "${stringResource(R.string.app_name)} v${BuildConfig.VERSION_NAME}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
                    modifier = Modifier.testTag("app_version_text")
                )
            }
        }
    }
}

@Composable
private fun LockedPackageGateCard(
    tier: TipPackageTier,
    showInvalidError: Boolean,
    whatsappNumber: String,
    onSubmitPassword: (String) -> Unit,
    onClearError: () -> Unit,
    onContactAdminWhatsApp: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = tierAccentColor(tier)
    var passwordInput by remember(tier.id) { mutableStateOf("") }
    var passwordVisible by remember(tier.id) { mutableStateOf(false) }
    val keyboardController = LocalSoftwareKeyboardController.current

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("locked_package_gate_${tier.badge.lowercase()}"),
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.55f))
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    color = accent.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier
                            .padding(12.dp)
                            .size(28.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${tier.badge} • ${stringResource(R.string.locked_package_title)}",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = stringResource(R.string.locked_package_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            OutlinedTextField(
                value = passwordInput,
                onValueChange = {
                    passwordInput = it
                    if (showInvalidError) onClearError()
                },
                label = { Text(stringResource(R.string.password_field_label)) },
                isError = showInvalidError,
                singleLine = true,
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = {
                        keyboardController?.hide()
                        onSubmitPassword(passwordInput)
                    }
                ),
                trailingIcon = {
                    IconButton(
                        onClick = { passwordVisible = !passwordVisible },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = if (passwordVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                            contentDescription = if (passwordVisible) "Hide password" else "Show password"
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("package_password_input")
            )

            if (showInvalidError) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("invalid_password_banner"),
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = MaterialTheme.shapes.medium,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f))
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ErrorOutline,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error
                            )
                            Text(
                                text = stringResource(R.string.invalid_password_error),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Button(
                            onClick = onContactAdminWhatsApp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("error_contact_admin_whatsapp_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = TurfEmerald,
                                contentColor = Color(0xFF0A0F14)
                            ),
                            shape = MaterialTheme.shapes.medium
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Chat,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Contact Admin on WhatsApp ($whatsappNumber)",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }

            Button(
                onClick = {
                    keyboardController?.hide()
                    onSubmitPassword(passwordInput)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("unlock_package_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = accent,
                    contentColor = Color(0xFF0A0F14)
                ),
                shape = MaterialTheme.shapes.medium
            ) {
                Icon(
                    imageVector = Icons.Filled.LockOpen,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.unlock_package_cta),
                    style = MaterialTheme.typography.labelLarge
                )
            }

            if (!showInvalidError) {
                OutlinedButton(
                    onClick = onContactAdminWhatsApp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("need_password_whatsapp_button"),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Chat,
                        contentDescription = null,
                        tint = TurfEmerald,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.contact_admin_whatsapp),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun CustomerCareCard(
    phoneNumber: String,
    onChatWhatsApp: () -> Unit,
    onCopyNumber: () -> Unit,
    onDialNumber: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("customer_care_card"),
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, TurfEmerald.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    color = TurfEmerald.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.SupportAgent,
                        contentDescription = null,
                        tint = TurfEmerald,
                        modifier = Modifier
                            .padding(10.dp)
                            .size(26.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.customer_care_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = stringResource(R.string.customer_care_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                shape = MaterialTheme.shapes.small,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "WhatsApp Support",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = phoneNumber,
                        style = MaterialTheme.typography.titleMedium,
                        color = TurfEmerald,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.testTag("customer_care_number_text")
                    )
                }
            }

            Button(
                onClick = onChatWhatsApp,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("customer_care_whatsapp_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = TurfEmerald,
                    contentColor = Color(0xFF0A0F14)
                ),
                shape = MaterialTheme.shapes.medium
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Chat,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.customer_care_chat_cta),
                    style = MaterialTheme.typography.labelLarge
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onCopyNumber,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("customer_care_copy_button"),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Icon(
                        imageVector = Icons.Filled.ContentCopy,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.customer_care_copy_cta))
                }
                OutlinedButton(
                    onClick = onDialNumber,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("customer_care_call_button"),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Icon(
                        imageVector = Icons.Filled.Call,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.customer_care_call_cta))
                }
            }
        }
    }
}

private fun openWhatsAppSupport(
    context: Context,
    localNumber: String,
    customText: String
) {
    val normalized = if (localNumber.startsWith("0")) {
        "256" + localNumber.drop(1)
    } else {
        localNumber.filter { it.isDigit() }
    }
    val message = Uri.encode(customText)
    val waUri = Uri.parse("https://wa.me/$normalized?text=$message")
    val intent = Intent(Intent.ACTION_VIEW, waUri)
    try {
        context.startActivity(intent)
    } catch (_: Exception) {
        copySupportNumber(context, localNumber)
        Toast.makeText(
            context,
            "WhatsApp not found. Number $localNumber copied.",
            Toast.LENGTH_SHORT
        ).show()
    }
}

private fun copySupportNumber(context: Context, number: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    clipboard?.setPrimaryClip(ClipData.newPlainText("Customer Care WhatsApp", number))
    Toast.makeText(context, "Copied $number", Toast.LENGTH_SHORT).show()
}

private fun dialSupportNumber(context: Context, number: String) {
    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$number"))
    try {
        context.startActivity(intent)
    } catch (_: Exception) {
        copySupportNumber(context, number)
        Toast.makeText(context, "Number $number copied.", Toast.LENGTH_SHORT).show()
    }
}

@Composable
private fun AboutSureTipsCard(
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("about_sure_tips_d_card"),
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, ChampionshipGold.copy(alpha = 0.45f))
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        color = ChampionshipGold.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.EmojiEvents,
                            contentDescription = null,
                            tint = ChampionshipGold,
                            modifier = Modifier
                                .padding(10.dp)
                                .size(26.dp)
                        )
                    }
                    Column {
                        Text(
                            text = stringResource(R.string.about_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "v${BuildConfig.VERSION_NAME} • Official Match Analytics",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Surface(
                color = ChampionshipGold.copy(alpha = 0.14f),
                shape = MaterialTheme.shapes.small,
                border = BorderStroke(1.dp, ChampionshipGold.copy(alpha = 0.40f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = stringResource(R.string.about_motto),
                    style = MaterialTheme.typography.titleMedium,
                    color = ChampionshipGold,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                        .testTag("about_motto_text")
                )
            }

            Text(
                text = stringResource(R.string.about_description),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("5 Tiers", "Live Scores", "Team Review").forEach { tag ->
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Text(
                            text = tag,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PackageSpotlightCard(
    bundle: TipPackageBundle,
    lastUpdatedDisplay: String?,
    isLiveSyncing: Boolean,
    modifier: Modifier = Modifier
) {
    val accent = tierAccentColor(bundle.tier)
    val liveCount = bundle.tips.count { it.match.isLive }

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.5f))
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
                                text = "PACKAGE ${bundle.tier.packageNumber} • ${bundle.tier.badge}",
                                style = MaterialTheme.typography.labelMedium,
                                color = accent,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = bundle.tier.riskLabel,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = bundle.tier.subtitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (liveCount > 0) {
                            "${bundle.tips.size} picks • $liveCount playing live now"
                        } else {
                            "${bundle.tips.size} curated match picks"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (liveCount > 0) LiveCrimson else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (bundle.tier == TipPackageTier.ODD10 || bundle.tier == TipPackageTier.MEGA50) {
                    Image(
                        painter = painterResource(id = R.drawable.img_vip_crest),
                        contentDescription = "${bundle.tier.badge} crest",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(64.dp)
                            .clip(MaterialTheme.shapes.medium)
                    )
                } else {
                    Surface(
                        color = accent.copy(alpha = 0.14f),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier
                                .padding(14.dp)
                                .size(28.dp)
                        )
                    }
                }
            }

            if (liveCount > 0 || lastUpdatedDisplay != null) {
                Surface(
                    color = if (liveCount > 0) LiveCrimson.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceContainerHigh,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(if (liveCount > 0) LiveCrimson else TurfEmerald)
                            )
                            Text(
                                text = when {
                                    isLiveSyncing -> "Updating live scores..."
                                    liveCount > 0 -> "$liveCount Live Match${if (liveCount > 1) "es" else ""} • Auto Live Scores"
                                    else -> "Auto Live Score Sync Active"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (liveCount > 0) LiveCrimson else TurfEmerald,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        lastUpdatedDisplay?.let { stamp ->
                            Text(
                                text = stamp,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    modifier = Modifier.weight(1f),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    shape = MaterialTheme.shapes.small
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            text = "Combined Odds",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = String.format(Locale.US, "%.2fx", bundle.combinedOdds),
                            style = MaterialTheme.typography.headlineSmall,
                            color = accent,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Surface(
                    modifier = Modifier.weight(1f),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    shape = MaterialTheme.shapes.small
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            text = "Avg Confidence",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${bundle.avgConfidence}%",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
