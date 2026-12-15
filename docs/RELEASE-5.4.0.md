# ZSilent 5.4.0: el nodo 5.4.0

Preparada el 15/12/2026 en `release-5.4.0`, sobre `main` (la 5.3.1
publicada, `2586744`). Lleva el nodo y `zokahd` 5.4.0 y conserva Tor
0.4.9.14. No cambia billeteras, datos ni la cadena. Se publica bajo la
autorización general del usuario del 14/12.

Lo que trae:

- **El nodo 5.4.0.** La nota completa está en
  `ZOKA/docs/RELEASE-NODO-5.4.0.md`. Para quien usa ZSilent:
  - los pagos llegan antes a los otros nodos: antes de subir cada pago, el
    nodo vuelve a leer la lista del par y no repite lo que el par ya tiene;
  - el nodo trae el código de la mainnet, que sigue cerrada hasta su
    lanzamiento y va a tener su propia app.
- **Sin cambios de la app** más allá de la versión.

## Verificación (15/12)

- La batería de Gradle pasó: 114 pruebas, sin fallas, todas corridas de nuevo
  (`test --rerun`). Las de punta a punta usaron el nodo 5.4.0:
  - `V2NodeWalletE2ETest`, 2 pruebas (4,4 s y 2,0 s);
  - `TorModeE2ETest`, en 57 s: el nodo llega a la testnet solo por Tor, a
    través de la semilla .onion del manifiesto.
  - `QuanticWalletServiceE2ETest` no corrió: el guion que la arma
    (`interop/zsilent-wallet.sh`) ya no está en el repo del nodo. Con la
    5.3.1 tampoco había corrido.
- `prepare-release.ps1 -Package -NodeRepoRoot C:\tmp\zoka-wt\integracion
  -TorBundleDir C:\Users\mderramus\ZOKA\third_party\tor\windows-x86_64`
  armó el MSI.
- El MSI, extraído con instalación administrativa en una carpeta temporal
  (sin instalarlo en la PC), trae estos binarios:
  - `zoka.exe` `62ade515…924d` y `zokahd.exe` `66c55340…6a42`, los del nodo
    5.4.0;
  - `tor.exe` `8c38513b…0c54`, igual al del paquete de Tor verificado.
- `ZSilent-Core-5.4.0.msi`, SHA-256
  `4f50985cf00abccc673ec59f923e35ba92a21905563a1f43699c54ad32bcf7bc`.
- El MSI, el manifiesto, `SHA256SUMS.txt` y su firma (clave `61c2afa5…`,
  verificada) están en `build/release/5.4.0/publish/`.
