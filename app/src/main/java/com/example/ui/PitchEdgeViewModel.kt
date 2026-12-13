package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppPreferencesRepository
import com.example.data.FootballRepository
import com.example.data.TipEngine
import com.example.data.model.BettingTip
import com.example.data.model.MatchEventItem
import com.example.data.model.PackageResultSummary
import com.example.data.model.TipPackageBundle
import com.example.data.model.TipPackageTier
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PitchEdgeUiState(
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val matches: List<MatchEventItem> = emptyList(),
    val packages: List<TipPackageBundle> = emptyList(),
    val results: List<PackageResultSummary> = emptyList(),
    val selectedResultTierFilter: TipPackageTier? = null,
    val selectedTier: TipPackageTier = TipPackageTier.FREE,
    val unlockedTierIds: Set<String> = emptySet(),
    val passwordErrorForTier: TipPackageTier? = null,
    val isDarkTheme: Boolean = true,
    val selectedTipDetail: BettingTip? = null
) {
    val activePackage: TipPackageBundle?
        get() = packages.firstOrNull { it.tier == selectedTier }

    val filteredResults: List<PackageResultSummary>
        get() = if (selectedResultTierFilter == null) {
            results
        } else {
            results.filter { it.tier == selectedResultTierFilter }
        }

    fun isTierUnlocked(tier: TipPackageTier): Boolean =
        !tier.requiresPassword || tier.id in unlockedTierIds
}

class PitchEdgeViewModel(application: Application) : AndroidViewModel(application) {

    private val footballRepository = FootballRepository()
    private val prefsRepository = AppPreferencesRepository(application.applicationContext)

    private val _uiState = MutableStateFlow(PitchEdgeUiState())
    val uiState: StateFlow<PitchEdgeUiState> = _uiState.asStateFlow()

    init {
        observePreferences()
        loadTips(isInitial = true)
    }

    private fun observePreferences() {
        viewModelScope.launch {
            prefsRepository.preferencesFlow.collectLatest { prefs ->
                _uiState.update { state ->
                    state.copy(isDarkTheme = prefs.isDarkTheme)
                }
            }
        }
    }

    fun refreshTips() {
        loadTips(isInitial = false)
    }

    private fun loadTips(isInitial: Boolean) {
        viewModelScope.launch {
            _uiState.update { state ->
                state.copy(
                    isLoading = isInitial && state.packages.isEmpty(),
                    errorMessage = null
                )
            }

            footballRepository.fetchFeedData()
                .onSuccess { feed ->
                    val bundles = TipEngine.buildPackages(feed.upcomingFixtures)
                    val tierResults = TipEngine.buildTierResults(feed.finishedMatches)
                    _uiState.update { state ->
                        val refreshedTipDetail = state.selectedTipDetail?.let { prev ->
                            bundles.flatMap { it.tips }.firstOrNull { it.id == prev.id } ?: prev
                        }
                        state.copy(
                            isLoading = false,
                            errorMessage = null,
                            matches = feed.upcomingFixtures,
                            packages = bundles,
                            results = tierResults,
                            selectedTipDetail = refreshedTipDetail
                        )
                    }
                }
                .onFailure { throwable ->
                    _uiState.update { state ->
                        state.copy(
                            isLoading = false,
                            errorMessage = throwable.localizedMessage ?: "Failed to load football tips"
                        )
                    }
                }
        }
    }

    fun selectTier(tier: TipPackageTier) {
        _uiState.update {
            it.copy(
                selectedTier = tier,
                passwordErrorForTier = null
            )
        }
    }

    fun selectResultFilter(tier: TipPackageTier?) {
        _uiState.update { it.copy(selectedResultTierFilter = tier) }
    }

    fun submitPackagePassword(tier: TipPackageTier, passwordInput: String) {
        if (tier.verifyPassword(passwordInput)) {
            _uiState.update {
                it.copy(
                    passwordErrorForTier = null,
                    unlockedTierIds = it.unlockedTierIds + tier.id
                )
            }
        } else {
            _uiState.update {
                it.copy(passwordErrorForTier = tier)
            }
        }
    }

    fun lockAllVipPackages() {
        _uiState.update { state ->
            val currentTipStillUnlocked = state.selectedTipDetail?.let { !it.tier.requiresPassword } ?: false
            state.copy(
                unlockedTierIds = emptySet(),
                passwordErrorForTier = null,
                selectedTipDetail = if (currentTipStillUnlocked) state.selectedTipDetail else null
            )
        }
    }

    fun clearPasswordError() {
        _uiState.update { it.copy(passwordErrorForTier = null) }
    }

    fun toggleDarkTheme() {
        val next = !_uiState.value.isDarkTheme
        viewModelScope.launch {
            prefsRepository.setDarkTheme(next)
        }
    }

    fun openTipDetail(tip: BettingTip) {
        if (_uiState.value.isTierUnlocked(tip.tier)) {
            _uiState.update { it.copy(selectedTipDetail = tip) }
        }
    }

    fun dismissTipDetail() {
        _uiState.update { it.copy(selectedTipDetail = null) }
    }
}
