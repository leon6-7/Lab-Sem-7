# Formato .edt — versión 1

El formato es el que está escrito aquí. Todo lo de esta hoja sale de las clases del paquete `lab.sem.pkg7.IO`.

## 1. Reglas generales

- Orden de bytes: **big-endian** (el de `DataOutputStream` / `RandomAccessFile`).
- Strings: `int` con la longitud **en bytes** + bytes **UTF-8 estándar** (clase `Cadenas`). Nunca `writeUTF`. Máximo 64 MB.
- Posiciones y longitudes de runs, párrafos y tablas: en **caracteres Java (UTF-16)**, igual que `JTextPane`. Un emoji ocupa 2 caracteres.
- Colores: 3 bytes R, G, B (0 a 255).

## 2. Estructura del archivo

| Bloque | Campo | Tamaño | Descripción |
|---|---|---|---|
| Cabecera (25 B) | Magic | 4 B | `45 44 54 00` ("EDT" + byte nulo) |
| | Versión | 2 B (short) | 1 |
| | Banderas | 1 B | bit 0 = comprimido, bit 1 = cifrado. **Siempre 0**: compresión y cifrado no están implementados y si vienen activos se rechaza el archivo |
| | Fecha de creación | 8 B (long) | ms desde 1970. Se conserva al volver a guardar |
| | Fecha de modificación | 8 B (long) | ms desde 1970. Se actualiza en cada guardado |
| | N.º de secciones | 2 B (short) | 4 si el documento no tiene tablas, 5 si tiene |
| Índice | por sección (17 B) | 17 B × N | tipo (1 B), offset desde el inicio del archivo (8 B), longitud almacenada (4 B), longitud original (4 B) |
| Secciones | datos | variable | una detrás de otra, en orden 1, 2, 3, 4, (5) |
| Pie | CRC32 | 4 B (int) | ver punto 3 |

Tipos de sección: 1 Metadatos, 2 Texto, 3 Estilos, 4 Párrafos, 5 Tablas. La sección 6 (Imágenes) **no está implementada**: el lector solo acepta tipos 1 a 5.

**Sección de tablas opcional:** si el documento no tiene tablas, `EdtWriter` no escribe la sección 5 y el archivo queda con 4 secciones. `EdtReader` acepta que falte la 5; las secciones 1 a 4 son obligatorias.

## 3. CRC y orden de procesamiento

**Al escribir** (`EdtWriter.guardar`): cada sección se serializa a bytes. Como no hay compresión ni cifrado, la longitud almacenada es igual a la original. Luego se escriben la cabecera, el índice, las secciones y el CRC.

**CRC32:** cubre exactamente desde el byte 25 (inicio del índice) hasta antes del pie. **No cubre la cabecera**, así que al volver a guardar solo cambian los 8 bytes de la fecha de modificación (offsets 15 a 22).

**Al leer** (`EdtReader.abrir`):
1. Extensión `.edt` y que el archivo exista.
2. Cabecera: magic → versión → banderas → n.º de secciones (1 a 16).
3. Índice: cada entrada se valida contra el tamaño real del archivo. No puede haber secciones repetidas, huecos ni solapamientos.
4. CRC32. Si no coincide se lanza `ArchivoCorruptoException`, y `EdtReader.recuperarTexto(archivo)` permite cargar solo el texto.
5. Deserializar: primero el Texto (los demás se validan contra su longitud), después Metadatos, Estilos, Párrafos y Tablas. Cada sección debe leerse completa (sin bytes sobrantes).

## 4. Contenido de cada sección

| Sección | Clase | Contenido |
|---|---|---|
| 1 Metadatos | `SeccionMetadatos` | autor (string), título (string) |
| 2 Texto | `SeccionTexto` | longitud en bytes (int) + bytes UTF-8 del texto completo. Cada tabla ocupa un carácter U+FFFC |
| 3 Estilos | `SeccionEstilos` | n.º de runs (int). Por run: inicio (int), longitud (int), fuente (string), tamaño (short), banderas (byte), color RGB (3 B) |
| 4 Párrafos | `SeccionParrafos` | n.º de párrafos (int). Por párrafo: inicio (int), alineación (byte: 0 izq, 1 centro, 2 der, 3 justificado), interlineado (float), tipo de lista (byte: 0 ninguna, 1 viñeta, 2 numerada) |
| 5 Tablas | `SeccionTablas` | n.º de tablas (short). Por tabla: posición en el texto (int), filas (short), columnas (short), ancho de cada columna (short × columnas). Por cada celda: fondo RGB (3 B), alineación (byte), texto (string), n.º de runs (int) + runs con la misma estructura de Estilos |

