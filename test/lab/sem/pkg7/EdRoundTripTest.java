/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package lab.sem.pkg7;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import lab.sem.pkg7.IO.ConstantesEdt;
import lab.sem.pkg7.IO.EdtReader;
import lab.sem.pkg7.IO.EdtWriter;
import lab.sem.pkg7.IO.MapaEstructura;
import lab.sem.pkg7.editor.DocumentoEdt;
import lab.sem.pkg7.editor.Parrafo;
import lab.sem.pkg7.editor.Run;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 *
 * @author marlo
 */
public class EdRoundTripTest {

    @TempDir
    Path carpeta;

    private DocumentoEdt idaYVuelta(DocumentoEdt original, String nombre) throws Exception {
        File archivo1 = carpeta.resolve(nombre + "1.edt").toFile();
        File archivo2 = carpeta.resolve(nombre + "2.edt").toFile();

        EdtWriter.guardar(archivo1, original);
        DocumentoEdt leido = EdtReader.abrir(archivo1);
        mismoDocumento(original, leido);

        EdtWriter.guardar(archivo2, leido);
        byte[] b1 = Files.readAllBytes(archivo1.toPath());
        byte[] b2 = Files.readAllBytes(archivo2.toPath());
        assertTrue(ConstructorMuestras.igualesSinFechaMod(b1, b2),
                "guardar-abrir-guardar debe dar los mismos bytes salvo la fecha de modificacion");
        return leido;
    }

    static void mismoDocumento(DocumentoEdt a, DocumentoEdt b) {
        assertEquals(a.getAutor(), b.getAutor());
        assertEquals(a.getTitulo(), b.getTitulo());
        assertEquals(a.getCreacion(), b.getCreacion());
        assertEquals(a.getTexto(), b.getTexto());

        assertEquals(a.getRuns().size(), b.getRuns().size(), "cantidad de runs");
        for (int i = 0; i < a.getRuns().size(); i++) {
            mismoRun(a.getRuns().get(i), b.getRuns().get(i));
        }

        assertEquals(a.getParrafos().size(), b.getParrafos().size(), "cantidad de parrafos");
        for (int i = 0; i < a.getParrafos().size(); i++) {
            Parrafo p = a.getParrafos().get(i);
            Parrafo q = b.getParrafos().get(i);
            assertEquals(p.getInicio(), q.getInicio());
            assertEquals(p.getAlineacion(), q.getAlineacion());
            assertEquals(p.getInterlineado(), q.getInterlineado());
            assertEquals(p.getLista(), q.getLista());
        }

        assertEquals(a.getTablas().size(), b.getTablas().size(), "cantidad de tablas");
        for (int t = 0; t < a.getTablas().size(); t++) {
            TablaEdt x = a.getTablas().get(t);
            TablaEdt y = b.getTablas().get(t);
            assertEquals(x.getPosicion(), y.getPosicion());
            assertEquals(x.getFilas(), y.getFilas());
            assertEquals(x.getColumnas(), y.getColumnas());
            for (int f = 0; f < x.getFilas(); f++) {
                for (int c = 0; c < x.getColumnas(); c++) {
                    assertEquals(x.getCelda(f, c).getTexto(), y.getCelda(f, c).getTexto());
                    assertEquals(x.getCelda(f, c).getRuns().size(), y.getCelda(f, c).getRuns().size());
                }
            }
        }
    }

    static void mismoRun(Run r, Run s) {
        assertEquals(r.getInicio(), s.getInicio());
        assertEquals(r.getLongitud(), s.getLongitud());
        assertEquals(r.getFuente(), s.getFuente());
        assertEquals(r.getTamano(), s.getTamano());
        assertEquals(r.getBanderas(), s.getBanderas());
        assertEquals(r.getRojo(), s.getRojo());
        assertEquals(r.getVerde(), s.getVerde());
        assertEquals(r.getAzul(), s.getAzul());
    }

    @Test
    public void ejemplo1() throws Exception {
        DocumentoEdt leido = idaYVuelta(ConstructorMuestras.crearEjemplo1(), "ejemplo1");
        assertEquals("Equipo 4", leido.getAutor());
        assertEquals(3, leido.getRuns().size());
        assertEquals(255, leido.getRuns().get(0).getRojo());
        assertEquals(16, leido.getRuns().get(0).getTamano());
    }

