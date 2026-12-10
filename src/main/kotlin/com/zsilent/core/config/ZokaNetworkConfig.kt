package com.zsilent.core.config

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.File

@Serializable
data class ZokaNetworkSettings(
    val network: String = "",
    val chainId: String = "",
    val status: String = "",
    val localRpcUrl: String = "",
    val remoteRpcUrl: String = "",
    val cliRemoteRpcUrl: String = "",
    val bootstrapMultiaddr: String = "",
    val manifestPath: String = "",
    val minimumClientVersion: String = ""
)

@Serializable
private data class NetworkManifest(
    @SerialName("chain_id")
    val chainId: String = "",
    val status: String = "",
    @SerialName("seed_nodes")
    val seedNodes: List<SeedNode> = emptyList(),
    @SerialName("public_rpc")
    val publicRpc: List<RpcEndpoint> = emptyList(),
    val desktop: DesktopConfig = DesktopConfig(),
    @SerialName("minimum_client_version")
    val minimumClientVersion: String = ""
)

@Serializable
private data class SeedNode(
    val multiaddr: String = "",
    val status: String = ""
)

@Serializable
private data class RpcEndpoint(
    val url: String = "",
    val status: String = ""
)

@Serializable
private data class DesktopConfig(
    @SerialName("local_rpc_url")
    val localRpcUrl: String = ""
)

object ZokaNetworkConfig {
    // Sin respaldo a un servidor que ya no existe.
    //
    // Esto apuntaba a `rpc.zoka.network:3000`, pensado para que el host
    // pudiera rotar sin recompilar. Pero la red paso a ser serverless el
    // 2026-07-09 y ese nombre ya ni siquiera resuelve en DNS: cada ZSilent
    // instalado lo intenta en cada ciclo de consulta y falla, para siempre.
    //
    // El manifiesto es coherente con eso -- `public_rpc` viene vacio --, asi
    // que la cadena de respaldo tenia que terminar en "no hay", no en un host
    // muerto. Vacio esta contemplado en los dos usos: `ZokaCli` ya consulta
    // `isNotBlank()` antes de pasarlo, y la llamada del tablero vive dentro de
    // un `runCatching`. Un despliegue que quiera volver a tener RPC publico lo
    // pone en el manifiesto o en `ZSILENT_REMOTE_RPC_URL`.
    private const val DEFAULT_REMOTE_RPC_URL = ""

    // Desde la 3.0 ZSilent es solo de Zoka Quantic (decisión del 21/10/2026), y
    // desde la 4.0 de la red STARK v2: la testnet v2 reemplaza a la v1
    // (decisión del 28/10/2026). El protocolo v3 (revisión del 10/11/2026)
    // es una cadena nueva con los mismos programas: `zoka-quantic-testnet-v3`,
    // en su propia carpeta; las wallets y el setup de la v2 pasan solos
    // (`NetworkMigration`). `Network` es la palabra que se le pasa al nodo
    // (`quantic-pq-node serve --network`) y a `quantic-pq-wallet`.
    const val ZENITH_CHAIN_ID = "zoka-mainnet-zenith-v1"
    const val QUANTIC_TESTNET_CHAIN_ID = "zoka-quantic-testnet-v3"
    /**
     * Zoka Quantic Mainnet (`Profile::MAINNET` del nodo): sin número, porque no
     * se reinicia. Una app por red (D3 de docs/HOJA-MAINNET.md del nodo): la
     * build de la mainnet se arma con `-Pzsilent.network=mainnet`, que le pone
     * `-Dzsilent.network=mainnet` y su manifiesto; sin eso, es la de la testnet.
     */
    const val QUANTIC_MAINNET_CHAIN_ID = "zoka-quantic-mainnet"
    const val QUANTIC_REGTEST_CHAIN_ID = "zoka-quantic-regtest-v3"
    private const val DEFAULT_CHAIN_ID = QUANTIC_TESTNET_CHAIN_ID
    private const val DEFAULT_NETWORK = "testnet"
    /** La API local del nodo v2 (`--api`), solo en loopback. */
    const val DEFAULT_LOCAL_API = "http://127.0.0.1:9140"
    /**
     * La de la mainnet: el 9240, la que el nodo usa por omisión para ella, así
     * ZSilent y ZSilent Testnet pueden andar a la vez en la misma PC.
     */
    const val MAINNET_LOCAL_API = "http://127.0.0.1:9240"

