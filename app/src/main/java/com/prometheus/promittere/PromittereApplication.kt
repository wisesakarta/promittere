package com.prometheus.promittere

import android.app.Application
import androidx.room.Room
import com.prometheus.promittere.data.AppDatabase
import com.prometheus.promittere.viewmodel.ParentCompletionPolicy

class PromittereApplication : Application() {
    lateinit var database: AppDatabase
        private set
    private val prefs by lazy { getSharedPreferences("promittere_prefs", MODE_PRIVATE) }

    fun getSavedParentCompletionPolicy(): ParentCompletionPolicy {
        val raw = prefs.getString("parent_completion_policy", ParentCompletionPolicy.MANUAL_ONLY.name)
        return raw?.let {
            runCatching { ParentCompletionPolicy.valueOf(it) }.getOrDefault(ParentCompletionPolicy.MANUAL_ONLY)
        } ?: ParentCompletionPolicy.MANUAL_ONLY
    }

    fun saveParentCompletionPolicy(policy: ParentCompletionPolicy) {
        prefs.edit().putString("parent_completion_policy", policy.name).apply()
    }

    override fun onCreate() {
        super.onCreate()
        database = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "promittere-db"
        )
        .addMigrations(AppDatabase.MIGRATION_3_4)
        .fallbackToDestructiveMigration()
        .build()
    }
}
