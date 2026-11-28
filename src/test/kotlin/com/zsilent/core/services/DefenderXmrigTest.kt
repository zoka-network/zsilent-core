package com.zsilent.core.services

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class DefenderXmrigTest {
    @Test
    fun readsTheScriptLine() {
        val line = """{"threatId":2147978346,"name":"Trojan:Win64/HashvaultMiner.A","epochSeconds":1795486434,""" +
            """"path":"C:\\Users\\miner\\Desktop\\xmrig-6.25.0\\xmrig.exe","allowed":true}"""
        val detection = DefenderXmrig.parseDetection("\r\n$line\r\n")
        assertEquals(2147978346L, detection?.threatId)
        assertEquals("Trojan:Win64/HashvaultMiner.A", detection?.name)
        assertEquals(1795486434L, detection?.epochSeconds)
        assertEquals("C:\\Users\\miner\\Desktop\\xmrig-6.25.0\\xmrig.exe", detection?.path)
        assertEquals(true, detection?.allowed)
    }

    @Test
    fun nothingDetectedIsNull() {
        assertNull(DefenderXmrig.parseDetection(""))
        assertNull(DefenderXmrig.parseDetection("Get-MpThreatDetection : not available"))
    }

    // ZSilent nunca cambia Defender: un permiso vale para toda la PC y lo da
    // el usuario. El script solo puede leer.
    @Test
    fun theScriptNeverChangesDefender() {
        val script = DefenderXmrig.script
        assertTrue(script.contains("Get-MpThreatDetection"), "the script resource is missing")
        for (writer in listOf("Add-Mp", "Set-Mp", "Remove-Mp", "MpCmdRun", "Update-Mp", "Start-Mp")) {
            assertFalse(script.contains(writer, ignoreCase = true), "defender-xmrig.ps1 must not call $writer")
        }
    }

    // En Windows corre de verdad: lo que encuentre (si encuentra algo) es un xmrig.exe.
    @Test
    fun aRealQueryOnlyReportsXmrig() {
        if (!DefenderXmrig.supported) return
        val detection = DefenderXmrig.lastDetection(withinHours = 24 * 30) ?: return
        assertTrue(detection.path.endsWith("\\xmrig.exe", ignoreCase = true), detection.path)
        assertTrue(detection.threatId > 0)
    }
}
