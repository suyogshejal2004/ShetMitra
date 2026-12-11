package com.suyogshejal.shetmitra.core.database

import com.suyogshejal.shetmitra.core.common.DispatcherProvider

actual fun createPlatformDatabase(dispatchers: DispatcherProvider): AppDatabaseFoundation =
    object : AppDatabaseFoundation {
        override val config: DatabaseConfig = DatabaseConfig()
        override val transactionRunner: TransactionRunner = MutexTransactionRunner()
        override val metadataStore: AppMetadataStore = InMemoryAppMetadataStore()
        override val pendingOperationStore: PendingOperationStore = InMemoryPendingOperationStore()
        override val farmStore: FarmStore = InMemoryFarmStore()
    }
