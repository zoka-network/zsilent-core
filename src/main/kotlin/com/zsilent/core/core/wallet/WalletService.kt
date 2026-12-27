package com.zsilent.core.core.wallet

import com.zsilent.core.config.ZokaNetworkConfig
import com.zsilent.core.models.FeeEstimate
import com.zsilent.core.models.LocalWallet
import com.zsilent.core.models.SendProgress
import com.zsilent.core.models.SendResult
import com.zsilent.core.models.WalletBalance
import com.zsilent.core.models.WalletHistory
import com.zsilent.core.models.WalletHistoryEntry
import com.zsilent.core.models.WalletListResponse
import com.zsilent.core.models.WalletReceiveInfo
import com.zsilent.core.services.ZokaCli
import com.zsilent.core.core.node.AuthoritySupport
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonObject
import java.io.File
import java.nio.file.Files
import java.nio.file.StandardOpenOption
import java.nio.file.Path

data class WalletSummary(
    val name: String,
    val address: String,
    val locked: Boolean,
    val balanceLabel: String
)

data class WalletCreationResult(
    val name: String,
    val address: String,
    val recoveryPhrase: String?,
    /** La dirección que se comparte (`ZQ…` en la mainnet); vacía si el nodo no la dio. */
    val shortAddress: String = ""
)

data class WalletBackupResult(
    val name: String,
    val address: String,
    val path: String
)

data class WalletImportResult(
    val name: String,
    val address: String,
    val path: String
)

data class WalletPassphraseChangeResult(
    val name: String,
    val address: String
)

data class RecoveryPhraseResult(
    val words: Int,
    val phrase: String
)

@Serializable
data class WalletSecretsResult(
    @SerialName("wallet_name")
    val walletName: String = "",
    @SerialName("wallet_type")
    val walletType: String = "",
    val address: String = "",
    @SerialName("user_address")
    val userAddress: String = "",
    val mnemonic: String? = null,
    @SerialName("scan_private_key_hex")
    val scanPrivateKeyHex: String = "",
    @SerialName("scan_public_key_hex")
    val scanPublicKeyHex: String = "",
    @SerialName("spend_private_key_hex")
    val spendPrivateKeyHex: String = "",
    @SerialName("spend_public_key_hex")
    val spendPublicKeyHex: String = "",
    /** Zoka Quantic: sees the wallet's payments and balance, cannot spend. */
    @SerialName("view_key")
    val viewKey: String = ""
)

/** Palabras de la frase de Zoka Quantic: 256 bits, 128 frente a Grover. */
const val QUANTIC_SEED_WORDS = 24

/** Maximum receive addresses derived from one recovery phrase (0..7). */
const val MAX_RECEIVE_ADDRESSES = 8

data class NewReceiveAddressResult(
    val address: ReceiveAddress,
    val published: Boolean,
    val historyNote: String? = null
)

/**
 * Las wallets de Zoka Quantic v2, por `zoka quantic-pq-wallet`, que tiene las
 * acciones y las respuestas de la `quantic-wallet` de la v1. Las firmas son las
 * de antes para que el resto de la app no cambie: la wallet se elige por su
 * dirección (`--address`), la contraseña viaja por variable de entorno y la
 * frase nunca como argumento. Saldo, historial y envíos leen una copia de la
 * cadena que cada llamada pone al día con el nodo local (`--peer`).
 */
class WalletService(private val cli: ZokaCli) {
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    fun available(): Boolean = cli.zoka?.exists() == true

    suspend fun listWallets(
        password: CharArray? = null,
        network: String = ZokaNetworkConfig.Network
    ): WalletListResponse = withContext(Dispatchers.IO) {
        val reply: QwList = runJson(quanticArgs("list", network), password)
        WalletListResponse(
            network = reply.network.ifBlank { network },
            privateWallets = reply.details.map { wallet ->
                LocalWallet(
                    name = wallet.name,
                    address = wallet.address,
                    shortAddress = wallet.shortAddress,
                    encrypted = true,
                    unlocked = wallet.unlocked
                )
            }
        )
    }

    /**
     * Publica la dirección completa de `wallet` en el directorio del nodo local,
     * para que le puedan pagar con la corta. La dirección es pública: no pide
     * contraseña. El sello de trabajo lo busca `quantic-wallet` (unos segundos).
     * Devuelve la dirección corta.
     */
    suspend fun publishAddress(
        wallet: String,
        network: String = ZokaNetworkConfig.Network
    ): String = withContext(Dispatchers.IO) {
        require(wallet.isNotBlank()) { "wallet is required" }
        val reply: QwPublished = runJson(quanticArgs("publish-address", network) + select(wallet), null)
        reply.shortAddress
    }

