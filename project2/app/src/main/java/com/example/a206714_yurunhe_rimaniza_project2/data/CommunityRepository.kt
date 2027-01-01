package com.example.a206714_yurunhe_rimaniza_project2.data

import com.example.a206714_yurunhe_rimaniza_project2.model.CommunityReading
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query

/** Cloud board: every user's shared reading is public in Firestore. */
class CommunityRepository {

    private val db: FirebaseFirestore by lazy { FirebaseFirestore.getInstance() }

    fun listen(
        onChange: (List<CommunityReading>) -> Unit,
        onError: (String) -> Unit
    ): ListenerRegistration? {
        return try {
            db.collection(COLLECTION)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(50)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        onError(error.message ?: "Firestore is not configured yet.")
                        return@addSnapshotListener
                    }
                    val list = snapshot?.documents?.mapNotNull { doc ->
                        val m = doc.data ?: return@mapNotNull null
                        CommunityReading(
                            id = doc.id,
                            station = m["station"] as? String ?: "",
                            score = (m["score"] as? Number)?.toInt() ?: 0,
                            note = m["note"] as? String ?: "",
                            userName = m["userName"] as? String ?: "",
                            lat = (m["lat"] as? Number)?.toDouble(),
                            lon = (m["lon"] as? Number)?.toDouble(),
                            createdAt = (m["createdAt"] as? Number)?.toLong() ?: 0L
                        )
                    } ?: emptyList()
                    onChange(list)
                }
        } catch (e: Exception) {
            onError(e.message ?: "Firestore is not configured yet.")
            null
        }
    }

    fun share(item: CommunityReading, onDone: (Boolean, String?) -> Unit) {
        try {
            val doc = mapOf(
                "station" to item.station,
                "score" to item.score,
                "note" to item.note,
                "userName" to item.userName,
                "lat" to item.lat,
                "lon" to item.lon,
                "createdAt" to item.createdAt
            )
            db.collection(COLLECTION).add(doc)
                .addOnSuccessListener { onDone(true, null) }
                .addOnFailureListener { e -> onDone(false, e.message ?: "Firestore write failed") }
        } catch (e: Exception) {
            onDone(false, e.message ?: "Firestore is not configured yet.")
        }
    }

    companion object {
        const val COLLECTION = "community_readings"
    }
}
