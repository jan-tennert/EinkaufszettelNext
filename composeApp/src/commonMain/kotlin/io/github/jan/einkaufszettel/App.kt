package io.github.jan.einkaufszettel

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import cafe.adriel.voyager.navigator.Navigator
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.annotation.ExperimentalCoilApi
import coil3.compose.setSingletonImageLoaderFactory
import coil3.network.ktor3.KtorNetworkFetcherFactory
import io.github.jan.einkaufszettel.root.data.local.db.DatabaseProvider
import io.github.jan.einkaufszettel.root.data.local.image.LocalImageFetcher
import io.github.jan.einkaufszettel.root.ui.component.LoadingCircle
import io.github.jan.einkaufszettel.root.ui.screen.RootScreen
import io.github.jan.einkaufszettel.root.ui.theme.AppTheme
import io.github.jan.einkaufszettel.update.ui.CheckForUpdates
import io.supabase.annotations.SupabaseExperimental
import io.supabase.auth.Auth
import io.supabase.coil.Coil3Integration
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

@OptIn(ExperimentalCoilApi::class)
@Composable
internal fun App() = AppTheme {
    val coil = koinInject<Coil3Integration>()
    setSingletonImageLoaderFactory {
        createImageLoader(it, coil)
    }
    Surface(
        modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing),
        color = MaterialTheme.colorScheme.background
    ) {
        val databaseProvider = koinInject<DatabaseProvider>()
        var dbInitialized by remember { mutableStateOf(databaseProvider.isInitialized) }
        val auth = koinInject<Auth>()

        LaunchedEffect(Unit) {
            if (!dbInitialized) {
                launch(Dispatchers.Default) {
                    databaseProvider.initDatabase()
                    dbInitialized = true
                }
            }
            launch(Dispatchers.Default) {
                runCatching {
                    auth.checkForCode()
                }.onFailure {
                    it.printStackTrace()
                }
            }
        }

        if(dbInitialized) {
            Navigator(RootScreen)
        } else {
            LoadingCircle()
        }
    }
    CheckForUpdates()
}

@OptIn(SupabaseExperimental::class)
fun createImageLoader(context: PlatformContext, coilIntegration: Coil3Integration) = ImageLoader.Builder(context).apply {
    components {
        add(KtorNetworkFetcherFactory())
        add(coilIntegration)
        add(LocalImageFetcher.Factory())
    }
}.build()