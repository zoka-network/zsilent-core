package com.zsilent.core.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.PowerSettingsNew
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.zsilent.core.config.ZokaNetworkConfig
import com.zsilent.core.models.ServiceStatus
import com.zsilent.core.services.DefenderXmrig
import com.zsilent.core.services.XmrigDetection
import com.zsilent.core.ui.ZSilentAppState
import com.zsilent.core.ui.ZSilentUiState
import com.zsilent.core.ui.components.CopyButton
import com.zsilent.core.ui.components.HintText
import com.zsilent.core.ui.components.KeyValueRow
import com.zsilent.core.ui.components.Panel
import com.zsilent.core.ui.components.Pill
import com.zsilent.core.ui.components.StatusCard
import com.zsilent.core.ui.components.ThinDivider
import com.zsilent.core.ui.components.ZButton
import com.zsilent.core.ui.components.ZButtonSize
import com.zsilent.core.ui.components.ZButtonText
import com.zsilent.core.ui.components.ZButtonVariant
import com.zsilent.core.ui.components.ZTone
import com.zsilent.core.ui.onboarding.NoirScreenShell
import com.zsilent.core.ui.theme.ZTheme
import java.net.Inet4Address
import java.net.NetworkInterface
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext

/**
 * Stratum: XMRig, u otro minero `rx/0`, mina contra el nodo de esta PC.
 *
 * El servidor es del nodo (`--stratum`, docs/QUANTIC-POOL-DE-MINERIA.md en el
 * repo del nodo): cada bloque que encuentra un minero le paga a la dirección
 * con la que entra. ZSilent lo enciende, muestra lo que informa el nodo y arma
 * la línea de XMRig. No trae ni lanza XMRig: es un programa aparte, y los
 * antivirus lo tratan como minero.
 */
@Composable
fun StratumScreen(ui: ZSilentUiState, appState: ZSilentAppState) {
    val state = stratumScreenState(ui)
    val shortAddress = ui.wallets.firstOrNull { it.address == ui.activeWalletAddress }
        ?.shortAddress
        ?.takeIf { it.isNotBlank() }
    LaunchedEffect(shortAddress, ui.localRpcOnline) {
        if (shortAddress != null && ui.localRpcOnline) appState.refreshShortAddressPublished()
    }
    // Si Defender frenó a XMRig: se mira cada 20 s mientras el Stratum está
    // encendido y esta pantalla abierta. Solo lee Defender.
    var detection by remember { mutableStateOf<XmrigDetection?>(null) }
    LaunchedEffect(ui.stratumEnabled) {
        if (!ui.stratumEnabled || !DefenderXmrig.supported) {
            detection = null
            return@LaunchedEffect
        }
        while (isActive) {
            detection = withContext(Dispatchers.IO) { DefenderXmrig.lastDetection() }
            delay(20_000)
        }
    }

    NoirScreenShell(
        eyebrow = "Mining",
        title = "Stratum for XMRig",
        subtitle = "Let XMRig mine against your own node. Every block a miner finds pays the address it logs in with."
    ) {
        StratumStateBanner(ui, state, appState)
        // Con XMRig conectado no hay nada que avisar.
        detection?.takeIf { (ui.stratum?.miners ?: 0) == 0 }?.let { DefenderNotice(it) }

        val status = ui.stratum
        Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(1.dp)) {
            StatusCard("Miners", (status?.miners ?: 0).toString(), "connected now", Modifier.weight(1f))
            StatusCard(
                "Shares",
                (status?.acceptedShares ?: 0).toString(),
                "${status?.rejectedShares ?: 0} rejected",
                Modifier.weight(1f)
            )
            StatusCard("Blocks", (status?.blocksFound ?: 0).toString(), "found since the node started", Modifier.weight(1f))
            StatusCard(
                "Port",
                ZokaNetworkConfig.StratumPort.toString(),
                if (ui.stratumAllowLan) "this PC + local network" else "this PC only",
                Modifier.weight(1f)
            )
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(ZTheme.spacing.gap)) {
            ConnectXmrigPanel(
                ui = ui,
                shortAddress = shortAddress,
                onPublish = appState::publishActiveAddress,
                modifier = Modifier.weight(1f)
            )
            Panel(title = "Before you start", meta = "read once", modifier = Modifier.weight(1f)) {
                HintText(
                    "XMRig is a separate program, published at xmrig.com. ZSilent does not include it " +
                        "and never starts it."
                )
                HintText(
                    "Antivirus programs, Windows Defender included, flag CPU miners such as XMRig as a " +
                        "threat and stop them. Whether to allow it is your call: if Defender stops XMRig, " +
                        "this screen says so and opens Windows Security for you. ZSilent never changes " +
                        "your antivirus."
                )
                HintText(
                    "This is solo mining through your node, not a shared pool: a block pays its whole " +
                        "reward to the miner that found it, and nothing is split."
                )
                HintText(
                    "The testnet has no built-in miner: XMRig through this Stratum is how a block gets " +
                        "found. A block reward matures after 60 confirmations."
                )
            }
        }
    }
}

