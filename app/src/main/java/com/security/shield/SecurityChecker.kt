package com.security.shield

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Debug
import android.os.Process
import android.provider.Settings
import android.telephony.TelephonyManager
import android.text.TextUtils
import android.util.Log
import android.widget.Toast
import java.io.BufferedReader
import java.io.File
import java.io.FileInputStream
import java.io.FileReader
import java.io.InputStreamReader
import kotlin.system.exitProcess

object SecurityChecker {

    private const val TAG = "SecurityChecker"

    /**
     * Méthode principale à appeler dans onCreate() de l'activité principale
     * Effectue toutes les vérifications et applique la remédiation si nécessaire
     */
    @JvmStatic
    fun checkAndProtect(context: Context) {
        try {
            Log.d(TAG, "Démarrage des vérifications de sécurité...")

            val isDebugger = checkDebugger(context)
            val isDeveloperMode = checkDeveloperMode(context)
            val isRooted = checkRoot(context)
            val isEmulator = checkEmulator(context)

            val hasThreats = isDebugger || isDeveloperMode || isRooted || isEmulator

            Log.d(TAG, "=== Résultats ===")
            Log.d(TAG, "Débogueur: $isDebugger")
            Log.d(TAG, "Mode développeur: $isDeveloperMode")
            Log.d(TAG, "Root: $isRooted")
            Log.d(TAG, "Émulateur: $isEmulator")
            Log.d(TAG, "Menaces détectées: $hasThreats")

            if (hasThreats) {
                applyRemediation(context)
            } else {
                Log.i(TAG, "✓ Aucune menace détectée. Application autorisée.")
            }

        } catch (e: Exception) {
            Log.e(TAG, "Erreur lors des vérifications", e)
            // En cas d'erreur, on ferme par sécurité
            Process.killProcess(Process.myPid())
            exitProcess(1)
        }
    }

