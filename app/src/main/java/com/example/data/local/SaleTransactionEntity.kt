package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
  tableName = "sale_transactions",
  indices = [Index(value = ["standId"]), Index(value = ["createdAt"])],
)
data class SaleTransactionEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val standId: Long,
  val standName: String,
  val productId: Long,
  val productName: String,
  val quantity: Int,
  val costPriceUnit: Long,
  val referencePriceUnit: Long,
  val negotiatedPriceUnit: Long,
  val totalRevenue: Long,
  val totalCost: Long,
  val marginAmount: Long,
  val diffFromReferenceTotal: Long,
  val role: String,
  val note: String = "",
  val createdAt: Long = System.currentTimeMillis(),
)