    /**
     * Las direcciones de la wallet, la principal primero (punto 4 de la
     * revisión del 10/11): todas son de la misma frase, y quienes pagan a dos
     * distintas no pueden saber que pagaron a la misma wallet.
     */
    suspend fun receiveAddresses(
        wallet: String,
        password: CharArray,
        network: String = ZokaNetworkConfig.Network
    ): List<ReceiveAddress> = withContext(Dispatchers.IO) {
        require(wallet.isNotBlank()) { "wallet is required" }
        val reply: QwAddresses = runJson(quanticArgs("addresses", network) + select(wallet), password)
        reply.addresses.map { ReceiveAddress(it.index, it.shortAddress, it.address) }
    }

    /**
     * Una dirección más, hasta ocho. El nodo la publica enseguida para que la
     * corta sirva; si está apagado, queda para [publishAddressAt].
     * Si la wallet ya había leído la cadena, la CLI devuelve `history_note`
     * explicando que solo se lee desde ahora.
     */
    suspend fun newReceiveAddress(
        wallet: String,
        password: CharArray,
        network: String = ZokaNetworkConfig.Network
    ): NewReceiveAddressResult = withContext(Dispatchers.IO) {
        require(wallet.isNotBlank()) { "wallet is required" }
        val reply: QwNewAddress = runJson(quanticArgs("new-address", network) + select(wallet), password)
        NewReceiveAddressResult(
            address = ReceiveAddress(reply.index, reply.shortAddress, reply.address),
            published = reply.published,
            historyNote = reply.historyNote?.trim()?.takeIf { it.isNotBlank() }
        )
    }

    /** Vuelve a publicar la dirección número `index` (0 es la principal). */
    suspend fun publishAddressAt(
        wallet: String,
        index: Int,
        password: CharArray,
        network: String = ZokaNetworkConfig.Network
    ): String = withContext(Dispatchers.IO) {
        require(wallet.isNotBlank()) { "wallet is required" }
        val reply: QwPublished = runJson(
            quanticArgs("publish-address", network) + select(wallet) + listOf("--index", index.toString()),
            password
        )
        reply.shortAddress
    }

    suspend fun balance(
        wallet: String,
        password: CharArray,
        network: String = ZokaNetworkConfig.Network
    ): WalletBalance = withContext(Dispatchers.IO) {
        require(wallet.isNotBlank()) { "wallet is required" }
        val reply: QwBalance = runJson(quanticArgs("balance", network) + select(wallet), password)
        reply.toWalletBalance(wallet)
    }

    /**
     * En Quantic la dirección completa es una sola (unos 1.760 caracteres en
     * la v2): no hay una segunda dirección híbrida que activar.
     */
    suspend fun hybridReceive(
        wallet: String,
        password: CharArray,
        network: String = ZokaNetworkConfig.Network
    ): WalletReceiveInfo = withContext(Dispatchers.IO) {
        password.fill('\u0000')
        require(wallet.isNotBlank()) { "wallet is required" }
        WalletReceiveInfo(wallet = wallet, address = wallet)
    }

    suspend fun history(
        wallet: String,
        password: CharArray,
        limit: Int = 12,
        network: String = ZokaNetworkConfig.Network
    ): WalletHistory = withContext(Dispatchers.IO) {
        require(wallet.isNotBlank()) { "wallet is required" }
        val reply: QwHistory = runJson(
            quanticArgs("history", network) + select(wallet) + listOf("--limit", limit.coerceIn(1, 100).toString()),
            password
        )
        WalletHistory(
            wallet = reply.name,
            count = reply.count,
            transactions = reply.transactions.map { tx ->
                WalletHistoryEntry(
                    txHash = tx.txid,
                    status = "confirmed",
                    timestamp = tx.timestamp ?: 0,
                    amountHidden = false,
                    feeHidden = false,
                    height = tx.height,
                    kind = tx.kind,
                    amountAtoms = tx.amountAtoms,
                    confirmations = tx.confirmations
                )
            }
        )
    }

    /**
     * La comisión de Quantic es fija por acción (0,0001 ZKA, mínimo 2): no hay
     * prioridad que elegir. Lo que cambia con el envío es cuántas notas gasta,
     * y eso lo sabe la wallet: por eso hace falta abrirla.
     */
    suspend fun estimateFee(
        wallet: String,
        password: CharArray,
        amount: String,
        network: String = ZokaNetworkConfig.Network
    ): FeeEstimate = withContext(Dispatchers.IO) {
        require(wallet.isNotBlank()) { "wallet is required" }
        require(amount.isNotBlank()) { "amount is required" }
        val reply: QwFee = runJson(
            quanticArgs("estimate-fee", network) + select(wallet) + listOf("--amount", amount.trim()),
            password
        )
        FeeEstimate(
            amount = amount.trim(),
            priority = "fixed",
            fee = "${formatZka(reply.feeAtoms ?: MIN_FEE_ATOMS)} ${ZokaNetworkConfig.Ticker}",
            maxSendableAtoms = reply.maxSendableAtoms,
            transactions = reply.transactions.coerceAtLeast(1),
            perTxLimitAtoms = reply.perTxLimitAtoms.takeIf { it > 0 } ?: reply.maxSendableAtoms,
            maxSendableAllAtoms = reply.maxSendableAllAtoms,
            note = reply.note,
            problem = reply.reason.takeIf { !reply.enough }
        )
    }

