package ir.truelearn.digikala

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.stringPreferencesKey
import ir.truelearn.digikala.data.datastore.DataStoreRepositoryImpl
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first

import android.content.ContextWrapper
import android.database.sqlite.SQLiteDatabase
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import ir.truelearn.digikala.data.db.DigikalaDatabase
import ir.truelearn.digikala.data.model.basket.CartDetails
import ir.truelearn.digikala.data.model.basket.CartItem
import ir.truelearn.digikala.data.model.basket.CartStatus
import ir.truelearn.digikala.data.model.basket.checkoutFingerprint
import ir.truelearn.digikala.data.model.prfile.FavItem
import ir.truelearn.digikala.data.model.purchase.PaymentCallback
import ir.truelearn.digikala.data.model.purchase.PaymentStage
import ir.truelearn.digikala.data.model.purchase.PendingPayment
import ir.truelearn.digikala.data.model.purchase.PendingPaymentStore
import ir.truelearn.digikala.data.remote.BasketApiInterface
import ir.truelearn.digikala.repository.BasketRepository
import ir.truelearn.digikala.util.AES
import ir.truelearn.digikala.feature.basket.BasketViewModel
import java.util.UUID
import kotlinx.coroutines.Job
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class StorageRegressionTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val item = CartItem("p1", "Fixture", "Seller", 101, 10, "", 2, CartStatus.CURRENT_CART)

    @Test
    fun aesReadsExistingFormatAndWritesTheKnownAndroidBase64Vector() {
        val key = "0123456789abcdef"
        val iv = "fedcba9876543210"
        val ciphertext = "f/bdG+Sc88XvXPUjpG4lXw==\n"
        assertEquals(ciphertext, AES.encryptAES("session-fixture", key, iv))
        assertEquals("session-fixture", AES.decryptAES(ciphertext, key, iv))
        val text = "نشانی نمونه 🛒".repeat(12)
        val encoded = AES.encryptAES(text, key, iv)
        assertTrue(encoded.lines().count { it.isNotEmpty() } > 1)
        assertTrue(encoded.lines().filter { it.isNotEmpty() }.all { it.length <= 76 })
        assertEquals(text, AES.decryptAES(encoded, key, iv))
        assertThrows(IllegalArgumentException::class.java) { AES.decryptAES("a", key, iv) }
    }

    @Test
    fun basketMutationsUpdateTotalsAndKeepNextListSeparate() = runBlocking {
        Room.inMemoryDatabaseBuilder(context, DigikalaDatabase::class.java).build().useDatabase { database ->
            val api = object : BasketApiInterface {
                override suspend fun getSuggestedItems() = error("No network in the basket test")
            }
            val repository = BasketRepository(api, database.cartDao())
            val viewModel = BasketViewModel(repository)
            try {
                assertEquals(emptyList<CartItem>(), repository.currentCartItems.first())
                repository.insertCartItem(item)
                repository.insertCartItem(item.copy(count = 9))
                assertEquals(listOf(item), repository.currentCartItems.first())
                assertEquals(2, repository.getItemsCountInBasket("p1").first())
                withTimeout(5_000) {
                    viewModel.currentCart.first { it?.totals == CartDetails(2, 202, 20, 182) }
                }

                repository.changeCartItemCount("p1", 3)
                withTimeout(5_000) {
                    viewModel.currentCart.first { it?.totals == CartDetails(3, 303, 30, 273) }
                }
                repository.changeCartItemStatus("p1", CartStatus.NEXT_CART)
                assertEquals(0, repository.currentCartItemsCount.first())
                assertEquals(3, repository.nextCartItemsCount.first())
                withTimeout(5_000) { viewModel.currentCart.first { it?.totals == CartDetails(0, 0, 0, 0) } }

                val nextItem = repository.nextCartItems.first().single()
                assertEquals(item.copy(count = 3, cartStatus = CartStatus.NEXT_CART), nextItem)
                repository.insertCartItem(item.copy(itemId = "p2"))
                repository.deleteAllItems()
                assertEquals(emptyList<CartItem>(), repository.currentCartItems.first())
                assertEquals(listOf(nextItem), repository.nextCartItems.first())
                repository.removeFromCart(nextItem)
                assertFalse(repository.isItemExistInBasket("p1").first())
            } finally {
                checkNotNull(viewModel.viewModelScope.coroutineContext[Job]).cancelAndJoin()
            }
        }
    }

    @Test
    fun migrationFromVersionOnePreservesBasketAndAddsFavorites() = runBlocking {
        val name = "regression-${UUID.randomUUID()}.db"
        val path = context.getDatabasePath(name)
        val directory = checkNotNull(path.parentFile)
        check(directory.isDirectory || directory.mkdirs()) { "Cannot create fixture database directory" }
        try {
            SQLiteDatabase.openOrCreateDatabase(path, null).use { legacy ->
                // Version 1 contained only the CartItem entity (54b9e1c).
                legacy.execSQL("""
                    CREATE TABLE shopping_cart (
                        itemId TEXT NOT NULL PRIMARY KEY, name TEXT NOT NULL, seller TEXT NOT NULL,
                        price INTEGER NOT NULL, discountPercent INTEGER NOT NULL, image TEXT NOT NULL,
                        count INTEGER NOT NULL, cartStatus TEXT NOT NULL
                    )
                """.trimIndent())
                legacy.execSQL(
                    "INSERT INTO shopping_cart VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                    arrayOf<Any>(item.itemId, item.name, item.seller, item.price, item.discountPercent,
                        item.image, item.count, item.cartStatus.name)
                )
                legacy.version = 1
            }
            Room.databaseBuilder(context, DigikalaDatabase::class.java, name)
                .addMigrations(DigikalaDatabase.MIGRATION_1_2).build().useDatabase { migrated ->
                    assertEquals(listOf(item), migrated.cartDao().getAllItems(CartStatus.CURRENT_CART).first())
                    val favorites = migrated.FavoriteListDao()
                    assertEquals(emptyList<FavItem>(), favorites.getAllFavoriteItems().first())
                    val favorite = FavItem("p1", 10, "", "Fixture", 101, "Seller", 4.0)
                    favorites.addFavoriteItem(favorite)
                    assertEquals(listOf(favorite), favorites.getAllFavoriteItems().first())
                }
            Room.databaseBuilder(context, DigikalaDatabase::class.java, name).build().useDatabase { reopened ->
                assertEquals(listOf(item), reopened.cartDao().getAllItems(CartStatus.CURRENT_CART).first())
                assertTrue(reopened.FavoriteListDao().isFavoriteItemExist("p1").first())
            }
        } finally {
            context.deleteDatabase(name)
        }
    }

    private suspend fun DigikalaDatabase.useDatabase(block: suspend (DigikalaDatabase) -> Unit) {
        try {
            block(this)
        } finally {
            close()
        }
    }
    @Test
    fun encryptedPreferencesReopenAfterTheFirstStoreShutsDown() = kotlinx.coroutines.runBlocking {
        val context = androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().targetContext
        val directory = java.io.File(context.cacheDir, java.util.UUID.randomUUID().toString()).apply { mkdir() }
        val file = java.io.File(directory, "fixture.preferences_pb")
        val scopes = mutableListOf<kotlinx.coroutines.Job>()
        fun store(): androidx.datastore.core.DataStore<androidx.datastore.preferences.core.Preferences> {
            val job = SupervisorJob().also(scopes::add)
            return PreferenceDataStoreFactory.create(scope = CoroutineScope(Dispatchers.IO + job)) { file }
        }
        try {
            val first = store()
            val key = "1234567890abcdef"
            val iv = "abcdef1234567890"
            val secret = "synthetic-session-fixture"
            DataStoreRepositoryImpl(first, key, iv).putString("TOKEN", secret)
            assertNotEquals(secret, first.data.first()[stringPreferencesKey("TOKEN")])
            scopes.first().cancelAndJoin()

            val reopened = store()
            assertEquals(secret, DataStoreRepositoryImpl(reopened, key, iv).getString("TOKEN"))
            assertNull(DataStoreRepositoryImpl(reopened, "0000000000000000", iv).getString("TOKEN"))
            DataStoreRepositoryImpl(reopened, key, iv).putStrings(mapOf("TOKEN" to null))
            assertNull(reopened.data.first()[stringPreferencesKey("TOKEN")])
        } finally {
            scopes.forEach { it.cancelAndJoin() }
            file.delete()
            directory.delete()
        }
    }

    @Test
    fun confirmationClearsOnlyAnUnchangedCurrentCart() = runBlocking {
        val database = Room.inMemoryDatabaseBuilder(context, DigikalaDatabase::class.java).build()
        try {
            val dao = database.cartDao()
            val saved = item.copy(itemId = "saved", cartStatus = CartStatus.NEXT_CART)
            dao.insertCartItem(item)
            dao.insertCartItem(saved)
            val snapshot = listOf(item).checkoutFingerprint()
            dao.changeCountCartItem(item.itemId, 3)
            dao.clearPurchasedCart(snapshot)
            assertEquals(3, dao.getCartSnapshot(CartStatus.CURRENT_CART).single().count)
            dao.changeCountCartItem(item.itemId, item.count)
            dao.clearPurchasedCart(snapshot)
            assertTrue(dao.getCartSnapshot(CartStatus.CURRENT_CART).isEmpty())
            assertEquals(listOf(saved), dao.getCartSnapshot(CartStatus.NEXT_CART))
        } finally {
            database.close()
        }
    }

    @Test
    fun verificationClaimSurvivesReopeningLocalPaymentState() = runBlocking {
        val name = "payment-test-${UUID.randomUUID()}"
        val testContext = object : ContextWrapper(context) {
            override fun getSharedPreferences(nameIgnored: String, mode: Int) =
                context.getSharedPreferences(name, mode)
        }
        try {
            val store = PendingPaymentStore(testContext)
            assertNull(store.read())
            val authority = "A".repeat(36)
            val pending = PendingPayment("order-fixture", 5, "50", "account-fixture", "merchant-fixture",
                authority, PaymentStage.AWAITING_CALLBACK)
            val callback = PaymentCallback(authority, true)
            assertTrue(store.save(pending))
            assertTrue(PendingPaymentStore(testContext).read()!!.accepts(callback, pending.account, pending.merchant))
            assertTrue(store.save(pending.copy(stage = PaymentStage.VERIFYING)))
            assertFalse(PendingPaymentStore(testContext).read()!!.accepts(callback, pending.account, pending.merchant))
        } finally {
            context.getSharedPreferences(name, android.content.Context.MODE_PRIVATE).edit().clear().commit()
        }
    }

}
