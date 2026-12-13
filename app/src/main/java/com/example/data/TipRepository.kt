package com.example.data

import com.example.ai.AiDailyTipsGenerator
import com.example.model.TipStatus
import kotlinx.coroutines.flow.Flow

class TipRepository(
  private val dao: BettingTipDao,
  private val aiGenerator: AiDailyTipsGenerator = AiDailyTipsGenerator(),
) {

  val allTips: Flow<List<BettingTipEntity>> = dao.observeAllTips()

  suspend fun ensureHistoryAndSettlePastDays() {
    if (dao.countAll() == 0) {
      dao.insertTips(SeedTipsProvider.build14DayHistoryOnly())
    }

    val todayKey = DateUtils.todayDateKey()
    val stalePending = dao.getPastPendingTips(todayKey)
    for (tip in stalePending) {
      val settledStatus = SeedTipsProvider.settleStatusForRollover(tip.packageType, tip.dateKey)
      dao.updateStatus(tip.id, settledStatus)
    }
  }

  suspend fun hasAiTipsForToday(): Boolean = dao.countAiForDate(DateUtils.todayDateKey()) > 0

  suspend fun generateAndSaveTodayAiTips(variantNumber: Int = 0) {
    val todayKey = DateUtils.todayDateKey()
    val generated = aiGenerator.generateDailyTips(dateKey = todayKey, variantNumber = variantNumber)
    dao.deleteUnbookmarkedForDate(todayKey)
    val bookmarkedPackages = dao.getTipsForDate(todayKey).map { it.packageType }.toSet()
    val tipsToInsert = generated.filter { it.packageType !in bookmarkedPackages }
    if (tipsToInsert.isNotEmpty()) {
      dao.insertTips(tipsToInsert)
    }
  }

  suspend fun updateTipStatus(tipId: Long, status: TipStatus) {
    dao.updateStatus(tipId, status)
  }

  suspend fun toggleBookmark(tipId: Long, currentlyBookmarked: Boolean) {
    dao.updateBookmarked(tipId, !currentlyBookmarked)
  }

  suspend fun deleteTip(tipId: Long) {
    dao.deleteById(tipId)
  }
}