    suspend fun sendPrivate(
        from: String,
        to: String,
        amount: String,
        fee: String,
        password: CharArray,
        memo: String = "",
        network: String = ZokaNetworkConfig.Network,
        onProgress: ((SendProgress) -> Unit)? = null
    ): SendResult = withContext(Dispatchers.IO) {
        require(from.isNotBlank()) { "sender address is required" }
        require(to.isNotBlank()) { "recipient address is required" }
        require(amount.isNotBlank()) { "amount is required" }
        // `fee` se ignora: la comisión la fija el protocolo y la calcula la wallet.
        val args = quanticArgs("send", network) + select(from) +
            listOf("--to", to.trim(), "--amount", amount.trim()) +
            (memo.takeIf { it.isNotBlank() }?.let { listOf("--memo", it) } ?: emptyList())
        val reply: QwSend = runJson(args, password, onStderrLine = if (onProgress != null) { line ->
            parseSendProgress(line)?.let(onProgress)
        } else null)
        val allHashes = reply.txids.ifEmpty { listOf(reply.txid).filter { it.isNotBlank() } }
        SendResult(
            hash = allHashes.firstOrNull() ?: reply.txid,
            transactionHashes = allHashes,
            splitCount = reply.transactions.coerceAtLeast(allHashes.size).coerceAtLeast(1),
            from = from,
            to = to,
            queuedDb = null
        )
    }

    suspend fun createWallet(
        name: String,
        password: CharArray,
        seedWords: Int,
        network: String = ZokaNetworkConfig.Network
    ): WalletCreationResult = withContext(Dispatchers.IO) {
        require(name.isNotBlank()) { "wallet name is required" }
        val reply: QwCreated = runJson(quanticArgs("new", network) + listOf("--name", name), password)
        WalletCreationResult(name = reply.name, address = reply.address, recoveryPhrase = reply.recoveryPhrase, shortAddress = reply.shortAddress)
    }

    /** Siempre 24 palabras en Quantic, se pida lo que se pida. */
    suspend fun generateRecoveryPhrase(
        seedWords: Int,
        network: String = ZokaNetworkConfig.Network
    ): RecoveryPhraseResult = withContext(Dispatchers.IO) {
        val reply: QwPhrase = runJson(quanticArgs("generate-phrase", network), null)
        RecoveryPhraseResult(words = reply.words, phrase = reply.recoveryPhrase)
    }

    suspend fun importFromSeed(
        name: String,
        seed: CharArray,
        password: CharArray,
        network: String = ZokaNetworkConfig.Network,
        addresses: Int = 1
    ): WalletCreationResult = withContext(Dispatchers.IO) {
        try {
            require(name.isNotBlank()) { "wallet name is required" }
            require(seed.isNotEmpty()) { "seed is required" }
            require(addresses in 1..MAX_RECEIVE_ADDRESSES) {
                "addresses used must be between 1 and $MAX_RECEIVE_ADDRESSES"
            }
            val reply: QwCreated = runJson(
                quanticArgs("restore", network) + restoreOptionArgs(name, PHRASE_ENV, addresses),
                password,
                extraEnv = mapOf(PHRASE_ENV to String(seed))
            )
            WalletCreationResult(name = reply.name, address = reply.address, recoveryPhrase = null, shortAddress = reply.shortAddress)
        } finally {
            seed.fill('\u0000')
        }
    }

    /** Copia la wallet tal como está guardada (cifrada con su contraseña). */
    suspend fun exportEncryptedBackup(
        wallet: String,
        outPath: String,
        password: CharArray,
        network: String = ZokaNetworkConfig.Network
    ): WalletBackupResult = withContext(Dispatchers.IO) {
        require(wallet.isNotBlank()) { "wallet is required" }
        require(outPath.isNotBlank()) { "backup path is required" }
        val normalizedPath = Path.of(outPath).toAbsolutePath().normalize().toString()
        val authority = AuthoritySupport.directory(cli, network)
        if (authority == null) {
            val reply: QwBackup = runJson(quanticArgs("backup", network) + select(wallet) + listOf("--out", normalizedPath), password)
            return@withContext WalletBackupResult(name = reply.name, address = wallet, path = reply.backup.ifBlank { normalizedPath })
        }
        // One file to keep: authority recovery is independently encrypted with
        // the already-confirmed backup password. No authority seed reaches Kotlin.
        val staging = Files.createTempDirectory("zsilent-encrypted-backup-").toFile()
        try {
            val walletFile = File(staging, "wallet.json")
            val authorityFile = File(staging, "authority.json")
            val reply: QwBackup = runJson(quanticArgs("backup", network) + select(wallet) + listOf("--out", walletFile.path), password.copyOf())
            authorityCommand("authority-backup", authority, network, authorityFile, password)
            val walletJson = json.parseToJsonElement(walletFile.readText()).jsonObject
            val bundle = JsonObject(walletJson + (AUTHORITY_BACKUP_FIELD to json.parseToJsonElement(authorityFile.readText())))
            Files.writeString(Path.of(normalizedPath), bundle.toString(), StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE)
            WalletBackupResult(name = reply.name, address = wallet, path = normalizedPath)
        } finally {
            password.fill('\u0000')
            staging.listFiles()?.forEach { it.delete() }
            staging.delete()
        }
    }

