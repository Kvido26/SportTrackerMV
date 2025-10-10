package com.example.data.remote

import com.example.core.model.ActivityItem
import com.example.domain.repo.RemoteActivityRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import javax.inject.Inject
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FirebaseActivityItemRepositoryImpl @Inject constructor(
    private val db: DatabaseReference,
    private val auth: FirebaseAuth
): RemoteActivityRepository {

    private fun userNode(): DatabaseReference {
        val uid = auth.currentUser?.uid
            ?: throw IllegalStateException("User not signed in")
        return db.child(uid).child("activities")
    }

    override fun observeActivityItems(): Flow<List<ActivityItem>> = callbackFlow {
        val ref = userNode()
        val listener = object : ValueEventListener {
            override fun onDataChange(s: DataSnapshot) {
                val list = s.children.mapNotNull { it.getValue(ActivityItem::class.java) }
                trySend(list)
            }
            override fun onCancelled(e: DatabaseError) { close(e.toException()) }
        }
        ref.addValueEventListener(listener)
        awaitClose { ref.removeEventListener(listener) }
    }

    override suspend fun put(item: ActivityItem) {
        val ref = userNode()
        val key = if (item.id.isBlank()) ref.push().key!! else item.id
        ref.child(key).setValue(item.copy(id = key)).await()
    }

    override suspend fun deleteById(id: String) {
        userNode().child(id).removeValue().await()
    }
}
