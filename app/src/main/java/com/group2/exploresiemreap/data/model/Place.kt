package com.group2.exploresiemreap.data.model

import com.google.firebase.firestore.DocumentId

data class Place(
    @DocumentId val id: String = "",
    val name: String = "",
    val nameKh: String = "",
    val category: String = "",
    val subtitle: String = "",
    val description: String = "",
    val openTime: String = "",
    val closeTime: String = "",
    val distanceKm: Double = 0.0,
    val ticket: String = "",
    val bestTime: String = "",
    val tip: String = "",
    val tag: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val imageUrl: String = "",
    val popular: Boolean = false
)