    suspend fun restoreEncryptedBackup(
        inPath: String,
        password: CharArray,
        importName: String? = null,
        network: String = ZokaNetworkConfig.Network
    ): WalletImportResult = withContext(Dispatchers.IO) {
        require(inPath.isNotBlank()) { "backup path is required" }
        val normalizedPath = Path.of(inPath).toAbsolutePath().normalize().toString()
        val name = importName?.trim()?.takeIf { it.isNotBlank() } ?: "restored"
        require(File(normalizedPath).length() <= 16 * 1024) { "Wallet backup is too large" }
        val bundle = json.parseToJsonElement(File(normalizedPath).readText()).jsonObject
        val embedded = bundle[AUTHORITY_BACKUP_FIELD]
        val staging = if (embedded != null) Files.createTempFile("zsilent-encrypted-authority-", ".json").toFile() else null
        // The node keeps an imported backup byte for byte as the wallet file.
        // Hand it the wallet alone, so the authority's recovery never ends up
        // inside a wallet, nor in the plain backups made from it later.
        val walletOnly = if (embedded != null) Files.createTempFile("zsilent-encrypted-wallet-", ".json").toFile() else null
        try {
            val authority = AuthoritySupport.restoreDirectory(cli, network)
            if (embedded != null && staging != null && walletOnly != null) {
                staging.writeText(embedded.toString())
                walletOnly.writeText(JsonObject(bundle - AUTHORITY_BACKUP_FIELD).toString())
                authorityCommand("authority-restore", authority, network, staging, password, checkOnly = true)
            }
            val reply: QwCreated = runJson(
                quanticArgs("import-backup", network) + listOf("--name", name, "--file", walletOnly?.path ?: normalizedPath),
                password.copyOf()
            )
            if (staging != null) {
                try {
                    authorityCommand("authority-restore", authority, network, staging, password)
                } catch (error: Exception) {
                    throw IllegalStateException("Wallet restored, but checkpoint authority recovery failed. Keep this encrypted backup. ${error.message}")
                }
            }
            WalletImportResult(name = reply.name, address = reply.address, path = normalizedPath)
        } finally {
            password.fill('\u0000')
            staging?.delete()
            walletOnly?.delete()
        }
    }

    private fun authorityCommand(action: String, authority: File, network: String, file: File, password: CharArray, checkOnly: Boolean = false) {
        val args = listOf("quantic-pq-node", action, "--authority", authority.absolutePath, "--network", network,
            if (action == "authority-backup") "--out" else "--file", file.absolutePath) +
            if (checkOnly) listOf("--check-only", "yes") else emptyList()
        runCommand(args, null, mapOf("ZOKA_AUTHORITY_BACKUP_PASSWORD" to String(password)))
    }

    /**
     * Lo único secreto que hay que respaldar en Quantic es la frase: las claves
     * salen de ella. Los campos de Zenith (claves de escaneo y gasto) van vacíos.
     */
    suspend fun exportSecrets(
        wallet: String,
        password: CharArray,
        network: String = ZokaNetworkConfig.Network
    ): WalletSecretsResult = withContext(Dispatchers.IO) {
        require(wallet.isNotBlank()) { "wallet is required" }
        val reply: QwShownPhrase = runJson(quanticArgs("show-phrase", network) + select(wallet), password)
        WalletSecretsResult(
            walletName = reply.name,
            walletType = "zoka-quantic",
            address = wallet,
            userAddress = wallet,
            mnemonic = reply.recoveryPhrase
        )
    }

    /**
     * La clave de vista (`zqtestview2…`): ve cada pago y el saldo de la wallet,
     * en ZSilent o en zokascan.cc/wallet, y no puede gastar. Es lo que en
     * Zenith era la clave de escaneo; en Quantic no hay clave de gasto aparte:
     * gastar pide la frase.
     */
    suspend fun exportViewKey(
        wallet: String,
        password: CharArray,
        network: String = ZokaNetworkConfig.Network,
        scope: ViewKeyScope = ViewKeyScope.Incoming
    ): String = withContext(Dispatchers.IO) {
        require(wallet.isNotBlank()) { "wallet is required" }
        val reply: QwShownViewKey = runJson(quanticArgs("show-view-key", network) + select(wallet) + scope.exportFlags(), password)
        require(reply.viewKey.isNotBlank()) { "this node does not export view keys; update ZSilent" }
        scope.validateExport(reply.kind, reply.viewKey)
    }

