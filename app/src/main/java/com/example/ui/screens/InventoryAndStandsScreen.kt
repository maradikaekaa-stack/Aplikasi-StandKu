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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddBusiness
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.ProductEntity
import com.example.data.local.StandEntity
import com.example.domain.StandStockDetail
import com.example.domain.formatRupiah
import com.example.domain.formatSignedRupiah
import com.example.ui.StandKuUiState
import com.example.ui.components.EmptyStandOnboardingCard
import com.example.ui.components.SectionHeaderRow
import com.example.ui.components.StandBadgeChip
import com.example.ui.theme.LossRed
import com.example.ui.theme.LossRedSoft
import com.example.ui.theme.ProfitGreen
import com.example.ui.theme.ProfitGreenSoft
import com.example.ui.theme.ThinAmber
import com.example.ui.theme.ThinAmberSoft

@Composable
fun InventoryAndStandsScreen(
  uiState: StandKuUiState,
  onSelectInventoryStandFilter: (Long?) -> Unit,
  onAdjustStock: (stockId: Long, delta: Int) -> Unit,
  onOpenAddStand: () -> Unit,
  onOpenEditStand: (StandEntity) -> Unit,
  onDeleteStand: (Long) -> Unit,
  onOpenAddProduct: () -> Unit,
  onOpenEditProduct: (ProductEntity) -> Unit,
  onDeleteProduct: (Long) -> Unit,
  onOpenAssignStock: (standId: Long?, productId: Long?) -> Unit,
  onOpenTransferStock: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val tabs = listOf("Stok Stand", "Produk", "Daftar Stand")
  var selectedSubTab by remember { mutableIntStateOf(0) }
  var pendingDeleteStand by remember { mutableStateOf<StandEntity?>(null) }
  var pendingDeleteProduct by remember { mutableStateOf<ProductEntity?>(null) }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.widthIn(max = 680.dp).fillMaxSize(),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      item {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text(
            text = "Stok & Manajemen Stand",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
          )
          SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            tabs.forEachIndexed { index, title ->
              SegmentedButton(
                selected = selectedSubTab == index,
                onClick = { selectedSubTab = index },
                shape = SegmentedButtonDefaults.itemShape(index = index, count = tabs.size),
                modifier = Modifier.testTag("inventory_subtab_$index"),
              ) {
                Text(title, maxLines = 1)
              }
            }
          }
        }
      }

      when (selectedSubTab) {
        0 -> {
          // Stok Per Stand
          item {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Button(
                onClick = {
                  onOpenAssignStock(uiState.filters.inventoryStandId, null)
                },
                enabled = uiState.stands.isNotEmpty() && uiState.products.isNotEmpty(),
                modifier = Modifier.weight(1f).height(48.dp).testTag("assign_stock_button"),
              ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Atur Stok")
              }
              OutlinedButton(
                onClick = onOpenTransferStock,
                enabled = uiState.stands.size >= 2 && uiState.stocks.any { it.stock.quantity > 0 },
                modifier = Modifier.weight(1f).height(48.dp).testTag("transfer_stock_button"),
              ) {
                Icon(Icons.Default.SwapHoriz, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Transfer")
              }
            }
          }

          if (uiState.stands.isNotEmpty()) {
            item {
              Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                FilterChip(
                  selected = uiState.filters.inventoryStandId == null,
                  onClick = { onSelectInventoryStandFilter(null) },
                  label = { Text("Semua Stand") },
                )
                uiState.stands.forEach { stand ->
                  FilterChip(
                    selected = uiState.filters.inventoryStandId == stand.id,
                    onClick = { onSelectInventoryStandFilter(stand.id) },
                    label = { Text(stand.name) },
                  )
                }
              }
            }
          }

          val filteredStocks =
            if (uiState.filters.inventoryStandId != null) {
              uiState.stocks.filter { it.stand.id == uiState.filters.inventoryStandId }
            } else {
              uiState.stocks
            }

          if (uiState.stands.isEmpty() || uiState.products.isEmpty()) {
            item {
              EmptyStandOnboardingCard(
                title =
                  if (uiState.stands.isEmpty()) "Tambahkan Stand Terlebih Dahulu"
                  else "Tambahkan Katalog Pakaian",
                subtitle =
                  if (uiState.stands.isEmpty())
                    "Buat stand penjualan Anda lalu tambahkan produk pakaian agar stok setiap stand bisa dipantau."
                  else
                    "Daftarkan pakaian beserta harga modal dan harga bandrolnya sebelum mengatur stok per stand.",
                primaryActionLabel =
                  if (uiState.stands.isEmpty()) "Tambah Stand" else "Tambah Produk Pakaian",
                onPrimaryAction =
                  if (uiState.stands.isEmpty()) onOpenAddStand else onOpenAddProduct,
              )
            }
          } else if (filteredStocks.isEmpty()) {
            item {
              EmptyStandOnboardingCard(
                title = "Belum Ada Stok Tercatat",
                subtitle = "Klik tombol Atur Stok di atas untuk memasukkan stok awal pakaian ke stand.",
                primaryActionLabel = "Atur Stok Stand Sekarang",
                onPrimaryAction = {
                  onOpenAssignStock(uiState.filters.inventoryStandId, null)
                },
              )
            }
          } else {
            items(filteredStocks, key = { it.stock.id }) { detail ->
              StandStockRowCard(
                detail = detail,
                onMinus = { onAdjustStock(detail.stock.id, -1) },
                onPlus = { onAdjustStock(detail.stock.id, +1) },
                onPlusFive = { onAdjustStock(detail.stock.id, +5) },
                onEditExact = { onOpenAssignStock(detail.stand.id, detail.product.id) },
              )
            }
          }
        }

        1 -> {
          // Katalog Produk
          item {
            SectionHeaderRow(
              title = "Katalog Pakaian (${uiState.products.size})",
              actionLabel = "+ Produk",
              onAction = onOpenAddProduct,
            )
          }

          if (uiState.products.isEmpty()) {
            item {
              EmptyStandOnboardingCard(
                title = "Katalog Produk Masih Kosong",
                subtitle =
                  "Masukkan produk pakaian dengan Harga Modal (HPP), Harga Bandrol, dan Batas Bawah Nego.",
                primaryActionLabel = "Tambah Produk Pakaian",
                onPrimaryAction = onOpenAddProduct,
              )
            }
          } else {
            items(uiState.products, key = { it.id }) { product ->
              val totalStockAcrossStands =
                uiState.stocks.filter { it.product.id == product.id }.sumOf { it.stock.quantity }
              ProductCatalogCard(
                product = product,
                totalStock = totalStockAcrossStands,
                onEdit = { onOpenEditProduct(product) },
                onDelete = { pendingDeleteProduct = product },
                onAssignToStand = { onOpenAssignStock(null, product.id) },
              )
            }
          }
        }

        2 -> {
          // Daftar Stand
          item {
            SectionHeaderRow(
              title = "Lokasi Stand (${uiState.stands.size})",
              actionLabel = "+ Stand",
              onAction = onOpenAddStand,
            )
          }

          if (uiState.stands.isEmpty()) {
            item {
              EmptyStandOnboardingCard(
                title = "Belum Ada Stand Terdaftar",
                subtitle = "Daftarkan stand 1, 2, 3 atau lokasi bazar Anda untuk memisahkan laporan omset dan stok.",
                primaryActionLabel = "Tambah Stand",
                onPrimaryAction = onOpenAddStand,
              )
            }
          } else {
            items(uiState.stands, key = { it.id }) { stand ->
              val standQty =
                uiState.stocks.filter { it.stand.id == stand.id }.sumOf { it.stock.quantity }
              StandListCard(
                stand = stand,
                totalStockQty = standQty,
                onEdit = { onOpenEditStand(stand) },
                onDelete = { pendingDeleteStand = stand },
              )
            }
          }
        }
      }
    }
  }

  pendingDeleteStand?.let { stand ->
    AlertDialog(
      onDismissRequest = { pendingDeleteStand = null },
      title = { Text("Hapus ${stand.name}?") },
      text = {
        Text("Semua data stok di ${stand.name} akan dihapus. Riwayat transaksi lama tetap tersimpan.")
      },
      confirmButton = {
        Button(
          onClick = {
            onDeleteStand(stand.id)
            pendingDeleteStand = null
          }
        ) {
          Text("Hapus")
        }
      },
      dismissButton = { TextButton(onClick = { pendingDeleteStand = null }) { Text("Batal") } },
    )
  }

  pendingDeleteProduct?.let { product ->
    AlertDialog(
      onDismissRequest = { pendingDeleteProduct = null },
      title = { Text("Hapus ${product.name}?") },
      text = { Text("Produk dan stoknya di seluruh stand akan dihapus dari katalog.") },
      confirmButton = {
        Button(
          onClick = {
            onDeleteProduct(product.id)
            pendingDeleteProduct = null
          }
        ) {
          Text("Hapus")
        }
      },
      dismissButton = { TextButton(onClick = { pendingDeleteProduct = null }) { Text("Batal") } },
    )
  }
}

