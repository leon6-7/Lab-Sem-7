/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package lab.sem.pkg7.IO;

/**
 *
 * @author marlo
 */
import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
public class MapaEstructura {
    public static class Rango {
        private final String nombre;
        private final int inicio;
        private final int fin;
        public Rango(String nombre, int inicio, int fin) {
            this.nombre = nombre;
            this.inicio = inicio;
            this.fin = fin;
        }
        public String getNombre() { return nombre; }
        public int getInicio() { return inicio; }
        public int getFin() { return fin; }
        public int getLongitud() { return fin - inicio; }

        @Override
        public String toString() {
            return nombre + " [" + inicio + " - " + (fin - 1) + "] " + getLongitud() + " B";
        }
    }

    private MapaEstructura() {
    }
    public static List<Rango> analizar(byte[] datos) {
        List<Rango> rangos = new ArrayList<>();
        int len = datos.length;

        boolean esEdt = len >= 4;
        for (int i = 0; i < 4 && i < len; i++) {
            esEdt &= datos[i] == ConstantesEdt.MAGIC[i];
        }
        if (!esEdt || len < ConstantesEdt.TAM_CABECERA + ConstantesEdt.TAM_CRC) {
            rangos.add(new Rango(esEdt ? "Cabecera (incompleta)" : "Desconocido (no es EDT)", 0, len));
            return rangos;
        }
        rangos.add(new Rango("Cabecera", 0, ConstantesEdt.TAM_CABECERA));
        int n = ((datos[23] & 0xFF) << 8) | (datos[24] & 0xFF);
        if (n > ConstantesEdt.MAX_SECCIONES) {
            n = 0; 
        }
        int finIndice = Math.min(ConstantesEdt.TAM_CABECERA + n * ConstantesEdt.TAM_ENTRADA_INDICE, len);
        if (n > 0) {
            rangos.add(new Rango("Indice (" + n + " x 17)", ConstantesEdt.TAM_CABECERA, finIndice));
        }
        int inicioPie = len - ConstantesEdt.TAM_CRC;
        try {
            DataInputStream in = new DataInputStream(new ByteArrayInputStream(datos,
                    ConstantesEdt.TAM_CABECERA, finIndice - ConstantesEdt.TAM_CABECERA));
            for (int i = 0; i < n; i++) {
                EntradaIndice e = EntradaIndice.leer(in);
                long ini = Math.max(e.getOffset(), finIndice);
                long fin = Math.min(e.getFin(), inicioPie);
                if (e.getLongitudAlmacenada() >= 0 && ini < fin) {
                    rangos.add(new Rango(ConstantesEdt.nombreSeccion(e.getTipo()), (int) ini, (int) fin));
                }
            }
        } catch (IOException e) {
           
        }
        if (inicioPie >= finIndice) {
            rangos.add(new Rango("CRC32", inicioPie, len));
        }
        rangos.sort((a, b) -> Integer.compare(a.getInicio(), b.getInicio()));
        return rangos;
    }

    public static Rango buscar(List<Rango> rangos, int posicion) {
        for (Rango r : rangos) {
            if (posicion >= r.getInicio() && posicion < r.getFin()) {
                return r;
            }
        }
        return null;
    }
}
