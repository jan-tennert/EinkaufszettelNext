package io.github.jan.einkaufszettel.root.di

import io.github.jan.einkaufszettel.root.data.local.ConnectivityMonitor
import io.github.jan.einkaufszettel.root.data.local.image.LocalImageReader
import org.koin.android.ext.koin.androidContext
import org.koin.core.scope.Scope

actual fun Scope.createLocalImageReader(): LocalImageReader = LocalImageReader(androidContext())

actual fun Scope.createConnectivityMonitor(): ConnectivityMonitor = ConnectivityMonitor(androidContext())