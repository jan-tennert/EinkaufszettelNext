package io.github.jan.einkaufszettel.app.ui.pullrefresh

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import cafe.adriel.voyager.core.annotation.ExperimentalVoyagerApi
import cafe.adriel.voyager.navigator.Navigator
import io.github.jan.einkaufszettel.Res
import io.github.jan.einkaufszettel.app.ui.AppScreenModel
import io.github.jan.einkaufszettel.collectAsStateWithLifecycle
import io.github.jan.einkaufszettel.getNavigatorScreenModel
import io.github.jan.einkaufszettel.root.ui.dialog.ErrorDialog
import io.supabase.CurrentPlatformTarget
import io.supabase.PlatformTarget

@OptIn(ExperimentalVoyagerApi::class, ExperimentalMaterial3Api::class)
@Composable
fun RefreshScope(
    navigator: Navigator,
    type: AppScreenModel.RefreshType,
    content: @Composable BoxScope.() -> Unit
) {
    if(CurrentPlatformTarget != PlatformTarget.ANDROID) {
        Box(Modifier.fillMaxSize(), content = content)
        return;
    }
    val appScreenModel = navigator.getNavigatorScreenModel<AppScreenModel>()
    val appScreenModelState by appScreenModel.state.collectAsStateWithLifecycle()
    var isRefreshing by remember { mutableStateOf(false) }

    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = {
            isRefreshing = true
            appScreenModel.refresh(false, type) {
                isRefreshing = false
            }
        },
        modifier = Modifier.fillMaxSize(),
        content = content
    )

    when(appScreenModelState) {
        is AppScreenModel.State.Error -> {
            ErrorDialog((appScreenModelState as AppScreenModel.State.Error).message, onDismiss = appScreenModel::resetState)
        }
        AppScreenModel.State.NetworkError -> {
            ErrorDialog(Res.string.network_error, onDismiss = appScreenModel::resetState)
        }
        else -> {}
    }
}