package com.zsilent.core.ui.screens

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material.icons.outlined.CurrencyExchange
import androidx.compose.material.icons.outlined.KeyboardDoubleArrowUp
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material.icons.outlined.DeleteForever
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Cancel
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Upload
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import com.zsilent.core.core.wallet.ViewKeyScope
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path as GraphicsPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zsilent.core.config.ZokaNetworkConfig
import com.zsilent.core.models.AppSection
import com.zsilent.core.models.LocalWallet
import com.zsilent.core.models.PeerInfo
import com.zsilent.core.models.SeedWordCount
import com.zsilent.core.models.SendResult
import com.zsilent.core.models.ServiceStatus
import com.zsilent.core.ui.ZSilentAppState
import com.zsilent.core.ui.ZSilentUiState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.ui.draw.alpha
import androidx.compose.material.icons.outlined.Palette
import com.zsilent.core.models.LogLevel
import com.zsilent.core.models.RuntimeLog
import com.zsilent.core.ui.components.Truncate
import com.zsilent.core.ui.components.CopyButton
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.material.icons.outlined.QrCode
import com.zsilent.core.ui.theme.ZTheme
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.PowerSettingsNew
import com.zsilent.core.ui.components.ZButton
import com.zsilent.core.ui.components.ZButtonVariant
import com.zsilent.core.ui.components.ZButtonSize
import com.zsilent.core.ui.components.ZButtonText
import com.zsilent.core.ui.components.Pill
import com.zsilent.core.ui.components.ZTone
import com.zsilent.core.ui.components.CopyIconButton
import com.zsilent.core.ui.components.CopyableKeyValueRow
import com.zsilent.core.ui.components.EmptyState
import com.zsilent.core.ui.components.ErrorText
import com.zsilent.core.ui.components.HintText
import com.zsilent.core.ui.components.KeyValueRow
import com.zsilent.core.ui.components.MonoText
import com.zsilent.core.ui.components.Panel
import com.zsilent.core.ui.components.SegmentedSelector
import com.zsilent.core.ui.components.ZLabel
import com.zsilent.core.ui.components.ZInput
import com.zsilent.core.ui.components.Stat
import com.zsilent.core.ui.components.PanelHeader
import com.zsilent.core.ui.components.PasswordField
import com.zsilent.core.ui.components.QrCode
import com.zsilent.core.ui.components.ScreenScaffold
import com.zsilent.core.ui.components.StatusCard
import com.zsilent.core.ui.components.StatusPill
import com.zsilent.core.ui.components.ThinDivider
import com.zsilent.core.ui.components.zFieldColors
import com.zsilent.core.ui.components.zButtonColors
import com.zsilent.core.ui.components.zPastelButtonColors
import com.zsilent.core.ui.components.zOutlinedButtonColors
import kotlinx.coroutines.delay
import java.nio.file.Path

private data class SyncSample(
    val height: Long,
    val progress: Double,
    val timestampMillis: Long
)

@Composable
private fun SessionReadyCard(
    title: String,
    ready: Boolean,
    detail: String,
    modifier: Modifier = Modifier
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            StatusPill(if (ready) "session unlocked" else "session locked", active = ready)
            Text(title, style = MaterialTheme.typography.labelMedium)
        }
        Text(
            detail,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun NetworkSyncPanel(ui: ZSilentUiState, modifier: Modifier = Modifier, onSyncNow: (() -> Unit)? = null) {
    val progress = (ui.syncProgressPercent / 100.0).toFloat().coerceIn(0f, 1f)
    val syncActive = ui.syncBusy || (!ui.networkSynced && (ui.rpcOnline || ui.localRpcOnline || ui.nodeStatus == ServiceStatus.Online))
    var pulse by remember { mutableStateOf(0) }
    var progressHistory by remember { mutableStateOf(seedMetricHistory(ui.syncProgressPercent, points = 36)) }
    var syncSamples by remember {
        mutableStateOf(
            listOf(
                SyncSample(
                    height = ui.chainHeight,
                    progress = ui.syncProgressPercent,
                    timestampMillis = System.currentTimeMillis()
                )
            )
        )
    }
    LaunchedEffect(syncActive) {
        while (syncActive) {
            delay(140)
            pulse = (pulse + 1) % 10_000
        }
    }
    LaunchedEffect(ui.chainHeight, ui.networkHeight, ui.syncProgressPercent, ui.syncBusy) {
        val now = System.currentTimeMillis()
        progressHistory = appendMetricSample(progressHistory, ui.syncProgressPercent, points = 36)
        val last = syncSamples.lastOrNull()
        if (last == null || last.height != ui.chainHeight || now - last.timestampMillis > 8_000L) {
            syncSamples = (syncSamples + SyncSample(ui.chainHeight, ui.syncProgressPercent, now)).takeLast(18)
        }
    }
    val etaLabel = syncEtaLabel(syncSamples, ui.syncRemainingBlocks, ui.networkSynced, ui.localRpcOnline)
    val speedLabel = syncSpeedLabel(syncSamples, ui.networkSynced)
    Panel(
        title = "Network sync",
        meta = if (ui.networkSynced) "ok synced" else if (ui.syncBusy) "importing" else if (ui.localRpcOnline) "syncing" else "offline",
        modifier = modifier
    ) {
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier.fillMaxWidth(),
            color = if (ui.networkSynced) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.28f)
        )
        Text(
            ui.syncStatusMessage,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        SyncMotionStrip(
            progress = progress,
            active = syncActive,
            pulse = pulse,
            modifier = Modifier
                .fillMaxWidth()
                .height(62.dp)
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                KeyValueRow("ETA", etaLabel)
                KeyValueRow("Speed", speedLabel)
                KeyValueRow("Wallet block", ui.chainHeight.toString())
                KeyValueRow("Network block", ui.networkHeight.toString())
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    "Progress line",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                SparklineChart(
                    samples = progressHistory,
                    color = if (ui.networkSynced) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                )
                KeyValueRow("Remaining", ui.syncRemainingBlocks.toString())
                KeyValueRow("Progress", "%.1f%%".format(ui.syncProgressPercent))
            }
        }
        Text(
            syncEncouragement(ui, syncSamples),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (onSyncNow != null) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                OutlinedButton(
                    colors = zOutlinedButtonColors(),
                    onClick = onSyncNow,
                    enabled = ui.rpcOnline &&
                        !ui.networkSynced &&
                        !ui.syncBusy &&
                        ui.nodeStatus == ServiceStatus.Offline &&
                        ui.miningStatus == ServiceStatus.Offline &&
                        !ui.mining.running,
                    shape = MaterialTheme.shapes.small,
                    contentPadding = SettingsButtonPadding
                ) {
                    Text(if (ui.syncBusy) "Syncing" else "Sync now")
                }
            }
        }
    }
}

@Composable
private fun SyncMotionStrip(
    progress: Float,
    active: Boolean,
    pulse: Int,
    modifier: Modifier = Modifier
) {
    val trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
    val accent = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
    val success = MaterialTheme.colorScheme.secondary
    Canvas(modifier) {
        val centerY = size.height * 0.54f
        val startX = 14f
        val endX = size.width - 14f
        val width = (endX - startX).coerceAtLeast(1f)
        val progressX = startX + width * progress.coerceIn(0f, 1f)
        drawLine(
            color = trackColor,
            start = Offset(startX, centerY),
            end = Offset(endX, centerY),
            strokeWidth = 4f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = if (progress >= 1f) success else accent.copy(alpha = 0.82f),
            start = Offset(startX, centerY),
            end = Offset(progressX, centerY),
            strokeWidth = 4f,
            cap = StrokeCap.Round
        )
        val phase = (pulse % 48) / 48f
        if (active) {
            repeat(4) { index ->
                val dotPhase = (phase + index * 0.18f) % 1f
                val dotX = startX + width * dotPhase
                drawCircle(
                    color = accent.copy(alpha = 0.20f + index * 0.12f),
                    radius = 4.5f + index,
                    center = Offset(dotX, centerY)
                )
            }
        }
        drawCircle(
            color = if (progress >= 1f) success else accent,
            radius = 7.5f,
            center = Offset(progressX, centerY)
        )
        drawCircle(
            color = trackColor,
            radius = 3.5f,
            center = Offset(startX, centerY)
        )
        drawCircle(
            color = if (progress >= 1f) success else trackColor,
            radius = 3.5f,
            center = Offset(endX, centerY)
        )
    }
}

@Composable
private fun SparklineChart(
    samples: List<Double>,
    color: Color,
    modifier: Modifier = Modifier
) {
    val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
    val mutedColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f)
    Box(modifier = modifier) {
        Canvas(Modifier.fillMaxSize()) {
            drawLine(
                color = gridColor,
                start = Offset(0f, size.height * 0.82f),
                end = Offset(size.width, size.height * 0.82f),
                strokeWidth = 1f
            )

            if (samples.size < 2) {
                drawLine(
                    color = mutedColor,
                    start = Offset(0f, size.height * 0.5f),
                    end = Offset(size.width, size.height * 0.5f),
                    strokeWidth = 1.2f
                )
                return@Canvas
            }

            val min = samples.minOrNull() ?: 0.0
            val max = samples.maxOrNull() ?: min
            val range = (max - min).takeIf { it > 0.000001 } ?: 1.0
            val stepX = size.width / (samples.size - 1).coerceAtLeast(1)
            val points = samples.mapIndexed { index, raw ->
                val normalized = ((raw - min) / range).toFloat().coerceIn(0f, 1f)
                Offset(
                    x = index * stepX,
                    y = size.height - (normalized * size.height * 0.78f) - size.height * 0.1f
                )
            }
            val linePath = GraphicsPath().apply {
                points.forEachIndexed { index, point ->
                    if (index == 0) moveTo(point.x, point.y) else lineTo(point.x, point.y)
                }
            }
            val areaPath = GraphicsPath().apply {
                moveTo(points.first().x, size.height)
                points.forEach { lineTo(it.x, it.y) }
                lineTo(points.last().x, size.height)
                close()
            }
            drawPath(areaPath, color = color.copy(alpha = 0.16f))
            drawPath(
                linePath,
                color = color.copy(alpha = 0.88f),
                style = Stroke(width = 2.2f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }
    }
}

/**
 * Contenedor de sección que se puede embeber.
 *
 * `ScreenScaffold` aporta fondo, scroll y relleno de pantalla completa. Cuando
 * Send y Receive se renderizan como pestañas dentro de Wallet, ese cromo ya lo
 * pone el shell de Wallet: anidarlo daría doble scroll y doble relleno.
 */
@Composable
private fun EmbeddableShell(
    embedded: Boolean,
    title: String,
    subtitle: String,
    content: @Composable () -> Unit
) {
    if (embedded) {
        Column(
            Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(ZTheme.spacing.gap)
        ) { content() }
    } else {
        ScreenScaffold(title, subtitle) { content() }
    }
}

private enum class WalletPage {
    Home,
    Create,
    Send,
    Receive
}

/**
 * Fila de pestañas del Wallet: subrayado de 2dp bajo la activa, etiqueta en mono
 * mayúscula con tracking, como en el prototipo.
 */
@Composable
private fun WalletTabs(selected: WalletPage, onSelect: (WalletPage) -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val tabs = listOf(
        WalletPage.Home to "overview",
        WalletPage.Send to "send",
        WalletPage.Receive to "receive",
    )
    Column(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth()) {
            tabs.forEach { (page, label) ->
                val active = selected == page
                // width(IntrinsicSize.Max) es imprescindible: sin eso el
                // fillMaxWidth del subrayado expande la columna a todo el ancho
                // disponible, la primera pestana se come la fila y las otras dos
                // quedan fuera de pantalla. Fue exactamente el bug que dejo Send
                // y Receive inalcanzables.
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .width(IntrinsicSize.Max)
                        .clickable { onSelect(page) }
                ) {
                    Text(
                        label.uppercase(),
                        style = ZTheme.text.eyebrow,
                        color = if (active) scheme.onSurface else scheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                    )
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(2.dp)
                            .background(
                                if (active) scheme.primary else Color.Transparent,
                                RoundedCornerShape(topStart = 2.dp, topEnd = 2.dp)
                            )
                    )
                }
            }
        }
        HorizontalDivider(color = scheme.outlineVariant)
    }
}