    suspend fun changePassphrase(
        wallet: String,
        oldPassword: CharArray,
        newPassword: CharArray,
        network: String = ZokaNetworkConfig.Network
    ): WalletPassphraseChangeResult = withContext(Dispatchers.IO) {
        require(wallet.isNotBlank()) { "wallet is required" }
        try {
            val reply: QwChanged = runJson(
                quanticArgs("change-password", network) + select(wallet) + listOf("--new-password-env", NEW_PASSWORD_ENV),
                oldPassword,
                extraEnv = mapOf(NEW_PASSWORD_ENV to String(newPassword))
            )
            WalletPassphraseChangeResult(name = reply.name, address = wallet)
        } finally {
            newPassword.fill('\u0000')
        }
    }

    /**
     * Saca la wallet `name` de esta PC: su archivo cifrado y los que lo
     * acompañan. Las monedas siguen en la cadena; para volver a usarla hace
     * falta su frase. Espera a que termine cualquier comando de wallet en
     * curso. Devuelve cuántos archivos borró.
     */
    suspend fun removeWallet(name: String, network: String = ZokaNetworkConfig.Network): Int =
        withContext(Dispatchers.IO) {
            cli.withZokaCommandLock { removeWalletFiles(walletsFolder(cli.dataRoot, network), name) }
        }

    /**
     * De qué sale el Zoka ID del destinatario (docs/ZOKA-ID.md del nodo), sin
     * abrir ninguna wallet: en la testnet, la corta canónica de una dirección
     * completa, corta o de un exchange; en la mainnet, la dirección entera con
     * su código de cliente (`zoka_id_input` de `parse-address`), así un código
     * cambiado cambia el ID. Null si no es una dirección.
     */
    suspend fun zokaIdInputOf(text: String, network: String = ZokaNetworkConfig.Network): String? =
        withContext(Dispatchers.IO) {
            val trimmed = text.trim()
            if (trimmed.isEmpty()) return@withContext null
            runCatching {
                val reply: QwParsedAddress = runJson(quanticArgs("parse-address", network) + listOf("--address", trimmed), null)
                // Un nodo anterior a la mainnet no trae `zoka_id_input`: en la
                // testnet es la corta, la misma de siempre.
                (reply.zokaIdInput?.takeIf { it.isNotBlank() } ?: reply.shortAddress)
                    ?.takeIf { reply.valid && it.isNotBlank() }
            }.getOrNull()
        }

    private fun quanticArgs(action: String, network: String): List<String> = buildList {
        val chosen = network.ifBlank { ZokaNetworkConfig.Network }
        add("quantic-pq-wallet")
        add(action)
        add("--network")
        add(chosen)
        add("--dir")
        add(cli.networkDir(chosen).absolutePath)
        add("--api")
        add(ZokaNetworkConfig.LocalRpcUrl)
        add("--peer")
        add(cli.nodeDescriptor(chosen).absolutePath)
        add("--json")
    }

    /** La wallet por su dirección; si no parece una, por su nombre. */
    private fun select(wallet: String): List<String> {
        val trimmed = wallet.trim()
        return if (ZokaNetworkConfig.isAddress(trimmed)) listOf("--address", trimmed) else listOf("--name", trimmed)
    }

    private inline fun <reified T> runJson(
        args: List<String>,
        password: CharArray?,
        extraEnv: Map<String, String> = emptyMap(),
        noinline onStderrLine: ((String) -> Unit)? = null
    ): T {
        val output = runCommand(args, password, extraEnv, onStderrLine)
        // La respuesta es la última línea con JSON: el nodo no escribe nada más
        // en estos comandos, pero así un aviso suelto no rompe el desbloqueo.
        val line = output.lineSequence().map { it.trim() }.lastOrNull { it.startsWith("{") } ?: output.trim()
        return json.decodeFromString(line)
    }

    private fun runCommand(
        args: List<String>,
        password: CharArray?,
        extraEnv: Map<String, String>,
        onStderrLine: ((String) -> Unit)? = null
    ): String {
        val zoka = requireNotNull(cli.zoka) { "zoka binary not found" }
        val command = if (password != null) args + listOf("--password-env", PASSWORD_ENV) else args
        try {
            return cli.withZokaCommandLock {
                val builder = cli.processBuilder(zoka, command)
                    .redirectErrorStream(onStderrLine == null)
                    .apply {
                        if (password != null) environment()[PASSWORD_ENV] = String(password)
                        extraEnv.forEach { (key, value) -> environment()[key] = value }
                    }
                val process = builder.start()
                if (onStderrLine == null) {
                    process.readTextAndWait()
                } else {
                    process.readStreamsAndWait(onStderrLine)
                }
            }
        } finally {
            password?.fill('\u0000')
        }
    }