    /** La API local por omisión de `network`. */
    fun defaultLocalApi(network: String): String =
        if (network == "mainnet") MAINNET_LOCAL_API else DEFAULT_LOCAL_API

    /** App version, injected at build time via -Dzsilent.version (see build.gradle.kts). */
    val AppVersion: String = System.getProperty("zsilent.version")?.takeIf { it.isNotBlank() } ?: "dev"

    private val codec = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    private var current: ZokaNetworkSettings = ZokaNetworkSettings()

    val Network: String
        get() = current.network
    /**
     * La red de esta build, antes de leer el manifiesto: `mainnet` si se armó
     * con `-Pzsilent.network=mainnet` (o se pide con `ZSILENT_NETWORK`), si no
     * la testnet. La usan el candado de instancia y la migración de la v2.
     */
    fun buildNetwork(): String = envOrProperty("ZSILENT_NETWORK", "zsilent.network") ?: DEFAULT_NETWORK

    /**
     * El nombre de la app (decidido el 10/12): «ZSilent» es la de la mainnet y
     * la de la testnet es «ZSilent Testnet» (antes «ZSilent Core»).
     */
    val AppName: String
        get() = if (buildNetwork() == "mainnet") "ZSilent" else "ZSilent Testnet"
    /** True when the configured chain has no monetary value (Zenith included). */
    val IsTestnet: Boolean
        get() = isTestnet(current.chainId, current.network)
    /** Network name for people: titles, dialogs and onboarding. */
    val DisplayName: String
        get() = displayName(current.chainId, current.network)
    /** Lowercase compact form for status pills ("quantic testnet"). */
    val ShortName: String
        get() = shortName(current.chainId, current.network)
    /** La API local configurada: el 9140, salvo que el manifiesto o el entorno digan otra. */
    val ConfiguredLocalRpcUrl: String
        get() = current.localRpcUrl.ifBlank { defaultLocalApi(current.network) }

    /**
     * Donde escucha de verdad el nodo de ZSilent.
     *
     * Es la configurada, salvo que estuviera ocupada por otro programa al
     * lanzar el nodo (`LocalApiPort`): entonces es la que eligió
     * `NodeController`, y la usan la pantalla, las wallets y el minero.
     */
    val LocalRpcUrl: String
        get() = movedLocalRpcUrl ?: ConfiguredLocalRpcUrl

    @Volatile
    private var movedLocalRpcUrl: String? = null

    /** La API en la que se lanzó el nodo; la configurada (o `null`) deja de mudarla. */
    fun useLocalRpcUrl(url: String?) {
        movedLocalRpcUrl = url?.trim()?.trimEnd('/')?.takeIf { it.isNotBlank() && it != ConfiguredLocalRpcUrl.trimEnd('/') }
    }
    val RemoteRpcUrl: String
        get() = current.remoteRpcUrl
    val CliRemoteRpcUrl: String
        get() = current.cliRemoteRpcUrl.ifBlank { current.remoteRpcUrl }
    val BootstrapMultiaddr: String
        get() = current.bootstrapMultiaddr
    val ChainId: String
        get() = current.chainId
    val Status: String
        get() = current.status
    val ManifestPath: String
        get() = current.manifestPath
    val MinimumClientVersion: String
        get() = current.minimumClientVersion

    /** Returns true if the running app version is below the network-required minimum. */
    fun isClientOutdated(): Boolean {
        val minimum = MinimumClientVersion.takeIf { it.isNotBlank() } ?: return false
        if (AppVersion == "dev") return false
        return compareVersions(AppVersion, minimum) < 0
    }

    private fun compareVersions(a: String, b: String): Int {
        val partsA = a.split(".").mapNotNull { it.toIntOrNull() }
        val partsB = b.split(".").mapNotNull { it.toIntOrNull() }
        val len = maxOf(partsA.size, partsB.size)
        for (i in 0 until len) {
            val diff = (partsA.getOrElse(i) { 0 }) - (partsB.getOrElse(i) { 0 })
            if (diff != 0) return diff
        }
        return 0
    }

