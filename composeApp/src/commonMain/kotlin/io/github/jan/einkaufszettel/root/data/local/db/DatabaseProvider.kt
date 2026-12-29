package io.github.jan.einkaufszettel.root.data.local.db

import app.cash.sqldelight.async.coroutines.awaitCreate
import einkaufszettel.CardTable
import einkaufszettel.PendingProductActionTable
import einkaufszettel.ProductTable
import einkaufszettel.RecipeTable
import einkaufszettel.ShopTable
import io.github.jan.einkaufszettel.db.Einkaufszettel
import io.github.jan.einkaufszettel.root.data.local.db.adapters.InstantAdapter
import io.github.jan.einkaufszettel.root.data.local.db.adapters.ListToStringAdapter
import io.supabase.CurrentPlatformTarget
import io.supabase.PlatformTarget
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

interface DatabaseProvider {

    val isInitialized: Boolean

    suspend fun initDatabase(): Einkaufszettel

    fun getDatabase(): Einkaufszettel

}

internal class DatabaseProviderImpl(
    private val driverFactory: DatabaseDriverFactory
): DatabaseProvider {

    private val mutex = Mutex()
    private lateinit var database: Einkaufszettel

    override val isInitialized: Boolean
        get() = this::database.isInitialized

    override suspend fun initDatabase(): Einkaufszettel {
        return mutex.withLock {
            if (this::database.isInitialized) return database
            val driver = driverFactory.createDriver()
            if(CurrentPlatformTarget == PlatformTarget.JS) {
                Einkaufszettel.Schema.awaitCreate(driver)
            }
            database = Einkaufszettel(
                driver = driver,
                cardTableAdapter = CardTable.Adapter(InstantAdapter, ListToStringAdapter),
                pendingProductActionTableAdapter = PendingProductActionTable.Adapter(InstantAdapter, InstantAdapter),
                productTableAdapter = ProductTable.Adapter(InstantAdapter, InstantAdapter),
                recipeTableAdapter = RecipeTable.Adapter(InstantAdapter, ListToStringAdapter),
                shopTableAdapter = ShopTable.Adapter(InstantAdapter, ListToStringAdapter)
            )
            database
        }
    }

    override fun getDatabase(): Einkaufszettel {
        if(!this::database.isInitialized) throw IllegalStateException("Database not initialized")
        return database
    }

}