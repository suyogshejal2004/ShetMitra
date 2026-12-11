package com.suyogshejal.shetmitra.core.media

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.ImageBitmap

data class PersistedMedia(
    val localPath: String,
    val byteSize: Long,
)

sealed interface MediaPickResult {
    data class Success(val media: List<PersistedMedia>) : MediaPickResult
    data object Cancelled : MediaPickResult
    data class PermissionDenied(val permanentlyDenied: Boolean = false) : MediaPickResult
    data class Error(val reason: String) : MediaPickResult
}

interface MediaLauncher {
    fun launchCamera()
    fun launchGallery(allowMultiple: Boolean = true, maxItems: Int = 5)
}

@Composable
expect fun rememberMediaLauncher(onResult: (MediaPickResult) -> Unit): MediaLauncher

expect suspend fun loadImageBitmap(localPath: String): ImageBitmap?
