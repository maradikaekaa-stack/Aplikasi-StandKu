package com.example.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
  tableName = "stand_stocks",
  foreignKeys =
    [
      ForeignKey(
        entity = StandEntity::class,
        parentColumns = ["id"],
        childColumns = ["standId"],
        onDelete = ForeignKey.CASCADE,
      ),
      ForeignKey(
        entity = ProductEntity::class,
        parentColumns = ["id"],
        childColumns = ["productId"],
        onDelete = ForeignKey.CASCADE,
      ),
    ],
  indices = [Index(value = ["standId", "productId"], unique = true), Index(value = ["productId"])],
)
data class StandStockEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val standId: Long,
  val productId: Long,
  val quantity: Int,
  val lowStockThreshold: Int = 5,
  val updatedAt: Long = System.currentTimeMillis(),
)
