package com.example.appcontacts.model

import androidx.room.*

@Dao
interface ContactDao {
    // CRUD Operations - Facile à comprendre pour les étudiants

    // Create
    @Insert
    suspend fun insertContact(contact: Contact): Long

    // Read
    @Query("SELECT * FROM contacts ORDER BY firstName ASC, lastName ASC")
    suspend fun getAllContacts(): List<Contact>

    @Query("SELECT * FROM contacts WHERE id = :id")
    suspend fun getContactById(id: Long): Contact?

    @Query("SELECT * FROM contacts WHERE isFavorite = 1 ORDER BY firstName ASC")
    suspend fun getFavoriteContacts(): List<Contact>

    @Query("SELECT * FROM contacts WHERE firstName LIKE :query OR lastName LIKE :query OR phoneNumber LIKE :query")
    suspend fun searchContacts(query: String): List<Contact>

    // Update
    @Update
    suspend fun updateContact(contact: Contact): Int

    @Query("UPDATE contacts SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun updateFavoriteStatus(id: Long, isFavorite: Boolean): Int

    // Delete
    @Delete
    suspend fun deleteContact(contact: Contact): Int

    @Query("DELETE FROM contacts WHERE id = :id")
    suspend fun deleteContactById(id: Long): Int
}