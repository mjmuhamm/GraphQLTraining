package com.example.graphqltraining

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.graphqltraining.type.Lift
import com.example.graphqltraining.ui.theme.GraphQLTrainingTheme

class MainActivity : ComponentActivity() {
    private val viewModel : LiftViewModel by viewModels()
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GraphQLTrainingTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = {
                        val lastUpdate by viewModel.lastUpdate.collectAsState()
                        TopAppBar(
                            title = {
                                Column {
                                    Text("Snowtooth Lift Tracker")
                                    if (lastUpdate.isNotEmpty()) {
                                        Text(
                                            text = lastUpdate,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        )

                    }) { innerPadding ->
                    LiftScreen(
                        viewModel = viewModel,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun LiftScreen(viewModel: LiftViewModel, modifier: Modifier = Modifier) {
    val lifts by viewModel.lifts.collectAsState()
    val loading by viewModel.loading.collectAsState()

    Box(modifier = modifier.fillMaxSize().padding(16.dp)) {
        if (loading) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
        } else if (lifts.isEmpty()) {
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("No lifts found or network error.")
                Button(
                    onClick = { viewModel.fetchLifts() },
                    modifier = Modifier.padding(top = 8.dp)
                ) {
                    Text("Retry")
                }
            }
        } else {
            LazyColumn {
                items(lifts) { lift ->
                    LiftItem(
                        lift,
                        onToggle = {
                            viewModel.toggleLiftStatus(lift.id, lift.status)
                        }
                    )

                }
            }
        }
    }
}

@Composable
fun LiftItem(lift: LiftUI, onToggle: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(text = lift.name, style = MaterialTheme.typography.headlineSmall)
                Text(text = "Capacity: ${lift.capacity}", style = MaterialTheme.typography.bodyMedium)
            }

            Button(onClick = onToggle) {
                Text(lift.status.name)
            }
        }
    }

}