package com.example.mascot.security.detectors

import android.content.Context
import android.content.pm.PackageManager
import java.io.BufferedReader
import java.io.File
import java.io.InputStreamReader

object RootDetector {

    /**
     * Détecte si l'appareil est rooté
     */
    fun isDeviceRooted(context: Context): Boolean {
        return checkForSuBinary() ||
                checkForRootApps(context) ||
                checkForRWPaths() ||
                canExecuteSuCommands()
    }

    /**
     * Vérifie la présence du binaire 'su'
     */
    private fun checkForSuBinary(): Boolean {
        val paths = arrayOf(
            "/system/app/Superuser.apk",
            "/sbin/su",
            "/system/bin/su",
            "/system/xbin/su",
            "/data/local/xbin/su",
            "/data/local/bin/su",
            "/system/sd/xbin/su",
            "/system/bin/failsafe/su",
            "/data/local/su",
            "/su/bin/su"
        )

        return paths.any { File(it).exists() }
    }

    /**
     * Vérifie la présence d'applications de root
     */
    private fun checkForRootApps(context: Context): Boolean {
        val rootApps = arrayOf(
            "com.noshufou.android.su",
            "com.noshufou.android.su.elite",
            "eu.chainfire.supersu",
            "com.koushikdutta.superuser",
            "com.thirdparty.superuser",
            "com.yellowes.su",
            "com.topjohnwu.magisk"
        )

        val pm = context.packageManager
        return rootApps.any { packageName ->
            try {
                pm.getPackageInfo(packageName, 0)
                true
            } catch (e: PackageManager.NameNotFoundException) {
                false
            }
        }
    }

    /**
     * Vérifie si les répertoires système sont accessibles en écriture
     */
    private fun checkForRWPaths(): Boolean {
        val paths = arrayOf(
            "/system",
            "/system/bin",
            "/system/sbin",
            "/system/xbin",
            "/vendor/bin",
            "/sbin",
            "/etc"
        )

        return paths.any { path ->
            val file = File(path)
            file.exists() && file.canWrite()
        }
    }

    /**
     * Tente d'exécuter des commandes su
     */
    private fun canExecuteSuCommands(): Boolean {
        var process: Process? = null
        return try {
            process = Runtime.getRuntime().exec(arrayOf("/system/xbin/which", "su"))
            val reader = BufferedReader(InputStreamReader(process.inputStream))
            val line = reader.readLine()
            reader.close()
            line != null
        } catch (e: Exception) {
            false
        } finally {
            process?.destroy()
        }
    }
}