    private fun Process.readStreamsAndWait(onStderrLine: (String) -> Unit): String {
        val stderrLines = StringBuilder()
        val stderrThread = Thread {
            errorStream.bufferedReader().useLines { lines ->
                lines.forEach { line ->
                    if (!line.startsWith(PROGRESS_PREFIX)) {
                        synchronized(stderrLines) {
                            if (stderrLines.isNotEmpty()) stderrLines.append('\n')
                            stderrLines.append(line)
                        }
                    }
                    onStderrLine(line)
                }
            }
        }.apply {
            isDaemon = true
            start()
        }
        val stdout = inputStream.bufferedReader().readText()
        val exit = waitFor()
        stderrThread.join(2_000)
        if (exit != 0) {
            val combined = buildString {
                if (stdout.isNotBlank()) append(stdout.trim())
                val errText = synchronized(stderrLines) { stderrLines.toString().trim() }
                if (errText.isNotBlank()) {
                    if (isNotEmpty()) append('\n')
                    append(errText)
                }
            }
            error(commandFailureMessage(combined, exit))
        }
        return stdout
    }

    private fun Process.readTextAndWait(): String {
        val output = inputStream.bufferedReader().readText()
        val exit = waitFor()
        if (exit != 0) {
            error(commandFailureMessage(output, exit))
        }
        return output
    }

    private fun commandFailureMessage(output: String, exit: Int): String {
        val clean = output.trim()
        if (clean.isNotBlank()) return clean
        return if (exit == 1073741819 || exit == -1073741819) {
            "zoka command crashed while reading wallet data. ZSilent will keep wallet access local; restart the app and retry. Exit code $exit."
        } else {
            "zoka command failed with exit code $exit"
        }
    }

    private companion object {
        private const val AUTHORITY_BACKUP_FIELD = "zsilent_checkpoint_authority_backup"
        private const val PROGRESS_PREFIX = "ZOKA_PROGRESS "
        const val PASSWORD_ENV = "ZSILENT_WALLET_PASSWORD"
        const val NEW_PASSWORD_ENV = "ZSILENT_NEW_WALLET_PASSWORD"
        const val PHRASE_ENV = "ZSILENT_RECOVERY_PHRASE"
        /** 2 acciones a 0,0001 ZKA: lo mínimo que paga un envío. */
        const val MIN_FEE_ATOMS = 200L
    }
}

private const val ATOMS_PER_ZKA = 1_000_000L

/** "12", "12.5", "0.0002": como el nodo, sin ceros de más. */
internal fun formatZka(atoms: Long): String {
    val whole = atoms / ATOMS_PER_ZKA
    val fraction = atoms % ATOMS_PER_ZKA
    if (fraction == 0L) return whole.toString()
    return "$whole." + fraction.toString().padStart(6, '0').trimEnd('0')
}

@Serializable
private data class QwListEntry(
    val name: String = "",
    val address: String = "",
    @SerialName("short_address") val shortAddress: String = "",
    val unlocked: Boolean = false
)

@Serializable
private data class QwPublished(@SerialName("short_address") val shortAddress: String = "")

/** Una dirección de la wallet: `index` 0 es la principal. */
data class ReceiveAddress(val index: Int, val shortAddress: String, val address: String)

@Serializable
private data class QwAddressEntry(
    val index: Int = 0,
    val address: String = "",
    @SerialName("short_address") val shortAddress: String = ""
)

@Serializable
private data class QwAddresses(val name: String = "", val addresses: List<QwAddressEntry> = emptyList())

@Serializable
internal data class QwNewAddress(
    val name: String = "",
    val index: Int = 0,
    val address: String = "",
    @SerialName("short_address") val shortAddress: String = "",
    val published: Boolean = false,
    @SerialName("history_note") val historyNote: String? = null
)

/**
 * Builds the `restore` CLI option flags. Omits `--addresses` for the default 1
 * so restores with a single address stay compatible with older node binaries.
 */
internal fun restoreOptionArgs(name: String, phraseEnv: String, addresses: Int): List<String> {
    require(addresses in 1..MAX_RECEIVE_ADDRESSES) {
        "addresses used must be between 1 and $MAX_RECEIVE_ADDRESSES"
    }
    return buildList {
        add("--name")
        add(name)
        add("--phrase-env")
        add(phraseEnv)
        if (addresses > 1) {
            add("--addresses")
            add(addresses.toString())
        }
    }
}

@Serializable
private data class QwList(val network: String = "", val details: List<QwListEntry> = emptyList())

@Serializable
internal data class QwBalance(
    val name: String = "",
    val height: Long = 0,
    @SerialName("spendable_atoms") val spendableAtoms: Long = 0,
    @SerialName("immature_atoms") val immatureAtoms: Long = 0,
    @SerialName("max_sendable_atoms") val maxSendableAtoms: Long = 0,
    @SerialName("max_sendable_all_atoms") val maxSendableAllAtoms: Long = 0,
    @SerialName("max_sendable_all_txs") val maxSendableAllTxs: Int = 0,
    @SerialName("max_sendable_all_fee_atoms") val maxSendableAllFeeAtoms: Long = 0,
    @SerialName("spendable_notes") val spendableNotes: Int = 0,
    @SerialName("node_behind") val nodeBehind: Boolean = false,
    @SerialName("reserved_atoms") val reservedAtoms: Long = 0,
    @SerialName("pending_payment") val pendingPayment: Boolean = false
)

