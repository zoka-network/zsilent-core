package com.zsilent.core.rpc

import com.zsilent.core.ui.screens.formatZkaExact
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * El panel de emisión del explorador necesita el tope y lo que falta: el nodo
 * Quantic solo manda `issued_atoms`, y sin el tope el panel decía que el nodo
 * no informaba nada.
 */
class NodeStatusSupplyTest {
    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun the_status_gives_emitted_max_and_left_to_mine() {
        val status = json.decodeFromString<V2Status>(
            """{"chain_id":"zoka-quantic-mainnet","height":27,"issued_atoms":5000216000000}"""
        )
        val stats = status.toStats()
        assertEquals(5_000_216_000_000L, stats.totalSupplyEmittedAtoms)
        assertEquals(23_000_000_000_000L, stats.maxSupplyAtoms)
        assertEquals(17_999_784_000_000L, stats.remainingSupplyAtoms)
    }

    @Test
    fun nothing_left_is_never_negative() {
        val stats = V2Status(issuedAtoms = QUANTIC_MAX_SUPPLY_ATOMS + 1).toStats()
        assertEquals(0L, stats.remainingSupplyAtoms)
    }

    @Test
    fun the_panel_figures_are_exact_without_trailing_zeros() {
        val format = ::formatZkaExact
        assertEquals("23,000,000", format(QUANTIC_MAX_SUPPLY_ATOMS))
        assertEquals("5,000,312", format(5_000_312_000_000L))
        assertEquals("5,000,216.0042", format(5_000_216_004_200L))
        assertEquals("0.000001", format(1L))
        assertEquals("0", format(0L))
    }
}
