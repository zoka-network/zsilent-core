package com.zsilent.core.core.node

import com.zsilent.core.config.ZokaNetworkConfig
import com.zsilent.core.core.process.ZokaProcessKiller
import com.zsilent.core.models.LogLevel
import com.zsilent.core.models.RuntimeLog
import com.zsilent.core.models.ServiceStatus
import com.zsilent.core.services.ZokaCli
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.io.BufferedReader
import java.io.File
import java.io.InputStreamReader

private val NODE_ANSI_CSI = Regex("\u001B\\[[;?0-9]*[ -/]*[@-~]")
private val NODE_ANSI_OSC = Regex("\u001B\\][^\u0007\u001B]*(?:\u0007|\u001B\\\\)")
private val EXPLICIT_DIAGNOSTIC_LEVEL = Regex(
    """(?:^|[\s\[])(?:warn(?:ing)?|error|err)(?=[\s:\]])""",
    RegexOption.IGNORE_CASE
)
private val NODE_NETWORK_CHURN_MARKERS = listOf(
    "seed reconnect dial failed",
    "seed reconnect warmup failed",
    "seed dial started",
    "Tor mode only allows",
    "Unsupported resolved address",
    "failed to add Kademlia peer",
    "connection closed while pumping",
    "keep-alive timeout",
    "tried to dial local peer"
)

/**
 * Labels emitted by `zoka fullnode --dashboard` on every refresh.
 *
 * These are presentation rows, not discrete runtime events. Matching remains
 * anchored to the beginning of a normalized line so an operational message
 * that merely mentions (for example) "connected peers" is not hidden.
 */
private val DASHBOARD_NOISE = listOf(
    "ZOKA Fullnode",
    "Session uptime",
    "Last event",
    "Local label",
    "Address",
    "Available",
    "Locked",
    "Total",
    "Transactions",
    "View-only",
    "Peer ID",
    "Listen address",
    "Seed peer",
    "Transport",
    "Connected peers",
    "Incompatible peers",
    "PBFT peers",
    "Pending private txs",
    "Recent avg block txs",
    "Next block reward",
    "Next halving",
    "Emitted supply",
    "Remaining supply",
    "Auto-mining",
    "Algorithm",
    "CPU power",
    "Mining height",
    "Synced height",
    "Warmup remaining",
    "Mode",
    "Reward target",
    "Coinbase maturity",
    "Session rewards",
    "Session mined blocks",
    "Hashrate estimate",
    "Difficulty",
    "Solve time avg",
    "Press Ctrl+C to stop."
)

private val DASHBOARD_SECTIONS = setOf("Mining", "Chain", "Network", "Wallet")
private val OPERATIONAL_ROW_SUFFIX = Regex(
    """^(?:changed|connected|disconnected|failed|recovered|accepted|rejected|started|stopped|switched|completed|advertised|degraded|restored|updated|rotated|unavailable|ready)\b""",
    RegexOption.IGNORE_CASE
)

private fun stripNodeTerminalCodes(line: String): String =
    line.replace(NODE_ANSI_OSC, "").replace(NODE_ANSI_CSI, "")

/**
 * Los pares manuales que le corresponden al nodo de [network]: los que están
 * en su puerto P2P. Los guardados con el puerto de otra red quedan afuera; los
 * de Zenith (28080), que venían del setup de la 2.1, se le pasaban al nodo de
 * la testnet de Quantic, que no habla su protocolo.
 */
internal fun manualPeersForNetwork(peers: List<String>, network: String): List<String> {
    val port = ZokaNetworkConfig.p2pPort(network)
    return peers.map { it.trim() }.filter { it.isNotEmpty() && multiaddrPort(it) == port }
}

private val MULTIADDR_PORT = Regex("""(?:/tcp/|:)(\d+)(?=/|$)""")

private fun multiaddrPort(multiaddr: String): Int? =
    MULTIADDR_PORT.findAll(multiaddr).lastOrNull()?.groupValues?.get(1)?.toIntOrNull()

