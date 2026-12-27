package com.zsilent.core.core.wallet

import com.zsilent.core.config.ZokaNetworkConfig
import com.zsilent.core.config.ZokaNetworkSettings
import com.zsilent.core.core.node.NodeController
import com.zsilent.core.rpc.ZokaRpcClient
import com.zsilent.core.services.ZokaCli
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import java.io.File
import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * End-to-end checks for the 26/12/2026 bug bounty wallet CLI fixes:
 * - `restore --addresses N` derives and scans all addresses from block 1
 * - `new-address` returns `history_note` only after the wallet has read the chain
 * - damaged/undecryptable `.light` refuses to open
 * - `new` / `restore` / `import-backup` refuse a leftover `.light` of another wallet
 *
 * Runs only when `ZSILENT_V2_E2E_ZOKA` (or `ZSILENT_ZOKA_BIN`) points to a
 * `zoka` binary built from `integracion-bb` with `--features quantic-pq`.
 */
class MultiAddressRestoreE2ETest {
    private val zokaBin = System.getenv("ZSILENT_V2_E2E_ZOKA")
        ?.takeIf { it.isNotBlank() }
        ?: System.getenv("ZSILENT_ZOKA_BIN").orEmpty()

    private fun makeCli(home: File) = ZokaCli(
        zoka = File(zokaBin),
        zokahd = null,
        projectRoot = home,
        resourcesRoot = null,
        trustedSetupDir = null,
        dataRoot = home
    )

    @Test
    fun restore_with_multiple_addresses_and_history_note() {
        if (zokaBin.isBlank()) return
        val home = Files.createTempDirectory("zsilent-zq12-node").toFile()
        val restoreHome = Files.createTempDirectory("zsilent-zq12-restore").toFile()
        ZokaNetworkConfig.configure(
            ZokaNetworkSettings(
                network = "regtest",
                chainId = ZokaNetworkConfig.QUANTIC_REGTEST_CHAIN_ID,
                localRpcUrl = "http://127.0.0.1:19145"
            )
        )
        val cli = makeCli(home)
        val wallets = WalletService(cli)
        val node = NodeController(cli)
        val rpc = ZokaRpcClient(ZokaNetworkConfig.LocalRpcUrl)
        val password = "test-password-1"
        try {
            runBlocking {
                val phrase = wallets.generateRecoveryPhrase(QUANTIC_SEED_WORDS)
                val alice = wallets.importFromSeed("alice", phrase.phrase.toCharArray(), password.toCharArray())
                // Before the chain is read, adding an address must not emit history_note.
                val secondBeforeSync = wallets.newReceiveAddress(alice.address, password.toCharArray())
                assertEquals(1, secondBeforeSync.address.index)
                assertNull(secondBeforeSync.historyNote)

                node.start(password = "", address = alice.address, network = "regtest")
                withTimeout(90_000) {
                    var seen = runCatching { rpc.status() }.getOrNull()
                    while (seen == null || seen.height < 1) {
                        delay(500)
                        seen = runCatching { rpc.status() }.getOrNull()
                    }
                }
                // Trigger a chain read so alice.json.light is created.
                wallets.balance(alice.address, password.toCharArray())

                // After reading the chain, new-address must return history_note mentioning --addresses 3.
                val thirdAfterSync = wallets.newReceiveAddress(alice.address, password.toCharArray())
                assertEquals(2, thirdAfterSync.address.index)
                val note = assertNotNull(thirdAfterSync.historyNote)
                assertTrue("--addresses 3" in note, note)

                // Restoring elsewhere with addresses=3 must recover all three addresses.
                val restoredWallets = WalletService(makeCli(restoreHome))
                val restored = restoredWallets.importFromSeed(
                    name = "alice-restored",
                    seed = phrase.phrase.toCharArray(),
                    password = password.toCharArray(),
                    addresses = 3
                )
                assertEquals(alice.address, restored.address)
                val listed = restoredWallets.receiveAddresses(restored.address, password.toCharArray())
                assertEquals(3, listed.size)
                assertEquals(secondBeforeSync.address.address, listed[1].address)
                assertEquals(thirdAfterSync.address.address, listed[2].address)
            }
        } finally {
            node.stop()
            rpc.close()
            ZokaNetworkConfig.configure(ZokaNetworkSettings())
            home.deleteRecursively()
            restoreHome.deleteRecursively()
        }
    }

    @Test
    fun damaged_and_leftover_light_states_fail_safely() {
        if (zokaBin.isBlank()) return
        val home = Files.createTempDirectory("zsilent-zq04b").toFile()
        ZokaNetworkConfig.configure(
            ZokaNetworkSettings(
                network = "regtest",
                chainId = ZokaNetworkConfig.QUANTIC_REGTEST_CHAIN_ID,
                localRpcUrl = "http://127.0.0.1:19146"
            )
        )
        val cli = makeCli(home)
        val wallets = WalletService(cli)
        val password = "test-password-1"
        try {
            runBlocking {
                val folder = walletsFolder(home, "regtest")
                val alicePhrase = wallets.generateRecoveryPhrase(QUANTIC_SEED_WORDS)
                val bobPhrase = wallets.generateRecoveryPhrase(QUANTIC_SEED_WORDS)
                val alice = wallets.importFromSeed("alice", alicePhrase.phrase.toCharArray(), password.toCharArray())
                val aliceLight = File(folder, "alice.json.light")
                aliceLight.writeBytes(ByteArray(64) { 0x42 })

                // Damaged/unreadable state must stop opening the wallet.
                val damagedErr = runCatching {
                    wallets.balance(alice.address, password.toCharArray())
                }.exceptionOrNull()?.message.orEmpty()
                assertFalse(damagedErr.isBlank(), "expected damaged .light error")
                assertEquals(WalletStateErrorKind.UnreadableState, classifyWalletStateError(damagedErr), damagedErr)

                // Leftover state from another wallet must block restore/new/import-backup with that name.
                val backup = File(home, "bob-backup.json").absolutePath
                val bob = wallets.importFromSeed("bob", bobPhrase.phrase.toCharArray(), password.toCharArray())
                wallets.exportEncryptedBackup(bob.address, backup, password.toCharArray())
                File(folder, "alice.json").delete()

                val restoreErr = runCatching {
                    wallets.importFromSeed("alice", bobPhrase.phrase.toCharArray(), password.toCharArray())
                }.exceptionOrNull()?.message.orEmpty()
                assertEquals(WalletStateErrorKind.LeftoverOtherWalletState, classifyWalletStateError(restoreErr), restoreErr)

                val importErr = runCatching {
                    wallets.restoreEncryptedBackup(backup, password.toCharArray(), importName = "alice")
                }.exceptionOrNull()?.message.orEmpty()
                assertEquals(WalletStateErrorKind.LeftoverOtherWalletState, classifyWalletStateError(importErr), importErr)
            }
        } finally {
            ZokaNetworkConfig.configure(ZokaNetworkSettings())
            home.deleteRecursively()
        }
    }
}
