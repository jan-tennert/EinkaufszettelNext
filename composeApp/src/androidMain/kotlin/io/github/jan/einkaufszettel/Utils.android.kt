package io.github.jan.einkaufszettel

import androidx.activity.compose.LocalActivity
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.supabase.auth.Auth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.StateFlow
import kotlin.coroutines.CoroutineContext

@OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
@Composable
actual fun calculateAppWindowSizeClass(): WindowSizeClass = calculateWindowSizeClass(LocalActivity.current!!)

@Composable
actual fun <T> StateFlow<T>.collectAsStateWithLifecycle(): State<T> = collectAsStateWithLifecycle()
actual suspend fun Auth.checkForCode() {
}

actual val PlatformNetworkContext: CoroutineContext = Dispatchers.IO