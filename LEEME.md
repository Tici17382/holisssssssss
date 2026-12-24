# La aventura de BERNI y SOFIDEB (Fabric 1.21.1)

## Obtener el .jar
Opción A, sin instalar nada (GitHub):
1. Crea un repositorio y sube TODO el contenido de esta carpeta, incluida `.github` (es una carpeta oculta).
2. Pestaña Actions > Compilar mod > Run workflow.
3. Al terminar, descarga el artefacto `bernimod`. Usa el jar que NO termina en `-sources`.

Opción B, en tu PC: instala JDK 21 y Gradle 8.10, y ejecuta `gradle build`. El jar queda en `build/libs/`.

## Instalar
Fabric Loader + Fabric API para 1.21.1. Copia el jar a la carpeta `mods`.
Dificultad distinta de Pacífico.

## Probar rápido (con trucos activados)
- `/berni saltar`     termina la preparación
- `/berni jefe`       te lleva al jefe actual
- `/berni siguiente`  da por vencido al jefe actual
- `/berni aparecer` / `/berni luis` / `/berni yuki`
- `/berni reiniciar`  revive a Jesús después de perder

## Orden de la aventura
| Jefe | Corazones | Distancia | Lugar |
|---|---|---|---|
| ??? | 90 | 600 | cuadrado negro |
| Claudia y Fernanda | 120 (compartidos) | 1200 | casa familiar |
| Alejandra | 200 | 2200 | pista de batalla |
| SOFIDEB | 400 | 2400 | Torre Eiffel |

## Jesús (aliada)
15 corazones. Solo la dañan BERNI y Luis. Clic derecho con armadura, espada o hacha para equiparla;
agachado + mano vacía te devuelve todo. Cita la Biblia en versión Reina-Valera 1909.

## Personalizar
Tiempos, distancias y nombres: `Config.java`.

Voz generada con Piper (voz es_ES "sharvard"). La música es original del mod.
