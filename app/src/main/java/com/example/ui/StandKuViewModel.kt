package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.local.AppDatabase
import com.example.data.local.ProductEntity
import com.example.data.local.SaleTransactionEntity
import com.example.data.local.StandEntity
import com.example.data.local.StandStockEntity
import com.example.data.repository.StandBusinessRepository
import com.example.domain.HistoryMarginFilter
import com.example.domain.MarginHealth
import com.example.domain.NegotiationPreview
import com.example.domain.OverallSummary
import com.example.domain.PeriodFilter
import com.example.domain.StandStockDetail
import com.example.domain.StandSummary
import com.example.domain.evaluateMarginHealth
import java.util.Calendar
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppDestination(val label: String) {
  DASHBOARD("Ringkasan"),
  CASHIER("Kasir Nego"),
  INVENTORY("Stok & Stand"),
  HISTORY("Riwayat"),
}

data class CashierDraftState(
  val selectedStandId: Long? = null,
  val selectedProductId: Long? = null,
  val quantity: Int = 1,
  val negotiatedPriceDigits: String = "",
  val role: String = "Kasir",
  val note: String = "",
  val isSubmitting: Boolean = false,
)

data class FilterState(
  val period: PeriodFilter = PeriodFilter.TODAY,
  val dashboardStandId: Long? = null,
  val inventoryStandId: Long? = null,
  val historyStandId: Long? = null,
  val historyMarginFilter: HistoryMarginFilter = HistoryMarginFilter.ALL,
)

data class StandKuUiState(
  val isLoading: Boolean = true,
  val stands: List<StandEntity> = emptyList(),
  val products: List<ProductEntity> = emptyList(),
  val stocks: List<StandStockDetail> = emptyList(),
  val transactions: List<SaleTransactionEntity> = emptyList(),
  val filteredTransactions: List<SaleTransactionEntity> = emptyList(),
  val standSummaries: List<StandSummary> = emptyList(),
  val overallSummary: OverallSummary =
    OverallSummary(
      totalRevenue = 0L,
      totalCost = 0L,
      totalMargin = 0L,
      marginPercent = 0.0,
      transactionCount = 0,
      unitsSold = 0,
      totalStockUnits = 0,
      lowStockCount = 0,
      totalStockAssetValue = 0L,
    ),
  val filters: FilterState = FilterState(),
  val cashierDraft: CashierDraftState = CashierDraftState(),
  val negotiationPreview: NegotiationPreview? = null,
  val cashierAvailableStock: Int = 0,
)

class StandKuViewModel(private val repository: StandBusinessRepository) : ViewModel() {

  private val filterState = MutableStateFlow(FilterState())
  private val cashierDraftState = MutableStateFlow(CashierDraftState())
  private val _events = MutableSharedFlow<String>(extraBufferCapacity = 8)
  val events: SharedFlow<String> = _events.asSharedFlow()

  private val rawDataFlow =
    combine(
      repository.observeStands(),
      repository.observeProducts(),
      repository.observeStocks(),
      repository.observeTransactions(),
    ) { stands, products, stocks, transactions ->
      RawBusinessData(stands, products, stocks, transactions)
    }

  val uiState: StateFlow<StandKuUiState> =
    combine(rawDataFlow, filterState, cashierDraftState) { raw, filters, draft ->
        buildUiState(raw, filters, draft)
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = StandKuUiState(),
      )

