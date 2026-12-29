package io.github.jan.einkaufszettel.app.ui.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.navigator.tab.LocalTabNavigator
import cafe.adriel.voyager.navigator.tab.Tab
import io.github.jan.einkaufszettel.app.ui.Tabs
import io.github.jan.einkaufszettel.shops.data.sync.ProductSyncManager
import io.supabase.CurrentPlatformTarget
import io.supabase.PlatformTarget
import org.koin.compose.koinInject

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AppNavigationTopBar() {
    val tabNavigator = LocalTabNavigator.current
    val productSyncManager = koinInject<ProductSyncManager>()
    val pendingCount by productSyncManager.pendingCount.collectAsState(0L)
    if(CurrentPlatformTarget == PlatformTarget.JS) {
        AppNavigationTabBar(pendingCount = pendingCount)
    } else {
        AppTopBar(
            title = tabNavigator.current.options.title,
            pendingCount = pendingCount
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AppTopBar(title: String, pendingCount: Long) {
    CenterAlignedTopAppBar(
        title = { Text(title) },
        actions = {
            if (pendingCount > 0) {
                PendingSyncIndicator(pendingCount)
            }
        }
    )
}

@Composable
private fun AppNavigationTabBar(pendingCount: Long) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Tabs.ALL.forEach {
                TabBarItem(it)
            }
            if (pendingCount > 0) {
                PendingSyncIndicator(pendingCount)
            }
        }
        Divider(Modifier.fillMaxWidth().padding(vertical = 4.dp))
    }
}

@Composable
private fun PendingSyncIndicator(pendingCount: Long) {
    Row(
        modifier = Modifier.padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Filled.CloudOff,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.secondary
        )
        Spacer(Modifier.width(4.dp))
        Text(
            text = pendingCount.toString(),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.secondary
        )
    }
}

@Composable
private fun TabBarItem(tab: Tab) {
    val tabNavigator = LocalTabNavigator.current
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(60))
            .selectable(
                tabNavigator.current == tab,
                onClick = { tabNavigator.current = tab },
            )
            .padding(8.dp)
    ) {
        Icon(painter = tab.options.icon!!, tab.options.title, tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.width(4.dp))
        Text(tab.options.title, color = MaterialTheme.colorScheme.primary)
    }
}