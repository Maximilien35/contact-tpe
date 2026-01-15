package com.example.appcontacts.view.Screens


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.appcontacts.controller.ContactController
import kotlinx.coroutines.launch
import androidx.compose.ui.draw.clip

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactDetailScreen(
    navController: NavController,
    contactController: ContactController,
    contactId: Long?
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    // États
    var contact by remember { mutableStateOf<com.example.appcontacts.model.Contact?>(null) }
    var isLoading by remember { mutableStateOf(true) }

    // Charger le contact
    LaunchedEffect(contactId) {
        if (contactId != null) {
            isLoading = true
            contact = contactController.getContactById(contactId)
            isLoading = false
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "Détails",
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
                    contact?.let { currentContact ->
                        IconButton(onClick = {
                            navController.navigate("editContact/${currentContact.id}")
                        }) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Modifier"
                            )
                        }
                    }
                }
            )
        }
    ) { paddingValues ->
        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else if (contact == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Text("Contact non trouvé")
            }
        } else {
            val currentContact = contact!!

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
            ) {
                // En-tête avec photo
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(vertical = 32.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(120.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${currentContact.firstName.firstOrNull() ?: '?'}${currentContact.lastName.firstOrNull() ?: '?'}",
                                style = MaterialTheme.typography.displayLarge,
                                color = MaterialTheme.colorScheme.onPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = currentContact.getFullName(),
                            style = MaterialTheme.typography.displayLarge.copy(fontSize = 28.sp),
                            fontWeight = FontWeight.Bold
                        )

                        if (currentContact.company.isNotBlank()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = currentContact.company,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.outline
                            )
                        }
                    }
                }

                // Boutons d'action
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 32.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    ActionButton(
                        icon = Icons.Default.Call,
                        label = "Appeler",
                        onClick = {
                            contactController.makePhoneCall(context, currentContact.phoneNumber)
                        }
                    )

                    ActionButton(
                        icon = Icons.Default.Sms,
                        label = "SMS",
                        onClick = {
                            contactController.sendSMS(context, currentContact.phoneNumber)
                        }
                    )

                    if (currentContact.hasEmail()) {
                        ActionButton(
                            icon = Icons.Default.Email,
                            label = "Email",
                            onClick = {
                                contactController.sendEmail(context, currentContact.email)
                            }
                        )
                    }

                    ActionButton(
                        icon = Icons.Default.Share,
                        label = "Partager",
                        onClick = {
                            // Partager le contact
                            val shareIntent = android.content.Intent(android.content.Intent.ACTION_SEND)
                            shareIntent.type = "text/plain"
                            shareIntent.putExtra(
                                android.content.Intent.EXTRA_TEXT,
                                contactController.shareContact(currentContact)
                            )
                            context.startActivity(
                                android.content.Intent.createChooser(
                                    shareIntent,
                                    "Partager le contact"
                                )
                            )
                        }
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))

                // Informations détaillées
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp)
                    ) {
                        // Informations personnelles
                        SectionTitle("Informations personnelles")
                        InfoRow("Prénom", currentContact.firstName)
                        InfoRow("Nom", currentContact.lastName)

                        Spacer(modifier = Modifier.height(16.dp))

                        // Contact
                        SectionTitle("Coordonnées")
                        InfoRow("Téléphone", currentContact.phoneNumber)
                        if (currentContact.email.isNotBlank()) {
                            InfoRow("Email", currentContact.email)
                        }

                        if (currentContact.address.isNotBlank()) {
                            Spacer(modifier = Modifier.height(16.dp))
                            SectionTitle("Adresse")
                            InfoRow("", currentContact.address)
                        }

                        if (currentContact.jobTitle.isNotBlank()) {
                            Spacer(modifier = Modifier.height(16.dp))
                            SectionTitle("Profession")
                            InfoRow("Poste", currentContact.jobTitle)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                // Boutons d'action secondaires
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    OutlinedButton(
                        onClick = {
                            coroutineScope.launch {
                                contactController.toggleFavorite(currentContact)
                            }
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = if (currentContact.isFavorite) {
                                Icons.Default.Favorite
                            } else {
                                Icons.Default.FavoriteBorder
                            },
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (currentContact.isFavorite) {
                                "Retirer des favoris"
                            } else {
                                "Ajouter aux favoris"
                            }
                        )
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    OutlinedButton(
                        onClick = {
                            coroutineScope.launch {
                                contactController.deleteContact(currentContact)
                                navController.popBackStack()
                            }
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Supprimer")
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@Composable
fun ActionButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        FilledTonalButton(
            onClick = onClick,
            shape = CircleShape,
            modifier = Modifier.size(64.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                modifier = Modifier.size(28.dp)
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium
        )
    }
}

@Composable
fun SectionTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(bottom = 8.dp)
    )
}

@Composable
fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        if (label.isNotBlank()) {
            Text(
                text = "$label:",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.outline,
                modifier = Modifier.width(100.dp)
            )
        }
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f)
        )
    }
}