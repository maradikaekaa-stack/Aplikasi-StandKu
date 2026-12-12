package com.example.data.repository

import androidx.room.withTransaction
import com.example.data.local.AppDatabase
import com.example.data.local.ProductEntity
import com.example.data.local.SaleTransactionEntity
import com.example.data.local.StandEntity
import com.example.data.local.StandStockEntity
import kotlinx.coroutines.flow.Flow

class StandBusinessRepository(private val database: AppDatabase) {
  private val standDao = database.standDao()
  private val productDao = database.productDao()
  private val standStockDao = database.standStockDao()
  private val saleTransactionDao = database.saleTransactionDao()

  fun observeStands(): Flow<List<StandEntity>> = standDao.observeAllStands()

  fun observeProducts(): Flow<List<ProductEntity>> = productDao.observeAllProducts()

  fun observeStocks(): Flow<List<StandStockEntity>> = standStockDao.observeAllStocks()

  fun observeTransactions(): Flow<List<SaleTransactionEntity>> =
    saleTransactionDao.observeAllTransactions()

  suspend fun addStand(name: String, location: String, colorTagIndex: Int): Result<Long> =
    runCatching {
      val trimmedName = name.trim()
      require(trimmedName.isNotEmpty()) { "Nama stand tidak boleh kosong" }
      standDao.insertStand(
        StandEntity(
          name = trimmedName,
          location = location.trim().ifEmpty { "Lokasi belum diisi" },
          colorTagIndex = colorTagIndex,
        )
      )
    }

  suspend fun updateStand(stand: StandEntity): Result<Unit> = runCatching {
    require(stand.name.trim().isNotEmpty()) { "Nama stand tidak boleh kosong" }
    standDao.updateStand(
      stand.copy(
        name = stand.name.trim(),
        location = stand.location.trim().ifEmpty { "Lokasi belum diisi" },
      )
    )
  }

  suspend fun deleteStand(standId: Long): Result<Unit> = runCatching {
    standDao.deleteStandById(standId)
  }

  suspend fun createQuickStarterStands(): Result<Unit> = runCatching {
    database.withTransaction {
      val existingStands = listOf(
        StandEntity(name = "Stand 1", location = "Lokasi Utama", colorTagIndex = 0),
        StandEntity(name = "Stand 2", location = "Cabang Pasar / Bazar", colorTagIndex = 1),
        StandEntity(name = "Stand 3", location = "Titik Event / Mall", colorTagIndex = 2),
      )
      existingStands.forEach { standDao.insertStand(it) }
    }
  }

  suspend fun addProduct(
    name: String,
    category: String,
    costPrice: Long,
    referencePrice: Long,
    minNegotiatedPrice: Long,
  ): Result<Long> = runCatching {
    val trimmedName = name.trim()
    require(trimmedName.isNotEmpty()) { "Nama produk tidak boleh kosong" }
    require(costPrice >= 0L) { "Harga modal tidak boleh negatif" }
    require(referencePrice >= 0L) { "Harga bandrol tidak boleh negatif" }
    require(minNegotiatedPrice >= 0L) { "Batas minimal nego tidak boleh negatif" }
    productDao.insertProduct(
      ProductEntity(
        name = trimmedName,
        category = category.trim().ifEmpty { "Pakaian" },
        costPrice = costPrice,
        referencePrice = referencePrice,
        minNegotiatedPrice = minNegotiatedPrice,
      )
    )
  }

  suspend fun updateProduct(product: ProductEntity): Result<Unit> = runCatching {
    require(product.name.trim().isNotEmpty()) { "Nama produk tidak boleh kosong" }
    require(product.costPrice >= 0L) { "Harga modal tidak boleh negatif" }
    require(product.referencePrice >= 0L) { "Harga bandrol tidak boleh negatif" }
    require(product.minNegotiatedPrice >= 0L) { "Batas minimal nego tidak boleh negatif" }
    productDao.updateProduct(
      product.copy(
        name = product.name.trim(),
        category = product.category.trim().ifEmpty { "Pakaian" },
      )
    )
  }

  suspend fun deleteProduct(productId: Long): Result<Unit> = runCatching {
    productDao.deleteProductById(productId)
  }

  suspend fun upsertStandStock(
    standId: Long,
    productId: Long,
    quantity: Int,
    lowStockThreshold: Int = 5,
  ): Result<Unit> = runCatching {
    require(quantity >= 0) { "Jumlah stok tidak boleh negatif" }
    database.withTransaction {
      val existing = standStockDao.getStock(standId, productId)
      val now = System.currentTimeMillis()
      if (existing != null) {
        standStockDao.upsertStock(
          existing.copy(
            quantity = quantity,
            lowStockThreshold = lowStockThreshold.coerceAtLeast(0),
            updatedAt = now,
          )
        )
      } else {
        standStockDao.upsertStock(
          StandStockEntity(
            standId = standId,
            productId = productId,
            quantity = quantity,
            lowStockThreshold = lowStockThreshold.coerceAtLeast(0),
            updatedAt = now,
          )
        )
      }
    }
  }

