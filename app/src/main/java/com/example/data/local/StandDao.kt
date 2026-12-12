package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface StandDao {
  @Query("SELECT * FROM stands ORDER BY id ASC")
  fun observeAllStands(): Flow<List<StandEntity>>

  @Query("SELECT * FROM stands WHERE id = :standId")
  suspend fun getStandById(standId: Long): StandEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertStand(stand: StandEntity): Long

  @Update
  suspend fun updateStand(stand: StandEntity)

  @Query("DELETE FROM stands WHERE id = :standId")
  suspend fun deleteStandById(standId: Long)
}
