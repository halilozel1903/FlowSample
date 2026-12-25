package com.halil.ozel.flowsample

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.flowWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.halil.ozel.flowsample.ui.theme.FlowSampleTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            FlowSampleTheme {
                FlowScreen()
            }
        }
    }
}

@Composable
fun FlowScreen(flowViewModel: FlowViewModel = viewModel()) {
    val snackbar = remember { SnackbarHostState() }
    val lifecycle = LocalLifecycleOwner.current.lifecycle

    // SharedFlow carries events, so it is collected in an effect and not turned into state.
    LaunchedEffect(flowViewModel, lifecycle) {
        flowViewModel.sharedFlow.flowWithLifecycle(lifecycle).collect { snackbar.showSnackbar(it) }
    }

    Scaffold(snackbarHost = { SnackbarHost(snackbar) }) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            CountDownCard(flowViewModel)
            HoldersCard(flowViewModel)
        }
    }
}

@Composable
private fun CountDownCard(flowViewModel: FlowViewModel) {
    val counter by flowViewModel.counter.collectAsStateWithLifecycle()
    val squares by flowViewModel.squares.collectAsStateWithLifecycle()
    val latest by flowViewModel.latest.collectAsStateWithLifecycle()

    Section("Flow") {
        Text(
            text = counter.toString(),
            style = MaterialTheme.typography.displayLarge,
            modifier = Modifier.align(Alignment.CenterHorizontally),
        )
        Text("Multiples of 4, squared: ${squares.joinToString()}")
        Text("mapLatest with 2 s of work: ${latest ?: "waiting for a pause"}")
    }
}

@Composable
private fun HoldersCard(flowViewModel: FlowViewModel) {
    val liveData by flowViewModel.liveData.observeAsState(0)
    val stateFlow by flowViewModel.stateFlow.collectAsStateWithLifecycle()

    Section("LiveData, StateFlow, SharedFlow") {
        Button(onClick = flowViewModel::changeLiveDataValue, modifier = Modifier.fillMaxWidth()) {
            Text("LiveData: $liveData")
        }
        Button(onClick = flowViewModel::changeStateFlowValue, modifier = Modifier.fillMaxWidth()) {
            Text("StateFlow: $stateFlow")
        }
        Button(onClick = flowViewModel::changeSharedFlowValue, modifier = Modifier.fillMaxWidth()) {
            Text("SharedFlow: send an event")
        }
    }
}

@Composable
private fun Section(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            content()
        }
    }
}
