package com.zsilent.core.ui.screens

import com.zsilent.core.models.PeerInfo
import com.zsilent.core.rpc.V2PeerList
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals

/** La tabla de pares: quién es cada uno, con lo que lista `GET /peers` (nodo 5.1.4). */
class PeerWhoTest {
    @Test
    fun seedsOthersAndPinnedPeers() {
        assertEquals("Zoka · seed2 · tip 12118", peerWho(PeerInfo(peerId = "8a", transport = "outbound", seed = "seed2", height = 12_118)))
        assertEquals("Not Zoka", peerWho(PeerInfo(peerId = "a7", transport = "inbound")))
        assertEquals("Not Zoka · tip 40", peerWho(PeerInfo(peerId = "e5", transport = "outbound", height = 40)))
        assertEquals("Pinned peer", peerWho(PeerInfo(peerId = "0b", transport = "outbound", seed = "pinned")))
    }

    @Test
    fun readsTheNodeList() {
        val json = """{"outbound":[{"id":"8aa5","height":12118,"seed":"seed2"},{"id":"e58b","height":null,"seed":null}],""" +
            """"inbound":[{"id":"a764","sessions":2,"seed":null}],"handshakes":1}"""
        val list = Json { ignoreUnknownKeys = true }.decodeFromString(V2PeerList.serializer(), json)
        assertEquals(listOf("8aa5", "e58b"), list.outbound.map { it.id })
        assertEquals("seed2", list.outbound[0].seed)
        assertEquals(null, list.outbound[1].height)
        assertEquals(2L, list.inbound[0].sessions)
        assertEquals(1L, list.handshakes)
    }
}
