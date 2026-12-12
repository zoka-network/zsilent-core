# ZSilent 5.3.0: el nodo 5.3.0

Preparada el 12/12/2026 en `release-5.3.0`, sobre `release-5.2.0`, que nunca
se publicó. Lleva el nodo y `zokahd` 5.3.0 (`v5.3.0` del nodo, todavía sin
publicar) y conserva Tor 0.4.9.14. No cambia billeteras, datos ni la cadena.
Sube a 5.3.0 porque la app y su nodo comparten los dos primeros números
(`scripts/prepare-release.ps1`).

Lo que trae el nodo, para quien usa ZSilent:

- **La actualización de red del bloque 25.000** (cerca del 16/12). Desde ahí
  un coinbase puede pagarles a hasta 64 direcciones. Un ZSilent anterior se
  queda atrás en el primer bloque así. Por eso esta versión tiene que estar
  publicada e instalada antes.
- Cada parte de un bloque compartido llega como una nota privada propia y
  madura a los 60 bloques.
- La frase de recuperación se acepta con mayúsculas, como la escribe el
  teclado de un teléfono.
- Lo de la 5.2.0: XMRig ya no se cuelga cuando ZSilent reinicia su nodo, y
  las firmas parciales de la autoridad se juntan aunque un firmante no pueda
  llamar a nadie.

La nota completa del nodo está en `ZOKA/docs/RELEASE-NODO-5.3.0.md`.

## Verificación (12/12)

- La batería de Gradle pasó: 113 pruebas, incluidas las 2 de
  `V2NodeWalletE2ETest`, con `ZSILENT_V2_E2E_ZOKA` apuntando al nodo 5.3.0.
- `prepare-release.ps1 -Package` con `-NodeRepoRoot C:\Users\mderramus\ZOKA`
  armó el MSI.
- El MSI, extraído con instalación administrativa en una carpeta temporal
  (sin instalarlo en la PC), trae estos binarios:
  - `zoka.exe` `cf015918…6f7f` y `zokahd.exe` `25ba2f2b…2979`, los del nodo
    5.3.0 armado el mismo día;
  - `tor.exe` `8c38513b…0c54`, igual al del paquete de Tor verificado.
- `ZSilent-Core-5.3.0.msi`, SHA-256
  `68f299e94d2605d36aedbaf0e6057bb80f0fe46e7686f44f668c9087d0c5a267`.
  El MSI, el manifiesto y `SHA256SUMS.txt` están en
  `build/release/5.3.0/publish/`. La firma se hace el día de publicar, con
  la clave de releases `61c2afa5…`.

Publicar e instalar requieren el OK correspondiente del usuario.

## Para lanzarla (cerca del 14/12, junto con el nodo)

| Pieza | Dónde |
| --- | --- |
| MSI, manifiesto y sumas | `build/release/5.3.0/publish/` de este worktree (`C:\tmp\zoka-wt\zsilent-520`) |
| Texto de la release (inglés) | `build/release/5.3.0/release-body.md` |
| Descarga en zoka.network | rama `nodo-5.3.0` de zokaweb |
| Aviso de Discord (borrador) | `ZOKA/discord-bot/notice.release-5.3.0.json` |

Pasos:

1. **El nodo primero.** La release `v5.3.0` del nodo publicada. Después,
   comprobar que sus `zoka.exe` y `zokahd.exe` sean los de arriba.
2. **Firmar.** `zoka release sign` sobre `publish/SHA256SUMS.txt`, después
   `sha256sum -c` y `zoka release verify`.
3. **Código.**
   - `main` avanza a `release-5.3.0`, con la etiqueta `v5.3.0`. La
     `v5.2.0` no se publica: queda la rama.
   - Push a `origin` (GitHub) y a GitLab por el 443.
4. **Release.**
   - `gh release create v5.3.0 --repo zoka-network/zsilent-core --draft`,
     con `--notes-file release-body.md` y los cuatro archivos de `publish/`.
   - Comparar los tamaños, después `gh release edit --draft=false --latest`.
   - Bajarla de vuelta y verificar las sumas y la firma.
   - A la 5.1.8, la nota «Superseded by 5.3.0».
5. **Web:** la rama `nodo-5.3.0` de zokaweb, que trae las descargas del nodo
   y de ZSilent.
6. **PC** (con su pedido):
   1. El usuario cierra ZSilent.
   2. `msiexec /i ZSilent-Core-5.3.0.msi /passive`.
   3. Comprobar que los binarios instalados sean los de arriba.
   4. Abrirla de vuelta con `explorer.exe`. Así la clave 0 de la autoridad
      pasa al nodo 5.3.0 antes del bloque 25.000.
