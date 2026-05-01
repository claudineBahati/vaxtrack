package com.vaxtrack.data.remote

import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.realtime.Realtime
import io.github.jan.supabase.storage.Storage
import io.github.jan.supabase.storage.storage

object SupabaseClient {

    const val SUPABASE_URL = "https://anugvheijaxttgfitvuo.supabase.co"
    const val SUPABASE_KEY = "sb_publishable_RdYzz7kdQkbq5GUKX-iVtw__7rGJ8J7"

    val client = createSupabaseClient(
        supabaseUrl = SUPABASE_URL,
        supabaseKey = SUPABASE_KEY
    ) {
        install(Auth)
        install(Postgrest)
        install(Storage)
        install(Realtime)
    }

    val postgrest get() = client.postgrest
    val storage get() = client.storage
    val auth get() = client.auth

    const val TABLE_CAMPAGNE = "campagne_vaccination"
    const val BUCKET_PHOTOS = "vaccination-photos"
}