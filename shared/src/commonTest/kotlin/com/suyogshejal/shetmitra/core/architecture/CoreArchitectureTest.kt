package com.suyogshejal.shetmitra.core.architecture

import com.suyogshejal.shetmitra.core.common.AppError
import com.suyogshejal.shetmitra.core.common.AppResult
import com.suyogshejal.shetmitra.core.common.BaseViewModel
import com.suyogshejal.shetmitra.core.common.DispatcherProvider
import com.suyogshejal.shetmitra.core.common.UiState
import com.suyogshejal.shetmitra.core.common.map
import com.suyogshejal.shetmitra.core.data.AppMetadataRepository
import com.suyogshejal.shetmitra.core.database.DatabaseConfig
import com.suyogshejal.shetmitra.core.database.InMemoryAppMetadataStore
import com.suyogshejal.shetmitra.core.database.InMemoryPendingOperationStore
import com.suyogshejal.shetmitra.core.database.MigrationPlanner
import com.suyogshejal.shetmitra.core.database.MutexTransactionRunner
import com.suyogshejal.shetmitra.core.database.SqlSchemaMigration
import com.suyogshejal.shetmitra.core.database.createPlatformDatabase
import com.suyogshejal.shetmitra.core.di.AppContainer
import com.suyogshejal.shetmitra.core.network.NetworkStatus
import com.suyogshejal.shetmitra.core.network.StaticNetworkMonitor
import com.suyogshejal.shetmitra.core.sync.CloudSyncPolicy
import com.suyogshejal.shetmitra.core.sync.PendingOperation
import com.suyogshejal.shetmitra.core.sync.RetryPolicy
import com.suyogshejal.shetmitra.core.sync.SubscriptionTier
import com.suyogshejal.shetmitra.core.sync.SyncEntitlement
import com.suyogshejal.shetmitra.core.sync.SyncOperationType
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

private class TestDispatchers : DispatcherProvider {
    override val main: CoroutineDispatcher = Dispatchers.Unconfined
    override val io: CoroutineDispatcher = Dispatchers.Unconfined
    override val default: CoroutineDispatcher = Dispatchers.Unconfined
}

private class SampleViewModel : BaseViewModel<UiState<String>, String, String>(
    initialState = UiState.Idle,
    dispatchers = TestDispatchers(),
) {
    override fun onEvent(event: String) {
        when (event) {
            "load" -> updateState { UiState.Success("ready") }
            "fail" -> {
                updateState { UiState.Error(AppError.NetworkUnavailable) }
                sendEffect("toast_error")
            }
        }
    }
}

class CoreArchitectureTest {
    @Test
    fun baseViewModelUpdatesStateAndEmitsEffect() = runBlocking {
        val vm = SampleViewModel()
        assertEquals(UiState.Idle, vm.state.value)

        vm.onEvent("load")
        assertEquals(UiState.Success("ready"), vm.state.value)

        vm.onEvent("fail")
        assertEquals(UiState.Error(AppError.NetworkUnavailable), vm.state.value)
        assertEquals("toast_error", vm.effects.first())
    }

    @Test
    fun appResultMapsValuesAndPreservesErrors() {
        val success = AppResult.Success(10).map { it * 2 }
        assertEquals(20, success.getOrNull())

        val error = AppResult.Error(AppError.NotFound).map { 42 }
        assertTrue(error.isError)
    }

    @Test
    fun databaseAndRepositoryPersistAndObserveMetadataWithSyncQueue() = runBlocking {
        val db = createPlatformDatabase(TestDispatchers())
        assertEquals("shetkarimitra.db", db.config.name)
        assertEquals(1, db.config.version)

        val repo = AppMetadataRepository(db)
        repo.saveValue("schema_check", "ok", queueForSync = true, timestampEpochMs = 123L)

        assertEquals("ok", repo.getValue("schema_check").getOrNull())
        assertEquals("ok", repo.observeValue("schema_check").first())
        assertEquals(1, db.pendingOperationStore.countPending().getOrNull())
    }

