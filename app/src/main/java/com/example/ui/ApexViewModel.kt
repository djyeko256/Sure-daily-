package com.example.ui

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.BettingTipEntity
import com.example.data.DateUtils
import com.example.data.TipRepository
import com.example.domain.SuccessStatsCalculator
import com.example.model.DailyPerformancePoint
import com.example.model.OverallStats
import com.example.model.PackageStats
import com.example.model.TipPackage
import com.example.model.TipStatus
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val TAG = "ApexViewModel"

enum class DateFilter(val label: String) {
  TODAY("Today"),
  HISTORY("History"),
  SAVED("Tracked"),
}

sealed interface AiGenerationState {
  data object Idle : AiGenerationState
  data object Loading : AiGenerationState
  data object Success : AiGenerationState
  data class Error(val message: String) : AiGenerationState
}

data class ApexUiState(
  val isLoading: Boolean = true,
  val aiGenerationState: AiGenerationState = AiGenerationState.Idle,
  val todayDisplayDate: String = DateUtils.todayDateKey(),
  val selectedPackageFilter: TipPackage? = null,
  val selectedDateFilter: DateFilter = DateFilter.TODAY,
  val allTips: List<BettingTipEntity> = emptyList(),
  val filteredTips: List<BettingTipEntity> = emptyList(),
  val overallStats: OverallStats =
    OverallStats(0, 0, 0, 0, 0, 0f, 0.0, 0f, 0, 0),
  val packageStats: List<PackageStats> = emptyList(),
  val dailyTimeline: List<DailyPerformancePoint> = emptyList(),
  val statsPackageFilter: TipPackage? = null,
  val statsOutcomeFilter: TipStatus? = null,
  val selectedTipDetail: BettingTipEntity? = null,
)

private data class FilterSelection(
  val packageFilter: TipPackage? = null,
  val dateFilter: DateFilter = DateFilter.TODAY,
  val statsPackageFilter: TipPackage? = null,
  val statsOutcomeFilter: TipStatus? = null,
  val selectedTipId: Long? = null,
)

class ApexViewModel(application: Application) : AndroidViewModel(application) {

  private val repository: TipRepository =
    TipRepository(AppDatabase.getInstance(application).bettingTipDao())

  private val filters = MutableStateFlow(FilterSelection())
  private val aiState = MutableStateFlow<AiGenerationState>(AiGenerationState.Idle)
  private var variantCounter = 0

  val uiState: StateFlow<ApexUiState> =
    combine(repository.allTips, filters, aiState) { tips, selection, currentAiState ->
        val todayKey = DateUtils.todayDateKey()
        val filtered =
          tips.filter { tip ->
            val matchesPackage =
              selection.packageFilter == null || tip.packageType == selection.packageFilter
            val matchesDate =
              when (selection.dateFilter) {
                DateFilter.TODAY -> tip.dateKey == todayKey
                DateFilter.HISTORY -> tip.dateKey != todayKey
                DateFilter.SAVED -> tip.isBookmarked
              }
            matchesPackage && matchesDate
          }.sortedWith(
            compareBy<BettingTipEntity> { it.packageType.tierNumber }
              .thenByDescending { it.dateKey }
          )

        ApexUiState(
          isLoading = false,
          aiGenerationState = currentAiState,
          todayDisplayDate = todayKey,
          selectedPackageFilter = selection.packageFilter,
          selectedDateFilter = selection.dateFilter,
          allTips = tips,
          filteredTips = filtered,
          overallStats = SuccessStatsCalculator.computeOverallStats(tips),
          packageStats = SuccessStatsCalculator.computePackageStats(tips),
          dailyTimeline = SuccessStatsCalculator.computeDailyTimeline(tips),
          statsPackageFilter = selection.statsPackageFilter,
          statsOutcomeFilter = selection.statsOutcomeFilter,
          selectedTipDetail = tips.firstOrNull { it.id == selection.selectedTipId },
        )
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ApexUiState(),
      )

  init {
    checkDailyTipsRollover()
  }

  fun checkDailyTipsRollover() {
    if (aiState.value is AiGenerationState.Loading) return
    viewModelScope.launch {
      try {
        repository.ensureHistoryAndSettlePastDays()
        if (!repository.hasAiTipsForToday()) {
          generateDailyAiTipsInternal(variantNumber = 0)
        }
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        Log.e(TAG, "Failed daily rollover check", e)
        aiState.value =
          AiGenerationState.Error(e.localizedMessage ?: "Failed to check daily AI tips.")
      }
    }
  }

  fun regenerateDailyAiTips() {
    if (aiState.value is AiGenerationState.Loading) return
    variantCounter += 1
    val nextVariant = variantCounter
    viewModelScope.launch { generateDailyAiTipsInternal(variantNumber = nextVariant) }
  }

  private suspend fun generateDailyAiTipsInternal(variantNumber: Int) {
    aiState.value = AiGenerationState.Loading
    try {
      repository.generateAndSaveTodayAiTips(variantNumber = variantNumber)
      aiState.value = AiGenerationState.Success
    } catch (e: TimeoutCancellationException) {
      Log.e(TAG, "Gemini daily tips generation timed out", e)
      aiState.value =
        AiGenerationState.Error("AI tip generation timed out. Check connection and retry.")
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Log.e(TAG, "Gemini daily tips generation failed", e)
      aiState.value =
        AiGenerationState.Error(e.localizedMessage ?: "AI tip generation failed. Please retry.")
    }
  }

  fun selectPackageFilter(tipPackage: TipPackage?) {
    filters.update { it.copy(packageFilter = tipPackage) }
  }

  fun selectDateFilter(dateFilter: DateFilter) {
    filters.update { it.copy(dateFilter = dateFilter) }
  }

  fun jumpToPackageTips(tipPackage: TipPackage) {
    filters.update { it.copy(packageFilter = tipPackage, dateFilter = DateFilter.TODAY) }
  }

  fun selectStatsPackageFilter(tipPackage: TipPackage?) {
    filters.update { it.copy(statsPackageFilter = tipPackage) }
  }

  fun selectStatsOutcomeFilter(status: TipStatus?) {
    filters.update { it.copy(statsOutcomeFilter = status) }
  }

  fun openTipDetail(tipId: Long) {
    filters.update { it.copy(selectedTipId = tipId) }
  }

  fun closeTipDetail() {
    filters.update { it.copy(selectedTipId = null) }
  }

  fun updateTipStatus(tipId: Long, status: TipStatus) {
    viewModelScope.launch { repository.updateTipStatus(tipId, status) }
  }

  fun toggleBookmark(tip: BettingTipEntity) {
    viewModelScope.launch { repository.toggleBookmark(tip.id, tip.isBookmarked) }
  }

  fun deleteTip(tipId: Long) {
    viewModelScope.launch {
      repository.deleteTip(tipId)
      filters.update { it.copy(selectedTipId = null) }
    }
  }
}
