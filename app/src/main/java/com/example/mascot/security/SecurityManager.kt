package com.example.mascot.security

import android.content.Context
import android.util.Log
import com.example.mascot.security.detectors.*

object SecurityManager {

    private const val TAG = "SecurityManager"

    data class SecurityCheckResult(
        val isDebuggerAttached: Boolean,
        val isDeveloperModeEnabled: Boolean,
        val isDeviceRooted: Boolean,
        val isEmulator: Boolean
    ) {
        fun hasThreats(): Boolean {
            return isDebuggerAttached || isDeveloperModeEnabled ||
                    isDeviceRooted || isEmulator
        }

        override fun toString(): String {
            return buildString {
                appendLine("=== Résultats de Sécurité ===")
                appendLine("Débogueur détecté: ${if (isDebuggerAttached) "OUI ⚠️" else "NON ✓"}")
                appendLine("Mode développeur: ${if (isDeveloperModeEnabled) "OUI ⚠️" else "NON ✓"}")
                appendLine("Appareil rooté: ${if (isDeviceRooted) "OUI ⚠️" else "NON ✓"}")
                appendLine("Émulateur: ${if (isEmulator) "OUI ⚠️" else "NON ✓"}")
                appendLine("===========================")
                append("Menaces détectées: ${if (hasThreats()) "OUI" else "AUCUNE"}")
            }
        }
    }

    /**
     * Effectue toutes les vérifications de sécurité
     */
    fun performSecurityChecks(context: Context): SecurityCheckResult {
        Log.d(TAG, "Démarrage des vérifications de sécurité...")

        val result = SecurityCheckResult(
            isDebuggerAttached = DebuggerDetector.isDebuggerAttached(context),
            isDeveloperModeEnabled = DeveloperModeDetector.isDeveloperModeEnabled(context),
            isDeviceRooted = RootDetector.isDeviceRooted(context),
            isEmulator = EmulatorDetector.isEmulator(context)
        )

        Log.d(TAG, result.toString())

        return result
    }

    /**
     * Remédiation : Ferme l'application si une menace est détectée
     */
    fun applyRemediation(context: Context, result: SecurityCheckResult) {
        if (result.hasThreats()) {
            Log.e(TAG, "⚠️ MENACE DÉTECTÉE ! Fermeture de l'application...")

            // Afficher un message avant de fermer
            android.widget.Toast.makeText(
                context,
                "⚠️ Environnement non sécurisé détecté",
                android.widget.Toast.LENGTH_LONG
            ).show()

            // Attendre un peu pour que le Toast s'affiche
            Thread.sleep(1000)

            // Fermer l'application
            android.os.Process.killProcess(android.os.Process.myPid())
            kotlin.system.exitProcess(1)
        } else {
            Log.i(TAG, "✓ Aucune menace détectée. Application autorisée.")
        }
    }
}