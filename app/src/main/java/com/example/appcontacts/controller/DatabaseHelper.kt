package com.example.appcontacts.controller


import android.content.Context
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.appcontacts.database.AppDatabase
import com.example.appcontacts.model.Contact
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

// Classe helper pour gérer la base de données
// Facile à comprendre pour les étudiants débutants
class DatabaseHelper private constructor(context: Context) {

    private val database = AppDatabase.getInstance(context)
    private val contactDao = database.contactDao()

    // Variables pour les observers (LiveData)
    private val _allContacts = MutableLiveData<List<Contact>>()
    val allContacts: LiveData<List<Contact>> get() = _allContacts

    private val _favoriteContacts = MutableLiveData<List<Contact>>()
    val favoriteContacts: LiveData<List<Contact>> get() = _favoriteContacts

    companion object {
        @Volatile
        private var INSTANCE: DatabaseHelper? = null

        fun getInstance(context: Context): DatabaseHelper {
            return INSTANCE ?: synchronized(this) {
                val instance = DatabaseHelper(context)
                INSTANCE = instance
                instance
            }
        }
    }

    // Méthodes CRUD avec Coroutines (apprentissage)

    fun loadAllContacts() {
        CoroutineScope(Dispatchers.IO).launch {
            val contacts = contactDao.getAllContacts()
            _allContacts.postValue(contacts)
        }
    }

    fun loadFavoriteContacts() {
        CoroutineScope(Dispatchers.IO).launch {
            val favorites = contactDao.getFavoriteContacts()
            _favoriteContacts.postValue(favorites)
        }
    }

    suspend fun addContact(contact: Contact): Long {
        return contactDao.insertContact(contact)
    }

    suspend fun updateContact(contact: Contact): Boolean {
        return contactDao.updateContact(contact) > 0
    }

    suspend fun deleteContact(contact: Contact): Boolean {
        return contactDao.deleteContact(contact) > 0
    }

    suspend fun getContactById(id: Long): Contact? {
        return contactDao.getContactById(id)
    }

    suspend fun searchContacts(query: String): List<Contact> {
        val searchQuery = "%$query%"
        return contactDao.searchContacts(searchQuery)
    }

    suspend fun toggleFavorite(contactId: Long, isFavorite: Boolean): Boolean {
        return contactDao.updateFavoriteStatus(contactId, isFavorite) > 0
    }
}