Banderas de estilo (1 byte): bit 0 negrita, bit 1 cursiva, bit 2 subrayado, bit 3 tachado. Los bits 4 a 7 deben ser 0.

### Campos opcionales: lo que decidimos

- **Resaltado: NO se guarda.** El run termina en el color de letra (3 B). Un run ocupa como mínimo 18 bytes más el nombre de la fuente.
- **Interlineado:** se guarda como factor (1.0 = normal, 1.5 = uno y medio).
- **Tipo de lista:** se guarda, pero la interfaz no tiene botón de listas (siempre 0).
- **Compresión, cifrado e imágenes:** no implementados.

## 5. Validación de rangos (`ValidadorRangos`)

| Campo | Rango válido | Excepción |
|---|---|---|
| Extensión | `.edt` | ExtensionInvalidaException |
| Magic | `45 44 54 00` | FormatoInvalidoException |
| Versión | 1 | VersionNoSoportadaException (dice la versión encontrada) |
| Banderas de cabecera | 0 | CampoInvalidoException |
| N.º de secciones | 1 a 16 | CampoInvalidoException |
| Tipo de sección | 1 a 5, sin repetir | CampoInvalidoException |
| Offset + longitud almacenada | dentro del archivo | ArchivoTruncadoException |
| Longitud original / almacenada | 0 a 64 MB e iguales | CampoInvalidoException |
| Longitud de un string | 0 a 64 MB y no más de lo que queda | CampoInvalidoException / ArchivoTruncadoException |
| Tamaño de fuente | 6 a 200 | CampoInvalidoException |
| Banderas de estilo | solo bits 0 a 3 | CampoInvalidoException |
| Inicio y longitud de un run | dentro del texto | CampoInvalidoException |
| Runs, párrafos | ≥ 0 y que quepan en los bytes de la sección | CampoInvalidoException |
| Alineación / lista / interlineado | 0–3 / 0–2 / número finito ≥ 0 | CampoInvalidoException |
| Filas y columnas de tabla | 1 a 50 y 1 a 20 | CampoInvalidoException |
| CRC32 | igual al calculado | ArchivoCorruptoException |
| Archivo cortado (EOF) | — | ArchivoTruncadoException |

## 6. Ejemplo real de offsets — `muestras/ejemplo1.edt`

Archivo de **278 bytes**, sin tablas (4 secciones). Texto: `"Hola mundo\nEste es un ejemplo del editor EDT."` (45 caracteres), 3 runs, 2 párrafos.

| Offset | Bytes | Contenido |
|---|---|---|
| 0 – 3 | 4 | Magic `45 44 54 00` |
| 4 – 5 | 2 | Versión `00 01` |
| 6 | 1 | Banderas `00` |
| 7 – 14 | 8 | Fecha de creación `00 00 01 9A C9 79 E4 00` |
| 15 – 22 | 8 | Fecha de modificación `00 00 01 A2 22 D9 0D D9` |
| 23 – 24 | 2 | N.º de secciones `00 04` |
| 25 – 41 | 17 | Índice: Metadatos (offset 93, 25 B) |
| 42 – 58 | 17 | Índice: Texto (offset 118, 49 B) |
| 59 – 75 | 17 | Índice: Estilos (offset 167, 83 B) |
| 76 – 92 | 17 | Índice: Párrafos (offset 250, 24 B) |
| 93 – 117 | 25 | Metadatos: `"Equipo 4"` (4 + 8) y `"Ejemplo 1"` (4 + 9) |
| 118 – 166 | 49 | Texto: 4 de longitud + 45 bytes UTF-8 |
| 167 – 249 | 83 | Estilos: 4 + 3 runs (23 + 23 + 33 B; el tamaño cambia con el nombre de la fuente) |
| 250 – 273 | 24 | Párrafos: 4 + 2 × 10 |
| 274 – 277 | 4 | CRC32 `C3 22 46 02` |

Se puede ver en el programa con *Herramientas → Ver estructura*, que pinta cada sección de un color.