  private fun buildUiState(
    raw: RawBusinessData,
    filters: FilterState,
    draft: CashierDraftState,
  ): StandKuUiState {
    val standMap = raw.stands.associateBy { it.id }
    val productMap = raw.products.associateBy { it.id }

    val stockDetails =
      raw.stocks.mapNotNull { stock ->
        val stand = standMap[stock.standId] ?: return@mapNotNull null
        val product = productMap[stock.productId] ?: return@mapNotNull null
        StandStockDetail(stock = stock, stand = stand, product = product)
      }

    val periodCutoff = periodStartTimestamp(filters.period)
    val periodTransactions =
      raw.transactions.filter { tx -> tx.createdAt >= periodCutoff }

    val dashboardTransactions =
      if (filters.dashboardStandId != null) {
        periodTransactions.filter { it.standId == filters.dashboardStandId }
      } else {
        periodTransactions
      }

    val dashboardStocks =
      if (filters.dashboardStandId != null) {
        stockDetails.filter { it.stand.id == filters.dashboardStandId }
      } else {
        stockDetails
      }

    val standSummaries =
      raw.stands.map { stand ->
        val standTx = periodTransactions.filter { it.standId == stand.id }
        val standStocks = stockDetails.filter { it.stand.id == stand.id }
        val revenue = standTx.sumOf { it.totalRevenue }
        val cost = standTx.sumOf { it.totalCost }
        val margin = standTx.sumOf { it.marginAmount }
        val marginPct = if (revenue > 0L) (margin.toDouble() / revenue) * 100.0 else 0.0
        StandSummary(
          stand = stand,
          totalRevenue = revenue,
          totalCost = cost,
          totalMargin = margin,
          marginPercent = marginPct,
          transactionCount = standTx.size,
          unitsSold = standTx.sumOf { it.quantity },
          totalStockUnits = standStocks.sumOf { it.stock.quantity },
          lowStockItemCount = standStocks.count { it.isLowStock },
          stockCostAssetValue = standStocks.sumOf { it.stockCostValue },
          totalNegotiationDiffFromBandrol = standTx.sumOf { it.diffFromReferenceTotal },
        )
      }

    val totalRevenue = dashboardTransactions.sumOf { it.totalRevenue }
    val totalCost = dashboardTransactions.sumOf { it.totalCost }
    val totalMargin = dashboardTransactions.sumOf { it.marginAmount }
    val overallMarginPct =
      if (totalRevenue > 0L) (totalMargin.toDouble() / totalRevenue) * 100.0 else 0.0

    val overallSummary =
      OverallSummary(
        totalRevenue = totalRevenue,
        totalCost = totalCost,
        totalMargin = totalMargin,
        marginPercent = overallMarginPct,
        transactionCount = dashboardTransactions.size,
        unitsSold = dashboardTransactions.sumOf { it.quantity },
        totalStockUnits = dashboardStocks.sumOf { it.stock.quantity },
        lowStockCount = dashboardStocks.count { it.isLowStock },
        totalStockAssetValue = dashboardStocks.sumOf { it.stockCostValue },
      )

    val filteredHistory =
      raw.transactions.filter { tx ->
        val standOk = filters.historyStandId == null || tx.standId == filters.historyStandId
        val product = productMap[tx.productId]
        val minFloor = product?.minNegotiatedPrice ?: tx.costPriceUnit
        val health = evaluateMarginHealth(tx.negotiatedPriceUnit, tx.costPriceUnit, minFloor)
        val marginOk =
          when (filters.historyMarginFilter) {
            HistoryMarginFilter.ALL -> true
            HistoryMarginFilter.HEALTHY -> health == MarginHealth.HEALTHY
            HistoryMarginFilter.THIN -> health == MarginHealth.THIN
            HistoryMarginFilter.LOSS -> health == MarginHealth.LOSS
          }
        standOk && marginOk
      }

    val resolvedStandId = draft.selectedStandId?.takeIf { standMap.containsKey(it) } ?: raw.stands.firstOrNull()?.id
    val standProducts =
      stockDetails.filter { it.stand.id == resolvedStandId }.map { it.product to it.stock.quantity }
    val resolvedProductId =
      draft.selectedProductId?.takeIf { id -> productMap.containsKey(id) }
        ?: standProducts.firstOrNull { it.second > 0 }?.first?.id
        ?: raw.products.firstOrNull()?.id

    val activeProduct = resolvedProductId?.let { productMap[it] }
    val activeStockQty =
      stockDetails.firstOrNull {
        it.stand.id == resolvedStandId && it.product.id == resolvedProductId
      }?.stock?.quantity ?: 0

    val effectivePriceDigits =
      if (draft.negotiatedPriceDigits.isEmpty() && activeProduct != null && draft.selectedProductId == null) {
        activeProduct.referencePrice.toString()
      } else {
        draft.negotiatedPriceDigits
      }

    val parsedNegotiatedPrice = effectivePriceDigits.toLongOrNull() ?: 0L
    val safeQty = draft.quantity.coerceAtLeast(1)

    val negotiationPreview =
      activeProduct?.let { prod ->
        val marginUnit = parsedNegotiatedPrice - prod.costPrice
        val totalRev = parsedNegotiatedPrice * safeQty
        val totalProdCost = prod.costPrice * safeQty
        val totalMarg = marginUnit * safeQty
        val marginPct =
          if (parsedNegotiatedPrice > 0L) {
            (marginUnit.toDouble() / parsedNegotiatedPrice) * 100.0
          } else {
            0.0
          }
        val diffBandrolUnit = parsedNegotiatedPrice - prod.referencePrice
        val health =
          evaluateMarginHealth(
            negotiatedPriceUnit = parsedNegotiatedPrice,
            costPriceUnit = prod.costPrice,
            minNegotiatedPriceUnit = prod.minNegotiatedPrice,
          )
        NegotiationPreview(
          costPriceUnit = prod.costPrice,
          referencePriceUnit = prod.referencePrice,
          minNegotiatedPriceUnit = prod.minNegotiatedPrice,
          negotiatedPriceUnit = parsedNegotiatedPrice,
          quantity = safeQty,
          marginPerUnit = marginUnit,
          totalMargin = totalMarg,
          totalRevenue = totalRev,
          totalCost = totalProdCost,
          marginPercent = marginPct,
          diffFromBandrolPerUnit = diffBandrolUnit,
          diffFromBandrolTotal = diffBandrolUnit * safeQty,
          health = health,
        )
      }

    val effectiveDraft =
      draft.copy(
        selectedStandId = resolvedStandId,
        selectedProductId = resolvedProductId,
        negotiatedPriceDigits = effectivePriceDigits,
      )

    return StandKuUiState(
      isLoading = false,
      stands = raw.stands,
      products = raw.products,
      stocks = stockDetails,
      transactions = raw.transactions,
      filteredTransactions = filteredHistory,
      standSummaries = standSummaries,
      overallSummary = overallSummary,
      filters = filters,
      cashierDraft = effectiveDraft,
      negotiationPreview = negotiationPreview,
      cashierAvailableStock = activeStockQty,
    )
  }

