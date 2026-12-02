package com.diettracker.app

import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.storage.Storage

val supabase = createSupabaseClient(
    supabaseUrl = "https://rvrkczqbgwqzwqlclrju.supabase.co",
    supabaseKey = "sb_publishable_jDEpxDop9y42og4cIXHcnA_-vxaFlYQ"
) {
    install(Auth) {
        scheme = "diettracker"
        host = "confirmation"
    }

    install(Storage)
}