package com.halil.ozel.flowsample

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.runningFold
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Created by Halil Ozel on 15.12.2023.
 */
class FlowViewModel : ViewModel() {

    // region Cold flow and its operators

    /** A cold flow: the block runs again, from 13, for every collector. */
    val countDownTimerFlow: Flow<Int> = flow {
        for (counter in COUNT_DOWN_FROM downTo 0) {
            emit(counter)
            if (counter > 0) delay(1_000)
        }
    }

    /** One hot copy of the countdown. The screen and the operators below share it. */
    val counter: StateFlow<Int> =
        countDownTimerFlow.stateIn(viewModelScope, SharingStarted.Lazily, COUNT_DOWN_FROM)

    /** `filter` keeps the multiples of four, `map` squares them. */
    val squares: StateFlow<List<Int>> = counter
        .filter { it % 4 == 0 }
        .map { it * it }
        .runningFold(emptyList<Int>()) { all, square -> all + square }
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    /**
     * Each value needs two seconds of work, but a new one arrives every second and cancels it.
     * Only the last value gets through. `collectLatest` works the same way.
     */
    @OptIn(ExperimentalCoroutinesApi::class)
    val latest: StateFlow<Int?> = counter
        .mapLatest<Int, Int?> {
            delay(2_000)
            it
        }
        .stateIn(viewModelScope, SharingStarted.Lazily, null)

    // endregion

    // region LiveData, StateFlow and SharedFlow

    private val _liveData = MutableLiveData(0)

    /** Knows the Android lifecycle and holds one value. */
    val liveData: LiveData<Int> = _liveData

    fun changeLiveDataValue() {
        _liveData.value = (_liveData.value ?: 0) + 1
    }

    private val _stateFlow = MutableStateFlow(0)

    /** Always has a value, and a new collector gets the current one. Use it for state. */
    val stateFlow: StateFlow<Int> = _stateFlow.asStateFlow()

    fun changeStateFlowValue() {
        _stateFlow.update { it + 1 }
    }

    private val _sharedFlow = MutableSharedFlow<String>()

    /** Has no value of its own. Whoever is not collecting misses the event. Use it for events. */
    val sharedFlow: SharedFlow<String> = _sharedFlow.asSharedFlow()

    fun changeSharedFlowValue() {
        viewModelScope.launch {
            _sharedFlow.emit("An event from SharedFlow")
        }
    }

    // endregion

    companion object {
        const val COUNT_DOWN_FROM = 13
    }
}