  suspend fun adjustStock(stockId: Long, delta: Int): Result<Unit> = runCatching {
    database.withTransaction {
      val stock =
        standStockDao.getStockById(stockId) ?: error("Data stok tidak ditemukan di stand ini")
      val nextQty = (stock.quantity + delta).coerceAtLeast(0)
      standStockDao.updateQuantity(stockId, nextQty, System.currentTimeMillis())
    }
  }

  suspend fun deleteStock(stockId: Long): Result<Unit> = runCatching {
    standStockDao.deleteStockById(stockId)
  }

  suspend fun transferStock(
    fromStandId: Long,
    toStandId: Long,
    productId: Long,
    quantity: Int,
  ): Result<Unit> = runCatching {
    require(fromStandId != toStandId) { "Stand asal dan tujuan harus berbeda" }
    require(quantity > 0) { "Jumlah transfer minimal 1 pcs" }
    database.withTransaction {
      val source =
        standStockDao.getStock(fromStandId, productId)
          ?: error("Produk belum memiliki stok di stand asal")
      require(source.quantity >= quantity) {
        "Stok stand asal hanya ${source.quantity} pcs, tidak cukup untuk transfer $quantity pcs"
      }
      val now = System.currentTimeMillis()
      standStockDao.updateQuantity(source.id, source.quantity - quantity, now)
      val destination = standStockDao.getStock(toStandId, productId)
      if (destination != null) {
        standStockDao.updateQuantity(destination.id, destination.quantity + quantity, now)
      } else {
        standStockDao.upsertStock(
          StandStockEntity(
            standId = toStandId,
            productId = productId,
            quantity = quantity,
            lowStockThreshold = source.lowStockThreshold,
            updatedAt = now,
          )
        )
      }
    }
  }

  suspend fun recordNegotiatedSale(
    standId: Long,
    productId: Long,
    quantity: Int,
    negotiatedPriceUnit: Long,
    role: String,
    note: String,
  ): Result<Long> = runCatching {
    require(quantity > 0) { "Jumlah penjualan minimal 1 pcs" }
    require(negotiatedPriceUnit >= 0L) { "Harga jual tidak boleh negatif" }
    database.withTransaction {
      val stand = standDao.getStandById(standId) ?: error("Stand tidak ditemukan")
      val product = productDao.getProductById(productId) ?: error("Produk tidak ditemukan")
      val stock =
        standStockDao.getStock(standId, productId)
          ?: error("Stok ${product.name} di ${stand.name} belum diatur")
      require(stock.quantity >= quantity) {
        "Stok ${product.name} di ${stand.name} tersisa ${stock.quantity} pcs"
      }

      val now = System.currentTimeMillis()
      standStockDao.updateQuantity(stock.id, stock.quantity - quantity, now)

      val totalRevenue = negotiatedPriceUnit * quantity
      val totalCost = product.costPrice * quantity
      val marginAmount = totalRevenue - totalCost
      val diffFromRefTotal = (negotiatedPriceUnit - product.referencePrice) * quantity

      saleTransactionDao.insertTransaction(
        SaleTransactionEntity(
          standId = stand.id,
          standName = stand.name,
          productId = product.id,
          productName = product.name,
          quantity = quantity,
          costPriceUnit = product.costPrice,
          referencePriceUnit = product.referencePrice,
          negotiatedPriceUnit = negotiatedPriceUnit,
          totalRevenue = totalRevenue,
          totalCost = totalCost,
          marginAmount = marginAmount,
          diffFromReferenceTotal = diffFromRefTotal,
          role = role.ifBlank { "Kasir" },
          note = note.trim(),
          createdAt = now,
        )
      )
    }
  }

  suspend fun voidTransaction(transaction: SaleTransactionEntity): Result<Unit> = runCatching {
    database.withTransaction {
      val stand = standDao.getStandById(transaction.standId)
      val product = productDao.getProductById(transaction.productId)
      if (stand != null && product != null) {
        val currentStock = standStockDao.getStock(stand.id, product.id)
        val now = System.currentTimeMillis()
        if (currentStock != null) {
          standStockDao.updateQuantity(
            currentStock.id,
            currentStock.quantity + transaction.quantity,
            now,
          )
        } else {
          standStockDao.upsertStock(
            StandStockEntity(
              standId = stand.id,
              productId = product.id,
              quantity = transaction.quantity,
              updatedAt = now,
            )
          )
        }
      }
      saleTransactionDao.deleteTransactionById(transaction.id)
    }
  }
}
