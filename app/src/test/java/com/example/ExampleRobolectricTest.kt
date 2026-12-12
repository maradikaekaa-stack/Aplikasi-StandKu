package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.repository.StandBusinessRepository
import com.example.domain.MarginHealth
import com.example.domain.evaluateMarginHealth
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  private lateinit var db: AppDatabase
  private lateinit var repository: StandBusinessRepository

  @Before
  fun setUp() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).allowMainThreadQueries().build()
    repository = StandBusinessRepository(db)
  }

  @After
  fun tearDown() {
    db.close()
  }

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("StandKu", appName)
  }

  @Test
  fun `negotiated sales across stands record distinct margins and deduct stand stock`() = runTest {
    val stand1Id = repository.addStand("Stand 1", "Pasar Pagi", 0).getOrThrow()
    val stand2Id = repository.addStand("Stand 2", "Alun-Alun", 1).getOrThrow()
    val productId =
      repository
        .addProduct(
          name = "Daster Rayon",
          category = "Daster",
          costPrice = 35_000L,
          referencePrice = 55_000L,
          minNegotiatedPrice = 42_000L,
        )
        .getOrThrow()

    repository.upsertStandStock(stand1Id, productId, quantity = 10, lowStockThreshold = 3).getOrThrow()
    repository.upsertStandStock(stand2Id, productId, quantity = 8, lowStockThreshold = 3).getOrThrow()

    // Stand 1 negotiates Rp 48.000 x 2 pcs -> margin = (48000 - 35000) * 2 = 26.000
    val tx1Id =
      repository
        .recordNegotiatedSale(
          standId = stand1Id,
          productId = productId,
          quantity = 2,
          negotiatedPriceUnit = 48_000L,
          role = "Kasir",
          note = "Nego beli 2",
        )
        .getOrThrow()

    // Stand 2 negotiates Rp 40.000 x 1 pcs -> margin = 5.000 (thin margin below 42.000 floor)
    repository
      .recordNegotiatedSale(
        standId = stand2Id,
        productId = productId,
        quantity = 1,
        negotiatedPriceUnit = 40_000L,
        role = "Admin",
        note = "Pelanggan langganan",
      )
      .getOrThrow()

    val stocks = repository.observeStocks().first()
    val s1Stock = stocks.first { it.standId == stand1Id && it.productId == productId }.quantity
    val s2Stock = stocks.first { it.standId == stand2Id && it.productId == productId }.quantity
    assertEquals(8, s1Stock)
    assertEquals(7, s2Stock)

    val transactions = repository.observeTransactions().first()
    assertEquals(2, transactions.size)
    val tx1 = transactions.first { it.id == tx1Id }
    assertEquals(96_000L, tx1.totalRevenue)
    assertEquals(70_000L, tx1.totalCost)
    assertEquals(26_000L, tx1.marginAmount)
    assertEquals(-14_000L, tx1.diffFromReferenceTotal)

    assertEquals(MarginHealth.HEALTHY, evaluateMarginHealth(48_000L, 35_000L, 42_000L))
    assertEquals(MarginHealth.THIN, evaluateMarginHealth(40_000L, 35_000L, 42_000L))
    assertEquals(MarginHealth.LOSS, evaluateMarginHealth(34_000L, 35_000L, 42_000L))

    // Transfer 3 pcs from Stand 1 to Stand 2
    repository.transferStock(stand1Id, stand2Id, productId, 3).getOrThrow()
    val updatedStocks = repository.observeStocks().first()
    assertEquals(5, updatedStocks.first { it.standId == stand1Id }.quantity)
    assertEquals(10, updatedStocks.first { it.standId == stand2Id }.quantity)

    // Void tx1 -> restores 2 pcs back to Stand 1
    assertTrue(repository.voidTransaction(tx1).isSuccess)
    val afterVoidStocks = repository.observeStocks().first()
    assertEquals(7, afterVoidStocks.first { it.standId == stand1Id }.quantity)
  }
}
