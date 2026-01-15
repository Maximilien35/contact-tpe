package com.example.appcontacts.view.Screens


import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.appcontacts.controller.ContactController
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactFormScreen(
    navController: NavController,
    contactController: ContactController,
    contactId: Long?
) {
    val coroutineScope = rememberCoroutineScope()

    // États du formulaire
    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var phoneNumber by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var company by remember { mutableStateOf("") }
    var jobTitle by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var isFavorite by remember { mutableStateOf(false) }

    // États pour la validation
    var firstNameError by remember { mutableStateOf(false) }
    var lastNameError by remember { mutableStateOf(false) }
    var phoneError by remember { mutableStateOf(false) }

    // Focus pour les champs
    val focusRequester = remember { FocusRequester() }

    // Charger le contact si en mode édition
    LaunchedEffect(contactId) {
        if (contactId != null) {
            val contact = contactController.getContactById(contactId)
            contact?.let {
                firstName = it.firstName
                lastName = it.lastName
                phoneNumber = it.phoneNumber
                email = it.email
                company = it.company
                jobTitle = it.jobTitle
                address = it.address
                isFavorite = it.isFavorite
            }
        }
    }

    // Fonction de validation
    fun validateForm(): Boolean {
        var isValid = true

        if (firstName.isBlank()) {
            firstNameError = true
            isValid = false
        }

        if (lastName.isBlank()) {
            lastNameError = true
            isValid = false
        }

        if (phoneNumber.isBlank() || !phoneNumber.matches(Regex("^[0-9+\\s-]{8,15}$"))) {
            phoneError = true
            isValid = false
        }

        return isValid
    }

    // Fonction pour sauvegarder
    fun saveContact() {
        if (!validateForm()) return

        val contact = com.example.appcontacts.model.Contact(
            id = contactId ?: 0,
            firstName = firstName,
            lastName = lastName,
            phoneNumber = phoneNumber,
            email = email,
            company = company,
            jobTitle = jobTitle,
            address = address,
            isFavorite = isFavorite
        )

        coroutineScope.launch {
            val success = if (contactId == null) {
                contactController.addContact(contact)
            } else {
                contactController.updateContact(contact)
            }

            if (success) {
                navController.popBackStack()
            }
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = if (contactId == null) "Nouveau contact" else "Modifier contact",
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Retour"
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { saveContact() }) {
                        Icon(
                            imageVector = Icons.Default.Save,
                            contentDescription = "Sauvegarder"
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
        ) {
            // Formulaire
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp)
                ) {
                    Text(
                        text = "Informations du contact",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    // Champs obligatoires
                    OutlinedTextField(
                        value = firstName,
                        onValueChange = {
                            firstName = it
                            firstNameError = false
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(focusRequester),
                        label = { Text("Prénom *") },
                        isError = firstNameError,
                        supportingText = {
                            if (firstNameError) {
                                Text("Le prénom est obligatoire")
                            }
                        }
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = lastName,
                        onValueChange = {
                            lastName = it
                            lastNameError = false
                        },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Nom *") },
                        isError = lastNameError,
                        supportingText = {
                            if (lastNameError) {
                                Text("Le nom est obligatoire")
                            }
                        }
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = phoneNumber,
                        onValueChange = {
                            phoneNumber = it
                            phoneError = false
                        },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Téléphone *") },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Phone
                        ),
                        isError = phoneError,
                        supportingText = {
                            if (phoneError) {
                                Text("Numéro de téléphone invalide")
                            }
                        }
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // Champs optionnels
                    Text(
                        text = "Informations supplémentaires",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Email") },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email
                        )
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = company,
                        onValueChange = { company = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Société") }
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = jobTitle,
                        onValueChange = { jobTitle = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Poste") }
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = address,
                        onValueChange = { address = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Adresse") },
                        singleLine = false,
                        maxLines = 3
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // Switch favori
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Ajouter aux favoris",
                            style = MaterialTheme.typography.bodyLarge
                        )

                        Switch(
                            checked = isFavorite,
                            onCheckedChange = { isFavorite = it }
                        )
                    }
                }
            }

            // Boutons
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedButton(
                    onClick = { navController.popBackStack() },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Annuler")
                }

                Button(
                    onClick = { saveContact() },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = if (contactId == null) "Ajouter" else "Modifier"
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }

    // Focus sur le premier champ
    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }
}