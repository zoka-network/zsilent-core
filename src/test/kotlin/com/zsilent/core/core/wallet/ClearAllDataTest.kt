package com.zsilent.core.core.wallet

import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ClearAllDataTest {
    @Test
    fun clearing_all_data_reaches_the_quantic_wallets_folder() {
        val root = File("data-root")
        val folders = localWalletFolders(root, "testnet").map { it.invariantSeparatorsPath }
        assertEquals("data-root/.zoka/quantic-testnet-v3/wallets", folders.first())
        assertTrue("data-root/.zoka/testnet/wallets" in folders)
        assertFalse(folders.any { it.endsWith(".zoka/wallets") })
    }
}
