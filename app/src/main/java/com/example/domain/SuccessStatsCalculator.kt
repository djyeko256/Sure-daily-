package com.example.domain

import com.example.data.BettingTipEntity
import com.example.data.DateUtils
import com.example.model.DailyPerformancePoint
import com.example.model.OverallStats
import com.example.model.PackageStats
import com.example.model.TipPackage
import com.example.model.TipStatus
import kotlin.math.roundToInt

object SuccessStatsCalculator {

  fun computeOverallStats(tips: List<BettingTipEntity>): OverallStats {
    val settled = tips.filter { it.status == TipStatus.WON || it.status == TipStatus.LOST }
    val won = settled.count { it.status == TipStatus.WON }
    val lost = settled.count { it.status == TipStatus.LOST }
    val pending = tips.count { it.status == TipStatus.PENDING }
    val winRate = if (settled.isNotEmpty()) (won.toFloat() / settled.size) * 100f else 0f

    val unitsProfit =
      settled.sumOf { tip ->
        if (tip.status == TipStatus.WON) (tip.combinedOdds - 1.0) else -1.0
      }
    val roi = if (settled.isNotEmpty()) ((unitsProfit / settled.size) * 100.0).toFloat() else 0f

    val (currentStreak, bestStreak) = computeStreaks(settled)

    return OverallStats(
      totalTips = tips.size,
      settledCount = settled.size,
      wonCount = won,
      lostCount = lost,
      pendingCount = pending,
      winRatePercent = winRate,
      unitsProfit = roundTwo(unitsProfit),
      roiPercent = roi,
      currentWinStreak = currentStreak,
      bestWinStreak = bestStreak,
    )
  }

  fun computePackageStats(tips: List<BettingTipEntity>): List<PackageStats> {
    return TipPackage.entries.map { pkg ->
      val pkgTips = tips.filter { it.packageType == pkg }
      val settled = pkgTips.filter { it.status == TipStatus.WON || it.status == TipStatus.LOST }
      val won = settled.count { it.status == TipStatus.WON }
      val lost = settled.count { it.status == TipStatus.LOST }
      val pending = pkgTips.count { it.status == TipStatus.PENDING }
      val winRate = if (settled.isNotEmpty()) (won.toFloat() / settled.size) * 100f else 0f
      val avgOdds =
        if (pkgTips.isNotEmpty()) roundTwo(pkgTips.map { it.combinedOdds }.average()) else 0.0
      val units =
        settled.sumOf { tip ->
          if (tip.status == TipStatus.WON) (tip.combinedOdds - 1.0) else -1.0
        }
      val (currentStreak, bestStreak) = computeStreaks(settled)

      PackageStats(
        tipPackage = pkg,
        totalTips = pkgTips.size,
        settledCount = settled.size,
        wonCount = won,
        lostCount = lost,
        pendingCount = pending,
        winRatePercent = winRate,
        avgOdds = avgOdds,
        unitsProfit = roundTwo(units),
        currentWinStreak = currentStreak,
        bestWinStreak = bestStreak,
      )
    }
  }

  fun computeDailyTimeline(tips: List<BettingTipEntity>): List<DailyPerformancePoint> {
    val grouped =
      tips
        .filter { it.status == TipStatus.WON || it.status == TipStatus.LOST }
        .groupBy { it.dateKey }
    val sortedDates = grouped.keys.sorted().takeLast(14)

    var cumulativeSettled = 0
    var cumulativeWon = 0
    var cumulativeUnits = 0.0

    return sortedDates.map { dateKey ->
      val dayTips = grouped[dateKey].orEmpty()
      val dayWon = dayTips.count { it.status == TipStatus.WON }
      val daySettled = dayTips.size
      val dayUnits =
        dayTips.sumOf { if (it.status == TipStatus.WON) (it.combinedOdds - 1.0) else -1.0 }

      cumulativeSettled += daySettled
      cumulativeWon += dayWon
      cumulativeUnits += dayUnits

      val dayWinRate = if (daySettled > 0) (dayWon.toFloat() / daySettled) * 100f else 0f
      val cumWinRate =
        if (cumulativeSettled > 0) (cumulativeWon.toFloat() / cumulativeSettled) * 100f else 0f

      DailyPerformancePoint(
        dateKey = dateKey,
        shortLabel = DateUtils.formatShortAxisDate(dateKey),
        settledCount = daySettled,
        wonCount = dayWon,
        dailyWinRatePercent = dayWinRate,
        cumulativeWinRatePercent = cumWinRate,
        cumulativeUnitsProfit = roundTwo(cumulativeUnits),
      )
    }
  }

  private fun computeStreaks(settledTips: List<BettingTipEntity>): Pair<Int, Int> {
    if (settledTips.isEmpty()) return 0 to 0
    val chronological = settledTips.sortedWith(compareBy({ it.dateKey }, { it.id }))
    var best = 0
    var running = 0
    for (tip in chronological) {
      if (tip.status == TipStatus.WON) {
        running++
        if (running > best) best = running
      } else {
        running = 0
      }
    }
    var current = 0
    for (tip in chronological.asReversed()) {
      if (tip.status == TipStatus.WON) current++ else break
    }
    return current to best
  }

  private fun roundTwo(value: Double): Double = (value * 100.0).roundToInt() / 100.0
}
