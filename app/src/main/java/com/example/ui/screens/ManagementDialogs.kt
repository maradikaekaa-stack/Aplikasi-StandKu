package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.ProductEntity
import com.example.data.local.StandEntity
import com.example.domain.StandStockDetail
import com.example.domain.formatRupiah
import com.example.domain.formatSignedRupiah
import com.example.ui.theme.LossRed
import com.example.ui.theme.ProfitGreen
import com.example.ui.theme.StandTagColors

@Composable
fun StandFormDialog(
  initialStand: StandEntity?,
  onDismiss: () -> Unit,
  onSave: (name: String, location: String, colorTagIndex: Int) -> Unit,
) {
  var name by remember(initialStand) { mutableStateOf(initialStand?.name ?: "") }
  var location by remember(initialStand) { mutableStateOf(initialStand?.location ?: "") }
  var colorIndex by remember(initialStand) { mutableIntStateOf(initialStand?.colorTagIndex ?: 0) }
  var nameError by remember { mutableStateOf<String?>(null) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(if (initialStand == null) "Tambah Stand Baru" else "Edit Stand") },
    text = {
      Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        OutlinedTextField(
          value = name,
          onValueChange = {
            name = it
            nameError = null
          },
          label = { Text("Nama Stand") },
          placeholder = { Text("Contoh: Stand 1") },
          isError = nameError != null,
          supportingText = nameError?.let { { Text(it) } },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("stand_name_input"),
        )
        OutlinedTextField(
          value = location,
          onValueChange = { location = it },
          label = { Text("Lokasi / Tempat") },
          placeholder = { Text("Contoh: Pasar Pagi / Alun-Alun") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("stand_location_input"),
        )
        Text(
          text = "Warna Penanda Stand",
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          StandTagColors.forEachIndexed { idx, color ->
            val selected = colorIndex == idx
            Box(
              modifier =
                Modifier.size(36.dp)
                  .clip(CircleShape)
                  .background(color)
                  .border(
                    width = if (selected) 3.dp else 0.dp,
                    color = if (selected) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                    shape = CircleShape,
                  )
                  .clickable { colorIndex = idx }
                  .testTag("stand_color_$idx"),
              contentAlignment = Alignment.Center,
            ) {
              if (selected) {
                Icon(
                  imageVector = Icons.Default.Check,
                  contentDescription = "Dipilih",
                  tint = Color.White,
                  modifier = Modifier.size(18.dp),
                )
              }
            }
          }
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          if (name.isBlank()) {
            nameError = "Nama stand wajib diisi"
          } else {
            onSave(name, location, colorIndex)
          }
        },
        modifier = Modifier.testTag("save_stand_button"),
      ) {
        Text("Simpan")
      }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } },
  )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProductFormDialog(
  initialProduct: ProductEntity?,
  onDismiss: () -> Unit,
  onSave:
    (
      name: String,
      category: String,
      costPrice: Long,
      referencePrice: Long,
      minNegotiatedPrice: Long,
    ) -> Unit,
) {
  val categories = listOf("Daster", "Atasan", "Kemeja", "Gamis", "Celana", "Jaket")
  var name by remember(initialProduct) { mutableStateOf(initialProduct?.name ?: "") }
  var category by remember(initialProduct) { mutableStateOf(initialProduct?.category ?: "Daster") }
  var costDigits by remember(initialProduct) {
    mutableStateOf(initialProduct?.costPrice?.toString() ?: "")
  }
  var bandrolDigits by remember(initialProduct) {
    mutableStateOf(initialProduct?.referencePrice?.toString() ?: "")
  }
  var minNegoDigits by remember(initialProduct) {
    mutableStateOf(initialProduct?.minNegotiatedPrice?.toString() ?: "")
  }
  var errorText by remember { mutableStateOf<String?>(null) }

  val costVal = costDigits.toLongOrNull() ?: 0L
  val bandrolVal = bandrolDigits.toLongOrNull() ?: 0L
  val minNegoVal = minNegoDigits.toLongOrNull() ?: costVal

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(if (initialProduct == null) "Tambah Produk Pakaian" else "Edit Produk") },
    text = {
      Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedTextField(
          value = name,
          onValueChange = {
            name = it
            errorText = null
          },
          label = { Text("Nama Pakaian") },
          placeholder = { Text("Contoh: Daster Rayon Motif") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("product_name_input"),
        )
        Text(
          text = "Kategori",
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          categories.forEach { cat ->
            FilterChip(
              selected = category == cat,
              onClick = { category = cat },
              label = { Text(cat) },
            )
          }
        }
        OutlinedTextField(
          value = costDigits,
          onValueChange = {
            costDigits = it.filter { ch -> ch.isDigit() }.take(9)
            errorText = null
          },
          label = { Text("Harga Modal (HPP) / pcs") },
          prefix = { Text("Rp ") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("product_cost_input"),
        )
        OutlinedTextField(
          value = bandrolDigits,
          onValueChange = {
            bandrolDigits = it.filter { ch -> ch.isDigit() }.take(9)
            errorText = null
          },
          label = { Text("Harga Jual Normal (Bandrol)") },
          prefix = { Text("Rp ") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("product_bandrol_input"),
        )
        OutlinedTextField(
          value = minNegoDigits,
          onValueChange = {
            minNegoDigits = it.filter { ch -> ch.isDigit() }.take(9)
            errorText = null
          },
          label = { Text("Batas Bawah Nego (Opsional)") },
          prefix = { Text("Rp ") },
          placeholder = { Text("Default sama dengan modal") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("product_min_nego_input"),
        )

        if (bandrolVal > 0L || costVal > 0L) {
          val normalMargin = bandrolVal - costVal
          val minMargin = minNegoVal - costVal
          Surface(
            color = MaterialTheme.colorScheme.surfaceVariant,
            shape = MaterialTheme.shapes.small,
          ) {
            Column(modifier = Modifier.fillMaxWidth().padding(10.dp)) {
              Text(
                text = "Margin Normal: ${formatSignedRupiah(normalMargin)} / pcs",
                style = MaterialTheme.typography.labelMedium,
                color = if (normalMargin >= 0) ProfitGreen else LossRed,
                fontWeight = FontWeight.Bold,
              )
              Text(
                text = "Margin di Batas Min Nego: ${formatSignedRupiah(minMargin)} / pcs",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
        if (errorText != null) {
          Text(
            text = errorText!!,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error,
          )
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          when {
            name.isBlank() -> errorText = "Nama pakaian wajib diisi"
            costDigits.isBlank() -> errorText = "Harga modal wajib diisi"
            bandrolDigits.isBlank() -> errorText = "Harga jual bandrol wajib diisi"
            else -> onSave(name, category, costVal, bandrolVal, minNegoVal)
          }
        },
        modifier = Modifier.testTag("save_product_button"),
      ) {
        Text("Simpan")
      }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } },
  )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AssignStockDialog(
  stands: List<StandEntity>,
  products: List<ProductEntity>,
  initialStandId: Long?,
  initialProductId: Long?,
  existingStocks: List<StandStockDetail>,
  onDismiss: () -> Unit,
  onSave: (standId: Long, productId: Long, quantity: Int, threshold: Int) -> Unit,
) {
  var selectedStandId by remember {
    mutableLongStateOf(initialStandId ?: stands.firstOrNull()?.id ?: 0L)
  }
  var selectedProductId by remember {
    mutableLongStateOf(initialProductId ?: products.firstOrNull()?.id ?: 0L)
  }
  val currentMatch =
    existingStocks.firstOrNull {
      it.stand.id == selectedStandId && it.product.id == selectedProductId
    }
  var quantityDigits by remember(selectedStandId, selectedProductId) {
    mutableStateOf(currentMatch?.stock?.quantity?.toString() ?: "")
  }
  var thresholdDigits by remember(selectedStandId, selectedProductId) {
    mutableStateOf(currentMatch?.stock?.lowStockThreshold?.toString() ?: "5")
  }
  var errorText by remember { mutableStateOf<String?>(null) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Atur Stok Stand") },
    text = {
      Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text("Pilih Stand", style = MaterialTheme.typography.labelMedium)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          stands.forEach { stand ->
            FilterChip(
              selected = selectedStandId == stand.id,
              onClick = { selectedStandId = stand.id },
              label = { Text(stand.name) },
            )
          }
        }
        Text("Pilih Produk Pakaian", style = MaterialTheme.typography.labelMedium)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          products.forEach { product ->
            FilterChip(
              selected = selectedProductId == product.id,
              onClick = { selectedProductId = product.id },
              label = { Text(product.name) },
            )
          }
        }
        OutlinedTextField(
          value = quantityDigits,
          onValueChange = {
            quantityDigits = it.filter { ch -> ch.isDigit() }.take(6)
            errorText = null
          },
          label = { Text("Jumlah Stok Saat Ini (pcs)") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("stock_quantity_input"),
        )
        OutlinedTextField(
          value = thresholdDigits,
          onValueChange = { thresholdDigits = it.filter { ch -> ch.isDigit() }.take(4) },
          label = { Text("Peringatan Stok Menipis (pcs)") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("stock_threshold_input"),
        )
        if (errorText != null) {
          Text(text = errorText!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          val qty = quantityDigits.toIntOrNull()
          if (selectedStandId == 0L || selectedProductId == 0L) {
            errorText = "Pilih stand dan produk terlebih dahulu"
          } else if (qty == null || qty < 0) {
            errorText = "Masukkan jumlah stok yang valid"
          } else {
            val threshold = thresholdDigits.toIntOrNull() ?: 5
            onSave(selectedStandId, selectedProductId, qty, threshold)
          }
        },
        modifier = Modifier.testTag("save_stock_button"),
      ) {
        Text("Simpan Stok")
      }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } },
  )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TransferStockDialog(
  stands: List<StandEntity>,
  stocks: List<StandStockDetail>,
  onDismiss: () -> Unit,
  onTransfer: (fromStandId: Long, toStandId: Long, productId: Long, quantity: Int) -> Unit,
) {
  var fromStandId by remember { mutableLongStateOf(stands.firstOrNull()?.id ?: 0L) }
  var toStandId by remember {
    mutableLongStateOf(stands.getOrNull(1)?.id ?: stands.firstOrNull()?.id ?: 0L)
  }
  val sourceStocks = stocks.filter { it.stand.id == fromStandId && it.stock.quantity > 0 }
  var selectedProductId by remember(fromStandId) {
    mutableLongStateOf(sourceStocks.firstOrNull()?.product?.id ?: 0L)
  }
  val selectedSourceStock = sourceStocks.firstOrNull { it.product.id == selectedProductId }
  var qtyDigits by remember { mutableStateOf("1") }
  var errorText by remember { mutableStateOf<String?>(null) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Transfer Stok Antar Stand") },
    text = {
      Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text("Dari Stand Asal", style = MaterialTheme.typography.labelMedium)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          stands.forEach { stand ->
            FilterChip(
              selected = fromStandId == stand.id,
              onClick = { fromStandId = stand.id },
              label = { Text(stand.name) },
            )
          }
        }
        Text("Ke Stand Tujuan", style = MaterialTheme.typography.labelMedium)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          stands.forEach { stand ->
            FilterChip(
              selected = toStandId == stand.id,
              onClick = { toStandId = stand.id },
              label = { Text(stand.name) },
            )
          }
        }
        Text("Produk Tersedia di Stand Asal", style = MaterialTheme.typography.labelMedium)
        if (sourceStocks.isEmpty()) {
          Text(
            text = "Tidak ada stok tersedia di stand asal.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        } else {
          FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            sourceStocks.forEach { item ->
              FilterChip(
                selected = selectedProductId == item.product.id,
                onClick = { selectedProductId = item.product.id },
                label = { Text("${item.product.name} (${item.stock.quantity})") },
              )
            }
          }
        }
        OutlinedTextField(
          value = qtyDigits,
          onValueChange = {
            qtyDigits = it.filter { ch -> ch.isDigit() }.take(5)
            errorText = null
          },
          label = {
            Text(
              "Jumlah Transfer (Maks ${selectedSourceStock?.stock?.quantity ?: 0} pcs)"
            )
          },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("transfer_quantity_input"),
        )
        if (errorText != null) {
          Text(text = errorText!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          val qty = qtyDigits.toIntOrNull() ?: 0
          when {
            fromStandId == toStandId -> errorText = "Stand asal dan tujuan harus berbeda"
            selectedProductId == 0L || selectedSourceStock == null ->
              errorText = "Pilih produk yang tersedia di stand asal"
            qty <= 0 || qty > selectedSourceStock.stock.quantity ->
              errorText = "Jumlah harus antara 1 dan ${selectedSourceStock.stock.quantity}"
            else -> onTransfer(fromStandId, toStandId, selectedProductId, qty)
          }
        },
        modifier = Modifier.testTag("confirm_transfer_button"),
      ) {
        Text("Pindahkan Stok")
      }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } },
  )
}
