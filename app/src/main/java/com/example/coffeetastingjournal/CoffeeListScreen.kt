package com.example.coffeetastingjournal

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.flow.catch

@Composable
fun CoffeeListScreen(
    repository: CoffeeRepository,
    onAddClick: () -> Unit,
    onCoffeeClick: (Coffee) -> Unit
) {
    // Real-time listener: the list updates by itself whenever Firestore changes
    val coffees by remember {
        repository.coffeesFlow().catch { emit(emptyList()) }
    }.collectAsState(initial = emptyList())

    Scaffold(
        floatingActionButton = {
            ExtendedFloatingActionButton(onClick = onAddClick) {
                Text("Add coffee")
            }
        }
    ) { innerPadding ->
        if (coffees.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text("No coffees yet ☕")
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                items(coffees, key = { it.id }) { coffee ->
                    CoffeeCard(
                        coffee = coffee,
                        onClick = { onCoffeeClick(coffee) }
                    )
                }
            }
        }
    }
}