/**
 * El saldo que muestra la app. Las notas que reserva un envío sin minar siguen
 * siendo de la wallet (si el envío vence, vuelven a "spendable"), así que entran
 * en el total. Antes no entraban: como el envío elige primero la nota más
 * grande, el total perdía casi todo el saldo mientras el pago esperaba un bloque
 * (3/11/2026: 36.776 ZKA a la vista de 5.019.799 reales).
 */
internal fun QwBalance.toWalletBalance(selection: String): WalletBalance {
    val total = spendableAtoms + immatureAtoms + reservedAtoms
    return WalletBalance(
        wallet = name,
        address = selection.takeIf(ZokaNetworkConfig::isAddress).orEmpty(),
        balanceAtoms = spendableAtoms,
        balance = formatZka(spendableAtoms),
        lockedBalanceAtoms = immatureAtoms,
        lockedBalance = formatZka(immatureAtoms),
        totalBalanceAtoms = total,
        totalBalance = formatZka(total),
        maxSendableAtoms = maxSendableAtoms,
        maxSendableAllAtoms = maxSendableAllAtoms,
        maxSendableAllTxs = maxSendableAllTxs,
        maxSendableAllFeeAtoms = maxSendableAllFeeAtoms,
        spendableNotes = spendableNotes,
        reservedBalanceAtoms = reservedAtoms,
        pendingPayment = pendingPayment || reservedAtoms > 0
    )
}

@Serializable
private data class QwTx(
    val txid: String = "",
    val height: Long = 0,
    val kind: String = "",
    @SerialName("amount_atoms") val amountAtoms: Long = 0,
    val timestamp: Long? = null,
    val confirmations: Long = 0
)

@Serializable
private data class QwHistory(val name: String = "", val count: Int = 0, val transactions: List<QwTx> = emptyList())

@Serializable
private data class QwFee(
    val enough: Boolean = false,
    @SerialName("fee_atoms") val feeAtoms: Long? = null,
    @SerialName("max_sendable_atoms") val maxSendableAtoms: Long = 0,
    @SerialName("per_tx_limit_atoms") val perTxLimitAtoms: Long = 0,
    @SerialName("max_sendable_all_atoms") val maxSendableAllAtoms: Long = 0,
    val transactions: Int = 1,
    val note: String? = null,
    val reason: String? = null
)

@Serializable
private data class QwSend(
    val txid: String = "",
    val txids: List<String> = emptyList(),
    val transactions: Int = 1,
    @SerialName("fee_atoms") val feeAtoms: Long? = null
)

@Serializable
private data class QwProgress(val step: Int = 0, val total: Int = 0, val phase: String = "")

private val progressJson = Json { ignoreUnknownKeys = true }

internal fun parseSendProgress(line: String): SendProgress? {
    val prefix = "ZOKA_PROGRESS "
    if (!line.startsWith(prefix)) return null
    val raw = runCatching {
        progressJson.decodeFromString<QwProgress>(line.removePrefix(prefix).trim())
    }.getOrNull() ?: return null
    if (raw.total <= 0 || raw.step <= 0) return null
    return SendProgress(step = raw.step, total = raw.total, phase = raw.phase)
}

@Serializable
private data class QwCreated(
    val name: String = "",
    val address: String = "",
    @SerialName("short_address") val shortAddress: String = "",
    @SerialName("recovery_phrase") val recoveryPhrase: String? = null
)

@Serializable
private data class QwPhrase(val words: Int = QUANTIC_SEED_WORDS, @SerialName("recovery_phrase") val recoveryPhrase: String = "")

@Serializable
private data class QwShownPhrase(val name: String = "", @SerialName("recovery_phrase") val recoveryPhrase: String = "")

@Serializable
private data class QwParsedAddress(
    val valid: Boolean = false,
    val kind: String? = null,
    @SerialName("short_address") val shortAddress: String? = null,
    @SerialName("zoka_id_input") val zokaIdInput: String? = null,
)

@Serializable
private data class QwShownViewKey(val name: String = "", @SerialName("view_key") val viewKey: String = "", val kind: String = "")

@Serializable
private data class QwBackup(val name: String = "", val backup: String = "")

@Serializable
private data class QwChanged(val name: String = "", val changed: Boolean = false)

internal enum class WalletStateErrorKind {
    UnreadableState,
    LeftoverOtherWalletState,
    LeftoverFewerAddressesState
}

/**
 * Classifies the wallet-state (`.light`) safety errors added to
 * `zoka quantic-pq-wallet` in the 26/12/2026 bug bounty fixes.
 */
internal fun classifyWalletStateError(message: String?): WalletStateErrorKind? {
    val text = message?.trim().orEmpty()
    if (text.isEmpty()) return null
    val lower = text.lowercase()
    return when {
        "a wallet state of another wallet is left at" in lower ->
            WalletStateErrorKind.LeftoverOtherWalletState
        "read the chain for" in lower && "address(es), not" in lower ->
            WalletStateErrorKind.LeftoverFewerAddressesState
        "the wallet state" in lower &&
            ("cannot be used" in lower ||
                "does not open with this wallet's key" in lower ||
                "not a sealed wallet state" in lower) ->
            WalletStateErrorKind.UnreadableState
        else -> null
    }
}

