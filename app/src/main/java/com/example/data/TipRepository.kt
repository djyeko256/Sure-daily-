package com.example.data

import com.example.model.TipStatus
import kotlinx.coroutines.flow.Flow

class TipRepository(private val dao: BettingTipDao) {

  val allTips: Flow<List<BettingTipEntity>> = dao.observeAllTips()

  suspend fun ensureDailyTipsSeeded(): Boolean {
    val total = dao.countAll()
    if (total == 0) {
      dao.insertTips(SeedTipsProvider.buildInitial14DaySeed())
      return true
    }

    val todayKey = DateUtils.todayDateKey()
    // Automatically settle past-day pending tips on day rollover so success stats stay up-to-date
    val stalePending = dao.getPastPendingTips(todayKey)
    for (tip in stalePending) {
      val settledStatus = SeedTipsProvider.settleStatusForRollover(tip.packageType, tip.dateKey)
      dao.updateStatus(tip.id, settledStatus)
    }

    if (dao.countForDate(todayKey) == 0) {
      dao.insertTips(SeedTipsProvider.generateDailySlateForToday(todayKey))
      return true
    }
    return false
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
