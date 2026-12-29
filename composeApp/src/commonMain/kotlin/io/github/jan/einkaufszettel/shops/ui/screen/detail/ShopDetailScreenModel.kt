package io.github.jan.einkaufszettel.shops.ui.screen.detail

import cafe.adriel.voyager.core.model.screenModelScope
import io.github.jan.einkaufszettel.shops.data.local.PendingProductActionDataSource
import io.github.jan.einkaufszettel.shops.data.local.ProductDataSource
import io.github.jan.einkaufszettel.shops.data.local.ShopDataSource
import io.github.jan.einkaufszettel.shops.data.remote.ProductApi
import io.github.jan.einkaufszettel.shops.data.sync.ProductSyncManager
import io.github.jan.einkaufszettel.shops.ui.screen.ShopProductScreenModel
import io.supabase.auth.Auth
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class ShopDetailScreenModel(
    private val shopId: Long,
    productApi: ProductApi,
    productDataSource: ProductDataSource,
    pendingProductActionDataSource: PendingProductActionDataSource,
    productSyncManager: ProductSyncManager,
    shopDataSource: ShopDataSource,
    auth: Auth
): ShopProductScreenModel(auth, productApi, productDataSource, pendingProductActionDataSource, productSyncManager) {

    val productFlow = productDataSource.getAllProducts()
        .map { it.filter { product -> product.shopId == shopId } }
        .stateIn(screenModelScope, SharingStarted.Eagerly, emptyList())

    val shopFlow = shopDataSource.getShopById(shopId).stateIn(screenModelScope, SharingStarted.Eagerly, null)

    fun createProduct(content: String) = createProduct(shopId, content)

}