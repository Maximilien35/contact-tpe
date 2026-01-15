package com.example.appcontacts


import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.appcontacts.controller.ContactController
import com.example.appcontacts.controller.DatabaseHelper
import com.example.appcontacts.view.Screens.ContactDetailScreen
import com.example.appcontacts.view.Screens.ContactFormScreen
import com.example.appcontacts.view.Screens.ContactListScreen

@Composable
fun ContactsApp() {
    val navController = rememberNavController()
    val context = LocalContext.current

    // Initialisation du contrôleur MVC
    val contactController = remember {
        val dbHelper = DatabaseHelper.getInstance(context)
        ContactController(dbHelper)
    }

    NavHost(navController = navController, startDestination = "contactList") {
        // Écran Liste des Contacts
        composable("contactList") {
            ContactListScreen(
                navController = navController,
                contactController = contactController
            )
        }

        // Écran Détail Contact
        composable("contactDetail/{contactId}") { backStackEntry ->
            val contactId = backStackEntry.arguments?.getString("contactId")?.toLongOrNull()
            ContactDetailScreen(
                navController = navController,
                contactController = contactController,
                contactId = contactId
            )
        }

        // Écran Ajout Contact
        composable("addContact") {
            ContactFormScreen(
                navController = navController,
                contactController = contactController,
                contactId = null
            )
        }

        // Écran Modification Contact
        composable("editContact/{contactId}") { backStackEntry ->
            val contactId = backStackEntry.arguments?.getString("contactId")?.toLongOrNull()
            ContactFormScreen(
                navController = navController,
                contactController = contactController,
                contactId = contactId
            )
        }
    }
}