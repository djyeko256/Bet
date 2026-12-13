package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.PitchEdgeViewModel
import com.example.ui.components.TipDetailBottomSheet
import com.example.ui.screens.TipsPackagesScreen
import com.example.ui.theme.PitchEdgeTheme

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

    override fun onStop() {
        super.onStop()
        if (!isChangingConfigurations && ::viewModel.isInitialized) {
            viewModel.lockAllVipPackages()
        }
    }
}

@Composable
fun PitchEdgeApp(viewModel: PitchEdgeViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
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

        uiState.selectedTipDetail?.let { tip ->
            TipDetailBottomSheet(
                tip = tip,
                onDismiss = viewModel::dismissTipDetail
            )
        }
    }
}
