package com.zsilent.core.core.wallet

import com.zsilent.core.config.ZokaNetworkConfig
import com.zsilent.core.config.ZokaNetworkSettings
import com.zsilent.core.services.ZokaCli
import kotlinx.coroutines.runBlocking
import java.io.File
import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

/**
 * The recovery phrase the onboarding shows must restore the wallet it makes.
 *
 * Until 5.5.1 the onboarding showed a phrase from `generate-phrase` and then
 * made the wallet with `new`, which draws a seed of its own: the phrase the
 * user wrote down restored another wallet (bug bounty report, 26/12/2026).
 * Now the wallet is made from that phrase, as here.
 *
 * Runs the real wallet engine, so only when `ZSILENT_ZOKA_BIN` names a zoka
 * binary. It works in temporary folders and never prints a phrase.
 */
class OnboardingPhraseTest {
    private val zokaBin = System.getenv("ZSILENT_ZOKA_BIN").orEmpty()

    private fun service(home: File) = WalletService(
        ZokaCli(
            zoka = File(zokaBin),
            zokahd = null,
            projectRoot = home,
            resourcesRoot = null,
            trustedSetupDir = null,
            dataRoot = home
        )
    )

    @Test
    fun the_phrase_shown_restores_the_wallet_the_onboarding_makes() {
        if (zokaBin.isBlank()) return
        ZokaNetworkConfig.configure(
            ZokaNetworkSettings(network = "testnet", chainId = ZokaNetworkConfig.QUANTIC_TESTNET_CHAIN_ID)
        )
        val app = Files.createTempDirectory("zsilent-onboarding").toFile()
        val elsewhere = Files.createTempDirectory("zsilent-restore").toFile()
        try {
            runBlocking {
                val wallets = service(app)
                // What the onboarding does: draw the phrase, show it, have it
                // confirmed, then make the wallet from it.
                val shown = wallets.generateRecoveryPhrase(24)
                assertEquals(24, shown.phrase.trim().split(Regex("\\s+")).size)
                val made = wallets.importFromSeed("main", shown.phrase.toCharArray(), "contrasena-de-prueba".toCharArray())

                // Later, on another computer, the user types the phrase in.
                val restored = service(elsewhere)
                    .importFromSeed("main", shown.phrase.toCharArray(), "otra-contrasena".toCharArray())
                assertEquals(made.address, restored.address, "the written phrase must restore the same wallet")

                // What 5.5.1 did: `new` draws another seed, which the shown
                // phrase does not restore.
                val drawnApart = wallets.createWallet("aparte", "contrasena-de-prueba".toCharArray(), 24)
                assertNotEquals(made.address, drawnApart.address)
                assertTrue(drawnApart.recoveryPhrase?.isNotBlank() == true)
            }
        } finally {
            app.deleteRecursively()
            elsewhere.deleteRecursively()
        }
    }
}
