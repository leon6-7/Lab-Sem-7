/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package lab.sem.pkg7;

import java.awt.Color;
import java.io.File;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.zip.CRC32;
import lab.sem.pkg7.IO.ConstantesEdt;
import lab.sem.pkg7.IO.EdtWriter;
import lab.sem.pkg7.IO.RunHelper;
import lab.sem.pkg7.editor.DocumentoEdt;
import lab.sem.pkg7.editor.EstiloCaracter;
import lab.sem.pkg7.editor.Parrafo;
import lab.sem.pkg7.editor.Run;

/**
 *
 * @author marlo
 */
public class ConstructorMuestras {

    public static final long FECHA_FIJA = 1764316800000L;
    public static final int OFFSET_FECHA_MOD = 15;
    public static final String CARPETA_MUESTRAS = "muestras";
    public static final String CARPETA_DANADOS = "muestras/dañados";

    private ConstructorMuestras() {
    }

    private static DocumentoEdt documentoBase(String autor, String titulo, String texto) {
        DocumentoEdt d = new DocumentoEdt();
        d.setCreacion(FECHA_FIJA);
        d.setModificacion(FECHA_FIJA);
        d.setAutor(autor);
        d.setTitulo(titulo);
        d.setTexto(texto);
        d.getParrafos().clear();
        return d;
    }

    private static Parrafo parrafo(int inicio, int alineacion, float interlineado) {
        Parrafo p = new Parrafo(inicio);
        p.setAlineacion(alineacion);
        p.setInterlineado(interlineado);
        return p;
    }

    public static DocumentoEdt crearEjemplo1() {
        String linea1 = "Hola mundo";
        String linea2 = "Este es un ejemplo del editor EDT.";
        DocumentoEdt d = documentoBase("Equipo 4", "Ejemplo 1", linea1 + "\n" + linea2);

        int inicio2 = linea1.length() + 1;
        d.getRuns().add(RunHelper.crear(0, 4, "Arial", 16, EstiloCaracter.NEGRITA, Color.RED, null));
        d.getRuns().add(RunHelper.crear(4, inicio2 - 4, "Arial", 12, 0, Color.BLACK, null));
        d.getRuns().add(RunHelper.crear(inicio2, linea2.length(), "Times New Roman", 14,
                EstiloCaracter.CURSIVA | EstiloCaracter.SUBRAYADO, Color.BLUE, null));

        d.getParrafos().add(parrafo(0, Parrafo.CENTRO, 1.0f));
        d.getParrafos().add(parrafo(inicio2, Parrafo.IZQUIERDA, 1.0f));
        return d;
    }

    public static DocumentoEdt crearEjemplo2() {
        StringBuilder sb = new StringBuilder();
        DocumentoEdt d = documentoBase("José Peña", "Caracteres especiales áéíóú ñ 😀", "");
        for (int i = 0; i < 5; i++) {
            d.getParrafos().add(parrafo(sb.length(), Parrafo.JUSTIFICADO, 1.5f));
            sb.append("Línea ").append(i).append(": año, niño, corazón 😀 ¿qué tal? ¡bien!\n");
        }
        d.getParrafos().add(parrafo(sb.length(), Parrafo.IZQUIERDA, 1.0f));
        d.setTexto(sb.toString());

        int banderas = EstiloCaracter.unir(true, true, true, true);
        d.getRuns().add(RunHelper.crear(0, sb.length(), "Arial", 12, banderas, new Color(0, 128, 0), null));
        return d;
    }

    public static DocumentoEdt crearDocumentoConTabla() {
        String antes = "Notas del parcial:\n";
        String despues = "\nFin.";
        DocumentoEdt d = documentoBase("Equipo 4", "Documento con tabla",
                antes + TablaEdt.MARCADOR + despues);
        d.getRuns().add(RunHelper.crear(0, d.getTexto().length(), "Arial", 12, 0, Color.BLACK, null));
        d.getParrafos().add(parrafo(0, Parrafo.IZQUIERDA, 1.0f));
        d.getParrafos().add(parrafo(antes.length(), Parrafo.IZQUIERDA, 1.0f));
        d.getParrafos().add(parrafo(antes.length() + 2, Parrafo.IZQUIERDA, 1.0f));

        TablaEdt t = new TablaEdt(antes.length(), 2, 2);
        String[][] datos = {{"Nombre", "Nota"}, {"Ana", "95"}};
        for (int f = 0; f < 2; f++) {
            for (int c = 0; c < 2; c++) {
                Celda celda = new Celda(datos[f][c]);
                int banderas = f == 0 ? EstiloCaracter.NEGRITA : 0;
                celda.agregarRun(RunHelper.crear(0, datos[f][c].length(), "Arial", 12, banderas, Color.BLACK, null));
                t.setCelda(f, c, celda);
            }
        }
        d.getTablas().add(t);
        return d;
    }

