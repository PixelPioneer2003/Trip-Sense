package com.example.tripsense.model

import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class FirestoreRepository {
    private val db = FirebaseFirestore.getInstance()
    private val locationsCollection = db.collection("locations")
    private val outagesCollection = db.collection("outages")

    suspend fun addLocation(location: Location) {
        val docRef = locationsCollection.document()
        val newLocation = location.copy(id = docRef.id)
        docRef.set(newLocation).await()
    }

    suspend fun getLocations(): List<Location> {
        return try {
            locationsCollection.get().await().toObjects(Location::class.java)
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun addOutage(outage: Outage) {
        val docRef = outagesCollection.document()
        val newOutage = outage.copy(id = docRef.id)
        docRef.set(newOutage).await()
    }

    suspend fun getOutages(): List<Outage> {
        return try {
            outagesCollection.get().await().toObjects(Outage::class.java)
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun getOutagesByLocation(locationId: String): List<Outage> {
        return try {
            outagesCollection.whereEqualTo("locationId", locationId)
                .get().await().toObjects(Outage::class.java)
        } catch (e: Exception) {
            emptyList()
        }
    }
}