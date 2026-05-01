package com.vaxtrack.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable


@Serializable
data class MenageVaccination(
    val id: String? = null,

    @SerialName("created_at")
    val createdAt: String? = null,

    @SerialName("updated_at")
    val updatedAt: String? = null,

    @SerialName("chef_menage")
    val chefMenage: String,

    val contact: String? = null,

    @SerialName("nombre_personnes")
    val nombrePersonnes: Int,

    @SerialName("doses_administrees")
    val dosesAdministrees: Int,

    val latitude: Double,

    val longitude: Double,

    @SerialName("photo_url")
    val photoUrl: String? = null,

    val adresse: String? = null,

    val statut: String = StatutZone.EN_COURS.value,

    @SerialName("agent_id")
    val agentId: String? = null
)

enum class StatutZone(val value: String, val label: String) {
    EN_COURS("En cours", "En cours"),
    COUVERTE("Couverte", "Couverte"),
    ENTIEREMENT_VACCINEE("Entièrement Vaccinée", "Entièrement Vaccinée");

    companion object {
        fun fromValue(value: String): StatutZone =
            entries.firstOrNull { it.value == value } ?: EN_COURS
    }
}

data class DashboardStats(
    val totalDosesJour: Int = 0,
    val totalMenagesJour: Int = 0,
    val totalDosesGlobal: Int = 0,
    val totalMenagesGlobal: Int = 0,
    val zonesCouvertes: Int = 0,
    val zonesEnCours: Int = 0
)
