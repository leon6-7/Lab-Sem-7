package lab.sem.pkg7;

public class TablaEdt {

    public static final char MARCADOR = '\uFFFC';
    public static final int MAX_FILAS = 50;
    public static final int MAX_COLUMNAS = 20;

    private int posicion;
    private int filas;
    private int columnas;
    private int[] anchos;
    private Celda[][] celdas;

    public TablaEdt(int posicion, int filas, int columnas) {
        if (filas < 1 || filas > MAX_FILAS) {
            throw new IllegalArgumentException("Las filas deben estar entre 1 y " + MAX_FILAS);
        }
        if (columnas < 1 || columnas > MAX_COLUMNAS) {
            throw new IllegalArgumentException("Las columnas deben estar entre 1 y " + MAX_COLUMNAS);
        }
        if (posicion < 0) {
            throw new IllegalArgumentException("La posicion no puede ser negativa");
        }

        this.posicion = posicion;
        this.filas = filas;
        this.columnas = columnas;
        this.anchos = new int[columnas];
        this.celdas = new Celda[filas][columnas];

        for (int c = 0; c < columnas; c++) {
            anchos[c] = 100;
        }
        for (int f = 0; f < filas; f++) {
            for (int c = 0; c < columnas; c++) {
                celdas[f][c] = new Celda();
            }
        }
    }

    public int getPosicion() {
        return posicion;
    }

    public void setPosicion(int posicion) {
        this.posicion = Math.max(0, posicion);
    }

    public int getFilas() {
        return filas;
    }

    public int getColumnas() {
        return columnas;
    }

    public Celda getCelda(int fila, int columna) {
        return celdas[fila][columna];
    }

    public void setCelda(int fila, int columna, Celda celda) {
        if (celda != null) {
            celdas[fila][columna] = celda;
        }
    }

    public int getAncho(int columna) {
        return anchos[columna];
    }

    public void setAncho(int columna, int ancho) {
        anchos[columna] = Math.max(20, Math.min(600, ancho));
    }

    public void agregarFila() {
        if (filas >= MAX_FILAS) {
            return;
        }
        Celda[][] nuevo = new Celda[filas + 1][columnas];
        for (int f = 0; f < filas; f++) {
            System.arraycopy(celdas[f], 0, nuevo[f], 0, columnas);
        }
        for (int c = 0; c < columnas; c++) {
            nuevo[filas][c] = new Celda();
        }
        celdas = nuevo;
        filas++;
    }

    public void eliminarFila(int fila) {
        if (filas <= 1 || fila < 0 || fila >= filas) {
            return;
        }
        Celda[][] nuevo = new Celda[filas - 1][columnas];
        int destino = 0;
        for (int f = 0; f < filas; f++) {
            if (f != fila) {
                nuevo[destino++] = celdas[f];
            }
        }
        celdas = nuevo;
        filas--;
    }

    public void agregarColumna() {
        if (columnas >= MAX_COLUMNAS) {
            return;
        }
        Celda[][] nuevo = new Celda[filas][columnas + 1];
        int[] nuevosAnchos = new int[columnas + 1];
        for (int c = 0; c < columnas; c++) {
            nuevosAnchos[c] = anchos[c];
        }
        nuevosAnchos[columnas] = 100;
        for (int f = 0; f < filas; f++) {
            System.arraycopy(celdas[f], 0, nuevo[f], 0, columnas);
            nuevo[f][columnas] = new Celda();
        }
        celdas = nuevo;
        anchos = nuevosAnchos;
        columnas++;
    }

    public void eliminarColumna(int columna) {
        if (columnas <= 1 || columna < 0 || columna >= columnas) {
            return;
        }
        Celda[][] nuevo = new Celda[filas][columnas - 1];
        int[] nuevosAnchos = new int[columnas - 1];
        int destino = 0;
        for (int c = 0; c < columnas; c++) {
            if (c != columna) {
                nuevosAnchos[destino] = anchos[c];
                for (int f = 0; f < filas; f++) {
                    nuevo[f][destino] = celdas[f][c];
                }
                destino++;
            }
        }
        celdas = nuevo;
        anchos = nuevosAnchos;
        columnas--;
    }
}
