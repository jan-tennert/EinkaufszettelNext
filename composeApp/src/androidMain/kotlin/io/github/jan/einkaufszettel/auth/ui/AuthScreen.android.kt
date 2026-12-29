package io.github.jan.einkaufszettel.auth.ui

import androidx.compose.runtime.Composable
import io.supabase.compose.auth.ComposeAuth
import io.supabase.compose.auth.composable.NativeSignInResult
import io.supabase.compose.auth.composable.rememberSignInWithGoogle

@Composable
internal actual fun loginWithGoogle(
    composeAuth: ComposeAuth,
    onResult: (NativeSignInResult) -> Unit
) = composeAuth.rememberSignInWithGoogle(onResult)