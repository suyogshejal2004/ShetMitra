package com.suyogshejal.shetmitra.core.media

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jetbrains.skia.Image
import java.io.File

@Composable
actual fun rememberMediaLauncher(onResult: (MediaPickResult) -> Unit): MediaLauncher {
    return remember(onResult) {
        object : MediaLauncher {
            override fun launchCamera() {
                onResult(MediaPickResult.Error("camera_unavailable"))
            }

            override fun launchGallery(allowMultiple: Boolean, maxItems: Int) {
                onResult(MediaPickResult.Error("gallery_unavailable"))
            }
        }
    }
}

actual suspend fun loadImageBitmap(localPath: String): ImageBitmap? = withContext(Dispatchers.IO) {
    runCatching {
        val file = File(localPath)
        if (!file.exists()) return@withContext null
        Image.makeFromEncoded(file.readBytes()).toComposeImageBitmap()
    }.getOrNull()
}
