# Contrato de la parte D (tablas)

Esta hoja explica qué necesito de los compañeros para que mis clases
compilen y qué deben llamar para usar las tablas.

## Archivos que hice

| Archivo | Para qué sirve |
|---|---|
| `src/lab/sem/pkg7/Celda.java` | Texto, runs, fondo y alineación de una celda |
| `src/lab/sem/pkg7/TablaEdt.java` | Filas, columnas, anchos y matriz de celdas |
| `src/lab/sem/pkg7/IO/SeccionTablas.java` | Serializa / deserializa la sección 5 del `.edt` |
| `src/lab/sem/pkg7/IO/RunHelper.java` | Convierte el `Run` del equipo a `Color` y viceversa |
| `src/lab/sem/pkg7/ui/DialogoTabla.java` | Diálogo para preguntar filas y columnas |
| `src/lab/sem/pkg7/ui/PanelTabla.java` | Cuadrícula de `JTextPane` (lo que se ve) |
| `src/lab/sem/pkg7/ui/AdaptadorTablas.java` | Puente `JTextPane` ↔ `TablaEdt` |
| `test/TablasRoundTripTest.java` | Pruebas sin Swing |
| `test/GenerarMuestraTablas.java` | Crea `muestras/ejemplo_tablas.edt` |

## Lo que uso de la parte [A] (modelo)

Uso el `Run` real del equipo, sin pedir cambios:

```java
package lab.sem.pkg7.editor;

public class Run {
    public Run(int inicio, int longitud, String fuente, short tamano, int banderas,
               int rojo, int verde, int azul);

    public int getInicio();
    public int getLongitud();
    public String getFuente();
    public short getTamano();
    public int getBanderas();
    public int getRojo();
    public int getVerde();
    public int getAzul();
    public boolean isResaltado();
    public int getRojoFondo();
    public int getVerdeFondo();
    public int getAzulFondo();
    public void setResaltado(int rojo, int verde, int azul);
    public void quitarResaltado();
}
```

`DocumentoEdt` ya tiene `getTablas()` / `setTablas(...)` apuntando a
`lab.sem.pkg7.TablaEdt`, así que encaja directo.

`RunHelper` es el único sitio que toca colores: crea un `Run` a partir de un
`Color` y lee sus RGB. Blanco (255,255,255) significa "sin resaltado".

## Lo que espero de la parte [B] (io)

**Nada a nivel de código.** `SeccionTablas` solo usa `java.io`,
`java.awt.Color`, `Celda`, `TablaEdt` y `Run`. No importa `ConstantesEdt`,
`Cadenas` ni `SeccionEstilos`, para no pelearnos por nombres de métodos.

Solo hace falta que `EdtWriter` y `EdtReader` llamen a:

```java
byte[] bytes = SeccionTablas.serializar(documento.getTablas());
documento.setTablas(SeccionTablas.deserializar(bytesDeLaSeccion));
```

## Cómo conectarlo en la interfaz [A]

Donde el usuario pulsa "Insertar tabla":

```java
import lab.sem.pkg7.ui.AdaptadorTablas;
import lab.sem.pkg7.ui.DialogoTabla;

TablaEdt t = DialogoTabla.mostrar(this, area.getCaretPosition());
if (t != null) AdaptadorTablas.insertar(area, t);
```

Antes de guardar:

```java
documento.setTablas(AdaptadorTablas.leer(area));
```

Después de abrir (cuando ya se puso el texto en el `JTextPane`):

```java
AdaptadorTablas.colocar(area, documento.getTablas());
```

El marcador de tabla dentro del texto es `TablaEdt.MARCADOR` (`U+FFFC`).
Cuenta como **un carácter Java**, igual que dice el enunciado.

## Formato de bytes de la sección de tablas

```
short  cantidad de tablas
por tabla:
    int    posición del marcador
    short  filas
    short  columnas
    short  ancho x columnas
    por celda (fila a fila):
        3 bytes fondo (R,G,B)
        1 byte alineación (0..3)
        string texto  = int longitudBytes + bytes UTF-8
        int cantidad de runs
        por run:
            int inicio, int longitud
            string fuente
            short tamaño
            byte banderas (bits 0..3)
            3 bytes color
            3 bytes resaltado
```

El resaltado de cada run **se escribe siempre** en la versión 1
(blanco = `255,255,255` cuando no hay resaltado). Así no hay ambigüedad.

## Límites que valido antes de crear matrices

* filas 1..50, columnas 1..20
* posición ≥ 0
* ancho de columna 0..600
* run dentro del texto de su celda
* banderas solo bits 0..3
* tamaño de fuente 6..200
* longitud de strings 0..64 MB
* cantidad de runs no mayor que los bytes que quedan / 21

## Muestra

`muestras/ejemplo_tablas.edt` fue generado con `GenerarMuestraTablas`.
No usa compresión (banderas = 0), tiene 5 secciones y su tabla está en la
posición 7 del texto. Sirve para probar el lector de [B] y el visor de [C].

### Offsets reales de `muestras/ejemplo_tablas.edt` (463 bytes)

| Offset | Bytes | Contenido |
|---|---|---|
| 0 – 3 | 4 | Magic `45 44 54 00` |
| 4 – 5 | 2 | Versión 1 |
| 6 | 1 | Banderas 0 |
| 7 – 14 | 8 | Fecha de creación |
| 15 – 22 | 8 | Fecha de modificación |
| 23 – 24 | 2 | N.º de secciones = 5 |
| 25 – 109 | 85 | Índice (5 × 17) |
| 110 – 146 | 37 | Sección 1: metadatos |
| 147 – 165 | 19 | Sección 2: texto |
| 166 – 195 | 30 | Sección 3: estilos |
| 196 – 209 | 14 | Sección 4: párrafos |
| 210 – 458 | 249 | Sección 5: tablas |
| 459 – 462 | 4 | CRC32 = `76 25 60 55` |

El CRC se calculó desde el byte 25 (incluye el índice) hasta el byte 458.