@Composable
private fun StandStockRowCard(
  detail: StandStockDetail,
  onMinus: () -> Unit,
  onPlus: () -> Unit,
  onPlusFive: () -> Unit,
  onEditExact: () -> Unit,
) {
  val stockBadge =
    when {
      detail.stock.quantity <= 0 -> Triple(LossRedSoft, LossRed, "Habis")
      detail.isLowStock -> Triple(ThinAmberSoft, ThinAmber, "Menipis (${detail.stock.quantity})")
      else -> Triple(ProfitGreenSoft, ProfitGreen, "${detail.stock.quantity} pcs")
    }

  Card(
    shape = MaterialTheme.shapes.medium,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    modifier = Modifier.fillMaxWidth().testTag("stock_card_${detail.stock.id}"),
  ) {
    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        StandBadgeChip(name = detail.stand.name, colorIndex = detail.stand.colorTagIndex)
        Surface(shape = RoundedCornerShape(999.dp), color = stockBadge.first) {
          Text(
            text = stockBadge.third,
            style = MaterialTheme.typography.labelSmall,
            color = stockBadge.second,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = detail.product.name,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
          )
          Text(
            text =
              "Modal: ${formatRupiah(detail.product.costPrice)} • Bandrol: ${formatRupiah(detail.product.referencePrice)}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Text(
            text = "Nilai Stok (Modal): ${formatRupiah(detail.stockCostValue)}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
          )
        }
        IconButton(onClick = onEditExact, modifier = Modifier.size(48.dp)) {
          Icon(Icons.Default.Edit, contentDescription = "Ubah jumlah stok")
        }
      }

      HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        OutlinedButton(
          onClick = onMinus,
          enabled = detail.stock.quantity > 0,
          modifier = Modifier.height(48.dp),
        ) {
          Icon(Icons.Default.Remove, contentDescription = "Kurangi 1", modifier = Modifier.size(16.dp))
          Text("1")
        }
        OutlinedButton(onClick = onPlus, modifier = Modifier.height(48.dp)) {
          Icon(Icons.Default.Add, contentDescription = "Tambah 1", modifier = Modifier.size(16.dp))
          Text("1")
        }
        Button(onClick = onPlusFive, modifier = Modifier.weight(1f).height(48.dp)) {
          Icon(Icons.Default.Add, contentDescription = "Restock 5", modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text("Restock +5")
        }
      }
    }
  }
}

