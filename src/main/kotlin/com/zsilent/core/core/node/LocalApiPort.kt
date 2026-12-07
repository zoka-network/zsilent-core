package com.zsilent.core.core.node

import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.ServerSocket
import java.net.Socket
import java.net.URI

/**
 * Elige dónde escucha la API local del nodo que lanza ZSilent.
 *
 * El 9140 puede estar tomado por otro programa. El 6/12/2026 lo tomó el nodo
 * de un exchange de prueba en la misma PC. Hasta la 5.1.6, ZSilent lanzaba su
 * nodo igual en ese puerto. Ese nodo se caía al no poder escuchar, y la
 * pantalla mostraba lo que respondiera en el 9140: un nodo ajeno y atrasado,
 * toda una noche.
 *
 * Ahora, si el puerto configurado está ocupado, el nodo de ZSilent escucha en
 * el primer libre del 9141 al 9169, sin el 9150 y el 9151 del Tor Browser. Si
 * no hay ninguno libre, usa uno que elija el sistema. La app avisa, y solo lee
 * el nodo que lanzó ella.
 */
internal object LocalApiPort {
    /** Cuántos puertos siguientes al configurado se prueban. */
    private const val FALLBACK_SPAN = 29

    /** Puertos de otros programas conocidos: el Tor Browser usa el 9150 y el 9151. */
    private val AVOID = setOf(9150, 9151)

    /** Cuánto espera la prueba de conexión: en loopback alcanza de sobra. */
    private const val CONNECT_TIMEOUT_MS = 300

    data class Choice(
        /** La dirección que se le pasa al nodo y que lee la app (`http://host:puerto`). */
        val url: String,
        /** El puerto configurado que estaba ocupado, o `null` si se usó el configurado. */
        val busyPort: Int?
    ) {
        val moved: Boolean get() = busyPort != null

        /** `host:puerto`, como lo pide `--api`. */
        val bind: String get() = url.removePrefix("http://").trimEnd('/')

        /** El aviso para la pantalla, o `null` si no hizo falta mudarse. */
        val notice: String?
            get() = busyPort?.let { busy ->
                "Port $busy is in use by another program, so ZSilent's node listens on $bind. " +
                    "ZSilent reads only its own node; the other program keeps working."
            }
    }

    /**
     * El puerto para el nodo de ZSilent.
     *
     * [isFree] se puede cambiar en las pruebas; el de verdad prueba conectarse
     * y escuchar en ese puerto.
     */
    fun choose(
        configuredUrl: String,
        isFree: (String, Int) -> Boolean = ::isFree,
        anyFree: (String) -> Int? = ::anyFreePort
    ): Choice {
        val trimmed = configuredUrl.trim().trimEnd('/')
        val uri = runCatching { URI(trimmed) }.getOrNull()
        val host = uri?.host
        val port = uri?.port ?: -1
        // Una dirección que no se entiende se deja como está: el nodo dirá qué
        // le falta.
        if (host.isNullOrBlank() || port !in 1..65535) return Choice(trimmed, null)
        if (isFree(host, port)) return Choice(trimmed, null)
        val next = (port + 1..minOf(port + FALLBACK_SPAN, 65535))
            .filterNot { it in AVOID }
            .firstOrNull { isFree(host, it) }
            ?: anyFree(host)
            ?: return Choice(trimmed, null)
        return Choice("http://${hostPart(host)}:$next", port)
    }

    /**
     * Libre = nadie atiende ahí y este proceso puede escuchar ahí.
     *
     * Las dos pruebas hacen falta: la conexión ve a un programa que escucha en
     * 0.0.0.0, y el intento de escuchar ve un puerto tomado que no acepta
     * conexiones.
     */
    fun isFree(host: String, port: Int): Boolean {
        val address = runCatching { InetAddress.getByName(host) }.getOrNull() ?: return false
        val answers = runCatching {
            Socket().use { it.connect(InetSocketAddress(address, port), CONNECT_TIMEOUT_MS) }
            true
        }.getOrDefault(false)
        if (answers) return false
        return runCatching {
            ServerSocket().use { socket ->
                socket.reuseAddress = false
                socket.bind(InetSocketAddress(address, port))
            }
            true
        }.getOrDefault(false)
    }

    /** Un puerto que da el sistema, para cuando todo el rango está tomado. */
    private fun anyFreePort(host: String): Int? = runCatching {
        ServerSocket(0, 0, InetAddress.getByName(host)).use { it.localPort }
    }.getOrNull()

    /** Las direcciones IPv6 van entre corchetes en una URL. */
    private fun hostPart(host: String): String =
        if (host.contains(':') && !host.startsWith("[")) "[$host]" else host
}
