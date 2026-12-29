package io.github.jan.einkaufszettel.shops.ui.screen

import cafe.adriel.voyager.core.model.screenModelScope
import io.github.jan.einkaufszettel.PlatformNetworkContext
import io.github.jan.einkaufszettel.app.ui.AppState
import io.github.jan.einkaufszettel.app.ui.AppStateModel
import io.github.jan.einkaufszettel.shops.data.local.PendingProductActionDataSource
import io.github.jan.einkaufszettel.shops.data.local.PendingProductActionType
import io.github.jan.einkaufszettel.shops.data.local.ProductDataSource
import io.github.jan.einkaufszettel.shops.data.remote.ProductApi
import io.github.jan.einkaufszettel.shops.data.remote.ProductDto
import io.github.jan.einkaufszettel.shops.data.sync.ProductSyncManager
import io.supabase.auth.Auth
import io.supabase.exceptions.RestException
import kotlinx.coroutines.launch
import kotlin.time.Clock

open class ShopProductScreenModel(
    private val auth: Auth,
    private val productApi: ProductApi,
    private val productDataSource: ProductDataSource,
    private val pendingProductActionDataSource: PendingProductActionDataSource,
    private val productSyncManager: ProductSyncManager,
): AppStateModel() {

    fun changeDoneStatus(productId: Long, done: Boolean) {
        screenModelScope.launch(PlatformNetworkContext) {
            val doneById = if (done) auth.currentUserOrNull()?.id else null
            val doneSince = if (done) Clock.System.now() else null
            productDataSource.changeDoneStatus(productId, doneById, doneSince)

            if (productId < 0) {
                pendingProductActionDataSource.enqueueToggleDone(productId, 0L, doneById, doneSince)
                productSyncManager.syncPendingActions()
                return@launch
            }

            runCatching {
                productApi.changeDoneStatus(productId, doneById)
            }.onSuccess {
                pendingProductActionDataSource.deleteForProductAndType(productId, PendingProductActionType.TOGGLE_DONE)
                productDataSource.changeDoneStatus(productId, it.doneBy, it.doneSince)
            }.onFailure {
                it.printStackTrace()
                when (it) {
                    is RestException -> mutableState.value = AppState.Error(it.message ?: "")
                    else -> pendingProductActionDataSource.enqueueToggleDone(productId, 0L, doneById, doneSince)
                }
            }
        }
    }

    fun deleteProduct(productId: Long) {
        screenModelScope.launch(PlatformNetworkContext) {
            productDataSource.deleteProductById(productId)

            if (productId < 0) {
                pendingProductActionDataSource.enqueueDelete(productId, 0L)
                return@launch
            }

            runCatching {
                productApi.deleteProduct(productId)
            }.onSuccess {
                pendingProductActionDataSource.deleteForProduct(productId)
            }.onFailure {
                it.printStackTrace()
                when (it) {
                    is RestException -> mutableState.value = AppState.Error(it.message ?: "")
                    else -> pendingProductActionDataSource.enqueueDelete(productId, 0L)
                }
            }
        }
    }

    fun editContent(productId: Long, content: String) {
        screenModelScope.launch(PlatformNetworkContext) {
            productDataSource.editContent(productId, content)

            if (productId < 0) {
                pendingProductActionDataSource.enqueueEdit(productId, 0L, content)
                productSyncManager.syncPendingActions()
                return@launch
            }

            runCatching {
                productApi.editContent(productId, content)
            }.onSuccess {
                pendingProductActionDataSource.deleteForProductAndType(productId, PendingProductActionType.EDIT)
                productDataSource.editContent(productId, it.content)
            }.onFailure {
                it.printStackTrace()
                when (it) {
                    is RestException -> mutableState.value = AppState.Error(it.message ?: "")
                    else -> pendingProductActionDataSource.enqueueEdit(productId, 0L, content)
                }
            }
        }
    }

    fun createProduct(shopId: Long, content: String) {
        screenModelScope.launch(PlatformNetworkContext) {
            val creatorId = auth.currentUserOrNull()?.id ?: run {
                mutableState.value = AppState.Error("User not logged in")
                return@launch
            }
            val now = Clock.System.now()
            val tempId = -now.toEpochMilliseconds()
            val localProduct = ProductDto(
                id = tempId,
                createdAt = now,
                content = content,
                shopId = shopId,
                userId = creatorId,
                doneBy = null,
                doneSince = null
            )
            productDataSource.insertProduct(localProduct)

            runCatching {
                productApi.createProduct(shopId, content, creatorId)
            }.onSuccess { created ->
                productDataSource.deleteProductById(tempId)
                productDataSource.insertProduct(created)
            }.onFailure {
                it.printStackTrace()
                when (it) {
                    is RestException -> {
                        productDataSource.deleteProductById(tempId)
                        mutableState.value = AppState.Error(it.message ?: "")
                    }
                    else -> pendingProductActionDataSource.enqueueCreate(tempId, shopId, content, creatorId)
                }
            }
        }
    }

}