# Vharok, el Demonio Rúnico (mod Forge 1.20.1)

Jefe original con altar, arena negra, portales con gusanos sin ojos, lluvia de espadas negras con aviso en el suelo, y katana negra (stats de Netherite) con corte morado.

## Compilar el .jar en GitHub (sin instalar nada)
1. Crea un repositorio en GitHub y sube **todo el contenido** de esta carpeta (incluida `.github/`).
2. Ve a la pestaña **Actions** → workflow **Build mod** (corre solo con cada push; o "Run workflow").
3. Al terminar, abre la ejecución y descarga el artefacto **vharok-jar**: dentro está `vharok-1.0.0.jar`.

El workflow usa Java 17 y Gradle 8.1.1 (no hace falta `gradlew`).

## Instalar
En tu carpeta `mods` pon:
- `vharok-1.0.0.jar`
- `geckolib-forge-1.20.1-4.4.9.jar` (o una 4.x posterior para 1.20.1; CurseForge/Modrinth)
- Forge 1.20.1 (47.x)

## Probar
- `/give @p vharok:altar` y colócalo; clic derecho = cinemática + aparece Vharok.
- `/summon vharok:vharok` o el huevo generador (pestaña creativa "Vharok").
- `/locate structure vharok:arena` para encontrar la arena generada.
- Al morir suelta `vharok:black_katana`. Clic derecho con ella = corte morado (enfriamiento 1.5 s).

## Compilar en local
JDK 17 + Gradle 8.1.1 → `gradle build` (el .jar sale en `build/libs/`). Para IDE: `gradle genIntellijRuns`.

## Assets
`tools/generate_assets.py` regenera modelos base, animaciones, texturas y sonidos sintéticos. Los modelos están en
`assets/vharok/geo/`; ábrelos en Blockbench (plugin GeckoLib) para esculpir más detalle y reemplaza los `.ogg` por tus sonidos.
