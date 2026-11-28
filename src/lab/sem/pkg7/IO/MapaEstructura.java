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

        boolean esEdt = false;
        if (len >= 4) {
            int magic = ((datos[0] & 0xFF) << 24) | ((datos[1] & 0xFF) << 16)
                    | ((datos[2] & 0xFF) << 8) | (datos[3] & 0xFF);
            esEdt = magic == ConstantesEdt.MAGIC;
        }
        if (!esEdt || len < ConstantesEdt.CABECERA + ConstantesEdt.PIE) {
            rangos.add(new Rango(esEdt ? "Cabecera (incompleta)" : "Desconocido (no es EDT)", 0, len));
            return rangos;
        }

        rangos.add(new Rango("Cabecera", 0, ConstantesEdt.CABECERA));

        int n = ((datos[23] & 0xFF) << 8) | (datos[24] & 0xFF);
        if (n > ConstantesEdt.MAX_SECCIONES) {
            n = 0;
        }
        int finIndice = Math.min(ConstantesEdt.CABECERA + n * ConstantesEdt.ENTRADA_INDICE, len);
        if (n > 0) {
            rangos.add(new Rango("Indice (" + n + " x " + ConstantesEdt.ENTRADA_INDICE + ")",
                    ConstantesEdt.CABECERA, finIndice));
        }

        int inicioPie = len - ConstantesEdt.PIE;
        try {
            DataInputStream in = new DataInputStream(new ByteArrayInputStream(datos,
                    ConstantesEdt.CABECERA, finIndice - ConstantesEdt.CABECERA));
            for (int i = 0; i < n; i++) {
                int tipo = in.readUnsignedByte();
                long offset = in.readLong();
                int almacenada = in.readInt();
                in.readInt();
                long ini = Math.max(offset, finIndice);
                long fin = Math.min(offset + almacenada, inicioPie);
                if (almacenada >= 0 && ini < fin) {
                    rangos.add(new Rango(nombreSeccion(tipo), (int) ini, (int) fin));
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
    public static String nombreSeccion(int tipo) {
        switch (tipo) {
            case ConstantesEdt.METADATOS: return "Metadatos";
            case ConstantesEdt.TEXTO: return "Texto";
            case ConstantesEdt.ESTILOS: return "Estilos";
            case ConstantesEdt.PARRAFOS: return "Parrafos";
            case ConstantesEdt.TABLAS: return "Tablas";
            case ConstantesEdt.IMAGENES: return "Imagenes";
            default: return "Desconocida (" + tipo + ")";
        }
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
