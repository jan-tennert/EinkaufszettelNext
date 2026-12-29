package io.github.jan.einkaufszettel.update.ui

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import io.github.jan.einkaufszettel.Res

@Composable
fun UpdateDownloadSuccessDialog(
    onDismiss: () -> Unit = {}
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(Res.string.app_update) },
        text = { Text(Res.string.update_downloaded) },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Ok")
            }
        },
        dismissButton = { }
    )
}