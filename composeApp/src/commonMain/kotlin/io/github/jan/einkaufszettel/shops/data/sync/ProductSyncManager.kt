package io.github.jan.einkaufszettel.shops.data.sync

import io.github.jan.einkaufszettel.shops.data.local.PendingProductActionDataSource
import io.github.jan.einkaufszettel.shops.data.local.PendingProductActionType
import io.github.jan.einkaufszettel.shops.data.local.ProductDataSource
import io.github.jan.einkaufszettel.shops.data.remote.ProductApi
import io.supabase.auth.Auth
import io.supabase.exceptions.RestException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

interface ProductSyncManager {

    val pendingCount: Flow<Long>

    /** Returns the number of synced actions, or -1 if sync stopped due to a network error. */
    suspend fun syncPendingActions(): Int

}

internal class ProductSyncManagerImpl(
    private val pendingActionDataSource: PendingProductActionDataSource,
    private val productApi: ProductApi,
    private val productDataSource: ProductDataSource,
    private val auth: Auth,
) : ProductSyncManager {

    private val syncMutex = Mutex()

    override val pendingCount: Flow<Long>
        get() = pendingActionDataSource.getPendingCount()

    override suspend fun syncPendingActions(): Int = syncMutex.withLock {
        val actions = pendingActionDataSource.retrieveAll()
        if (actions.isEmpty()) return@withLock 0

        var syncedCount = 0
        for (action in actions) {
            val type = runCatching { PendingProductActionType.valueOf(action.actionType) }.getOrNull()
            if (type == null) {
                pendingActionDataSource.deleteById(action.id)
                continue
            }

            val result = runCatching {
                when (type) {
                    PendingProductActionType.CREATE -> {
                        val content = action.content ?: return@runCatching
                        val creatorId = action.creatorId?.takeIf { it.isNotBlank() }
                            ?: auth.currentUserOrNull()?.id
                            ?: return@runCatching
                        val created = productApi.createProduct(action.shopId, content, creatorId)
                        val resolvedDoneById = if (action.doneSince != null) {
                            action.doneById ?: auth.currentUserOrNull()?.id
                        } else {
                            null
                        }
                        val finalProduct = if (resolvedDoneById != null) {
                            productApi.changeDoneStatus(created.id, resolvedDoneById)
                        } else {
                            created
                        }
                        productDataSource.deleteProductById(action.productId)
                        productDataSource.insertProduct(finalProduct)
                    }
                    PendingProductActionType.TOGGLE_DONE -> {
                        val resolvedDoneById = if (action.doneSince != null) {
                            action.doneById ?: auth.currentUserOrNull()?.id
                        } else {
                            null
                        }
                        val updated = productApi.changeDoneStatus(action.productId, resolvedDoneById)
                        productDataSource.changeDoneStatus(action.productId, updated.doneBy, updated.doneSince)
                    }
                    PendingProductActionType.EDIT -> {
                        val content = action.content ?: return@runCatching
                        val updated = productApi.editContent(action.productId, content)
                        productDataSource.editContent(action.productId, updated.content)
                    }
                    PendingProductActionType.DELETE -> {
                        productApi.deleteProduct(action.productId)
                        productDataSource.deleteProductById(action.productId)
                    }
                }
            }

            result.onSuccess {
                pendingActionDataSource.deleteById(action.id)
                syncedCount++
            }.onFailure { error ->
                error.printStackTrace()
                if (error is RestException) {
                    // Server rejected the action (e.g., item already deleted or RLS error); drop it so it doesn't block the queue
                    pendingActionDataSource.deleteById(action.id)
                } else {
                    // Network error: stop and retry when connectivity returns
                    return@withLock -1
                }
            }
        }
        syncedCount
    }

}