/**
 * Turns raw `.light` CLI errors into clear, actionable guidance without ever
 * suggesting silent overwrite or deletion. Returns null for unrelated errors.
 */
internal fun formatWalletStateError(raw: String?, action: String = "open"): String? {
    val text = raw?.trim().orEmpty()
    val kind = classifyWalletStateError(text) ?: return null
    val path = extractWalletStatePath(text)
    val where = if (path != null) " ($path)" else ""
    val lower = text.lowercase()
    return when (kind) {
        WalletStateErrorKind.LeftoverOtherWalletState ->
            "A wallet state file (.light) from another wallet is already left here$where. " +
                "ZSilent will not overwrite or delete it. Choose a different wallet name, " +
                "or move that .light file away (or restore that other wallet's own file) before trying to $action again."
        WalletStateErrorKind.LeftoverFewerAddressesState ->
            "An existing wallet state file (.light) for this recovery phrase$where scanned fewer addresses than requested. " +
                "ZSilent will not overwrite or delete it. Wait until no payment of this wallet is waiting to be mined, " +
                "move that .light file away, and restore again so every address is read from the first block."
        WalletStateErrorKind.UnreadableState -> {
            val detail = when {
                "does not open with this wallet's key" in lower ->
                    "it does not open with this wallet's key (it may be damaged or belong to another wallet)"
                "another network" in lower ->
                    "it belongs to another network"
                "newer version" in lower ->
                    "a newer version of the wallet wrote it, or it is damaged"
                "not a sealed wallet state" in lower || "cut short" in lower ->
                    "it is truncated or not a valid sealed wallet state"
                else -> "it could not be read or decrypted"
            }
            "The wallet state file (.light)$where cannot be used because $detail. " +
                "It holds the notes of unmined payments, so ZSilent will not start over by itself. " +
                "Restore a backup of that .light file, or—only once no payment of this wallet is waiting to be mined—move it away so the wallet reads the chain again."
        }
    }
}

private fun extractWalletStatePath(message: String): String? {
    val patterns = listOf(
        Regex("""the wallet state (.+?) cannot be used""", RegexOption.IGNORE_CASE),
        Regex("""a wallet state of another wallet is left at (.+?):\s+move it away""", RegexOption.IGNORE_CASE),
        Regex("""a wallet state of another wallet is left at (.+?):\s""", RegexOption.IGNORE_CASE),
        Regex("""the wallet state left at (.+?) read the chain for""", RegexOption.IGNORE_CASE)
    )
    return patterns.firstNotNullOfOrNull { pattern ->
        pattern.find(message)?.groupValues?.getOrNull(1)?.trim()?.takeIf(String::isNotEmpty)
    }
}

/** Where `zoka quantic-pq-wallet --dir <red>` keeps the wallets of `network`. */
internal fun walletsFolder(dataRoot: File, network: String): File =
    File(File(dataRoot, ZokaNetworkConfig.dataDir(network)), "wallets")

/**
 * Every folder that holds wallet files of `network`: the Quantic one
 * (`.zoka/quantic-<red>-v3/wallets`) and the two of the v1 (`.zoka/<red>`),
 * which earlier versions used.
 */
internal fun localWalletFolders(dataRoot: File, network: String): List<File> {
    val legacy = File(File(dataRoot, ".zoka"), network.ifBlank { "mainnet" })
    return listOf(walletsFolder(dataRoot, network), File(legacy, "private_wallets"), File(legacy, "wallets"))
}

/**
 * Deletes wallet `name` from `folder`: `<name>.json`, the wallet itself, and
 * the files the node keeps beside it (`<name>.json.light`, its sealed state;
 * `<name>.json.stark-pending`; `<name>.json.stark-lock`). Nothing else in the
 * folder is touched. The name follows the node's rule, so it can never reach
 * outside the folder.
 */
internal fun removeWalletFiles(folder: File, name: String): Int {
    val valid = name.isNotEmpty() && name.length <= 64 && !name.startsWith(".") &&
        name.all { it in 'a'..'z' || it in 'A'..'Z' || it in '0'..'9' || it == '-' || it == '_' || it == '.' }
    require(valid) { "Not a wallet name: $name" }
    val root = folder.canonicalFile
    val wallet = File(root, "$name.json")
    require(wallet.isFile) { "There is no wallet named $name on this device." }
    val sidecars = root.listFiles { file -> file.isFile && file.name.startsWith("$name.json.") }.orEmpty()
    var deleted = 0
    // The wallet first: once it is gone, nothing can open the files beside it.
    (listOf(wallet) + sidecars).forEach { file ->
        check(file.canonicalFile.parentFile == root) { "Refusing to delete outside the wallets folder" }
        if (!file.delete() && file.exists()) error("Could not delete ${file.name}")
        deleted += 1
    }
    return deleted
}
