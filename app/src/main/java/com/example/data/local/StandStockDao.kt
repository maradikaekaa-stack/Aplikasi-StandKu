package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface StandStockDao {
  @Query("SELECT * FROM stand_stocks ORDER BY standId ASC, productId ASC")
  fun observeAllStocks(): Flow<List<StandStockEntity>>

  @Query("SELECT * FROM stand_stocks WHERE standId = :standId AND productId = :productId LIMIT 1")
  suspend fun getStock(standId: Long, productId: Long): StandStockEntity?

  @Query("SELECT * FROM stand_stocks WHERE id = :stockId LIMIT 1")
  suspend fun getStockById(stockId: Long): StandStockEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertStock(stock: StandStockEntity): Long

  @Query("UPDATE stand_stocks SET quantity = :quantity, updatedAt = :updatedAt WHERE id = :stockId")
  suspend fun updateQuantity(stockId: Long, quantity: Int, updatedAt: Long)

  @Query("DELETE FROM stand_stocks WHERE id = :stockId")
  suspend fun deleteStockById(stockId: Long)
}
