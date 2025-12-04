package com.android.supabaseauth.data

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.gotrue.Auth
import io.github.jan.supabase.postgrest.Postgrest






object SupabaseClientProvider {

    val client: SupabaseClient = createSupabaseClient(
        supabaseUrl = "https://bforlaubptindtidswjf.supabase.co",
        supabaseKey = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImJmb3JsYXVicHRpbmR0aWRzd2pmIiwicm9sZSI6ImFub24iLCJpYXQiOjE3NjQ3NjI3MzgsImV4cCI6MjA4MDMzODczOH0.lTGmtCn71H84YNUcS_dRQVvmJ86wZonS9jhztUxFZjY"
    ) {
        install(Auth)
        install(Postgrest)
    }
}
