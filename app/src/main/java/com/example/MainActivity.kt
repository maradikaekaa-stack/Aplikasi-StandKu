package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.PointOfSale
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.ProductEntity
import com.example.data.local.StandEntity
import com.example.ui.AppDestination
import com.example.ui.StandKuViewModel
import com.example.ui.screens.AssignStockDialog
import com.example.ui.screens.CashierNegotiationScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.InventoryAndStandsScreen
import com.example.ui.screens.ProductFormDialog
import com.example.ui.screens.StandFormDialog
import com.example.ui.screens.TransferStockDialog
import com.example.ui.theme.StandKuTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      StandKuTheme {
        StandKuApp()
      }
    }
  }
}

@Composable
fun StandKuApp(viewModel: StandKuViewModel = viewModel(factory = StandKuViewModel.Factory)) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val snackbarHostState = remember { SnackbarHostState() }
  var currentDestination by rememberSaveable { mutableStateOf(AppDestination.DASHBOARD) }

  var showStandDialog by remember { mutableStateOf(false) }
  var editingStand by remember { mutableStateOf<StandEntity?>(null) }

  var showProductDialog by remember { mutableStateOf(false) }
  var editingProduct by remember { mutableStateOf<ProductEntity?>(null) }

  var showAssignStockDialog by remember { mutableStateOf(false) }
  var assignStockStandId by remember { mutableStateOf<Long?>(null) }
  var assignStockProductId by remember { mutableStateOf<Long?>(null) }

  var showTransferDialog by remember { mutableStateOf(false) }

  LaunchedEffect(Unit) {
    viewModel.events.collect { message ->
      snackbarHostState.showSnackbar(message)
    }
  }

  BackHandler(enabled = currentDestination != AppDestination.DASHBOARD) {
    currentDestination = AppDestination.DASHBOARD
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useNavigationRail = maxWidth >= 600.dp

    Scaffold(
      modifier = Modifier.fillMaxSize(),
      contentWindowInsets = WindowInsets.safeDrawing,
      snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
      bottomBar = {
        if (!useNavigationRail) {
          NavigationBar {
            AppDestination.entries.forEach { dest ->
              val selected = currentDestination == dest
              NavigationBarItem(
                selected = selected,
                onClick = { currentDestination = dest },
                icon = {
                  Icon(
                    imageVector = destinationIcon(dest, selected),
                    contentDescription = dest.label,
                  )
                },
                label = { Text(dest.label) },
                modifier = Modifier.testTag("nav_${dest.name.lowercase()}"),
              )
            }
          }
        }
      },
    ) { innerPadding ->
      Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
        if (useNavigationRail) {
          NavigationRail {
            AppDestination.entries.forEach { dest ->
              val selected = currentDestination == dest
              NavigationRailItem(
                selected = selected,
                onClick = { currentDestination = dest },
                icon = {
                  Icon(
                    imageVector = destinationIcon(dest, selected),
                    contentDescription = dest.label,
                  )
                },
                label = { Text(dest.label) },
                modifier = Modifier.testTag("rail_${dest.name.lowercase()}"),
              )
            }
          }
        }

        Box(modifier = Modifier.weight(1f).fillMaxSize()) {
          when (currentDestination) {
            AppDestination.DASHBOARD ->
              DashboardScreen(
                uiState = uiState,
                onSelectPeriod = viewModel::setPeriodFilter,
                onSelectStandFilter = viewModel::setDashboardStandFilter,
                onOpenCashierForStand = { standId ->
                  viewModel.selectCashierStand(standId)
                  currentDestination = AppDestination.CASHIER
                },
                onOpenInventoryForStand = { standId ->
                  viewModel.setInventoryStandFilter(standId)
                  currentDestination = AppDestination.INVENTORY
                },
                onOpenAddStand = {
                  editingStand = null
                  showStandDialog = true
                },
                onCreateStarterStands = viewModel::createStarterStands,
              )

            AppDestination.CASHIER ->
              CashierNegotiationScreen(
                uiState = uiState,
                onSelectStand = viewModel::selectCashierStand,
                onSelectProduct = viewModel::selectCashierProduct,
                onChangeQuantity = viewModel::setCashierQuantity,
                onChangePriceInput = viewModel::setNegotiatedPriceInput,
                onApplyQuickPrice = viewModel::applyQuickNegotiationPrice,
                onAdjustPriceBy = viewModel::adjustNegotiatedPriceBy,
                onChangeRole = viewModel::setCashierRole,
                onChangeNote = viewModel::setCashierNote,
                onSubmitSale = viewModel::submitNegotiatedSale,
                onGoToInventory = {
                  viewModel.setInventoryStandFilter(uiState.cashierDraft.selectedStandId)
                  currentDestination = AppDestination.INVENTORY
                },
                onOpenAddStand = {
                  editingStand = null
                  showStandDialog = true
                },
              )

            AppDestination.INVENTORY ->
              InventoryAndStandsScreen(
                uiState = uiState,
                onSelectInventoryStandFilter = viewModel::setInventoryStandFilter,
                onAdjustStock = viewModel::adjustStock,
                onOpenAddStand = {
                  editingStand = null
                  showStandDialog = true
                },
                onOpenEditStand = { stand ->
                  editingStand = stand
                  showStandDialog = true
                },
                onDeleteStand = viewModel::deleteStand,
                onOpenAddProduct = {
                  editingProduct = null
                  showProductDialog = true
                },
                onOpenEditProduct = { product ->
                  editingProduct = product
                  showProductDialog = true
                },
                onDeleteProduct = viewModel::deleteProduct,
                onOpenAssignStock = { standId, productId ->
                  assignStockStandId = standId
                  assignStockProductId = productId
                  showAssignStockDialog = true
                },
                onOpenTransferStock = { showTransferDialog = true },
              )

            AppDestination.HISTORY ->
              HistoryScreen(
                uiState = uiState,
                onSelectHistoryStand = viewModel::setHistoryStandFilter,
                onSelectMarginFilter = viewModel::setHistoryMarginFilter,
                onVoidTransaction = viewModel::voidTransaction,
                onOpenCashier = { currentDestination = AppDestination.CASHIER },
              )
          }
        }
      }
    }
  }

  if (showStandDialog) {
    StandFormDialog(
      initialStand = editingStand,
      onDismiss = { showStandDialog = false },
      onSave = { name, location, colorIdx ->
        val existing = editingStand
        if (existing == null) {
          viewModel.addStand(name, location, colorIdx)
        } else {
          viewModel.updateStand(existing.copy(name = name, location = location, colorTagIndex = colorIdx))
        }
        showStandDialog = false
      },
    )
  }

  if (showProductDialog) {
    ProductFormDialog(
      initialProduct = editingProduct,
      onDismiss = { showProductDialog = false },
      onSave = { name, category, costPrice, refPrice, minNego ->
        val existing = editingProduct
        if (existing == null) {
          viewModel.addProduct(name, category, costPrice, refPrice, minNego)
        } else {
          viewModel.updateProduct(
            existing.copy(
              name = name,
              category = category,
              costPrice = costPrice,
              referencePrice = refPrice,
              minNegotiatedPrice = minNego,
            )
          )
        }
        showProductDialog = false
      },
    )
  }

  if (showAssignStockDialog) {
    AssignStockDialog(
      stands = uiState.stands,
      products = uiState.products,
      initialStandId = assignStockStandId,
      initialProductId = assignStockProductId,
      existingStocks = uiState.stocks,
      onDismiss = { showAssignStockDialog = false },
      onSave = { standId, productId, qty, threshold ->
        viewModel.upsertStandStock(standId, productId, qty, threshold)
        showAssignStockDialog = false
      },
    )
  }

  if (showTransferDialog) {
    TransferStockDialog(
      stands = uiState.stands,
      stocks = uiState.stocks,
      onDismiss = { showTransferDialog = false },
      onTransfer = { fromId, toId, productId, qty ->
        viewModel.transferStock(fromId, toId, productId, qty)
        showTransferDialog = false
      },
    )
  }
}

private fun destinationIcon(destination: AppDestination, selected: Boolean) =
  when (destination) {
    AppDestination.DASHBOARD -> if (selected) Icons.Filled.Analytics else Icons.Outlined.Analytics
    AppDestination.CASHIER -> if (selected) Icons.Filled.PointOfSale else Icons.Outlined.PointOfSale
    AppDestination.INVENTORY -> if (selected) Icons.Filled.Inventory2 else Icons.Outlined.Inventory2
    AppDestination.HISTORY -> if (selected) Icons.Filled.History else Icons.Outlined.History
  }