    fun configure(settings: ZokaNetworkSettings) {
        current = settings
    }

    fun load(projectRoot: File, resourcesRoot: File? = null): ZokaNetworkSettings {
        val manifestFile = resolveManifestFile(projectRoot, resourcesRoot)
        val manifest = manifestFile
            ?.takeIf { it.exists() && it.isFile }
            ?.let { runCatching { codec.decodeFromString<NetworkManifest>(it.readText()) }.getOrNull() }

        val activeRpc = manifest?.publicRpc
            ?.firstOrNull { it.status.equals("active", ignoreCase = true) && it.url.isNotBlank() }
            ?.url
            .orEmpty()
        val activeSeed = manifest?.seedNodes
            ?.firstOrNull { it.status.equals("active", ignoreCase = true) && it.multiaddr.isNotBlank() }
            ?.multiaddr
            .orEmpty()
        val chainId = envOrProperty("ZSILENT_CHAIN_ID", "zsilent.chainId")
            ?: manifest?.chainId?.takeIf { it.isNotBlank() }
            ?: DEFAULT_CHAIN_ID
        val network = envOrProperty("ZSILENT_NETWORK", "zsilent.network")
            ?: networkForChain(chainId)
        val remoteRpc = envOrProperty("ZSILENT_REMOTE_RPC_URL", "zsilent.remoteRpcUrl")
            ?: activeRpc.takeIf { it.isNotBlank() }
            ?: DEFAULT_REMOTE_RPC_URL
        val cliRpc = envOrProperty("ZSILENT_CLI_RPC_URL", "zsilent.cliRpcUrl")
            ?: remoteRpc
        // El manifiesto de la v2 no trae `desktop.localRpcUrl`: sin la caída a
        // la API por omisión, el cliente del nodo local quedaba sin URL y la
        // app nunca leía /status (4.0.0 y 4.0.1), aunque el nodo andaba.
        val localRpc = envOrProperty("ZSILENT_LOCAL_RPC_URL", "zsilent.localRpcUrl")
            ?: manifest?.desktop?.localRpcUrl?.takeIf { it.isNotBlank() }
            ?: defaultLocalApi(network)

        return ZokaNetworkSettings(
            network = network,
            chainId = chainId,
            status = manifest?.status.orEmpty(),
            localRpcUrl = localRpc.trimEnd('/'),
            remoteRpcUrl = remoteRpc.trimEnd('/'),
            cliRemoteRpcUrl = cliRpc.trimEnd('/'),
            bootstrapMultiaddr = envOrProperty("ZSILENT_BOOTSTRAP_MULTIADDR", "zsilent.bootstrapMultiaddr")
                ?: activeSeed,
            manifestPath = manifestFile?.absolutePath.orEmpty(),
            minimumClientVersion = manifest?.minimumClientVersion.orEmpty()
        ).also(::configure)
    }

    /** La palabra de `--network` para una cadena de Quantic. */
    fun networkForChain(chainId: String): String = when (chainId.ifBlank { DEFAULT_CHAIN_ID }) {
        QUANTIC_MAINNET_CHAIN_ID -> "mainnet"
        QUANTIC_REGTEST_CHAIN_ID -> "regtest"
        else -> DEFAULT_NETWORK
    }

    /**
     * La carpeta de la red, relativa al hogar de Zoka: el nodo (`node/`), las
     * wallets (`wallets/`) y la copia de la cadena que leen (`wallet-mirror/`).
     * No es la de la v1 (`.zoka/quantic-testnet`): las dos conviven.
     */
    fun dataDir(network: String = current.network): String =
        if (network == "mainnet") ".zoka/quantic-mainnet" else ".zoka/quantic-${network.ifBlank { DEFAULT_NETWORK }}-v3"

    /**
     * El puerto P2P de la v1, que solo usan el servicio onion y los pares
     * manuales. El nodo v2 va por iroh y no abre ningún puerto fijo.
     */
    val P2pPort: Int
        get() = p2pPort(current.network)

    fun p2pPort(network: String): Int = when (network.ifBlank { DEFAULT_NETWORK }) {
        "mainnet", "quantic-mainnet" -> 28380
        "regtest", "quantic-regtest" -> 28280
        else -> 28180
    }

