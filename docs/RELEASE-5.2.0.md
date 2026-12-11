# ZSilent 5.2.0: el nodo 5.2.0

Preparada el 10/12/2026 en `release-5.2.0`, sobre la 5.1.8 (`f0144c5`). Lleva
el nodo y `zokahd` 5.2.0 (`v5.2.0` del nodo, publicado el mismo día) y
conserva Tor 0.4.9.14. No cambia billeteras, datos ni la cadena. Sube a 5.2.0
y no a 5.1.9 porque la app y su nodo comparten los dos primeros números
(`scripts/prepare-release.ps1`).

Lo que trae el nodo, para quien usa ZSilent:

- **XMRig ya no se cuelga** cuando ZSilent reinicia su nodo. Un nodo recién
  arrancado, todavía sin pares, rechaza el inicio de sesión del minero; ahora
  contesta el error y cierra la conexión, y XMRig reintenta a los 5 s. Antes
  XMRig se quedaba esperando para siempre.
- **La clave de autoridad de la PC** junta sus firmas con las de los VPS aunque
  nadie pueda llamar a la PC: el nodo que la llama también se trae sus firmas
  parciales.
- La guía de direcciones cortas ya no se llena, y el API suma
  `/supply/total`, `/supply/circulating` y `/supply/max`.

Las semillas de los dos VPS ya corren la 5.2.0. La nota completa del nodo
está en `ZOKA/docs/RELEASE-NODO-5.2.0.md`.

## Verificación (10/12)

- Pasaron la batería normal de Gradle y las 2 pruebas de
  `V2NodeWalletE2ETest`, con `ZSILENT_V2_E2E_ZOKA` apuntando al nodo 5.2.0.
- `prepare-release.ps1 -Package` con `-NodeRepoRoot C:\Users\mderramus\ZOKA`
  armó el MSI.
- El MSI, extraído con instalación administrativa en una carpeta temporal
  (sin instalarlo en la PC), trae estos binarios:
  - `zoka.exe` `1171dc36…bf62` y `zokahd.exe` `9c8a5591…9cec`, iguales a la
    release `v5.2.0` del nodo;
  - `tor.exe` `8c38513b…0c54`, igual al del paquete de Tor verificado.
- `ZSilent-Core-5.2.0.msi`, SHA-256
  `e728a3bbe2bca473c734362b52c834d6891d2284d4ce33caa1e6386693d30983`.
  `SHA256SUMS.txt` está firmado con la clave de releases `61c2afa5…` y
  verificado. Todo está en `build/release/5.2.0/publish/`.

Publicar e instalar requieren el OK correspondiente del usuario.

## Para lanzarla (cuando el usuario lo decida)

El 10/12 el usuario prefirió lanzarla más adelante y dejar todo preparado.
Todo lo que hace falta ya está armado:

| Pieza | Dónde |
| --- | --- |
| MSI, manifiesto, sumas y firma | `build/release/5.2.0/publish/` de este worktree (`C:\tmp\zoka-wt\zsilent-520`) |
| Texto de la release (inglés) | `build/release/5.2.0/release-body.md` |
| Descarga en zoka.network | rama `zsilent-5.2.0` de zokaweb (`e1db859`) |
| Aviso de Discord (borrador) | `ZOKA/discord-bot/notice.release-zsilent-5.2.0.json` |

Pasos:

1. **Comprobar que nada cambió.** En `publish/`, correr
   `sha256sum -c SHA256SUMS.txt` y `zoka release verify` sobre
   `SHA256SUMS.txt`. Si `main` de zsilent-core avanzó desde `f0144c5`, rearmar
   el MSI.
2. **Código.**
   - `main` avanza a `release-5.2.0`, con la etiqueta `v5.2.0`;
   - push a `origin` (GitHub) y a GitLab por el 443:
     `GIT_SSH_COMMAND="ssh -i ~/.ssh/gitlab_zoka -o IdentitiesOnly=yes"`
     `git push ssh://git@altssh.gitlab.com:443/zokanetwork/zsilent-core.git`.
3. **Release.**
   - `gh release create v5.2.0 --repo zoka-network/zsilent-core --draft`,
     con `--notes-file release-body.md` y los cuatro archivos de `publish/`;
   - comparar los tamaños y después `gh release edit --draft=false --latest`;
   - bajarla de vuelta y verificar las sumas y la firma;
   - a la 5.1.8, la nota «Superseded by 5.2.0».
4. **Web.**
   - rebasar `zsilent-5.2.0` sobre `main` de zokaweb si avanzó;
   - correr `npx vitest run` y `npm run build`;
   - push a los dos remotos y
     `wrangler pages deploy dist --project-name=zokaweb` con la cuenta
     `443112…`;
   - comparar el bundle en vivo con el local.
5. **Discord:** el usuario revisa el borrador, pone `"draft": false` y lo
   manda.
6. **PC** (con su pedido): el usuario cierra ZSilent;
   `msiexec /i ZSilent-Core-5.2.0.msi /passive`; comprobar que `zoka.exe` y
   `zokahd.exe` instalados sean los de la tabla; volver a abrirla con
   `explorer.exe`. Así la clave 0 de la autoridad pasa al nodo 5.2.0.
