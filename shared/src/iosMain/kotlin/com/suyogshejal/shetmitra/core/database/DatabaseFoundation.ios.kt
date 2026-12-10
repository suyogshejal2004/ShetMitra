package com.suyogshejal.shetmitra.core.database

import com.suyogshejal.shetmitra.core.common.DispatcherProvider
import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSApplicationSupportDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSURL
import platform.Foundation.NSUserDomainMask

@OptIn(ExperimentalForeignApi::class)
actual fun createPlatformDatabase(dispatchers: DispatcherProvider): AppDatabaseFoundation {
    val config = DatabaseConfig()
    val fileManager = NSFileManager.defaultManager
    val supportUrl = fileManager.URLForDirectory(
        directory = NSApplicationSupportDirectory,
        inDomain = NSUserDomainMask,
        appropriateForURL = null,
        create = true,
        error = null,
    )
    val basePath = supportUrl?.path ?: "/tmp"
    val dbPath = "$basePath/${config.name}"
    return SqliteDatabaseEngine(
        databasePath = dbPath,
        config = config,
        dispatchers = dispatchers,
    )
}
