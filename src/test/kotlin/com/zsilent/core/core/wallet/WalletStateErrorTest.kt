package com.zsilent.core.core.wallet

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class WalletStateErrorTest {

    @Test
    fun formats_undecryptable_or_damaged_light_state_with_windows_path() {
        val path = """C:\Users\Alice Smith\.zoka\quantic-testnet-v3\wallets\main.json.light"""
        val raw = "the wallet state $path cannot be used: it does not open with this wallet's key: it is damaged, or it is another wallet's. " +
            "It holds the notes of the payments not mined yet, so the wallet does not start over by itself"

        assertEquals(WalletStateErrorKind.UnreadableState, classifyWalletStateError(raw))
        val formatted = assertNotNull(formatWalletStateError(raw, action = "open"))
        assertTrue(path in formatted, formatted)
        assertTrue("does not open with this wallet's key" in formatted, formatted)
        assertTrue("will not start over by itself" in formatted, formatted)
        assertTrue("move it away" in formatted, formatted)
    }

    @Test
    fun formats_truncated_light_state() {
        val raw = "the wallet state /tmp/alice.json.light cannot be used: it is not a sealed wallet state, or it was cut short."
        assertEquals(WalletStateErrorKind.UnreadableState, classifyWalletStateError(raw))
        val formatted = assertNotNull(formatWalletStateError(raw))
        assertTrue("/tmp/alice.json.light" in formatted, formatted)
        assertTrue("truncated" in formatted, formatted)
    }

    @Test
    fun formats_leftover_other_wallet_state_with_windows_drive_colon() {
        val path = """C:\Users\Alice Smith\.zoka\quantic-testnet-v3\wallets\main.json.light"""
        val raw = "a wallet state of another wallet is left at $path: move it away (or put back that wallet's own file) before creating a wallet with this name"

        assertEquals(WalletStateErrorKind.LeftoverOtherWalletState, classifyWalletStateError(raw))
        val formatted = assertNotNull(formatWalletStateError(raw, action = "restore"))
        assertTrue(path in formatted, formatted)
        assertTrue("will not overwrite or delete it" in formatted, formatted)
        assertTrue("different wallet name" in formatted, formatted)
        assertTrue("restore" in formatted, formatted)
    }

    @Test
    fun formats_leftover_fewer_addresses_state() {
        val path = """C:\Users\Alice Smith\.zoka\quantic-testnet-v3\wallets\main.json.light"""
        val raw = "the wallet state left at $path read the chain for 1 address(es), not 3: once no payment of this wallet is waiting to be mined, move it away and restore again, so that every address is read from the start"

        assertEquals(WalletStateErrorKind.LeftoverFewerAddressesState, classifyWalletStateError(raw))
        val formatted = assertNotNull(formatWalletStateError(raw, action = "restore"))
        assertTrue(path in formatted, formatted)
        assertTrue("fewer addresses" in formatted, formatted)
        assertTrue("waiting to be mined" in formatted, formatted)
        assertTrue("will not overwrite or delete it" in formatted, formatted)
    }

    @Test
    fun ignores_unrelated_errors() {
        assertNull(classifyWalletStateError("incorrect password or corrupt wallet"))
        assertNull(formatWalletStateError("a wallet named main already exists"))
        assertNull(formatWalletStateError(null))
    }
}
