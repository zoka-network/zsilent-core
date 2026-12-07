package com.zsilent.core.core.node

import com.zsilent.core.config.ZokaNetworkConfig
import com.zsilent.core.config.ZokaNetworkSettings
import com.zsilent.core.core.wallet.WalletService
import com.zsilent.core.core.wallet.ViewKeyScope
import com.zsilent.core.rpc.ZokaRpcClient
import com.zsilent.core.services.ZokaCli
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import java.io.File
import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * NodeController, WalletService y el cliente de la API contra un nodo v2 de
 * verdad (regtest), en una carpeta temporal y con la API en otro puerto que el
 * de siempre: lo que hace ZSilent al arrancar, pedir el saldo y publicar.
 *
 * Corre solo si `ZSILENT_V2_E2E_ZOKA` nombra un `zoka` compilado con
 * `--features quantic-pq`: una corrida normal de pruebas no levanta nodos.
 */
class V2NodeWalletE2ETest {
    private val zokaBin = System.getenv("ZSILENT_V2_E2E_ZOKA").orEmpty()

    @Test
    fun the_v2_node_starts_and_the_wallet_reads_its_chain() {
        if (zokaBin.isBlank()) return
        val home = Files.createTempDirectory("zsilent-v2-e2e").toFile()
        ZokaNetworkConfig.configure(
            ZokaNetworkSettings(
                network = "regtest",
                chainId = ZokaNetworkConfig.QUANTIC_REGTEST_CHAIN_ID,
                localRpcUrl = "http://127.0.0.1:19140"
            )
        )
        val cli = ZokaCli(
            zoka = File(zokaBin),
            zokahd = null,
            projectRoot = home,
            resourcesRoot = null,
            trustedSetupDir = null,
            dataRoot = home
        )
        val wallets = WalletService(cli)
        val node = NodeController(cli)
        val rpc = ZokaRpcClient(ZokaNetworkConfig.LocalRpcUrl)
        val password = "a1-segura"
        try {
            runBlocking {
                val alice = wallets.createWallet("alice", password.toCharArray(), 24)
                assertEquals(24, alice.recoveryPhrase.orEmpty().split(" ").size)
                assertTrue(ZokaNetworkConfig.isAddress(alice.address), alice.address)

                // En regtest el nodo mina enseguida el bloque 1, el premine.
                node.start(password = "", address = alice.address, network = "regtest")
                val status = withTimeout(90_000) {
                    var seen = runCatching { rpc.status() }.getOrNull()
                    while (seen == null || seen.height < 1) {
                        delay(500)
                        seen = runCatching { rpc.status() }.getOrNull()
                    }
                    seen
                }
                assertEquals(ZokaNetworkConfig.QUANTIC_REGTEST_CHAIN_ID, status.chainId)
                assertTrue(cli.nodeDescriptor("regtest").isFile)
                assertTrue(File(cli.networkDir("regtest"), "node/node.identity.secret").isFile)
                assertEquals("synced", rpc.syncStatus().status)
                assertEquals(1L, rpc.blockByHeight(1)?.height)
                assertEquals(5_000_000_000_000L, rpc.blockByHeight(1)?.rewardAtoms)

                val balance = wallets.balance(alice.address, password.toCharArray())
                assertEquals(5_000_000_000_000L, balance.balanceAtoms)
                val fee = wallets.estimateFee(alice.address, password.toCharArray(), "25")
                assertEquals("0.0002 ZKA", fee.fee)
                assertNull(fee.problem)
                val history = wallets.history(alice.address, password.toCharArray())
                assertEquals("coinbase", history.transactions.last().kind)
                assertEquals(1L, history.transactions.last().height)

                // The view key: Quantic's watch-only key, which cannot spend.
                val viewKey = wallets.exportViewKey(alice.address, password.toCharArray())
                assertTrue(viewKey.startsWith("zqregtestviewin2"))
                val fullViewKey = wallets.exportViewKey(alice.address, password.toCharArray(), scope = ViewKeyScope.Full)
                assertTrue(fullViewKey.startsWith("zqregtestview2"))
                assertEquals(alice.recoveryPhrase, wallets.exportSecrets(alice.address, password.toCharArray()).mnemonic)

                // La corta: el nodo no la conoce hasta que se publica.
                val listed = wallets.listWallets(password.toCharArray())
                val entry = listed.privateWallets.single()
                assertTrue(entry.unlocked)
                assertTrue(ZokaNetworkConfig.isShortAddress(entry.shortAddress), entry.shortAddress)
                assertNull(rpc.shortAddress(entry.shortAddress))
                assertEquals(entry.shortAddress, wallets.publishAddress(alice.address))
                assertEquals(alice.address, rpc.shortAddress(entry.shortAddress)?.address)
            }
        } finally {
            node.stop()
            rpc.close()
            ZokaNetworkConfig.configure(ZokaNetworkSettings())
        }
    }

