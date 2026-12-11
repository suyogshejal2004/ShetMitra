package com.suyogshejal.shetmitra.core.media

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.ImageBitmap

@Composable
actual fun rememberMediaLauncher(onResult: (MediaPickResult) -> Unit): MediaLauncher {
    return remember(onResult) {
        object : MediaLauncher {
            override fun launchCamera() = onResult(MediaPickResult.Error("camera_unavailable"))
            override fun launchGallery(allowMultiple: Boolean, maxItems: Int) = onResult(MediaPickResult.Error("gallery_unavailable"))
        }
    }
}

actual suspend fun loadImageBitmap(localPath: String): ImageBitmap? = null
