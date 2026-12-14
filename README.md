# Glitch Plague (Plaga Glitch) — mod de Minecraft 1.20.1 (Forge 47.3.0)

Inspirado en el video: una textura corrupta que se propaga, contagia al jugador,
atrae a las criaturas hacia la zona más alta y construye una araña gigante.

> **Aviso:** este mod puede destruir partes de tu mundo. Haz una copia de seguridad
> o prueba en un mundo nuevo. El código no ha sido compilado ni probado en juego.

## Qué hace

| Elemento | Comportamiento |
|---|---|
| **Bloque Glitch** | Etapa 1: bloque oscuro con una línea magenta brillante (se está infectando). Etapa 2: textura checker magenta/negra brillante, y se propaga. Recuerda el bloque original. |
| **Efecto Glitch** | En criaturas, la textura checker brillante sube poco a poco (patas, torso, brazos, cabeza; ~8 s). Cuando termina, la criatura se mueve sola hacia la colmena, corrompe el suelo y contagia a las que toca. |
| **Núcleo** | Cubo amarillo y negro que aparece sobre el origen. **Si lo rompes con un pico, la infección muere**: la Araña Glitch desaparece y los bloques se restauran poco a poco. |
| **Colmena** | Al iniciar la plaga se elige el punto más alto en ~48 bloques. Las criaturas caminan hacia allí y se disuelven. |
| **Araña gigante** | Con 20 criaturas absorbidas (o `/glitch spider`) se construye sola, bloque a bloque. Al terminar, la estructura se deshace y cobra vida como **Araña Glitch**: jefe alto de patas largas, 400 de vida y barra de jefe, camina, persigue jugadores, corrompe todo lo que pisa y contagia a las criaturas que toca. |
| **Semilla Glitch** | Click derecho sobre un bloque para iniciar la plaga. |
| **Parche de Texturas** | Click derecho sobre bloques corruptos los restaura (radio 3); en el aire quita el efecto Glitch. |

## Comandos (requieren permiso de operador)

- `/glitch seed` — inicia la plaga bajo tus pies
- `/glitch stop` / `/glitch resume` — pausa o reanuda la propagación
- `/glitch spider` — fuerza la construcción de la araña
- `/glitch summon` — invoca directamente una Araña Glitch (también hay un huevo generador en la pestaña creativa)
- `/glitch kill` — mata la infección (igual que romper el núcleo)
- `/glitch status` — estado, biomasa, colmena y progreso de la araña
- `/glitch radius <8-128>` — radio máximo de propagación (por defecto 40)
- `/glitch cure <1-48>` — restaura los bloques corruptos en ese radio a tu alrededor

La propagación está limitada al radio desde el origen, solo ocurre en la dimensión
donde se inició, y nunca toca aire, líquidos, bedrock ni bloques con inventario (cofres, hornos...).
Las mascotas domadas, criaturas con nombre, con correa, aldeanos y jefes no son atraídos.

## Cómo compilarlo

1. Necesitas **Java 17**.
2. Descarga el MDK de Forge 1.20.1-47.3.0 (files.minecraftforge.net) y copia de él
   las carpetas/archivos `gradle/`, `gradlew` y `gradlew.bat` a esta carpeta
   (o copia la carpeta `src/` de este proyecto dentro del MDK, reemplazando su `src/`).
3. Ejecuta `./gradlew build` (Windows: `gradlew.bat build`).
4. El `.jar` queda en `build/libs/glitchplague-1.2.1.jar`. Ponlo en la carpeta `mods/` de Minecraft Forge 1.20.1.

Para probarlo desde el IDE: `./gradlew runClient`.

## Ajustes rápidos

- Velocidad de propagación: `GlitchBlock.tick` (retraso entre `20` y `80` ticks, 2 vecinos por paso).
- Criaturas necesarias: `biomassNeeded` en `GlitchData` (20 por defecto).
- Tamaño y forma de la araña: `SpiderBlueprint` (altura del cuerpo `BODY_Y`, longitud de patas).
- Recetas: `src/main/resources/data/glitchplague/recipes/` (borra `glitch_seed.json` si no quieres que se pueda craftear).