  private fun periodStartTimestamp(period: PeriodFilter): Long {
    if (period == PeriodFilter.ALL) return 0L
    val cal = Calendar.getInstance()
    cal.set(Calendar.HOUR_OF_DAY, 0)
    cal.set(Calendar.MINUTE, 0)
    cal.set(Calendar.SECOND, 0)
    cal.set(Calendar.MILLISECOND, 0)
    return when (period) {
      PeriodFilter.TODAY -> cal.timeInMillis
      PeriodFilter.SEVEN_DAYS -> {
        cal.add(Calendar.DAY_OF_YEAR, -6)
        cal.timeInMillis
      }
      PeriodFilter.THIRTY_DAYS -> {
        cal.add(Calendar.DAY_OF_YEAR, -29)
        cal.timeInMillis
      }
      PeriodFilter.ALL -> 0L
    }
  }

  // --- Filter Actions ---

  fun setPeriodFilter(period: PeriodFilter) {
    filterState.update { it.copy(period = period) }
  }

  fun setDashboardStandFilter(standId: Long?) {
    filterState.update { it.copy(dashboardStandId = standId) }
  }

  fun setInventoryStandFilter(standId: Long?) {
    filterState.update { it.copy(inventoryStandId = standId) }
  }

  fun setHistoryStandFilter(standId: Long?) {
    filterState.update { it.copy(historyStandId = standId) }
  }

  fun setHistoryMarginFilter(filter: HistoryMarginFilter) {
    filterState.update { it.copy(historyMarginFilter = filter) }
  }

  // --- Cashier & Negotiation Draft Actions ---