    public static byte[] bytesDe(DocumentoEdt d) throws Exception {
        File temporal = File.createTempFile("muestra", ".edt");
        try {
            EdtWriter.guardar(temporal, d);
            return Files.readAllBytes(temporal.toPath());
        } finally {
            temporal.delete();
        }
    }

    public static boolean igualesSinFechaMod(byte[] a, byte[] b) {
        if (a.length != b.length) {
            return false;
        }
        byte[] a2 = a.clone();
        byte[] b2 = b.clone();
        Arrays.fill(a2, OFFSET_FECHA_MOD, OFFSET_FECHA_MOD + 8, (byte) 0);
        Arrays.fill(b2, OFFSET_FECHA_MOD, OFFSET_FECHA_MOD + 8, (byte) 0);
        return Arrays.equals(a2, b2);
    }

    public static void recalcularCrc(byte[] b) {
        CRC32 crc = new CRC32();
        crc.update(b, ConstantesEdt.CABECERA, b.length - ConstantesEdt.PIE - ConstantesEdt.CABECERA);
        ByteBuffer.wrap(b).putInt(b.length - ConstantesEdt.PIE, (int) crc.getValue());
    }

    public static int offsetSeccion(byte[] b, int tipo) {
        ByteBuffer bb = ByteBuffer.wrap(b);
        int n = bb.getShort(23);
        for (int i = 0; i < n; i++) {
            int base = ConstantesEdt.CABECERA + i * ConstantesEdt.ENTRADA_INDICE;
            if ((b[base] & 0xFF) == tipo) {
                return (int) bb.getLong(base + 1);
            }
        }
        return -1;
    }

    public static void main(String[] args) throws Exception {
        File dir = new File(CARPETA_MUESTRAS);
        File danados = new File(CARPETA_DANADOS);
        danados.mkdirs();

        File archivo1 = new File(dir, "ejemplo1.edt");
        EdtWriter.guardar(archivo1, crearEjemplo1());
        EdtWriter.guardar(new File(dir, "ejemplo2.edt"), crearEjemplo2());
        byte[] ej1 = Files.readAllBytes(archivo1.toPath());
        byte[] conTabla = bytesDe(crearDocumentoConTabla());
        Files.write(new File(dir, "ejemplo_tablas.edt").toPath(), conTabla);

        Files.write(new File(danados, "truncado.edt").toPath(), Arrays.copyOf(ej1, ej1.length / 2));

        byte[] alterado = ej1.clone();
        alterado[offsetSeccion(alterado, ConstantesEdt.TEXTO) + 4] = (byte) 'J';
        Files.write(new File(danados, "byte_alterado.edt").toPath(), alterado);

        Files.write(new File(danados, "extension_cambiada.txt").toPath(), ej1);

        byte[] magic = ej1.clone();
        magic[0] = 'X';
        magic[1] = 'Y';
        magic[2] = 'Z';
        Files.write(new File(danados, "magic_falso.edt").toPath(), magic);

        byte[] version = ej1.clone();
        ByteBuffer.wrap(version).putShort(4, (short) 2);
        Files.write(new File(danados, "version2.edt").toPath(), version);

        byte[] absurda = conTabla.clone();
        int offTablas = offsetSeccion(absurda, ConstantesEdt.TABLAS);
        ByteBuffer.wrap(absurda).putShort(offTablas + 2 + 4, (short) 999);
        recalcularCrc(absurda);
        Files.write(new File(danados, "tabla_absurda.edt").toPath(), absurda);

        System.out.println("Muestras generadas en " + dir.getAbsolutePath());
    }
}
