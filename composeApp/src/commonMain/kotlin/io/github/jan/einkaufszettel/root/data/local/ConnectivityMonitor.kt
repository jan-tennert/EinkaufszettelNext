package io.github.jan.einkaufszettel.root.data.local

import kotlinx.coroutines.flow.Flow

expect class ConnectivityMonitor {

    val isOnline: Flow<Boolean>

}
