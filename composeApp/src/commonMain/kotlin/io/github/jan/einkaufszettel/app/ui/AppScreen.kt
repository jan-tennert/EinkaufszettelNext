package io.github.jan.einkaufszettel.app.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import cafe.adriel.voyager.core.lifecycle.LifecycleEffect
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.tab.CurrentTab
import cafe.adriel.voyager.navigator.tab.TabNavigator
import io.github.jan.einkaufszettel.PlatformNetworkContext
import io.github.jan.einkaufszettel.app.ui.navigation.AppNavigationBar
import io.github.jan.einkaufszettel.app.ui.navigation.AppNavigationRail
import io.github.jan.einkaufszettel.app.ui.navigation.AppNavigationTopBar
import io.github.jan.einkaufszettel.calculateAppWindowSizeClass
import io.github.jan.einkaufszettel.getScreenModel
import io.github.jan.einkaufszettel.home.ui.HomeTab
import io.github.jan.einkaufszettel.root.data.local.ConnectivityMonitor
import io.github.jan.einkaufszettel.shops.data.sync.ProductSyncManager
import io.supabase.CurrentPlatformTarget
import io.supabase.PlatformTarget
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.withContext
import org.koin.compose.koinInject

object AppScreen: Screen {

    @Composable
    override fun Content() {
        val screenModel = getScreenModel<AppScreenModel>()
        val connectivityMonitor = koinInject<ConnectivityMonitor>()
        val productSyncManager = koinInject<ProductSyncManager>()
        val windowSizeClass = calculateAppWindowSizeClass()
       // val screenState by screenModel.state.collectAsStateWithLifecycle()

        LaunchedEffect(Unit) {
            connectivityMonitor.isOnline
                .filter { it }
                .collect {
                    val syncedCount = withContext(PlatformNetworkContext) {
                        productSyncManager.syncPendingActions()
                    }
                    if (syncedCount > 0) {
                        screenModel.refresh(silent = true, type = AppScreenModel.RefreshType.PRODUCTS)
                    }
                }
        }

        LifecycleEffect(
            onStarted = {
                screenModel.refresh(silent = true)
            }
        )

        TabNavigator(HomeTab) { navigator ->
            Scaffold(
                topBar = {
                    AppNavigationTopBar()
                },
                bottomBar = {
                    if(windowSizeClass.widthSizeClass == WindowWidthSizeClass.Compact) {
                        AppNavigationBar()
                    }
                }
            ) {
                Row(Modifier.fillMaxSize().padding(it)) {
                    if(windowSizeClass.widthSizeClass != WindowWidthSizeClass.Compact && CurrentPlatformTarget == PlatformTarget.ANDROID) {
                        AppNavigationRail()
                    }
                    Box {
                        CurrentTab()
                    }
                }
            }
        }
    }

}