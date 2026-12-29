package io.github.jan.einkaufszettel.auth.ui

import androidx.compose.runtime.Composable
import io.supabase.annotations.SupabaseInternal
import io.supabase.compose.auth.ComposeAuth
import io.supabase.compose.auth.composable.NativeSignInResult
import io.supabase.compose.auth.defaultLoginBehavior
import io.supabase.auth.auth
import io.supabase.auth.providers.Google
import kotlinx.browser.document

@OptIn(SupabaseInternal::class)
@Composable
internal actual fun loginWithGoogle(
    composeAuth: ComposeAuth,
    onResult: (NativeSignInResult) -> Unit
) = composeAuth.defaultLoginBehavior {
    runCatching {
        composeAuth.supabaseClient.auth.signInWith(Google, redirectUrl = document.location?.href)
    }.onFailure {
        onResult(NativeSignInResult.Error(it.message ?: "Unknown error", it as? Exception))
    }
}