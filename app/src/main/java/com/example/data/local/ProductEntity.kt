package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "products")
data class ProductEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val name: String,
  val category: String,
  val costPrice: Long,
  val referencePrice: Long,
  val minNegotiatedPrice: Long,
  val createdAt: Long = System.currentTimeMillis(),
)
