package com.example.appcontacts.utils
// Constantes pour l'application
object Constants {
    const val DATABASE_NAME = "samsung_contacts.db"
    const val CONTACT_ID_KEY = "contact_id"

    // Règles de validation
    const val MIN_NAME_LENGTH = 2
    const val MAX_NAME_LENGTH = 50
    const val MIN_PHONE_LENGTH = 8
    const val MAX_PHONE_LENGTH = 15

    // Messages d'erreur
    const val ERROR_NAME_REQUIRED = "Le nom est obligatoire"
    const val ERROR_PHONE_REQUIRED = "Le téléphone est obligatoire"
    const val ERROR_PHONE_INVALID = "Numéro de téléphone invalide"
    const val ERROR_EMAIL_INVALID = "Email invalide"
}