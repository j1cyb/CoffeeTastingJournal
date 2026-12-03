package com.example.coffeetastingjournal

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.dataObjects
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map


class CoffeeRepository {

    private val collection = FirebaseFirestore.getInstance().collection("coffees")

    // The signed-in user's id; every coffee is saved with it so each account sees only its own coffees
    private val userId: String?
        get() = FirebaseAuth.getInstance().currentUser?.uid

    fun add(coffee: Coffee, onSuccess: () -> Unit, onError: (String) -> Unit) {
        val uid = userId ?: return onError("Please sign in again.")
        collection.add(coffee.copy(userId = uid))
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { onError(it.message ?: "Failed to save coffee") }
    }

    fun update(coffee: Coffee, onSuccess: () -> Unit, onError: (String) -> Unit) {
        val uid = userId ?: return onError("Please sign in again.")
        collection.document(coffee.id).set(coffee.copy(userId = uid))
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { onError(it.message ?: "Failed to update coffee") }
    }

    fun delete(id: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        collection.document(id).delete()
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { onError(it.message ?: "Failed to delete coffee") }
    }

    fun listen(
        onChange: (List<Coffee>) -> Unit,
        onError: (String) -> Unit
    ): ListenerRegistration? {
        val uid = userId ?: run { onChange(emptyList()); return null }
        return collection.whereEqualTo("userId", uid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    onError(error.message ?: "Failed to load coffees")
                    return@addSnapshotListener
                }
                val list = snapshot?.toObjects(Coffee::class.java) ?: emptyList()
                onChange(list.sortedByDescending { it.date })
            }
    }

    // Only this user's coffees, newest date first.
    // Sorting happens in the app so Firestore does not need a composite index.
    fun coffeesFlow(): Flow<List<Coffee>> {
        val uid = userId ?: return flowOf(emptyList())
        return collection.whereEqualTo("userId", uid)
            .dataObjects<Coffee>()
            .map { list -> list.sortedByDescending { it.date } }
    }
}
