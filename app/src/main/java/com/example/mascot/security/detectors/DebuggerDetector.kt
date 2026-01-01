package com.example.mascot.security.detectors

import android.content.Context
import android.os.Debug
import java.io.BufferedReader
import java.io.FileReader

object DebuggerDetector {

    /**
     * Détecte si un débogueur est attaché à l'application
     */
    fun isDebuggerAttached(context: Context): Boolean {
        // Méthode 1 : Vérification directe
        if (Debug.isDebuggerConnected()) {
            return true
        }

        // Méthode 2 : Vérification via le temps d'exécution
        val startTime = System.currentTimeMillis()
        for (i in 0 until 1000000) {
            // Boucle intensive
        }
        val endTime = System.currentTimeMillis()

        if (endTime - startTime > 100) {
            return true
        }

        // Méthode 3 : Vérification du TracerPid
        try {
            val statusPath = "/proc/self/status"
            BufferedReader(FileReader(statusPath)).use { reader ->
                var line: String?
                while (reader.readLine().also { line = it } != null) {
                    if (line!!.startsWith("TracerPid:")) {
                        val parts = line!!.split(":")
                        val tracerPid = parts[1].trim().toInt()
                        return tracerPid != 0
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return false
    }
}