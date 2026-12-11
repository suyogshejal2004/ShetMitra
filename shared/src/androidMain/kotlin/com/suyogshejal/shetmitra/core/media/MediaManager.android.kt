package com.suyogshejal.shetmitra.core.media

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import androidx.core.app.ActivityCompat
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
            runCatching {
                val tmpFile = createTempCameraFile(context)
                val uri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    tmpFile,
                )
                pendingCameraFile = tmpFile
                takePictureLauncher.launch(uri)
            }.onFailure {
                pendingCameraFile?.delete()
                pendingCameraFile = null
                onResult(MediaPickResult.Error("camera_unavailable"))
            }
        } else {
            val activity = context.findActivity()
            val permanentlyDenied = activity != null &&
                !ActivityCompat.shouldShowRequestPermissionRationale(activity, Manifest.permission.CAMERA)
            onResult(MediaPickResult.PermissionDenied(permanentlyDenied = permanentlyDenied))
        }
    }

    val handleMultiResult: (List<Uri>) -> Unit = { uris ->
        if (uris.isEmpty()) {
            onResult(MediaPickResult.Cancelled)
        } else {
            scope.launch {
                val saved = uris.mapNotNull { uri -> persistUriCompressed(context, uri) }
                if (saved.isNotEmpty()) {
                    onResult(MediaPickResult.Success(saved))
                } else {
                    onResult(MediaPickResult.Error("failed_to_import_media"))
                }
            }
        }
    }

    val multi2GalleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 2),
        onResult = handleMultiResult,
    )
    val multi3GalleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 3),
        onResult = handleMultiResult,
    )
    val multi5GalleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 5),
        onResult = handleMultiResult,
    )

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
                    runCatching {
                        val tmpFile = createTempCameraFile(context)
                        val uri = FileProvider.getUriForFile(
                            context,
                            "${context.packageName}.fileprovider",
                            tmpFile,
                        )
                        pendingCameraFile = tmpFile
                        takePictureLauncher.launch(uri)
                    }.onFailure {
                        pendingCameraFile?.delete()
                        pendingCameraFile = null
                        onResult(MediaPickResult.Error("camera_unavailable"))
                    }
                } else {
                    runCatching {
                        cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                    }.onFailure {
                        onResult(MediaPickResult.Error("camera_permission_unavailable"))
                    }
                }
            }

            override fun launchGallery(allowMultiple: Boolean, maxItems: Int) {
                val request = PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                runCatching {
                    when {
                        !allowMultiple || maxItems <= 1 -> singleGalleryLauncher.launch(request)
                        maxItems == 2 -> multi2GalleryLauncher.launch(request)
                        maxItems == 3 -> multi3GalleryLauncher.launch(request)
                        else -> multi5GalleryLauncher.launch(request)
                    }
                }.onFailure {
                    onResult(MediaPickResult.Error("gallery_unavailable"))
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

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

private fun createTempCameraFile(context: Context): File {
    val dir = File(context.cacheDir, "camera_tmp").apply { mkdirs() }
    return File(dir, "cam_${System.currentTimeMillis()}_${Random.nextInt(1000, 9999)}.jpg")
}

private suspend fun persistUriCompressed(context: Context, uri: Uri): PersistedMedia? =
    withContext(Dispatchers.IO) {
        runCatching {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, bounds)
            }
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return@withContext null
            val opts = BitmapFactory.Options().apply {
                inSampleSize = calculateInSampleSize(bounds.outWidth, bounds.outHeight, MAX_COMPRESSED_DIM)
            }
            val decoded = context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, opts)
            } ?: return@withContext null
            saveScaledBitmap(context, decoded)
        }.getOrNull()
    }

private suspend fun persistFileCompressed(context: Context, file: File): PersistedMedia? =
    withContext(Dispatchers.IO) {
        runCatching {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(file.absolutePath, bounds)
            val opts = BitmapFactory.Options().apply {
                inSampleSize = calculateInSampleSize(bounds.outWidth, bounds.outHeight, MAX_COMPRESSED_DIM)
            }
            val decoded = BitmapFactory.decodeFile(file.absolutePath, opts) ?: return@withContext null
            saveScaledBitmap(context, decoded)
        }.getOrNull()
    }

private const val MAX_COMPRESSED_DIM = 1280
private const val TARGET_MAX_BYTES = 160 * 1024L

private fun webpCompressFormat(): Bitmap.CompressFormat =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        Bitmap.CompressFormat.WEBP_LOSSY
    } else {
        @Suppress("DEPRECATION")
        Bitmap.CompressFormat.WEBP
    }

private fun calculateInSampleSize(width: Int, height: Int, maxDim: Int): Int {
    var sampleSize = 1
    val largest = maxOf(width, height)
    while (largest / (sampleSize * 2) >= maxDim) {
        sampleSize *= 2
    }
    return sampleSize
}

private fun saveScaledBitmap(context: Context, bitmap: Bitmap): PersistedMedia {
    val w = bitmap.width
    val h = bitmap.height
    val scaled = if (maxOf(w, h) > MAX_COMPRESSED_DIM) {
        val scale = MAX_COMPRESSED_DIM.toFloat() / maxOf(w, h).toFloat()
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
    val outFile = File(dir, "crop_${System.currentTimeMillis()}_${Random.nextInt(1000, 9999)}.webp")
    val format = webpCompressFormat()
    FileOutputStream(outFile).use { fos ->
        scaled.compress(format, 76, fos)
    }
    if (outFile.length() > TARGET_MAX_BYTES) {
        FileOutputStream(outFile).use { fos ->
            scaled.compress(format, 60, fos)
        }
    }
    if (scaled !== bitmap) scaled.recycle()
    bitmap.recycle()
    return PersistedMedia(localPath = outFile.absolutePath, byteSize = outFile.length())
}
