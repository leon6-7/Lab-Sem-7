package lab.sem.pkg7.IO;

import java.awt.Color;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import lab.sem.pkg7.Celda;
import lab.sem.pkg7.TablaEdt;
import lab.sem.pkg7.editor.Run;

public final class SeccionTablas {

    private static final int MAX_CADENA = 64 * 1024 * 1024;
    private static final int MAX_TABLAS = 10000;
    private static final int BYTES_MINIMOS_POR_RUN = 18;

    private SeccionTablas() {
    }

    public static byte[] serializar(List<TablaEdt> tablas) throws IOException {
        List<TablaEdt> lista = (tablas == null) ? new ArrayList<TablaEdt>() : tablas;

        if (lista.size() > MAX_TABLAS) {
            throw new IOException("Demasiadas tablas: " + lista.size());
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

    private static void escribirTabla(DataOutputStream out, TablaEdt tabla) throws IOException {
        if (tabla == null) {
            throw new IOException("Hay una tabla null en la lista");
        }

        int filas = tabla.getFilas();
        int columnas = tabla.getColumnas();

        if (filas < 1 || filas > TablaEdt.MAX_FILAS) {
            throw new IOException("Filas fuera de rango: " + filas);
        }
        if (columnas < 1 || columnas > TablaEdt.MAX_COLUMNAS) {
            throw new IOException("Columnas fuera de rango: " + columnas);
        }

        out.writeInt(tabla.getPosicion());
        out.writeShort(filas);
        out.writeShort(columnas);

        for (int c = 0; c < columnas; c++) {
            int ancho = tabla.getAncho(c);
            if (ancho < 0 || ancho > 600) {
                throw new IOException("Ancho de columna fuera de rango: " + ancho);
            }
            out.writeShort(ancho);
        }

        for (int f = 0; f < filas; f++) {
            for (int c = 0; c < columnas; c++) {
                escribirCelda(out, tabla.getCelda(f, c));
            }
        }
    }

    private static void escribirCelda(DataOutputStream out, Celda celda) throws IOException {
            if (celda == null) {
                throw new IOException("Hay una celda null en la tabla");
            }
            escribirColor(out, celda.getFondo());
            out.writeByte(celda.getAlineacion());

            String texto = celda.getTexto();
            escribirCadena(out, texto);

            List<Run> runs = celda.getRuns();
            out.writeInt(runs.size());
            for (Run run : runs) {
                escribirRun(out, run, texto.length());
            }
        }

        private static void escribirRun(DataOutputStream out, Run run,
            int longitudTexto) throws IOException {

        if (run == null) {
            throw new IOException("Hay un run null en una celda");
        }
        
        int inicio = run.getInicio();
        int longitud = run.getLongitud();
        if (inicio < 0 || longitud < 0
                || inicio > longitudTexto
                || longitud > longitudTexto - inicio) {
            throw new IOException("Run fuera del texto de la celda");
        }
        
        int banderas = run.getBanderas();
        if ((banderas & ~0x0F) != 0) {
            throw new IOException("Banderas de estilo no permitidas");
        }
        
        short tamano = run.getTamano();
        if (tamano < 6 || tamano > 200) {
            throw new IOException("Tamano de fuente fuera de rango");
        }

        out.writeInt(inicio);
        out.writeInt(longitud);
        escribirCadena(out, run.getFuente());
        out.writeShort(tamano);
        out.writeByte(banderas);

        escribirRGB(out, run.getRojo(), run.getVerde(), run.getAzul());
    }

    public static List<TablaEdt> deserializar(byte[] datos) throws IOException {
        List<TablaEdt> tablas = new ArrayList<TablaEdt>();
        if (datos == null || datos.length < 2) {
            throw new EOFException("La seccion de tablas esta incompleta");
        }

        DataInputStream in = new DataInputStream(new ByteArrayInputStream(datos));

        short cantidad = in.readShort();
        if (cantidad < 0 || cantidad > MAX_TABLAS) {
            throw new IOException("Numero de tablas fuera de rango: " + cantidad);
        }

        for (int i = 0; i < cantidad; i++) {
            tablas.add(leerTabla(in));
        }
        return tablas;
    }

    private static TablaEdt leerTabla(DataInputStream in) throws IOException {
        int posicion = in.readInt();
        short filas = in.readShort();
        short columnas = in.readShort();

        if (posicion < 0) {
            throw new IOException("Posicion de tabla negativa: " + posicion);
        }
        if (filas < 1 || filas > TablaEdt.MAX_FILAS) {
            throw new IOException("Filas fuera de rango: " + filas);
        }
        if (columnas < 1 || columnas > TablaEdt.MAX_COLUMNAS) {
            throw new IOException("Columnas fuera de rango: " + columnas);
        }
        if (in.available() < columnas * 2 + filas * columnas * 12) {
            throw new EOFException("Tabla incompleta");
        }
        TablaEdt tabla = new TablaEdt(posicion, filas, columnas);

        for (int c = 0; c < columnas; c++) {
            short ancho = in.readShort();
            if (ancho < 0 || ancho > 600) {
                throw new IOException("Ancho de columna fuera de rango al leer: " + ancho);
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

    private static Celda leerCelda(DataInputStream in) throws IOException {
        Celda celda = new Celda();

        celda.setFondo(leerColor(in));
        byte alineacion = in.readByte();

        if (alineacion < 0 || alineacion > 3) {
            throw new IOException("Alineacion fuera de rango");
        }

        celda.setAlineacion(alineacion);

        String texto = leerCadena(in);
        celda.setTexto(texto);

        int numeroRuns = in.readInt();
        if (numeroRuns < 0 || numeroRuns > in.available() / BYTES_MINIMOS_POR_RUN) {
            throw new IOException("Numero de runs absurdo en una celda: " + numeroRuns);
        }

        for (int i = 0; i < numeroRuns; i++) {
            celda.agregarRun(leerRun(in, texto.length()));
        }
        return celda;
    }

    private static Run leerRun(DataInputStream in, int longitudTexto) throws IOException {
        int inicio = in.readInt();
        int longitud = in.readInt();
        if (inicio < 0 || longitud < 0
                || inicio > longitudTexto
                || longitud > longitudTexto - inicio) {
            throw new IOException("Run fuera del texto de la celda");
        }

        String fuente = leerCadena(in);
        short tamano = in.readShort();
        if (tamano < 6 || tamano > 200) {
            throw new IOException("Tamano de fuente fuera de rango");
        }

        int banderas = in.readUnsignedByte();
        if ((banderas & ~0x0F) != 0) {
            throw new IOException("Banderas no permitidas al leer");
        }

        int rojo = in.readUnsignedByte();
        int verde = in.readUnsignedByte();
        int azul = in.readUnsignedByte();
        return new Run(inicio, longitud, fuente, tamano,
                banderas, rojo, verde, azul);
    }

    private static void escribirCadena(DataOutputStream out, String texto) throws IOException {
        String valor = (texto == null) ? "" : texto;
        byte[] bytes = valor.getBytes(StandardCharsets.UTF_8);
        if (bytes.length > MAX_CADENA) {
            throw new IOException("String demasiado grande: " + bytes.length + " bytes");
        }
        out.writeInt(bytes.length);
        out.write(bytes);
    }

    private static String leerCadena(DataInputStream in) throws IOException {
        int longitud = in.readInt();
        if (longitud < 0 || longitud > MAX_CADENA) {
            throw new IOException("Longitud de string invalida: " + longitud);
        }
        if (longitud > in.available()) {
            throw new EOFException("Faltan bytes para leer el string");
        }
        byte[] bytes = new byte[longitud];
        in.readFully(bytes);
        return new String(bytes, StandardCharsets.UTF_8);
    }

    private static void escribirColor(DataOutputStream out, Color color) throws IOException {
        Color c = (color == null) ? Color.BLACK : color;
        out.writeByte(c.getRed());
        out.writeByte(c.getGreen());
        out.writeByte(c.getBlue());
    }

    private static Color leerColor(DataInputStream in) throws IOException {
        int r = in.readUnsignedByte();
        int g = in.readUnsignedByte();
        int b = in.readUnsignedByte();
        return new Color(r, g, b);
    }
    private static void escribirRGB(DataOutputStream out,
        int rojo, int verde, int azul) throws IOException {

    if (rojo < 0 || rojo > 255
            || verde < 0 || verde > 255
            || azul < 0 || azul > 255) {
        throw new IOException("Color RGB fuera de rango");
    }

    out.writeByte(rojo);
    out.writeByte(verde);
    out.writeByte(azul);
}
}
