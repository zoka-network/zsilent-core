# ZSilent 5.5.1: el nodo 5.5.1 y dos arreglos de la billetera

Preparada el 23/12/2026 en `release-5.5.1`, sobre la 5.5.0 publicada
(`6f0b186`). Trae el nodo y `zokahd` 5.5.1 y sigue con Tor 0.4.9.14. Las
billeteras y la cadena quedan como estaban.

## Lo que trae

- **El nodo 5.5.1.** La nota completa está en
  `ZOKA/docs/RELEASE-NODO-5.5.1.md`. Para quien usa ZSilent:
  - no cambia el consenso y sigue la misma cadena que la 5.5.0;
  - después de un checkpoint, el nodo rechaza enseguida las ramas que se
    separan por debajo de él, en vez de guardarlas;
  - escribe cada bloque nuevo de una sola vez, así que un corte de luz ya
    no deja la base a medias;
  - el nodo de la app sigue firmando como autoridad donde ya lo hacía.
- **Las cuatro tarjetas del saldo a la misma altura.**
  - Problema: mientras un envío esperaba su bloque, el detalle de
    «Pending» ocupaba dos líneas y estiraba solo esa tarjeta.
  - Ahora las cuatro miden lo mismo y la curva queda al pie en todas.
- **La revisión del envío muestra la moneda.**
  - Problema: cuando llegaba la estimación de la comisión, «Amount» pasaba
    a mostrar solo el número.
  - Ahora dice, por ejemplo, «12.5 ZKA».
- **Para volver a ZSilent 5.5.0**, alcanza con instalarla encima: la base
  del nodo tiene el mismo formato.

## Verificación (23/12)

- **Batería de Gradle:** 114 pruebas, ninguna falla, todas corridas de nuevo
  (`test --rerun`). Las de punta a punta usaron el nodo 5.5.1:
  - `V2NodeWalletE2ETest`: 2 pruebas;
  - `TorModeE2ETest`: 86 s. El nodo llega a la testnet solo por Tor, a
    través de la semilla .onion del manifiesto.
  - `QuanticWalletServiceE2ETest` no corrió, igual que con la 5.5.0.
- **Armado:** el MSI lo armó `prepare-release.ps1 -Package -NodeRepoRoot
  C:\tmp\zoka-wt\revision-final -TorBundleDir
  C:\Users\mderramus\ZOKA\third_party\tor\windows-x86_64`, sobre `f67a623`.
- **Binarios dentro del MSI:** lo extraje con una instalación administrativa
  en una carpeta temporal, sin instalarlo en la PC. Trae:
  - `zoka.exe` `f8f6fec0…1eb` y `zokahd.exe` `e45faef2…615`, los del nodo
    5.5.1, el mismo `zoka.exe` del zip del minero publicado;
  - `tor.exe` `8c38513b…0c54`, igual al del paquete de Tor verificado.
- **`ZSilent-Core-5.5.1.msi`:** SHA-256
  `42053484bc9c1dfeff79c1416c83d2ec1a712dce468d1a41631ee82450f86594`.
- **Carpeta de publicación:** el MSI, el manifiesto, `SHA256SUMS.txt` y su
  firma (clave `61c2afa5…`, verificada) están en `build/release/5.5.1/publish/`.