/** Lo que se lee de un vistazo arriba de todo. */
internal enum class StratumScreenState(val label: String) {
    Off("OFF"),
    Waiting("WAITING"),
    Starting("STARTING"),
    NotListening("NOT LISTENING"),
    Ready("READY"),
    Mining("MINING"),
}

internal fun stratumScreenState(ui: ZSilentUiState): StratumScreenState {
    val nodeOnline = ui.nodeStatus == ServiceStatus.Online && ui.localRpcOnline
    val status = ui.stratum
    return when {
        !ui.stratumEnabled -> StratumScreenState.Off
        !nodeOnline || status == null -> StratumScreenState.Waiting
        !status.listening.isNullOrBlank() ->
            if (status.miners > 0) StratumScreenState.Mining else StratumScreenState.Ready
        // El nodo lo abre al final de su arranque, cerca de un minuto después:
        // hasta entonces no es una falla, y un cartel rojo mandaba a buscarla.
        !status.configured.isNullOrBlank() && status.error.isNullOrBlank() -> StratumScreenState.Starting
        else -> StratumScreenState.NotListening
    }
}

@Composable
private fun StratumStateBanner(ui: ZSilentUiState, state: StratumScreenState, appState: ZSilentAppState) {
    val tint = when (state) {
        StratumScreenState.Mining -> ZTheme.semantics.success
        StratumScreenState.Waiting, StratumScreenState.Starting, StratumScreenState.Ready -> ZTheme.semantics.warning
        StratumScreenState.NotListening -> ZTheme.semantics.danger
        StratumScreenState.Off -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val nodeChangingState = ui.nodeStatus == ServiceStatus.Starting || ui.nodeStatus == ServiceStatus.Stopping

    Panel(title = "Stratum server", meta = state.label.lowercase()) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(state.label, style = ZTheme.text.monoDisplay, color = tint)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Pill(
                        "node ${if (ui.localRpcOnline) "online" else "offline"}",
                        if (ui.localRpcOnline) ZTone.On else ZTone.Off
                    )
                    Pill(
                        when {
                            !ui.stratum?.listening.isNullOrBlank() -> "listening ${ui.stratum?.listening}"
                            state == StratumScreenState.Starting -> "starting"
                            else -> "not listening"
                        },
                        when {
                            !ui.stratum?.listening.isNullOrBlank() -> ZTone.On
                            state == StratumScreenState.Starting -> ZTone.Warn
                            else -> ZTone.Off
                        }
                    )
                    Pill("rx/0", ZTone.Info)
                }
            }
            ZButton(
                onClick = { appState.setStratumEnabled(!ui.stratumEnabled) },
                variant = if (ui.stratumEnabled) ZButtonVariant.Danger else ZButtonVariant.Accent,
                enabled = !nodeChangingState,
            ) {
                Icon(Icons.Outlined.PowerSettingsNew, null, modifier = Modifier.size(14.dp))
                ZButtonText(if (ui.stratumEnabled) "Turn off" else "Turn on")
            }
        }
        ToggleRow("Accept miners from my local network", ui.stratumAllowLan) { appState.setStratumAllowLan(it) }
        HintText(
            when (state) {
                StratumScreenState.Off ->
                    "Off. Turning it on restarts the node with the Stratum open on port " +
                        "${ZokaNetworkConfig.StratumPort}; solo mining comes back on if it was on."
                StratumScreenState.Waiting -> "On. The Stratum opens when the node is online."
                StratumScreenState.Starting ->
                    "The node is finishing its startup. The Stratum opens on port " +
                        "${ZokaNetworkConfig.StratumPort} in about a minute."
                StratumScreenState.NotListening -> ui.stratum?.error?.takeIf { it.isNotBlank() }
                    ?.let { "The node could not open the Stratum: $it" }
                    ?: ("The node is running without the Stratum: it is older than 3.0.2, or it " +
                        "did not get the option. Check Logs.")
                // El nodo no le da trabajo a XMRig hasta estar al día (5.1.3):
                // mientras baja la cadena, XMRig ve el motivo y reintenta.
                StratumScreenState.Ready -> if (ui.networkSynced || ui.networkHeight <= 0) {
                    "Listening. Start XMRig with the line below."
                } else {
                    "Listening. The node is still downloading the chain (block ${ui.chainHeight} of " +
                        "${ui.networkHeight}): XMRig gets work as soon as it is in step with the network."
                }
                StratumScreenState.Mining -> "XMRig is connected and mining against your node."
            }
        )
        if (ui.stratumAllowLan) {
            HintText(
                "Open to your local network: other PCs connect to this PC's local address. The first " +
                    "time, Windows asks whether zoka.exe may accept connections; allow private networks only."
            )
        }
    }
}