    /**
     * El puerto del Stratum del nodo: el 3333 en la testnet y el 3334 en la
     * mainnet, para que las dos apps puedan minar a la vez en la misma PC. Un
     * minero que entra con una dirección de la otra red recibe un error del
     * nodo, no mina para nadie.
     */
    val StratumPort: Int
        get() = stratumPort(current.network)

    fun stratumPort(network: String): Int = if (network == "mainnet") 3334 else 3333

    /** Dónde escucha el Stratum: solo esta PC, o también la red local. */
    fun stratumBind(allowLan: Boolean): String =
        if (allowLan) "0.0.0.0:$StratumPort" else "127.0.0.1:$StratumPort"

    /**
     * Cómo se llama la moneda: ZOKA en la mainnet y ZKA en la testnet (el
     * `ticker` del API del nodo). Los montos son los mismos; cambia lo que se lee.
     */
    val Ticker: String
        get() = ticker(current.network)

    fun ticker(network: String): String = if (network == "mainnet") "ZOKA" else "ZKA"

    /**
     * Cómo llama la app a las direcciones. En la mainnet hay una sola, `ZQ…` de
     * 63 caracteres (la de un exchange lleva el código de cliente adentro), y
     * la larga es la «full payment key», que se muestra solo si se pide. La
     * testnet sigue con sus cortas y completas.
     */
    val ShortAddressName: String
        get() = if (current.network == "mainnet") "address" else "short address"
    val FullAddressName: String
        get() = if (current.network == "mainnet") "full payment key" else "full address"

    /** Cómo empiezan las direcciones de la red configurada (`zqtest2…`). */
    val AddressPrefix: String
        get() = addressPrefix(current.network)

    fun addressPrefix(network: String): String = when (network.ifBlank { DEFAULT_NETWORK }) {
        "mainnet" -> "ZQ"
        "regtest" -> "zqregtest2"
        else -> "zqtest2"
    }

    /**
     * Cómo empieza una dirección completa: `ZQKEY` en la mainnet, para que
     * nadie la confunda con la pública; en la testnet, igual que la corta.
     */
    fun fullPrefix(network: String): String =
        if (network == "mainnet") "ZQKEY" else addressPrefix(network)

    /** Lo que mide siempre una dirección pública de la mainnet, con o sin código. */
    const val PublicAddressChars = 63

    /**
     * Si `text` parece una dirección completa de esta red. Es el filtro rápido
     * de la interfaz; la que decide es la del nodo, que comprueba el checksum.
     */
    fun isAddress(text: String): Boolean {
        val trimmed = text.trim()
        val prefix = fullPrefix(current.network)
        return trimmed.length > prefix.length + 64 && trimmed.startsWith(prefix)
    }

    /**
     * Si `text` parece una dirección pública de la mainnet (`ZQ…`, 63
     * caracteres). La de una billetera y la de un exchange son iguales a la
     * vista: el código de cliente va adentro y solo el nodo los distingue.
     */
    private fun isMainnetPublic(text: String): Boolean {
        val trimmed = text.trim()
        return current.network == "mainnet" && trimmed.length == PublicAddressChars &&
            trimmed.startsWith("ZQ") && trimmed.drop(2).all { it in BASE58 }
    }

    /**
     * Si `text` parece una dirección corta de esta red: el resumen de una
     * completa, unos 57 caracteres en la testnet (docs/QUANTIC-DIRECCIONES-CORTAS.md
     * del nodo). No sirve para elegir una wallet: para eso va la completa.
     */
    fun isShortAddress(text: String): Boolean {
        if (current.network == "mainnet") return isMainnetPublic(text)
        val trimmed = text.trim()
        val body = trimmed.removePrefix(AddressPrefix)
        return trimmed.startsWith(AddressPrefix) && body.length in 49..51 && body.all { it in BASE58 }
    }

    /** Cómo empiezan las direcciones integradas (de depósito de un exchange). */
    fun integratedPrefix(network: String): String = when (network.ifBlank { DEFAULT_NETWORK }) {
        "mainnet" -> "ZQ"
        "regtest" -> "zqregtesti2"
        else -> "zqtesti2"
    }

