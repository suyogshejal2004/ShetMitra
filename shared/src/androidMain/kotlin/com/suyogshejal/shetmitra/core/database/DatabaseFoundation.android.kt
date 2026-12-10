package com.suyogshejal.shetmitra.core.database

import android.content.Context
import com.suyogshejal.shetmitra.core.common.DispatcherProvider

fun createAndroidDatabase(
    context: Context,
    dispatchers: DispatcherProvider,
    config: DatabaseConfig = DatabaseConfig(),
): AppDatabaseFoundation {
    val dbFile = context.applicationContext.getDatabasePath(config.name)
    dbFile.parentFile?.mkdirs()
    return SqliteDatabaseEngine(
        databasePath = dbFile.absolutePath,
        config = config,
        dispatchers = dispatchers,
    )
}

actual fun createPlatformDatabase(dispatchers: DispatcherProvider): AppDatabaseFoundation =
    SqliteDatabaseEngine(
        databasePath = ":memory:",
        config = DatabaseConfig(),
        dispatchers = dispatchers,
    )
