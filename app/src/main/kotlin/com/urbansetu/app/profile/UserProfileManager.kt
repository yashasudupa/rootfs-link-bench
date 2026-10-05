package com.urbansetu.app.profile

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

object UserProfileManager {
    var name by mutableStateOf("Arjun Rao")
    var phone by mutableStateOf("+91 98450 12345")
    var email by mutableStateOf("arjun.rao@gmail.com")
    var ward by mutableStateOf("Ward 112 - Indiranagar, Bengaluru")
    val citizenId by mutableStateOf("CIT-BLR-2026-8842")
    var karmaPoints by mutableStateOf(1250)
    var tier by mutableStateOf("Civic Champion")

    val resolvedCount by mutableStateOf(4)
    val activeCount by mutableStateOf(1)
    val upvotesCount by mutableStateOf(38)

    fun updateProfile(
        newName: String,
        newPhone: String,
        newEmail: String,
        newWard: String
    ) {
        if (newName.isNotBlank()) name = newName.trim()
        if (newPhone.isNotBlank()) phone = newPhone.trim()
        if (newEmail.isNotBlank()) email = newEmail.trim()
        if (newWard.isNotBlank()) ward = newWard.trim()
    }
}
