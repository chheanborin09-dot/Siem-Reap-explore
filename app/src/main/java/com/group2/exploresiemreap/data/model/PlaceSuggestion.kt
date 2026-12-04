package com.group2.exploresiemreap.data.model

import com.google.firebase.firestore.DocumentId

data class PlaceSuggestion(
    @DocumentId val id: String = "",
    val name: String = "",
    val nameKh: String = "",
    val category: String = "temples",
    val subtitle: String = "",
    val description: String = "",
    val openTime: String = "08:00",
    val closeTime: String = "17:00",
    val ticket: String = "Free",
    val bestTime: String = "Morning",
    val tip: String = "",
    val imageUrl: String = "",
    val submittedBy: String = "",
    val status: String = "pending" // "pending", "approved", "rejected"
)
