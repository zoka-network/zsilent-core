package com.zsilent.core.services

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.File
import java.util.concurrent.TimeUnit

/** Una detección de Windows Defender sobre un `xmrig.exe`. */
@Serializable
data class XmrigDetection(
    val threatId: Long,
    val name: String = "",
    val epochSeconds: Long,
    val path: String = "",
    val allowed: Boolean = false,
)

/**
 * Windows Defender y XMRig. ZSilent no trae ni arranca XMRig, pero si Defender
 * lo frena (lo trata como troyano), la pantalla Stratum lo explica y abre
 * Seguridad de Windows para que el usuario lo permita.
 *
 * Solo LEE Defender (`defender-xmrig.ps1`). Un permiso vale para esa detección
 * en toda la PC: lo da el usuario, nunca ZSilent, y Microsoft marca a los
 * programas que cambian Defender. A XMRig se lo reconoce por su archivo
 * (`xmrig.exe`, frenado como proceso o borrado como archivo), nunca por el
 * nombre de la amenaza: un minero escondido con otro nombre no pasa por XMRig.
 */
object DefenderXmrig {
    private val json = Json { ignoreUnknownKeys = true }

    val supported: Boolean = System.getProperty("os.name").orEmpty().startsWith("Windows")

    /** El script que lee Defender. */
    internal val script: String by lazy {
        DefenderXmrig::class.java.getResourceAsStream("/defender-xmrig.ps1")
            ?.use { it.readBytes().toString(Charsets.UTF_8) }
            .orEmpty()
    }

    /** La última detección de XMRig de las últimas [withinHours] horas, o null. Bloquea: llamar fuera de la UI. */
    fun lastDetection(withinHours: Int = 6): XmrigDetection? {
        if (!supported || script.isBlank()) return null
        val output = runPowerShell("\$hours = $withinHours\n$script") ?: return null
        return parseDetection(output)
    }

    internal fun parseDetection(output: String): XmrigDetection? {
        val line = output.lineSequence().map { it.trim() }.lastOrNull { it.startsWith("{") } ?: return null
        return runCatching { json.decodeFromString(XmrigDetection.serializer(), line) }.getOrNull()
    }

    /** Abre Seguridad de Windows en el historial de protección. */
    fun openProtectionHistory(): Boolean {
        if (!supported) return false
        return runCatching {
            ProcessBuilder(windowsTool("explorer.exe"), "windowsdefender://history").start()
            true
        }.getOrDefault(false)
    }

    private fun runPowerShell(command: String): String? = runCatching {
        val process = ProcessBuilder(
            windowsTool("System32\\WindowsPowerShell\\v1.0\\powershell.exe"),
            "-NoProfile", "-NonInteractive", "-Command", command
        )
            // Solo la salida: un error de PowerShell no se mezcla con el JSON.
            .redirectError(ProcessBuilder.Redirect.DISCARD)
            .start()
        process.outputStream.close()
        // La salida es una línea corta: cabe en el caño, así que primero se
        // espera (con tope, por si PowerShell se cuelga) y después se lee.
        if (!process.waitFor(30, TimeUnit.SECONDS)) {
            process.destroyForcibly()
            return null
        }
        process.inputStream.use { it.readBytes().toString(Charsets.UTF_8) }
    }.getOrNull()

    private fun windowsTool(relative: String): String {
        val root = System.getenv("SystemRoot")?.takeIf { it.isNotBlank() } ?: "C:\\Windows"
        return File(root, relative).absolutePath
    }
}
