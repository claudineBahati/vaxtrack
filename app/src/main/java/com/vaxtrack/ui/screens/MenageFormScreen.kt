package com.vaxtrack.ui.screens

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberMultiplePermissionsState
import com.google.accompanist.permissions.rememberPermissionState
import com.vaxtrack.data.model.MenageVaccination
import com.vaxtrack.data.model.StatutZone
import com.vaxtrack.ui.components.ConfirmDeleteDialog
import com.vaxtrack.ui.components.GradientHeader
import com.vaxtrack.ui.components.LoadingOverlay
import com.vaxtrack.ui.components.VaxTextField
import com.vaxtrack.ui.theme.HealthGreen
import com.vaxtrack.utils.FileUtils
import com.vaxtrack.viewmodel.VaccinationViewModel
import java.io.File

@OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class)
@Composable
fun MenageFormScreen(
    viewModel: VaccinationViewModel,
    menageToEdit: MenageVaccination? = null,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val formState by viewModel.formState.collectAsStateWithLifecycle()

    // Champs du formulaire
    var chefMenage by remember { mutableStateOf(menageToEdit?.chefMenage ?: "") }
    var contact by remember { mutableStateOf(menageToEdit?.contact ?: "") }
    var nombrePersonnes by remember { mutableStateOf(menageToEdit?.nombrePersonnes?.toString() ?: "") }
    var dosesAdministrees by remember { mutableStateOf(menageToEdit?.dosesAdministrees?.toString() ?: "") }
    var adresse by remember { mutableStateOf(menageToEdit?.adresse ?: "") }
    var statut by remember { mutableStateOf(StatutZone.fromValue(menageToEdit?.statut ?: StatutZone.EN_COURS.value)) }

    // Validation
    var chefMenageError by remember { mutableStateOf(false) }
    var nombrePersonnesError by remember { mutableStateOf(false) }
    var dosesError by remember { mutableStateOf(false) }
    var gpsError by remember { mutableStateOf(false) }

    // Photo
    var photoFile by remember { mutableStateOf<File?>(null) }
    var photoUri by remember { mutableStateOf<Uri?>(null) }

    // Permissions
    val locationPermissions = rememberMultiplePermissionsState(
        listOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )
    )
    val cameraPermission = rememberPermissionState(Manifest.permission.CAMERA)

    // Launcher photo
    val takePictureLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && photoFile != null) {
            viewModel.uploadPhoto(photoFile!!, FileUtils.generatePhotoFileName())
        }
    }

    // Navigation après sauvegarde
    LaunchedEffect(formState.isSaved) {
        if (formState.isSaved) {
            viewModel.resetFormSaved()
            onBack()
        }
    }

    // Synchroniser les coordonnées GPS du ViewModel
    val gpsCoordinates = formState.gpsCoordinates
    val currentPhotoUrl = formState.photoUrl ?: menageToEdit?.photoUrl

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            // En-tête
            GradientHeader(
                title = if (menageToEdit == null) "Nouvelle Visite" else "Modifier la Fiche",
                subtitle = if (menageToEdit == null)
                    "Enregistrer un nouveau ménage"
                else
                    "Chef de ménage : ${menageToEdit.chefMenage}"
            )

            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // ── Section Identification ────────────────────────────────────
                SectionTitle("👤 Identification du ménage")

                VaxTextField(
                    value = chefMenage,
                    onValueChange = { chefMenage = it; chefMenageError = false },
                    label = "Nom du chef de ménage *",
                    leadingIcon = Icons.Default.Person,
                    isError = chefMenageError,
                    errorMessage = "Ce champ est obligatoire"
                )

                VaxTextField(
                    value = contact,
                    onValueChange = { contact = it },
                    label = "Contact (téléphone)",
                    leadingIcon = Icons.Default.Phone
                )

                VaxTextField(
                    value = adresse,
                    onValueChange = { adresse = it },
                    label = "Adresse / Point de repère",
                    leadingIcon = Icons.Default.LocationCity,
                    singleLine = false
                )

                // ── Section Vaccination ───────────────────────────────────────
                SectionTitle("💉 Données de vaccination")

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = nombrePersonnes,
                        onValueChange = { if (it.all(Char::isDigit)) { nombrePersonnes = it; nombrePersonnesError = false } },
                        label = { Text("Personnes présentes *") },
                        leadingIcon = { Icon(Icons.Default.Group, contentDescription = null) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        isError = nombrePersonnesError,
                        singleLine = true,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = dosesAdministrees,
                        onValueChange = { if (it.all(Char::isDigit)) { dosesAdministrees = it; dosesError = false } },
                        label = { Text("Doses administrées *") },
                        leadingIcon = { Icon(Icons.Default.Vaccines, contentDescription = null) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        isError = dosesError,
                        singleLine = true,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.weight(1f)
                    )
                }

                // ── Statut avec SegmentedButton ───────────────────────────────
                SectionTitle("📋 Statut de la zone")

                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    StatutZone.entries.forEachIndexed { index, s ->
                        SegmentedButton(
                            selected = statut == s,
                            onClick = { statut = s },
                            shape = SegmentedButtonDefaults.itemShape(
                                index = index,
                                count = StatutZone.entries.size
                            )
                        ) {
                            Text(s.label, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }

                // ── Section GPS ───────────────────────────────────────────────
                SectionTitle("Géolocalisation")

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(
                        containerColor = if (gpsCoordinates != null)
                            HealthGreen.copy(alpha = 0.1f)
                        else
                            MaterialTheme.colorScheme.surfaceVariant
                    ),
                    border = if (gpsError) CardDefaults.outlinedCardBorder() else null
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (gpsCoordinates != null)
                                Icons.Default.GpsFixed
                            else
                                Icons.Default.GpsOff,
                            contentDescription = null,
                            tint = if (gpsCoordinates != null) HealthGreen
                                   else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            if (gpsCoordinates != null) {
                                Text(
                                    text = "Position capturée",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = HealthGreen,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = gpsCoordinates.toFormattedString(),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            } else {
                                Text(
                                    text = "Position non capturée",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (gpsError) MaterialTheme.colorScheme.error
                                            else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "Appuyez pour capturer votre position GPS",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        FilledTonalButton(
                            onClick = {
                                gpsError = false
                                if (locationPermissions.allPermissionsGranted) {
                                    viewModel.captureGpsLocation()
                                } else {
                                    locationPermissions.launchMultiplePermissionRequest()
                                }
                            },
                            shape = MaterialTheme.shapes.large,
                            enabled = !formState.isCapturingGps
                        ) {
                            if (formState.isCapturingGps) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Text(if (gpsCoordinates != null) "Actualiser" else "Capturer")
                            }
                        }
                    }
                }

                // ── Section Photo ─────────────────────────────────────────────
                SectionTitle("📸 Photo de terrain")

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            if (cameraPermission.status.isGranted) {
                                val file = FileUtils.createImageFile(context)
                                val uri = FileUtils.getUriForFile(context, file)
                                photoFile = file
                                photoUri = uri
                                takePictureLauncher.launch(uri)
                            } else {
                                cameraPermission.launchPermissionRequest()
                            }
                        },
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (formState.isUploadingPhoto) {
                            CircularProgressIndicator()
                        }
                        else if (currentPhotoUrl != null) {
                            AsyncImage(
                                model = currentPhotoUrl,
                                contentDescription = "Photo du ménage",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(MaterialTheme.shapes.large)
                            )
                            // Overlay pour re-prendre
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color.Black.copy(alpha = 0.3f))
                                    .clip(MaterialTheme.shapes.large),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.CameraAlt,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(40.dp)
                                )
                            }
                        }
                        else {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    Icons.Default.AddAPhoto,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(40.dp)
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = "Prendre une photo de la façade",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "Ou du carnet de vaccination collectif",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                )
                            }
                        }
                    }
                }

                // ── Boutons d'action ──────────────────────────────────────────
                Spacer(Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onBack,
                        modifier = Modifier.weight(1f),
                        shape = MaterialTheme.shapes.large,
                        enabled = !formState.isLoading
                    ) {
                        Icon(Icons.Default.Close, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Annuler")
                    }
                    Button(
                        onClick = {
                            // Validation
                            var valid = true
                            if (chefMenage.isBlank()) { chefMenageError = true; valid = false }
                            if (nombrePersonnes.isBlank()) { nombrePersonnesError = true; valid = false }
                            if (dosesAdministrees.isBlank()) { dosesError = true; valid = false }
                            if (gpsCoordinates == null) { gpsError = true; valid = false }

                            if (valid) {
                                val menage = MenageVaccination(
                                    id = menageToEdit?.id,
                                    chefMenage = chefMenage.trim(),
                                    contact = contact.trim().ifBlank { null },
                                    nombrePersonnes = nombrePersonnes.toIntOrNull() ?: 0,
                                    dosesAdministrees = dosesAdministrees.toIntOrNull() ?: 0,
                                    latitude = gpsCoordinates!!.latitude,
                                    longitude = gpsCoordinates.longitude,
                                    photoUrl = currentPhotoUrl,
                                    adresse = adresse.trim().ifBlank { null },
                                    statut = statut.value
                                )
                                if (menageToEdit == null) {
                                    viewModel.createMenage(menage)
                                } else {
                                    viewModel.updateMenage(menage)
                                }
                            }
                        },
                        modifier = Modifier.weight(1f),
                        shape = MaterialTheme.shapes.large,
                        enabled = !formState.isLoading
                    ) {
                        if (formState.isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        } else {
                            Icon(Icons.Default.Save, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(if (menageToEdit == null) "Enregistrer" else "Mettre à jour")
                        }
                    }
                }

                Spacer(Modifier.height(32.dp))
            }
        }

        // Erreur Snackbar
        formState.errorMessage?.let { error ->
            Snackbar(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp),
                action = {
                    TextButton(onClick = { viewModel.clearFormError() }) {
                        Text("OK")
                    }
                },
                containerColor = MaterialTheme.colorScheme.errorContainer,
                contentColor = MaterialTheme.colorScheme.onErrorContainer
            ) {
                Text(error)
            }
        }
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)
    )
}


