package com.group2.exploresiemreap.ui.saved

import android.app.Application
import android.content.Context
import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.AndroidViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions

class SavedViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = application.getSharedPreferences("saved_places_prefs", Context.MODE_PRIVATE)
    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()

    val savedIds = mutableStateListOf<String>()

    init {
        reloadForCurrentUser()
    }

    // Each user (and guest) has their own saved list on this phone.
    private fun cacheKey(): String = "favorite_ids_${auth.currentUser?.uid ?: "guest"}"

    /** Call after sign in, sign up, guest mode, or sign out. */
    fun reloadForCurrentUser() {
        loadFromLocalCache()
        syncFromFirestore()
    }

    private fun loadFromLocalCache() {
        val cached = prefs.getStringSet(cacheKey(), emptySet()) ?: emptySet()
        savedIds.clear()
        savedIds.addAll(cached)
    }

    private fun saveToLocalCache() {
        prefs.edit().putStringSet(cacheKey(), savedIds.toSet()).apply()
    }

    fun syncFromFirestore() {
        val uid = auth.currentUser?.uid ?: return
        firestore.collection("users").document(uid).get()
            .addOnSuccessListener { doc ->
                // The user may have signed out while this was loading.
                if (auth.currentUser?.uid != uid) return@addOnSuccessListener
                @Suppress("UNCHECKED_CAST")
                val remoteIds = doc.get("favoriteIds") as? List<String>
                if (remoteIds != null) {
                    savedIds.clear()
                    savedIds.addAll(remoteIds)
                    saveToLocalCache()
                }
            }
    }

    fun isSaved(placeId: String): Boolean = savedIds.contains(placeId)

    fun toggleSave(placeId: String) {
        val uid = auth.currentUser?.uid
        if (savedIds.contains(placeId)) {
            savedIds.remove(placeId)
            saveToLocalCache()
            if (uid != null) {
                firestore.collection("users").document(uid)
                    .set(mapOf("favoriteIds" to FieldValue.arrayRemove(placeId)), SetOptions.merge())
            }
        } else {
            savedIds.add(placeId)
            saveToLocalCache()
            if (uid != null) {
                firestore.collection("users").document(uid)
                    .set(mapOf("favoriteIds" to FieldValue.arrayUnion(placeId)), SetOptions.merge())
            }
        }
    }
}