    @Test
    fun migrationPlannerOrdersStepsAndDetectsMissingPaths() {
        val m12 = SqlSchemaMigration(1, 2, listOf("ALTER TABLE app_metadata ADD COLUMN tag TEXT"))
        val m23 = SqlSchemaMigration(2, 3, listOf("CREATE INDEX idx_meta ON app_metadata(key)"))
        val plan = MigrationPlanner.plan(fromVersion = 1, toVersion = 3, migrations = listOf(m23, m12))

        assertEquals(listOf(1 to 2, 2 to 3), plan.map { it.fromVersion to it.toVersion })
        assertEquals(emptyList(), MigrationPlanner.plan(3, 3, listOf(m12, m23)))

        assertFailsWith<IllegalStateException> {
            MigrationPlanner.plan(fromVersion = 1, toVersion = 3, migrations = listOf(m12))
        }
    }

    @Test
    fun pendingOperationStoreQueuesRetriesAndCompletesInOrder() = runBlocking {
        val store = InMemoryPendingOperationStore()
        val tx = MutexTransactionRunner()

        tx.runInTransaction {
            store.enqueue(
                PendingOperation(
                    id = "op-2",
                    entityType = "dairy",
                    entityId = "milk-2",
                    operationType = SyncOperationType.CREATE,
                    payloadJson = "{}",
                    createdAtEpochMs = 200L,
                )
            )
            store.enqueue(
                PendingOperation(
                    id = "op-1",
                    entityType = "dairy",
                    entityId = "milk-1",
                    operationType = SyncOperationType.UPDATE,
                    payloadJson = "{}",
                    createdAtEpochMs = 100L,
                )
            )
        }

        assertEquals(2, store.observePendingCount().first())
        val pending = store.getPending().getOrNull().orEmpty()
        assertEquals(listOf("op-1", "op-2"), pending.map { it.id })

        store.recordFailure("op-1", "timeout")
        val afterFail = store.getPending().getOrNull().orEmpty().first()
        assertEquals(1, afterFail.retryCount)
        assertEquals("timeout", afterFail.lastError)

        store.markCompleted("op-1")
        assertEquals(1, store.countPending().getOrNull())
    }

    @Test
    fun proOnlySyncPolicyEnforcesServerVerificationAndPreservesLocalData() {
        val free = SyncEntitlement(tier = SubscriptionTier.FREE, verifiedByServer = true)
        val unverifiedPro = SyncEntitlement(tier = SubscriptionTier.PRO, verifiedByServer = false)
        val activePro = SyncEntitlement(tier = SubscriptionTier.PRO, verifiedByServer = true, expiresAtEpochMs = 2000L)
        val expiredPro = SyncEntitlement(tier = SubscriptionTier.PRO, verifiedByServer = true, expiresAtEpochMs = 500L)

        assertTrue(CloudSyncPolicy.canUseLocalDatabase())
        assertFalse(CloudSyncPolicy.shouldDeleteLocalDataOnExpiry())
        assertFalse(CloudSyncPolicy.canSyncToCloud(free, nowEpochMs = 1000L))
        assertFalse(CloudSyncPolicy.canSyncToCloud(unverifiedPro, nowEpochMs = 1000L))
        assertTrue(CloudSyncPolicy.canSyncToCloud(activePro, nowEpochMs = 1000L))
        assertFalse(CloudSyncPolicy.canSyncToCloud(expiredPro, nowEpochMs = 1000L))
    }

    @Test
    fun retryPolicyBacksOffExponentiallyAndCapsAtMax() {
        val policy = RetryPolicy(maxAttempts = 4, initialDelayMs = 1000L, maxDelayMs = 5000L)
        assertTrue(policy.canRetry(0))
        assertEquals(1000L, policy.nextDelayMs(0))
        assertEquals(2000L, policy.nextDelayMs(1))
        assertEquals(4000L, policy.nextDelayMs(2))
        assertEquals(5000L, policy.nextDelayMs(3))
    }

    @Test
    fun appContainerCreatesDefaultServicesCleanly() {
        val monitor = StaticNetworkMonitor(NetworkStatus.OFFLINE)
        assertFalse(monitor.isOnline)
        monitor.setStatus(NetworkStatus.ONLINE)
        assertTrue(monitor.isOnline)

        val container = AppContainer.createDefault()
        assertEquals(null, container.authGateway.currentUserId())
        assertEquals(DatabaseConfig().version, container.database.config.version)
    }
}