    /**
     * Otro programa tiene el puerto de la API: el nodo de ZSilent se muda y
     * la app lo sigue, sin leer al otro.
     *
     * El 6/12/2026 fue el nodo atrasado de un exchange de prueba en el 9140.
     * Acá el otro programa es un servidor que contesta un `/status` falso.
     */
    @Test
    fun with_the_api_port_taken_the_node_moves_and_the_app_follows_it() {
        if (zokaBin.isBlank()) return
        val home = Files.createTempDirectory("zsilent-v2-e2e-port").toFile()
        val stranger = com.sun.net.httpserver.HttpServer.create(
            java.net.InetSocketAddress("127.0.0.1", 0), 0
        )
        stranger.createContext("/status") { exchange ->
            val body = """{"chain_id":"someone-else","height":65}""".toByteArray()
            exchange.sendResponseHeaders(200, body.size.toLong())
            exchange.responseBody.use { it.write(body) }
        }
        stranger.start()
        val taken = stranger.address.port
        ZokaNetworkConfig.configure(
            ZokaNetworkSettings(
                network = "regtest",
                chainId = ZokaNetworkConfig.QUANTIC_REGTEST_CHAIN_ID,
                localRpcUrl = "http://127.0.0.1:$taken"
            )
        )
        val cli = ZokaCli(
            zoka = File(zokaBin),
            zokahd = null,
            projectRoot = home,
            resourcesRoot = null,
            trustedSetupDir = null,
            dataRoot = home
        )
        val wallets = WalletService(cli)
        val node = NodeController(cli)
        // Como en la app: el cliente lee la dirección en cada pedido.
        val rpc = ZokaRpcClient { ZokaNetworkConfig.LocalRpcUrl }
        val password = "a1-segura"
        try {
            runBlocking {
                val alice = wallets.createWallet("alice", password.toCharArray(), 24)
                node.start(password = "", address = alice.address, network = "regtest")

                val moved = ZokaNetworkConfig.LocalRpcUrl
                val port = moved.substringAfterLast(':').toInt()
                assertTrue(port != taken, moved)
                assertEquals("http://127.0.0.1:$taken", ZokaNetworkConfig.ConfiguredLocalRpcUrl)
                val notice = node.apiNotice.value.orEmpty()
                assertTrue("Port $taken is in use by another program" in notice, notice)

                val status = withTimeout(90_000) {
                    var seen = runCatching { rpc.status() }.getOrNull()
                    while (seen == null || seen.height < 1) {
                        delay(500)
                        seen = runCatching { rpc.status() }.getOrNull()
                    }
                    seen
                }
                // Es el nodo de ZSilent, no el otro programa.
                assertEquals(ZokaNetworkConfig.QUANTIC_REGTEST_CHAIN_ID, status.chainId)
                assertTrue(node.ownsRunningProcess())
                // Las wallets también van al puerto nuevo.
                assertEquals(5_000_000_000_000L, wallets.balance(alice.address, password.toCharArray()).balanceAtoms)
                // Y el otro programa sigue ahí, sin tocar.
                val other = ZokaRpcClient("http://127.0.0.1:$taken")
                try {
                    assertEquals("someone-else", other.status().chainId)
                } finally {
                    other.close()
                }
            }
        } finally {
            node.stop()
            rpc.close()
            stranger.stop(0)
            ZokaNetworkConfig.useLocalRpcUrl(null)
            ZokaNetworkConfig.configure(ZokaNetworkSettings())
        }
    }
}