@Composable
fun WalletScreen(ui: ZSilentUiState, appState: ZSilentAppState) {
    var walletPage by remember { mutableStateOf(WalletPage.Home) }
    var newWalletName by remember { mutableStateOf("") }
    var newWalletPassword by remember { mutableStateOf("") }
    var newWalletPasswordConfirm by remember { mutableStateOf("") }
    val newWalletSeedWords = SeedWordCount.TwentyFour
    var backupPath by remember(ui.activeWalletName) {
        mutableStateOf(defaultWalletBackupPath(ui.activeWalletName.ifBlank { ui.walletName }))
    }
    var backupPassword by remember { mutableStateOf("") }
    var importPath by remember { mutableStateOf("") }
    var importName by remember { mutableStateOf("") }
    var importPassword by remember { mutableStateOf("") }
    val activeWallet = activeLocalWallet(ui)
    val canCreateWallet = newWalletName.isNotBlank() &&
        newWalletPassword.length >= 8 &&
        newWalletPassword == newWalletPasswordConfirm &&
        !ui.walletCreationBusy
    val canExportBackup = ui.activeWalletAddress.isNotBlank() &&
        backupPath.isNotBlank() &&
        backupPassword.isNotBlank() &&
        !ui.walletBackupBusy
    val canImportBackup = importPath.isNotBlank() &&
        importPassword.isNotBlank() &&
        !ui.walletImportBusy

    com.zsilent.core.ui.onboarding.NoirScreenShell(
        eyebrow = "Wallet",
        // El prototipo titula con el NOMBRE de la wallet, no con un rotulo
        // generico: es el dato que identifica en que cuenta estas parado.
        title = if (walletPage == WalletPage.Create) "Add wallet"
                else activeWallet?.name ?: ui.activeWalletName.ifBlank { "Wallet" },
        subtitle = if (walletPage == WalletPage.Create) {
            "Create an additional private account inside ${ZokaNetworkConfig.AppName}."
        } else {
            "Balances, sending and receiving. Every operation is private by default."
        }
    ) {
        // Pestañas del prototipo. Send y Receive dejaron de ser secciones del
        // menú (D3) y viven acá. `Create` no es una pestaña: es una subpágina a
        // la que se llega desde Home, así que no aparece en la fila.
        // La tarjeta de balance y el desglose viven ARRIBA de las pestanas y
        // fuera del Crossfade, como en el prototipo: siguen visibles en Send y
        // en Receive. Antes desaparecian al cambiar de pestana, y perdias de
        // vista cuanto tenias justo cuando ibas a enviar.
        if (walletPage != WalletPage.Create) {
            // La tarjeta avisa si la corta no está publicada: hay que saberlo
            // también fuera de Receive.
            LaunchedEffect(activeWallet?.shortAddress, ui.localRpcOnline) {
                if (!activeWallet?.shortAddress.isNullOrBlank() && ui.localRpcOnline) {
                    appState.refreshShortAddressPublished()
                }
            }
            WalletHeroCard(
                ui = ui,
                activeWallet = activeWallet,
                onAddWallet = {
                    appState.clearWalletCreationResult()
                    walletPage = WalletPage.Create
                },
                onToggleHide = appState::toggleBalances,
                onRefresh = { appState.refreshWallets() },
                onSend = { walletPage = WalletPage.Send },
                onReceive = { walletPage = WalletPage.Receive },
            )
            WalletBreakdownRow(ui = ui, activeWallet = activeWallet)

            WalletTabs(
                selected = walletPage,
                onSelect = { walletPage = it },
            )
        }

        Crossfade(
            targetState = walletPage,
            animationSpec = tween(180),
            label = "wallet-page"
        ) { page ->
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                when (page) {
                    WalletPage.Home -> {
                        // ── Wallets list (only when there's more than one) ──
                        if (ui.wallets.size > 1) {
                            WalletsListSection(ui = ui, onSelect = appState::selectWallet) {
                                appState.clearWalletCreationResult()
                                walletPage = WalletPage.Create
                            }
                        }

                        // ── Errors surface ──────────────────────────────────
                        ui.walletError?.let { WalletErrorRow(it) }
                        ui.walletCreationError?.let { WalletErrorRow(it) }

                        // ── Recent activity ────────────────────────────────
                        WalletHistoryTable(ui)
                    }

                    WalletPage.Send -> SendScreen(ui, appState, embedded = true)
                    WalletPage.Receive -> ReceiveScreen(ui, appState, embedded = true)
                    WalletPage.Create -> {
                        OutlinedButton(
                            colors = zOutlinedButtonColors(),
                            shape = MaterialTheme.shapes.small,
                            contentPadding = SettingsButtonPadding,
                            onClick = {
                                walletPage = WalletPage.Home
                                appState.clearWalletCreationResult()
                            }
                        ) {
                            Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                            Text("Back to wallet")
                        }

                        Panel(title = "Create wallet", meta = "encrypted") {
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                OutlinedTextField(
                                    value = newWalletName,
                                    onValueChange = { newWalletName = it.trim() },
                                    label = { Text("Wallet name") },
                                    singleLine = true,
                                    colors = zFieldColors(),
                                    shape = MaterialTheme.shapes.medium,
                                    modifier = Modifier.weight(1f)
                                )
                                // Zoka Quantic usa siempre 24 palabras (256 bits).
                                Text(
                                    "24 words",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                PasswordField(newWalletPassword, { newWalletPassword = it }, "Wallet password", Modifier.weight(1f))
                                PasswordField(newWalletPasswordConfirm, { newWalletPasswordConfirm = it }, "Confirm password", Modifier.weight(1f))
                                Button(
                                    onClick = {
                                        appState.createAdditionalWallet(
                                            name = newWalletName,
                                            password = newWalletPassword.toCharArray(),
                                            seedWords = newWalletSeedWords.words
                                        )
                                        newWalletPassword = ""
                                        newWalletPasswordConfirm = ""
                                    },
                                    enabled = canCreateWallet,
                                    colors = zButtonColors(),
                                    shape = MaterialTheme.shapes.small,
                                    contentPadding = SettingsButtonPadding
                                ) { Text(if (ui.walletCreationBusy) "Creating..." else "Create") }
                            }
                            ui.walletCreationError?.let { ErrorText(it) }
                            ui.walletCreationResult?.let { created ->
                                ThinDivider()
                                KeyValueRow("Created", created.name)
                                CopyableKeyValueRow("Address", created.address)
                                created.recoveryPhrase?.let { phrase ->
                                    SelectionContainer {
                                        Text(phrase, fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.bodyMedium)
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    created.recoveryPhrase?.let { phrase -> CopyIconButton(phrase) }
                                    OutlinedButton(
                                        colors = zOutlinedButtonColors(),
                                        onClick = appState::clearWalletCreationResult,
                                        shape = MaterialTheme.shapes.small,
                                        contentPadding = SettingsButtonPadding
                                    ) { Text("I saved it") }
                                    Button(
                                        onClick = {
                                            appState.clearWalletCreationResult()
                                            walletPage = WalletPage.Home
                                        },
                                        colors = zButtonColors(),
                                        shape = MaterialTheme.shapes.small,
                                        contentPadding = SettingsButtonPadding
                                    ) { Text("Done") }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
//  WALLET HELPERS (noir)
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun NoirIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    enabled: Boolean = true
) {
    val shape = androidx.compose.foundation.shape.RoundedCornerShape(10.dp)
    val border = if (enabled) com.zsilent.core.ui.onboarding.NoirOutlineStrong
        else com.zsilent.core.ui.onboarding.NoirOutline
    val tint = if (enabled) com.zsilent.core.ui.onboarding.NoirSilver
        else com.zsilent.core.ui.onboarding.NoirTextSubtle
    androidx.compose.foundation.layout.Box(
        modifier = Modifier
            .size(34.dp)
            .background(
                com.zsilent.core.ui.onboarding.NoirSurfaceElev,
                shape
            )
            .border(
                androidx.compose.foundation.BorderStroke(1.dp, border),
                shape
            )
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(16.dp)
        )
    }
}

@Composable
private fun WalletHeroCard(
    ui: ZSilentUiState,
    activeWallet: LocalWallet?,
    onAddWallet: () -> Unit,
    onToggleHide: () -> Unit,
    onRefresh: () -> Unit = {},
    onSend: () -> Unit = {},
    onReceive: () -> Unit = {}
) {
    val shape = MaterialTheme.shapes.medium
    val address = ui.shownAddress(activeWallet?.address ?: ui.activeWalletAddress.ifBlank { "" })
    // Una corta que el nodo todavía no conoce no se puede pagar: se avisa al
    // lado, y el aviso lleva a Receive, donde está el botón para publicarla.
    val shortNotPublished = activeWallet != null && address != activeWallet.address &&
        ui.activeShortAddressPublished == false
    val totalAtoms = ui.walletBalance?.totalBalanceAtoms ?: activeWallet?.totalBalanceAtoms ?: 0L
    val hidden = ui.balancesHidden || ui.walletLocked
    val (whole, decimals) = splitZkaForDisplay(totalAtoms)

    androidx.compose.material3.Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = shape,
        color = Color.Transparent,
        shadowElevation = 0.dp,
        tonalElevation = 0.dp
    ) {
    androidx.compose.foundation.layout.Column(
        modifier = Modifier
            .background(com.zsilent.core.ui.onboarding.NoirCardGradient, shape)
            .border(BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant), shape)
            .padding(22.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Top row: address + copy | refresh + add + eye (all black)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    if (address.isBlank()) "no wallet selected" else truncateAddressForHero(address),
                    color = com.zsilent.core.ui.onboarding.NoirText,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
                if (address.isNotBlank()) CopyIconButton(address)
                if (shortNotPublished) {
                    Pill("not published", ZTone.Warn, modifier = Modifier.clickable(onClick = onReceive))
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                // El prototipo pone SEND y RECEIVE aca, pegados al balance:
                // es donde uno los busca despues de mirar cuanto tiene.
                ZButton(onClick = onSend, variant = ZButtonVariant.Accent, size = ZButtonSize.Small) {
                    Icon(Icons.AutoMirrored.Outlined.ArrowForward, null, modifier = Modifier.size(12.dp))
                    ZButtonText("Send")
                }
                ZButton(onClick = onReceive, variant = ZButtonVariant.Outline, size = ZButtonSize.Small) {
                    Icon(Icons.Outlined.QrCode, null, modifier = Modifier.size(12.dp))
                    ZButtonText("Receive")
                }
                BlackIconButton(icon = Icons.Outlined.Sync, contentDescription = "Refresh balance", onClick = onRefresh)
                BlackIconButton(
                    icon = com.zsilent.core.ui.onboarding.BootstrapIcons.PatchPlus,
                    contentDescription = "Add wallet", onClick = onAddWallet
                )
                BlackIconButton(
                    icon = if (hidden) com.zsilent.core.ui.onboarding.BootstrapIcons.EyeSlash
                        else com.zsilent.core.ui.onboarding.BootstrapIcons.Eye,
                    contentDescription = if (hidden) "Show balances" else "Hide balances",
                    onClick = onToggleHide
                )
            }
        }

        // Hero balance
        androidx.compose.foundation.layout.Column(
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                "TOTAL BALANCE",
                color = com.zsilent.core.ui.onboarding.NoirTextSubtle,
                fontSize = 10.sp,
                letterSpacing = 1.8.sp
            )
            if (hidden) {
                Text(
                    "•••• ••••",
                    color = com.zsilent.core.ui.onboarding.NoirText,
                    fontSize = 38.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 1.sp
                )
            } else {
                Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        whole,
                        color = com.zsilent.core.ui.onboarding.PastelOrange,
                        fontSize = 40.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = (-0.4).sp
                    )
                    Text(
                        ".$decimals",
                        color = com.zsilent.core.ui.onboarding.PastelOrange,
                        fontSize = 22.sp,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                    Text(
                        com.zsilent.core.config.ZokaNetworkConfig.Ticker,
                        color = com.zsilent.core.ui.onboarding.PastelOrange,
                        fontSize = 13.sp,
                        letterSpacing = 1.2.sp,
                        modifier = Modifier.padding(start = 8.dp, bottom = 8.dp)
                    )
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    if (hidden) "≈ •••• USD" else "≈ \$— USD",
                    color = com.zsilent.core.ui.onboarding.NoirTextMuted,
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace
                )
                if (!hidden) {
                    Text(
                        "fiat price feed coming soon",
                        color = com.zsilent.core.ui.onboarding.NoirTextSubtle,
                        fontSize = 10.sp,
                        letterSpacing = 0.4.sp
                    )
                }
            }
        }
    }
    } // close Surface
}

/** Black rounded button with white icon — used for wallet action buttons. */
@Composable
private fun BlackIconButton(icon: androidx.compose.ui.graphics.vector.ImageVector, contentDescription: String, onClick: () -> Unit) {
    val shape = androidx.compose.foundation.shape.RoundedCornerShape(10.dp)
    androidx.compose.foundation.layout.Box(
        modifier = Modifier
            .size(34.dp)
            // Fondo y tinte del tema. Antes el tinte era Color.White fijo sobre
            // surfaceContainerLowest, que en tema claro es #FFFFFF: los tres
            // botones de la tarjeta de balance quedaban blanco sobre blanco,
            // invisibles.
            .background(MaterialTheme.colorScheme.surfaceContainerHigh, shape)
            .border(BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant), shape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = contentDescription,
            tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(16.dp))
    }
}


/** "+12 ZKA", "-1000.0002 ZKA" (el envío con su comisión; ZOKA en la mainnet) o "private". */
internal fun historyAmountLabel(tx: com.zsilent.core.models.WalletHistoryEntry): String {
    if (tx.amountHidden || tx.kind.isBlank()) return "private"
    val sign = if (tx.kind == "sent") "-" else "+"
    return "$sign${com.zsilent.core.core.wallet.formatZka(tx.amountAtoms)} ${com.zsilent.core.config.ZokaNetworkConfig.Ticker}"
}

/**
 * Historial como tabla, siguiendo el prototipo.
 *
 * En Zoka Quantic la wallet conoce sus propios montos (los descifra ella; en
 * la cadena siguen ocultos para todos los demás), así que la tabla muestra el
 * tipo y el monto. La contraparte no se muestra: no la conoce nadie, y es justo
 * lo que protege la inenlazabilidad. Una entrada sin monto conocido dice
 * "private".
 */
@Composable
private fun WalletHistoryTable(ui: ZSilentUiState) {
    val scheme = MaterialTheme.colorScheme
    val txs = ui.walletHistory.transactions
    Panel(contentPadding = PaddingValues(0.dp)) {
        Column(Modifier.padding(ZTheme.spacing.panel)) {
            PanelHeader(
                title = "Transaction history",
                subtitle = "Wallet-local view — private by construction",
                right = {
                    Pill(
                        if (ui.walletLocked) "locked" else "${txs.size} entries",
                        if (ui.walletLocked) ZTone.Warn else ZTone.Default
                    )
                }
            )
        }
        when {
            ui.walletLocked -> Box(Modifier.padding(ZTheme.spacing.panel)) {
                EmptyState("Wallet locked", sub = "Unlock the wallet to load history.")
            }
            txs.isEmpty() -> Box(Modifier.padding(ZTheme.spacing.panel)) {
                EmptyState("No transactions yet", sub = "Receive ${com.zsilent.core.config.ZokaNetworkConfig.Ticker} or start mining to see activity.")
            }
            else -> Column {
                Row(
                    Modifier.fillMaxWidth()
                        .padding(horizontal = ZTheme.spacing.panel, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    listOf("HASH" to 3f, "KIND" to 1.2f, "AMOUNT" to 1.8f, "STATUS" to 1.4f, "TIME" to 1.4f)
                        .forEach { (label, w) ->
                            Text(
                                label,
                                modifier = Modifier.weight(w),
                                style = ZTheme.text.fieldLabel,
                                color = scheme.onSurfaceVariant
                            )
                        }
                }
                HorizontalDivider(color = scheme.outlineVariant)
                txs.take(12).forEach { tx ->
                    Row(
                        Modifier.fillMaxWidth()
                            .padding(horizontal = ZTheme.spacing.panel, vertical = ZTheme.spacing.row),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Truncate(
                            tx.txHash, head = 12, tail = 6,
                            modifier = Modifier.weight(3f),
                            color = scheme.onSurface
                        )
                        Text(
                            tx.kind.ifBlank { "—" },
                            modifier = Modifier.weight(1.2f),
                            style = ZTheme.text.mono,
                            color = scheme.onSurfaceVariant
                        )
                        Text(
                            historyAmountLabel(tx),
                            modifier = Modifier.weight(1.8f),
                            style = ZTheme.text.mono,
                            color = scheme.onSurface
                        )
                        Box(Modifier.weight(1.4f)) {
                            Pill(
                                tx.status.ifBlank { "unknown" },
                                when (tx.status.lowercase()) {
                                    "confirmed", "finalized" -> ZTone.On
                                    "pending" -> ZTone.Warn
                                    "failed" -> ZTone.Err
                                    else -> ZTone.Default
                                }
                            )
                        }
                        Text(
                            if (tx.timestamp > 0L) formatLogClock(tx.timestamp * 1000L) else "—",
                            modifier = Modifier.weight(1.4f),
                            style = ZTheme.text.mono,
                            color = scheme.onSurfaceVariant
                        )
                    }
                    HorizontalDivider(color = scheme.outlineVariant.copy(alpha = 0.6f))
                }
            }
        }
    }
}

@Composable
private fun WalletBreakdownRow(ui: ZSilentUiState, activeWallet: LocalWallet?) {
    val balance       = ui.walletBalance
    val spendableAtoms = balance?.balanceAtoms     ?: activeWallet?.balanceAtoms     ?: 0L
    val maturingAtoms  = balance?.lockedBalanceAtoms ?: activeWallet?.lockedBalanceAtoms ?: 0L
    val totalAtoms     = balance?.totalBalanceAtoms  ?: activeWallet?.totalBalanceAtoms  ?: 0L
    val pendingCount   = ui.pendingPrivateTransfers.count
    // Zoka Quantic: un envío sin minar reserva sus notas. Siguen en el total
    // y vuelven a "Spendable" si el envío vence sin entrar en un bloque.
    val reservedAtoms  = balance?.reservedBalanceAtoms ?: 0L
    val sendPending    = balance?.pendingPayment == true
    val txCount        = activeWallet?.txCount ?: ui.walletHistory.count
    val hidden         = ui.walletLocked || ui.balancesHidden

    // Sparkline histories — reset when wallet changes, update on value change
    var spendableHistory by remember(activeWallet?.address) { mutableStateOf(seedMetricHistory(spendableAtoms.toDouble())) }
    var maturingHistory  by remember(activeWallet?.address) { mutableStateOf(seedMetricHistory(maturingAtoms.toDouble())) }
    var totalHistory     by remember(activeWallet?.address) { mutableStateOf(seedMetricHistory(totalAtoms.toDouble())) }
    LaunchedEffect(spendableAtoms) { spendableHistory = appendMetricSample(spendableHistory, spendableAtoms.toDouble()) }
    LaunchedEffect(maturingAtoms)  { maturingHistory  = appendMetricSample(maturingHistory,  maturingAtoms.toDouble()) }
    LaunchedEffect(totalAtoms)     { totalHistory     = appendMetricSample(totalHistory,     totalAtoms.toDouble()) }

    // Live "updated X seconds ago" ticker
    var nowMs by remember { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(ui.lastBalanceRefreshedAt) { while (true) { nowMs = System.currentTimeMillis(); delay(5_000) } }
    val updatedLabel = if (ui.lastBalanceRefreshedAt > 0L) {
        val secs = ((nowMs - ui.lastBalanceRefreshedAt) / 1000).coerceAtLeast(0)
        when { secs < 5 -> "just now"; secs < 60 -> "${secs}s ago"; else -> "${secs / 60}m ago" }
    } else if (!ui.walletLocked) "loading..." else ""

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("BALANCE BREAKDOWN", color = com.zsilent.core.ui.onboarding.NoirTextSubtle, fontSize = 10.sp, letterSpacing = 1.8.sp)
            if (updatedLabel.isNotBlank()) {
                Text(
                    if (ui.walletLocked) "LOCKED" else "AUTO · $updatedLabel",
                    color = if (ui.walletLocked) com.zsilent.core.ui.onboarding.NoirTextSubtle
                            else com.zsilent.core.ui.onboarding.NoirSuccess,
                    fontSize = 10.sp, letterSpacing = 1.4.sp
                )
            }
        }

        // Las cuatro a la misma altura: el detalle de "Pending" ocupa dos líneas
        // mientras hay un envío sin minar y estiraba solo esa tarjeta.
        Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            com.zsilent.core.ui.onboarding.NoirMetricCard(
                label    = "Spendable",
                value    = if (hidden) "••••" else formatZkaCompact(spendableAtoms),
                samples  = spendableHistory,
                accent   = com.zsilent.core.ui.onboarding.PastelGreen,
                // One pending send per wallet: the next one waits for it.
                detail   = if (sendPending) "next send waits for the pending one" else "available now",
                hidden   = hidden,
                modifier = Modifier.weight(1f)
            )
            com.zsilent.core.ui.onboarding.NoirMetricCard(
                label    = "Maturing",
                value    = if (hidden) "••••" else formatZkaCompact(maturingAtoms),
                samples  = maturingHistory,
                accent   = com.zsilent.core.ui.onboarding.PastelOrange,
                detail   = if (maturingAtoms > 0L) "coinbase locked" else "none locking",
                hidden   = hidden,
                modifier = Modifier.weight(1f)
            )
            com.zsilent.core.ui.onboarding.NoirMetricCard(
                label    = "Pending",
                value    = when {
                    sendPending -> if (hidden) "••••" else formatZkaCompact(reservedAtoms)
                    pendingCount > 0 -> "$pendingCount tx"
                    else -> "—"
                },
                samples  = seedMetricHistory(if (sendPending) reservedAtoms.toDouble() else pendingCount.toDouble()),
                accent   = com.zsilent.core.ui.onboarding.PastelPink,
                detail   = when {
                    sendPending -> "reserved by an unmined send · back if it expires"
                    pendingCount > 0 -> "queued · not mined"
                    else -> "no pending sends"
                },
                modifier = Modifier.weight(1f)
            )
            com.zsilent.core.ui.onboarding.NoirMetricCard(
                label    = "Total",
                value    = if (hidden) "••••" else formatZkaCompact(totalAtoms),
                samples  = totalHistory,
                accent   = com.zsilent.core.ui.onboarding.PastelViolet,
                detail   = "$txCount transactions",
                hidden   = hidden,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun BreakdownChip(label: String, value: String, detail: String, modifier: Modifier = Modifier) {
    val shape = androidx.compose.foundation.shape.RoundedCornerShape(22.dp)
    androidx.compose.foundation.layout.Column(
        modifier = modifier
            .background(com.zsilent.core.ui.onboarding.NoirCardGradient, shape)
            .border(
                androidx.compose.foundation.BorderStroke(1.dp, com.zsilent.core.ui.onboarding.NoirOutline),
                shape
            )
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(label.uppercase(), color = com.zsilent.core.ui.onboarding.NoirTextSubtle, fontSize = 10.sp, letterSpacing = 1.4.sp)
        Text(value, color = com.zsilent.core.ui.onboarding.NoirText, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, fontFamily = FontFamily.Monospace)
        Text(detail, color = com.zsilent.core.ui.onboarding.NoirTextMuted, fontSize = 11.sp)
    }
}

@Composable
private fun WalletsListSection(
    ui: ZSilentUiState,
    onSelect: (String) -> Unit,
    onAddWallet: () -> Unit
) {
    com.zsilent.core.ui.onboarding.NoirSection(
        title = "Accounts",
        meta = "${ui.wallets.size} found"
    ) {
        ui.wallets.forEach { wallet ->
            val active = wallet.address == ui.activeWalletAddress
            val shape = androidx.compose.foundation.shape.RoundedCornerShape(10.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        if (active) com.zsilent.core.ui.onboarding.NoirSurfaceElev
                        else androidx.compose.ui.graphics.Color.Transparent,
                        shape
                    )
                    .border(
                        androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (active) com.zsilent.core.ui.onboarding.NoirAccent
                            else com.zsilent.core.ui.onboarding.NoirOutline
                        ),
                        shape
                    )
                    .clickable { onSelect(wallet.address) }
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                androidx.compose.foundation.layout.Column {
                    Text(
                        wallet.name,
                        color = com.zsilent.core.ui.onboarding.NoirText,
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp
                    )
                    Text(
                        truncateAddressForHero(ui.shownAddress(wallet.address)),
                        color = com.zsilent.core.ui.onboarding.NoirTextMuted,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (active) {
                        Text(
                            "ACTIVE",
                            color = com.zsilent.core.ui.onboarding.NoirSuccess,
                            fontSize = 10.sp,
                            letterSpacing = 1.4.sp
                        )
                    }
                    CopyIconButton(ui.shownAddress(wallet.address))
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            NoirIconButton(
                icon = com.zsilent.core.ui.onboarding.BootstrapIcons.PatchPlus,
                contentDescription = "Add wallet",
                onClick = onAddWallet
            )
        }
    }
}

@Composable
private fun WalletErrorRow(message: String) {
    val shape = androidx.compose.foundation.shape.RoundedCornerShape(10.dp)
    androidx.compose.foundation.layout.Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(com.zsilent.core.ui.onboarding.NoirSurfaceElev, shape)
            .border(
                androidx.compose.foundation.BorderStroke(1.dp, com.zsilent.core.ui.onboarding.NoirError.copy(alpha = 0.5f)),
                shape
            )
            .padding(12.dp)
    ) {
        Text(message, color = com.zsilent.core.ui.onboarding.NoirError, fontSize = 12.sp)
    }
}

/** Returns `("12,096", "000000")` for atoms = 12_096_000_000. */
private fun splitZkaForDisplay(atoms: Long): Pair<String, String> {
    if (atoms <= 0L) return "0" to "000000"
    val whole = atoms / 1_000_000L
    val frac = (atoms % 1_000_000L).toString().padStart(6, '0')
    val wholeFormatted = whole.toString().reversed().chunked(3).joinToString(",").reversed()
    return wholeFormatted to frac
}

/** Compact coin display (ZKA, ZOKA on the mainnet): trims trailing zero decimals, keeps comma grouping. */
private fun formatZkaCompact(atoms: Long): String {
    if (atoms <= 0L) return "0 ${com.zsilent.core.config.ZokaNetworkConfig.Ticker}"
    val (whole, frac) = splitZkaForDisplay(atoms)
    val trimmed = frac.trimEnd('0').ifBlank { "" }
    return if (trimmed.isEmpty()) "$whole ${com.zsilent.core.config.ZokaNetworkConfig.Ticker}" else "$whole.$trimmed ${com.zsilent.core.config.ZokaNetworkConfig.Ticker}"
}

/** "zqtest1D...mWhu" — keeps first 8 + last 6 chars. */
private fun truncateAddressForHero(addr: String): String {
    if (addr.length <= 18) return addr
    return "${addr.take(8)}...${addr.takeLast(6)}"
}

@Composable
fun SendScreen(ui: ZSilentUiState, appState: ZSilentAppState, embedded: Boolean = false) {
    var fromWallet  by remember { mutableStateOf("") }
    var address     by remember { mutableStateOf("") }
    var amount      by remember { mutableStateOf("") }
    var password    by remember { mutableStateOf("") }
    var memo        by remember { mutableStateOf("") }
    var reviewOpen  by remember { mutableStateOf(false) }
    // El filtro rápido; el nodo valida la dirección entera (checksum y red) al
    // enviar. Una corta la resuelve el nodo y la comprueba contra su resumen.
    val recipientLooksValid = com.zsilent.core.config.ZokaNetworkConfig.isRecipient(address)
    // De qué sale el Zoka ID del destinatario en la revisión (docs/ZOKA-ID.md):
    // la corta en la testnet, la dirección entera con su código en la mainnet.
    var recipientIdInput by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(reviewOpen, address) {
        recipientIdInput = null
        if (reviewOpen && recipientLooksValid) recipientIdInput = appState.recipientZokaIdInput(address)
    }
    // El memo viaja cifrado con la nota: solo lo lee quien recibe. Hasta 512
    // bytes; a una dirección integrada, el código del cliente ocupa una parte.
    val memoBytes = memo.toByteArray(Charsets.UTF_8).size
    val memoLimit = if (com.zsilent.core.config.ZokaNetworkConfig.isIntegratedAddress(address)) {
        512 - com.zsilent.core.config.ZokaNetworkConfig.IntegratedMemoOverhead
    } else {
        512
    }
    val memoLooksValid = memoBytes <= memoLimit
    val amountLooksValid    = amount.toDoubleOrNull()?.let { it > 0.0 } == true
    val selectedWallet      = ui.wallets.firstOrNull { it.address == fromWallet }
    val fromLooksValid      = ui.wallets.any { it.address == fromWallet }

    LaunchedEffect(ui.wallets, ui.activeWalletAddress) {
        if (fromWallet.isBlank() || ui.wallets.none { it.address == fromWallet }) {
            fromWallet = ui.wallets.firstOrNull { it.address == ui.activeWalletAddress && it.balanceAtoms > 0 }?.address
                ?: ui.wallets.firstOrNull { it.balanceAtoms > 0 }?.address
                ?: ui.wallets.firstOrNull { it.address == ui.activeWalletAddress }?.address
                ?: ui.wallets.firstOrNull()?.address
                ?: ui.activeWalletAddress
        }
    }

    EmbeddableShell(embedded, "Send", "Private zero-knowledge transfer.") {
        when {
            // ── SUCCESS ────────────────────────────────────────────────────
            ui.sendResult != null -> {
                SendSuccessPanel(
                    result = ui.sendResult!!,
                    ui = ui,
                    onOpenInExplorer = if (ui.explorerEnabled) appState::openInExplorer else null,
                    onNewTransfer = {
                        address = ""; amount = ""; memo = ""; password = ""; reviewOpen = false
                        appState.clearSendResult()
                    }
                )

                // Recent activity after successful send
                if (ui.walletHistory.transactions.isNotEmpty()) {
                    com.zsilent.core.ui.onboarding.NoirSection(
                        title = "Recent activity",
                        meta = "last ${ui.walletHistory.transactions.size.coerceAtMost(5)}"
                    ) {
                        ui.walletHistory.transactions.take(5).forEach { tx ->
                            SendActivityRow(tx, if (ui.explorerEnabled) appState::openInExplorer else null)
                        }
                    }
                }
            }

            // ── SENDING (busy) ─────────────────────────────────────────────
            ui.sendBusy -> {
                SendingPanel(ui.sendProgressStep, ui.sendProgressTotal, ui.sendProgressPhase)
            }

            // ── REVIEW ────────────────────────────────────────────────────
            reviewOpen -> {
                val fee = ui.sendFeeEstimate
                val txCount = fee?.transactions ?: 1
                com.zsilent.core.ui.onboarding.NoirSection(title = "Review transfer", meta = if (txCount > 1) "$txCount automatic tx" else "private · shielded") {
                    com.zsilent.core.ui.onboarding.NoirKeyValue("From", selectedWallet?.name ?: "selected wallet")
                    // La estimación trae el monto sin moneda: la comisión, en cambio, sí la trae.
                    com.zsilent.core.ui.onboarding.NoirKeyValue("Amount", "${fee?.amount ?: amount} ${com.zsilent.core.config.ZokaNetworkConfig.Ticker}", mono = true)
                    if (txCount > 1) {
                        com.zsilent.core.ui.onboarding.NoirKeyValue("Transactions", "$txCount automatic (up to 8 notes each)", mono = true)
                    }
                    com.zsilent.core.ui.onboarding.NoirKeyValue(if (txCount > 1) "Total fee" else "Fee", fee?.fee ?: "estimated on sign", mono = true)
                    com.zsilent.core.ui.onboarding.NoirKeyValue("Recipient", "${address.take(16)}…${address.takeLast(8)}", mono = true)
                    if (memo.isNotBlank()) com.zsilent.core.ui.onboarding.NoirKeyValue("Memo", memo.take(60) + if (memo.length > 60) "…" else "")
                    com.zsilent.core.ui.onboarding.NoirKeyValue("Privacy", "zero-knowledge · post-quantum envelopes · keys never leave device")
                }
                if (txCount > 1) {
                    val blocks = (txCount + 15) / 16
                    Row(
                        Modifier.fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceContainerHigh, RoundedCornerShape(10.dp))
                            .border(BorderStroke(1.dp, com.zsilent.core.ui.onboarding.PastelGreen.copy(alpha = 0.25f)), RoundedCornerShape(10.dp))
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Outlined.Info, null, tint = com.zsilent.core.ui.onboarding.PastelGreen, modifier = Modifier.size(16.dp))
                        Text(
                            if (txCount > 16) {
                                "This payment splits automatically into $txCount transactions across ~$blocks blocks. Keep ZSilent open until every proof finishes; each accepted step is saved immediately."
                            } else {
                                "This payment splits automatically into $txCount transactions so your full amount goes through in one step."
                            },
                            color = com.zsilent.core.ui.onboarding.NoirTextMuted,
                            fontSize = 12.sp
                        )
                    }
                }
                recipientIdInput?.let {
                    com.zsilent.core.ui.components.ZokaIdView(it, label = "Recipient's Zoka ID", size = 44.dp)
                    Text(
                        "Ask the recipient for their code and compare it before you send.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                ui.sendError?.let { ErrorText(it) }
                PasswordField(password, { password = it }, "Wallet password to sign", Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(
                        colors = zOutlinedButtonColors(), shape = MaterialTheme.shapes.small,
                        contentPadding = SettingsButtonPadding,
                        onClick = { reviewOpen = false; password = "" }, enabled = !ui.sendBusy
                    ) { Text("Back") }
                    Button(
                        onClick = {
                            appState.sendPrivateFunds(fromWallet, address, amount, password.toCharArray(), fee?.fee, memo)
                            password = ""
                        },
                        enabled = password.isNotBlank() && fee != null && !ui.sendBusy,
                        // The one essential action of the Send flow gets a pastel
                        // highlight — every other button on this screen stays neutral.
                        colors = zPastelButtonColors(com.zsilent.core.ui.onboarding.PastelGreen),
                        shape = MaterialTheme.shapes.small,
                        contentPadding = SettingsButtonPadding
                    ) {
                        Icon(Icons.Outlined.Lock, null, Modifier.size(15.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Sign and send")
                    }
                }
            }

            // ── FORM ──────────────────────────────────────────────────────
            else -> {
                // Source wallet selector
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ui.wallets.forEach { wallet ->
                        val active = wallet.address == fromWallet
                        val shape  = RoundedCornerShape(12.dp)
                        val accent = com.zsilent.core.ui.onboarding.PastelGreen
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .background(
                                    if (active) com.zsilent.core.ui.onboarding.NoirCardGradientElev
                                    else com.zsilent.core.ui.onboarding.NoirCardGradient,
                                    shape
                                )
                                .border(
                                    BorderStroke(1.dp,
                                        if (active) accent else com.zsilent.core.ui.onboarding.NoirOutline),
                                    shape
                                )
                                .clickable { fromWallet = wallet.address; appState.selectWallet(wallet.address) }
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(wallet.name,
                                fontWeight = FontWeight.SemiBold, fontSize = 13.sp,
                                color = if (active) accent else com.zsilent.core.ui.onboarding.NoirText)
                            Text(wallet.balance + " " + com.zsilent.core.config.ZokaNetworkConfig.Ticker,
                                fontSize = 12.sp, fontFamily = FontFamily.Monospace,
                                color = if (active) accent else com.zsilent.core.ui.onboarding.NoirTextMuted)
                            if (active) Text("SELECTED", color = accent, fontSize = 10.sp, letterSpacing = 1.4.sp)
                        }
                    }
                }

                // Recipient + Amount — white card with paste/max/icons
                val clipboardMgr = androidx.compose.ui.platform.LocalClipboardManager.current
                com.zsilent.core.ui.onboarding.NoirSection(title = "Transfer details", meta = "zk-private") {
                    // Recipient address with paste + check icon
                    OutlinedTextField(
                        value = address, onValueChange = { address = it.trim() },
                        label = { Text("Recipient address") },
                        placeholder = { Text("${com.zsilent.core.config.ZokaNetworkConfig.AddressPrefix}…", color = com.zsilent.core.ui.onboarding.NoirTextSubtle) },
                        isError = address.isNotBlank() && !recipientLooksValid,
                        colors = zFieldColors(), shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.fillMaxWidth(),
                        leadingIcon = { Icon(Icons.Outlined.AccountBalanceWallet, null, tint = com.zsilent.core.ui.onboarding.NoirTextSubtle, modifier = Modifier.size(18.dp)) },
                        trailingIcon = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (recipientLooksValid) {
                                    Icon(Icons.Outlined.CheckCircle, null, tint = com.zsilent.core.ui.onboarding.NoirSuccess, modifier = Modifier.size(16.dp))
                                } else {
                                    // Paste button with icon
                                    OutlinedButton(
                                        onClick = { address = clipboardMgr.getText()?.text?.trim() ?: address },
                                        colors = zOutlinedButtonColors(), shape = MaterialTheme.shapes.small,
                                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                        modifier = Modifier.height(30.dp)
                                    ) {
                                        Icon(Icons.Outlined.ContentPaste, null, modifier = Modifier.size(13.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Paste", fontSize = 11.sp)
                                    }
                                }
                                Spacer(Modifier.width(4.dp))
                            }
                        }
                    )
                    // Amount with MAX button + currency icon. MAX now spans all
                    // spendable notes by splitting automatically into txs of up to 8 notes.
                    val activeBalance = ui.walletBalance?.takeIf { fromWallet == ui.activeWalletAddress }
                    val maxSendableAllAtoms = activeBalance?.maxSendableAllAtoms?.takeIf { it > 0 }
                    val maxSendableAllTxs = activeBalance?.maxSendableAllTxs ?: 0
                    val spendableNotes = activeBalance?.spendableNotes ?: 0
                    val maxSendableAtoms = maxSendableAllAtoms ?: activeBalance?.maxSendableAtoms?.takeIf { it > 0 }
                    val maxBalance = maxSendableAtoms?.let { com.zsilent.core.core.wallet.formatZka(it) }
                        ?: selectedWallet?.balance ?: "0"
                    OutlinedTextField(
                        value = amount, onValueChange = { amount = it.trim() },
                        label = { Text("Amount ${com.zsilent.core.config.ZokaNetworkConfig.Ticker}") },
                        supportingText = if (maxSendableAllTxs > 1 && maxSendableAllAtoms != null) {
                            {
                                Text(
                                    "Full balance (${com.zsilent.core.core.wallet.formatZka(maxSendableAllAtoms)} ${com.zsilent.core.config.ZokaNetworkConfig.Ticker}) splits automatically across $maxSendableAllTxs transactions" +
                                        if (spendableNotes > 0) " · $spendableNotes notes" else "",
                                    fontSize = 11.sp
                                )
                            }
                        } else null,
                        isError = amount.isNotBlank() && !amountLooksValid,
                        colors = zFieldColors(), shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.fillMaxWidth(),
                        leadingIcon = { Icon(Icons.Outlined.CurrencyExchange, null, tint = com.zsilent.core.ui.onboarding.NoirTextSubtle, modifier = Modifier.size(18.dp)) },
                        trailingIcon = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                OutlinedButton(
                                    onClick = { amount = maxBalance },
                                    colors = zOutlinedButtonColors(), shape = MaterialTheme.shapes.small,
                                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                    modifier = Modifier.height(30.dp)
                                ) {
                                    Icon(Icons.Outlined.KeyboardDoubleArrowUp, null, modifier = Modifier.size(13.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("MAX", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                                Spacer(Modifier.width(4.dp))
                            }
                        }
                    )
                    OutlinedTextField(
                        value = memo, onValueChange = { memo = it },
                        label = { Text("Memo (optional)") },
                        supportingText = { Text("Only the recipient can read it · $memoBytes / $memoLimit bytes", fontSize = 11.sp) },
                        isError = !memoLooksValid,
                        colors = zFieldColors(), shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 3
                    )
                    androidx.compose.animation.AnimatedVisibility(visible = ui.sendFeeEstimate != null) {
                        ui.sendFeeEstimate?.let { fee ->
                            Column(
                                Modifier.fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.surfaceContainerHigh, RoundedCornerShape(10.dp))
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        if (fee.transactions > 1) "Total fee (${fee.transactions} automatic tx)" else "Fee (0.0001 ${com.zsilent.core.config.ZokaNetworkConfig.Ticker} per action)",
                                        color = com.zsilent.core.ui.onboarding.NoirTextMuted,
                                        fontSize = 12.sp
                                    )
                                    Text(fee.fee, color = com.zsilent.core.ui.onboarding.NoirText, fontFamily = FontFamily.Monospace, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                }
                                if (fee.transactions > 1) {
                                    Text(
                                        "Handled automatically: each transaction spends up to 8 notes.",
                                        color = com.zsilent.core.ui.onboarding.PastelGreen,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }
                    }
                    ui.sendError?.let { ErrorText(it) }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            colors = zOutlinedButtonColors(), shape = MaterialTheme.shapes.small,
                            contentPadding = SettingsButtonPadding,
                            onClick = { appState.estimateSendFee(amount) },
                            enabled = amountLooksValid && !ui.sendBusy
                        ) { Text("Calculate fee") }
                        Button(
                            onClick = { reviewOpen = true; appState.estimateSendFee(amount) },
                            enabled = recipientLooksValid && amountLooksValid && memoLooksValid && fromLooksValid && !ui.sendBusy,
                            colors = zButtonColors(), shape = MaterialTheme.shapes.small,
                            contentPadding = SettingsButtonPadding
                        ) {
                            Icon(Icons.Outlined.Lock, null, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Review →")
                        }
                    }
                }

                // Recent activity
                if (!ui.walletLocked && ui.walletHistory.transactions.isNotEmpty()) {
                    com.zsilent.core.ui.onboarding.NoirSection(
                        title = "Recent activity",
                        meta = "last ${ui.walletHistory.transactions.size.coerceAtMost(5)}"
                    ) {
                        ui.walletHistory.transactions.take(5).forEach { tx ->
                            SendActivityRow(tx, if (ui.explorerEnabled) appState::openInExplorer else null)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SendSuccessPanel(
    result: com.zsilent.core.models.SendResult,
    ui: ZSilentUiState,
    // Nulo con el explorador apagado en Settings: entonces no hay botón.
    onOpenInExplorer: ((String) -> Unit)?,
    onNewTransfer: () -> Unit
) {
    val checkScale = remember { androidx.compose.animation.core.Animatable(0f) }
    LaunchedEffect(Unit) {
        delay(120)
        checkScale.animateTo(1f, tween(550, easing = FastOutSlowInEasing))
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Animated check circle
        Box(
            modifier = Modifier
                .size(88.dp)
                .background(ZTheme.semantics.success.copy(alpha = 0.12f), CircleShape)
                .border(BorderStroke(2.dp, ZTheme.semantics.success.copy(alpha = 0.4f)), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .background(ZTheme.semantics.success, CircleShape)
                    .graphicsLayer(scaleX = checkScale.value, scaleY = checkScale.value),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Outlined.CheckCircle, null, tint = MaterialTheme.colorScheme.background, modifier = Modifier.size(40.dp))
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Transfer sent!", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = ZTheme.semantics.success)
            Text("Private · Zero-knowledge · Broadcasting to network",
                color = com.zsilent.core.ui.onboarding.NoirTextMuted, fontSize = 12.sp)
        }

        // TX hashes
        com.zsilent.core.ui.onboarding.NoirSection(title = "Transaction", meta = "${result.splitCount} tx") {
            result.transactionHashes.forEachIndexed { i, hash ->
                val status = singleTransferStatus(ui, hash)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("TX ${i + 1}  $status", color = com.zsilent.core.ui.onboarding.NoirTextSubtle, fontSize = 10.sp, letterSpacing = 1.2.sp)
                        Text(hash, color = com.zsilent.core.ui.onboarding.NoirText, fontFamily = FontFamily.Monospace, fontSize = 12.sp,
                            maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        CopyIconButton(hash)
                        // El explorador de la app, contra el nodo propio. Antes
                        // abría zokascan.cc, que quedó sin datos al darse de baja
                        // sus servidores en julio de 2026.
                        if (onOpenInExplorer != null) {
                            OutlinedButton(
                                colors = zOutlinedButtonColors(), shape = MaterialTheme.shapes.small,
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                onClick = { onOpenInExplorer(hash) }
                            ) {
                                Icon(Icons.Outlined.Explore, null, modifier = Modifier.size(13.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Explorer", fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
            ThinDivider()
            com.zsilent.core.ui.onboarding.NoirKeyValue("To", "${result.to.take(14)}…${result.to.takeLast(8)}", mono = true)
        }

        Button(
            onClick = onNewTransfer,
            colors = zButtonColors(), shape = MaterialTheme.shapes.medium,
            modifier = Modifier.fillMaxWidth()
        ) { Text("New transfer") }
    }
}

@Composable
private fun SendingPanel(step: Int = 0, total: Int = 0, phase: String = "") {
    val multi = total > 1
    val rawProgress = if (multi && step > 0) {
        val frac = when (phase) {
            "accepted" -> 1f
            "submitting" -> 0.8f
            else -> 0.35f
        }
        ((step - 1 + frac) / total.toFloat()).coerceIn(0.03f, 1f)
    } else 0f
    val animatedProgress by androidx.compose.animation.core.animateFloatAsState(
        targetValue = rawProgress,
        animationSpec = tween(durationMillis = 380, easing = FastOutSlowInEasing),
        label = "multiSendProgress"
    )
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        if (multi) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(84.dp)) {
                androidx.compose.material3.CircularProgressIndicator(
                    progress = { animatedProgress },
                    modifier = Modifier.size(84.dp),
                    color = com.zsilent.core.ui.onboarding.PastelGreen,
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    strokeWidth = 4.dp
                )
                Text(
                    "${(animatedProgress * 100).toInt()}%",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = com.zsilent.core.ui.onboarding.NoirText
                )
            }
            Text(
                if (step > 0) "Sending transaction $step of $total…" else "Preparing $total transactions…",
                style = MaterialTheme.typography.titleMedium,
                color = com.zsilent.core.ui.onboarding.NoirText
            )
            androidx.compose.material3.LinearProgressIndicator(
                progress = { animatedProgress },
                modifier = Modifier.fillMaxWidth(0.75f).height(6.dp).clip(RoundedCornerShape(3.dp)),
                color = com.zsilent.core.ui.onboarding.PastelGreen,
                trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
            )
            Text(
                when (phase) {
                    "submitting" -> "Broadcasting proved transaction to your node…"
                    "accepted" -> "Accepted by your node. Saving step before continuing…"
                    else -> "Building zero-knowledge proof on device. Each accepted step is saved immediately."
                },
                color = com.zsilent.core.ui.onboarding.NoirTextMuted,
                fontSize = 12.sp,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        } else {
            androidx.compose.material3.CircularProgressIndicator(
                modifier = Modifier.size(64.dp),
                color = MaterialTheme.colorScheme.primary,
                strokeWidth = 3.dp
            )
            Text("Signing transaction…", style = MaterialTheme.typography.titleMedium, color = com.zsilent.core.ui.onboarding.NoirText)
            Text("Building zero-knowledge proof on device. This may take 20-30 seconds.",
                color = com.zsilent.core.ui.onboarding.NoirTextMuted, fontSize = 12.sp,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        }
    }
}

@Composable
private fun SendActivityRow(
    tx: com.zsilent.core.models.WalletHistoryEntry,
    onOpenInExplorer: ((String) -> Unit)?
) {
    val statusColor = when (tx.status.lowercase()) {
        "confirmed", "finalized" -> ZTheme.semantics.success
        "pending"                -> ZTheme.semantics.warning
        "failed"                 -> ZTheme.semantics.danger
        else                     -> com.zsilent.core.ui.onboarding.NoirTextMuted
    }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(Modifier.size(8.dp).background(statusColor, CircleShape))
            Column {
                Text(shortHash(tx.txHash), color = com.zsilent.core.ui.onboarding.NoirText, fontFamily = FontFamily.Monospace, fontSize = 12.sp)
                Text(tx.status, color = statusColor, fontSize = 10.sp, letterSpacing = 0.8.sp)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
            if (!tx.amountHidden && tx.kind.isNotBlank()) {
                Text(
                    "${tx.kind} · ${historyAmountLabel(tx)}",
                    color = com.zsilent.core.ui.onboarding.NoirText,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(end = 8.dp)
                )
            }
            CopyIconButton(tx.txHash, enabled = tx.txHash.isNotBlank())
            if (onOpenInExplorer != null) {
                OutlinedButton(
                    colors = zOutlinedButtonColors(), shape = MaterialTheme.shapes.small,
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp, vertical = 3.dp),
                    enabled = tx.txHash.isNotBlank(),
                    onClick = { onOpenInExplorer(tx.txHash) }
                ) { Icon(Icons.Outlined.Explore, "Open in explorer", modifier = Modifier.size(13.dp)) }
            }
        }
    }
}

@Composable
fun ReceiveScreen(ui: ZSilentUiState, appState: ZSilentAppState, embedded: Boolean = false) {
    EmbeddableShell(embedded, "Receive", "Show a receive address and QR code.") {
        Panel(title = "Wallet selector", meta = "${ui.wallets.size} accounts") {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ui.wallets.forEach { wallet ->
                    OutlinedButton(colors = zOutlinedButtonColors(), onClick = { appState.selectWallet(wallet.address) }) {
                        Text("${wallet.name}${if (wallet.address == ui.activeWalletAddress) " / active" else ""}")
                    }
                }
                OutlinedButton(colors = zOutlinedButtonColors(), onClick = { appState.refreshWallets() }, enabled = !ui.walletBusy) { Text("Rescan") }
            }
        }
        Panel(title = "Receive address", meta = "post-quantum") {
            // Lo único que se muestra y se comparte es la dirección corta (57
            // caracteres): entra en un QR normal que cualquier cámara lee. Quien
            // paga busca la completa en la red y la comprueba contra la corta;
            // ZSilent la publica sola. La completa (1.734 caracteres, lleva la
            // clave X-Wing) queda adentro: si alguna wallet la pide, se copia en
            // Ajustes > Wallets (decisión del usuario del 23/10/2026).
            val activeWallet = ui.wallets.firstOrNull { it.address == ui.activeWalletAddress }
            val shortAddress = activeWallet?.shortAddress.orEmpty()
            LaunchedEffect(shortAddress, ui.localRpcOnline) {
                if (shortAddress.isNotBlank() && ui.localRpcOnline) appState.refreshShortAddressPublished()
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                if (shortAddress.isNotBlank()) {
                    QrCode(shortAddress, boxSize = 300.dp)
                } else if (ui.activeWalletAddress.isNotBlank()) {
                    // Un nodo sin direcciones cortas: la completa en partes (ver MultiPartQr).
                    com.zsilent.core.ui.components.AnimatedQrCode(ui.activeWalletAddress, boxSize = 360.dp)
                }
                Column(
                    modifier = Modifier.widthIn(max = 560.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(ui.activeWalletName.ifBlank { "No wallet selected" }, style = MaterialTheme.typography.titleLarge)
                    Text(
                        "Payments to this address stay private, also against a future quantum computer: " +
                            "only this wallet can read them.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    if (ui.activeWalletAddress.isBlank()) {
                        MonoText("Create or select a wallet to receive ${com.zsilent.core.config.ZokaNetworkConfig.Ticker}.", maxLines = 2)
                    } else {
                        if (shortAddress.isNotBlank()) {
                            Text(com.zsilent.core.config.ZokaNetworkConfig.ShortAddressName.replaceFirstChar { it.uppercase() }, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            MonoText(shortAddress, maxLines = 2)
                            CopyIconButton(shortAddress)
                            com.zsilent.core.ui.components.ZokaIdView(shortAddress, size = 44.dp)
                            Text(
                                "The payer's wallet shows this code before sending: read it to them to confirm it is you.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                when (ui.activeShortAddressPublished) {
                                    true -> "Published: other wallets can pay this address."
                                    else -> if (ui.localRpcOnline) {
                                        "Publishing… ZSilent publishes it by itself so others can pay it."
                                    } else {
                                        "ZSilent publishes it by itself as soon as your node is online."
                                    }
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                "Publishing only says that this address exists; it reveals no balance or payment.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            // Un nodo sin direcciones cortas: la completa, que es la única que hay.
                            MonoText("${ui.activeWalletAddress.take(24)}…${ui.activeWalletAddress.takeLast(12)}", maxLines = 1)
                            CopyIconButton(ui.activeWalletAddress)
                        }
                    }
                    KeyValueRow("Keys", "never exported")
                }
            }
        }
        MoreAddressesPanel(ui, appState)
    }
}

/**
 * Más direcciones de la misma wallet (punto 4 de la revisión del 10/11): a
 * cada persona que paga, otra dirección, y no pueden saber que pagaron a la
 * misma wallet. Todo entra en el mismo saldo.
 */
@Composable
private fun MoreAddressesPanel(ui: ZSilentUiState, appState: ZSilentAppState) {
    val wallet = ui.activeWalletAddress
    if (wallet.isBlank()) return
    LaunchedEffect(wallet, ui.sessionUnlocked) {
        if (ui.sessionUnlocked) appState.refreshReceiveAddresses()
    }
    val extra = if (ui.receiveAddressesWallet == wallet) ui.receiveAddresses.filter { it.index > 0 } else emptyList()
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    Panel(title = "More addresses", meta = "${extra.size} of $MAX_EXTRA_ADDRESSES") {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                "Give a different address to each person who pays you: they cannot tell they paid the same wallet. " +
                    "Everything arrives in this balance.",
                style = MaterialTheme.typography.bodyMedium
            )
            extra.forEach { address ->
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("#${address.index}", style = MaterialTheme.typography.labelMedium, color = muted)
                    com.zsilent.core.ui.components.ZokaIdMosaic(address.shortAddress, size = 28.dp)
                    MonoText(address.shortAddress, maxLines = 1)
                    Text(
                        com.zsilent.core.ui.components.ZokaId.code(address.shortAddress).orEmpty(),
                        style = MaterialTheme.typography.labelMedium,
                        color = muted
                    )
                    CopyIconButton(address.shortAddress)
                    TextButton(onClick = { appState.publishReceiveAddress(address.index) }, enabled = !ui.receiveAddressBusy) {
                        Text("Publish again")
                    }
                }
            }
            if (!ui.sessionUnlocked) {
                Text("Unlock the wallet to see or add addresses.", style = MaterialTheme.typography.bodySmall, color = muted)
            }
            OutlinedButton(
                colors = zOutlinedButtonColors(),
                onClick = { appState.createReceiveAddress() },
                enabled = ui.sessionUnlocked && !ui.receiveAddressBusy && extra.size < MAX_EXTRA_ADDRESSES
            ) { Text(if (ui.receiveAddressBusy) "Working…" else "New address") }
            Text(
                "Create it before giving it out: payments to it are found from then on. ZSilent publishes it so its short form works.",
                style = MaterialTheme.typography.bodySmall,
                color = muted
            )
            ui.receiveAddressHistoryNote?.let { note ->
                val warning = ZTheme.semantics.warning
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(warning.copy(alpha = 0.08f), MaterialTheme.shapes.small)
                        .border(BorderStroke(1.dp, warning.copy(alpha = 0.30f)), MaterialTheme.shapes.small)
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        "Earlier payments on this address",
                        style = MaterialTheme.typography.labelLarge,
                        color = warning
                    )
                    Text(
                        note,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (ui.walletBalance?.pendingPayment == true) {
                        Text(
                            "A payment is currently waiting to be mined. Do not move the wallet state file or restore from the start until that payment is mined.",
                            style = MaterialTheme.typography.bodySmall,
                            color = ZTheme.semantics.danger
                        )
                    }
                }
            }
            ui.receiveAddressError?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error) }
        }
    }
}

/** Además de la principal: el motor admite ocho por wallet. */
private const val MAX_EXTRA_ADDRESSES = 7

@Composable
fun NodeScreen(ui: ZSilentUiState, appState: ZSilentAppState) {
    var nodeProgressStartedAt by remember { mutableStateOf(System.currentTimeMillis()) }
    val nodeProgressActive = ui.nodeStatus == ServiceStatus.Starting ||
        (ui.nodeStatus == ServiceStatus.Online && (!ui.localRpcOnline || !ui.networkSynced))
    val miningOwnsLocalState = ui.mining.running &&
        ui.nodeStatus != ServiceStatus.Online
    val nodeChangingState = ui.nodeStatus == ServiceStatus.Starting || ui.nodeStatus == ServiceStatus.Stopping
    val nodeFullyOn = ui.nodeStatus == ServiceStatus.Online
    val nodeWarming = ui.nodeStatus == ServiceStatus.Starting ||
        ui.nodeStatus == ServiceStatus.Stopping
    val nodeOn = nodeFullyOn || nodeWarming
    val canStartNode = ui.sessionUnlocked &&
        ui.nodeStatus != ServiceStatus.Online &&
        !nodeChangingState &&
        !miningOwnsLocalState
    val canStopNode = ui.nodeStatus == ServiceStatus.Online || ui.nodeStatus == ServiceStatus.Starting
    val nodeSwitchEnabled = if (nodeOn) canStopNode else canStartNode
    val dotOn = ZTheme.semantics.success
    val dotWarming = ZTheme.semantics.warning
    val dotOff = MaterialTheme.colorScheme.onSurfaceVariant
    val nodeDotColor = when {
        nodeFullyOn -> dotOn
        nodeWarming -> dotWarming
        else -> dotOff
    }
    val nodeStateLabel = when {
        nodeFullyOn -> "ON"
        nodeWarming -> "WARMING"
        else -> "OFF"
    }
    LaunchedEffect(nodeProgressActive) {
        if (nodeProgressActive) {
            nodeProgressStartedAt = System.currentTimeMillis()
        }
    }

    com.zsilent.core.ui.onboarding.NoirScreenShell(
        eyebrow = "Node",
        title = "Zoka core runtime",
        subtitle = "Operate your local node — the source of truth for balances, mining and privacy."
    ) {
        // Estado explicito del nodo. El prototipo solo distingue ONLINE/OFFLINE;
        // aca hay un cuarto caso que la app ya conocia y no mostraba: el nodo
        // esta Online pero su RPC todavia no responde o la cadena no alcanzo la
        // punta. Eso no es "encendido" ni es "apagado" — es warming, y es
        // justamente cuando uno se pregunta por que no puede minar.
        val nodeReady = nodeFullyOn && ui.localRpcOnline && ui.networkSynced
        val nodeError = ui.nodeStatus == ServiceStatus.Error
        val stateLabel = when {
            nodeError -> "ERROR"
            nodeReady -> "READY"
            nodeFullyOn || nodeWarming -> "WARMING"
            else -> "OFFLINE"
        }
        val stateTone = when {
            nodeError -> ZTone.Err
            nodeReady -> ZTone.On
            nodeFullyOn || nodeWarming -> ZTone.Warn
            else -> ZTone.Off
        }

        Panel(title = "Node controls", meta = ui.nodeStatus.name) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        stateLabel,
                        style = ZTheme.text.monoDisplay,
                        color = when {
                            nodeError -> ZTheme.semantics.danger
                            nodeReady -> ZTheme.semantics.success
                            nodeFullyOn || nodeWarming -> ZTheme.semantics.warning
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Pill("rpc ${if (ui.localRpcOnline) "online" else "waiting"}",
                             if (ui.localRpcOnline) ZTone.On else ZTone.Warn)
                        Pill("chain ${if (ui.networkSynced) "synced" else "syncing"}",
                             if (ui.networkSynced) ZTone.On else ZTone.Warn)
                        Pill("binaries ${if (ui.zokaReady) "ready" else "missing"}",
                             if (ui.zokaReady) ZTone.On else ZTone.Err)
                        Pill("session ${if (ui.sessionUnlocked) "unlocked" else "locked"}",
                             if (ui.sessionUnlocked) ZTone.On else ZTone.Warn)
                    }
                }

                // Botones en lugar del interruptor, pero con la MISMA logica de
                // habilitacion: canStartNode / canStopNode. Un boton que acepta
                // el clic y no hace nada es peor que un interruptor gris.
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (nodeOn) {
                        ZButton(
                            onClick = { if (canStopNode) appState.stopNode() },
                            variant = ZButtonVariant.Danger,
                            enabled = canStopNode,
                        ) {
                            Icon(Icons.Outlined.PowerSettingsNew, null, modifier = Modifier.size(14.dp))
                            ZButtonText("Stop node")
                        }
                    } else {
                        ZButton(
                            onClick = { if (canStartNode) appState.startNode(autoMine = false) },
                            variant = ZButtonVariant.Accent,
                            enabled = canStartNode,
                        ) {
                            Icon(Icons.Outlined.PowerSettingsNew, null, modifier = Modifier.size(14.dp))
                            ZButtonText("Start node")
                        }
                    }
                    // El nodo v2 se sincroniza solo con sus pares: no hay
                    // sincronización que forzar desde acá.
                }
            }

            val nodeHint = when {
                nodeWarming && !nodeFullyOn -> "Node is starting. Wait for RPC and sync warmup (can take up to a minute)."
                nodeReady -> "Node is online and aligned with the network."
                nodeFullyOn -> "Node process is up; waiting for RPC and chain sync before it is fully usable."
                miningOwnsLocalState -> "Mining owns the chain state. Stop mining first to free the node."
                !ui.sessionUnlocked -> "Unlock the wallet session first. ZSilent will not ask for the password again on this panel."
                else -> "Starting the node runs it in node-only mode (no mining)."
            }
            HintText(nodeHint)
            if (miningOwnsLocalState) {
                ErrorText("Mining is already using the chain state. Stop that miner first, or run node + mining from ZSilent as one integrated session.")
            }
        }

        if (nodeProgressActive) {
            RuntimeProgressPanel(
                title = "Node startup",
                phase = if (ui.nodeStatus == ServiceStatus.Starting) "Launching node process" else "Waiting for RPC",
                detail = if (ui.miningSyncReady) "Node chain is close enough to the network head. Mining can be enabled." else "The process is alive; ZSilent is waiting for node RPC, peer warmup and chain sync.",
                startedAtMillis = nodeProgressStartedAt,
                rows = listOf(
                    "Node RPC" to if (ui.localRpcOnline) "online" else "waiting",
                    "P2P peers" to ui.localConnectedPeers.toString(),
                    "Node height" to ui.chainHeight.toString(),
                    "Network height" to ui.networkHeight.toString(),
                    "Remaining" to ui.syncRemainingBlocks.toString(),
                    "Mempool" to ui.pendingPrivateTransfers.count.toString()
                )
            )
        }

        Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(1.dp)) {
            StatusCard("Status", ui.nodeStatus.name, if (ui.localRpcOnline) "node RPC online" else "node RPC waiting", Modifier.weight(1f))
            StatusCard("Height", ui.chainHeight.toString(), "node chain tip", Modifier.weight(1f))
            StatusCard("Mempool", ui.pendingPrivateTransfers.count.toString(), "payments waiting", Modifier.weight(1f))
            StatusCard(
                "Peers",
                ui.localConnectedPeers.toString(),
                ui.nodeV2?.peers?.let { "${it.outbound} out · ${it.inbound} in" } ?: "not reported",
                Modifier.weight(1f)
            )
            // El prototipo muestra ETA junto a las alturas. Se deriva de los
            // bloques que faltan; si ya esta sincronizado no hay nada que
            // estimar y se muestra un guion en vez de un cero enganoso.
            StatusCard(
                "ETA",
                if (ui.networkSynced || ui.syncRemainingBlocks <= 0L) "—"
                else "${maxOf(1L, ui.syncRemainingBlocks / 120L)} min",
                if (ui.networkSynced) "synced" else "to chain tip",
                Modifier.weight(1f)
            )
        }

        // Dos columnas, como el prototipo: a la izquierda lo que necesita
        // ancho -- sincronizacion y tabla de peers --, y a la derecha una
        // columna angosta con todo lo que describe COMO se alcanza este nodo:
        // su RPC, su estado de red, sus endpoints y su bootstrap.
        //
        // No se elimino ningun panel; solo se reacomodaron.
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(ZTheme.spacing.gap)
        ) {
            Column(
                Modifier.weight(1.6f),
                verticalArrangement = Arrangement.spacedBy(ZTheme.spacing.gap)
            ) {
                NetworkSyncPanel(ui)
                NodePeerTable(ui)
            }
            Column(
                Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(ZTheme.spacing.gap)
            ) {
                Panel(title = "Zoka node", meta = if (ui.localRpcOnline) "online" else "offline") {
                    KeyValueRow("RPC", if (ui.localRpcOnline) "online" else "offline")
                    KeyValueRow("RPC address", ZokaNetworkConfig.displayUrl(ui.localRpcUrl))
                    KeyValueRow("Data", ZokaNetworkConfig.dataDir())
                    KeyValueRow("Zoka binaries", if (ui.zokaReady) "ready" else "missing")
                }

                Panel(title = "Network state", meta = ZokaNetworkConfig.Network) {
                    val v2 = ui.nodeV2
                    KeyValueRow("P2P mesh", if (ui.localConnectedPeers > 0) "connected" else "isolated")
                    KeyValueRow("Connected peers", ui.localConnectedPeers.toString())
                    KeyValueRow("Outbound · inbound", v2?.peers?.let { "${it.outbound} · ${it.inbound}" } ?: "not reported")
                    KeyValueRow("Known peers", v2?.peers?.known?.toString() ?: "not reported")
                    KeyValueRow("Best peer height", v2?.peers?.bestHeight?.takeIf { it > 0 }?.toString() ?: "no outbound peer")
                    KeyValueRow(
                        "Checkpoint",
                        v2?.checkpoint?.let { "#${it.height} · ${if (it.followed) "on this chain" else "not on this chain yet"}" } ?: "none yet"
                    )
                    KeyValueRow("Emission", "%.4f ${com.zsilent.core.config.ZokaNetworkConfig.Ticker}".format(ui.stats.emissionZka))
                    KeyValueRow(
                        if (com.zsilent.core.config.ZokaNetworkConfig.IsTestnet) "Short addresses" else "Addresses",
                        v2?.directory?.let { "${it.addresses} known · ${it.publishedHere} published here" } ?: "not reported"
                    )
                }
            Panel(title = "Node identity", meta = "what a seed pins") {
                Text(
                    "Your node's network identity: its endpoint and the fingerprint of its ML-DSA key. A seed in the network manifest is pinned by these two values; peers reach it through iroh, with no open port.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall
                )
                if (ui.nodeEndpointId.isNotBlank()) {
                    CopyableKeyValueRow("Endpoint id", ui.nodeEndpointId)
                    CopyableKeyValueRow("ML-DSA key id", ui.nodeKeyId)
                } else {
                    KeyValueRow("Endpoint id", if (ui.localRpcOnline) "reading…" else "start the node to view")
                }
            }
            }
        }

    }
}


/**
 * Tabla de peers, siguiendo el prototipo.
 *
 * **Faltan dos columnas del prototipo a proposito.** Alli la tabla muestra
 * LATENCY y HEIGHT por peer, pero `PeerInfo` solo tiene `peerId`, `transport` y
 * `address`. El prototipo puede mostrarlas porque son datos inventados;
 * conseguirlas de verdad significa exponerlas desde el RPC del nodo, que es
 * trabajo del lado Rust y no de la interfaz.
 *
 * Se conserva el desglose Tor/directo/total, que el prototipo no tiene y que
 * dice de un vistazo si estas saliendo por onion o en claro.
 */
/** Quién es un par: una semilla de Zoka (por el manifiesto del nodo) u otro nodo, y su punta. */
internal fun peerWho(peer: PeerInfo): String {
    val who = when {
        peer.seed == "pinned" -> "Pinned peer"
        peer.seed != null -> "Zoka · ${peer.seed}"
        peer.transport == "outbound" || peer.transport == "inbound" -> "Not Zoka"
        else -> peer.address ?: "—"
    }
    return peer.height?.let { "$who · tip $it" } ?: who
}

@Composable
private fun NodePeerTable(ui: ZSilentUiState) {
    val scheme = MaterialTheme.colorScheme
    Panel(contentPadding = PaddingValues(0.dp)) {
        Column(Modifier.padding(ZTheme.spacing.panel), verticalArrangement = Arrangement.spacedBy(ZTheme.spacing.gap)) {
            PanelHeader(
                title = "Peer table",
                subtitle = "Your own node's view — serverless, no central directory",
                right = { Pill("${ui.localConnectedPeers} connected", if (ui.localConnectedPeers > 0) ZTone.On else ZTone.Off) }
            )
            // El nodo v2 cuenta sus sesiones: las que abrió él y las que le
            // abrieron. No lista los pares ni va por Tor.
            val peers = ui.nodeV2?.peers
            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(ZTheme.spacing.gap)) {
                StatusCard("Outbound", peers?.outbound?.toString() ?: "—", "sessions this node opened", Modifier.weight(1f))
                StatusCard("Inbound", peers?.inbound?.toString() ?: "—", "sessions to this node", Modifier.weight(1f))
                StatusCard("Total", ui.localConnectedPeers.toString(), if (peers?.relay == true) "iroh · relays" else "iroh · direct", Modifier.weight(1f))
            }
        }
        if (ui.peers.isEmpty()) {
            Box(Modifier.padding(ZTheme.spacing.panel)) {
                EmptyState(
                    if (ui.localConnectedPeers > 0) "${ui.localConnectedPeers} session(s) open"
                    else if (ui.localRpcOnline) "No connected peers yet" else "Node offline",
                    sub = if (ui.localConnectedPeers > 0) "This node reports how many sessions it holds, not who they are (it lists them from 5.1.4 on)."
                          else if (ui.localRpcOnline) "Dialing the seeds over iroh."
                          else "Start the node to see connected peers."
                )
            }
        } else {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = ZTheme.spacing.panel, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                listOf("ENDPOINT" to 3f, "SESSION" to 1.2f, "WHO" to 2f).forEach { (label, w) ->
                    Text(label, modifier = Modifier.weight(w), style = ZTheme.text.fieldLabel, color = scheme.onSurfaceVariant)
                }
                Box(Modifier.width(40.dp))
            }
            HorizontalDivider(color = scheme.outlineVariant)
            ui.peers.take(24).forEach { peer ->
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = ZTheme.spacing.panel, vertical = ZTheme.spacing.row),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Truncate(peer.peerId, head = 14, tail = 6, modifier = Modifier.weight(3f), color = scheme.onSurface)
                    Box(Modifier.weight(1.2f)) {
                        Pill(
                            when (peer.transport) {
                                "outbound" -> "out"
                                "inbound" -> "in"
                                else -> peer.transport
                            },
                            when (peer.transport.lowercase()) {
                                "inbound", "tor" -> ZTone.Info
                                "outbound", "direct" -> ZTone.Default
                                else -> ZTone.Off
                            }
                        )
                    }
                    Text(
                        peerWho(peer),
                        modifier = Modifier.weight(2f),
                        style = ZTheme.text.mono,
                        color = scheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Box(Modifier.width(40.dp)) { CopyIconButton(peer.peerId) }
                }
                HorizontalDivider(color = scheme.outlineVariant.copy(alpha = 0.6f))
            }
        }
    }
}

@Composable
fun MiningScreen(ui: ZSilentUiState, appState: ZSilentAppState) {
    var miningRequestActive by remember { mutableStateOf(false) }
    var miningProgressStartedAt by remember { mutableStateOf(System.currentTimeMillis()) }
    var threads by remember(ui.mining.availableCpuThreads) {
        mutableStateOf(ui.mining.availableCpuThreads.coerceAtLeast(1).toString())
    }
    val activeWallet = activeLocalWallet(ui)
    val parsedThreads = threads.toIntOrNull()?.coerceAtLeast(1)
    val rewardAddress = activeWallet?.address ?: ui.activeWalletAddress
    val localMiningWallets = ui.wallets.filter { com.zsilent.core.config.ZokaNetworkConfig.isAddress(it.address) }
    val effectiveHashrate = maxOf(ui.mining.hashrateHps, ui.stats.reportedHashrateHps)
    val miningFaulted = !ui.miningDiagnostic.isNullOrBlank() || ui.miningStatus == ServiceStatus.Error
    val nodeChangingState = ui.nodeStatus == ServiceStatus.Starting || ui.nodeStatus == ServiceStatus.Stopping
    val integratedMining = ui.nodeStatus == ServiceStatus.Online &&
        (ui.localMiningEnabled || ui.mining.running || ui.miningStatus == ServiceStatus.Starting) &&
        !ui.miningControlledByApp
    val externalMining = ui.mining.running && !ui.miningControlledByApp && ui.nodeStatus != ServiceStatus.Online
    val miningProgressActive = miningRequestActive ||
        ui.miningStatus == ServiceStatus.Starting ||
        (ui.mining.running && effectiveHashrate <= 0L && !miningFaulted)
    val canStart = ui.zokaReady &&
        com.zsilent.core.config.ZokaNetworkConfig.isAddress(rewardAddress) &&
        ui.sessionUnlocked &&
        parsedThreads != null &&
        ui.miningSyncReady &&
        ui.miningStatus != ServiceStatus.Starting &&
        !ui.mining.running &&
        !nodeChangingState
    val canStopMining = ui.miningControlledByApp || integratedMining || ui.localMiningEnabled
    LaunchedEffect(ui.mining.running, ui.miningStatus, ui.nodeStatus, ui.miningBlockReason, ui.miningDiagnostic) {
        if ((ui.mining.running && effectiveHashrate > 0L) ||
            ui.miningStatus == ServiceStatus.Error ||
            ui.nodeStatus == ServiceStatus.Error ||
            ui.miningBlockReason != null ||
            ui.miningDiagnostic != null
        ) {
            miningRequestActive = false
        }
    }

    com.zsilent.core.ui.onboarding.NoirScreenShell(
        eyebrow = "Mining",
        title = "Solo mining",
        subtitle = "Contribute hashrate directly to the network. All rewards land in your local wallet."
    ) {
        // El panel "Mining controls" se fundio en el de hashrate en vivo.

        // Mismo cartel que Node: una palabra grande que dice de una si esto
        // esta trabajando o no.
        SoloMiningStateBanner(
            ui = ui,
            hashrate = effectiveHashrate,
            faulted = miningFaulted,
            canStart = canStart,
            canStop = canStopMining,
            threads = parsedThreads,
            onStart = { parsedThreads?.let { t -> miningRequestActive = true; appState.startMining(t) } },
            onStop = { appState.stopMining() },
        )

        if (miningProgressActive && !miningFaulted) {
            RuntimeProgressPanel(
                title = "Mining warmup",
                phase = when {
                    ui.nodeStatus == ServiceStatus.Starting -> "Starting integrated node"
                    ui.miningStatus == ServiceStatus.Starting -> "Launching miner"
                    ui.mining.running && effectiveHashrate <= 0L -> "Benchmarking hashrate"
                    else -> "Waiting for first mining snapshot"
                },
                detail = "This can take a little while while the node opens the chain DB, warms sync and initializes PoW.",
                startedAtMillis = miningProgressStartedAt,
                rows = listOf(
                    "Node" to ui.nodeStatus.name,
                    "Sync" to if (ui.networkSynced) "OK synced" else "${ui.syncRemainingBlocks} block(s) remaining",
                    "Hashrate" to formatHashrate(effectiveHashrate),
                    "Height" to ui.mining.chainHeight.toString(),
                    "Threads" to (parsedThreads ?: ui.mining.availableCpuThreads.coerceAtLeast(1)).toString()
                )
            )
        }

        Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(1.dp)) {
            StatusCard(
                "Status",
                ui.miningStatus.name,
                when {
                    !ui.miningSyncReady -> "sync locked"
                    miningFaulted -> "check logs"
                    ui.miningControlledByApp -> "ZSilent miner"
                    ui.localMiningEnabled || ui.mining.running -> "node or external miner"
                    else -> "idle"
                },
                Modifier.weight(1f)
            )
            StatusCard("Hashrate", formatHashrate(effectiveHashrate), ui.mining.algorithm.ifBlank { "waiting" }, Modifier.weight(1f))
            StatusCard("Peers", ui.localConnectedPeers.toString(), "connected via p2p", Modifier.weight(1f))
            StatusCard("Height", ui.chainHeight.toString(), "network ${ui.networkHeight}", Modifier.weight(1f))
        }

        // Dos columnas como el prototipo: hashrate en vivo a la izquierda con
        // sus estadisticas y sus controles, recompensas a la derecha.
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(ZTheme.spacing.gap)) {
            MiningLivePanel(
                ui = ui,
                hashrate = effectiveHashrate,
                running = ui.mining.running || ui.localMiningEnabled,
                threads = parsedThreads ?: 1,
                canStart = canStart,
                canStop = canStopMining,
                onThreads = { threads = it.toString() },
                onStart = { parsedThreads?.let { t -> miningRequestActive = true; appState.startMining(t) } },
                onStop = { appState.stopMining() },
                hint = when {
                    externalMining -> "Mining is running outside ZSilent."
                    ui.mining.running && effectiveHashrate <= 0L -> "Mining is running. Measuring hashrate; the first sample lands after the first PoW solve."
                    ui.mining.running -> "Mining is running alongside the node."
                    !ui.sessionUnlocked -> "Unlock the wallet session first."
                    ui.nodeStatus != ServiceStatus.Online -> "Start the node before mining."
                    !ui.miningSyncReady -> "Chain is still syncing. Mining unlocks once the node reaches the network head."
                    !com.zsilent.core.config.ZokaNetworkConfig.isAddress(rewardAddress) -> "Select a wallet with a full Zoka Quantic address before mining."
                    else -> "Starting the miner runs it alongside the node."
                },
                blockReason = ui.miningBlockReason,
                diagnostic = ui.miningDiagnostic,
                externalMining = externalMining,
                modifier = Modifier.weight(2f),
            )
            MiningRewardsPanel(ui = ui, rewardAddress = rewardAddress, modifier = Modifier.weight(1f))
        }

        MiningPreflightPanel(
            sessionUnlocked = ui.sessionUnlocked,
            nodeOnline = ui.nodeStatus == ServiceStatus.Online,
            syncReady = ui.miningSyncReady,
            rewardAddressOk = com.zsilent.core.config.ZokaNetworkConfig.isAddress(rewardAddress),
            threadsOk = (parsedThreads ?: 0) >= 1,
            binariesOk = ui.zokaReady,
        )

        // Network sync va aca abajo y a todo el ancho: es contexto de red,
        // no un control de mineria, asi que no compite con el grafico ni
        // con el pre-flight por la atencion de arriba.
        NetworkSyncPanel(ui)

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Panel(title = "Reward target", meta = "address only", modifier = Modifier.weight(1f)) {
                CopyableKeyValueRow("Wallet", activeWallet?.name ?: ui.activeWalletName.ifBlank { "not selected" })
                CopyableKeyValueRow("Address", activeWallet?.address ?: rewardAddress.ifBlank { "not selected" })
                KeyValueRow("Available CPU", ui.mining.availableCpuThreads.coerceAtLeast(1).toString())
                KeyValueRow("Mode", ui.mining.mode.ifBlank { "pow-${ZokaNetworkConfig.Network}" })
                KeyValueRow("Connected peers", ui.localConnectedPeers.toString())
                KeyValueRow("Reported network hashrate", formatHashrate(maxOf(ui.stats.reportedHashrateHps, effectiveHashrate)))
                if (!com.zsilent.core.config.ZokaNetworkConfig.isAddress(rewardAddress)) {
                    ErrorText("Select a wallet with a full Zoka Quantic address before mining.")
                }
                if (ui.mining.legacyPowSimDetected) {
                    ErrorText("Legacy mining state detected. Reset the old pow-sim state before mining.")
                }
            }

            Panel(title = "Active wallet funds", meta = "personal", modifier = Modifier.weight(1f)) {
                KeyValueRow("Available", activeWalletAvailable(ui, activeWallet))
                KeyValueRow("Locked", activeWalletLocked(ui, activeWallet))
                KeyValueRow("Total", activeWalletTotal(ui, activeWallet))
                KeyValueRow("Transactions", activeWallet?.txCount?.toString() ?: ui.walletHistory.count.toString())
                KeyValueRow("Maturity", "${ui.mining.coinbaseMaturityBlocks} blocks")
            }
        }

        Panel(title = "Mining accounts", meta = "${localMiningWallets.size} eligible") {
            if (localMiningWallets.isEmpty()) {
                EmptyState("No wallet addresses found.")
            } else {
                localMiningWallets.take(6).forEach { wallet ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(wallet.name, modifier = Modifier.weight(0.8f))
                        MonoText("available ${privateBalanceLabel(ui, null, wallet.balance)}", modifier = Modifier.weight(1f))
                        MonoText("locked ${privateBalanceLabel(ui, null, wallet.lockedBalance)}", modifier = Modifier.weight(1f))
                        CopyIconButton(ui.shownAddress(wallet.address))
                    }
                }
            }
        }

        Panel(title = "Node pending transfers", meta = "${ui.pendingPrivateTransfers.count} queued") {
            KeyValueRow("Queue", ui.pendingPrivateTransfers.count.toString())
            KeyValueRow("Node DB", ui.pendingPrivateTransfers.db.ifBlank { ".zoka/${ZokaNetworkConfig.Network}/blockchain.db" })
            if (ui.pendingPrivateTransfers.pendingPrivateTxHashes.isEmpty()) {
                EmptyState("No transfers waiting for mining.")
            } else {
                ui.pendingPrivateTransfers.pendingPrivateTxHashes.take(8).forEachIndexed { index, hash ->
                    CopyableKeyValueRow("Tx ${index + 1}", hash)
                }
            }
        }
    }
}


