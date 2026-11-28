package lab.sem.pkg7.IO;

import java.awt.Color;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.EOFException;
import java.io.IOException;
import lab.sem.pkg7.Exceptions.EdtException;
import lab.sem.pkg7.Exceptions.CampoInvalidoException;
import java.util.ArrayList;
import java.util.List;
import lab.sem.pkg7.Celda;
import lab.sem.pkg7.TablaEdt;


public final class SeccionTablas {

    private static final int MAX_TABLAS = 10000;

    private SeccionTablas() {
    }

    public static byte[] serializar(List<TablaEdt> tablas) throws IOException, EdtException {
        List<TablaEdt> lista = (tablas == null) ? new ArrayList<TablaEdt>() : tablas;

        if (lista.size() > MAX_TABLAS) {
            throw new CampoInvalidoException("Demasiadas tablas: " + lista.size());
        }

        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        DataOutputStream out = new DataOutputStream(buffer);

        out.writeShort(lista.size());
        for (TablaEdt tabla : lista) {
            escribirTabla(out, tabla);
        }

        out.flush();
        return buffer.toByteArray();
    }

    private static void escribirTabla(DataOutputStream out, TablaEdt tabla) throws IOException, EdtException {
        if (tabla == null) {
            throw new CampoInvalidoException("Hay una tabla null en la lista");
        }

        int filas = tabla.getFilas();
        int columnas = tabla.getColumnas();

        if (filas < 1 || filas > TablaEdt.MAX_FILAS) {
            throw new CampoInvalidoException("Filas fuera de rango: " + filas);
        }
        if (columnas < 1 || columnas > TablaEdt.MAX_COLUMNAS) {
            throw new CampoInvalidoException("Columnas fuera de rango: " + columnas);
        }

        out.writeInt(tabla.getPosicion());
        out.writeShort(filas);
        out.writeShort(columnas);

        for (int c = 0; c < columnas; c++) {
            int ancho = tabla.getAncho(c);
            if (ancho < 0 || ancho > 600) {
                throw new CampoInvalidoException("Ancho de columna fuera de rango: " + ancho);
            }
            out.writeShort(ancho);
        }

        for (int f = 0; f < filas; f++) {
            for (int c = 0; c < columnas; c++) {
                escribirCelda(out, tabla.getCelda(f, c));
            }
        }
    }

    private static void escribirCelda(DataOutputStream out, Celda celda) throws IOException, EdtException {
            if (celda == null) {
                throw new CampoInvalidoException("Hay una celda null en la tabla");
            }
            escribirColor(out, celda.getFondo());
            ValidadorRangos.rango("Alineacion", celda.getAlineacion(), 0, 3);
            out.writeByte(celda.getAlineacion());

            String texto = celda.getTexto();
            Cadenas.escribir(out, texto);

            SeccionEstilos.escribir(out, celda.getRuns(), texto.length());
        }

    public static List<TablaEdt> deserializar(byte[] datos) throws IOException, EdtException {
        List<TablaEdt> tablas = new ArrayList<TablaEdt>();
        if (datos == null || datos.length < 2) {
            throw new EOFException("La seccion de tablas esta incompleta");
        }

        DataInputStream in = new DataInputStream(new ByteArrayInputStream(datos));

        short cantidad = in.readShort();
        if (cantidad < 0 || cantidad > MAX_TABLAS) {
            throw new CampoInvalidoException("Numero de tablas fuera de rango: " + cantidad);
        }

        ValidadorRangos.cantidad(cantidad, in.available(), 22);
        for (int i = 0; i < cantidad; i++) {
            tablas.add(leerTabla(in));
        }
        if (in.available() != 0) {
            throw new CampoInvalidoException("Bytes sobrantes en tablas");
        }
        return tablas;
    }

    private static TablaEdt leerTabla(DataInputStream in) throws IOException, EdtException {
        int posicion = in.readInt();
        short filas = in.readShort();
        short columnas = in.readShort();

        if (posicion < 0) {
            throw new CampoInvalidoException("Posicion de tabla negativa: " + posicion);
        }
        if (filas < 1 || filas > TablaEdt.MAX_FILAS) {
            throw new CampoInvalidoException("Filas fuera de rango: " + filas);
        }
        if (columnas < 1 || columnas > TablaEdt.MAX_COLUMNAS) {
            throw new CampoInvalidoException("Columnas fuera de rango: " + columnas);
        }
        if (in.available() < columnas * 2 + filas * columnas * 12) {
            throw new EOFException("Tabla incompleta");
        }
        TablaEdt tabla = new TablaEdt(posicion, filas, columnas);

        for (int c = 0; c < columnas; c++) {
            short ancho = in.readShort();
            if (ancho < 0 || ancho > 600) {
                throw new CampoInvalidoException("Ancho de columna fuera de rango al leer: " + ancho);
            }
            tabla.setAncho(c, ancho);
        }

        for (int f = 0; f < filas; f++) {
            for (int c = 0; c < columnas; c++) {
                tabla.setCelda(f, c, leerCelda(in));
            }
        }
        return tabla;
    }

    private static Celda leerCelda(DataInputStream in) throws IOException, EdtException {
        Celda celda = new Celda();

        celda.setFondo(leerColor(in));
        byte alineacion = in.readByte();

        if (alineacion < 0 || alineacion > 3) {
            throw new CampoInvalidoException("Alineacion fuera de rango");
        }

        celda.setAlineacion(alineacion);

        String texto = Cadenas.leer(in);
        celda.setTexto(texto);

        celda.setRuns(SeccionEstilos.leer(in, texto.length()));
        return celda;
    }

    public static void validarPosiciones(List<TablaEdt> tablas, String texto) throws EdtException {
        java.util.Set<Integer> posiciones = new java.util.HashSet<>();
        for (TablaEdt tabla : tablas) {
            if (tabla == null || tabla.getPosicion() < 0 || tabla.getPosicion() >= texto.length()
                    || texto.charAt(tabla.getPosicion()) != TablaEdt.MARCADOR
                    || !posiciones.add(tabla.getPosicion())) {
                throw new CampoInvalidoException("Posicion de tabla invalida o duplicada");
            }
        }
        for (int i = 0; i < texto.length(); i++) {
            if (texto.charAt(i) == TablaEdt.MARCADOR && !posiciones.contains(i)) {
                throw new CampoInvalidoException("Marcador sin tabla");
            }
        }
    }

    private static void escribirColor(DataOutputStream out, Color color) throws IOException, EdtException {
        Color c = (color == null) ? Color.BLACK : color;
        out.writeByte(c.getRed());
        out.writeByte(c.getGreen());
        out.writeByte(c.getBlue());
    }

    private static Color leerColor(DataInputStream in) throws IOException, EdtException {
        int r = in.readUnsignedByte();
        int g = in.readUnsignedByte();
        int b = in.readUnsignedByte();
        return new Color(r, g, b);
    }
}
