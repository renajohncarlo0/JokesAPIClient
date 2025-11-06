package ph.edu.comteq.jokesapiclient

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import ph.edu.comteq.jokesapiclient.ui.theme.JokesAPIClientTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            JokesAPIClientTheme {
                val jokesViewModel: JokesViewModel = viewModel()
                var showDialog by remember { mutableStateOf(false) }
                Scaffold(modifier = Modifier.fillMaxSize(),
                    floatingActionButton = {
                        FloatingActionButton(
                            onClick = { showDialog = true }
                        ) {
                            Icon(
                                Icons.Default.Add,"Add New Joke"
                            )
                        }
                    }
                ) { innerPadding ->
                    JokesScreen(
                        viewModel = jokesViewModel,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
                if (showDialog){
                    AddJokeDialog(
                        onDismiss = { showDialog = false },
                        onConfirm = { setup, punchline ->
                            jokesViewModel.addJoke(setup, punchline)
                            showDialog = false
                        }
                    )
                }
            }

        }
    }
}

@Composable
fun JokesScreen(viewModel: JokesViewModel, modifier: Modifier = Modifier){
    val uiState by viewModel.uiState.collectAsState()

    // fetch joke when the screen first loads
    LaunchedEffect(Unit){
        viewModel.getJokes()
    }

    Column(modifier= modifier.padding().fillMaxWidth()){
        when (val state = uiState){
            is JokesUiState.Idle -> {
                // initial state (show nothing or a placeholder)
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ){
                    Text(text = "No jokes to show")
                }
            }
            is JokesUiState.Loading -> {
                // Loader
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ){
                    CircularProgressIndicator()
                }
            }
            is JokesUiState.Success -> {
                // Display Joke
                LazyColumn {
                    items(state.jokes){ joke ->
                        Card(
                            modifier = Modifier.fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        ){
                            Column(
                                modifier = Modifier.padding(16.dp)
                            ){
                                Text(text = joke.setup)
                                Text(text = joke.punchline)
                            }
                        }
                    }
                }
            }
            is JokesUiState.Error -> {
                // Display Error
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ){
                    Text(text = "Error: ${state.message}", color = MaterialTheme.colorScheme.error)
                }
            }

        }
    }
}

@Composable
fun AddJokeDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String) -> Unit
){
    var setup by remember { mutableStateOf("") }
    var punchline by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest =  onDismiss,
        title = {Text(text = "Add Joke")},
        text = {
            Column{
                OutlinedTextField(
                    value = setup, onValueChange = {setup = it},
                    label = {Text(text = "Setup")},
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                )
                OutlinedTextField(
                    value = punchline, onValueChange = {punchline = it},
                    label = {Text(text = "Punchline")},
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (setup.isNotEmpty() && punchline.isNotEmpty()){
                    onConfirm(setup, punchline)
                }
            },
                enabled = setup.isNotEmpty() && punchline.isNotEmpty()
            ){
                Text(text = "Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss){
                Text(text = "Cancel")
            }
        }
    )
}