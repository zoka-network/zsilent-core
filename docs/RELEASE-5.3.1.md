# ZSilent 5.3.1: el nodo 5.3.1 y «Clear all data»

Preparada el 14/12/2026 en `release-5.3.1`, sobre `main` (la 5.3.0
publicada, `fef185e`). Lleva el nodo y `zokahd` 5.3.1 y conserva Tor
0.4.9.14. No cambia billeteras, datos ni la cadena. Publicada con el OK del
usuario («si dale con todo eso», 14/12).

Lo que trae:

- **El nodo 5.3.1**, con los arreglos de la prueba de carga del 13/12: cola
  en la API en vez de rechazar, reintentos seguros de los pagos, reenvío
  inmediato a los pares y la primera lectura de una billetera nueva en ~6 s
  (antes ~44 s). La nota completa está en `ZOKA/docs/RELEASE-NODO-5.3.1.md`.
- **«Clear all data» llega a las billeteras de Quantic.** Antes vaciaba solo
  las carpetas de la v1 (`.zoka/<red>`) y dejaba las de Quantic en
  `.zoka/quantic-<red>-v3/wallets`, aunque el registro decía que las había
  borrado. Ahora vacía las dos.
  - Sale de la rama `sacar-billetera` (`b647716`), **sin** el botón
    «Remove» de una billetera, que queda para la app de la mainnet.
  - Prueba nueva: `ClearAllDataTest`.

## Verificación (14/12)

- La batería de Gradle pasó: 114 pruebas, sin omitidas, incluidas las 2 de
  `V2NodeWalletE2ETest`, `QuanticWalletServiceE2ETest` y `TorModeE2ETest`,
  con `ZSILENT_V2_E2E_ZOKA` apuntando al nodo 5.3.1.
- `prepare-release.ps1 -Package -NodeRepoRoot C:\Users\mderramus\ZOKA` armó
  el MSI.
- El MSI, extraído con instalación administrativa en una carpeta temporal
  (sin instalarlo en la PC), trae estos binarios:
  - `zoka.exe` `33a4051b…8066` y `zokahd.exe` `f2e667e9…ccd6`, los del nodo
    5.3.1;
  - `tor.exe` `8c38513b…0c54`, igual al del paquete de Tor verificado.
- `ZSilent-Core-5.3.1.msi`, SHA-256
  `c21f673d0c996ad3015c74e6b2a49ef4dddda88fc989d8e5dba9d812b129cd7f`. El MSI,
  el manifiesto, `SHA256SUMS.txt` y su firma están en
  `build/release/5.3.1/publish/`.

La instalación en la PC no está pedida: la PC sigue con ZSilent 5.3.0, que
sigue a la red en el bloque 25.000.