/** Visible-stream policy kept internal so its narrow matching can be tested. */
internal fun shouldDropNodePanelLine(line: String): Boolean {
    if (line.isBlank()) return true

    val withoutTerminalCodes = stripNodeTerminalCodes(line).trim()
    if (withoutTerminalCodes.isBlank()) return true
    if (EXPLICIT_DIAGNOSTIC_LEVEL.containsMatchIn(withoutTerminalCodes)) return false
    if (withoutTerminalCodes.matches(Regex("^[\\s|=\\-─━]+$"))) return true

    val normalized = withoutTerminalCodes
        .trimStart { it.isWhitespace() || it == '>' || it == '›' || it == '»' }
        .trim()

    if (DASHBOARD_SECTIONS.any { normalized.equals(it, ignoreCase = true) }) return true
    return DASHBOARD_NOISE.any { label ->
        if (normalized.equals(label, ignoreCase = true)) return@any true
        if (!normalized.startsWith("$label ", ignoreCase = true)) return@any false

        // A real event can legitimately start with a dashboard label (for
        // example "Connected peers changed from 1 to 2"). Preserve those;
        // `Last event` itself is the dashboard's continuously rewritten
        // summary and remains intentionally compacted.
        val suffix = normalized.substring(label.length).trimStart()
        label.equals("Last event", ignoreCase = true) ||
            !OPERATIONAL_ROW_SUFFIX.containsMatchIn(suffix)
    }
}

/** Compact only unlevelled connection churn; explicit WARN/ERROR stays visible. */
internal fun shouldDropNodeChurnLine(rawLine: String): Boolean {
    val stripped = stripNodeTerminalCodes(rawLine)
    if (EXPLICIT_DIAGNOSTIC_LEVEL.containsMatchIn(stripped)) return false
    return NODE_NETWORK_CHURN_MARKERS.any { stripped.contains(it, ignoreCase = true) }
}

