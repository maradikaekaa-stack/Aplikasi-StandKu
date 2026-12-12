package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddBusiness
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.PeriodFilter
import com.example.domain.StandSummary
import com.example.domain.formatPercent
import com.example.domain.formatRupiah
import com.example.domain.formatSignedRupiah
import com.example.ui.StandKuUiState
import com.example.ui.components.EmptyStandOnboardingCard
import com.example.ui.components.InfoStatTile
import com.example.ui.components.SectionHeaderRow
import com.example.ui.components.StandBadgeChip
import com.example.ui.components.StandComparisonChart
import com.example.ui.theme.LossRed
import com.example.ui.theme.ProfitGreen
import com.example.ui.theme.ThinAmber
import com.example.ui.theme.ThinAmberSoft

@Composable
fun DashboardScreen(
  uiState: StandKuUiState,
  onSelectPeriod: (PeriodFilter) -> Unit,
  onSelectStandFilter: (Long?) -> Unit,
  onOpenCashierForStand: (Long) -> Unit,
  onOpenInventoryForStand: (Long) -> Unit,
  onOpenAddStand: () -> Unit,
  onCreateStarterStands: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.widthIn(max = 680.dp).fillMaxSize(),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      // Hero Boutique Ledger Banner
      item {
        Card(
          shape = MaterialTheme.shapes.large,
          elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Box(modifier = Modifier.fillMaxWidth().height(190.dp)) {
            Image(
              painter = painterResource(id = R.drawable.img_hero_banner),
              contentDescription = "Banner usaha pakaian StandKu",
              modifier = Modifier.fillMaxSize(),
              contentScale = ContentScale.Crop,
            )
            Box(
              modifier =
                Modifier.fillMaxSize()
                  .background(
                    Brush.verticalGradient(
                      colors =
                        listOf(
                          Color(0xCC0D382B),
                          Color(0xEB0A2B21),
                        )
                    )
                  )
            )
            Column(
              modifier = Modifier.fillMaxSize().padding(18.dp),
              verticalArrangement = Arrangement.SpaceBetween,
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column {
                  Text(
                    text = "StandKu • Rekap Usaha",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color(0xFFD6EDE4),
                  )
                  Text(
                    text = "${uiState.stands.size} Stand Aktif • ${uiState.products.size} Produk",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFB5D6C9),
                  )
                }
                Surface(
                  onClick = onOpenAddStand,
                  shape = RoundedCornerShape(999.dp),
                  color = Color(0x33FFFFFF),
                  modifier = Modifier.height(40.dp).testTag("hero_add_stand_button"),
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                  ) {
                    Icon(
                      imageVector = Icons.Default.AddBusiness,
                      contentDescription = "Tambah stand",
                      tint = Color.White,
                      modifier = Modifier.size(16.dp),
                    )
                    Text(
                      text = "Stand",
                      style = MaterialTheme.typography.labelMedium,
                      color = Color.White,
                    )
                  }
                }
              }

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom,
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = "Total Omset (${uiState.filters.period.label})",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFFD6EDE4),
                  )
                  Text(
                    text = formatRupiah(uiState.overallSummary.totalRevenue),
                    style = MaterialTheme.typography.displaySmall,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Surface(
                  shape = MaterialTheme.shapes.small,
                  color = Color(0x28FFFFFF),
                ) {
                  Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.End,
                  ) {
                    Text(
                      text = "Margin Bersih",
                      style = MaterialTheme.typography.labelSmall,
                      color = Color(0xFFD6EDE4),
                    )
                    Text(
                      text = formatSignedRupiah(uiState.overallSummary.totalMargin),
                      style = MaterialTheme.typography.titleMedium,
                      color = Color(0xFFF6D58E),
                      fontWeight = FontWeight.Bold,
                    )
                    Text(
                      text = "${formatPercent(uiState.overallSummary.marginPercent)} dari omset",
                      style = MaterialTheme.typography.labelSmall,
                      color = Color(0xFFD6EDE4),
                    )
                  }
                }
              }
            }
          }
        }
      }

      if (uiState.stands.isEmpty()) {
        item {
          EmptyStandOnboardingCard(
            title = "Mulai Rekap Multi-Stand Anda",
            subtitle =
              "Tambahkan lokasi stand pakaian (Stand 1, Stand 2, Stand 3), atur harga modal, dan catat setiap transaksi negosiasi konsumen.",
            primaryActionLabel = "Tambah Stand Sendiri",
            onPrimaryAction = onOpenAddStand,
            secondaryActionLabel = "Buat Cepat 3 Stand (Stand 1, 2, 3)",
            onSecondaryAction = onCreateStarterStands,
          )
        }
        return@LazyColumn
      }

      // Period & Stand Filter Rows
      item {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            PeriodFilter.entries.forEach { period ->
              FilterChip(
                selected = uiState.filters.period == period,
                onClick = { onSelectPeriod(period) },
                label = { Text(period.label) },
                modifier = Modifier.testTag("period_filter_${period.name.lowercase()}"),
              )
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            FilterChip(
              selected = uiState.filters.dashboardStandId == null,
              onClick = { onSelectStandFilter(null) },
              label = { Text("Semua Stand") },
              modifier = Modifier.testTag("dashboard_stand_filter_all"),
            )
            uiState.stands.forEach { stand ->
              FilterChip(
                selected = uiState.filters.dashboardStandId == stand.id,
                onClick = { onSelectStandFilter(stand.id) },
                label = { Text(stand.name) },
                modifier = Modifier.testTag("dashboard_stand_filter_${stand.id}"),
              )
            }
          }
        }
      }

      // 2x2 Summary Stat Grid
      item {
        val summary = uiState.overallSummary
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            InfoStatTile(
              label = "Omset Penjualan",
              value = formatRupiah(summary.totalRevenue),
              subValue = "${summary.transactionCount} transaksi • ${summary.unitsSold} pcs",
              accentColor = MaterialTheme.colorScheme.primary,
              modifier = Modifier.weight(1f),
            )
            InfoStatTile(
              label = "Margin (Selisih Modal)",
              value = formatSignedRupiah(summary.totalMargin),
              subValue = "Modal terjual: ${formatRupiah(summary.totalCost)}",
              accentColor = if (summary.totalMargin >= 0) ProfitGreen else LossRed,
              modifier = Modifier.weight(1f),
            )
          }
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            InfoStatTile(
              label = "Total Sisa Stok",
              value = "${summary.totalStockUnits} pcs",
              subValue = "Nilai aset: ${formatRupiah(summary.totalStockAssetValue)}",
              accentColor = MaterialTheme.colorScheme.secondary,
              modifier = Modifier.weight(1f),
            )
            InfoStatTile(
              label = "Status Stok Stand",
              value =
                if (summary.lowStockCount > 0) "${summary.lowStockCount} Menipis"
                else "Stok Aman",
              subValue =
                if (summary.lowStockCount > 0) "Perlu restock / transfer"
                else "Semua stand tercukupi",
              accentColor = if (summary.lowStockCount > 0) ThinAmber else ProfitGreen,
              modifier = Modifier.weight(1f),
            )
          }
        }
      }

      // Comparison Chart across stands
      if (uiState.standSummaries.size >= 1) {
        item {
          StandComparisonChart(summaries = uiState.standSummaries)
        }
      }

      // Per-Stand Breakdown Header
      item {
        SectionHeaderRow(
          title = "Rekap Per Stand",
          actionLabel = "+ Tambah Stand",
          onAction = onOpenAddStand,
        )
      }

      val visibleStandSummaries =
        if (uiState.filters.dashboardStandId != null) {
          uiState.standSummaries.filter { it.stand.id == uiState.filters.dashboardStandId }
        } else {
          uiState.standSummaries
        }

      items(visibleStandSummaries, key = { it.stand.id }) { standSummary ->
        StandBreakdownCard(
          summary = standSummary,
          onOpenCashier = { onOpenCashierForStand(standSummary.stand.id) },
          onOpenInventory = { onOpenInventoryForStand(standSummary.stand.id) },
        )
      }
    }
  }
}

