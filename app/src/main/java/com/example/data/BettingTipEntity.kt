package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import com.example.model.MatchLeg
import com.example.model.TipPackage
import com.example.model.TipStatus

@Entity(tableName = "betting_tips")
data class BettingTipEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val packageType: TipPackage,
  val dateKey: String,
  val title: String,
  val sport: String,
  val combinedOdds: Double,
  val confidencePercent: Int,
  val status: TipStatus,
  val legs: List<MatchLeg>,
  val analysisNote: String,
  val isBookmarked: Boolean = false,
  val isUserCustom: Boolean = false,
  val isAiGenerated: Boolean = false,
  val createdAtMillis: Long = System.currentTimeMillis(),
)

class BettingTypeConverters {
  @TypeConverter
  fun fromTipPackage(value: TipPackage): String = value.name

  @TypeConverter
  fun toTipPackage(value: String): TipPackage =
    runCatching { TipPackage.valueOf(value) }.getOrDefault(TipPackage.FREE_TIPS)

  @TypeConverter
  fun fromTipStatus(value: TipStatus): String = value.name

  @TypeConverter
  fun toTipStatus(value: String): TipStatus =
    runCatching { TipStatus.valueOf(value) }.getOrDefault(TipStatus.PENDING)

  @TypeConverter
  fun fromMatchLegs(legs: List<MatchLeg>): String {
    return legs.joinToString(separator = "\n") { leg ->
      listOf(
          leg.league.sanitize(),
          leg.matchName.sanitize(),
          leg.kickoffTime.sanitize(),
          leg.pick.sanitize(),
          leg.odds.toString(),
        )
        .joinToString(separator = "|")
    }
  }

  @TypeConverter
  fun toMatchLegs(raw: String): List<MatchLeg> {
    if (raw.isBlank()) return emptyList()
    return raw.split("\n").mapNotNull { line ->
      val parts = line.split("|")
      if (parts.size < 5) return@mapNotNull null
      MatchLeg(
        league = parts[0],
        matchName = parts[1],
        kickoffTime = parts[2],
        pick = parts[3],
        odds = parts[4].toDoubleOrNull() ?: 1.50,
      )
    }
  }

  private fun String.sanitize(): String = replace("|", "/").replace("\n", " ").trim()
}
