package com.group2.exploresiemreap.ui.admin

import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import com.group2.exploresiemreap.data.model.Place
import com.group2.exploresiemreap.data.model.PlaceSuggestion
import java.util.UUID

class AdminViewModel : ViewModel() {
    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()
    private val storage = FirebaseStorage.getInstance().apply {
        maxUploadRetryTimeMillis = 15_000 // don't spin for 10 minutes if Storage is unavailable
    }

    var isAdmin by mutableStateOf(false)
        private set

    var isSubmitting by mutableStateOf(false)
        private set

    var statusMessage by mutableStateOf<String?>(null)
        private set

    val pendingSuggestions = mutableStateListOf<PlaceSuggestion>()

    init {
        checkAdminRole()
    }

    fun checkAdminRole() {
        val uid = auth.currentUser?.uid
        if (uid == null) {
            isAdmin = false
            return
        }
        firestore.collection("users").document(uid).get()
            .addOnSuccessListener { doc ->
                isAdmin = doc.getString("role") == "admin"
                if (isAdmin) {
                    loadPendingSuggestions()
                }
            }
            .addOnFailureListener {
                isAdmin = false
            }
    }

    fun loadPendingSuggestions() {
        firestore.collection("place_suggestions")
            .whereEqualTo("status", "pending")
            .get()
            .addOnSuccessListener { snapshot ->
                pendingSuggestions.clear()
                snapshot.documents.mapNotNullTo(pendingSuggestions) {
                    it.toObject(PlaceSuggestion::class.java)
                }
            }
    }

    fun submitSuggestion(
        suggestion: PlaceSuggestion,
        imageUri: Uri?,
        onSuccess: () -> Unit
    ) {
        if (suggestion.name.isBlank() || suggestion.subtitle.isBlank()) {
            statusMessage = "Please enter at least a place name and short summary."
            return
        }

        isSubmitting = true
        statusMessage = null
        val userEmail = auth.currentUser?.email ?: "Guest"

        if (imageUri != null) {
            val fileRef = storage.reference.child("place_suggestions/${UUID.randomUUID()}.jpg")
            fileRef.putFile(imageUri)
                .continueWithTask { task ->
                    if (!task.isSuccessful) throw task.exception ?: Exception("Upload failed")
                    fileRef.downloadUrl
                }
                .addOnSuccessListener { downloadUri ->
                    saveSuggestionToFirestore(
                        suggestion.copy(imageUrl = downloadUri.toString(), submittedBy = userEmail),
                        onSuccess
                    )
                }
                .addOnFailureListener {
                    // Photo upload needs Firebase Storage (paid plan). Send the suggestion without it.
                    saveSuggestionToFirestore(
                        suggestion.copy(submittedBy = userEmail),
                        onSuccess,
                        "Sent for admin review, but the photo could not be uploaded."
                    )
                }
        } else {
            saveSuggestionToFirestore(
                suggestion.copy(submittedBy = userEmail),
                onSuccess
            )
        }
    }

    private fun saveSuggestionToFirestore(
        suggestion: PlaceSuggestion,
        onSuccess: () -> Unit,
        successMessage: String = "Thank you! Your suggestion was sent for admin review."
    ) {
        firestore.collection("place_suggestions")
            .add(suggestion)
            .addOnSuccessListener {
                isSubmitting = false
                statusMessage = successMessage
                onSuccess()
            }
            .addOnFailureListener { e ->
                isSubmitting = false
                statusMessage = "Failed to submit: ${e.localizedMessage}"
            }
    }

    fun approveSuggestion(suggestion: PlaceSuggestion) {
        val placeId = suggestion.name.lowercase().replace(Regex("[^a-z0-9]+"), "-").trim('-')
        val approvedPlace = Place(
            id = placeId,
            name = suggestion.name,
            nameKh = suggestion.nameKh,
            category = suggestion.category,
            subtitle = suggestion.subtitle,
            description = suggestion.description.ifBlank { suggestion.subtitle },
            openTime = suggestion.openTime,
            closeTime = suggestion.closeTime,
            distanceKm = 2.0,
            ticket = suggestion.ticket,
            bestTime = suggestion.bestTime,
            tip = suggestion.tip,
            latitude = 13.3633,
            longitude = 103.8564,
            imageUrl = suggestion.imageUrl,
            popular = false
        )

        firestore.collection("places").document(placeId).set(approvedPlace)
            .addOnSuccessListener {
                firestore.collection("place_suggestions").document(suggestion.id)
                    .update("status", "approved")
                pendingSuggestions.removeAll { it.id == suggestion.id }
            }
    }

    fun rejectSuggestion(suggestion: PlaceSuggestion) {
        firestore.collection("place_suggestions").document(suggestion.id)
            .update("status", "rejected")
            .addOnSuccessListener {
                pendingSuggestions.removeAll { it.id == suggestion.id }
            }
    }

    fun clearMessage() {
        statusMessage = null
    }
}