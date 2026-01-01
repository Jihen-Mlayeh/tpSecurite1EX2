package com.example.mascot.security.detectors

import android.content.Context
import android.provider.Settings

object DeveloperModeDetector {

    /**
     * Détecte si le mode développeur est activé
     */
    fun isDeveloperModeEnabled(context: Context): Boolean {
        // Vérification du paramètre système ADB_ENABLED
        val adbEnabled = Settings.Global.getInt(
            context.contentResolver,
            Settings.Global.ADB_ENABLED,
            0
        )

        if (adbEnabled == 1) {
            return true
        }

        // Vérification alternative du mode développeur
        val devOptions = Settings.Global.getInt(
            context.contentResolver,
            Settings.Global.DEVELOPMENT_SETTINGS_ENABLED,
            0
        )

        return devOptions == 1
    }
}