/**
 * Hashrate en vivo con sus estadisticas y sus controles, como el prototipo.
 *
 * Las barras van en el azul de la paleta de metricas: es el unico color de la
 * pantalla, y con el minero parado bajan al 25% de opacidad en vez de
 * desaparecer, para que se lea "apagado" y no "colgado".
 *
 * Los controles viven aca y no en un panel aparte: arrancar el minero y elegir
 * hilos son decisiones que se toman mirando el grafico.
 */
/**
 * Cartel de estado del minado solo, hermano del de Node.
 *
 * `MINING` sale del hashrate real, no de que el usuario haya pulsado el boton:
 * el nodo puede aceptar la orden y tardar en dar la primera muestra, y decir
 * que mina antes de que mine es justamente lo que confundia.
 */
@Composable
private fun SoloMiningStateBanner(
    ui: ZSilentUiState,
    hashrate: Long,
    faulted: Boolean,
    canStart: Boolean,
    canStop: Boolean,
    threads: Int?,
    onStart: () -> Unit,
    onStop: () -> Unit,
) {
    val running = ui.mining.running || ui.localMiningEnabled
    val label = when {
        faulted || ui.miningStatus == ServiceStatus.Error -> "ERROR"
        running && hashrate > 0L -> "MINING"
        running || ui.miningStatus == ServiceStatus.Starting -> "WARMING"
        else -> "OFFLINE"
    }
    val tint = when (label) {
        "MINING" -> ZTheme.semantics.success
        "WARMING" -> ZTheme.semantics.warning
        "ERROR" -> ZTheme.semantics.danger
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Panel(title = "Solo mining", meta = label.lowercase()) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(label, style = ZTheme.text.monoDisplay, color = tint)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Pill(
                        "chain ${if (ui.miningSyncReady) "synced" else "syncing"}",
                        if (ui.miningSyncReady) ZTone.On else ZTone.Warn
                    )
                    Pill(
                        "session ${if (ui.sessionUnlocked) "unlocked" else "locked"}",
                        if (ui.sessionUnlocked) ZTone.On else ZTone.Warn
                    )
                }
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (running) {
                    ZButton(onClick = onStop, variant = ZButtonVariant.Danger, enabled = canStop) {
                        Icon(Icons.Outlined.PowerSettingsNew, null, modifier = Modifier.size(14.dp))
                        ZButtonText("Stop miner")
                    }
                } else {
                    ZButton(onClick = onStart, variant = ZButtonVariant.Accent, enabled = canStart) {
                        Icon(Icons.Outlined.PowerSettingsNew, null, modifier = Modifier.size(14.dp))
                        ZButtonText("Start miner")
                    }
                }
            }
        }
        HintText(
            when (label) {
                "ERROR" -> "The miner reported a problem. Check Logs for the reason."
                "MINING" -> "Mining with ${threads ?: 1} thread(s). Rewards land in your local wallet."
                "WARMING" -> "The miner is up; the first hashrate sample lands after the first PoW solve."
                else -> "Idle. Starting the miner runs it alongside the node."
            }
        )
    }
}

