package com.vaxtrack.viewmodel

import android.app.Application
import android.location.Location
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.vaxtrack.data.model.DashboardStats
import com.vaxtrack.data.model.MenageVaccination
import com.vaxtrack.data.model.StatutZone
import com.vaxtrack.data.repository.VaccinationRepository
import com.vaxtrack.utils.GpsCoordinates
import com.vaxtrack.utils.LocationService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File

// ─── UI States ──────────────────────────────────────────────────────────────

data class MenageListUiState(
    val isLoading: Boolean = false,
    val menages: List<MenageVaccination> = emptyList(),
    val errorMessage: String? = null
)

data class FormUiState(
    val isLoading: Boolean = false,
    val isSaved: Boolean = false,
    val errorMessage: String? = null,
    val gpsCoordinates: GpsCoordinates? = null,
    val isCapturingGps: Boolean = false,
    val photoUrl: String? = null,
    val isUploadingPhoto: Boolean = false
)

data class DashboardUiState(
    val isLoading: Boolean = false,
    val stats: DashboardStats = DashboardStats(),
    val errorMessage: String? = null
)

// ─── ViewModel ───────────────────────────────────────────────────────────────

class VaccinationViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = VaccinationRepository()
    private val locationService = LocationService(application)

    // ── StateFlows ──────────────────────────────────────────────────────────

    private val _listState = MutableStateFlow(MenageListUiState())
    val listState: StateFlow<MenageListUiState> = _listState.asStateFlow()

    private val _formState = MutableStateFlow(FormUiState())
    val formState: StateFlow<FormUiState> = _formState.asStateFlow()

    private val _dashboardState = MutableStateFlow(DashboardUiState())
    val dashboardState: StateFlow<DashboardUiState> = _dashboardState.asStateFlow()

    private val _selectedMenage = MutableStateFlow<MenageVaccination?>(null)
    val selectedMenage: StateFlow<MenageVaccination?> = _selectedMenage.asStateFlow()

    // ── Initialisation ──────────────────────────────────────────────────────

    init {
        loadMenages()
        loadDashboardStats()
    }

    // ── READ ─────────────────────────────────────────────────────────────────

    fun loadMenages() {
        viewModelScope.launch {
            _listState.update { it.copy(isLoading = true, errorMessage = null) }
            repository.getAllMenages().collect { result ->
                result.fold(
                    onSuccess = { menages ->
                        _listState.update {
                            it.copy(isLoading = false, menages = menages)
                        }
                    },
                    onFailure = { error ->
                        _listState.update {
                            it.copy(isLoading = false, errorMessage = error.message)
                        }
                    }
                )
            }
        }
    }

    fun selectMenageForEdit(menage: MenageVaccination) {
        _selectedMenage.value = menage
        _formState.update {
            it.copy(
                gpsCoordinates = GpsCoordinates(menage.latitude, menage.longitude),
                photoUrl = menage.photoUrl
            )
        }
    }

    fun clearSelectedMenage() {
        _selectedMenage.value = null
        _formState.value = FormUiState()
    }

    // ── CREATE ────────────────────────────────────────────────────────────────

    fun createMenage(menage: MenageVaccination) {
        viewModelScope.launch {
            _formState.update { it.copy(isLoading = true, errorMessage = null) }
            repository.createMenage(menage).fold(
                onSuccess = {
                    _formState.update { it.copy(isLoading = false, isSaved = true) }
                    loadMenages()
                    loadDashboardStats()
                },
                onFailure = { error ->
                    _formState.update {
                        it.copy(isLoading = false, errorMessage = error.message)
                    }
                }
            )
        }
    }

    // ── UPDATE ────────────────────────────────────────────────────────────────

    fun updateMenage(menage: MenageVaccination) {
        viewModelScope.launch {
            _formState.update { it.copy(isLoading = true, errorMessage = null) }
            repository.updateMenage(menage).fold(
                onSuccess = {
                    _formState.update { it.copy(isLoading = false, isSaved = true) }
                    loadMenages()
                    loadDashboardStats()
                },
                onFailure = { error ->
                    _formState.update {
                        it.copy(isLoading = false, errorMessage = error.message)
                    }
                }
            )
        }
    }

    fun updateStatut(id: String, statut: StatutZone) {
        viewModelScope.launch {
            repository.updateStatut(id, statut).fold(
                onSuccess = { loadMenages() },
                onFailure = { error ->
                    _listState.update { it.copy(errorMessage = error.message) }
                }
            )
        }
    }

    // ── DELETE ────────────────────────────────────────────────────────────────

    fun deleteMenage(id: String) {
        viewModelScope.launch {
            repository.deleteMenage(id).fold(
                onSuccess = {
                    loadMenages()
                    loadDashboardStats()
                },
                onFailure = { error ->
                    _listState.update { it.copy(errorMessage = error.message) }
                }
            )
        }
    }

    // ── GPS ───────────────────────────────────────────────────────────────────

    fun captureGpsLocation() {
        viewModelScope.launch {
            _formState.update { it.copy(isCapturingGps = true) }
            try {
                val location: Location = locationService.getCurrentLocation()
                _formState.update {
                    it.copy(
                        isCapturingGps = false,
                        gpsCoordinates = GpsCoordinates(location.latitude, location.longitude)
                    )
                }
            } catch (e: Exception) {
                _formState.update {
                    it.copy(
                        isCapturingGps = false,
                        errorMessage = "Erreur GPS : ${e.message}"
                    )
                }
            }
        }
    }

    // ── PHOTO ─────────────────────────────────────────────────────────────────

    fun uploadPhoto(file: File, fileName: String) {
        viewModelScope.launch {
            _formState.update { it.copy(isUploadingPhoto = true) }
            repository.uploadPhoto(file, fileName).fold(
                onSuccess = { url ->
                    _formState.update {
                        it.copy(isUploadingPhoto = false, photoUrl = url)
                    }
                },
                onFailure = { error ->
                    _formState.update {
                        it.copy(
                            isUploadingPhoto = false,
                            errorMessage = "Erreur upload photo : ${error.message}"
                        )
                    }
                }
            )
        }
    }

    // ── DASHBOARD ─────────────────────────────────────────────────────────────

    fun loadDashboardStats() {
        viewModelScope.launch {
            _dashboardState.update { it.copy(isLoading = true) }
            repository.getDashboardStats().fold(
                onSuccess = { stats ->
                    _dashboardState.update { it.copy(isLoading = false, stats = stats) }
                },
                onFailure = { error ->
                    _dashboardState.update {
                        it.copy(isLoading = false, errorMessage = error.message)
                    }
                }
            )
        }
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    fun clearFormError() {
        _formState.update { it.copy(errorMessage = null) }
    }

    fun resetFormSaved() {
        _formState.update { it.copy(isSaved = false) }
    }
}
