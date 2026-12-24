package com.example.data

import com.example.BuildConfig

object SupabaseConfig {
    val baseUrl: String
        get() = BuildConfig.SUPABASE_URL.trim().trimEnd('/').ifEmpty {
            "https://vzcvtrjikhjsznxrrwoh.supabase.co"
        }

    val anonKey: String
        get() = BuildConfig.SUPABASE_ANON_KEY.trim()

    val isConfigured: Boolean
        get() = baseUrl.startsWith("https://") &&
            anonKey.isNotBlank() &&
            !anonKey.startsWith("MY_")
}
