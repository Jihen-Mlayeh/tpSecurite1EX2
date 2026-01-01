package com.example.mascot.security.detectors

import android.content.Context
import android.os.Build
import android.telephony.TelephonyManager
import android.text.TextUtils
import java.io.File
import java.io.FileInputStream

object EmulatorDetector {

    /**
     * Détecte si l'application tourne sur un émulateur
     */
    fun isEmulator(context: Context): Boolean {
        return checkBuildProperties() ||
                checkEmulatorFiles() ||
                checkOperatorName(context) ||
                checkSystemProperties()
    }

    /**
     * Vérifie les propriétés Build suspectes
     */
    private fun checkBuildProperties(): Boolean {
        val fingerprint = Build.FINGERPRINT
        if (fingerprint.startsWith("generic") ||
            fingerprint.startsWith("unknown") ||
            fingerprint.contains("test-keys") ||
            fingerprint.contains("emulator")) {
            return true
        }

        val model = Build.MODEL
        if (model.contains("google_sdk") ||
            model.contains("Emulator") ||
            model.contains("Android SDK built for x86")) {
            return true
        }

        val manufacturer = Build.MANUFACTURER
        if (manufacturer.contains("Genymotion") ||
            manufacturer.contains("unknown") ||
            manufacturer.contains("Google")) {
            return true
        }

        val brand = Build.BRAND
        if (brand.startsWith("generic") ||
            brand.startsWith("generic_")) {
            return true
        }

        val device = Build.DEVICE
        if (device.startsWith("generic") ||
            device.startsWith("emulator")) {
            return true
        }

        val product = Build.PRODUCT
        if (product.contains("sdk") ||
            product.contains("google_sdk") ||
            product.contains("sdk_google") ||
            product.contains("sdk_x86") ||
            product.contains("vbox86p") ||
            product.contains("emulator") ||
            product.contains("simulator")) {
            return true
        }

        val hardware = Build.HARDWARE
        if (hardware.contains("goldfish") ||
            hardware.contains("ranchu") ||
            hardware.contains("vbox86")) {
            return true
        }

        return false
    }

    /**
     * Vérifie la présence de fichiers spécifiques aux émulateurs
     */
    private fun checkEmulatorFiles(): Boolean {
        val emulatorFiles = arrayOf(
            "/dev/socket/qemud",
            "/dev/qemu_pipe",
            "/system/lib/libc_malloc_debug_qemu.so",
            "/sys/qemu_trace",
            "/system/bin/qemu-props",
            "/dev/socket/genyd",
            "/dev/socket/baseband_genyd"
        )

        return emulatorFiles.any { File(it).exists() }
    }

    /**
     * Vérifie l'opérateur réseau
     */
    private fun checkOperatorName(context: Context): Boolean {
        return try {
            val tm = context.getSystemService(Context.TELEPHONY_SERVICE) as? TelephonyManager
            val operatorName = tm?.networkOperatorName ?: ""
            operatorName.lowercase() == "android" || TextUtils.isEmpty(operatorName)
        } catch (e: Exception) {
            false
        }
    }

    /**
     * Vérifie les propriétés système via /proc/cpuinfo
     */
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
}