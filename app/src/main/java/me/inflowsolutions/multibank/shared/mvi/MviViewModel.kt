package me.inflowsolutions.multibank.shared.mvi

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update

abstract class MviViewModel<State,Event, Effect>(
    initialState: State
) : ViewModel() {

    private val _state = MutableStateFlow(initialState)
    val state: StateFlow<State> = _state.asStateFlow()

    private val _effects = Channel<Effect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    protected val currentState: State
        get() = _state.value

    fun emitEvent(event: Event) = handleEvent(event)

    protected abstract fun handleEvent(event: Event)

    protected fun updateState(block: State.() -> State) {
        _state.update(block)
    }

    protected suspend fun emitEffect(effect: Effect) {
        _effects.send(effect)
    }
}