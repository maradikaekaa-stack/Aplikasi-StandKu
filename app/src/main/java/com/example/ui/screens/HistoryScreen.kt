package com.example.ui.screens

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.SaleTransactionEntity
import com.example.domain.HistoryMarginFilter
import com.example.domain.evaluateMarginHealth
import com.example.domain.formatDateTime
import com.example.domain.formatPercent
import com.example.domain.formatRupiah
import com.example.domain.formatSignedRupiah
import com.example.ui.StandKuUiState
import com.example.ui.components.EmptyStandOnboardingCard
import com.example.ui.components.MarginHealthBadge
import com.example.ui.components.StandBadgeChip
import com.example.ui.theme.LossRed
import com.example.ui.theme.ProfitGreen

@Composable
fun HistoryScreen(
  uiState: StandKuUiState,
  onSelectHistoryStand: (Long?) -> Unit,
  onSelectMarginFilter: (HistoryMarginFilter) -> Unit,
  onVoidTransaction: (SaleTransactionEntity) -> Unit,
  onOpenCashier: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var pendingVoidTx by remember { mutableStateOf<SaleTransactionEntity?>(null) }
  val standMap = remember(uiState.stands) { uiState.stands.associateBy { it.id } }
  val productMap = remember(uiState.products) { uiState.products.associateBy { it.id } }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.widthIn(max = 680.dp).fillMaxSize(),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = "Riwayat Transaksi & Nego",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
          )
          Text(
            text = "Catatan harga deal, selisih terhadap modal, dan diskon negosiasi per stand",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            HistoryMarginFilter.entries.forEach { filter ->
              FilterChip(
                selected = uiState.filters.historyMarginFilter == filter,
                onClick = { onSelectMarginFilter(filter) },
                label = { Text(filter.label) },
              )
            }
          }
          if (uiState.stands.isNotEmpty()) {
            Row(
              modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              FilterChip(
                selected = uiState.filters.historyStandId == null,
                onClick = { onSelectHistoryStand(null) },
                label = { Text("Semua Stand") },
              )
              uiState.stands.forEach { stand ->
                FilterChip(
                  selected = uiState.filters.historyStandId == stand.id,
                  onClick = { onSelectHistoryStand(stand.id) },
                  label = { Text(stand.name) },
                )
              }
            }
          }
        }
      }

      if (uiState.filteredTransactions.isEmpty()) {
        item {
          EmptyStandOnboardingCard(
            title = "Belum Ada Riwayat Penjualan",
            subtitle =
              "Setiap transaksi negosiasi dari kasir atau admin akan tercatat lengkap beserta selisih harga jual terhadap modal.",
            primaryActionLabel = "Buka Kasir & Nego",
            onPrimaryAction = onOpenCashier,
          )
        }
      } else {
        items(uiState.filteredTransactions, key = { it.id }) { tx ->
          val standColorIdx = standMap[tx.standId]?.colorTagIndex ?: 0
          val minFloor = productMap[tx.productId]?.minNegotiatedPrice ?: tx.costPriceUnit
          val health = evaluateMarginHealth(tx.negotiatedPriceUnit, tx.costPriceUnit, minFloor)
          val marginPct =
            if (tx.totalRevenue > 0L) (tx.marginAmount.toDouble() / tx.totalRevenue) * 100.0
            else 0.0

          Card(
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            modifier = Modifier.fillMaxWidth().testTag("history_tx_${tx.id}"),
          ) {
            Column(
              modifier = Modifier.padding(14.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  StandBadgeChip(name = tx.standName, colorIndex = standColorIdx)
                  Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                  ) {
                    Text(
                      text = tx.role,
                      style = MaterialTheme.typography.labelSmall,
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                  }
                }
                Text(
                  text = formatDateTime(tx.createdAt),
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = "${tx.productName} × ${tx.quantity} pcs",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                  )
                  Text(
                    text =
                      "Deal: ${formatRupiah(tx.negotiatedPriceUnit)}/pcs • Modal: ${formatRupiah(tx.costPriceUnit)}/pcs",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
                MarginHealthBadge(health = health)
              }

              HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column {
                  Text(
                    text = "Omset: ${formatRupiah(tx.totalRevenue)}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                  )
                  Text(
                    text =
                      "Selisih Modal (Margin): ${formatSignedRupiah(tx.marginAmount)} (${formatPercent(marginPct)})",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = if (tx.marginAmount >= 0) ProfitGreen else LossRed,
                  )
                  Text(
                    text = "vs Harga Bandrol: ${formatSignedRupiah(tx.diffFromReferenceTotal)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
                IconButton(
                  onClick = { pendingVoidTx = tx },
                  modifier = Modifier.size(48.dp).testTag("void_tx_${tx.id}"),
                ) {
                  Icon(
                    imageVector = Icons.Default.Restore,
                    contentDescription = "Batalkan transaksi dan kembalikan stok",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }

              if (tx.note.isNotBlank()) {
                Surface(
                  color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                  shape = MaterialTheme.shapes.small,
                ) {
                  Text(
                    text = "Catatan: ${tx.note}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp),
                  )
                }
              }
            }
          }
        }
      }
    }
  }

  pendingVoidTx?.let { tx ->
    AlertDialog(
      onDismissRequest = { pendingVoidTx = null },
      title = { Text("Batalkan Transaksi?") },
      text = {
        Text(
          "Transaksi ${tx.productName} (${tx.quantity} pcs) di ${tx.standName} akan dihapus dan ${tx.quantity} pcs stok akan dikembalikan ke stand."
        )
      },
      confirmButton = {
        Button(
          onClick = {
            onVoidTransaction(tx)
            pendingVoidTx = null
          }
        ) {
          Text("Batalkan & Kembalikan Stok")
        }
      },
      dismissButton = { TextButton(onClick = { pendingVoidTx = null }) { Text("Tutup") } },
    )
  }
}
