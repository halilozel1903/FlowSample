package com.halil.ozel.flowsample

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class FlowViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun countDownEmitsEveryNumberDownToZero() = runTest(dispatcher) {
        assertEquals((13 downTo 0).toList(), FlowViewModel().countDownTimerFlow.toList())
        assertEquals(13_000, testScheduler.currentTime)
    }

    @Test
    fun squaresHoldTheMultiplesOfFour() = runTest(dispatcher) {
        val viewModel = FlowViewModel()
        backgroundScope.launch { viewModel.squares.collect {} }
        advanceTimeBy(20_000)
        assertEquals(listOf(144, 64, 16, 0), viewModel.squares.value)
    }

    @Test
    fun latestOnlyDeliversTheLastNumber() = runTest(dispatcher) {
        val viewModel = FlowViewModel()
        val seen = mutableListOf<Int?>()
        backgroundScope.launch { viewModel.latest.collect(seen::add) }
        advanceTimeBy(20_000)
        assertEquals(listOf(null, 0), seen)
    }

    @Test
    fun sharedFlowDoesNotReplayEvents() = runTest(dispatcher) {
        val viewModel = FlowViewModel()
        viewModel.changeSharedFlowValue()
        runCurrent()

        var event: String? = null
        backgroundScope.launch { viewModel.sharedFlow.collect { event = it } }
        runCurrent()
        assertNull(event)

        viewModel.changeSharedFlowValue()
        runCurrent()
        assertEquals("An event from SharedFlow", event)
    }
}
