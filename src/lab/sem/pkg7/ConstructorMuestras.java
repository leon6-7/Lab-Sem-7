/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package lab.sem.pkg7;

/**
 *
 * @author marlo
 */
import lab.sem.pkg7.IO.ConstantesEdt;
import lab.sem.pkg7.IO.EdtWriter;
import lab.sem.pkg7.model.Celda;
import lab.sem.pkg7.model.DocumentoEdt;
import lab.sem.pkg7.model.EstiloCaracter;
import lab.sem.pkg7.model.Parrafo;
import lab.sem.pkg7.model.Run;
import lab.sem.pkg7.model.TablaEdt;
import java.io.File;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.zip.CRC32;
public class ConstructorMuestras {
    public static final long FECHA_FIJA = 1764316800000L;
    public static final int NEGRO = 0x000000;
    public static final int ROJO = 0xFF0000;
    public static final int AZUL = 0x0000FF;
    public static final int VERDE = 0x008000;
    public static final int AMARILLO = 0xFFFF00;
    public static final String CARPETA_DANADOS = "muestras/dañados";
    public static DocumentoEdt crearEjemplo1() {
        DocumentoEdt d = new DocumentoEdt();
        d.setFechaCreacion(FECHA_FIJA);
        d.setAutor("Equipo 4");
        d.setTitulo("Ejemplo 1");
        String linea1 = "Hola mundo";
        String linea2 = "Este es un ejemplo del editor EDT.";
        d.setTexto(linea1 + "\n" + linea2);
        d.agregarRun(new Run(0, 4, "Arial", 16, EstiloCaracter.NEGRITA, ROJO));
        d.agregarRun(new Run(4, 7, "Arial", 12, 0, NEGRO));
        d.agregarRun(new Run(11, linea2.length(), "Times New Roman", 14,
                EstiloCaracter.CURSIVA | EstiloCaracter.SUBRAYADO, AZUL, AMARILLO));
        d.agregarParrafo(new Parrafo(0, Parrafo.CENTRO, 0f, 0));
        d.agregarParrafo(new Parrafo(11, Parrafo.IZQUIERDA, 0f, 0));
        return d;
    }

    public static DocumentoEdt crearEjemplo2() {
        DocumentoEdt d = new DocumentoEdt();
        d.setFechaCreacion(FECHA_FIJA);
        d.setAutor("José Peña");
        d.setTitulo("Caracteres especiales áéíóú ñ \uD83D\uDE00");
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 5; i++) {
            // un parrafo por linea (igual que lo guarda JTextPane)
            d.agregarParrafo(new Parrafo(sb.length(), Parrafo.JUSTIFICADO, 1.5f, 0));
            sb.append("Línea ").append(i).append(": año, niño, corazón \uD83D\uDE00 ¿qué tal? ¡bien!\n");
        }
        d.agregarParrafo(new Parrafo(sb.length(), Parrafo.IZQUIERDA, 0f, 0));
        d.setTexto(sb.toString());
        d.agregarRun(new Run(0, sb.length(), "Arial", 12, EstiloCaracter.TACHADO, VERDE));
        return d;
    }
    public static DocumentoEdt crearEjemploTablas() {
        DocumentoEdt d = new DocumentoEdt();
        d.setFechaCreacion(FECHA_FIJA);
        d.setAutor("Equipo 4");
        d.setTitulo("Ejemplo con tabla");
        String antes = "Notas del parcial:\n";
        String despues = "\nFin.";
        d.setTexto(antes + "\uFFFC" + despues);
        d.agregarRun(new Run(0, d.getTexto().length(), "Arial", 12, 0, NEGRO));
        d.agregarParrafo(new Parrafo(0, 0, 0f, 0));
        d.agregarParrafo(new Parrafo(antes.length(), 0, 0f, 0));
        d.agregarParrafo(new Parrafo(antes.length() + 2, 0, 0f, 0));

        TablaEdt t = new TablaEdt(antes.length(), 2, 3);
        String[][] datos = {{"Nombre", "Nota", "Estado"}, {"Ana", "95", "Aprobado"}};
        for (int f = 0; f < 2; f++) {
            for (int c = 0; c < 3; c++) {
                Celda celda = new Celda(datos[f][c]);
                int band = f == 0 ? EstiloCaracter.NEGRITA : 0;
                int color = (f == 1 && c == 2) ? VERDE : NEGRO;
                celda.getRuns().add(new Run(0, datos[f][c].length(), "Arial", 12, band, color));
                if (f == 0) celda.setColorFondo(0xDDDDDD);
                t.setCelda(f, c, celda);
            }
        }
        t.setAncho(0, 150);
        d.agregarTabla(t);
        return d;
    }
    public static boolean igualesSinFechaMod(byte[] a, byte[] b) {
        if (a.length != b.length) return false;
        byte[] a2 = a.clone();
        byte[] b2 = b.clone();
        int ini = ConstantesEdt.OFFSET_FECHA_MOD;
        Arrays.fill(a2, ini, ini + 8, (byte) 0);
        Arrays.fill(b2, ini, ini + 8, (byte) 0);
        return Arrays.equals(a2, b2);
    }
    public static void recalcularCrc(byte[] b) {
        CRC32 crc = new CRC32();
        crc.update(b, ConstantesEdt.TAM_CABECERA, b.length - 4 - ConstantesEdt.TAM_CABECERA);
        ByteBuffer.wrap(b).putInt(b.length - 4, (int) crc.getValue());
    }
    public static int offsetSeccion(byte[] b, int tipo) {
        ByteBuffer bb = ByteBuffer.wrap(b);
        int n = bb.getShort(23);
        for (int i = 0; i < n; i++) {
            int base = ConstantesEdt.TAM_CABECERA + i * ConstantesEdt.TAM_ENTRADA_INDICE;
            if ((b[base] & 0xFF) == tipo) {
                return (int) bb.getLong(base + 1);
            }
        }
        return -1;
    }

    public static void main(String[] args) throws Exception {
        File dir = new File("muestras");
        File danados = new File(CARPETA_DANADOS);
        danados.mkdirs();

        byte[] ej1 = EdtWriter.escribirBytes(crearEjemplo1(), FECHA_FIJA);
        byte[] ej2 = EdtWriter.escribirBytes(crearEjemplo2(), FECHA_FIJA);
        byte[] ejT = EdtWriter.escribirBytes(crearEjemploTablas(), FECHA_FIJA);
        Files.write(new File(dir, "ejemplo1.edt").toPath(), ej1);
        Files.write(new File(dir, "ejemplo2.edt").toPath(), ej2);
        Files.write(new File(dir, "ejemplo_tablas.edt").toPath(), ejT);
        Files.write(new File(danados, "truncado.edt").toPath(), Arrays.copyOf(ej1, ej1.length / 2));
        byte[] alterado = ej1.clone();
        alterado[offsetSeccion(alterado, ConstantesEdt.SEC_TEXTO) + 4] = (byte) 'J';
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
        byte[] absurda = ejT.clone();
        int offTablas = offsetSeccion(absurda, ConstantesEdt.SEC_TABLAS);
        ByteBuffer.wrap(absurda).putShort(offTablas + 2 + 4, (short) 999); // n(2) + posicion(4)
        recalcularCrc(absurda);
        Files.write(new File(danados, "tabla_absurda.edt").toPath(), absurda);
        System.out.println("Muestras generadas en " + dir.getAbsolutePath());
    }
}
