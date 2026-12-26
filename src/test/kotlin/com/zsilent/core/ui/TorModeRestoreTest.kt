package com.zsilent.core.ui

import com.zsilent.core.core.storage.SetupStore
import com.zsilent.core.models.PersistedSetup
import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * Tor mode survives a restart (bug bounty report, 26/12/2026). Until 5.5.1
 * the start of ZSilent turned it off every time, so the node it starts before
 * login went out directly, with the PC's IP in view.
 *
 * `ZSilentAppState.start()` itself is not run here: it stops every managed
 * `zoka` process on the machine, including a ZSilent node that is running.
 */
class TorModeRestoreTest {

    @Test
    fun the_tor_mode_choice_is_saved_for_the_next_start() {
        val dir = Files.createTempDirectory("zsilent-tor-save")
        val store = SetupStore(dir.resolve("setup.json"))
        store.save(PersistedSetup(onboardingComplete = true, torEnabled = true))

        val loaded = assertNotNull(store.load())

        assertTrue(loaded.torEnabled)
    }

    @Test
    fun a_saved_tor_mode_comes_back_on() {
        assertTrue(restoredTorMode(saved = true, blockedReason = null))
    }

    @Test
    fun a_pc_that_can_no_longer_use_tor_keeps_it_off() {
        assertFalse(restoredTorMode(saved = true, blockedReason = "Tor is not installed with this copy of ZSilent."))
    }

    @Test
    fun tor_mode_off_stays_off() {
        assertFalse(restoredTorMode(saved = false, blockedReason = null))
    }

    @Test
    fun a_setup_from_before_tor_mode_keeps_it_off() {
        val dir = Files.createTempDirectory("zsilent-tor-old")
        val path = dir.resolve("setup.json")
        Files.writeString(path, """{ "onboardingComplete": true }""")

        val loaded = assertNotNull(SetupStore(path).load())

        assertFalse(restoredTorMode(loaded.torEnabled, blockedReason = null))
    }
}
