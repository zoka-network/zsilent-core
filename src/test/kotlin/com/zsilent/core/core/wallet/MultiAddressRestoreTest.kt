package com.zsilent.core.core.wallet

import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class MultiAddressRestoreTest {
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    @Test
    fun restore_args_omit_addresses_for_default_one() {
        val args = restoreOptionArgs(name = "main", phraseEnv = "ZSILENT_RECOVERY_PHRASE", addresses = 1)
        assertEquals(listOf("--name", "main", "--phrase-env", "ZSILENT_RECOVERY_PHRASE"), args)
        assertFalse("--addresses" in args)
    }

    @Test
    fun restore_args_pass_addresses_for_two_through_eight() {
        for (count in 2..MAX_RECEIVE_ADDRESSES) {
            val args = restoreOptionArgs(name = "main", phraseEnv = "ZSILENT_RECOVERY_PHRASE", addresses = count)
            assertEquals(
                listOf("--name", "main", "--phrase-env", "ZSILENT_RECOVERY_PHRASE", "--addresses", count.toString()),
                args
            )
        }
    }

    @Test
    fun restore_args_reject_out_of_range_counts() {
        assertFailsWith<IllegalArgumentException> {
            restoreOptionArgs(name = "main", phraseEnv = "ZSILENT_RECOVERY_PHRASE", addresses = 0)
        }
        assertFailsWith<IllegalArgumentException> {
            restoreOptionArgs(name = "main", phraseEnv = "ZSILENT_RECOVERY_PHRASE", addresses = MAX_RECEIVE_ADDRESSES + 1)
        }
    }

    @Test
    fun new_address_reply_decodes_history_note_when_present() {
        val note = "this wallet had already read the chain, so address 1 is read from now on: restore with --addresses 2"
        val raw = """{"name":"main","index":1,"address":"zqtest1full","short_address":"zqtest1short","published":true,"history_note":"$note"}"""
        val reply = json.decodeFromString<QwNewAddress>(raw)
        assertEquals(1, reply.index)
        assertTrue(reply.published)
        assertEquals(note, reply.historyNote)
    }

    @Test
    fun new_address_reply_allows_missing_history_note() {
        val raw = """{"name":"main","index":1,"address":"zqtest1full","short_address":"zqtest1short","published":false}"""
        val reply = json.decodeFromString<QwNewAddress>(raw)
        assertNull(reply.historyNote)
        assertFalse(reply.published)
    }
}