@Composable
private fun StandBreakdownCard(
  summary: StandSummary,
  onOpenCashier: () -> Unit,
  onOpenInventory: () -> Unit,
) {
  Card(
    shape = MaterialTheme.shapes.medium,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    modifier = Modifier.fillMaxWidth().testTag("stand_summary_card_${summary.stand.id}"),
  ) {
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          StandBadgeChip(
            name = summary.stand.name,
            colorIndex = summary.stand.colorTagIndex,
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = summary.stand.location,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        if (summary.lowStockItemCount > 0) {
          Surface(shape = RoundedCornerShape(999.dp), color = ThinAmberSoft) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = null,
                tint = ThinAmber,
                modifier = Modifier.size(14.dp),
              )
              Text(
                text = "${summary.lowStockItemCount} menipis",
                style = MaterialTheme.typography.labelSmall,
                color = ThinAmber,
                fontWeight = FontWeight.Bold,
              )
            }
          }
        }
      }

      HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))

      Row(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Omset",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Text(
            text = formatRupiah(summary.totalRevenue),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = "${summary.unitsSold} pcs (${summary.transactionCount} trx)",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Margin Laba",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Text(
            text = formatSignedRupiah(summary.totalMargin),
            style = MaterialTheme.typography.titleMedium,
            color = if (summary.totalMargin >= 0) ProfitGreen else LossRed,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text =
              "${formatPercent(summary.marginPercent)} • Nego ${formatSignedRupiah(summary.totalNegotiationDiffFromBandrol)}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }

      Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
        shape = MaterialTheme.shapes.small,
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            text = "Sisa Stok: ${summary.totalStockUnits} pcs",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
          )
          Text(
            text = "Nilai Modal: ${formatRupiah(summary.stockCostAssetValue)}",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        OutlinedButton(
          onClick = onOpenInventory,
          modifier = Modifier.weight(1f).height(48.dp).testTag("stand_stock_btn_${summary.stand.id}"),
        ) {
          Icon(
            imageVector = Icons.Default.Inventory2,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text("Stok")
        }
        Button(
          onClick = onOpenCashier,
          modifier = Modifier.weight(1f).height(48.dp).testTag("stand_cashier_btn_${summary.stand.id}"),
        ) {
          Icon(
            imageVector = Icons.Default.PointOfSale,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text("Kasir Nego")
        }
      }
    }
  }
}