@Composable
private fun ProductCatalogCard(
  product: ProductEntity,
  totalStock: Int,
  onEdit: () -> Unit,
  onDelete: () -> Unit,
  onAssignToStand: () -> Unit,
) {
  val normalMargin = product.referencePrice - product.costPrice
  Card(
    shape = MaterialTheme.shapes.medium,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.weight(1f),
        ) {
          Icon(
            imageVector = Icons.Default.Checkroom,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.secondary,
          )
          Column {
            Text(text = product.name, style = MaterialTheme.typography.titleMedium)
            Text(
              text = "${product.category} • Total Stok: $totalStock pcs",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
        Row {
          IconButton(onClick = onEdit, modifier = Modifier.size(48.dp)) {
            Icon(Icons.Default.Edit, contentDescription = "Edit produk")
          }
          IconButton(onClick = onDelete, modifier = Modifier.size(48.dp)) {
            Icon(Icons.Default.DeleteOutline, contentDescription = "Hapus produk", tint = LossRed)
          }
        }
      }
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Column {
          Text("Modal (HPP)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
          Text(formatRupiah(product.costPrice), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
        }
        Column {
          Text("Bandrol", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
          Text(formatRupiah(product.referencePrice), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
        }
        Column(horizontalAlignment = Alignment.End) {
          Text("Margin Normal", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
          Text(
            formatSignedRupiah(normalMargin),
            style = MaterialTheme.typography.bodyMedium,
            color = if (normalMargin >= 0) ProfitGreen else LossRed,
            fontWeight = FontWeight.Bold,
          )
        }
      }
      OutlinedButton(
        onClick = onAssignToStand,
        modifier = Modifier.fillMaxWidth().height(48.dp),
      ) {
        Text("Atur Stok di Stand (Min Nego: ${formatRupiah(product.minNegotiatedPrice)})")
      }
    }
  }
}

@Composable
private fun StandListCard(
  stand: StandEntity,
  totalStockQty: Int,
  onEdit: () -> Unit,
  onDelete: () -> Unit,
) {
  Card(
    shape = MaterialTheme.shapes.medium,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.weight(1f),
      ) {
        Icon(
          imageVector = Icons.Default.AddBusiness,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
        )
        Column {
          StandBadgeChip(name = stand.name, colorIndex = stand.colorTagIndex)
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = "${stand.location} • $totalStockQty pcs stok",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
      Row {
        IconButton(onClick = onEdit, modifier = Modifier.size(48.dp)) {
          Icon(Icons.Default.Edit, contentDescription = "Edit stand")
        }
        IconButton(onClick = onDelete, modifier = Modifier.size(48.dp)) {
          Icon(Icons.Default.DeleteOutline, contentDescription = "Hapus stand", tint = LossRed)
        }
      }
    }
  }
}
