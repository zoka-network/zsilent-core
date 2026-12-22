# ZSilent 5.5.0: el nodo 5.5.0

Preparada entre el 19 y el 22/12/2026 en `release-5.5.0`, sobre `main` (la
5.4.1 publicada, `72d47c5`). Lleva el nodo y `zokahd` 5.5.0 y conserva Tor
0.4.9.14. No cambia billeteras ni la cadena. Se publica con el OK del usuario
del 18/12 («Publicarla completa»).

Lo que trae:

- **El nodo 5.5.0.** La nota completa está en
  `ZOKA/docs/RELEASE-NODO-5.5.0.md`. Para quien usa ZSilent:
  - sin cambio de consenso: sigue la misma cadena que la 5.4.x;
  - el nodo trae el modo pool (`serve --pool`), que ZSilent no usa: la
    minería de la app sigue igual, y XMRig puede apuntar al pool oficial
    `stratum.testnet.pool.zoka.network:3333` por su cuenta;
  - los checkpoints de la mainnet quedan atados a su génesis; los de la
    testnet se firman igual que antes, así que el nodo de la app sigue
    firmando como autoridad donde ya lo hacía.
- **Sin cambios de la app** más allá de la versión.
- **No lleva** la prueba de los vectores de la mainnet de la rama
  `fase3-direcciones`: esa rama sale de `mainnet-apps` (la app de la
  mainnet) y traería la línea entera. Se suma con la app de la mainnet.
- **Para volver a ZSilent 5.4.1** alcanza con instalarla encima: la base del
  nodo no cambió de formato.

## Verificación (22/12)

- La batería de Gradle pasó: 114 pruebas, sin fallas, todas corridas de nuevo
  (`test --rerun`). Las de punta a punta usaron el nodo 5.5.0:
  - `V2NodeWalletE2ETest`, 2 pruebas (5,1 s en total);
  - `TorModeE2ETest`, en 83 s: el nodo llega a la testnet solo por Tor, a
    través de la semilla .onion del manifiesto.
  - `QuanticWalletServiceE2ETest` no corrió, igual que con la 5.4.x: el
    guion que la arma (`interop/zsilent-wallet.sh`) ya no está en el repo del
    nodo.
- `prepare-release.ps1 -Package -NodeRepoRoot C:\tmp\zoka-wt\nodo-5.5.0
  -TorBundleDir C:\Users\mderramus\ZOKA\third_party\tor\windows-x86_64`
  armó el MSI.
- El MSI, extraído con instalación administrativa en una carpeta temporal
  (sin instalarlo en la PC), trae estos binarios:
  - `zoka.exe` `2020877b…4aab` y `zokahd.exe` `878f3ea1…9adb`, los del nodo
    5.5.0;
  - `tor.exe` `8c38513b…0c54`, igual al del paquete de Tor verificado.
- `ZSilent-Core-5.5.0.msi`, SHA-256
  `533e42eabe95f1f062814c1dd53d65821bb1556a135c617473db5f045bad9a44`.
- El MSI, el manifiesto, `SHA256SUMS.txt` y su firma (clave `61c2afa5…`,
  verificada) están en `build/release/5.5.0/publish/`.