  fun selectCashierStand(standId: Long) {
    val stocksForStand = uiState.value.stocks.filter { it.stand.id == standId && it.stock.quantity > 0 }
    val currentProductId = uiState.value.cashierDraft.selectedProductId
    val keepProduct = stocksForStand.any { it.product.id == currentProductId }
    val nextProduct =
      if (keepProduct) {
        uiState.value.products.firstOrNull { it.id == currentProductId }
      } else {
        stocksForStand.firstOrNull()?.product ?: uiState.value.products.firstOrNull()
      }
    cashierDraftState.update {
      it.copy(
        selectedStandId = standId,
        selectedProductId = nextProduct?.id,
        quantity = 1,
        negotiatedPriceDigits =
          if (keepProduct && it.negotiatedPriceDigits.isNotEmpty()) {
            it.negotiatedPriceDigits
          } else {
            nextProduct?.referencePrice?.toString() ?: ""
          },
      )
    }
  }

  fun selectCashierProduct(product: ProductEntity) {
    cashierDraftState.update {
      it.copy(
        selectedProductId = product.id,
        quantity = 1,
        negotiatedPriceDigits = product.referencePrice.toString(),
      )
    }
  }

  fun setCashierQuantity(quantity: Int) {
    val maxStock = uiState.value.cashierAvailableStock.coerceAtLeast(1)
    cashierDraftState.update { it.copy(quantity = quantity.coerceIn(1, maxStock)) }
  }

  fun setNegotiatedPriceInput(rawInput: String) {
    val digitsOnly = rawInput.filter { it.isDigit() }.take(10)
    cashierDraftState.update { it.copy(negotiatedPriceDigits = digitsOnly) }
  }

  fun applyQuickNegotiationPrice(targetPrice: Long) {
    val clamped = targetPrice.coerceAtLeast(0L)
    cashierDraftState.update { it.copy(negotiatedPriceDigits = clamped.toString()) }
  }

  fun adjustNegotiatedPriceBy(delta: Long) {
    val current = uiState.value.cashierDraft.negotiatedPriceDigits.toLongOrNull() ?: 0L
    val next = (current + delta).coerceAtLeast(0L)
    cashierDraftState.update { it.copy(negotiatedPriceDigits = next.toString()) }
  }

  fun setCashierRole(role: String) {
    cashierDraftState.update { it.copy(role = role) }
  }

  fun setCashierNote(note: String) {
    cashierDraftState.update { it.copy(note = note.take(120)) }
  }

  fun submitNegotiatedSale() {
    val state = uiState.value
    val standId = state.cashierDraft.selectedStandId
    val productId = state.cashierDraft.selectedProductId
    val priceDigits = state.cashierDraft.negotiatedPriceDigits
    if (standId == null) {
      emitMessage("Pilih stand terlebih dahulu")
      return
    }
    if (productId == null) {
      emitMessage("Pilih produk terlebih dahulu")
      return
    }
    val negotiatedPrice = priceDigits.toLongOrNull()
    if (negotiatedPrice == null) {
      emitMessage("Masukkan harga jual hasil negosiasi")
      return
    }

    viewModelScope.launch {
      cashierDraftState.update { it.copy(isSubmitting = true) }
      val result =
        repository.recordNegotiatedSale(
          standId = standId,
          productId = productId,
          quantity = state.cashierDraft.quantity,
          negotiatedPriceUnit = negotiatedPrice,
          role = state.cashierDraft.role,
          note = state.cashierDraft.note,
        )
      cashierDraftState.update { it.copy(isSubmitting = false) }
      result
        .onSuccess {
          cashierDraftState.update { it.copy(quantity = 1, note = "") }
          emitMessage("Transaksi tersimpan & stok stand otomatis terpotong")
        }
        .onFailure { error -> emitMessage(error.message ?: "Gagal menyimpan transaksi") }
    }
  }

  // --- Stand & Inventory CRUD Actions ---

  fun createStarterStands() {
    viewModelScope.launch {
      repository
        .createQuickStarterStands()
        .onSuccess { emitMessage("3 stand awal (Stand 1, 2, 3) berhasil dibuat") }
        .onFailure { emitMessage(it.message ?: "Gagal membuat stand") }
    }
  }

