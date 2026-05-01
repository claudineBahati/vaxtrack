package com.vaxtrack.data.repository

import android.net.Uri
import com.vaxtrack.data.model.DashboardStats
import com.vaxtrack.data.model.MenageVaccination
import com.vaxtrack.data.model.StatutZone
import com.vaxtrack.data.remote.SupabaseClient
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.Order
import io.github.jan.supabase.storage.upload
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import java.io.File
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class VaccinationRepository {

    private val table = SupabaseClient.postgrest[SupabaseClient.TABLE_CAMPAGNE]
    private val storage = SupabaseClient.storage[SupabaseClient.BUCKET_PHOTOS]

    // ─── READ ───────────────────────────────────────────────────────────────

    fun getAllMenages(): Flow<Result<List<MenageVaccination>>> = flow {
        try {
            val result = table
                .select()
                .decodeList<MenageVaccination>()
            emit(Result.success(result))
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }.flowOn(Dispatchers.IO)

    suspend fun getMenageById(id: String): Result<MenageVaccination> =
        withContext(Dispatchers.IO) {
            try {
                val result = table
                    .select { filter { eq("id", id) } }
                    .decodeSingle<MenageVaccination>()
                Result.success(result)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    // ─── CREATE ─────────────────────────────────────────────────────────────

    suspend fun createMenage(menage: MenageVaccination): Result<MenageVaccination> =
        withContext(Dispatchers.IO) {
            try {
                val result = table
                    .insert(menage) { select() }
                    .decodeSingle<MenageVaccination>()
                Result.success(result)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    // ─── UPDATE ─────────────────────────────────────────────────────────────

    suspend fun updateMenage(menage: MenageVaccination): Result<MenageVaccination> =
        withContext(Dispatchers.IO) {
            try {
                val result = table
                    .update(menage) {
                        filter { eq("id", menage.id!!) }
                        select()
                    }
                    .decodeSingle<MenageVaccination>()
                Result.success(result)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    suspend fun updateStatut(id: String, statut: StatutZone): Result<Unit> =
        withContext(Dispatchers.IO) {
            try {
                table.update({ set("statut", statut.value) }) {
                    filter { eq("id", id) }
                }
                Result.success(Unit)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    // ─── DELETE ─────────────────────────────────────────────────────────────

    suspend fun deleteMenage(id: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            try {
                table.delete { filter { eq("id", id) } }
                Result.success(Unit)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    // ─── PHOTO UPLOAD ────────────────────────────────────────────────────────

    suspend fun uploadPhoto(file: File, fileName: String): Result<String> =
        withContext(Dispatchers.IO) {
            try {
                val path = "photos/$fileName"

                storage.upload(
                    path = path,
                    data = file.readBytes()
                ) {
                    upsert = true
                }

                val publicUrl = SupabaseClient.storage[SupabaseClient.BUCKET_PHOTOS]
                    .publicUrl(path)

                Result.success(publicUrl)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
//    suspend fun uploadPhoto(file: File, fileName: String): Result<String> =
//        withContext(Dispatchers.IO) {
//            try {
//                val path = "photos/$fileName"
//                storage.upload(path, file.readBytes(), upsert = true)
//                val publicUrl = SupabaseClient.storage[SupabaseClient.BUCKET_PHOTOS]
//                    .publicUrl(path)
//                Result.success(publicUrl)
//            } catch (e: Exception) {
//                Result.failure(e)
//            }
//        }

    // ─── STATS ───────────────────────────────────────────────────────────────

    suspend fun getDashboardStats(): Result<DashboardStats> =
        withContext(Dispatchers.IO) {
            try {
                val all = table.select().decodeList<MenageVaccination>()
                val today = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)

                val todayItems = all.filter { it.createdAt?.startsWith(today) == true }

                val stats = DashboardStats(
                    totalDosesJour = todayItems.sumOf { it.dosesAdministrees },
                    totalMenagesJour = todayItems.size,
                    totalDosesGlobal = all.sumOf { it.dosesAdministrees },
                    totalMenagesGlobal = all.size,
                    zonesCouvertes = all.count { it.statut == StatutZone.COUVERTE.value || it.statut == StatutZone.ENTIEREMENT_VACCINEE.value },
                    zonesEnCours = all.count { it.statut == StatutZone.EN_COURS.value }
                )
                Result.success(stats)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
}
