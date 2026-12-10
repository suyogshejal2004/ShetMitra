package com.suyogshejal.shetmitra.core.database

import com.suyogshejal.shetmitra.core.common.DispatcherProvider
import java.io.File

actual fun createPlatformDatabase(dispatchers: DispatcherProvider): AppDatabaseFoundation {
    val config = DatabaseConfig()
    val dir = File(System.getProperty("user.home"), ".shetmitra").apply { mkdirs() }
    val dbFile = File(dir, config.name)
    return SqliteDatabaseEngine(
        databasePath = dbFile.absolutePath,
        config = config,
        dispatchers = dispatchers,
    )
}
