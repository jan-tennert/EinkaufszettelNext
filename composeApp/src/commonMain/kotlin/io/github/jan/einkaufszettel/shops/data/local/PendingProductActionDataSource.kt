package io.github.jan.einkaufszettel.shops.data.local

import app.cash.sqldelight.async.coroutines.awaitAsList
import app.cash.sqldelight.async.coroutines.awaitAsOneOrNull
import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToOne
import einkaufszettel.PendingProductActionTable
import io.github.jan.einkaufszettel.root.data.local.db.DatabaseProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlin.time.Clock
import kotlin.time.Instant

enum class PendingProductActionType {
    CREATE,
    TOGGLE_DONE,
    EDIT,
    DELETE
}

interface PendingProductActionDataSource {

    fun getPendingCount(): Flow<Long>

    suspend fun retrieveAll(): List<PendingProductActionTable>

    suspend fun enqueueCreate(
        tempProductId: Long,
        shopId: Long,
        content: String,
        creatorId: String
    )

    suspend fun enqueueToggleDone(
        productId: Long,
        shopId: Long,
        doneById: String?,
        doneSince: Instant?
    )

    suspend fun enqueueEdit(
        productId: Long,
        shopId: Long,
        content: String
    )

    suspend fun enqueueDelete(
        productId: Long,
        shopId: Long
    )

    suspend fun deleteById(id: Long)

    suspend fun deleteForProduct(productId: Long)

    suspend fun deleteForProductAndType(productId: Long, type: PendingProductActionType)

    suspend fun clear()

}

internal class PendingProductActionDataSourceImpl(
    private val databaseProvider: DatabaseProvider
) : PendingProductActionDataSource {

    private val queries get() = databaseProvider.getDatabase().pendingProductActionTableQueries

    override fun getPendingCount(): Flow<Long> =
        queries.getPendingCount().asFlow().mapToOne(Dispatchers.Default)

    override suspend fun retrieveAll(): List<PendingProductActionTable> =
        queries.getAllPendingActions().awaitAsList()

    override suspend fun enqueueCreate(
        tempProductId: Long,
        shopId: Long,
        content: String,
        creatorId: String
    ) {
        queries.insertPendingAction(
            productId = tempProductId,
            shopId = shopId,
            actionType = PendingProductActionType.CREATE.name,
            content = content,
            doneById = null,
            doneSince = null,
            creatorId = creatorId,
            createdAt = Clock.System.now()
        )
    }

    override suspend fun enqueueToggleDone(
        productId: Long,
        shopId: Long,
        doneById: String?,
        doneSince: Instant?
    ) {
        val pendingCreate = queries.getPendingCreateForProduct(productId).awaitAsOneOrNull()
        if (pendingCreate != null) {
            queries.updatePendingCreateDoneStatus(doneById, doneSince, pendingCreate.id)
            return
        }
        queries.deletePendingActionsForProductAndType(productId, PendingProductActionType.TOGGLE_DONE.name)
        queries.insertPendingAction(
            productId = productId,
            shopId = shopId,
            actionType = PendingProductActionType.TOGGLE_DONE.name,
            content = null,
            doneById = doneById,
            doneSince = doneSince,
            creatorId = null,
            createdAt = Clock.System.now()
        )
    }

    override suspend fun enqueueEdit(
        productId: Long,
        shopId: Long,
        content: String
    ) {
        val pendingCreate = queries.getPendingCreateForProduct(productId).awaitAsOneOrNull()
        if (pendingCreate != null) {
            queries.updatePendingCreateContent(content, pendingCreate.id)
            return
        }
        queries.deletePendingActionsForProductAndType(productId, PendingProductActionType.EDIT.name)
        queries.insertPendingAction(
            productId = productId,
            shopId = shopId,
            actionType = PendingProductActionType.EDIT.name,
            content = content,
            doneById = null,
            doneSince = null,
            creatorId = null,
            createdAt = Clock.System.now()
        )
    }

    override suspend fun enqueueDelete(
        productId: Long,
        shopId: Long
    ) {
        val pendingCreate = queries.getPendingCreateForProduct(productId).awaitAsOneOrNull()
        queries.deletePendingActionsForProduct(productId)
        if (pendingCreate != null) {
            // Product only existed locally and was never synced to server
            return
        }
        queries.insertPendingAction(
            productId = productId,
            shopId = shopId,
            actionType = PendingProductActionType.DELETE.name,
            content = null,
            doneById = null,
            doneSince = null,
            creatorId = null,
            createdAt = Clock.System.now()
        )
    }

    override suspend fun deleteById(id: Long) {
        queries.deletePendingActionById(id)
    }

    override suspend fun deleteForProduct(productId: Long) {
        queries.deletePendingActionsForProduct(productId)
    }

    override suspend fun deleteForProductAndType(productId: Long, type: PendingProductActionType) {
        queries.deletePendingActionsForProductAndType(productId, type.name)
    }

    override suspend fun clear() {
        queries.clearPendingActions()
    }

}
