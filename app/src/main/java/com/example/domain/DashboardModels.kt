package com.example.domain

import com.example.data.local.ProductEntity
import com.example.data.local.StandEntity
import com.example.data.local.StandStockEntity

enum class PeriodFilter(val label: String) {
  TODAY("Hari Ini"),
  SEVEN_DAYS("7 Hari"),
  THIRTY_DAYS("30 Hari"),
  ALL("Semua"),
}

enum class MarginHealth(val label: String) {
  HEALTHY("Untung Sehat"),
  THIN("Margin Tipis"),
  LOSS("Rugi / Impas"),
}

enum class HistoryMarginFilter(val label: String) {
  ALL("Semua"),
  HEALTHY("Untung Sehat"),
  THIN("Margin Tipis"),
  LOSS("Rugi / Impas"),
}

data class StandStockDetail(
  val stock: StandStockEntity,
  val stand: StandEntity,
  val product: ProductEntity,
) {
  val isLowStock: Boolean
    get() = stock.quantity <= stock.lowStockThreshold

  val stockCostValue: Long
    get() = stock.quantity * product.costPrice
}

data class StandSummary(
  val stand: StandEntity,
  val totalRevenue: Long,
  val totalCost: Long,
  val totalMargin: Long,
  val marginPercent: Double,
  val transactionCount: Int,
  val unitsSold: Int,
  val totalStockUnits: Int,
  val lowStockItemCount: Int,
  val stockCostAssetValue: Long,
  val totalNegotiationDiffFromBandrol: Long,
)

data class OverallSummary(
  val totalRevenue: Long,
  val totalCost: Long,
  val totalMargin: Long,
  val marginPercent: Double,
  val transactionCount: Int,
  val unitsSold: Int,
  val totalStockUnits: Int,
  val lowStockCount: Int,
  val totalStockAssetValue: Long,
)

data class NegotiationPreview(
  val costPriceUnit: Long,
  val referencePriceUnit: Long,
  val minNegotiatedPriceUnit: Long,
  val negotiatedPriceUnit: Long,
  val quantity: Int,
  val marginPerUnit: Long,
  val totalMargin: Long,
  val totalRevenue: Long,
  val totalCost: Long,
  val marginPercent: Double,
  val diffFromBandrolPerUnit: Long,
  val diffFromBandrolTotal: Long,
  val health: MarginHealth,
)

fun evaluateMarginHealth(
  negotiatedPriceUnit: Long,
  costPriceUnit: Long,
  minNegotiatedPriceUnit: Long,
): MarginHealth {
  return when {
    negotiatedPriceUnit <= costPriceUnit -> MarginHealth.LOSS
    negotiatedPriceUnit < minNegotiatedPriceUnit -> MarginHealth.THIN
    else -> MarginHealth.HEALTHY
  }
}
