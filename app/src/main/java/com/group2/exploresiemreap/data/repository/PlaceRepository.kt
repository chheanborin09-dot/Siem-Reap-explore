package com.group2.exploresiemreap.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.group2.exploresiemreap.data.model.Category
import com.group2.exploresiemreap.data.model.Place
import com.group2.exploresiemreap.data.seed.SeedData
import kotlinx.coroutines.tasks.await

class PlaceRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    private val places = db.collection("places")
    private val categories = db.collection("categories")

    suspend fun getCategories(): List<Category> =
        categories.orderBy("order").get().await().toObjects(Category::class.java)

    suspend fun getPlaces(): List<Place> =
        places.get().await().toObjects(Place::class.java)

    suspend fun getPopularPlaces(): List<Place> =
        places.whereEqualTo("popular", true).get().await().toObjects(Place::class.java)

    suspend fun getPlacesByCategory(categoryId: String): List<Place> =
        places.whereEqualTo("category", categoryId).get().await().toObjects(Place::class.java)

    suspend fun getPlace(id: String): Place? =
        places.document(id).get().await().toObject(Place::class.java)

    suspend fun search(query: String): List<Place> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return emptyList()
        return getPlaces().filter { it.name.lowercase().contains(q) }
    }

    suspend fun seedIfEmpty() {
        if (!places.limit(1).get().await().isEmpty) return
        val batch = db.batch()
        SeedData.categories.forEach { batch.set(categories.document(it.id), it) }
        SeedData.places.forEach { batch.set(places.document(it.id), it) }
        batch.commit().await()
    }
}