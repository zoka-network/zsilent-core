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

Publicar e instalar requieren el OK correspondiente del usuario.
