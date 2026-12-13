package com.example

import com.example.data.SeedTipsProvider
import com.example.domain.SuccessStatsCalculator
import com.example.model.TipPackage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

  @Test
  fun `seed data includes all 5 requested packages`() {
    val seed = SeedTipsProvider.buildInitial14DaySeed()
    val distinctPackages = seed.map { it.packageType }.toSet()
    assertEquals(TipPackage.entries.toSet(), distinctPackages)
    assertTrue(seed.isNotEmpty())
  }

  @Test
  fun `daily slate delivers fresh tips for every day across all 5 packages`() {
    val dayOne = SeedTipsProvider.generateDailySlateForToday("2026-12-13")
    val dayTwo = SeedTipsProvider.generateDailySlateForToday("2026-12-14")

    assertEquals(TipPackage.entries.toSet(), dayOne.map { it.packageType }.toSet())
    assertEquals(TipPackage.entries.toSet(), dayTwo.map { it.packageType }.toSet())
    assertNotEquals(dayOne.first().title, dayTwo.first().title)
  }

  @Test
  fun `stats calculator computes valid win rates and timeline`() {
    val seed = SeedTipsProvider.buildInitial14DaySeed()
    val overall = SuccessStatsCalculator.computeOverallStats(seed)
    val perPackage = SuccessStatsCalculator.computePackageStats(seed)
    val timeline = SuccessStatsCalculator.computeDailyTimeline(seed)

    assertTrue(overall.settledCount > 0)
    assertTrue(overall.winRatePercent in 1f..100f)
    assertEquals(5, perPackage.size)
    assertTrue(timeline.size >= 10)
  }
}
