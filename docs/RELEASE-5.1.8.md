# ZSilent 5.1.8: checkpoints por bloque

Preparada el 7/12/2026 en `firma-cada-bloque`, sobre la 5.1.7 (`60b86bb`).
Sin publicar ni instalar. Lleva el nodo y `zokahd` 5.1.6 (`df07409` del nodo),
y conserva Tor 0.4.9.14. No cambia billeteras, datos ni la cadena.

La autoridad de dos de tres firma cada bloque con tres encima. Se esperan
unos seis minutos despu?s de la inclusi?n, con dos autoridades disponibles
y de acuerdo; no es un tiempo m?ximo. La altura propia se sincroniza a disco
antes de emitir la firma y la aceptaci?n del checkpoint se guarda en una
escritura at?mica. Esta app permite que la clave de la PC acompa?e la
cadencia nueva de los VPS.

La bater?a normal de Gradle pas?. Tambi?n pasaron las dos pruebas de
`V2NodeWalletE2ETest` con `ZSILENT_V2_E2E_ZOKA` apuntando al nodo 5.1.6 reci?n
compilado. Son nodos y billeteras temporales; no se abrieron las del usuario.

La nota completa de validaci?n, binarios y despliegue est? en
`ZOKA/docs/RELEASE-NODO-5.1.6.md`; evidencia local en
`ZOKA/target/cierre-checkpoints-2026-12-07/`.

Publicar e instalar requieren el OK correspondiente del usuario.