@Composable
private fun MiningLivePanel(
    ui: ZSilentUiState,
    hashrate: Long,
    running: Boolean,
    threads: Int,
    canStart: Boolean,
    canStop: Boolean,
    onThreads: (Int) -> Unit,
    onStart: () -> Unit,
    onStop: () -> Unit,
    hint: String,
    blockReason: String?,
    diagnostic: String?,
    externalMining: Boolean,
    modifier: Modifier = Modifier,
) {
    val current = rememberUpdatedState(hashrate)
    val live = rememberUpdatedState(running)
    val samples = remember { mutableStateListOf<Long>().apply { repeat(30) { add(0L) } } }
    LaunchedEffect(Unit) {
        while (true) {
            delay(700)
            samples.removeAt(0)
            samples.add(if (live.value) current.value else 0L)
        }
    }
    val max = maxOf(1L, samples.maxOrNull() ?: 1L)
    val bar = ZTheme.metrics.live
    val maxThreads = ui.mining.availableCpuThreads.coerceAtLeast(1)

    Panel(modifier = modifier) {
        PanelHeader(
            title = "Live hashrate",
            subtitle = "Last ~20 seconds · peak " + formatHashrate(max),
            right = { Pill(if (running) "running" else "idle", if (running) ZTone.On else ZTone.Off) }
        )
        Row(
            modifier = Modifier.fillMaxWidth().height(132.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            samples.forEach { value ->
                val fraction = (value.toFloat() / max.toFloat()).coerceIn(0.04f, 1f)
                Box(
                    Modifier
                        .weight(1f)
                        .fillMaxHeight(fraction)
                        .alpha(if (running) 1f else 0.25f)
                        .background(bar, RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp))
                )
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(ZTheme.spacing.gap)) {
            Stat("Threads", "" + threads + " / " + maxThreads, modifier = Modifier.weight(1f))
            Stat("Height", ui.chainHeight.toString(), modifier = Modifier.weight(1f))
            Stat("Difficulty", ui.stats.difficulty.toString(), modifier = Modifier.weight(1f))
            Stat("Peers", ui.localConnectedPeers.toString(), modifier = Modifier.weight(1f))
        }
        ThinDivider()
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (running) {
                ZButton(onClick = onStop, variant = ZButtonVariant.Danger, enabled = canStop) {
                    Icon(Icons.Outlined.PowerSettingsNew, null, modifier = Modifier.size(14.dp))
                    ZButtonText("Stop miner")
                }
            } else {
                ZButton(onClick = onStart, variant = ZButtonVariant.Accent, enabled = canStart) {
                    Icon(Icons.Outlined.PowerSettingsNew, null, modifier = Modifier.size(14.dp))
                    ZButtonText("Start miner")
                }
            }
            ZLabel("Threads")
            // Las opciones se DERIVAN del hardware, no son una lista fija.
            //
            // El prototipo muestra 1/2/4 y una lista fija filtrada capaba en 8:
            // en una maquina de 16 nucleos nunca habrias podido usar mas de la
            // mitad. availableCpuThreads viene de available_parallelism() del
            // nodo, o sea el conteo real, y de ahi salen los escalones: minimo,
            // dos, mitad, tres cuartos y todo. Siempre incluye el maximo.
            val options = listOf(1, 2, maxThreads / 2, (maxThreads * 3) / 4, maxThreads)
                .map { it.coerceIn(1, maxThreads) }
                .distinct()
                .sorted()
            SegmentedSelector(
                options = options.map { it.toString() },
                selected = threads.toString(),
                onSelect = { onThreads(it.toIntOrNull() ?: 1) },
                enabled = !running,
                modifier = Modifier.widthIn(max = 220.dp),
            )
        }

        // La sesion de recompensas y los diagnosticos vivian en un panel aparte
        // mas arriba. Estos textos explican por que el boton esta deshabilitado,
        // asi que su lugar es al lado del boton y no en otra tarjeta.
        SessionReadyCard(
            title = "Reward session",
            ready = ui.sessionUnlocked,
            detail = if (ui.sessionUnlocked) "Unlocked; rewards use the selected wallet session."
                     else "Unlock the wallet first.",
            modifier = Modifier.fillMaxWidth()
        )
        HintText(hint)
        if (externalMining) {
            ErrorText("Mining is active outside ZSilent. The app can monitor it, but stop it from the console that started it.")
        }
        blockReason?.takeIf { it.isNotBlank() }?.let { ErrorText(it) }
        diagnostic?.takeIf { it.isNotBlank() && it != blockReason }?.let { ErrorText(it) }
    }
}

