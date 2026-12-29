package io.github.jan.einkaufszettel.root.data.local.image

import android.content.Context
import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.extension
import io.github.vinceglb.filekit.readBytes

actual class LocalImageReader(private val context: Context) {
    actual suspend fun platformFileToLocalImage(file: PlatformFile): LocalImageData {
        return LocalImageData(
            data = file.readBytes(),
            extension = file.extension
        )
    }

}