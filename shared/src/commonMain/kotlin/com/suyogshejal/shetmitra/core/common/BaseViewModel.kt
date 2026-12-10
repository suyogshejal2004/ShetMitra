package com.suyogshejal.shetmitra.core.common

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Lightweight MVI/MVVM base ViewModel built on AndroidX Lifecycle ViewModel.
 * Separates immutable [State], user [Event]s, and one-shot [Effect]s.
 */
abstract class BaseViewModel<State, Event, Effect>(
    initialState: State,
    protected val dispatchers: DispatcherProvider = createDispatcherProvider(),
) : ViewModel() {

    private val _state = MutableStateFlow(initialState)
    val state: StateFlow<State> = _state.asStateFlow()

    private val _effects = Channel<Effect>(Channel.BUFFERED)
    val effects: Flow<Effect> = _effects.receiveAsFlow()

    abstract fun onEvent(event: Event)

    protected fun updateState(reducer: State.() -> State) {
        _state.update(reducer)
    }

    protected fun sendEffect(effect: Effect) {
        _effects.trySend(effect)
    }

    protected fun launchSafely(
        dispatcher: CoroutineDispatcher = dispatchers.main,
        onError: (AppError) -> Unit = {},
        block: suspend CoroutineScope.() -> Unit,
    ) {
        viewModelScope.launch(dispatcher) {
            try {
                block()
            } catch (c: CancellationException) {
                throw c
            } catch (t: Throwable) {
                onError(t.toAppError())
            }
        }
    }
}
