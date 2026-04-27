package com.example.task1calculator.data.theme

import android.content.Context
import android.util.Log
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class FirebaseThemeSettingsSync(
    private val appContext: Context
) {
    suspend fun fetchOrNull(): ThemeSettings? {
        if (!isFirebaseAvailable()) {
            Log.i(TAG, "Firebase not configured; skipping theme fetch.")
            return null
        }
        return runCatching {
            val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
            val snapshot = firestore.collection(COLLECTION).document(DOCUMENT).get().await()
            val isDarkMode: Boolean = snapshot.getBoolean("isDarkMode") ?: return@runCatching null
            val accentColorArgb: Long = snapshot.getLong("accentColorArgb") ?: return@runCatching null
            ThemeSettings(isDarkMode = isDarkMode, accentColorArgb = accentColorArgb.toInt())
        }.getOrElse { err: Throwable ->
            Log.w(TAG, "Theme fetch failed; ignoring.", err)
            null
        }
    }

    suspend fun push(settings: ThemeSettings) {
        if (!isFirebaseAvailable()) {
            Log.i(TAG, "Firebase not configured; skipping theme push.")
            return
        }
        runCatching {
            val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
            firestore.collection(COLLECTION).document(DOCUMENT)
                .set(
                    mapOf(
                        "isDarkMode" to settings.isDarkMode,
                        "accentColorArgb" to settings.accentColorArgb
                    )
                )
                .await()
        }.onFailure { err: Throwable ->
            Log.w(TAG, "Theme push failed; ignoring.", err)
        }
    }

    private fun isFirebaseAvailable(): Boolean {
        return try {
            FirebaseApp.getApps(appContext).isNotEmpty()
        } catch (_: Throwable) {
            false
        }
    }

    private companion object {
        private const val TAG: String = "FirebaseThemeSettings"
        private const val COLLECTION: String = "theme"
        private const val DOCUMENT: String = "current"
    }
}

