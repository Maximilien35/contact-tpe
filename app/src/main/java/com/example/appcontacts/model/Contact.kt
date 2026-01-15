package com.example.appcontacts.model


import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "contacts")
data class Contact(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val firstName: String = "",
    val lastName: String = "",
    val phoneNumber: String = "",
    val email: String = "",
    val company: String = "",
    val jobTitle: String = "",
    val address: String = "",
    val profilePicture: String? = null,
    val isFavorite: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    fun getFullName(): String {
        return "$firstName $lastName".trim()
    }

    fun hasEmail(): Boolean {
        return email.isNotBlank()
    }

    fun hasCompany(): Boolean {
        return company.isNotBlank()
    }
}