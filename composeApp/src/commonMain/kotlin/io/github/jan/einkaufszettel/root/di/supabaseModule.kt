package io.github.jan.einkaufszettel.root.di

import io.github.jan.einkaufszettel.BuildConfig
import io.supabase.SupabaseClient
import io.supabase.annotations.SupabaseExperimental
import io.supabase.coil.Coil3Integration
import io.supabase.coil.coil3
import io.supabase.compose.auth.ComposeAuth
import io.supabase.compose.auth.composeAuth
import io.supabase.compose.auth.googleNativeLogin
import io.supabase.createSupabaseClient
import io.supabase.auth.Auth
import io.supabase.auth.FlowType
import io.supabase.auth.auth
import io.supabase.logging.LogLevel
import io.supabase.postgrest.Postgrest
import io.supabase.postgrest.postgrest
import io.supabase.serializer.KotlinXSerializer
import io.supabase.storage.Storage
import io.supabase.storage.storage
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonNamingStrategy
import org.koin.dsl.module

@OptIn(SupabaseExperimental::class, ExperimentalSerializationApi::class)
val supabaseModule = module {
    single<Json> {
        Json {
            ignoreUnknownKeys = true
            namingStrategy = JsonNamingStrategy.SnakeCase
        }
    }
    single<SupabaseClient> {
        createSupabaseClient(BuildConfig.SUPABASE_URL, BuildConfig.SUPABASE_KEY) {
            defaultSerializer = KotlinXSerializer(get())
            defaultLogLevel = LogLevel.DEBUG
            install(Auth) {
                flowType = FlowType.PKCE
                scheme = "https"
                host = "jan-tennert.github.io/EinkaufszettelNext"
            }
            install(Storage)
            install(Postgrest)
            install(ComposeAuth) {
                googleNativeLogin(BuildConfig.GOOGLE_CLIENT_ID)
            }
            install(Coil3Integration)
        }
    }
    single<Auth> {
        get<SupabaseClient>().auth
    }
    single<Storage> {
        get<SupabaseClient>().storage
    }
    single<Postgrest> {
        get<SupabaseClient>().postgrest
    }
    single<ComposeAuth> {
        get<SupabaseClient>().composeAuth
    }
    single {
        get<SupabaseClient>().coil3
    }
}