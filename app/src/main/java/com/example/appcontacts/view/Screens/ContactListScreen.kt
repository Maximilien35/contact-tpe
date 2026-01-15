package com.example.appcontacts.view.Screens


import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.appcontacts.controller.ContactController
import com.example.appcontacts.view.Components.ContactCard
import com.example.appcontacts.view.Components.SearchBar
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactListScreen(
    navController: NavController,
    contactController: ContactController
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    // États locaux
    var searchQuery by remember { mutableStateOf("") }
    var filteredContacts by remember { mutableStateOf(emptyList<com.example.appcontacts.model.Contact>()) }

    // Charger les contacts au démarrage
    LaunchedEffect(Unit) {
        contactController.loadContacts()
    }

    // Observer les changements de contacts
    LaunchedEffect(contactController.contacts) {
        filteredContacts = contactController.contacts
    }

    // Filtrer les contacts quand la recherche change
    LaunchedEffect(searchQuery) {
        if (searchQuery.isBlank()) {
            filteredContacts = contactController.contacts
        } else {
            coroutineScope.launch {
                filteredContacts = contactController.searchContacts(searchQuery)
            }
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "Contacts",
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontSize = 24.sp
                        )
                    )
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    navController.navigate("addContact")
                },
                containerColor = MaterialTheme.colorScheme.primary,
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Ajouter un contact"
                )
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
        ) {
            // Barre de recherche
            Spacer(modifier = Modifier.height(16.dp))
            SearchBar(
                query = searchQuery,
                onQueryChange = { newQuery ->
                    searchQuery = newQuery
                },
                onSearch = {
                    coroutineScope.launch {
                        filteredContacts = contactController.searchContacts(searchQuery)
                    }
                },
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Liste des contacts
            if (filteredContacts.isNotEmpty()) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredContacts) { contact ->
                        ContactCard(
                            contact = contact,
                            onClick = {
                                navController.navigate("contactDetail/${contact.id}")
                            },
                            onFavoriteClick = {
                                coroutineScope.launch {
                                    contactController.toggleFavorite(contact)
                                }
                            }
                        )
                    }
                }
            } else {
                // Écran vide
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Aucun contact",
                        tint = MaterialTheme.colorScheme.outline,
                        modifier = Modifier.size(80.dp)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = if (searchQuery.isNotBlank()) {
                            "Aucun contact trouvé"
                        } else {
                            "Aucun contact"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        textAlign = TextAlign.Center
                    )

                    if (searchQuery.isBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Appuyez sur le bouton + pour ajouter un contact",
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.outline
                        )
                    }
                }
            }

            // Message d'erreur
            contactController.errorMessage?.let { error ->
                LaunchedEffect(error) {
                    // On pourrait afficher un Snackbar ici
                    println("Erreur: $error")
                }
            }
        }
    }
}