class NodeController(private val cli: ZokaCli) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var process: Process? = null
    private var stopRequested = false
    private var lastStartParams: StartParams? = null
    private var restartAttempt = 0
    val readyFile: File = File(cli.dataRoot, "zsilent/fullnode-ready.json")

    /// Full node output persisted to disk. The in-app panel is capped and
    /// filtered; this is the complete record, and the path users can be
    /// pointed at when reporting a problem.
    val logFile: File = File(cli.dataRoot, "logs/node.log")
    private val diskLog = RollingNodeLog(logFile, MAX_LOG_BYTES)

    private data class StartParams(
        val password: String,
        val address: String,
        val network: String,
        val power: String,
        val autoMine: Boolean,
        val threads: Int?,
        val torProxy: String,
        val torOnly: Boolean,
        val externalAddrs: List<String>,
        /**
         * Direcciones onion que el usuario agregó a mano.
         *
         * Viajan como `--seed` repetido, que es el mismo camino de las semillas
         * del manifiesto: el nodo las guarda en su peerstore y reintenta contra
         * ellas mientras no llegue al objetivo de vecinos. No hace falta nada
         * nuevo del lado del nodo.
         */
        val manualPeers: List<String>,
        /**
         * El modo con el que arranco este proceso.
         *
         * Viaja en los parametros porque el reinicio automatico vuelve a
         * llamar a `start` con ellos: sin esto, un nodo levantado antes del
         * login se reiniciaria pidiendo una contrasena que todavia no existe,
         * y se quedaria abajo hasta que el usuario iniciara sesion.
         */
        val syncOnly: Boolean,
        /** Donde escucha el Stratum para XMRig, o vacio sin el. */
        val stratumBind: String
    )

    private val _status = MutableStateFlow(ServiceStatus.Offline)
    val status: StateFlow<ServiceStatus> = _status

    private val _logs = MutableSharedFlow<RuntimeLog>(extraBufferCapacity = 256)
    val logs: SharedFlow<RuntimeLog> = _logs

    /** El aviso de que el puerto de la API estaba ocupado y el nodo se mudó, o `null`. */
    private val _apiNotice = MutableStateFlow<String?>(null)
    val apiNotice: StateFlow<String?> = _apiNotice

    fun start(
        password: String,
        address: String = "",
        network: String = ZokaNetworkConfig.Network,
        power: String = "low",
        autoMine: Boolean = false,
        threads: Int? = null,
        torProxy: String = "",
        torOnly: Boolean = false,
        externalAddrs: List<String> = emptyList(),
        manualPeers: List<String> = emptyList(),
        /**
         * Bajar bloques sin abrir ninguna wallet.
         *
         * Permite empezar a sincronizar apenas se abre ZSilent, mientras el
         * usuario todavia esta en el login. El nodo no desbloquea, no crea y
         * no escribe ninguna wallet: solo descarga y valida bloques. Cuando se
         * inicia sesion, ZSilent reinicia el nodo en modo completo.
         */
        syncOnly: Boolean = false,
        /**
         * Donde escucha el Stratum del nodo para XMRig (`--stratum host:puerto`),
         * o vacio para no abrirlo. En modo solo-sincronizar no se abre: un nodo
         * que todavia baja bloques no tiene trabajo que darle a un minero.
         */
        stratumBind: String = ""
    ) {
        val binary = cli.zoka
        if (process?.isAlive == true) {
            _logs.tryEmit(RuntimeLog("node", "Node is already controlled by ZSilent."))
            return
        }
        if (binary == null) {
            _status.value = ServiceStatus.Error
            _logs.tryEmit(RuntimeLog("node", "zoka binary not found. Build target/release/zoka with --features quantic-pq first."))
            return
        }
        // El nodo v2 no abre ninguna wallet ni recibe su contraseña: arranca
        // antes del login igual que después. Tor, la onion, las instantáneas
        // por iroh y los pares por multiaddr eran de la v1: el nodo v2 va por
        // iroh, con las semillas del manifiesto que trae compilado, así que
        // esos parámetros se guardan para el reinicio pero no viajan.
        // En modo solo-sincronizar no se abre el Stratum: un nodo que todavía
        // baja bloques no tiene trabajo que darle a un minero.
        val cleanStratumBind = if (syncOnly) "" else stratumBind.trim()

        stopRequested = false
        lastStartParams = StartParams(
            password,
            address,
            network,
            power,
            autoMine,
            threads,
            torProxy,
            torOnly,
            externalAddrs.map { it.trim() }.filter { it.isNotBlank() }.distinct(),
            manualPeers,
            syncOnly,
            stratumBind
        )
        _status.value = ServiceStatus.Starting
        val nodeDir = File(cli.networkDir(network), "node").apply { mkdirs() }
        val descriptor = cli.nodeDescriptor(network)
        // El nodo nunca pisa un archivo: el descriptor de la corrida anterior
        // se borra antes de arrancar.
        if (descriptor.exists()) descriptor.delete()
        val secret = runCatching { identitySecret(nodeDir) }.getOrElse {
            _status.value = ServiceStatus.Error
            _logs.tryEmit(RuntimeLog("node", "Cannot prepare the node identity: ${sanitize(it.message ?: "unknown error")}", level = LogLevel.Error))
            return
        }
        // Si otro programa tiene el puerto de la API (el 9140), el nodo de
        // ZSilent escucha en otro libre en vez de caerse y dejar a la pantalla
        // leyendo un nodo ajeno. Se elige en cada arranque, también en los
        // reinicios automáticos.
        val api = LocalApiPort.choose(ZokaNetworkConfig.ConfiguredLocalRpcUrl)
        ZokaNetworkConfig.useLocalRpcUrl(api.url)
        _apiNotice.value = api.notice
        api.notice?.let { _logs.tryEmit(RuntimeLog("node", it, level = LogLevel.Warning)) }
        val command = mutableListOf(
            "quantic-pq-node",
            "serve",
            "--network", network,
            "--db", File(nodeDir, "db").absolutePath,
            "--identity", File(nodeDir, "node.identity").absolutePath,
            "--api", api.bind,
            "--descriptor-out", descriptor.absolutePath
        )
        // XMRig mina contra este nodo: cada bloque le paga a la dirección con la
        // que entra el minero, o a la de `--mine-to` si entra con otro nombre.
        if (cleanStratumBind.isNotBlank()) {
            command += listOf("--stratum", cleanStratumBind)
        }
        // En la testnet `--mine-to` solo dice a quién le paga el Stratum: sin
        // Stratum el nodo no lo acepta. En regtest prende su minero de prueba.
        if (!syncOnly && ZokaNetworkConfig.isAddress(address) &&
            (cleanStratumBind.isNotBlank() || network == "regtest")
        ) {
            command += listOf("--mine-to", address.trim())
        }
        // Modo Tor (opcional): el nodo sale solo por el SOCKS del Tor que
        // levantó ZSilent, sin UDP ni relays, y solo hacia semillas .onion.
        if (torProxy.isNotBlank()) {
            command += listOf("--tor", torProxy.trim())
        }
        checkpointAuthorityDir(network)?.let { dir ->
            command += listOf("--authority", dir.absolutePath)
            command += AuthoritySupport.protectionFlags()
            _logs.tryEmit(RuntimeLog("node", "Checkpoint authority keys found in ${dir.absolutePath}: this node signs the chain's checkpoints."))
        }
        val builder = cli.processBuilder(binary, command)
        // La única credencial que recibe el nodo es la de su propia identidad
        // de red; ninguna de las wallets.
        builder.environment()[IDENTITY_PASSWORD_ENV] = secret
        builder.redirectErrorStream(true)

        scope.launch {
            runCatching {
                val child = builder.start()
                process = child
                _status.value = ServiceStatus.Online
                _logs.tryEmit(
                    RuntimeLog(
                        "node",
                        if (autoMine) {
                            "Started full node with integrated mining. Waiting for RPC and sync warmup."
                        } else {
                            "Started full node in node-only mode. Waiting for RPC and sync warmup."
                        }
                    )
                )
                streamLogs(child)
                val exitCode = child.waitFor()
                val expectedStop = stopRequested
                process = null
                stopRequested = false
                _logs.tryEmit(
                    RuntimeLog(
                        "node",
                        "Node stopped with exit code $exitCode",
                        level = if (expectedStop || exitCode == 0) LogLevel.Info else LogLevel.Warning
                    )
                )
                if (expectedStop) {
                    _status.value = ServiceStatus.Offline
                    restartAttempt = 0
                } else {
                    handleUnexpectedExit(exitCode)
                }
            }.onFailure {
                process = null
                stopRequested = false
                _logs.tryEmit(
                    RuntimeLog(
                        "node",
                        "Failed to start node: ${sanitize(it.message ?: "unknown error")}",
                        level = LogLevel.Error
                    )
                )
                _status.value = ServiceStatus.Error
            }
        }
    }

    private suspend fun handleUnexpectedExit(exitCode: Int) {
        val params = lastStartParams
        if (params == null) {
            _status.value = if (exitCode == 0) ServiceStatus.Offline else ServiceStatus.Error
            return
        }
        restartAttempt += 1
        if (restartAttempt > 5) {
            _logs.tryEmit(
                RuntimeLog(
                    "node",
                    "Node exited unexpectedly $restartAttempt times in a row; giving up auto-restart. Toggle the node again from the panel.",
                    level = LogLevel.Error
                )
            )
            _status.value = ServiceStatus.Error
            restartAttempt = 0
            return
        }
        val backoffSeconds = (2 * restartAttempt).coerceAtMost(30).toLong()
        _logs.tryEmit(
            RuntimeLog(
                "node",
                "Node exited unexpectedly (code=$exitCode). Auto-restart attempt $restartAttempt in ${backoffSeconds}s...",
                level = LogLevel.Warning
            )
        )
        _status.value = ServiceStatus.Starting
        kotlinx.coroutines.delay(backoffSeconds * 1000L)
        if (stopRequested) {
            _status.value = ServiceStatus.Offline
            return
        }
        start(
            password = params.password,
            address = params.address,
            network = params.network,
            power = params.power,
            autoMine = params.autoMine,
            threads = params.threads,
            torProxy = params.torProxy,
            torOnly = params.torOnly,
            externalAddrs = params.externalAddrs,
            manualPeers = params.manualPeers,
            syncOnly = params.syncOnly,
            stratumBind = params.stratumBind
        )
    }

    /** Hay un nodo lanzado por este controlador y sigue vivo. */
    fun ownsRunningProcess(): Boolean = process?.isAlive == true

    fun stop() {
        _status.value = ServiceStatus.Stopping
        stopRequested = true
        lastStartParams = null
        restartAttempt = 0
        ZokaProcessKiller.terminate(process)
        ZokaProcessKiller.terminateManagedZokaProcesses(cli)
        process = null
        _status.value = ServiceStatus.Offline
    }

    fun close() {
        stop()
    }

    private suspend fun streamLogs(child: Process) {
        openLogFile()
        try {
            BufferedReader(InputStreamReader(child.inputStream)).useLines { lines ->
                lines.forEach { line ->
                    val clean = sanitize(line)

                    // Everything goes to the log file, including the churn the
                    // panel drops. The in-app panel keeps only the last few
                    // hundred lines and scrolls far too fast to read while
                    // mining, which made real diagnosis impossible -- the file
                    // is the copy you can actually grep after the fact.
                    // Sanitized, not raw: this lands on disk and may get
                    // shared when asking for help.
                    if (clean.isNotBlank()) writeLogLine(clean)

                    // Drop repetitive network churn (failed seed dials,
                    // transport negotiation, warmup retries) BEFORE
                    // sanitizing. In a hybrid Tor+TCP node these fire many
                    // times a second while peers are still being found and
                    // flooded the panel; sanitize() also rewrites anything
                    // with "seed" to a redaction marker, so filtering after it
                    // can't tell noise apart.
                    if (isNetworkChurn(line)) return@forEach
                    if (clean.isNotBlank() && !shouldDropLine(clean)) {
                        _logs.tryEmit(RuntimeLog("node", clean))
                    }
                }
            }
        } finally {
            closeLogFile()
        }
    }

    @Synchronized
    private fun openLogFile() {
        closeLogFile()
        try {
            diskLog.open()
            writeLogLine("--- node session started ---")
            // Surface the path in the panel too, so it's discoverable without
            // knowing where the data directory lives.
            _logs.tryEmit(RuntimeLog("node", "Full node log: ${logFile.absolutePath}"))
        } catch (_: Exception) {
            // Logging to disk is a diagnostic aid, never a reason to fail to
            // run the node.
            diskLog.close()
        }
    }

    @Synchronized
    private fun writeLogLine(line: String) {
        diskLog.append(line)
    }

    @Synchronized
    private fun closeLogFile() {
        diskLog.close()
    }

    private fun sanitize(line: String): String {
        val noAnsi = stripNodeTerminalCodes(line)
        val sensitive = listOf(
            "seed phrase", "recovery phrase", "mnemonic",
            "private key", "spend key", "scan key", "spending key",
            "password", "secret"
        )
        return if (sensitive.any { noAnsi.contains(it, ignoreCase = true) }) {
            "[redacted sensitive log line]"
        } else {
            noAnsi.trim()
        }
    }

    private fun isNetworkChurn(rawLine: String): Boolean = shouldDropNodeChurnLine(rawLine)

    private fun shouldDropLine(line: String): Boolean = shouldDropNodePanelLine(line)

    companion object {
        /// Rotate the node log past this size, keeping one previous file, so
        /// a node left running for weeks can't fill the disk.
        private const val MAX_LOG_BYTES = 8L * 1024 * 1024
        private const val IDENTITY_PASSWORD_ENV = "ZOKA_PQ_PASSWORD"
    }

    /**
     * La contraseña con la que el nodo cifra su identidad de red
     * (`ZOKA_PQ_PASSWORD`): 32 bytes al azar, creados en el primer arranque al
     * lado de ella. La identidad no mueve fondos; la protege el perfil del
     * usuario, como al resto de la carpeta de datos. Sin esto el nodo no podría
     * arrancar antes del login ni reiniciarse solo.
     */
    private fun identitySecret(nodeDir: File): String {
        val file = File(nodeDir, "node.identity.secret")
        if (file.isFile) {
            val saved = file.readText().trim()
            require(saved.isNotEmpty()) { "${file.name} is empty" }
            return saved
        }
        val bytes = ByteArray(32).also { java.security.SecureRandom().nextBytes(it) }
        val created = bytes.joinToString("") { "%02x".format(it) }
        file.writeText(created)
        return created
    }

    /**
     * La carpeta con las claves de la autoridad de checkpoints, si esta PC las
     * tiene: la de `ZSILENT_CHECKPOINT_AUTHORITY_DIR` ("none" lo apaga), o en la
     * testnet la de la red v1, donde las dejó `zoka checkpoint-keygen` (la
     * testnet v2 usa las mismas claves). Si no son las compiladas, el nodo no
     * arranca: es mejor que firmar algo que nadie aceptaría.
     */
    /** Si esta PC firma los checkpoints de la red (es su semilla): no puede ir por Tor. */
    fun holdsCheckpointAuthority(network: String = ZokaNetworkConfig.Network): Boolean =
        checkpointAuthorityDir(network) != null

    private fun checkpointAuthorityDir(network: String): File? {
        return AuthoritySupport.directory(cli, network)
    }
}
