package com.vaxtrack.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vaxtrack.data.model.MenageVaccination
import com.vaxtrack.ui.components.*
import com.vaxtrack.viewmodel.VaccinationViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MenageListScreen(
    viewModel: VaccinationViewModel,
    onAddMenage: () -> Unit,
    onEditMenage: (MenageVaccination) -> Unit
) {
    val listState by viewModel.listState.collectAsStateWithLifecycle()
    var showDeleteDialog by remember { mutableStateOf<String?>(null) }
    var searchQuery by remember { mutableStateOf("") }

    val filteredMenages = remember(listState.menages, searchQuery) {
        if (searchQuery.isBlank()) listState.menages
        else listState.menages.filter {
            it.chefMenage.contains(searchQuery, ignoreCase = true) ||
            it.adresse?.contains(searchQuery, ignoreCase = true) == true ||
            it.contact?.contains(searchQuery, ignoreCase = true) == true
        }
    }

    // Dialogue de suppression
    showDeleteDialog?.let { id ->
        ConfirmDeleteDialog(
            onConfirm = {
                viewModel.deleteMenage(id)
                showDeleteDialog = null
            },
            onDismiss = { showDeleteDialog = null }
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            // En-tête
            GradientHeader(
                title = "Ménages Visités",
                subtitle = "${listState.menages.size} ménage(s) enregistré(s)"
            )

            // Barre de recherche
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Rechercher un ménage…") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Clear, contentDescription = "Effacer")
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                shape = MaterialTheme.shapes.large,
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary
                )
            )

            // Contenu
            when {
                listState.isLoading -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                listState.errorMessage != null -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            Icons.Default.ErrorOutline,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = listState.errorMessage ?: "Erreur inconnue",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(Modifier.height(16.dp))
                        OutlinedButton(onClick = { viewModel.loadMenages() }) {
                            Icon(Icons.Default.Refresh, contentDescription = null)
                            Spacer(Modifier.width(4.dp))
                            Text("Réessayer")
                        }
                    }
                }
                filteredMenages.isEmpty() -> {
                    EmptyState(
                        message = if (searchQuery.isBlank())
                            "Aucun ménage enregistré.\nCommencez par ajouter une visite."
                        else
                            "Aucun résultat pour \"$searchQuery\"",
                        actionLabel = if (searchQuery.isBlank()) "Ajouter un ménage" else null,
                        onAction = if (searchQuery.isBlank()) onAddMenage else null
                    )
                }
                else -> {
                    LazyColumn(
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = 4.dp,
                            bottom = 96.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(
                            items = filteredMenages,
                            key = { it.id ?: it.chefMenage }
                        ) { menage ->
                            MenageCard(
                                menage = menage,
                                onClick = { onEditMenage(menage) },
                                onDelete = { showDeleteDialog = menage.id }
                            )
                        }
                    }
                }
            }
        }

        // FAB
        FloatingActionButton(
            onClick = onAddMenage,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(24.dp),
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            shape = MaterialTheme.shapes.large
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Add, contentDescription = "Ajouter")
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Nouvelle visite",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}