    /**
     * Détecte si un débogueur est attaché
     */
    private fun checkDebugger(context: Context): Boolean {
        // Méthode 1 : Vérification directe
        if (Debug.isDebuggerConnected()) {
            return true
        }

        // Méthode 2 : Vérification temporelle
        val startTime = System.currentTimeMillis()
        for (i in 0 until 1000000) {
            // Boucle intensive
        }
        val endTime = System.currentTimeMillis()
        if (endTime - startTime > 100) {
            return true
        }

        // Méthode 3 : TracerPid
        try {
            BufferedReader(FileReader("/proc/self/status")).use { reader ->
                var line: String?
                while (reader.readLine().also { line = it } != null) {
                    if (line!!.startsWith("TracerPid:")) {
                        val tracerPid = line!!.split(":")[1].trim().toInt()
                        return tracerPid != 0
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Erreur vérification débogueur", e)
        }

        return false
    }

    /**
     * Détecte si le mode développeur est activé
     */
    private fun checkDeveloperMode(context: Context): Boolean {
        val adbEnabled = Settings.Global.getInt(
            context.contentResolver,
            Settings.Global.ADB_ENABLED,
            0
        )

        if (adbEnabled == 1) {
            return true
        }

        val devOptions = Settings.Global.getInt(
            context.contentResolver,
            Settings.Global.DEVELOPMENT_SETTINGS_ENABLED,
            0
        )

        return devOptions == 1
    }

    /**
     * Détecte si l'appareil est rooté
     */
    private fun checkRoot(context: Context): Boolean {
        return checkSuBinary() || checkRootApps(context) ||
                checkRWPaths() || canExecuteSuCommands()
    }

    private fun checkSuBinary(): Boolean {
        val paths = arrayOf(
            "/system/app/Superuser.apk", "/sbin/su", "/system/bin/su",
            "/system/xbin/su", "/data/local/xbin/su", "/data/local/bin/su",
            "/system/sd/xbin/su", "/system/bin/failsafe/su", "/data/local/su",
            "/su/bin/su"
        )
        return paths.any { File(it).exists() }
    }

    private fun checkRootApps(context: Context): Boolean {
        val rootApps = arrayOf(
            "com.noshufou.android.su", "com.noshufou.android.su.elite",
            "eu.chainfire.supersu", "com.koushikdutta.superuser",
            "com.thirdparty.superuser", "com.yellowes.su", "com.topjohnwu.magisk"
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

    private fun checkRWPaths(): Boolean {
        val paths = arrayOf(
            "/system", "/system/bin", "/system/sbin", "/system/xbin",
            "/vendor/bin", "/sbin", "/etc"
        )
        return paths.any { path ->
            val file = File(path)
            file.exists() && file.canWrite()
        }
    }

    private fun canExecuteSuCommands(): Boolean {
        var proc: java.lang.Process? = null
        return try {
            proc = Runtime.getRuntime().exec(arrayOf("/system/xbin/which", "su"))
            val reader = BufferedReader(InputStreamReader(proc.inputStream))
            val line = reader.readLine()
            reader.close()
            line != null
        } catch (e: Exception) {
            false
        } finally {
            proc?.destroy()
        }
    }

    /**
     * Détecte si l'application tourne sur un émulateur
     */
    private fun checkEmulator(context: Context): Boolean {
        return checkBuildProperties() || checkEmulatorFiles() ||
                checkOperatorName(context) || checkSystemProperties()
    }

    private fun checkBuildProperties(): Boolean {
        val fingerprint = Build.FINGERPRINT
        if (fingerprint.startsWith("generic") || fingerprint.startsWith("unknown") ||
            fingerprint.contains("test-keys") || fingerprint.contains("emulator")) {
            return true
        }

        val model = Build.MODEL
        if (model.contains("google_sdk") || model.contains("Emulator") ||
            model.contains("Android SDK built for x86")) {
            return true
        }

        val manufacturer = Build.MANUFACTURER
        if (manufacturer.contains("Genymotion") || manufacturer.contains("unknown") ||
            manufacturer.contains("Google")) {
            return true
        }

        val brand = Build.BRAND
        if (brand.startsWith("generic") || brand.startsWith("generic_")) {
            return true
        }

        val device = Build.DEVICE
        if (device.startsWith("generic") || device.startsWith("emulator")) {
            return true
        }

        val product = Build.PRODUCT
        if (product.contains("sdk") || product.contains("google_sdk") ||
            product.contains("sdk_google") || product.contains("sdk_x86") ||
            product.contains("vbox86p") || product.contains("emulator") ||
            product.contains("simulator")) {
            return true
        }

        val hardware = Build.HARDWARE
        if (hardware.contains("goldfish") || hardware.contains("ranchu") ||
            hardware.contains("vbox86")) {
            return true
        }

        return false
    }

    private fun checkEmulatorFiles(): Boolean {
        val emulatorFiles = arrayOf(
            "/dev/socket/qemud", "/dev/qemu_pipe",
            "/system/lib/libc_malloc_debug_qemu.so", "/sys/qemu_trace",
            "/system/bin/qemu-props", "/dev/socket/genyd",
            "/dev/socket/baseband_genyd"
        )
        return emulatorFiles.any { File(it).exists() }
    }

    private fun checkOperatorName(context: Context): Boolean {
        return try {
            val tm = context.getSystemService(Context.TELEPHONY_SERVICE) as? TelephonyManager
            val operatorName = tm?.networkOperatorName ?: ""
            operatorName.lowercase() == "android" || TextUtils.isEmpty(operatorName)
        } catch (e: Exception) {
            false
        }
    }

    private fun checkSystemProperties(): Boolean {
        return try {
            val cpuInfo = File("/proc/cpuinfo")
            if (cpuInfo.exists()) {
                val inputStream = FileInputStream(cpuInfo)
                val buffer = ByteArray(1024)
                val length = inputStream.read(buffer)
                inputStream.close()

                val content = String(buffer, 0, length)
                content.contains("goldfish") ||
                        (content.contains("intel") && content.contains("x86"))
            } else {
                false
            }
        } catch (e: Exception) {
            false
        }
    }

    /**
     * Applique la remédiation en cas de menace détectée
     */
    private fun applyRemediation(context: Context) {
        Log.e(TAG, "⚠️ MENACE DÉTECTÉE ! Fermeture de l'application...")

        Toast.makeText(
            context,
            "⚠️ Environnement non sécurisé détecté",
            Toast.LENGTH_LONG
        ).show()

        Thread.sleep(1000)

        Process.killProcess(Process.myPid())
        exitProcess(1)
    }
}