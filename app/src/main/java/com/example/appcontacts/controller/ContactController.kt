package com.example.appcontacts.controller

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.appcontacts.model.Contact

// Contrôleur principal - Cœur de l'architecture MVC
class ContactController(private val dbHelper: DatabaseHelper) {

    // États pour la vue (très simple pour les étudiants)
    var contacts by mutableStateOf(emptyList<Contact>())
        private set

    var searchQuery by mutableStateOf("")
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    // Méthodes pour gérer les contacts

    fun loadContacts() {
        isLoading = true
        dbHelper.loadAllContacts()
        dbHelper.allContacts.observeForever { contactList ->
            contacts = contactList
            isLoading = false
        }
    }

    suspend fun addContact(contact: Contact): Boolean {
        return try {
            val newId = dbHelper.addContact(contact)
            loadContacts() // Recharger la liste
            true
        } catch (e: Exception) {
            errorMessage = "Erreur lors de l'ajout: ${e.message}"
            false
        }
    }

    suspend fun updateContact(contact: Contact): Boolean {
        return try {
            val success = dbHelper.updateContact(contact)
            if (success) {
                loadContacts() // Recharger la liste
            }
            success
        } catch (e: Exception) {
            errorMessage = "Erreur lors de la modification: ${e.message}"
            false
        }
    }

    suspend fun deleteContact(contact: Contact): Boolean {
        return try {
            val success = dbHelper.deleteContact(contact)
            if (success) {
                loadContacts() // Recharger la liste
            }
            success
        } catch (e: Exception) {
            errorMessage = "Erreur lors de la suppression: ${e.message}"
            false
        }
    }

    suspend fun searchContacts(query: String): List<Contact> {
        searchQuery = query
        return if (query.isBlank()) {
            contacts
        } else {
            dbHelper.searchContacts(query)
        }
    }

    suspend fun toggleFavorite(contact: Contact): Boolean {
        val newFavoriteStatus = !contact.isFavorite
        val success = dbHelper.toggleFavorite(contact.id, newFavoriteStatus)
        if (success) {
            loadContacts()
        }
        return success
    }

    // Méthodes utilitaires pour les actions de contact

    fun makePhoneCall(context: Context, phoneNumber: String) {
        val intent = Intent(Intent.ACTION_DIAL)
        intent.data = Uri.parse("tel:$phoneNumber")
        context.startActivity(intent)
    }

    fun sendSMS(context: Context, phoneNumber: String) {
        val intent = Intent(Intent.ACTION_SENDTO)
        intent.data = Uri.parse("smsto:$phoneNumber")
        context.startActivity(intent)
    }

    fun sendEmail(context: Context, email: String) {
        val intent = Intent(Intent.ACTION_SENDTO)
        intent.data = Uri.parse("mailto:$email")
        context.startActivity(intent)
    }

    fun shareContact(contact: Contact): String {
        return """
            📞 Contact: ${contact.getFullName()}
            📱 Téléphone: ${contact.phoneNumber}
            📧 Email: ${contact.email}
            🏢 Société: ${contact.company}
            
            Partagé depuis Samsung Contacts
        """.trimIndent()
    }

    // Validation des données (pour les étudiants)
    fun validateContact(
        firstName: String,
        lastName: String,
        phoneNumber: String
    ): String? {
        return when {
            firstName.isBlank() -> "Le prénom est obligatoire"
            lastName.isBlank() -> "Le nom est obligatoire"
            phoneNumber.isBlank() -> "Le numéro de téléphone est obligatoire"
            !phoneNumber.matches(Regex("^[0-9+\\s-]{8,15}$")) -> "Numéro de téléphone invalide"
            else -> null
        }
    }

    // Nouvelle fonction: récupération d'un contact par son id
    suspend fun getContactById(id: Long): Contact? {
        // Cherche d'abord dans la liste déjà chargée pour éviter un accès DB inutile
        val local = contacts.find { it.id == id }
        if (local != null) return local

        // Sinon interroge la DB via dbHelper
        isLoading = true
        return try {
            val contactFromDb = dbHelper.getContactById(id)
            isLoading = false
            contactFromDb
        } catch (e: Exception) {
            isLoading = false
            errorMessage = "Erreur lors de la récupération: ${e.message}"
            null
        }
    }
}