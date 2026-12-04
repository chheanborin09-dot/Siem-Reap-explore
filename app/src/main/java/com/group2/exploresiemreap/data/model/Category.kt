package com.group2.exploresiemreap.data.model

import com.google.firebase.firestore.DocumentId

data class Category(
    @DocumentId val id: String = "",
    val name: String = "",
    val nameKh: String = "",
    val order: Int = 0
)