    @Test
    public void ejemplo2ConCaracteresEspeciales() throws Exception {
        DocumentoEdt leido = idaYVuelta(ConstructorMuestras.crearEjemplo2(), "ejemplo2");
        assertEquals("José Peña", leido.getAutor());
        assertEquals(6, leido.getParrafos().size());
        assertEquals(1.5f, leido.getParrafos().get(0).getInterlineado());
    }

    @Test
    public void documentoConTabla() throws Exception {
        DocumentoEdt leido = idaYVuelta(ConstructorMuestras.crearDocumentoConTabla(), "tabla");
        assertEquals(1, leido.getTablas().size());
        assertEquals("Nombre", leido.getTablas().get(0).getCelda(0, 0).getTexto());
    }

    @Test
    public void documentoVacio() throws Exception {
        DocumentoEdt vacio = new DocumentoEdt();
        DocumentoEdt leido = idaYVuelta(vacio, "vacio");
        assertEquals("", leido.getTexto());
        assertTrue(leido.getRuns().isEmpty());
    }

    @Test
    public void laFechaDeCreacionSeConservaYLaDeModificacionCambia() throws Exception {
        File archivo = carpeta.resolve("fechas.edt").toFile();
        DocumentoEdt d = ConstructorMuestras.crearEjemplo1();
        EdtWriter.guardar(archivo, d);
        DocumentoEdt primero = EdtReader.abrir(archivo);
        long modificacion1 = primero.getModificacion();

        Thread.sleep(20);
        EdtWriter.guardar(archivo, primero);
        DocumentoEdt segundo = EdtReader.abrir(archivo);

        assertEquals(ConstructorMuestras.FECHA_FIJA, segundo.getCreacion());
        assertNotEquals(modificacion1, segundo.getModificacion());
    }

    @Test
    public void cabeceraEIndice() throws Exception {
        byte[] b = ConstructorMuestras.bytesDe(ConstructorMuestras.crearEjemplo1());
        assertEquals(0x45, b[0]);
        assertEquals(0x44, b[1]);
        assertEquals(0x54, b[2]);
        assertEquals(0x00, b[3]);
        assertEquals(0, b[4]);
        assertEquals(1, b[5]);
        assertEquals(0, b[6]);

        int n = b[24];
        assertTrue(n >= 4 && n <= ConstantesEdt.MAX_SECCIONES);
        int primera = ConstantesEdt.CABECERA + n * ConstantesEdt.ENTRADA_INDICE;
        assertEquals(primera, ConstructorMuestras.offsetSeccion(b, ConstantesEdt.METADATOS));
    }

    @Test
    public void mapaEstructuraCubreTodoElArchivo() throws Exception {
        byte[] b = ConstructorMuestras.bytesDe(ConstructorMuestras.crearDocumentoConTabla());
        List<MapaEstructura.Rango> rangos = MapaEstructura.analizar(b);

        assertEquals(8, rangos.size());
        int esperado = 0;
        for (MapaEstructura.Rango r : rangos) {
            assertEquals(esperado, r.getInicio(), "hueco antes de " + r.getNombre());
            esperado = r.getFin();
        }
        assertEquals(b.length, esperado);
    }

    @Test
    public void mapaEstructuraNoFallaConArchivosDanados() throws Exception {
        File[] archivos = new File(ConstructorMuestras.CARPETA_DANADOS).listFiles();
        assertTrue(archivos != null && archivos.length > 0, "faltan los archivos de muestras/dañados");
        for (File f : archivos) {
            assertTrue(!MapaEstructura.analizar(Files.readAllBytes(f.toPath())).isEmpty());
        }
        assertTrue(!MapaEstructura.analizar(new byte[0]).isEmpty());
    }

    @Test
    public void lasMuestrasDelRepositorioAbren() throws Exception {
        mismoDocumento(ConstructorMuestras.crearEjemplo1(),
                EdtReader.abrir(new File(ConstructorMuestras.CARPETA_MUESTRAS, "ejemplo1.edt")));
        mismoDocumento(ConstructorMuestras.crearEjemplo2(),
                EdtReader.abrir(new File(ConstructorMuestras.CARPETA_MUESTRAS, "ejemplo2.edt")));
    }
}
