package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.SportsSoccer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.PitchEdgeViewModel
import com.example.ui.components.TipDetailBottomSheet
import com.example.ui.screens.ResultsScreen
import com.example.ui.screens.TipsPackagesScreen
import com.example.ui.theme.PitchEdgeTheme

private enum class AppTab(
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    PACKAGES(
        labelRes = R.string.nav_packages,
        selectedIcon = Icons.Filled.SportsSoccer,
        unselectedIcon = Icons.Outlined.SportsSoccer,
        testTag = "nav_tab_packages"
    ),
    RESULTS(
        labelRes = R.string.nav_results,
        selectedIcon = Icons.Filled.EmojiEvents,
        unselectedIcon = Icons.Outlined.EmojiEvents,
        testTag = "nav_tab_results"
    )
}

class MainActivity : ComponentActivity() {

    private lateinit var viewModel: PitchEdgeViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        viewModel = ViewModelProvider(this)[PitchEdgeViewModel::class.java]
        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            PitchEdgeTheme(darkTheme = uiState.isDarkTheme) {
                PitchEdgeApp(viewModel = viewModel)
            }
        }
    }

    override fun onStart() {
        super.onStart()
        if (::viewModel.isInitialized) {
            viewModel.setForegroundActive(true)
        }
    }

    override fun onStop() {
        super.onStop()
        if (::viewModel.isInitialized) {
            viewModel.setForegroundActive(false)
            if (!isChangingConfigurations) {
                viewModel.lockAllVipPackages()
            }
        }
    }
}

@Composable
fun PitchEdgeApp(viewModel: PitchEdgeViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var currentTab by rememberSaveable { mutableStateOf(AppTab.PACKAGES) }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        AppTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                modifier = Modifier.testTag(tab.testTag),
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes)
                                    )
                                },
                                label = { Text(stringResource(tab.labelRes)) }
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        AppTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                modifier = Modifier.testTag(tab.testTag),
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes)
                                    )
                                },
                                label = { Text(stringResource(tab.labelRes)) }
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    when (currentTab) {
                        AppTab.PACKAGES -> {
                            TipsPackagesScreen(
                                uiState = uiState,
                                onSelectTier = viewModel::selectTier,
                                onRefresh = viewModel::refreshTips,
                                onToggleTheme = viewModel::toggleDarkTheme,
                                onOpenTipDetail = viewModel::openTipDetail,
                                onSubmitPassword = viewModel::submitPackagePassword,
                                onClearPasswordError = viewModel::clearPasswordError,
                                modifier = Modifier
                                    .widthIn(max = 780.dp)
                                    .fillMaxSize()
                            )
                        }

                        AppTab.RESULTS -> {
                            ResultsScreen(
                                uiState = uiState,
                                onSelectResultFilter = viewModel::selectResultFilter,
                                onRefresh = viewModel::refreshTips,
                                onNavigateBackToPackages = { currentTab = AppTab.PACKAGES },
                                modifier = Modifier
                                    .widthIn(max = 780.dp)
                                    .fillMaxSize()
                            )
                        }
                    }
                }
            }
        }

        uiState.selectedTipDetail?.let { tip ->
            TipDetailBottomSheet(
                tip = tip,
                onDismiss = viewModel::dismissTipDetail
            )
        }
    }
}
