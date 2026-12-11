package com.suyogshejal.shetmitra.core.media

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.readBytes
import kotlinx.cinterop.usePinned
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.withContext
import org.jetbrains.skia.EncodedImageFormat
import org.jetbrains.skia.Image
import platform.AVFoundation.AVAuthorizationStatusAuthorized
import platform.AVFoundation.AVAuthorizationStatusDenied
import platform.AVFoundation.AVAuthorizationStatusNotDetermined
import platform.AVFoundation.AVAuthorizationStatusRestricted
import platform.AVFoundation.AVCaptureDevice
import platform.AVFoundation.AVMediaTypeVideo
import platform.AVFoundation.authorizationStatusForMediaType
import platform.AVFoundation.requestAccessForMediaType
import platform.Foundation.NSData
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSSearchPathForDirectoriesInDomains
import platform.Foundation.NSUserDomainMask
import platform.Foundation.dataWithBytes
import platform.Foundation.dataWithContentsOfFile
import platform.Foundation.writeToFile
import platform.UIKit.UIApplication
import platform.UIKit.UIImage
import platform.UIKit.UIImageJPEGRepresentation
import platform.UIKit.UIImagePickerController
import platform.UIKit.UIImagePickerControllerDelegateProtocol
import platform.UIKit.UIImagePickerControllerOriginalImage
import platform.UIKit.UIImagePickerControllerSourceType
import platform.UIKit.UINavigationControllerDelegateProtocol
import platform.darwin.NSObject
import platform.darwin.dispatch_async
import platform.darwin.dispatch_get_main_queue
import platform.posix.memcpy
import kotlin.random.Random

@Composable
actual fun rememberMediaLauncher(onResult: (MediaPickResult) -> Unit): MediaLauncher {
    return remember(onResult) {
        IosMediaLauncher(onResult)
    }
}

private class IosMediaLauncher(
    private val onResult: (MediaPickResult) -> Unit,
) : MediaLauncher {
    private var activeDelegate: NSObject? = null

    override fun launchCamera() {
        if (!UIImagePickerController.isSourceTypeAvailable(
                UIImagePickerControllerSourceType.UIImagePickerControllerSourceTypeCamera,
            )
        ) {
            onResult(MediaPickResult.Error("camera_unavailable"))
            return
        }
        val status = AVCaptureDevice.authorizationStatusForMediaType(AVMediaTypeVideo)
        when (status) {
            AVAuthorizationStatusAuthorized -> presentPicker(
                UIImagePickerControllerSourceType.UIImagePickerControllerSourceTypeCamera,
            )
            AVAuthorizationStatusNotDetermined -> {
                AVCaptureDevice.requestAccessForMediaType(AVMediaTypeVideo) { granted ->
                    dispatch_async(dispatch_get_main_queue()) {
                        if (granted) {
                            presentPicker(UIImagePickerControllerSourceType.UIImagePickerControllerSourceTypeCamera)
                        } else {
                            onResult(MediaPickResult.PermissionDenied(permanentlyDenied = false))
                        }
                    }
                }
            }
            AVAuthorizationStatusDenied, AVAuthorizationStatusRestricted -> {
                onResult(MediaPickResult.PermissionDenied(permanentlyDenied = true))
            }
            else -> onResult(MediaPickResult.PermissionDenied(permanentlyDenied = false))
        }
    }

    override fun launchGallery(allowMultiple: Boolean, maxItems: Int) {
        presentPicker(UIImagePickerControllerSourceType.UIImagePickerControllerSourceTypePhotoLibrary)
    }

    private fun presentPicker(sourceType: UIImagePickerControllerSourceType) {
        val rootVc = UIApplication.sharedApplication.keyWindow?.rootViewController
        if (rootVc == null) {
            onResult(MediaPickResult.Error("no_root_view_controller"))
            return
        }
        val picker = UIImagePickerController().apply {
            this.sourceType = sourceType
            allowsEditing = false
        }
        val delegate = object : NSObject(), UIImagePickerControllerDelegateProtocol, UINavigationControllerDelegateProtocol {
            override fun imagePickerController(
                picker: UIImagePickerController,
                didFinishPickingMediaWithInfo: Map<Any?, *>,
            ) {
                picker.dismissViewControllerAnimated(true, completion = null)
                activeDelegate = null
                val image = didFinishPickingMediaWithInfo[UIImagePickerControllerOriginalImage] as? UIImage
                if (image == null) {
                    onResult(MediaPickResult.Error("no_image_selected"))
                    return
                }
                val persisted = saveIosImage(image)
                if (persisted != null) {
                    onResult(MediaPickResult.Success(listOf(persisted)))
                } else {
                    onResult(MediaPickResult.Error("failed_to_save_ios_image"))
                }
            }

            override fun imagePickerControllerDidCancel(picker: UIImagePickerController) {
                picker.dismissViewControllerAnimated(true, completion = null)
                activeDelegate = null
                onResult(MediaPickResult.Cancelled)
            }
        }
        activeDelegate = delegate
        picker.delegate = delegate
        rootVc.presentViewController(picker, animated = true, completion = null)
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun saveIosImage(image: UIImage): PersistedMedia? {
        val jpegData = UIImageJPEGRepresentation(image, 0.88) ?: return null
        val docs = NSSearchPathForDirectoriesInDomains(NSDocumentDirectory, NSUserDomainMask, true)
            .firstOrNull() as? String ?: return null
        val dir = "$docs/crop_media"
        NSFileManager.defaultManager.createDirectoryAtPath(dir, withIntermediateDirectories = true, attributes = null, error = null)

        val jpegBytes = jpegData.bytes?.readBytes(jpegData.length.toInt())
        val webpData = jpegBytes?.let { bytes ->
            runCatching {
                Image.makeFromEncoded(bytes).encodeToData(EncodedImageFormat.WEBP, 76)
            }.getOrNull()
        }
        if (webpData != null) {
            val webpBytes = webpData.bytes
            val path = "$dir/crop_${Random.nextInt(100_000, 999_999)}.webp"
            val nsData = webpBytes.usePinned { pinned ->
                NSData.dataWithBytes(pinned.addressOf(0), webpBytes.size.toULong())
            }
            if (nsData.writeToFile(path, atomically = true)) {
                return PersistedMedia(localPath = path, byteSize = webpBytes.size.toLong())
            }
        }

        val fallbackData = UIImageJPEGRepresentation(image, 0.68) ?: return null
        val path = "$dir/crop_${Random.nextInt(100_000, 999_999)}.jpg"
        val ok = fallbackData.writeToFile(path, atomically = true)
        return if (ok) PersistedMedia(localPath = path, byteSize = fallbackData.length.toLong()) else null
    }
}

@OptIn(ExperimentalForeignApi::class)
actual suspend fun loadImageBitmap(localPath: String): ImageBitmap? = withContext(Dispatchers.IO) {
    runCatching {
        val data = NSData.dataWithContentsOfFile(localPath) ?: return@withContext null
        val length = data.length.toInt()
        if (length <= 0) return@withContext null
        val bytes = ByteArray(length)
        bytes.usePinned { pinned ->
            memcpy(pinned.addressOf(0), data.bytes, data.length)
        }
        Image.makeFromEncoded(bytes).toComposeImageBitmap()
    }.getOrNull()
}
