package com.vaxtrack.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vaxtrack.ui.components.GradientHeader
import com.vaxtrack.ui.components.StatCard
import com.vaxtrack.ui.theme.HealthGreen
import com.vaxtrack.ui.theme.MedicalCyan
import com.vaxtrack.viewmodel.VaccinationViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun DashboardScreen(
    viewModel: VaccinationViewModel,
    onNavigateToMenages: () -> Unit
) {
    val dashboardState by viewModel.dashboardState.collectAsStateWithLifecycle()
    val listState by viewModel.listState.collectAsStateWithLifecycle()

    val today = LocalDate.now().format(
        DateTimeFormatter.ofPattern("EEEE d MMMM yyyy", Locale.FRENCH)
    ).replaceFirstChar { it.uppercase() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        // En-tête dégradé
        GradientHeader(
            title = "VaxTrack",
            subtitle = "Campagne de vaccination • $today"
        )

        Spacer(Modifier.height(20.dp))

        // Section stats du jour
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Today,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Statistiques du jour",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    label = "Doses aujourd'hui",
                    value = if (dashboardState.isLoading) "…"
                            else dashboardState.stats.totalDosesJour.toString(),
                    icon = Icons.Default.Vaccines,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    label = "Ménages visités",
                    value = if (dashboardState.isLoading) "…"
                            else dashboardState.stats.totalMenagesJour.toString(),
                    icon = Icons.Default.Home,
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(20.dp))

            // Section stats globales
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.BarChart,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Statistiques globales",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.secondary
                )
            }

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    label = "Total doses",
                    value = if (dashboardState.isLoading) "…"
                            else dashboardState.stats.totalDosesGlobal.toString(),
                    icon = Icons.Default.MedicalServices,
                    containerColor = MedicalCyan.copy(alpha = 0.15f),
                    contentColor = MedicalCyan,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    label = "Zones couvertes",
                    value = if (dashboardState.isLoading) "…"
                            else dashboardState.stats.zonesCouvertes.toString(),
                    icon = Icons.Default.CheckCircle,
                    containerColor = HealthGreen.copy(alpha = 0.12f),
                    contentColor = HealthGreen,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(20.dp))

            // Indicateur de progression global
            if (!dashboardState.isLoading) {
                val total = dashboardState.stats.totalMenagesGlobal
                val couverts = dashboardState.stats.zonesCouvertes
                val progress = if (total > 0) couverts.toFloat() / total.toFloat() else 0f

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Couverture vaccinale",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "${(progress * 100).toInt()}%",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp),
                            color = HealthGreen,
                            trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "$couverts zones couvertes sur $total ménages enregistrés",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            // Bouton accès rapide
            Button(
                onClick = onNavigateToMenages,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = MaterialTheme.shapes.large
            ) {
                Icon(Icons.Default.List, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Voir tous les ménages",
                    style = MaterialTheme.typography.labelLarge
                )
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}
