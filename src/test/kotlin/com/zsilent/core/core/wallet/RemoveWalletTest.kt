package com.zsilent.core.core.wallet

import java.io.File
import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class RemoveWalletTest {
    private fun folder(vararg names: String): File {
        val dir = Files.createTempDirectory("zsilent-wallets").toFile()
        names.forEach { File(dir, it).writeText("fixture") }
        return dir
    }

    @Test
    fun removing_a_wallet_deletes_it_and_its_files_and_nothing_else() {
        val dir = folder(
            "desarrollo.json",
            "desarrollo.json.light",
            "desarrollo.json.stark-pending",
            "desarrollo.json.stark-lock",
            // Other wallets, whose names only look alike.
            "desarrollo.json2.json",
            "desarrollo.backup.json",
            "desarrollo2.json",
            "operaciones.json",
            "operaciones.json.light",
        )
        try {
            assertEquals(4, removeWalletFiles(dir, "desarrollo"))
            assertEquals(
                listOf(
                    "desarrollo.backup.json",
                    "desarrollo.json2.json",
                    "desarrollo2.json",
                    "operaciones.json",
                    "operaciones.json.light",
                ),
                dir.list()!!.sorted()
            )
        } finally {
            dir.deleteRecursively()
        }
    }

    @Test
    fun a_name_that_is_not_a_wallet_name_or_not_here_is_refused() {
        val dir = folder("operaciones.json")
        val outside = File(dir.parentFile, "${dir.name}-outside.json").apply { writeText("fixture") }
        try {
            for (name in listOf("", ".operaciones", "../${dir.name}-outside", "a/b", "a\\b", "x".repeat(65))) {
                assertFailsWith<IllegalArgumentException>(name) { removeWalletFiles(dir, name) }
            }
            assertFailsWith<IllegalArgumentException> { removeWalletFiles(dir, "desarrollo") }
            assertTrue(outside.exists())
            assertTrue(File(dir, "operaciones.json").exists())
        } finally {
            outside.delete()
            dir.deleteRecursively()
        }
    }

    @Test
    fun clearing_all_data_reaches_the_quantic_wallets_folder() {
        val root = File("data-root")
        val folders = localWalletFolders(root, "testnet").map { it.invariantSeparatorsPath }
        assertEquals("data-root/.zoka/quantic-testnet-v3/wallets", folders.first())
        assertTrue("data-root/.zoka/testnet/wallets" in folders)
        assertFalse(folders.any { it.endsWith(".zoka/wallets") })
    }
}
