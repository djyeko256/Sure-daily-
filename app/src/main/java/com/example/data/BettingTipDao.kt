package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.model.TipStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface BettingTipDao {
  @Query("SELECT * FROM betting_tips ORDER BY dateKey DESC, packageType ASC, id DESC")
  fun observeAllTips(): Flow<List<BettingTipEntity>>

  @Query("SELECT COUNT(*) FROM betting_tips")
  suspend fun countAll(): Int

  @Query("SELECT COUNT(*) FROM betting_tips WHERE dateKey = :dateKey")
  suspend fun countForDate(dateKey: String): Int

  @Query("SELECT COUNT(*) FROM betting_tips WHERE dateKey = :dateKey AND isAiGenerated = 1")
  suspend fun countAiForDate(dateKey: String): Int

  @Query("SELECT * FROM betting_tips WHERE dateKey < :todayKey AND status = :pendingStatus")
  suspend fun getPastPendingTips(
    todayKey: String,
    pendingStatus: TipStatus = TipStatus.PENDING,
  ): List<BettingTipEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertTips(tips: List<BettingTipEntity>)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertTip(tip: BettingTipEntity): Long

  @Query("UPDATE betting_tips SET status = :status WHERE id = :tipId")
  suspend fun updateStatus(tipId: Long, status: TipStatus)

  @Query("UPDATE betting_tips SET isBookmarked = :bookmarked WHERE id = :tipId")
  suspend fun updateBookmarked(tipId: Long, bookmarked: Boolean)

  @Query("DELETE FROM betting_tips WHERE dateKey = :dateKey AND isBookmarked = 0")
  suspend fun deleteUnbookmarkedForDate(dateKey: String)

  @Query("SELECT * FROM betting_tips WHERE dateKey = :dateKey")
  suspend fun getTipsForDate(dateKey: String): List<BettingTipEntity>

  @Query("DELETE FROM betting_tips WHERE id = :tipId")
  suspend fun deleteById(tipId: Long)
}
