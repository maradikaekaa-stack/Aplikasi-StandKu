package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SaleTransactionDao {
  @Query("SELECT * FROM sale_transactions ORDER BY createdAt DESC, id DESC")
  fun observeAllTransactions(): Flow<List<SaleTransactionEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertTransaction(transaction: SaleTransactionEntity): Long

  @Query("DELETE FROM sale_transactions WHERE id = :transactionId")
  suspend fun deleteTransactionById(transactionId: Long)
}