    /**
     * Si `text` parece una dirección integrada de esta red: la corta de un
     * exchange más el código de un cliente (unos 70 caracteres). El nodo la
     * resuelve como una corta y pone el código en el memo del pago. En la
     * mainnet no se distingue a la vista de la de una billetera: toda `ZQ…`
     * puede llevar código, y el memo deja lugar para él por las dudas.
     */
    fun isIntegratedAddress(text: String): Boolean {
        if (current.network == "mainnet") return isMainnetPublic(text)
        val trimmed = text.trim()
        val prefix = integratedPrefix(current.network)
        val body = trimmed.removePrefix(prefix)
        return trimmed.startsWith(prefix) && body.length in 58..64 && body.all { it in BASE58 }
    }

    /**
     * Lo que ocupa en el memo el código de una dirección integrada
     * (`zoka-tag:` + hasta 20 dígitos + el salto de línea): el resto queda
     * para el memo de quien paga.
     */
    const val IntegratedMemoOverhead = 30

    /** A quién se le puede mandar: una completa, una corta o una integrada, que resuelve el nodo. */
    fun isRecipient(text: String): Boolean = isAddress(text) || isShortAddress(text) || isIntegratedAddress(text)

    private const val BASE58 = "123456789ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz"

    // Sin configurar todavía (chain id vacío) se asume la cadena por defecto,
    // la testnet: mostrar "Mainnet" un instante sería justo el error que el
    // título tiene que evitar.
    fun isTestnet(chainId: String, network: String): Boolean {
        return chainId.ifBlank { DEFAULT_CHAIN_ID } != QUANTIC_MAINNET_CHAIN_ID
    }

    fun displayName(chainId: String, network: String): String {
        val chain = chainId.ifBlank { DEFAULT_CHAIN_ID }
        return when {
            chain == QUANTIC_MAINNET_CHAIN_ID -> "Zoka Quantic · Mainnet"
            chain == QUANTIC_REGTEST_CHAIN_ID -> "Zoka Quantic · Regtest"
            else -> "Zoka Quantic · Testnet"
        }
    }

    fun shortName(chainId: String, network: String): String {
        val chain = chainId.ifBlank { DEFAULT_CHAIN_ID }
        return when {
            chain == QUANTIC_MAINNET_CHAIN_ID -> "quantic mainnet"
            chain == QUANTIC_REGTEST_CHAIN_ID -> "quantic regtest"
            else -> "quantic testnet"
        }
    }

    fun displayUrl(url: String): String {
        return url
            .removePrefix("https://")
            .removePrefix("http://")
            .trimEnd('/')
            .ifBlank { "not configured" }
    }

    private fun resolveManifestFile(projectRoot: File, resourcesRoot: File?): File? {
        val configured = envOrProperty("ZSILENT_NETWORK_MANIFEST", "zsilent.networkManifest")
        if (!configured.isNullOrBlank()) {
            return File(configured).let { if (it.isAbsolute) it else File(projectRoot, configured) }
        }
        val network = envOrProperty("ZSILENT_NETWORK", "zsilent.network") ?: DEFAULT_NETWORK
        // El manifiesto de la red v3 (`quantic-testnet-v3-network.v1.json` en el
        // repo del nodo). `testnet-network.v1.json` es el de la testnet de
        // Zenith: con su API en el puerto 3000, no se tiene que encontrar. El
        // de la mainnet es `quantic-pq-mainnet-network.v1.json`.
        val name = if (network == "mainnet") "quantic-pq-mainnet-network.v1.json" else "quantic-$network-v3-network.v1.json"
        return listOfNotNull(
            resourcesRoot?.let { File(it, "docs/$name") },
            resourcesRoot?.let { File(it, "config/$name") },
            resourcesRoot?.let { File(it, name) },
            File(projectRoot, "docs/$name"),
            File(projectRoot, "config/$name"),
            File(projectRoot, name)
        ).firstOrNull { it.exists() }
    }

    private fun envOrProperty(envName: String, propertyName: String): String? {
        return System.getenv(envName)?.takeIf { it.isNotBlank() }
            ?: System.getProperty(propertyName)?.takeIf { it.isNotBlank() }
    }
}
