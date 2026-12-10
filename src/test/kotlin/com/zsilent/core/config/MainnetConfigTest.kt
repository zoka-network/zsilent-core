package com.zsilent.core.config

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * ZSilent (la de la mainnet): la build de `-Pzsilent.network=mainnet` le pone
 * `-Dzsilent.network=mainnet` y el manifiesto de la mainnet. Una app por red
 * (D3 de docs/HOJA-MAINNET.md del nodo).
 */
class MainnetConfigTest {
    // Los vectores fijos del nodo (zoka-pq-pool, integrated.rs): semilla [2; 32].
    private val plain = "ZQ2ywrjCmqnKp8qSKRny1NtswTYki31scU9nqPJCKZuvzHvpP4AHbwYzSNheS9c"
    private val coded = "ZQ2ywrjCmqnKp8qSKRny1NtswTYki31scU9nqPJCKZuvzHvpP4AHbwYzX6arr8v"
    private val testnetShort = "zqtest22m1iDEYKpaemBFZMVj2k1SAzEV9BGL1uFXRZVABUrvAYuHQRbj"

    @Test
    fun the_mainnet_build_reads_its_own_chain_coin_addresses_folder_and_ports() {
        val root = kotlin.io.path.createTempDirectory("zsilent-mainnet").toFile()
        try {
            java.io.File(root, "docs").mkdirs()
            java.io.File(root, "docs/quantic-pq-mainnet-network.v1.json").writeText(
                """{"schema":"zoka-quantic-stark-network-v1","status":"pre-genesis",""" +
                    """"chain_id":"zoka-quantic-mainnet","seed_nodes":[]}"""
            )
            System.setProperty("zsilent.network", "mainnet")
            assertEquals("mainnet", ZokaNetworkConfig.buildNetwork())
            val settings = ZokaNetworkConfig.load(root)
            assertEquals("zoka-quantic-mainnet", settings.chainId)
            assertEquals("mainnet", settings.network)
            assertEquals("http://127.0.0.1:9240", settings.localRpcUrl)

            assertFalse(ZokaNetworkConfig.IsTestnet)
            assertEquals("Zoka Quantic · Mainnet", ZokaNetworkConfig.DisplayName)
            assertEquals("ZSilent", ZokaNetworkConfig.AppName)
            assertEquals("ZOKA", ZokaNetworkConfig.Ticker)
            assertEquals(".zoka/quantic-mainnet", ZokaNetworkConfig.dataDir())
            assertEquals(3334, ZokaNetworkConfig.StratumPort)
            assertEquals("address", ZokaNetworkConfig.ShortAddressName)
            assertEquals("full payment key", ZokaNetworkConfig.FullAddressName)

            // Una sola dirección pública, con o sin código: la larga es ZQKEY.
            assertEquals("ZQ", ZokaNetworkConfig.AddressPrefix)
            for (address in listOf(plain, coded)) {
                assertTrue(ZokaNetworkConfig.isRecipient(address), address)
                assertTrue(ZokaNetworkConfig.isShortAddress(address), address)
                // El memo deja lugar para un código: toda ZQ puede llevarlo.
                assertTrue(ZokaNetworkConfig.isIntegratedAddress(address), address)
                assertFalse(ZokaNetworkConfig.isAddress(address), "a public address is not a full one")
            }
            val full = "ZQKEY" + "2".repeat(1756)
            assertTrue(ZokaNetworkConfig.isAddress(full))
            assertFalse(ZokaNetworkConfig.isShortAddress(full))
            // La testnet no es de esta red, ni una ZQ con un carácter de menos.
            assertFalse(ZokaNetworkConfig.isRecipient(testnetShort))
            assertFalse(ZokaNetworkConfig.isRecipient(plain.dropLast(1)))
            assertFalse(ZokaNetworkConfig.isRecipient(plain.replace('2', '0')), "0 is not Base58")
        } finally {
            System.clearProperty("zsilent.network")
            ZokaNetworkConfig.configure(ZokaNetworkSettings())
            root.deleteRecursively()
        }
    }

    @Test
    fun the_testnet_build_is_as_before() {
        assertEquals("testnet", ZokaNetworkConfig.buildNetwork())
        assertEquals("ZSilent Testnet", ZokaNetworkConfig.AppName)
        assertEquals("ZKA", ZokaNetworkConfig.ticker("testnet"))
        assertEquals(3333, ZokaNetworkConfig.stratumPort("testnet"))
        assertEquals("http://127.0.0.1:9140", ZokaNetworkConfig.defaultLocalApi("testnet"))
        assertEquals("zqtest2", ZokaNetworkConfig.fullPrefix("testnet"))
        assertEquals("zoka-quantic-mainnet", ZokaNetworkConfig.QUANTIC_MAINNET_CHAIN_ID)
        assertEquals("mainnet", ZokaNetworkConfig.networkForChain(ZokaNetworkConfig.QUANTIC_MAINNET_CHAIN_ID))
    }
}