/** Recompensas y madurez del coinbase, como el panel derecho del prototipo. */
@Composable
private fun MiningRewardsPanel(ui: ZSilentUiState, rewardAddress: String, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    Panel(modifier = modifier) {
        PanelHeader(title = "Rewards", subtitle = "Coinbase maturity")
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            ZLabel("Reward address")
            Truncate(
                ui.shownAddress(rewardAddress).ifBlank { "not selected" },
                head = 12, tail = 6,
                color = scheme.onSurface
            )
        }
        // El modelo SI trae el desglose que muestra el prototipo:
        // lockedRewards es lo que esta madurando y totalRewards el acumulado.
        // Antes esto mostraba totalRewards etiquetado como "maturing", que es
        // el total y no lo bloqueado.
        val unlockedAtoms = (ui.mining.totalRewardsAtoms - ui.mining.lockedRewardsAtoms).coerceAtLeast(0L)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(ZTheme.spacing.gap)) {
            Stat(
                "Locked", ui.mining.lockedRewards,
                hint = if (ui.mining.lockedRewardCount > 0) "${ui.mining.lockedRewardCount} maturing" else "maturing",
                tone = ZTone.Warn,
                modifier = Modifier.weight(1f)
            )
            Stat(
                "Unlocked", formatZkaCompact(unlockedAtoms),
                hint = "spendable",
                modifier = Modifier.weight(1f)
            )
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(ZTheme.spacing.gap)) {
            Stat("Blocks mined", ui.mining.blocksMined.toString(), modifier = Modifier.weight(1f))
            Stat("Total", ui.mining.totalRewards, hint = "cumulative", modifier = Modifier.weight(1f))
        }
        Column(
            Modifier
                .fillMaxWidth()
                .background(scheme.surfaceContainerHigh.copy(alpha = 0.5f), MaterialTheme.shapes.small)
                .border(BorderStroke(1.dp, scheme.outlineVariant), MaterialTheme.shapes.small)
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            ZLabel("Next unlock")
            val h = ui.mining.nextRewardUnlockHeight
            Text(
                if (h != null) "block $h" else "—",
                style = ZTheme.text.mono,
                color = scheme.onSurface
            )
            HintText(
                if (ui.mining.nextRewardUnlockInBlocks != null) {
                    "${ui.mining.nextRewardUnlockInBlocks} blocks away · coinbase matures after ${ui.mining.coinbaseMaturityBlocks} confirmations."
                } else {
                    "No maturing rewards. Coinbase matures after ${ui.mining.coinbaseMaturityBlocks} confirmations."
                }
            )
            HintText("Mined rewards stay locked until they reach this depth.")
        }
    }
}

@Composable
private fun MiningPreflightPanel(
    sessionUnlocked: Boolean,
    nodeOnline: Boolean,
    syncReady: Boolean,
    rewardAddressOk: Boolean,
    threadsOk: Boolean,
    binariesOk: Boolean,
) {
    val checks = listOf(
        "Wallet session unlocked" to sessionUnlocked,
        "Node online" to nodeOnline,
        "Chain synced to network head" to syncReady,
        "Reward address configured" to rewardAddressOk,
        "Valid thread count" to threadsOk,
        "Node binaries present" to binariesOk,
    )
    val blocked = checks.count { !it.second }
    Panel(
        title = "Pre-flight",
        meta = if (blocked == 0) "ready" else "$blocked blocking"
    ) {
        checks.forEach { (label, ok) ->
            Row(
                Modifier.fillMaxWidth().padding(vertical = ZTheme.spacing.row / 2),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    label,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Pill(if (ok) "ok" else "blocked", if (ok) ZTone.On else ZTone.Err)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PrivacyScreen(ui: ZSilentUiState, appState: ZSilentAppState) {
    val rpcEndpointLocal = remember(appState) { appState.localRpc.isLocalEndpoint() }
    val nodeOnline = ui.localRpcOnline
    val peers = ui.nodeV2?.peers
    val tor = ui.torEnabled
    // En Modo Tor el nodo no usa UDP ni relays: solo el circuito de Tor.
    val relay = peers?.relay == true && !tor
    val runningServices = com.zsilent.core.ui.servicesRunning(ui)

    // La red va por iroh (QUIC): cada conexión negocia el intercambio
    // postcuántico híbrido y cada servidor prueba la identidad ML-DSA que fija
    // su descriptor. Los relays son los de Zoka (relay1 y relay2.zoka.network)
    // y los de n0; el nodo usa el más rápido, y la búsqueda de direcciones es la
    // DNS de n0. Con el Modo Tor el nodo va solo por Tor, a las semillas onion.
    val stateLabel = when {
        !rpcEndpointLocal -> "REMOTE RPC"
        !nodeOnline -> "NODE OFFLINE"
        tor -> "TOR MODE"
        relay -> "IROH · RELAYED"
        else -> "IROH · DIRECT"
    }
    val stateColor = when {
        !rpcEndpointLocal -> ZTheme.semantics.warning
        nodeOnline -> ZTheme.semantics.success
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val notices = buildList {
        if (nodeOnline && relay) {
            add(
                ScreenNotice(
                    title = "The relays see this PC's IP address",
                    detail = "A connection carried by a relay (Zoka's relay1 and relay2.zoka.network, or n0's) and n0's address lookup (pkarr DNS) see this PC's IP and endpoint id. Peers see your endpoint id and what your node asks them. Tor mode hides your IP from all of them. Payments stay private: amounts, owners and memos travel encrypted, inside the STARK.",
                    tone = ZTone.Info
                )
            )
        }
        if (ui.onboardingAutoLockMinutes <= 0) {
            add(
                ScreenNotice(
                    title = "Automatic wallet lock is disabled",
                    detail = "The session remains unlocked until you lock it manually. Configure an inactivity timeout in Settings if this device is shared.",
                    tone = ZTone.Warn
                )
            )
        }
        if (!rpcEndpointLocal) {
            add(
                ScreenNotice(
                    title = "Remote explorer RPC is configured",
                    detail = "Explorer lookups and peer metrics come from another machine, whose network path is unknown here.",
                    tone = ZTone.Warn
                )
            )
        }
    }

    com.zsilent.core.ui.onboarding.NoirScreenShell(
        eyebrow = "Privacy",
        title = "Privacy controls",
        subtitle = "See the network path in use, manage local disclosure, and spot degraded privacy states."
    ) {
        Panel(title = "Privacy runtime", meta = stateLabel.lowercase()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stateLabel, style = ZTheme.text.monoDisplay, color = stateColor)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Pill("post-quantum tls required", ZTone.On)
                    Pill("ml-dsa pinned peers", ZTone.On)
                    Pill(
                        when {
                            tor -> "no relays"
                            relay -> "relays · zoka + n0"
                            else -> "direct only"
                        },
                        if (relay) ZTone.Warn else ZTone.On
                    )
                    Pill(if (tor) "tor mode" else "tor mode off", if (tor) ZTone.On else ZTone.Off)
                }
            }
            HintText(
                "Every connection of the node must negotiate the hybrid post-quantum key exchange (X25519MLKEM768), and each server proves the ML-DSA-65 identity its descriptor pins. Tor mode (Settings → Network) takes the node only through Tor, to the network's onion seeds: no UDP and no relays, so peers do not see this computer's IP."
            )
        }

        Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(1.dp)) {
            StatusCard(
                "Transport",
                if (tor) "tor" else "iroh",
                if (tor) "hybrid TLS inside Tor" else "QUIC, hybrid TLS",
                Modifier.weight(1f)
            )
            StatusCard(
                "Relay",
                if (relay) "zoka + n0" else "none",
                when {
                    tor -> "Tor mode uses none"
                    relay -> "sees IP and endpoint id"
                    else -> "direct connections only"
                },
                Modifier.weight(1f)
            )
            StatusCard("Outbound", peers?.outbound?.toString() ?: "-", "sessions this node opened", Modifier.weight(1f))
            StatusCard("Inbound", peers?.inbound?.toString() ?: "-", "sessions to this node", Modifier.weight(1f))
            StatusCard(
                "Auto-lock",
                if (ui.onboardingAutoLockMinutes > 0) "${ui.onboardingAutoLockMinutes} min" else "Off",
                when {
                    ui.onboardingAutoLockMinutes <= 0 -> "manual lock only"
                    runningServices -> "locks screen · keeps services"
                    else -> "inactivity timeout"
                },
                Modifier.weight(1f)
            )
        }

        if (notices.isNotEmpty()) {
            Panel(title = "Attention", meta = "${notices.size} item(s)") {
                notices.forEach { ScreenNoticeCard(it) }
            }
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(ZTheme.spacing.gap)) {
            Column(Modifier.weight(1.45f), verticalArrangement = Arrangement.spacedBy(ZTheme.spacing.gap)) {
                Panel(title = "Network path", meta = if (tor) "tor" else if (relay) "relayed" else "direct") {
                    KeyValueRow("Transport", if (tor) "Tor, to the onion seeds" else "iroh (QUIC)")
                    KeyValueRow("Key exchange", "X25519MLKEM768, required")
                    KeyValueRow("Peer identity", "ML-DSA-65, pinned by descriptor")
                    KeyValueRow(
                        "Relays",
                        when {
                            tor -> "none (Tor mode)"
                            relay -> "Zoka's (relay1, relay2.zoka.network) and n0's"
                            else -> "none"
                        }
                    )
                    KeyValueRow("Address lookup", if (tor) "none (onion seeds)" else "n0 (pkarr DNS)")
                    KeyValueRow(
                        "Sees your IP",
                        when {
                            tor -> "no peer or relay"
                            relay -> "relay operators and peers"
                            else -> "peers"
                        }
                    )
                    KeyValueRow("Payments", "private: STARK proofs, encrypted notes")
                    HintText(
                        if (tor) {
                            "What the network sees: your endpoint id and what your node asks, not your IP. What stays private: amounts, owners, memos and which note a payment spends."
                        } else {
                            "What the network sees: your IP, your endpoint id and what your node asks. What stays private: amounts, owners, memos and which note a payment spends."
                        }
                    )
                }
            }

            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(ZTheme.spacing.gap)) {
                Panel(title = "Local disclosure", meta = if (ui.balancesHidden) "balances hidden" else "balances visible") {
                    ToggleRow("Hide balances on screen", ui.balancesHidden) { appState.toggleBalances() }
                    HintText("This changes only how balances are rendered in ZSilent; it does not change wallet or chain data.")
                    ThinDivider()
                    KeyValueRow("Wallet session", if (ui.sessionUnlocked && !ui.appLocked) "unlocked" else "locked")
                    ZButton(
                        onClick = { appState.lockApp("Locked manually.") },
                        variant = ZButtonVariant.Outline,
                        enabled = !ui.appLocked
                    ) {
                        Icon(Icons.Outlined.Lock, null, modifier = Modifier.size(14.dp))
                        ZButtonText("Lock wallet & stop services")
                    }
                    HintText("Manually locking clears the wallet session and stops the node, mining, and Tor. Automatic inactivity lock clears the session and keeps running services active.")
                }

                Panel(
                    title = "Chain explorer",
                    meta = "${if (ui.explorerEnabled) "enabled" else "off"} · ${if (rpcEndpointLocal) "local RPC" else "remote RPC"}"
                ) {
                    ToggleRow("Show Explorer section", ui.explorerEnabled) { appState.setExplorerEnabled(it) }
                    HintText(
                        if (rpcEndpointLocal) {
                            "Explorer reads the block summaries of the node on this machine."
                        } else {
                            "Lookups use the configured remote node."
                        }
                    )
                    KeyValueRow(
                        "Configured RPC",
                        "${if (rpcEndpointLocal) "local" else "remote"} · ${if (ui.localRpcOnline) "online" else "offline"}"
                    )
                    KeyValueRow(
                        "Chain data",
                        when {
                            !ui.localRpcOnline -> "unavailable"
                            ui.syncRemainingBlocks <= 0L -> "at observed tip"
                            else -> "not at network tip"
                        }
                    )
                }
            }
        }

        Panel(title = "Live privacy posture", meta = "current UI state") {
            PostureRow("Hybrid TLS", true, "required on every connection")
            PostureRow("Relay", !relay, if (relay) "relays see your IP" else "none")
            PostureRow("Tor mode", tor, if (tor) "on · IP hidden from peers" else "off · optional")
            PostureRow("On-screen balances", ui.balancesHidden, if (ui.balancesHidden) "hidden" else "visible")
            PostureRow("Wallet session", ui.appLocked, if (ui.sessionUnlocked && !ui.appLocked) "unlocked" else "locked")
            PostureRow(
                "Automatic lock",
                ui.onboardingAutoLockMinutes > 0,
                when {
                    ui.onboardingAutoLockMinutes <= 0 -> "disabled"
                    runningServices -> "${ui.onboardingAutoLockMinutes} min · keeps services"
                    else -> "${ui.onboardingAutoLockMinutes} min"
                }
            )
        }
    }
}


/** A live value that is either in its preferred state or needs review. */
@Composable
private fun PostureRow(label: String, ok: Boolean, value: String) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = ZTheme.spacing.row / 2),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Pill(value, if (ok) ZTone.On else ZTone.Warn)
    }
}

private data class ScreenNotice(
    val title: String,
    val detail: String,
    val tone: ZTone
)

