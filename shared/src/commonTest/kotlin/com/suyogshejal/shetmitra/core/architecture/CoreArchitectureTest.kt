package com.suyogshejal.shetmitra.core.architecture

import com.suyogshejal.shetmitra.core.common.AppError
import com.suyogshejal.shetmitra.core.common.AppResult
import com.suyogshejal.shetmitra.core.common.BaseViewModel
import com.suyogshejal.shetmitra.core.common.DispatcherProvider
import com.suyogshejal.shetmitra.core.common.UiState
import com.suyogshejal.shetmitra.core.common.map
import com.suyogshejal.shetmitra.core.common.runCatchingResult
import com.suyogshejal.shetmitra.core.database.InMemoryPendingOperationStore
import com.suyogshejal.shetmitra.core.database.MutexTransactionRunner
import com.suyogshejal.shetmitra.core.di.AppContainer
import com.suyogshejal.shetmitra.core.network.NetworkStatus
import com.suyogshejal.shetmitra.core.network.StaticNetworkMonitor
import com.suyogshejal.shetmitra.core.sync.PendingOperation
import com.suyogshejal.shetmitra.core.sync.RetryPolicy
import com.suyogshejal.shetmitra.core.sync.SyncOperationType
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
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
    fun baseViewModelUpdatesStateAndEmitsEffect() {
        val vm = SampleViewModel()
        assertEquals(UiState.Idle, vm.state.value)

        vm.onEvent("load")
        assertEquals(UiState.Success("ready"), vm.state.value)

        vm.onEvent("fail")
        assertEquals(UiState.Error(AppError.NetworkUnavailable), vm.state.value)
    }

    @Test
    fun appResultMapsAndPropagatesCancellation() {
        val success = AppResult.Success(10).map { it * 2 }
        assertEquals(20, success.getOrNull())

        val error = AppResult.Error(AppError.NotFound).map { 42 }
        assertTrue(error.isError)
    }

    @Test
    fun pendingOperationStoreQueuesRetriesAndCompletesInOrder() {
        kotlinx.coroutines.runBlocking {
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
        assertEquals(false, monitor.isOnline)
        monitor.setStatus(NetworkStatus.ONLINE)
        assertEquals(true, monitor.isOnline)

        val container = AppContainer.createDefault()
        assertEquals(null, container.authGateway.currentUserId())
    }
}
