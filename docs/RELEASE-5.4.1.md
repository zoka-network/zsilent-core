# ZSilent 5.4.1: el nodo 5.4.1

Preparada el 15/12/2026 en `release-5.4.1`, sobre `main` (la 5.4.0
publicada, `52ada4d`). Lleva el nodo y `zokahd` 5.4.1 y conserva Tor
0.4.9.14. No cambia billeteras ni la cadena. Se publica con el OK del usuario
del 15/12 («arma la 5.4.1 con esta rama y publicala»).

Lo que trae:

- **El nodo 5.4.1.** La nota completa está en
  `ZOKA/docs/RELEASE-NODO-5.4.1.md`. Para quien usa ZSilent:
  - el nodo guarda los bloques en binario, con la cabecera aparte: la base
    ocupa cerca de la mitad (1,78 → 0,96 GB en la medición);
  - la primera vez que arranca convierte solo, en segundo plano, los bloques
    que dejó la 5.4.0 o una anterior, mientras sigue sincronizando;
  - los pagos que esperan en el mempool se guardan en disco y siguen ahí
    después de un reinicio.
- **Sin cambios de la app** más allá de la versión.
- **Para volver a ZSilent 5.4.0** hay que pasar antes la base del nodo a JSON
  con el nodo parado (`zoka quantic-pq-node blocks-format --db DIR --to
  json`): el nodo 5.4.0 no lee los bloques binarios.

## Verificación (15/12)

- La batería de Gradle pasó: 114 pruebas, sin fallas, todas corridas de nuevo
  (`test --rerun`). Las de punta a punta usaron el nodo 5.4.1:
  - `V2NodeWalletE2ETest`, 2 pruebas (8,7 s en total);
  - `TorModeE2ETest`, en 43 s: el nodo llega a la testnet solo por Tor, a
    través de la semilla .onion del manifiesto.
  - `QuanticWalletServiceE2ETest` no corrió, igual que con la 5.4.0: el
    guion que la arma (`interop/zsilent-wallet.sh`) ya no está en el repo del
    nodo.
- `prepare-release.ps1 -Package -NodeRepoRoot C:\tmp\zoka-wt\integracion
  -TorBundleDir C:\Users\mderramus\ZOKA\third_party\tor\windows-x86_64`
  armó el MSI.
- El MSI, extraído con instalación administrativa en una carpeta temporal
  (sin instalarlo en la PC), trae estos binarios:
  - `zoka.exe` `514e5079…10d1` y `zokahd.exe` `a61e6c69…d78f`, los del nodo
    5.4.1;
  - `tor.exe` `8c38513b…0c54`, igual al del paquete de Tor verificado.
- `ZSilent-Core-5.4.1.msi`, SHA-256
  `050b6e4032faefe6fa650653dcd47cbbf79e25f07b869261bd1d18279fab6561`.
- El MSI, el manifiesto, `SHA256SUMS.txt` y su firma (clave `61c2afa5…`,
  verificada) están en `build/release/5.4.1/publish/`.
