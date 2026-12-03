package com.example.quicall.data.model

import androidx.annotation.DrawableRes

data class Contact(
    val id: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val phoneNumber: String = "",
    val email: String = "",
    val isFavorite: Boolean = false,
    val imageUri: String? = null
)
