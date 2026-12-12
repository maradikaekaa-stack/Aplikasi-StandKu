package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Sell
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.ProductEntity
import com.example.domain.MarginHealth
import com.example.domain.NegotiationPreview
import com.example.domain.formatPercent
import com.example.domain.formatRupiah
import com.example.domain.formatSignedRupiah
import com.example.ui.StandKuUiState
import com.example.ui.components.EmptyStandOnboardingCard
import com.example.ui.components.MarginHealthBadge
import com.example.ui.components.StandBadgeChip
import com.example.ui.theme.LossRed
import com.example.ui.theme.LossRedSoft
import com.example.ui.theme.ProfitGreen
import com.example.ui.theme.ProfitGreenSoft
import com.example.ui.theme.ThinAmber
import com.example.ui.theme.ThinAmberSoft

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CashierNegotiationScreen(
  uiState: StandKuUiState,
  onSelectStand: (Long) -> Unit,
  onSelectProduct: (ProductEntity) -> Unit,
  onChangeQuantity: (Int) -> Unit,
  onChangePriceInput: (String) -> Unit,
  onApplyQuickPrice: (Long) -> Unit,
  onAdjustPriceBy: (Long) -> Unit,
  onChangeRole: (String) -> Unit,
  onChangeNote: (String) -> Unit,
  onSubmitSale: () -> Unit,
  onGoToInventory: () -> Unit,
  onOpenAddStand: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.widthIn(max = 680.dp).fillMaxSize(),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Kasir & Negosiasi Harga",
              style = MaterialTheme.typography.headlineSmall,
              color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
              text = "Input harga jual deal per stand & cek selisih terhadap modal",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Spacer(modifier = Modifier.width(8.dp))
          val roles = listOf("Kasir", "Admin")
          SingleChoiceSegmentedButtonRow {
            roles.forEachIndexed { index, role ->
              SegmentedButton(
                selected = uiState.cashierDraft.role == role,
                onClick = { onChangeRole(role) },
                shape = SegmentedButtonDefaults.itemShape(index = index, count = roles.size),
                modifier = Modifier.testTag("role_segment_$role"),
              ) {
                Text(role, style = MaterialTheme.typography.labelMedium)
              }
            }
          }
        }
      }

      if (uiState.stands.isEmpty()) {
        item {
          EmptyStandOnboardingCard(
            title = "Belum Ada Stand Aktif",
            subtitle =
              "Tambahkan minimal satu stand penjualan dan stok pakaian untuk mulai mencatat transaksi negosiasi.",
            primaryActionLabel = "Tambah Stand Pertama",
            onPrimaryAction = onOpenAddStand,
          )
        }
        return@LazyColumn
      }

      // Step 1: Pilih Stand
      item {
        Card(
          shape = MaterialTheme.shapes.medium,
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        ) {
          Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.Default.Storefront,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp),
              )
              Text(
                text = "1. Pilih Lokasi Stand",
                style = MaterialTheme.typography.titleSmall,
              )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
              modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              uiState.stands.forEach { stand ->
                val isSelected = uiState.cashierDraft.selectedStandId == stand.id
                val standStockTotal =
                  uiState.stocks.filter { it.stand.id == stand.id }.sumOf { it.stock.quantity }
                FilterChip(
                  selected = isSelected,
                  onClick = { onSelectStand(stand.id) },
                  label = { Text("${stand.name} ($standStockTotal pcs)") },
                  modifier = Modifier.testTag("cashier_stand_chip_${stand.id}"),
                )
              }
            }
          }
        }
      }

      // Step 2: Pilih Produk di Stand
      item {
        val selectedStandId = uiState.cashierDraft.selectedStandId
        val standStocks = uiState.stocks.filter { it.stand.id == selectedStandId }

        Card(
          shape = MaterialTheme.shapes.medium,
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        ) {
          Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(
                  imageVector = Icons.Default.Sell,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.secondary,
                  modifier = Modifier.size(18.dp),
                )
                Text(
                  text = "2. Pilih Pakaian di Stand Ini",
                  style = MaterialTheme.typography.titleSmall,
                )
              }
              Text(
                text = "${standStocks.size} item",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Spacer(modifier = Modifier.height(10.dp))

            if (standStocks.isEmpty()) {
              Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = MaterialTheme.shapes.small,
              ) {
                Column(
                  modifier = Modifier.fillMaxWidth().padding(14.dp),
                  horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                  Text(
                    text = "Stand ini belum memiliki stok pakaian.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                  Spacer(modifier = Modifier.height(8.dp))
                  Button(
                    onClick = onGoToInventory,
                    modifier = Modifier.height(48.dp).testTag("go_to_stock_setup"),
                  ) {
                    Text("Isi Stok Stand Ini")
                  }
                }
              }
            } else {
              Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                standStocks.forEach { detail ->
                  val isSelected = uiState.cashierDraft.selectedProductId == detail.product.id
                  val hasStock = detail.stock.quantity > 0
                  OutlinedCard(
                    onClick = { onSelectProduct(detail.product) },
                    modifier =
                      Modifier.width(178.dp).testTag("cashier_product_card_${detail.product.id}"),
                    border =
                      BorderStroke(
                        width = if (isSelected) 2.dp else 1.dp,
                        color =
                          if (isSelected) MaterialTheme.colorScheme.primary
                          else MaterialTheme.colorScheme.outline.copy(alpha = 0.6f),
                      ),
                    colors =
                      CardDefaults.outlinedCardColors(
                        containerColor =
                          if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                          else MaterialTheme.colorScheme.surface
                      ),
                  ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                      Text(
                        text = detail.product.name,
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                      )
                      Text(
                        text = detail.product.category,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                      Spacer(modifier = Modifier.height(8.dp))
                      Text(
                        text = "Bandrol: ${formatRupiah(detail.product.referencePrice)}",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                      )
                      Text(
                        text = "Modal: ${formatRupiah(detail.product.costPrice)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                      Spacer(modifier = Modifier.height(6.dp))
                      Surface(
                        color =
                          if (hasStock) ProfitGreenSoft else LossRedSoft,
                        shape = RoundedCornerShape(999.dp),
                      ) {
                        Text(
                          text =
                            if (hasStock) "Stok: ${detail.stock.quantity} pcs"
                            else "Stok Habis",
                          style = MaterialTheme.typography.labelSmall,
                          color = if (hasStock) ProfitGreen else LossRed,
                          fontWeight = FontWeight.Bold,
                          modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                      }
                    }
                  }
                }
              }
            }
          }
        }
      }

      // Step 3: Input Harga Negosiasi & Live Selisih Modal
      val selectedProduct =
        uiState.products.firstOrNull { it.id == uiState.cashierDraft.selectedProductId }
      val preview = uiState.negotiationPreview
      val availableStock = uiState.cashierAvailableStock

      if (selectedProduct != null && preview != null) {
        item {
          Card(
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Text(
                text = "3. Input Harga Jual Negosiasi",
                style = MaterialTheme.typography.titleSmall,
              )

              // Quantity row
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column {
                  Text("Jumlah Terjual", style = MaterialTheme.typography.bodyMedium)
                  Text(
                    text = "Tersedia di stand: $availableStock pcs",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.surfaceVariant,
                  ) {
                    IconButton(
                      onClick = { onChangeQuantity(uiState.cashierDraft.quantity - 1) },
                      enabled = uiState.cashierDraft.quantity > 1,
                      modifier = Modifier.size(48.dp).testTag("qty_minus_button"),
                    ) {
                      Icon(Icons.Default.Remove, contentDescription = "Kurangi jumlah")
                    }
                  }
                  Text(
                    text = "${uiState.cashierDraft.quantity} pcs",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 4.dp),
                  )
                  Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.primaryContainer,
                  ) {
                    IconButton(
                      onClick = { onChangeQuantity(uiState.cashierDraft.quantity + 1) },
                      enabled = uiState.cashierDraft.quantity < availableStock,
                      modifier = Modifier.size(48.dp).testTag("qty_plus_button"),
                    ) {
                      Icon(
                        Icons.Default.Add,
                        contentDescription = "Tambah jumlah",
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                      )
                    }
                  }
                }
              }

              // Negotiated Price Field
              OutlinedTextField(
                value = uiState.cashierDraft.negotiatedPriceDigits,
                onValueChange = onChangePriceInput,
                label = { Text("Harga Deal per Pcs (Hasil Nego)") },
                prefix = { Text("Rp ") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                supportingText = {
                  Text(
                    "Bandrol: ${formatRupiah(selectedProduct.referencePrice)} • Min Nego: ${formatRupiah(selectedProduct.minNegotiatedPrice)}"
                  )
                },
                modifier = Modifier.fillMaxWidth().testTag("negotiated_price_input"),
              )

              // Quick negotiation buttons
              FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                AssistChip(
                  onClick = { onApplyQuickPrice(selectedProduct.referencePrice) },
                  label = { Text("Harga Bandrol") },
                  modifier = Modifier.testTag("quick_bandrol_chip"),
                )
                AssistChip(
                  onClick = { onAdjustPriceBy(-5_000L) },
                  label = { Text("-5rb") },
                  modifier = Modifier.testTag("quick_minus_5k"),
                )
                AssistChip(
                  onClick = { onAdjustPriceBy(-10_000L) },
                  label = { Text("-10rb") },
                  modifier = Modifier.testTag("quick_minus_10k"),
                )
                AssistChip(
                  onClick = { onAdjustPriceBy(5_000L) },
                  label = { Text("+5rb") },
                  modifier = Modifier.testTag("quick_plus_5k"),
                )
                AssistChip(
                  onClick = { onApplyQuickPrice(selectedProduct.minNegotiatedPrice) },
                  label = { Text("Batas Min") },
                  modifier = Modifier.testTag("quick_min_floor"),
                )
              }

              // Live Margin & Cost-Differential Analysis Card
              LiveMarginAnalysisCard(preview = preview)

              // Optional Customer / Negotiation Note
              OutlinedTextField(
                value = uiState.cashierDraft.note,
                onValueChange = onChangeNote,
                label = { Text("Catatan Negosiasi (Opsional)") },
                placeholder = { Text("Contoh: Nego pelanggan tetap / beli 3 pcs") },
                leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("negotiation_note_input"),
              )

              val standName =
                uiState.stands.firstOrNull { it.id == uiState.cashierDraft.selectedStandId }?.name
                  ?: "Stand"

              Button(
                onClick = onSubmitSale,
                enabled = !uiState.cashierDraft.isSubmitting && availableStock > 0,
                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("submit_sale_button"),
                colors =
                  ButtonDefaults.buttonColors(
                    containerColor =
                      if (preview.health == MarginHealth.LOSS) LossRed
                      else MaterialTheme.colorScheme.primary
                  ),
              ) {
                Text(
                  text =
                    if (availableStock <= 0) "Stok Habis di $standName"
                    else if (preview.health == MarginHealth.LOSS)
                      "Simpan Transaksi (Di Bawah Modal)"
                    else "Simpan Penjualan • ${formatRupiah(preview.totalRevenue)}",
                  style = MaterialTheme.typography.labelLarge,
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun LiveMarginAnalysisCard(preview: NegotiationPreview) {
  val (bgColor, accentColor, statusIcon, statusMessage) =
    when (preview.health) {
      MarginHealth.HEALTHY ->
        Quad(
          ProfitGreenSoft,
          ProfitGreen,
          Icons.Default.CheckCircle,
          "Harga deal aman & menghasilkan margin sehat.",
        )
      MarginHealth.THIN ->
        Quad(
          ThinAmberSoft,
          ThinAmber,
          Icons.Default.Info,
          "Harga di bawah batas minimal nego (${formatRupiah(preview.minNegotiatedPriceUnit)}), namun masih di atas modal.",
        )
      MarginHealth.LOSS ->
        Quad(
          LossRedSoft,
          LossRed,
          Icons.Default.Warning,
          "Peringatan: Harga jual sama atau di bawah harga modal (${formatRupiah(preview.costPriceUnit)})!",
        )
    }

  Surface(
    shape = MaterialTheme.shapes.medium,
    color = bgColor,
    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f)),
    modifier = Modifier.fillMaxWidth().testTag("live_margin_analysis_card"),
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
          Icon(
            imageVector = statusIcon,
            contentDescription = null,
            tint = accentColor,
            modifier = Modifier.size(18.dp),
          )
          Text(
            text = "Analisis Selisih Harga & Modal",
            style = MaterialTheme.typography.titleSmall,
            color = accentColor,
          )
        }
        MarginHealthBadge(health = preview.health)
      }

      Text(
        text = statusMessage,
        style = MaterialTheme.typography.bodySmall,
        color = accentColor,
      )

      HorizontalDivider(color = accentColor.copy(alpha = 0.2f))

      Row(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Selisih vs Modal (per pcs)",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Text(
            text = formatSignedRupiah(preview.marginPerUnit),
            style = MaterialTheme.typography.titleMedium,
            color = accentColor,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = "Modal: ${formatRupiah(preview.costPriceUnit)}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
          Text(
            text = "Total Margin (${preview.quantity} pcs)",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Text(
            text = "${formatSignedRupiah(preview.totalMargin)} (${formatPercent(preview.marginPercent)})",
            style = MaterialTheme.typography.titleMedium,
            color = accentColor,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = "vs Bandrol: ${formatSignedRupiah(preview.diffFromBandrolTotal)}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }
  }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
