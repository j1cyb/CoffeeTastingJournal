package com.example.coffeetastingjournal

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.flow.catch

@Composable
fun EditCoffeeScreen(
    coffeeId: String,
    repository: CoffeeRepository,
    onDone: () -> Unit
) {
    // null = still loading
    val coffees by remember {
        repository.coffeesFlow().catch { emit(emptyList()) }
    }.collectAsState(initial = null)

    val coffee = coffees?.firstOrNull { it.id == coffeeId }

    when {
        coffees == null -> Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(16.dp)
        ) {
            Text("Loading...")
        }

        coffee == null -> Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(16.dp)
        ) {
            Text("This coffee was not found.")
            Button(onClick = onDone) { Text("Back") }
        }

        else -> AddCoffeeScreen(coffee = coffee, onDone = onDone)
    }
}