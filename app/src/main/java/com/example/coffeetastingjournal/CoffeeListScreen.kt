package com.example.coffeetastingjournal

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.mutableStateOf
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

// The three states the list screen can be in
private sealed interface ListState {
    data object Loading : ListState
    data class Success(val coffees: List<Coffee>) : ListState
    data object Error : ListState
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CoffeeListScreen(
    repository: CoffeeRepository,
    userEmail: String? = null,
    onSignOut: () -> Unit = {},
    onAddClick: () -> Unit,
    onCoffeeClick: (Coffee) -> Unit
) {
    // Changing retryKey rebuilds the listener (used by the Retry button)
    var retryKey by remember { mutableIntStateOf(0) }

    val state by remember(retryKey) {
        repository.coffeesFlow()
            .map<List<Coffee>, ListState> { ListState.Success(it) }
            .catch { emit(ListState.Error) }
    }.collectAsState(initial = ListState.Loading)

    var showSignOutDialog by remember { mutableStateOf(false) }

    if (showSignOutDialog) {
        AlertDialog(
            onDismissRequest = { showSignOutDialog = false },
            title = { Text("Sign out?") },
            text = { Text("You will need to sign in again to see your coffees.") },
            confirmButton = {
                TextButton(onClick = {
                    showSignOutDialog = false
                    onSignOut()
                }) { Text("Sign out") }
            },
            dismissButton = {
                TextButton(onClick = { showSignOutDialog = false }) { Text("Cancel") }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Coffee Journal ☕")
                        if (userEmail != null) {
                            Text(userEmail, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                },
                actions = {
                    TextButton(onClick = { showSignOutDialog = true }) { Text("Sign out") }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(onClick = onAddClick) {
                Text("Add coffee")
            }
        }
    ) { innerPadding ->
        when (val s = state) {
            is ListState.Loading -> Box(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }

            is ListState.Error -> Column(
                modifier = Modifier.fillMaxSize().padding(innerPadding).padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Couldn't load your coffees.", textAlign = TextAlign.Center)
                Text(
                    "Check your internet connection and try again.",
                    textAlign = TextAlign.Center
                )
                Button(
                    onClick = { retryKey++ },
                    modifier = Modifier.padding(top = 16.dp)
                ) {
                    Text("Retry")
                }
            }

            is ListState.Success -> {
                if (s.coffees.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize().padding(innerPadding),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "No coffees yet ☕\nTap \"Add coffee\" to log your first one.",
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize().padding(innerPadding),
                        contentPadding = PaddingValues(vertical = 8.dp)
                    ) {
                        items(s.coffees, key = { it.id }) { coffee ->
                            CoffeeCard(
                                coffee = coffee,
                                onClick = { onCoffeeClick(coffee) }
                            )
                        }
                    }
                }
            }
        }
    }
}