# ZSilent 5.1.8: checkpoints por bloque

Preparada el 7/12/2026 en `firma-cada-bloque`, sobre la 5.1.7 (`60b86bb`).
Sin publicar ni instalar. Lleva el nodo y `zokahd` 5.1.6 (`df07409` del nodo),
y conserva Tor 0.4.9.14. No cambia billeteras, datos ni la cadena.

La autoridad de dos de tres firma cada bloque con tres encima. Se esperan
unos seis minutos después de la inclusión, con dos autoridades disponibles
y de acuerdo; no es un tiempo máximo. La altura propia se sincroniza a disco
antes de emitir la firma y la aceptación del checkpoint se guarda en una
escritura atómica. Esta app permite que la clave de la PC acompañe la
cadencia nueva de los VPS.

La batería normal de Gradle pasó. También pasaron las dos pruebas de
`V2NodeWalletE2ETest` con `ZSILENT_V2_E2E_ZOKA` apuntando al nodo 5.1.6 recién
compilado. Son nodos y billeteras temporales; no se abrieron las del usuario.

La nota completa de validación, binarios y despliegue está en
`ZOKA/docs/RELEASE-NODO-5.1.6.md`; evidencia local en
`ZOKA/target/cierre-checkpoints-2026-12-07/`.

Publicar e instalar requieren el OK correspondiente del usuario.