@Composable
private fun ScreenNoticeCard(notice: ScreenNotice) {
    val tint = when (notice.tone) {
        ZTone.On -> ZTheme.semantics.success
        ZTone.Warn -> ZTheme.semantics.warning
        ZTone.Err -> ZTheme.semantics.danger
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val icon = when (notice.tone) {
        ZTone.Err -> Icons.Outlined.ErrorOutline
        ZTone.Warn -> Icons.Outlined.WarningAmber
        ZTone.On -> Icons.Outlined.CheckCircle
        else -> Icons.Outlined.Info
    }
    val shape = MaterialTheme.shapes.small
    Row(
        Modifier
            .fillMaxWidth()
            .background(tint.copy(alpha = 0.08f), shape)
            .border(BorderStroke(1.dp, tint.copy(alpha = 0.30f)), shape)
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(notice.title, style = MaterialTheme.typography.labelLarge, color = tint)
            Text(notice.detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

private data class DisplayLogBuffer(
    val entries: List<RuntimeLog>,
    val compactedMiningProgress: Int
)

/** Keep one live mining sample without letting periodic progress own the table. */
private fun compactRuntimeLogs(logs: List<RuntimeLog>): DisplayLogBuffer {
    var keptMiningProgress = false
    var compacted = 0
    val visible = buildList {
        logs.forEach { log ->
            val miningProgress = log.source.equals("mining", ignoreCase = true) &&
                Regex("""\bmining:\s*progress\b""", RegexOption.IGNORE_CASE).containsMatchIn(log.message)
            when {
                !miningProgress -> add(log)
                !keptMiningProgress -> {
                    add(log)
                    keptMiningProgress = true
                }
                else -> compacted++
            }
        }
    }
    return DisplayLogBuffer(visible, compacted)
}

internal enum class NetworkSignalKind {
    TorOnionResolution,
    IrohRoute,
    ChainServe,
    Iroh,
    Gossip,
    P2P
}

internal data class NetworkSignalSummary(
    val kind: NetworkSignalKind,
    val count: Int,
    val latest: RuntimeLog,
    val level: LogLevel
)

internal fun networkSignalKind(log: RuntimeLog): NetworkSignalKind? {
    val message = log.message.lowercase()
    return when {
        log.source.equals("tor", ignoreCase = true) &&
            "reason resolve failed" in message &&
            (".onion" in message || "hsdir" in message) -> NetworkSignalKind.TorOnionResolution
        "noq_udp" in message &&
            ("sendmsg error" in message || "networkunreachable" in message || "10051" in message) -> NetworkSignalKind.IrohRoute
        "chain serve connection failed" in message -> NetworkSignalKind.ChainServe
        "iroh" in message || "snapshot" in message -> NetworkSignalKind.Iroh
        "gossip" in message || "block announce" in message -> NetworkSignalKind.Gossip
        Regex("""\bp2p\b|\bpeer (?:connected|disconnected|dialed|accepted)\b""", RegexOption.IGNORE_CASE)
            .containsMatchIn(log.message) -> NetworkSignalKind.P2P
        else -> null
    }
}

internal fun summarizeNetworkSignals(logs: List<RuntimeLog>): List<NetworkSignalSummary> =
    NetworkSignalKind.entries.mapNotNull { kind ->
        val matches = logs.filter { networkSignalKind(it) == kind }
        if (matches.isEmpty()) return@mapNotNull null
        val level = matches.map(::effectiveLogLevel).maxByOrNull {
            when (it) {
                LogLevel.Info -> 0
                LogLevel.Success -> 1
                LogLevel.Warning -> 2
                LogLevel.Error -> 3
            }
        } ?: LogLevel.Info
        NetworkSignalSummary(kind, matches.size, matches.first(), level)
    }

private fun networkSignalTitle(kind: NetworkSignalKind): String = when (kind) {
    NetworkSignalKind.TorOnionResolution -> "Tor onion resolution retries"
    NetworkSignalKind.IrohRoute -> "Iroh direct IPv6 route"
    NetworkSignalKind.ChainServe -> "Iroh chain serving"
    NetworkSignalKind.Iroh -> "Iroh activity"
    NetworkSignalKind.Gossip -> "Gossip activity"
    NetworkSignalKind.P2P -> "P2P peer activity"
}

private fun networkSignalDetail(kind: NetworkSignalKind): String = when (kind) {
    NetworkSignalKind.TorOnionResolution -> "Tor could not resolve one specific onion peer after exhausting its HSDir candidates. Other Tor peers and live sync can remain healthy; repeated attempts are grouped here."
    NetworkSignalKind.IrohRoute -> "Windows could not route one direct IPv6 datagram. Iroh can still use another address or relay; this alone is not a global outage."
    NetworkSignalKind.ChainServe -> "An incoming chain-serving connection ended. Treat it as a request-level warning unless live sync reports an error."
    NetworkSignalKind.Iroh -> "Actual Iroh or snapshot messages retained in this session buffer."
    NetworkSignalKind.Gossip -> "Actual gossip or block-announcement messages retained in this session buffer."
    NetworkSignalKind.P2P -> "Actual P2P peer lifecycle messages retained in this session buffer."
}

@Composable
private fun NetworkSignalRow(summary: NetworkSignalSummary) {
    val tint = logLevelColor(summary.level)
    val shape = MaterialTheme.shapes.small
    Row(
        Modifier
            .fillMaxWidth()
            .background(tint.copy(alpha = 0.055f), shape)
            .border(BorderStroke(1.dp, tint.copy(alpha = 0.20f)), shape)
            .padding(10.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(networkSignalTitle(summary.kind), style = MaterialTheme.typography.labelLarge, color = tint)
            Text(networkSignalDetail(summary.kind), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Pill("${summary.count} retained", logLevelTone(summary.level))
            Text("last ${formatLogClock(summary.latest.timestampMillis)}", style = ZTheme.text.mono, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

private fun syncTelemetryClock(epoch: Long): String {
    if (epoch <= 0L) return "not reported"
    val millis = if (epoch < 10_000_000_000L) epoch * 1_000L else epoch
    return formatLogClock(millis)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LogsScreen(ui: ZSilentUiState, appState: ZSilentAppState) {
    val rpcEndpointLocal = remember(appState) { appState.localRpc.isLocalEndpoint() }
    var logsClockMillis by remember { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(5_000)
            logsClockMillis = System.currentTimeMillis()
        }
    }
    val displayBuffer = remember(ui.logs) { compactRuntimeLogs(ui.logs) }
    val peerSplitKnown = ui.peerTelemetryObservedAtMillis > 0L
    val peerSplitLive = ui.localRpcOnline && peerSplitKnown && ui.peerTelemetryConsecutiveFailures == 0
    val classifiedLogs = remember(displayBuffer.entries) {
        displayBuffer.entries.map { log -> log to effectiveLogLevel(log) }
    }
    val warningCount = classifiedLogs.count { it.second == LogLevel.Warning }
    val errorCount = classifiedLogs.count { it.second == LogLevel.Error }
    val issueLogs = classifiedLogs.filter { it.second == LogLevel.Warning || it.second == LogLevel.Error }
    val otherIssueLogs = issueLogs.filter { networkSignalKind(it.first) == null }
    val networkSignals = remember(displayBuffer.entries) { summarizeNetworkSignals(displayBuffer.entries) }
    val sourceCount = displayBuffer.entries.map { it.source.ifBlank { "runtime" }.lowercase() }.distinct().size
    val latestLog = displayBuffer.entries.firstOrNull()
    val sync = ui.nodeSyncStatus
    val syncStatus = sync.status.trim()
    val hasSyncTelemetry = syncStatus.isNotBlank() || sync.lastUpdated > 0L ||
        !sync.lastSyncSource.isNullOrBlank() || !sync.lastSyncEvent.isNullOrBlank() ||
        sync.gossipRxBlockResponse > 0L || sync.gossipPublishErr > 0L ||
        ui.nodeSyncStatusObservedAtMillis > 0L
    val syncEndpointUnavailable = ui.localRpcOnline && ui.nodeSyncStatusConsecutiveFailures >= 3
    // La edad se acota a cero por el mismo motivo que en el tablero (ver
    // `dashboardTelemetryFresh`): `logsClockMillis` avanza cada 5 s y el dato
    // del nodo llega cada ~3 s, así que lo normal es que el dato sea más nuevo
    // que el último tic y la resta dé negativo. Con `in 0L..15_000L` eso caía
    // fuera del rango y la telemetría se marcaba muerta justo cuando estaba
    // más fresca.
    val syncSampleAgeMillis =
        (logsClockMillis - ui.nodeSyncStatusObservedAtMillis).coerceAtLeast(0L)
    val syncSampleLive = ui.localRpcOnline && ui.nodeSyncStatusObservedAtMillis > 0L &&
        !syncEndpointUnavailable && syncSampleAgeMillis <= 15_000L
    val syncError = sync.lastSyncError?.trim()?.takeIf { it.isNotBlank() }
    val syncTone = when {
        syncError != null || syncStatus.equals("error", ignoreCase = true) -> ZTone.Err
        syncStatus.equals("caught_up", ignoreCase = true) || syncStatus.equals("synced", ignoreCase = true) -> ZTone.On
        hasSyncTelemetry -> ZTone.Warn
        else -> ZTone.Off
    }
    val currentNotices = buildList {
        if (!rpcEndpointLocal && ui.localRpcOnline) {
            add(
                ScreenNotice(
                    "Remote RPC telemetry",
                    "Peer, sync and gossip metrics belong to the configured remote node. They do not prove that a managed node process is running on this machine; the Iroh identity card remains local.",
                    ZTone.Warn
                )
            )
        }
        if (ui.localRpcOnline && ui.peerTelemetryConsecutiveFailures >= 3) {
            add(
                ScreenNotice(
                    "Peer transport telemetry is stale",
                    "/peers failed ${ui.peerTelemetryConsecutiveFailures} consecutive poll(s). Total peers may still come from live stats; Tor/direct values are last known.",
                    ZTone.Warn
                )
            )
        }
        if (!ui.zokaReady) {
            add(ScreenNotice("Zoka binaries are unavailable", "Node and wallet commands cannot run until the packaged binaries are present.", ZTone.Err))
        }
        if (ui.nodeStatus == ServiceStatus.Error) {
            add(ScreenNotice("Node is in an error state", "Review the newest Node entries below, then use the Node section to retry when the cause is resolved.", ZTone.Err))
        }
        if (ui.miningStatus == ServiceStatus.Error || !ui.miningDiagnostic.isNullOrBlank()) {
            add(
                ScreenNotice(
                    "Mining needs attention",
                    ui.miningDiagnostic?.takeIf { it.isNotBlank() } ?: "Mining reported an error state. Review Mining entries below.",
                    ZTone.Err
                )
            )
        }
        if (ui.torEnabled && (ui.torStatus == ServiceStatus.Error || !ui.torError.isNullOrBlank())) {
            add(
                ScreenNotice(
                    "Tor needs attention",
                    ui.torError?.takeIf { it.isNotBlank() } ?: "Tor reported an error state. Review Tor entries below.",
                    ZTone.Err
                )
            )
        }
        if (rpcEndpointLocal && ui.managedTorEnabled && ui.torEnabled &&
            ui.nodeStatus == ServiceStatus.Online && ui.torStatus == ServiceStatus.Offline
        ) {
            add(
                ScreenNotice(
                    "Managed Tor is offline",
                    "The local node is online while its managed Tor process is offline. Direct fallback may still keep the node reachable unless Tor-only policy is active.",
                    ZTone.Warn
                )
            )
        }
        if (ui.localRpcOnline && ui.nodeStatus == ServiceStatus.Online && ui.localConnectedPeers <= 0L) {
            add(
                ScreenNotice(
                    "Node has no connected peers",
                    "RPC is responding, but the configured node currently reports an empty P2P mesh. Stored data remains readable while new network updates wait for peers.",
                    ZTone.Warn
                )
            )
        }
        if (syncError != null || syncStatus.equals("error", ignoreCase = true)) {
            add(
                ScreenNotice(
                    "Chain synchronization needs attention",
                    syncError ?: "The configured node reports a synchronization error.",
                    if (syncSampleLive) ZTone.Err else ZTone.Warn
                )
            )
        }
        if (syncEndpointUnavailable) {
            add(
                ScreenNotice(
                    if (hasSyncTelemetry) "Sync telemetry is stale" else "Sync telemetry is unavailable",
                    "The node RPC responds, but /sync/status failed ${ui.nodeSyncStatusConsecutiveFailures} consecutive poll(s). " +
                        if (hasSyncTelemetry) "Values below are labelled last known." else "Peer totals from other live endpoints remain visible.",
                    ZTone.Warn
                )
            )
        }
    }
    val hasCurrentError = currentNotices.any { it.tone == ZTone.Err }
    val stateLabel = when {
        currentNotices.isNotEmpty() -> "ATTENTION"
        ui.nodeStatus == ServiceStatus.Online && ui.localRpcOnline -> "HEALTHY"
        ui.nodeStatus == ServiceStatus.Starting || ui.torStatus == ServiceStatus.Starting -> "STARTING"
        ui.nodeStatus == ServiceStatus.Offline -> "IDLE"
        else -> "MONITORING"
    }
    val stateTone = when {
        hasCurrentError -> ZTone.Err
        currentNotices.isNotEmpty() -> ZTone.Warn
        ui.nodeStatus == ServiceStatus.Online && ui.localRpcOnline -> ZTone.On
        ui.nodeStatus == ServiceStatus.Starting || ui.torStatus == ServiceStatus.Starting -> ZTone.Warn
        else -> ZTone.Off
    }
    val stateColor = when (stateTone) {
        ZTone.On -> ZTheme.semantics.success
        ZTone.Warn -> ZTheme.semantics.warning
        ZTone.Err -> ZTheme.semantics.danger
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    com.zsilent.core.ui.onboarding.NoirScreenShell(
        eyebrow = "Logs",
        title = "Runtime diagnostics",
        subtitle = "A local rolling view of ZSilent messages plus telemetry from the configured RPC. Review content before sharing it."
    ) {
        Panel(title = "Live runtime health", meta = "current state") {
            Text(stateLabel, style = ZTheme.text.monoDisplay, color = stateColor)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Pill("node ${ui.nodeStatus.name.lowercase()}", serviceStatusTone(ui.nodeStatus))
                Pill(
                    "mining ${ui.miningStatus.name.lowercase()} · ${formatHashrate(ui.mining.hashrateHps)}",
                    serviceStatusTone(ui.miningStatus)
                )
                Pill(
                    when {
                        !ui.localRpcOnline -> "sync unavailable"
                        ui.localRpcOnline && ui.networkHeight > 0L && ui.syncRemainingBlocks <= 0L -> "chain at tip"
                        ui.networkSynced -> "chain near tip · ${ui.syncRemainingBlocks} behind"
                        else -> "chain syncing"
                    },
                    when {
                        !ui.localRpcOnline -> ZTone.Off
                        ui.localRpcOnline && ui.networkHeight > 0L && ui.syncRemainingBlocks <= 0L -> ZTone.On
                        ui.networkSynced -> ZTone.Warn
                        else -> ZTone.Warn
                    }
                )
                Pill("binaries ${if (ui.zokaReady) "ready" else "missing"}", if (ui.zokaReady) ZTone.On else ZTone.Err)
            }
            HintText(
                when {
                    currentNotices.isNotEmpty() -> "Current service state exposes ${currentNotices.size} item(s) that need attention. Retained warnings below do not by themselves make this state red."
                    !rpcEndpointLocal && ui.localRpcOnline -> "The configured remote RPC is responding. Its metrics are labelled separately from this machine's managed runtime."
                    ui.nodeStatus == ServiceStatus.Online && ui.localRpcOnline -> "The node and local RPC are responding. Historical transport warnings are summarized separately from live health."
                    ui.nodeStatus == ServiceStatus.Offline -> "Services are idle. Start the node to receive live peer, sync and gossip telemetry."
                    else -> "Services are changing state; live metrics update when the configured RPC becomes available."
                }
            )
        }

        Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(1.dp)) {
            StatusCard("Peers", if (ui.localRpcOnline) ui.localConnectedPeers.toString() else "-", if (ui.localRpcOnline) "live configured RPC mesh" else "configured RPC offline", Modifier.weight(1f))
            StatusCard(
                "Direct",
                if (peerSplitKnown) ui.peerDirectCount.toString() else "-",
                if (peerSplitLive) "current clearnet peers" else if (peerSplitKnown) "last reported clearnet peers" else "not reported",
                Modifier.weight(1f)
            )
            StatusCard(
                "Iroh ID",
                if (ui.irohEndpointId.isNotBlank()) "Known" else "Not reported",
                if (ui.irohEndpointId.isNotBlank()) "local identity; not reachability" else "local identity unavailable",
                Modifier.weight(1f)
            )
            StatusCard(
                "Sync",
                if (hasSyncTelemetry) syncStatus.ifBlank { "reported" }.replace('_', ' ') else "-",
                if (syncSampleLive) "live ${if (rpcEndpointLocal) "local" else "remote"} status" else "last known",
                Modifier.weight(1f)
            )
        }

        if (currentNotices.isNotEmpty()) {
            Panel(title = "Current runtime alerts", meta = "${currentNotices.size} active signal(s)") {
                currentNotices.forEach { ScreenNoticeCard(it) }
            }
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(ZTheme.spacing.gap)) {
            Column(Modifier.weight(1.15f), verticalArrangement = Arrangement.spacedBy(ZTheme.spacing.gap)) {
                Panel(title = "Sync & gossip", meta = if (syncSampleLive) "live" else if (hasSyncTelemetry) "last known" else "unavailable") {
                    if (!hasSyncTelemetry) {
                        EmptyState("No sync telemetry yet.", sub = "The configured /sync/status endpoint populates this panel when its node is online.")
                    } else {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Pill(syncStatus.ifBlank { "status reported" }.replace('_', ' '), syncTone)
                            sync.mode.takeIf { it.isNotBlank() }?.let { Pill("mode $it", ZTone.Info) }
                            sync.startupPhase.takeIf { it.isNotBlank() }?.let { Pill("phase ${it.replace('_', ' ')}", ZTone.Info) }
                        }
                        sync.lastSyncSource?.takeIf { it.isNotBlank() }?.let { KeyValueRow("Last source", it) }
                        sync.lastSyncEvent?.takeIf { it.isNotBlank() }?.let { KeyValueRow("Last event", it) }
                        KeyValueRow("Block responses (session total)", sync.gossipRxBlockResponse.toString())
                        KeyValueRow("Publish errors (session total)", sync.gossipPublishErr.toString())
                        KeyValueRow("Telemetry updated", syncTelemetryClock(sync.lastUpdated))
                        HintText("Session totals are cumulative counters. A nonzero publish-error count is historical; live sync status and its trend indicate current impact.")
                        if (!syncSampleLive) HintText("These are the last values returned by /sync/status; they are not presented as live telemetry.")
                    }
                }
            }

            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(ZTheme.spacing.gap)) {
                Panel(title = "Retained network activity", meta = if (networkSignals.isEmpty()) "quiet" else "${networkSignals.size} family(s)") {
                    if (networkSignals.isEmpty()) {
                        EmptyState("No network messages retained.", sub = "Peer, Iroh, gossip and P2P events appear only when the runtime actually reports them.")
                    } else {
                        networkSignals.forEach { NetworkSignalRow(it) }
                    }
                    HintText("Counts describe this in-memory buffer, not lifetime network totals.")
                }
            }
        }

        if (otherIssueLogs.isNotEmpty()) {
            Panel(title = "Other retained signals", meta = "${otherIssueLogs.size} line(s)") {
                HintText("Historical buffer signals are separate from the live service state above.")
                otherIssueLogs.take(3).forEach { (log, level) -> LogIssueRow(log, level) }
                if (otherIssueLogs.size > 3) HintText("${otherIssueLogs.size - 3} more remain in the full stream.")
            }
        }

        Panel(contentPadding = PaddingValues(0.dp)) {
            Column(Modifier.padding(ZTheme.spacing.panel), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                PanelHeader(
                    title = "Runtime log",
                    subtitle = "Newest first. Periodic mining progress keeps only its newest visual sample; complete diagnostic files remain unchanged.",
                    right = {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Pill("${displayBuffer.entries.size} shown", if (displayBuffer.entries.isNotEmpty()) ZTone.Info else ZTone.Off)
                            if (displayBuffer.compactedMiningProgress > 0) {
                                Pill("${displayBuffer.compactedMiningProgress} mining updates compacted", ZTone.Off)
                            }
                            Pill("$warningCount warn · $errorCount error", if (errorCount > 0) ZTone.Err else if (warningCount > 0) ZTone.Warn else ZTone.On)
                        }
                    }
                )
                HintText("${ui.logs.size} retained line(s) across $sourceCount source(s)${latestLog?.let { "; latest ${formatLogClock(it.timestampMillis)}" } ?: ""}.")
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            if (classifiedLogs.isEmpty()) {
                Box(Modifier.fillMaxWidth().padding(ZTheme.spacing.panel)) {
                    EmptyState("No runtime logs yet.", sub = "Messages appear here as ZSilent starts and operates its services.")
                }
            } else {
                LogTableHeader()
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                LazyColumn(modifier = Modifier.fillMaxWidth().heightIn(min = 360.dp, max = 640.dp)) {
                    items(classifiedLogs) { (log, level) ->
                        Column {
                            LogTableRow(log, level)
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
                        }
                    }
                }
            }
        }
    }
}

private fun serviceStatusTone(status: ServiceStatus): ZTone = when (status) {
    ServiceStatus.Online -> ZTone.On
    ServiceStatus.Starting, ServiceStatus.Stopping -> ZTone.Warn
    ServiceStatus.Error -> ZTone.Err
    ServiceStatus.Offline -> ZTone.Off
}

@Composable
private fun LogIssueRow(log: RuntimeLog, level: LogLevel) {
    val tint = logLevelColor(level)
    val shape = MaterialTheme.shapes.small
    Row(
        Modifier
            .fillMaxWidth()
            .background(tint.copy(alpha = 0.06f), shape)
            .border(BorderStroke(1.dp, tint.copy(alpha = 0.22f)), shape)
            .padding(10.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top
    ) {
        Column(Modifier.width(148.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Pill(logLevelDisplay(log, level), logLevelTone(level))
            Text(formatLogClock(log.timestampMillis), style = ZTheme.text.mono, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(logCategoryLabel(log.source), style = ZTheme.text.pill, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(log.message, style = MaterialTheme.typography.bodySmall, fontFamily = FontFamily.Monospace, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}

@Composable
private fun LogTableHeader() {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = ZTheme.spacing.panel, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        LogTableLabel("Time", Modifier.width(70.dp))
        LogTableLabel("Source", Modifier.width(110.dp))
        LogTableLabel("Level", Modifier.width(124.dp))
        LogTableLabel("Message", Modifier.weight(1f))
    }
}

@Composable
private fun LogTableLabel(label: String, modifier: Modifier) {
    Text(label.uppercase(), modifier = modifier, style = ZTheme.text.fieldLabel, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

@Composable
private fun LogTableRow(log: RuntimeLog, level: LogLevel) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = ZTheme.spacing.panel, vertical = 9.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            formatLogClock(log.timestampMillis),
            modifier = Modifier.width(70.dp),
            style = ZTheme.text.mono,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f)
        )
        Text(
            logCategoryLabel(log.source),
            modifier = Modifier.width(110.dp),
            style = ZTheme.text.mono,
            color = logSourceColor(log.source),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Box(Modifier.width(124.dp)) { Pill(logLevelDisplay(log, level), logLevelTone(level)) }
        Text(
            log.message,
            modifier = Modifier.weight(1f),
            fontFamily = FontFamily.Monospace,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

private fun logLevelTone(level: LogLevel): ZTone = when (level) {
    LogLevel.Success -> ZTone.On
    LogLevel.Warning -> ZTone.Warn
    LogLevel.Error -> ZTone.Err
    LogLevel.Info -> ZTone.Off
}

private val STRUCTURED_LOG_LEVEL = Regex(
    """(?:^|[\s\[])(warn|warning|error|err|notice|info|debug|trace|success|ok)(?=[\s:\]])""",
    RegexOption.IGNORE_CASE
)

private fun embeddedLogLevelToken(message: String): String? =
    STRUCTURED_LOG_LEVEL.find(message)?.groupValues?.getOrNull(1)?.lowercase()

private fun logLevelDisplay(log: RuntimeLog, level: LogLevel): String = when {
    log.level != LogLevel.Info -> level.name
    embeddedLogLevelToken(log.message) == "notice" -> "NOTICE"
    else -> "${level.name} inferred"
}

/**
 * Color del prefijo `[FUENTE]` en los logs.
 *
 * Antes cada fuente tenía su propio matiz (amarillo, verde, azul, violeta,
 * rosa). En una paleta acromática eso no tiene dónde ir, y además el prototipo
 * no colorea por fuente sino por NIVEL: `[FUENTE]` va siempre en muted y el
 * color lo lleva INFO/SUCCESS/WARNING/ERROR.
 *
 * Acá se neutraliza. La coloración por nivel llega en la etapa 13, que es la
 * que porta la pantalla de Logs completa.
 */
/** `HH:MM:SS` local, como la primera columna del visor del prototipo. */
private fun formatLogClock(millis: Long): String =
    java.time.Instant.ofEpochMilli(millis)
        .atZone(java.time.ZoneId.systemDefault())
        .toLocalTime()
        .format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss"))

@Composable
private fun logSourceColor(source: String): Color =
    MaterialTheme.colorScheme.onSurfaceVariant

/**
 * Severidad efectiva de una línea.
 *
 * Si el emisor declaró un nivel, gana ese. Si no —que es el caso de casi todos
 * los sitios hoy— primero se respeta un nivel estructurado dentro del mensaje
 * (por ejemplo el `WARN` de una línea cruda de iroh) y después se infiere con
 * una heurística conservadora. El orden importa: un `WARN ... failed` sigue
 * siendo warning y no se eleva a error por una palabra posterior.
 *
 * Es una medida de transición: a medida que los call sites declaren su nivel,
 * la heurística deja de intervenir sola.
 */
internal fun effectiveLogLevel(log: RuntimeLog): LogLevel {
    if (log.level != LogLevel.Info) return log.level
    val m = log.message.lowercase()
    val embeddedLevel = embeddedLogLevelToken(log.message)
    return when {
        embeddedLevel == "error" || embeddedLevel == "err" -> LogLevel.Error
        embeddedLevel == "warn" || embeddedLevel == "warning" -> LogLevel.Warning
        embeddedLevel == "success" || embeddedLevel == "ok" -> LogLevel.Success
        embeddedLevel == "notice" || embeddedLevel == "info" || embeddedLevel == "debug" || embeddedLevel == "trace" -> LogLevel.Info
        listOf("failed", "failure", "error", "could not", "cannot ", "unreachable",
               "denied", "rejected", "invalid", "missing").any { it in m } -> LogLevel.Error
        listOf("warning", "retry", "retrying", "timeout", "timed out", "waiting",
               "unsupported", "outdated").any { it in m } -> LogLevel.Warning
        listOf("started", "online", "connected", "completed", "success", "ready",
               "accepted", "synced").any { it in m } -> LogLevel.Success
        else -> LogLevel.Info
    }
}

@Composable
private fun logLevelColor(level: LogLevel): Color = when (level) {
    LogLevel.Success -> ZTheme.semantics.success
    LogLevel.Warning -> ZTheme.semantics.warning
    LogLevel.Error -> ZTheme.semantics.danger
    LogLevel.Info -> MaterialTheme.colorScheme.onSurfaceVariant
}

private fun logCategoryLabel(source: String): String {
    return "[${source.ifBlank { "runtime" }.uppercase()}]"
}

@Composable
private fun ComingSoonScreen(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    description: String
) {
    ScreenScaffold(title, subtitle) {
        Panel(title = title, meta = "Coming soon") {
            Column(
                modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(40.dp)
                )
                Text(
                    description,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    modifier = Modifier.widthIn(max = 420.dp)
                )
            }
        }
    }
}

// ExplorerScreen lives in ExplorerScreen.kt — it reads real chain state and is
// wired into the router. No Coming Soon placeholder for this section.

@Composable
fun SettingsScreen(ui: ZSilentUiState, appState: ZSilentAppState) {
    var page by remember { mutableStateOf(SettingsPage.Home) }
    var confirmReset by remember { mutableStateOf(false) }
    val title = if (page == SettingsPage.Home) "Settings" else page.title
    val subtitle = if (page == SettingsPage.Home) {
        "Personal controls for appearance, security, wallets, history and privacy."
    } else {
        page.subtitle
    }

    ScreenScaffold(title, subtitle) {
        if (page != SettingsPage.Home) {
            OutlinedButton(
                colors = zOutlinedButtonColors(),
                shape = MaterialTheme.shapes.small,
                contentPadding = SettingsButtonPadding,
                onClick = {
                    page = SettingsPage.Home
                    confirmReset = false
                }
            ) {
                Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                Text("Back to settings")
            }
        }

        Crossfade(
            targetState = page,
            animationSpec = tween(180),
            label = "settings-page"
        ) { currentPage ->
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                when (currentPage) {
                    SettingsPage.Home -> SettingsHome(ui) { page = it }
                    SettingsPage.Security -> SettingsSecurityPage(ui, appState)
                    SettingsPage.Network -> SettingsNetworkPage(ui, appState)
                    SettingsPage.Wallets -> SettingsWalletsPage(ui, appState)
            SettingsPage.Appearance -> SettingsAppearancePage(ui, appState)
            SettingsPage.About -> SettingsAboutPage(ui)
                    SettingsPage.Danger -> SettingsDangerPage(
                        confirmReset = confirmReset,
                        onAskConfirm = { confirmReset = true },
                        onCancel = { confirmReset = false },
                        onReset = {
                            if (appState.resetLocalWallet()) {
                                confirmReset = false
                            }
                        }
                    )
                }
            }
        }
    }
}

private enum class SettingsPage(
    val title: String,
    val subtitle: String
) {
    Home("Settings", "Personal controls for ${ZokaNetworkConfig.AppName}."),
    Security("Security", "Change PIN, reveal recovery phrase and view key."),
    Network("Network", "RPC endpoint and connection status."),
    Appearance("Appearance", "Theme, density and motion."),
    Wallets("Wallets", "Accounts on this device."),
    About("About", "${ZokaNetworkConfig.AppName} details and runtime status."),
    Danger("Danger zone", "Reset app setup deliberately.")
}

private val SettingsButtonPadding = PaddingValues(horizontal = 12.dp, vertical = 7.dp)

@Composable
private fun RuntimeProgressPanel(
    title: String,
    phase: String,
    detail: String,
    startedAtMillis: Long,
    rows: List<Pair<String, String>>
) {
    var nowMillis by remember(startedAtMillis) { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(startedAtMillis, title) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(1_000)
        }
    }

    Panel(title = title, meta = "live") {
        LinearProgressIndicator(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.28f)
        )
        Text(detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        KeyValueRow("Phase", phase)
        KeyValueRow("Elapsed", formatElapsedMillis(nowMillis - startedAtMillis))
        rows.forEach { (label, value) ->
            KeyValueRow(label, value)
        }
    }
}

@Composable
private fun SettingsHome(ui: ZSilentUiState, onOpen: (SettingsPage) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SettingsStateBanner(ui)
        val hasWallet = ui.activeWalletAddress.isNotBlank()

        // Rejilla pareja de tres columnas. Antes dos tarjetas no llevaban
        // weight y se dimensionaban por su texto, asi que la fila quedaba
        // desalineada contra la de arriba.
        Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            SettingsMenuCard(
                title = "Security",
                detail = "Change PIN, recovery phrase and view key",
                icon = Icons.Outlined.Lock,
                meta = if (ui.sessionUnlocked) "unlocked" else "locked",
                health = if (ui.sessionUnlocked) SettingHealth.Ok else SettingHealth.Warn,
                modifier = Modifier.weight(1f).fillMaxHeight(),
                onClick = { onOpen(SettingsPage.Security) }
            )
            SettingsMenuCard(
                title = "Network",
                detail = when {
                    !ui.localRpcOnline -> "Node offline: no chain, no peers."
                    ui.localConnectedPeers > 0 -> "Connected to ${ui.localConnectedPeers} peer(s) over p2p."
                    else -> "Node online but alone: nothing reaches you and nothing leaves."
                },
                icon = Icons.Outlined.Sync,
                meta = when {
                    !ui.localRpcOnline -> "offline"
                    ui.localConnectedPeers > 0 -> "connected"
                    else -> "no peers"
                },
                health = when {
                    !ui.localRpcOnline -> SettingHealth.Bad
                    ui.localConnectedPeers > 0 -> SettingHealth.Ok
                    else -> SettingHealth.Warn
                },
                modifier = Modifier.weight(1f).fillMaxHeight(),
                onClick = { onOpen(SettingsPage.Network) }
            )
            // La tarjeta dice qué ve la red; el interruptor del Modo Tor está
            // en la página Network.
            SettingsMenuCard(
                title = "Network privacy",
                detail = if (ui.torEnabled) {
                    "Tor mode: the node reaches the network only through Tor."
                } else {
                    "Peers and relays see this computer's IP address. Tor mode is optional."
                },
                icon = Icons.Outlined.Shield,
                meta = if (ui.torEnabled) "tor mode" else "ip visible",
                health = if (ui.torEnabled && ui.torStatus == ServiceStatus.Error) SettingHealth.Bad else SettingHealth.Neutral,
                modifier = Modifier.weight(1f).fillMaxHeight(),
                onClick = { onOpen(SettingsPage.Network) }
            )
        }
        Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            SettingsMenuCard(
                title = "Wallets",
                detail = if (hasWallet) "Active: ${ui.activeWalletName.ifBlank { "unnamed" }}"
                else "No wallet selected on this device.",
                icon = Icons.Outlined.AccountBalanceWallet,
                meta = if (hasWallet) "ready" else "none",
                health = if (hasWallet) SettingHealth.Ok else SettingHealth.Bad,
                modifier = Modifier.weight(1f).fillMaxHeight(),
                onClick = { onOpen(SettingsPage.Wallets) }
            )
            SettingsMenuCard(
                title = "Appearance",
                detail = "Theme, density and motion.",
                icon = Icons.Outlined.Palette,
                meta = "display",
                modifier = Modifier.weight(1f).fillMaxHeight(),
                onClick = { onOpen(SettingsPage.Appearance) }
            )
            SettingsMenuCard(
                title = "About",
                detail = "${ZokaNetworkConfig.AppName}, Zoka and runtime details",
                icon = Icons.Outlined.Info,
                meta = "details",
                modifier = Modifier.weight(1f).fillMaxHeight(),
                onClick = { onOpen(SettingsPage.About) }
            )
        }
        Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            SettingsMenuCard(
                title = "Danger zone",
                detail = "Clear app setup and return to onboarding",
                icon = Icons.Outlined.WarningAmber,
                meta = "reset",
                modifier = Modifier.weight(1f).fillMaxHeight(),
                onClick = { onOpen(SettingsPage.Danger) }
            )
            // Sola en su fila, pero con el ancho de una columna: dos huecos con
            // peso dejan la rejilla de tres alineada con las filas de arriba.
            Spacer(Modifier.weight(1f))
            Spacer(Modifier.weight(1f))
        }
    }
}

/**
 * Salud de una entrada del menú de ajustes.
 *
 * Verde lo que está en orden, ámbar lo que funciona pero pide atención, rojo lo
 * que está roto o apagado y hace falta. `Neutral` es para lo que no tiene estado
 * —apariencia, por ejemplo— y ahí no se pinta nada: un punto gris al lado de
 * cada fila enseña a ignorar los puntos.
 */
private enum class SettingHealth { Ok, Warn, Bad, Neutral }

@Composable
private fun SettingHealth.color(): Color = when (this) {
    SettingHealth.Ok -> ZTheme.semantics.success
    SettingHealth.Warn -> ZTheme.semantics.warning
    SettingHealth.Bad -> ZTheme.semantics.danger
    SettingHealth.Neutral -> MaterialTheme.colorScheme.onSurfaceVariant
}

private fun SettingHealth.icon(): ImageVector = when (this) {
    SettingHealth.Ok -> Icons.Outlined.CheckCircle
    SettingHealth.Warn -> Icons.Outlined.ErrorOutline
    SettingHealth.Bad -> Icons.Outlined.Cancel
    SettingHealth.Neutral -> Icons.Outlined.RadioButtonUnchecked
}

@Composable
private fun SettingsMenuCard(
    title: String,
    detail: String,
    icon: ImageVector,
    meta: String,
    modifier: Modifier = Modifier,
    health: SettingHealth = SettingHealth.Neutral,
    onClick: () -> Unit
) {
    Panel(modifier = modifier, title = title, meta = meta) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                icon,
                contentDescription = null,
                // El icono de la tarjeta toma el color de su estado: asi el
                // vistazo general se hace sin leer una palabra.
                tint = if (health == SettingHealth.Neutral) MaterialTheme.colorScheme.primary
                else health.color(),
                modifier = Modifier.size(34.dp)
            )
            Text(
                detail,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
        }
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (health != SettingHealth.Neutral) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Icono ademas de color: quien no distingue rojo de verde
                    // necesita la forma para leer el estado.
                    Icon(
                        health.icon(),
                        contentDescription = null,
                        tint = health.color(),
                        modifier = Modifier.size(13.dp)
                    )
                    Text(meta, style = ZTheme.text.eyebrow, color = health.color())
                }
            } else {
                Spacer(Modifier.width(1.dp))
            }
            ZButton(onClick = onClick, variant = ZButtonVariant.Outline, size = ZButtonSize.Small) {
                ZButtonText("Open")
                Icon(
                    Icons.AutoMirrored.Outlined.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

/**
 * Cartel de estado de la app, hermano de los de Node, Mining y Pool.
 *
 * Resume de un vistazo lo que hace falta para operar. `READY` exige todo a la
 * vez, porque cada pieza que falta bloquea algo distinto: sin sesión no se firma,
 * sin nodo no hay cadena, sin binarios no corre nada.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SettingsStateBanner(ui: ZSilentUiState) {
    val sessionOk = ui.sessionUnlocked
    val nodeOk = ui.nodeStatus == ServiceStatus.Online
    val binariesOk = ui.zokaReady
    val syncOk = ui.networkSynced

    val ready = sessionOk && nodeOk && binariesOk && syncOk
    val broken = !binariesOk || ui.nodeStatus == ServiceStatus.Error
    val label = when {
        broken -> "ATTENTION"
        ready -> "READY"
        else -> "INCOMPLETE"
    }
    val tint = when {
        broken -> ZTheme.semantics.danger
        ready -> ZTheme.semantics.success
        else -> ZTheme.semantics.warning
    }

    Panel(title = "This device", meta = label.lowercase()) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(label, style = ZTheme.text.monoDisplay, color = tint)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Pill("session ${if (sessionOk) "unlocked" else "locked"}", if (sessionOk) ZTone.On else ZTone.Warn)
                    Pill("node ${if (nodeOk) "online" else "offline"}", if (nodeOk) ZTone.On else ZTone.Err)
                    Pill("chain ${if (syncOk) "synced" else "syncing"}", if (syncOk) ZTone.On else ZTone.Warn)
                    Pill("binaries ${if (binariesOk) "ready" else "missing"}", if (binariesOk) ZTone.On else ZTone.Err)
                    Pill(
                        "network ${com.zsilent.core.config.ZokaNetworkConfig.ShortName}",
                        if (com.zsilent.core.config.ZokaNetworkConfig.IsTestnet) ZTone.Warn else ZTone.Default
                    )
                }
            }
        }
        HintText(
            when {
                !binariesOk -> "The node binaries are missing from this install. Reinstall ZSilent; nothing can run without them."
                ui.nodeStatus == ServiceStatus.Error -> "The node reported an error. Check Logs for the reason before trusting any balance shown here."
                !sessionOk -> "The wallet session is locked. Unlock it to sign anything."
                !nodeOk -> "The node is offline. Start it from the Node section."
                !syncOk -> "The chain is still catching up. Balances may be behind until it finishes."
                else -> "Everything needed to operate is up."
            }
        )
    }
}

@Composable
private fun SettingsSecurityPage(
    ui: ZSilentUiState,
    appState: ZSilentAppState
) {
    var notice by remember { mutableStateOf<String?>(null) }
    var pinEditorOpen by remember { mutableStateOf(false) }
    var currentPin by remember(ui.activeWalletAddress, ui.activeWalletName) { mutableStateOf("") }
    var newPin by remember(ui.activeWalletAddress, ui.activeWalletName) { mutableStateOf("") }
    var confirmPin by remember(ui.activeWalletAddress, ui.activeWalletName) { mutableStateOf("") }
    var recoveryPassword by remember(ui.activeWalletAddress, ui.activeWalletName) { mutableStateOf("") }
    var viewKeyScope by remember(ui.activeWalletAddress, ui.activeWalletName) { mutableStateOf(ViewKeyScope.Incoming) }
    val hasVisibleSecrets = ui.revealedRecoveryPhrase != null || ui.revealedViewKey != null

    Panel(title = "Access", meta = "${ui.onboardingAutoLockMinutes} min") {
        SettingsActionButton(
            title = "Change PIN",
            detail = "Prepared for wallet passphrase rotation.",
            icon = Icons.Outlined.Lock,
            actionLabel = if (pinEditorOpen) "Close" else "Open",
            onClick = {
                pinEditorOpen = !pinEditorOpen
                currentPin = ""
                newPin = ""
                confirmPin = ""
                appState.clearPinChangeMessage()
            }
        )
        if (pinEditorOpen) {
            PasswordField(
                value = currentPin,
                onValueChange = { currentPin = it },
                label = "Current PIN/password",
                modifier = Modifier.fillMaxWidth()
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                PasswordField(
                    value = newPin,
                    onValueChange = { newPin = it },
                    label = "New PIN/password",
                    modifier = Modifier.weight(1f)
                )
                PasswordField(
                    value = confirmPin,
                    onValueChange = { confirmPin = it },
                    label = "Confirm new PIN/password",
                    modifier = Modifier.weight(1f)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = {
                        appState.changeWalletPin(
                            currentPin.toCharArray(),
                            newPin.toCharArray(),
                            confirmPin.toCharArray()
                        )
                        currentPin = ""
                        newPin = ""
                        confirmPin = ""
                        notice = null
                    },
                    enabled = currentPin.isNotBlank() && newPin.isNotBlank() && confirmPin.isNotBlank() && !ui.pinChangeBusy,
                    colors = zButtonColors(),
                    shape = MaterialTheme.shapes.small,
                    contentPadding = SettingsButtonPadding
                ) {
                    Icon(Icons.Outlined.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                    Text(if (ui.pinChangeBusy) "Changing..." else "Change PIN")
                }
                OutlinedButton(
                    colors = zOutlinedButtonColors(),
                    shape = MaterialTheme.shapes.small,
                    contentPadding = SettingsButtonPadding,
                    onClick = {
                        pinEditorOpen = false
                        currentPin = ""
                        newPin = ""
                        confirmPin = ""
                        appState.clearPinChangeMessage()
                    }
                ) { Text("Cancel") }
            }
        }
        ui.pinChangeError?.let { ErrorText(it) }
        ui.pinChangeResult?.let { result ->
            Text(
                "PIN/password changed for ${result.name}. Use the new password on next unlock.",
                color = MaterialTheme.colorScheme.secondary,
                style = MaterialTheme.typography.bodyMedium
            )
        }
        KeyValueRow("Auto-lock", "${ui.onboardingAutoLockMinutes} min")
        Slider(
            value = ui.onboardingAutoLockMinutes.toFloat(),
            onValueChange = { appState.setAutoLockMinutes(it.toInt()) },
            valueRange = 1f..120f,
            steps = 118
        )
    }

    Panel(title = "Recovery", meta = "sensitive") {
        Text(
            "Enter the wallet password to reveal recovery data. Nothing shown here is stored in Settings or written to logs.",
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        PasswordField(
            value = recoveryPassword,
            onValueChange = { recoveryPassword = it },
            label = "Wallet password",
            modifier = Modifier.fillMaxWidth()
        )
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ViewKeyScope.entries.forEach { scope ->
                FilterChip(
                    selected = viewKeyScope == scope,
                    onClick = {
                        viewKeyScope = scope
                        appState.clearRevealedSecrets()
                    },
                    enabled = !ui.secretRevealBusy,
                    label = { Text(scope.label) }
                )
            }
        }
        Text(viewKeyScope.description, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(
                onClick = {
                    chooseEncryptedBackupFile(save = true)?.let { path ->
                        appState.exportWalletBackup(ui.activeWalletAddress, path, recoveryPassword.toCharArray())
                        recoveryPassword = ""
                    }
                },
                enabled = recoveryPassword.isNotBlank() && !ui.walletBackupBusy && !ui.walletImportBusy
            ) { Text(if (ui.walletBackupBusy) "Exporting..." else "Export encrypted backup") }
            OutlinedButton(
                onClick = {
                    chooseEncryptedBackupFile(save = false)?.let { path ->
                        appState.restoreWalletBackup(path, recoveryPassword.toCharArray(), "restored-${System.currentTimeMillis()}")
                        recoveryPassword = ""
                    }
                },
                enabled = recoveryPassword.isNotBlank() && !ui.walletBackupBusy && !ui.walletImportBusy
            ) { Text(if (ui.walletImportBusy) "Restoring..." else "Restore encrypted backup") }
        }
        Text(
            "Keep the backup file and its password somewhere safe. If this computer signs checkpoints, its encrypted node recovery is included automatically.",
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        ui.walletBackupResult?.let { Text("Encrypted backup saved to ${it.path}") }
        ui.walletImportResult?.let { Text("Encrypted backup restored as ${it.name}") }
        ui.walletBackupError?.let { ErrorText(it) }
        ui.walletImportError?.let { ErrorText(it) }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(
                onClick = {
                    appState.revealRecoveryPhrase(recoveryPassword.toCharArray())
                    recoveryPassword = ""
                    notice = null
                },
                enabled = recoveryPassword.isNotBlank() && !ui.secretRevealBusy,
                colors = zButtonColors(),
                shape = MaterialTheme.shapes.small,
                contentPadding = SettingsButtonPadding,
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Outlined.Visibility, contentDescription = null, modifier = Modifier.size(16.dp))
                Text(if (ui.secretRevealBusy) "Checking..." else "Show phrase")
            }
            Button(
                onClick = {
                    appState.revealViewKey(recoveryPassword.toCharArray(), viewKeyScope)
                    recoveryPassword = ""
                    notice = null
                },
                enabled = recoveryPassword.isNotBlank() && !ui.secretRevealBusy,
                colors = zButtonColors(),
                shape = MaterialTheme.shapes.small,
                contentPadding = SettingsButtonPadding,
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Outlined.Key, contentDescription = null, modifier = Modifier.size(16.dp))
                Text("Show view key")
            }
        }
        if (hasVisibleSecrets) {
            OutlinedButton(
                colors = zOutlinedButtonColors(),
                shape = MaterialTheme.shapes.small,
                contentPadding = SettingsButtonPadding,
                onClick = {
                    appState.clearRevealedSecrets()
                    recoveryPassword = ""
                }
            ) {
                Icon(Icons.Outlined.VisibilityOff, contentDescription = null, modifier = Modifier.size(16.dp))
                Text("Hide secrets")
            }
        }
        ui.secretRevealError?.let { ErrorText(it) }
        if (hasVisibleSecrets) {
            Text(
                "Sensitive recovery data is visible. Store it offline and hide it before leaving the device unattended.",
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium
            )
            if (ui.revealedSecretWallet.isNotBlank()) {
                CopyableKeyValueRow("Wallet", ui.revealedSecretWallet)
            }
        }
        ui.revealedRecoveryPhrase?.let { phrase ->
            SelectionContainer {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    KeyValueRow("Type", "recovery phrase")
                    MonoText(phrase, modifier = Modifier.fillMaxWidth(), maxLines = 4)
                    CopyableKeyValueRow("Recovery phrase", phrase)
                }
            }
        }
        ui.revealedViewKey?.let { viewKey ->
            SelectionContainer {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    KeyValueRow("Type", ui.revealedViewKeyScope.label)
                    CopyableKeyValueRow(ui.revealedViewKeyScope.label, viewKey)
                    Text(
                        ui.revealedViewKeyScope.description + " Share it only with someone you trust; it cannot be revoked.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
        notice?.let { Text(it, color = MaterialTheme.colorScheme.onSurfaceVariant) }
    }
}

private fun chooseEncryptedBackupFile(save: Boolean): String? {
    val dialog = java.awt.FileDialog(null as java.awt.Frame?, if (save) "Export encrypted backup" else "Restore encrypted backup", if (save) java.awt.FileDialog.SAVE else java.awt.FileDialog.LOAD)
    return try {
        if (save) dialog.file = "zoka-encrypted-backup-${System.currentTimeMillis()}.json"
        dialog.isVisible = true
        dialog.file?.let { java.io.File(dialog.directory, it).absolutePath }
    } finally {
        dialog.dispose()
    }
}

@Composable
private fun SettingsNetworkPage(ui: ZSilentUiState, appState: ZSilentAppState) {
    val netLive = ui.localRpcOnline && (ui.localConnectedPeers > 0 || ui.networkSynced)
    Panel(title = "Network", meta = if (netLive) "live (p2p)" else if (ui.localRpcOnline) "node online" else "offline") {
        KeyValueRow("Transport", "iroh (QUIC) · hybrid post-quantum TLS (serverless)")
        KeyValueRow("Reachability", if (netLive) "connected via peers" else "isolated")
        KeyValueRow("Connected peers", ui.localConnectedPeers.toString())
        KeyValueRow("Network height", ui.networkHeight.toString())
        KeyValueRow("Node height", ui.chainHeight.toString())
        KeyValueRow("Sync gate", if (ui.networkSynced) "synced" else "syncing")
    }
    val torLive = ui.torEnabled && ui.torStatus == ServiceStatus.Online
    Panel(title = "What the network sees", meta = if (ui.torEnabled) "tor mode" else "ip visible") {
        KeyValueRow(
            "This computer's IP",
            if (ui.torEnabled) "hidden: the node reaches the network only through Tor" else "visible to peers and to the relays"
        )
        KeyValueRow("Your payments", "private: amounts, owners and memos are encrypted")
        KeyValueRow(
            "Tor",
            when {
                !ui.torEnabled -> "off"
                torLive -> "on · the node dials the network's onion seeds"
                ui.torStatus == ServiceStatus.Starting -> "starting"
                ui.torStatus == ServiceStatus.Error -> "error: the node stays off until Tor works"
                else -> "on · waiting for the node to restart"
            }
        )
    }
    Panel(title = "Tor mode", meta = "optional · off by default") {
        val blocked = appState.torModeBlockedReason()
        ToggleRow("Reach the network only through Tor", ui.torEnabled) { on ->
            if (!on || blocked == null) appState.setTorMode(on)
        }
        blocked?.takeIf { !ui.torEnabled }?.let { HintText(it) }
        HintText(
            "With Tor mode on, ZSilent starts its own Tor and the node connects only through it, to the " +
                "network's onion seeds: peers and relays no longer see this computer's IP address, and your " +
                "internet provider does not see that you use Zoka. It costs speed: syncing and sending are " +
                "slower, and a block you mine takes a few seconds longer to reach the network. If Tor cannot " +
                "start, the node stays off rather than connecting without it. Your payments are private " +
                "either way."
        )
    }
    Panel(title = "Local node", meta = if (ui.localRpcOnline) "online" else "offline") {
        KeyValueRow("Local RPC", if (ui.localRpcOnline) "${ZokaNetworkConfig.displayUrl(ui.localRpcUrl)} online" else "offline")
        KeyValueRow("Data", ZokaNetworkConfig.dataDir())
        KeyValueRow("Connected peers", ui.localConnectedPeers.toString())
        KeyValueRow("Stratum", ui.stratum?.listening?.let { "listening on $it" } ?: if (ui.stratumEnabled) "starting" else "off")
    }
}

/**
 * Ajustes de apariencia (decisión D4).
 *
 * El tema ya soportaba densidad y animaciones desde la etapa 0, pero nada las
 * exponía: los tres valores viajaban por `CompositionLocal` con su default y no
 * había forma de cambiarlos. Acá se cierra ese circuito.
 */

/**
 * Categoría Wallets del prototipo.
 *
 * Lista las cuentas y permite marcar la activa. **No incluye borrar**, que el
 * prototipo sí ofrece: `ZSilentAppState` no expone ninguna operación de borrado
 * de wallet, así que no sería reorganizar sino agregar una acción destructiva
 * sobre material de claves. Eso necesita su propio diseño — confirmación,
 * verificación de que hay backup — y no corresponde a una etapa de porteo
 * visual.
 *
 * Exportar e importar tampoco se duplican acá: sus formularios, con ruta y
 * contraseña, ya viven en la pantalla Wallet.
 */
@Composable
private fun SettingsWalletsPage(ui: ZSilentUiState, appState: ZSilentAppState) {
    // The wallet whose removal is being confirmed, by address.
    var removing by remember { mutableStateOf<String?>(null) }
    Panel(title = "Accounts", meta = "${ui.wallets.size} on this device") {
        if (ui.wallets.isEmpty()) {
            EmptyState("No wallets yet.")
        } else {
            ui.wallets.forEach { wallet ->
                val active = wallet.address == ui.activeWalletAddress
                Row(
                    Modifier.fillMaxWidth().padding(vertical = ZTheme.spacing.row / 2),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            wallet.name,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Truncate(
                            ui.shownAddress(wallet.address),
                            head = 14, tail = 6,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    // La completa solo acá, por si alguna wallet la pide: lleva las
                    // claves (1.734 caracteres) y nadie tiene que verla.
                    CopyButton(wallet.address, label = com.zsilent.core.config.ZokaNetworkConfig.FullAddressName.replaceFirstChar { it.uppercase() })
                    if (active) {
                        Pill("default", ZTone.On)
                    } else {
                        ZButton(
                            onClick = { appState.selectWallet(wallet.name) },
                            variant = ZButtonVariant.Outline,
                            size = ZButtonSize.Small,
                        ) { ZButtonText("Set default") }
                    }
                    if (ui.wallets.size > 1 && removing != wallet.address) {
                        ZButton(
                            onClick = { removing = wallet.address },
                            variant = ZButtonVariant.Ghost,
                            size = ZButtonSize.Small,
                            enabled = !ui.walletBusy,
                        ) { ZButtonText("Remove") }
                    }
                }
                if (removing == wallet.address) {
                    RemoveWalletConfirmation(
                        name = wallet.name,
                        busy = ui.walletBusy,
                        onCancel = { removing = null },
                        onConfirm = {
                            appState.removeWallet(wallet.address)
                            removing = null
                        }
                    )
                }
            }
            if (ui.wallets.size == 1) {
                HintText("The only wallet on this device is removed from Danger zone, with Clear all data.")
            }
        }
        ui.walletError?.let { ErrorText(it) }
        HintText("Exportar e importar backups se hace desde la pantalla Wallet, donde están los formularios de ruta y contraseña.")
    }
}

/**
 * Asks before a wallet leaves this PC: its recovery phrase is the only way
 * back, so the person confirms they have it and types the wallet's name.
 */
@Composable
private fun RemoveWalletConfirmation(name: String, busy: Boolean, onCancel: () -> Unit, onConfirm: () -> Unit) {
    var hasPhrase by remember(name) { mutableStateOf(false) }
    var typed by remember(name) { mutableStateOf("") }
    Column(
        Modifier.fillMaxWidth().padding(bottom = ZTheme.spacing.row),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            "This removes $name from this PC: its encrypted file and its saved state. Its coins stay on the " +
                "chain. To use it again, restore it with its 24-word recovery phrase.",
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        ToggleRow("I have this wallet's recovery phrase", hasPhrase) { hasPhrase = it }
        ZLabel("Type the wallet's name to confirm")
        ZInput(value = typed, onValueChange = { typed = it }, modifier = Modifier.fillMaxWidth(), placeholder = name)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ZButton(onClick = onCancel, variant = ZButtonVariant.Outline, size = ZButtonSize.Small) {
                ZButtonText("Cancel")
            }
            ZButton(
                onClick = onConfirm,
                variant = ZButtonVariant.Danger,
                size = ZButtonSize.Small,
                enabled = hasPhrase && typed.trim() == name && !busy,
            ) { ZButtonText("Remove wallet") }
        }
    }
}

@Composable
private fun SettingsAppearancePage(ui: ZSilentUiState, appState: ZSilentAppState) {
    Panel(title = "Theme", meta = if (ui.darkTheme) "dark" else "light") {
        ToggleRow("Dark theme", ui.darkTheme) { appState.setDarkTheme(it) }
        HintText("También se puede cambiar desde el interruptor de la barra superior.")
    }
    Panel(title = "Density", meta = if (ui.compactDensity) "compact" else "cozy") {
        ToggleRow("Compact density", ui.compactDensity) { appState.setCompactDensity(it) }
        HintText("Compacta reduce rellenos y altura de controles. Útil en pantallas chicas.")
    }
    Panel(title = "Motion", meta = if (ui.animationsEnabled) "on" else "off") {
        ToggleRow("Enable animations", ui.animationsEnabled) { appState.setAnimationsEnabled(it) }
        HintText(
            "Apaga las transiciones y los indicadores que laten. Recomendado en " +
                "máquinas lentas o si el movimiento molesta."
        )
    }
}

@Composable
private fun SettingsAboutPage(ui: ZSilentUiState) {
    Panel(title = ZokaNetworkConfig.AppName, meta = "desktop") {
        KeyValueRow("Version", ZokaNetworkConfig.AppVersion)
        KeyValueRow("Package", ZokaNetworkConfig.AppName)
        KeyValueRow("Runtime", "Kotlin JVM 17+")
        KeyValueRow("UI", "Compose Desktop / Material 3")
        KeyValueRow("Installer", "Windows MSI")
    }
    Panel(title = "Details", meta = if (ui.zokaReady) "ready" else "missing") {
        KeyValueRow("Zoka binaries", if (ui.zokaReady) "detected" else "not detected")
        KeyValueRow("Network", if (ui.localRpcOnline && ui.localConnectedPeers > 0) "p2p mesh (${ui.localConnectedPeers} peer(s))" else "isolated")
        KeyValueRow("Node RPC", if (ui.localRpcOnline) "${ZokaNetworkConfig.displayUrl(ui.localRpcUrl)} online" else "offline")
        KeyValueRow("Node height", ui.chainHeight.toString())
        KeyValueRow("Network height", ui.networkHeight.toString())
        KeyValueRow("Sync gate", if (ui.miningSyncReady) "mining enabled" else "mining locked")
        KeyValueRow("Route", if (ui.torEnabled) "Tor mode · onion seeds" else "iroh (QUIC) · Tor mode off")
    }
}

@Composable
private fun SettingsDangerPage(
    confirmReset: Boolean,
    onAskConfirm: () -> Unit,
    onCancel: () -> Unit,
    onReset: () -> Unit
) {
    Panel(title = "Clear all data", meta = "danger") {
        Text(
            "This returns ${ZokaNetworkConfig.AppName} to onboarding and removes local encrypted wallet files from this device. Funds stay on-chain; recovery requires the seed phrase.",
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (!confirmReset) {
            Button(
                colors = zButtonColors(),
                shape = MaterialTheme.shapes.small,
                contentPadding = SettingsButtonPadding,
                onClick = onAskConfirm
            ) {
                Icon(Icons.Outlined.DeleteForever, contentDescription = null, modifier = Modifier.size(16.dp))
                Text("Clear all data")
            }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(
                    colors = zOutlinedButtonColors(),
                    shape = MaterialTheme.shapes.small,
                    contentPadding = SettingsButtonPadding,
                    onClick = onCancel
                ) { Text("Cancel") }
                Button(
                    onClick = onReset,
                    colors = zButtonColors(),
                    shape = MaterialTheme.shapes.small,
                    contentPadding = SettingsButtonPadding
                ) {
                    Icon(Icons.Outlined.WarningAmber, contentDescription = null, modifier = Modifier.size(16.dp))
                    Text("Confirm clear")
                }
            }
        }
    }
}

@Composable
private fun SettingsActionButton(
    title: String,
    detail: String,
    icon: ImageVector,
    actionLabel: String = "Open",
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(
                detail,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Button(
            onClick = onClick,
            enabled = enabled,
            colors = zButtonColors(),
            shape = MaterialTheme.shapes.small,
            contentPadding = SettingsButtonPadding
        ) {
            Text(actionLabel, style = MaterialTheme.typography.labelLarge)
            Icon(Icons.AutoMirrored.Outlined.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
        }
    }
}

@Composable
internal fun ToggleRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Switch(checked = checked, onCheckedChange = onCheckedChange, colors = com.zsilent.core.ui.components.zSwitchColors())
    }
}

private fun activeLocalWallet(ui: ZSilentUiState): LocalWallet? {
    return ui.wallets.firstOrNull { it.address == ui.activeWalletAddress }
        ?: ui.wallets.firstOrNull { it.name == ui.activeWalletName }
}

private fun activeWalletAvailable(ui: ZSilentUiState, wallet: LocalWallet?): String {
    return privateBalanceLabel(ui, ui.walletBalance?.balance, wallet?.balance)
}

private fun activeWalletLocked(ui: ZSilentUiState, wallet: LocalWallet?): String {
    return privateBalanceLabel(ui, ui.walletBalance?.lockedBalance, wallet?.lockedBalance)
}

private fun activeWalletTotal(ui: ZSilentUiState, wallet: LocalWallet?): String {
    return privateBalanceLabel(ui, ui.walletBalance?.totalBalance, wallet?.totalBalance)
}

private fun privateBalanceLabel(ui: ZSilentUiState, value: String?, fallback: String? = null): String {
    val resolved = value?.takeIf { it.isNotBlank() } ?: fallback?.takeIf { it.isNotBlank() }
    return when {
        ui.balancesHidden -> "hidden"
        resolved == null && ui.walletLocked -> "requires unlock"
        resolved == null -> "0 ${com.zsilent.core.config.ZokaNetworkConfig.Ticker}"
        else -> "$resolved ${com.zsilent.core.config.ZokaNetworkConfig.Ticker}"
    }
}

private fun shortHash(value: String): String {
    return if (value.length <= 18) value else "${value.take(10)}...${value.takeLast(8)}"
}

private fun syncEtaLabel(
    samples: List<SyncSample>,
    remainingBlocks: Long,
    synced: Boolean,
    rpcOnline: Boolean
): String {
    if (synced) return "complete"
    if (!rpcOnline) return "waiting for node"
    if (remainingBlocks <= 0L) return "almost ready"
    val rate = syncBlocksPerSecond(samples)
    if (rate <= 0.0) return "calculating"
    val seconds = (remainingBlocks / rate).toLong().coerceAtLeast(1L)
    return formatDurationSeconds(seconds)
}

private fun syncSpeedLabel(samples: List<SyncSample>, synced: Boolean): String {
    if (synced) return "synced"
    val rate = syncBlocksPerSecond(samples)
    return if (rate <= 0.0) {
        "waiting for blocks"
    } else {
        "%.2f blocks/s".format(rate)
    }
}

private fun syncBlocksPerSecond(samples: List<SyncSample>): Double {
    if (samples.size < 2) return 0.0
    val last = samples.last()
    val first = samples.firstOrNull { it.height < last.height } ?: return 0.0
    val deltaBlocks = (last.height - first.height).coerceAtLeast(0L)
    val deltaSeconds = (last.timestampMillis - first.timestampMillis).coerceAtLeast(1L) / 1_000.0
    if (deltaBlocks <= 0L || deltaSeconds <= 0.0) return 0.0
    return deltaBlocks / deltaSeconds
}

private fun syncEncouragement(ui: ZSilentUiState, samples: List<SyncSample>): String {
    return when {
        ui.networkSynced -> "Ready. Node chain is aligned with the network."
        ui.syncBusy && syncBlocksPerSecond(samples) > 0.0 -> "Importing verified blocks. You can leave this screen open and watch the line climb."
        ui.syncBusy -> "Preparing block import. The first blocks can take a moment while the chain database opens."
        ui.localRpcOnline -> "Node is alive. ZSilent is comparing heights and waiting for the next sync step."
        ui.rpcOnline -> "Bootstrap is reachable. Start sync when ready, or keep the node open for live catch-up."
        else -> "Waiting for bootstrap RPC. Wallet secrets stay on this device while network status reconnects."
    }
}

private fun formatElapsedMillis(millis: Long): String {
    val totalSeconds = (millis.coerceAtLeast(0L) / 1_000L).toInt()
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "%02d:%02d".format(minutes, seconds)
}

private fun formatDurationSeconds(seconds: Long): String {
    val clean = seconds.coerceAtLeast(0L)
    val hours = clean / 3_600L
    val minutes = (clean % 3_600L) / 60L
    val secs = clean % 60L
    return when {
        hours > 0L -> "%dh %02dm".format(hours, minutes)
        minutes > 0L -> "%dm %02ds".format(minutes, secs)
        else -> "%ds".format(secs)
    }
}

private fun seedMetricHistory(value: Double, points: Int = 24): List<Double> {
    return List(points) { value }
}

private fun appendMetricSample(history: List<Double>, value: Double, points: Int = 24): List<Double> {
    val cleanValue = if (value.isFinite()) value else 0.0
    return (history + cleanValue).takeLast(points)
}

private fun defaultWalletBackupPath(walletName: String): String {
    val safeName = walletName
        .ifBlank { "wallet" }
        .map { char -> if (char.isLetterOrDigit() || char == '-' || char == '_') char else '_' }
        .joinToString("")
    val desktop = Path.of(System.getProperty("user.home"), "Desktop")
    return desktop.resolve("$safeName.zoka-wallet-backup.json").toString()
}

private fun transferStatusLabel(ui: ZSilentUiState, result: SendResult): String {
    val statuses = result.transactionHashes.map { singleTransferStatus(ui, it) }.toSet()
    return when {
        result.transactionHashes.isEmpty() -> "not available"
        statuses.size == 1 -> statuses.first()
        statuses.contains("queued") -> "partially queued"
        statuses.contains("confirmed") -> "partially confirmed"
        else -> "recorded"
    }
}

private fun singleTransferStatus(ui: ZSilentUiState, hash: String): String {
    if (hash.isBlank()) return "unknown"
    if (ui.pendingPrivateTransfers.pendingPrivateTxHashes.any { it.equals(hash, ignoreCase = true) }) {
        return "queued"
    }
    val historyStatus = ui.walletHistory.transactions
        .firstOrNull { it.txHash.equals(hash, ignoreCase = true) }
        ?.status
        ?.takeIf { it.isNotBlank() }
    return historyStatus ?: "recorded"
}

private fun formatHashrate(hashesPerSecond: Long): String {
    val value = hashesPerSecond.toDouble()
    return when {
        hashesPerSecond <= 0L -> "0 H/s"
        value >= 1_000_000_000_000.0 -> "%.2f TH/s".format(value / 1_000_000_000_000.0)
        value >= 1_000_000_000.0 -> "%.2f GH/s".format(value / 1_000_000_000.0)
        value >= 1_000_000.0 -> "%.2f MH/s".format(value / 1_000_000.0)
        value >= 1_000.0 -> "%.2f KH/s".format(value / 1_000.0)
        else -> "$hashesPerSecond H/s"
    }
}

/**
 * Peers Tor: direcciones onion que el usuario agrega a mano.
 *
 * Existe porque quien no puede abrir puertos en su router depende de salir a
 * buscar vecinos, y la red conocida es chica. Intercambiar direcciones con
 * alguien de confianza arma un enlace que sobrevive a los reinicios: el nodo
 * las trata como semillas, las guarda en su peerstore y reintenta mientras no
 * llegue al objetivo de vecinos.
 *
 * Se aplican al arrancar el nodo, no en caliente, porque viajan como argumentos
 * del proceso. La pantalla lo dice en vez de dejar al usuario preguntandose por
 * que no pasa nada.
 */
@Composable
private fun TorPeersPanel(ui: ZSilentUiState, appState: ZSilentAppState) {
    var entrada by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    // Direcciones de los pares conectados ahora, para marcar cuales de los
    // manuales estan efectivamente en linea.
    val conectadas = ui.peers.mapNotNull { it.address }.toSet()

    Panel(
        title = "Peers Tor",
        meta = if (ui.manualPeers.isEmpty()) "ninguno" else "${ui.manualPeers.size} guardado(s)"
    ) {
        Text(
            "Agregá direcciones onion de gente que conozcas. Tu nodo las trata como " +
                "semillas: las guarda y reintenta mientras estén online, aunque se apaguen " +
                "por días. Sirve sobre todo si no podés abrir puertos en tu router.",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodySmall
        )

        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = entrada,
                onValueChange = { entrada = it; error = null },
                label = { Text("Dirección onion o multiaddr") },
                singleLine = true,
                colors = zFieldColors(),
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.weight(1f)
            )
            ZButton(
                onClick = {
                    error = appState.addManualPeer(entrada)
                    if (error == null) entrada = ""
                },
                enabled = entrada.isNotBlank(),
                variant = ZButtonVariant.Accent,
                size = ZButtonSize.Small
            ) { ZButtonText("Agregar") }
        }
        error?.let { ErrorText(it) }

        if (ui.manualPeers.isEmpty()) {
            HintText(
                "Todavía no agregaste ninguno. Pedile la dirección a alguien y pasale la " +
                    "tuya, que está en el panel de arriba."
            )
        } else {
            ui.manualPeers.forEach { peer ->
                val enLinea = conectadas.any { it.startsWith(peer) || peer.startsWith(it) }
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Pill(
                        text = if (enLinea) "EN LÍNEA" else "SIN CONECTAR",
                        tone = if (enLinea) ZTone.On else ZTone.Off
                    )
                    Text(
                        peer,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f)
                    )
                    ZButton(
                        onClick = { appState.removeManualPeer(peer) },
                        variant = ZButtonVariant.Danger,
                        size = ZButtonSize.Small
                    ) { ZButtonText("Quitar") }
                }
            }
            HintText(
                "Los cambios se aplican al reiniciar el nodo. \"Sin conectar\" no significa " +
                    "que esté mal: puede estar apagado, o el circuito de Tor todavía " +
                    "armándose."
            )
        }

        HintText(
            "Compartir tu dirección onion le permite a quien la tenga saber cuándo tu nodo " +
                "está online y conectarse. Entre gente que se conoce está bien; publicarla " +
                "en un canal abierto es otra cosa."
        )
    }
}
