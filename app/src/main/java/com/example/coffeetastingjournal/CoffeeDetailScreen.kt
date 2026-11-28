package com.example.coffeetastingjournal

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.flow.catch

@Composable
fun CoffeeDetailScreen(
    coffeeId: String,
    repository: CoffeeRepository,
    onBack: () -> Unit,
    onEdit: () -> Unit
) {
    // null = still loading, then the real list arrives (and updates live)
    val coffees by remember {
        repository.coffeesFlow().catch { emit(emptyList()) }
    }.collectAsState(initial = null)

    val coffee = coffees?.firstOrNull { it.id == coffeeId }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        when {
            coffees == null -> Text("Loading...")

            coffee == null -> {
                Text("This coffee was not found.")
                Button(onClick = onBack) { Text("Back") }
            }

            else -> {
                Text(coffee.name, style = MaterialTheme.typography.headlineSmall)
                DetailRow("Cafe", coffee.cafe)
                DetailRow("Origin", coffee.origin)
                DetailRow("Roast", coffee.roast)
                DetailRow("Rating", "★ ${coffee.rating} / 5")
                DetailRow("Date", coffee.date)
                DetailRow("Notes", coffee.notes)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(onClick = onBack, modifier = Modifier.weight(1f)) {
                        Text("Back")
                    }
                    Button(onClick = onEdit, modifier = Modifier.weight(1f)) {
                        Text("Edit")
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Column {
        Text(label, style = MaterialTheme.typography.labelMedium)
        Text(
            text = value.ifBlank { "-" },
            style = MaterialTheme.typography.bodyLarge
        )
    }
}