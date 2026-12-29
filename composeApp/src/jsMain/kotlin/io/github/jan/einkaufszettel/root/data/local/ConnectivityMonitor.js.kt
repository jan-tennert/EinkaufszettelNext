package io.github.jan.einkaufszettel.root.data.local

import kotlinx.browser.window
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import org.w3c.dom.events.Event

actual class ConnectivityMonitor {

    actual val isOnline: Flow<Boolean> = callbackFlow {
        trySend(window.navigator.onLine)

        val onOnline: (Event) -> Unit = { trySend(true) }
        val onOffline: (Event) -> Unit = { trySend(false) }

        window.addEventListener("online", onOnline)
        window.addEventListener("offline", onOffline)

        awaitClose {
            window.removeEventListener("online", onOnline)
            window.removeEventListener("offline", onOffline)
        }
    }.distinctUntilChanged()

}