/**
 * Windows Defender frenó a XMRig: qué, cuándo y desde qué archivo, y un botón
 * que abre Seguridad de Windows en el historial de protección. El permiso lo
 * da el usuario allí; ZSilent nunca cambia Defender.
 */
@Composable
internal fun DefenderNotice(detection: XmrigDetection) {
    val time = remember(detection.epochSeconds) {
        DateTimeFormatter.ofPattern("HH:mm")
            .withZone(ZoneId.systemDefault())
            .format(Instant.ofEpochSecond(detection.epochSeconds))
    }
    val threat = detection.name.takeIf { it.isNotBlank() }?.let { " ($it)" }.orEmpty()
    Panel(title = "Windows Defender stopped XMRig", meta = "at $time") {
        if (detection.allowed) {
            Pill("allowed", ZTone.On)
            HintText(
                "You allowed it. Start XMRig again with the line below; this notice goes away when it " +
                    "connects."
            )
        } else {
            HintText("Windows Defender stopped XMRig$threat at $time. It treats every CPU miner as a threat.")
            if (detection.path.isNotBlank()) KeyValueRow("File", detection.path)
            HintText(
                "If this is the copy you got from XMRig's official releases, allow it: open the XMRig " +
                    "entry in Protection history and choose Actions > Allow on device (or Allow). If it " +
                    "only offers Restore, restore it, then choose Allow on device in the new entry that " +
                    "appears."
            )
            ZButton(onClick = { DefenderXmrig.openProtectionHistory() }, variant = ZButtonVariant.Accent) {
                ZButtonText("Open Windows Security")
            }
            HintText(
                "ZSilent never changes your antivirus: the permission is yours, and it applies to that " +
                    "detection on the whole computer. To undo it: Virus & threat protection > Allowed " +
                    "threats > Don't allow."
            )
        }
    }
}

@Composable
private fun ConnectXmrigPanel(
    ui: ZSilentUiState,
    shortAddress: String?,
    onPublish: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val published = ui.activeShortAddressPublished == true
    // Con la corta publicada, el minero cobra exactamente a esta wallet. Sin
    // publicar, "x" no es una dirección y el nodo le paga a la suya, que es la
    // de la wallet activa cuando arrancó.
    val login = if (published && shortAddress != null) shortAddress else "x"
    val lanAddresses = remember(ui.stratumAllowLan) {
        if (ui.stratumAllowLan) localLanAddresses() else emptyList()
    }

    Panel(title = "Connect XMRig", meta = "same PC", modifier = modifier) {
        XmrigCommand(xmrigCommandLine("127.0.0.1", login))
        if (published) {
            HintText("Blocks pay the active wallet: XMRig logs in with its ${ZokaNetworkConfig.ShortAddressName}.")
        } else {
            HintText(
                "With \"-u x\" blocks pay the address the node mines to. Publish the active wallet's " +
                    "${ZokaNetworkConfig.ShortAddressName} to log in with it instead."
            )
            if (shortAddress != null) {
                ZButton(
                    onClick = onPublish,
                    variant = ZButtonVariant.Outline,
                    size = ZButtonSize.Small,
                    enabled = ui.localRpcOnline && !ui.addressPublishBusy,
                ) {
                    ZButtonText(if (ui.addressPublishBusy) "Publishing…" else "Publish ${ZokaNetworkConfig.ShortAddressName}")
                }
            }
        }
        if (lanAddresses.isNotEmpty()) {
            ThinDivider()
            Text("From another PC", style = ZTheme.text.eyebrow, color = MaterialTheme.colorScheme.onSurfaceVariant)
            lanAddresses.forEach { host -> KeyValueRow("This PC", "$host:${ZokaNetworkConfig.StratumPort}") }
            XmrigCommand(xmrigCommandLine(lanAddresses.first(), login))
        }
    }
}

@Composable
private fun XmrigCommand(command: String) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(
            Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceContainerHigh, MaterialTheme.shapes.small)
                .padding(12.dp)
        ) {
            SelectionContainer {
                Text(command, style = ZTheme.text.mono, color = MaterialTheme.colorScheme.onSurface)
            }
        }
        CopyButton(command, label = "Copy command")
    }
}

/** La línea de XMRig contra el Stratum de este nodo. */
internal fun xmrigCommandLine(host: String, login: String): String =
    "xmrig -o $host:${ZokaNetworkConfig.StratumPort} -u $login -p x -a rx/0"

/** Las direcciones IPv4 de esta PC en la red local (para minar desde otra PC). */
private fun localLanAddresses(): List<String> = runCatching {
    NetworkInterface.getNetworkInterfaces().toList()
        .filter { it.isUp && !it.isLoopback && !it.isVirtual }
        .flatMap { it.inetAddresses.toList() }
        .filterIsInstance<Inet4Address>()
        .filter { it.isSiteLocalAddress }
        .map { it.hostAddress }
        .distinct()
}.getOrDefault(emptyList())
