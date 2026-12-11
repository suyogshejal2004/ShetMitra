package com.suyogshejal.shetmitra.core.di

import com.suyogshejal.shetmitra.core.auth.AuthGateway
import com.suyogshejal.shetmitra.core.auth.AuthRepository
import com.suyogshejal.shetmitra.core.auth.createPlatformAuthGateway
import com.suyogshejal.shetmitra.core.common.DispatcherProvider
import com.suyogshejal.shetmitra.core.common.createDispatcherProvider
import com.suyogshejal.shetmitra.core.database.AppDatabaseFoundation
import com.suyogshejal.shetmitra.core.database.createPlatformDatabase
import com.suyogshejal.shetmitra.core.design.theme.ThemeManager
import com.suyogshejal.shetmitra.core.design.theme.createPlatformThemeManager
import com.suyogshejal.shetmitra.core.firebase.FirebaseAuthGateway
import com.suyogshejal.shetmitra.core.firebase.NoOpFirebaseAuthGateway
import com.suyogshejal.shetmitra.core.firebase.NoOpRemoteDocumentGateway
import com.suyogshejal.shetmitra.core.firebase.RemoteDocumentGateway
import com.suyogshejal.shetmitra.core.network.NetworkMonitor
import com.suyogshejal.shetmitra.core.network.createPlatformNetworkMonitor
import com.suyogshejal.shetmitra.features.farm.data.FarmRepository
import com.suyogshejal.shetmitra.localization.LanguageManager
import com.suyogshejal.shetmitra.localization.createPlatformLanguageManager

/**
 * Lightweight, zero-dependency DI container for ShetkariMitra's shared core services.
 */
class AppContainer(
    val dispatchers: DispatcherProvider,
    val languageManager: LanguageManager,
    val themeManager: ThemeManager,
    val networkMonitor: NetworkMonitor,
    val database: AppDatabaseFoundation,
    val authGateway: AuthGateway = createPlatformAuthGateway(),
    val legacyFirebaseAuthGateway: FirebaseAuthGateway = NoOpFirebaseAuthGateway(),
    val remoteDocumentGateway: RemoteDocumentGateway = NoOpRemoteDocumentGateway(),
) {
    val authRepository: AuthRepository by lazy {
        AuthRepository(
            gateway = authGateway,
            database = database,
        )
    }

    val farmRepository: FarmRepository by lazy {
        FarmRepository(database = database)
    }

    companion object {
        fun createDefault(): AppContainer {
            val dispatchers = createDispatcherProvider()
            return AppContainer(
                dispatchers = dispatchers,
                languageManager = createPlatformLanguageManager(),
                themeManager = createPlatformThemeManager(),
                networkMonitor = createPlatformNetworkMonitor(),
                database = createPlatformDatabase(dispatchers),
                authGateway = createPlatformAuthGateway(),
            )
        }
    }
}
