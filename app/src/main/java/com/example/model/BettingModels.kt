package com.example.model

enum class TipPackage(
  val tierNumber: Int,
  val displayTitle: String,
  val shortTitle: String,
  val description: String,
  val targetOddsRange: String,
  val isVip: Boolean,
) {
  FREE_TIPS(
    tierNumber = 1,
    displayTitle = "1. Free Tips",
    shortTitle = "Free Tips",
    description = "Daily high-confidence single picks curated for steady hit rates.",
    targetOddsRange = "1.45 – 1.85",
    isVip = false,
  ),
  ODD_2_FREE(
    tierNumber = 2,
    displayTitle = "2. Odd 2 Free",
    shortTitle = "Odd 2 Free",
    description = "Balanced 2.00+ daily doubles across top leagues.",
    targetOddsRange = "2.00 – 2.90",
    isVip = false,
  ),
  ODD_4_PLUS(
    tierNumber = 3,
    displayTitle = "3. Odd 4 Plus",
    shortTitle = "Odd 4 Plus",
    description = "Multi-leg 4.00+ value combos targeting strong market edges.",
    targetOddsRange = "4.00 – 6.50",
    isVip = false,
  ),
  VIP_ODD_10_PLUS(
    tierNumber = 4,
    displayTitle = "4. VIP Odd 10+",
    shortTitle = "VIP Odd 10+",
    description = "Premium 10.00+ accumulator slips built from deep xG & form splits.",
    targetOddsRange = "10.00 – 18.00",
    isVip = true,
  ),
  MEGA_VIP_ODD_50_PLUS(
    tierNumber = 5,
    displayTitle = "5. Mega VIP Odd 50+",
    shortTitle = "Mega VIP 50+",
    description = "Ultra 50.00+ multi-league accumulator for maximum upside.",
    targetOddsRange = "50.00+",
    isVip = true,
  );

  companion object {
    fun fromTierNumber(tier: Int): TipPackage =
      entries.firstOrNull { it.tierNumber == tier } ?: FREE_TIPS
  }
}

enum class TipStatus(val label: String) {
  PENDING("PENDING"),
  WON("WON"),
  LOST("LOST"),
  VOID("VOID"),
}

data class MatchLeg(
  val league: String,
  val matchName: String,
  val kickoffTime: String,
  val pick: String,
  val odds: Double,
)

data class PackageStats(
  val tipPackage: TipPackage,
  val totalTips: Int,
  val settledCount: Int,
  val wonCount: Int,
  val lostCount: Int,
  val pendingCount: Int,
  val winRatePercent: Float,
  val avgOdds: Double,
  val unitsProfit: Double,
  val currentWinStreak: Int,
  val bestWinStreak: Int,
)

data class OverallStats(
  val totalTips: Int,
  val settledCount: Int,
  val wonCount: Int,
  val lostCount: Int,
  val pendingCount: Int,
  val winRatePercent: Float,
  val unitsProfit: Double,
  val roiPercent: Float,
  val currentWinStreak: Int,
  val bestWinStreak: Int,
)

data class DailyPerformancePoint(
  val dateKey: String,
  val shortLabel: String,
  val settledCount: Int,
  val wonCount: Int,
  val dailyWinRatePercent: Float,
  val cumulativeWinRatePercent: Float,
  val cumulativeUnitsProfit: Double,
)
