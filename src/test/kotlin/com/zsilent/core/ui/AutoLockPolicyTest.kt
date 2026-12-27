package com.zsilent.core.ui

import com.zsilent.core.models.LocalWallet
import com.zsilent.core.models.MiningSnapshot
import com.zsilent.core.models.ServiceStatus
import com.zsilent.core.models.WalletBalance
import com.zsilent.core.models.WalletHistory
import com.zsilent.core.models.WalletHistoryEntry
import com.zsilent.core.core.wallet.ReceiveAddress
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Policy tests for inactivity auto-lock without calling `ZSilentAppState.start()`
 * (which terminates managed zoka processes on the host).
 */
class AutoLockPolicyTest {

    @Test
    fun auto_lock_triggers_after_timeout_even_when_services_run() {
        val now = 1_000_000L
        val lastActivity = now - 10 * 60_000L
        assertTrue(
            autoLockShouldLock(
                onboardingComplete = true,
                appLocked = false,
                autoLockMinutes = 10,
                lastActivityMillis = lastActivity,
                nowMillis = now
            )
        )
    }

    @Test
    fun auto_lock_waits_until_timeout_and_skips_when_disabled_or_locked() {
        val now = 1_000_000L
        assertFalse(
            autoLockShouldLock(
                onboardingComplete = true,
                appLocked = false,
                autoLockMinutes = 10,
                lastActivityMillis = now - 9 * 60_000L,
                nowMillis = now
            )
        )
        assertFalse(
            autoLockShouldLock(
                onboardingComplete = true,
                appLocked = false,
                autoLockMinutes = 0,
                lastActivityMillis = 0L,
                nowMillis = now
            )
        )
        assertFalse(
            autoLockShouldLock(
                onboardingComplete = true,
                appLocked = true,
                autoLockMinutes = 1,
                lastActivityMillis = 0L,
                nowMillis = now
            )
        )
        assertFalse(
            autoLockShouldLock(
                onboardingComplete = false,
                appLocked = false,
                autoLockMinutes = 1,
                lastActivityMillis = 0L,
                nowMillis = now
            )
        )
    }

    @Test
    fun auto_lock_clears_wallet_data_and_keeps_running_services() {
        val unlocked = ZSilentUiState(
            onboardingComplete = true,
            appLocked = false,
            sessionUnlocked = true,
            walletLocked = false,
            activeWalletName = "main",
            activeWalletAddress = "zqtest1addr",
            wallets = listOf(
                LocalWallet(
                    name = "main",
                    address = "zqtest1addr",
                    balanceAtoms = 50_000_000L,
                    balance = "50",
                    lockedBalanceAtoms = 5_000_000L,
                    lockedBalance = "5",
                    totalBalanceAtoms = 55_000_000L,
                    totalBalance = "55",
                    txCount = 3,
                    unlocked = true
                )
            ),
            walletBalance = WalletBalance(wallet = "main", balanceAtoms = 50_000_000L, balance = "50"),
            walletHistory = WalletHistory(
                wallet = "main",
                count = 1,
                transactions = listOf(WalletHistoryEntry(txHash = "abc", amountAtoms = 50_000_000L))
            ),
            receiveAddresses = listOf(ReceiveAddress(1, "zqtest1short1", "zqtest1full1")),
            receiveAddressesWallet = "zqtest1addr",
            receiveAddressHistoryNote = "history note",
            revealedRecoveryPhrase = "word1 word2",
            revealedViewKey = "zqtestview2secret",
            nodeStatus = ServiceStatus.Online,
            miningStatus = ServiceStatus.Online,
            localMiningEnabled = true,
            mining = MiningSnapshot(running = true, hashrateHps = 1200L),
            torStatus = ServiceStatus.Online
        )

        assertTrue(servicesRunning(unlocked))
        val msg = autoLockMessage(autoLockMinutes = 10, keepServicesRunning = true)
        assertTrue("kept active" in msg, msg)

        val locked = lockedUiState(unlocked, msg, stopServices = false)

        assertTrue(locked.appLocked)
        assertTrue(locked.walletLocked)
        assertFalse(locked.sessionUnlocked)
        assertEquals(msg, locked.lockMessage)
        assertNull(locked.walletBalance)
        assertTrue(locked.walletHistory.transactions.isEmpty())
        assertTrue(locked.receiveAddresses.isEmpty())
        assertEquals("", locked.receiveAddressesWallet)
        assertNull(locked.receiveAddressHistoryNote)
        assertNull(locked.revealedRecoveryPhrase)
        assertNull(locked.revealedViewKey)
        assertEquals(0L, locked.wallets.single().balanceAtoms)
        assertEquals("0", locked.wallets.single().balance)
        assertEquals(0, locked.wallets.single().txCount)
        assertFalse(locked.wallets.single().unlocked)

        // Running services stay untouched on inactivity lock.
        assertEquals(ServiceStatus.Online, locked.nodeStatus)
        assertEquals(ServiceStatus.Online, locked.miningStatus)
        assertTrue(locked.localMiningEnabled)
        assertTrue(locked.mining.running)
        assertEquals(1200L, locked.mining.hashrateHps)
        assertEquals(ServiceStatus.Online, locked.torStatus)
    }

    @Test
    fun manual_lock_stops_service_state_and_clears_wallet_data() {
        val unlocked = ZSilentUiState(
            onboardingComplete = true,
            appLocked = false,
            sessionUnlocked = true,
            walletLocked = false,
            activeWalletName = "main",
            nodeStatus = ServiceStatus.Online,
            miningStatus = ServiceStatus.Online,
            localMiningEnabled = true,
            mining = MiningSnapshot(running = true, hashrateHps = 900L),
            walletBalance = WalletBalance(wallet = "main", balanceAtoms = 10L, balance = "0.00001")
        )
        val locked = lockedUiState(unlocked, "Locked manually.", stopServices = true)
        assertTrue(locked.appLocked)
        assertFalse(locked.sessionUnlocked)
        assertNull(locked.walletBalance)
        assertEquals(ServiceStatus.Offline, locked.miningStatus)
        assertFalse(locked.localMiningEnabled)
        assertFalse(locked.mining.running)
        assertEquals(0L, locked.mining.hashrateHps)
    }
}
