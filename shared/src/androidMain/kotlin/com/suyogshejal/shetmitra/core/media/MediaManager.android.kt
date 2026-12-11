package com.suyogshejal.shetmitra.core.media

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlin.random.Random

@Composable
actual fun rememberMediaLauncher(onResult: (MediaPickResult) -> Unit): MediaLauncher {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var pendingCameraFile by remember { mutableStateOf<File?>(null) }

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture(),
    ) { success ->
        val file = pendingCameraFile
        pendingCameraFile = null
        if (!success || file == null || !file.exists() || file.length() == 0L) {
            file?.delete()
            onResult(MediaPickResult.Cancelled)
            return@rememberLauncherForActivityResult
        }
        scope.launch {
            val persisted = persistFileCompressed(context, file)
            file.delete()
            if (persisted != null) {
                onResult(MediaPickResult.Success(listOf(persisted)))
            } else {
                onResult(MediaPickResult.Error("failed_to_save_camera_photo"))
            }
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            val tmpFile = createTempCameraFile(context)
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                tmpFile,
            )
            pendingCameraFile = tmpFile
            takePictureLauncher.launch(uri)
        } else {
            onResult(MediaPickResult.PermissionDenied(permanentlyDenied = false))
        }
    }

    val multiGalleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 5),
    ) { uris ->
        if (uris.isEmpty()) {
            onResult(MediaPickResult.Cancelled)
            return@rememberLauncherForActivityResult
        }
        scope.launch {
            val saved = uris.mapNotNull { uri -> persistUriCompressed(context, uri) }
            if (saved.isNotEmpty()) {
                onResult(MediaPickResult.Success(saved))
            } else {
                onResult(MediaPickResult.Error("failed_to_import_media"))
            }
        }
    }

    val singleGalleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri == null) {
            onResult(MediaPickResult.Cancelled)
            return@rememberLauncherForActivityResult
        }
        scope.launch {
            val saved = persistUriCompressed(context, uri)
            if (saved != null) {
                onResult(MediaPickResult.Success(listOf(saved)))
            } else {
                onResult(MediaPickResult.Error("failed_to_import_media"))
            }
        }
    }

    return remember(context) {
        object : MediaLauncher {
            override fun launchCamera() {
                val hasCamera = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.CAMERA,
                ) == PackageManager.PERMISSION_GRANTED
                if (hasCamera) {
                    val tmpFile = createTempCameraFile(context)
                    val uri = FileProvider.getUriForFile(
                        context,
                        "${context.packageName}.fileprovider",
                        tmpFile,
                    )
                    pendingCameraFile = tmpFile
                    takePictureLauncher.launch(uri)
                } else {
                    cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                }
            }

            override fun launchGallery(allowMultiple: Boolean) {
                val request = PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                if (allowMultiple) {
                    multiGalleryLauncher.launch(request)
                } else {
                    singleGalleryLauncher.launch(request)
                }
            }
        }
    }
}

actual suspend fun loadImageBitmap(localPath: String): ImageBitmap? = withContext(Dispatchers.IO) {
    runCatching {
        val file = File(localPath)
        if (!file.exists() || !file.isFile) return@withContext null
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(localPath, bounds)
        val maxSide = maxOf(bounds.outWidth, bounds.outHeight)
        var sampleSize = 1
        while (maxSide / sampleSize > 1600) {
            sampleSize *= 2
        }
        val opts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        BitmapFactory.decodeFile(localPath, opts)?.asImageBitmap()
    }.getOrNull()
}

private fun createTempCameraFile(context: Context): File {
    val dir = File(context.cacheDir, "camera_tmp").apply { mkdirs() }
    return File(dir, "cam_${System.currentTimeMillis()}_${Random.nextInt(1000, 9999)}.jpg")
}

private suspend fun persistUriCompressed(context: Context, uri: Uri): PersistedMedia? =
    withContext(Dispatchers.IO) {
        runCatching {
            val input = context.contentResolver.openInputStream(uri) ?: return@withContext null
            val decoded = input.use { BitmapFactory.decodeStream(it) } ?: return@withContext null
            saveScaledBitmap(context, decoded)
        }.getOrNull()
    }

private suspend fun persistFileCompressed(context: Context, file: File): PersistedMedia? =
    withContext(Dispatchers.IO) {
        runCatching {
            val decoded = BitmapFactory.decodeFile(file.absolutePath) ?: return@withContext null
            saveScaledBitmap(context, decoded)
        }.getOrNull()
    }

private fun saveScaledBitmap(context: Context, bitmap: Bitmap): PersistedMedia {
    val maxDim = 1600
    val w = bitmap.width
    val h = bitmap.height
    val scaled = if (maxOf(w, h) > maxDim) {
        val scale = maxDim.toFloat() / maxOf(w, h).toFloat()
        Bitmap.createScaledBitmap(
            bitmap,
            (w * scale).toInt().coerceAtLeast(1),
            (h * scale).toInt().coerceAtLeast(1),
            true,
        )
    } else {
        bitmap
    }
    val dir = File(context.filesDir, "crop_media").apply { mkdirs() }
    val outFile = File(dir, "crop_${System.currentTimeMillis()}_${Random.nextInt(1000, 9999)}.jpg")
    FileOutputStream(outFile).use { fos ->
        scaled.compress(Bitmap.CompressFormat.JPEG, 82, fos)
    }
    if (scaled !== bitmap) scaled.recycle()
    bitmap.recycle()
    return PersistedMedia(localPath = outFile.absolutePath, byteSize = outFile.length())
}