  fun addStand(name: String, location: String, colorTagIndex: Int) {
    viewModelScope.launch {
      repository
        .addStand(name, location, colorTagIndex)
        .onSuccess { emitMessage("Stand \"$name\" ditambahkan") }
        .onFailure { emitMessage(it.message ?: "Gagal menambahkan stand") }
    }
  }

  fun updateStand(stand: StandEntity) {
    viewModelScope.launch {
      repository
        .updateStand(stand)
        .onSuccess { emitMessage("Data stand diperbarui") }
        .onFailure { emitMessage(it.message ?: "Gagal memperbarui stand") }
    }
  }

  fun deleteStand(standId: Long) {
    viewModelScope.launch {
      repository
        .deleteStand(standId)
        .onSuccess { emitMessage("Stand dihapus") }
        .onFailure { emitMessage(it.message ?: "Gagal menghapus stand") }
    }
  }

  fun addProduct(
    name: String,
    category: String,
    costPrice: Long,
    referencePrice: Long,
    minNegotiatedPrice: Long,
  ) {
    viewModelScope.launch {
      repository
        .addProduct(name, category, costPrice, referencePrice, minNegotiatedPrice)
        .onSuccess { emitMessage("Produk \"$name\" ditambahkan ke katalog") }
        .onFailure { emitMessage(it.message ?: "Gagal menambahkan produk") }
    }
  }

  fun updateProduct(product: ProductEntity) {
    viewModelScope.launch {
      repository
        .updateProduct(product)
        .onSuccess { emitMessage("Harga & info produk diperbarui") }
        .onFailure { emitMessage(it.message ?: "Gagal memperbarui produk") }
    }
  }

  fun deleteProduct(productId: Long) {
    viewModelScope.launch {
      repository
        .deleteProduct(productId)
        .onSuccess { emitMessage("Produk dihapus dari katalog") }
        .onFailure { emitMessage(it.message ?: "Gagal menghapus produk") }
    }
  }

  fun upsertStandStock(standId: Long, productId: Long, quantity: Int, lowStockThreshold: Int) {
    viewModelScope.launch {
      repository
        .upsertStandStock(standId, productId, quantity, lowStockThreshold)
        .onSuccess { emitMessage("Stok stand berhasil disimpan") }
        .onFailure { emitMessage(it.message ?: "Gagal menyimpan stok") }
    }
  }

  fun adjustStock(stockId: Long, delta: Int) {
    viewModelScope.launch {
      repository
        .adjustStock(stockId, delta)
        .onFailure { emitMessage(it.message ?: "Gagal mengubah stok") }
    }
  }

  fun transferStock(fromStandId: Long, toStandId: Long, productId: Long, quantity: Int) {
    viewModelScope.launch {
      repository
        .transferStock(fromStandId, toStandId, productId, quantity)
        .onSuccess { emitMessage("Berhasil transfer $quantity pcs antar stand") }
        .onFailure { emitMessage(it.message ?: "Gagal transfer stok") }
    }
  }

  fun voidTransaction(transaction: SaleTransactionEntity) {
    viewModelScope.launch {
      repository
        .voidTransaction(transaction)
        .onSuccess { emitMessage("Transaksi dibatalkan & stok dikembalikan ke stand") }
        .onFailure { emitMessage(it.message ?: "Gagal membatalkan transaksi") }
    }
  }

  private fun emitMessage(message: String) {
    _events.tryEmit(message)
  }

  companion object {
    val Factory: ViewModelProvider.Factory = viewModelFactory {
      initializer {
        val app =
          checkNotNull(this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]) {
            "APPLICATION_KEY missing"
          }
        val db = AppDatabase.getInstance(app)
        StandKuViewModel(StandBusinessRepository(db))
      }
    }
  }
}

private data class RawBusinessData(
  val stands: List<StandEntity>,
  val products: List<ProductEntity>,
  val stocks: List<StandStockEntity>,
  val transactions: List<SaleTransactionEntity>,
)
