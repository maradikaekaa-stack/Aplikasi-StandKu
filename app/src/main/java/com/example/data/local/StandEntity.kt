package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "stands")
data class StandEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val name: String,
  val location: String,
  val colorTagIndex: Int = 0,
  val createdAt: Long = System.currentTimeMillis(),
)
