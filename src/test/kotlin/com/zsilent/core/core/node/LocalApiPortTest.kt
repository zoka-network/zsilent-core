package com.zsilent.core.core.node

import com.zsilent.core.config.ZokaNetworkConfig
import com.zsilent.core.rpc.ZokaRpcClient
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.ServerSocket
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * El nodo de ZSilent no se queda sin puerto ni lee uno ajeno.
 *
 * El 6/12/2026 el nodo de un exchange de prueba tomó el 9140 en la misma PC.
 * El de ZSilent se caía al no poder escuchar, y la pantalla mostraba la altura
 * del otro, atrasada, toda una noche.
 */
class LocalApiPortTest {

    @Test
    fun a_free_configured_port_is_used_as_is() {
        val choice = LocalApiPort.choose("http://127.0.0.1:9140/", isFree = { _, _ -> true })

        assertEquals("http://127.0.0.1:9140", choice.url)
        assertEquals("127.0.0.1:9140", choice.bind)
        assertFalse(choice.moved)
        assertNull(choice.notice)
    }

    @Test
    fun a_busy_port_moves_to_the_next_free_one_and_skips_tor_browser() {
        // Del 9140 al 9149 ocupados: el 9150 y el 9151 son del Tor Browser.
        val busy = (9140..9149).toSet()
        val choice = LocalApiPort.choose("http://127.0.0.1:9140", isFree = { _, port -> port !in busy })

        assertEquals("http://127.0.0.1:9152", choice.url)
        assertEquals(9140, choice.busyPort)
        assertTrue(choice.moved)
        val notice = choice.notice.orEmpty()
        assertTrue("Port 9140 is in use by another program" in notice, notice)
        assertTrue("127.0.0.1:9152" in notice, notice)
    }

    @Test
    fun with_the_whole_range_busy_the_system_picks_a_port() {
        val choice = LocalApiPort.choose(
            "http://127.0.0.1:9140",
            isFree = { _, _ -> false },
            anyFree = { 49_321 }
        )

        assertEquals("http://127.0.0.1:49321", choice.url)
        assertEquals(9140, choice.busyPort)
    }

    @Test
    fun an_address_it_cannot_read_is_left_alone() {
        val choice = LocalApiPort.choose("not a url", isFree = { _, _ -> false })

        assertEquals("not a url", choice.url)
        assertFalse(choice.moved)
    }

    @Test
    fun a_real_listener_on_loopback_is_seen_and_avoided() {
        ServerSocket(0, 50, InetAddress.getByName("127.0.0.1")).use { other ->
            val taken = other.localPort
            assertFalse(LocalApiPort.isFree("127.0.0.1", taken))

            val choice = LocalApiPort.choose("http://127.0.0.1:$taken")

            assertEquals(taken, choice.busyPort)
            val chosen = choice.url.substringAfterLast(':').toInt()
            assertNotEquals(taken, chosen)
            assertTrue(LocalApiPort.isFree("127.0.0.1", chosen))
        }
    }

    @Test
    fun a_program_listening_on_every_address_also_counts_as_busy() {
        // Escuchar en 0.0.0.0 puede no impedir escuchar en 127.0.0.1 en
        // Windows; la prueba de conexión lo ve igual.
        ServerSocket().use { other ->
            other.bind(InetSocketAddress("0.0.0.0", 0))
            assertFalse(LocalApiPort.isFree("127.0.0.1", other.localPort))
        }
    }

    @Test
    fun the_app_and_its_rpc_client_follow_the_node_to_its_new_port() {
        val configured = ZokaNetworkConfig.ConfiguredLocalRpcUrl
        val client = ZokaRpcClient { ZokaNetworkConfig.LocalRpcUrl }
        try {
            assertEquals(configured, client.baseUrl)

            ZokaNetworkConfig.useLocalRpcUrl("http://127.0.0.1:9141/")
            assertEquals("http://127.0.0.1:9141", ZokaNetworkConfig.LocalRpcUrl)
            assertEquals("http://127.0.0.1:9141", client.baseUrl)
            // El configurado no cambia: el próximo arranque vuelve a probarlo.
            assertEquals(configured, ZokaNetworkConfig.ConfiguredLocalRpcUrl)

            // Volver al configurado deja de mudarla.
            ZokaNetworkConfig.useLocalRpcUrl(configured)
            assertEquals(configured, ZokaNetworkConfig.LocalRpcUrl)
        } finally {
            ZokaNetworkConfig.useLocalRpcUrl(null)
            client.close()
        }
    }
}
