/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package lab.sem.pkg7;

import java.io.File;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Random;
import lab.sem.pkg7.Exceptions.ArchivoCorruptoException;
import lab.sem.pkg7.Exceptions.ArchivoNoEncontradoException;
import lab.sem.pkg7.Exceptions.ArchivoTruncadoException;
import lab.sem.pkg7.Exceptions.CampoInvalidoException;
import lab.sem.pkg7.Exceptions.EdtException;
import lab.sem.pkg7.Exceptions.ExtensionInvalidaException;
import lab.sem.pkg7.Exceptions.FormatoInvalidoException;
import lab.sem.pkg7.Exceptions.VersionNoSoportadaException;
import lab.sem.pkg7.IO.ConstantesEdt;
import lab.sem.pkg7.IO.EdtReader;
import lab.sem.pkg7.IO.EdtWriter;
import lab.sem.pkg7.editor.DocumentoEdt;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

/**
 *
 * @author marlo
 */
public class EdErroresTest {

    private static final File DANADOS = new File(ConstructorMuestras.CARPETA_DANADOS);

    @TempDir
    Path carpeta;

    private File archivoCon(byte[] bytes) throws Exception {
        File f = carpeta.resolve("prueba" + System.nanoTime() + ".edt").toFile();
        Files.write(f.toPath(), bytes);
        return f;
    }

    private byte[] ejemplo1() throws Exception {
        return ConstructorMuestras.bytesDe(ConstructorMuestras.crearEjemplo1());
    }

    @Test
    public void archivoNoExiste() {
        assertThrows(ArchivoNoEncontradoException.class,
                () -> EdtReader.abrir(new File("no_existe_123.edt")));
    }

    @Test
    public void extensionCambiada() {
        assertThrows(ExtensionInvalidaException.class,
                () -> EdtReader.abrir(new File(DANADOS, "extension_cambiada.txt")));
    }

    @Test
    public void guardarConExtensionMala() {
        File malo = carpeta.resolve("documento.txt").toFile();
        assertThrows(ExtensionInvalidaException.class,
                () -> EdtWriter.guardar(malo, new DocumentoEdt()));
    }

    @Test
    public void magicFalso() {
        EdtException e = assertThrows(FormatoInvalidoException.class,
                () -> EdtReader.abrir(new File(DANADOS, "magic_falso.edt")));
        assertEquals("No es un archivo EDT", e.getMessage());
    }

    @Test
    public void versionNoSoportada() {
        EdtException e = assertThrows(VersionNoSoportadaException.class,
                () -> EdtReader.abrir(new File(DANADOS, "version2.edt")));
        assertTrue(e.getMessage().contains("2"), "el mensaje debe decir la version encontrada");
    }

    @Test
    public void truncadoALaMitad() {
        assertThrows(ArchivoTruncadoException.class,
                () -> EdtReader.abrir(new File(DANADOS, "truncado.edt")));
    }

    @Test
    public void truncadoEnLaCabecera() throws Exception {
        File f = archivoCon(Arrays.copyOf(ejemplo1(), 10));
        assertThrows(ArchivoTruncadoException.class, () -> EdtReader.abrir(f));
    }

    @Test
    public void archivoVacio() throws Exception {
        File f = archivoCon(new byte[0]);
        assertThrows(ArchivoTruncadoException.class, () -> EdtReader.abrir(f));
    }

    @Test
    public void byteAlteradoDaCrcMalo() {
        assertThrows(ArchivoCorruptoException.class,
                () -> EdtReader.abrir(new File(DANADOS, "byte_alterado.edt")));
    }

    @Test
    public void recuperacionParcialDelTexto() throws Exception {
        DocumentoEdt d = EdtReader.recuperarTexto(new File(DANADOS, "byte_alterado.edt"));
        assertTrue(d.getTexto().startsWith("Jola"));
    }

    @Test
    public void numeroDeSeccionesAbsurdo() throws Exception {
        byte[] b = ejemplo1();
        ByteBuffer.wrap(b).putShort(23, (short) 500);
        File f = archivoCon(b);
        assertThrows(CampoInvalidoException.class, () -> EdtReader.abrir(f));
    }

    @Test
    public void cantidadDeRunsAbsurdaConCrcValido() throws Exception {
        byte[] b = ejemplo1();
        int off = ConstructorMuestras.offsetSeccion(b, ConstantesEdt.ESTILOS);
        ByteBuffer.wrap(b).putInt(off, 2_000_000_000);
        ConstructorMuestras.recalcularCrc(b);
        File f = archivoCon(b);
        assertThrows(CampoInvalidoException.class, () -> EdtReader.abrir(f));
    }

    @Test
    public void longitudDeTextoNegativaConCrcValido() throws Exception {
        byte[] b = ejemplo1();
        int off = ConstructorMuestras.offsetSeccion(b, ConstantesEdt.TEXTO);
        ByteBuffer.wrap(b).putInt(off, -5);
        ConstructorMuestras.recalcularCrc(b);
        File f = archivoCon(b);
        assertThrows(CampoInvalidoException.class, () -> EdtReader.abrir(f));
    }

    @Test
    public void tablaAbsurdaSeRechaza() {
        assertThrows(CampoInvalidoException.class,
                () -> EdtReader.abrir(new File(DANADOS, "tabla_absurda.edt")));
    }

    @Test
    public void todasLasExcepcionesHeredanDeEdtException() {
        Class<?>[] clases = {ArchivoNoEncontradoException.class, ExtensionInvalidaException.class,
            FormatoInvalidoException.class, VersionNoSoportadaException.class, ArchivoTruncadoException.class,
            ArchivoCorruptoException.class, CampoInvalidoException.class};
        for (Class<?> c : clases) {
            assertTrue(EdtException.class.isAssignableFrom(c), c.getSimpleName());
        }
    }

    @Test
    public void basuraAlAzarSoloDaEdtException() throws Exception {
        byte[] base = ConstructorMuestras.bytesDe(ConstructorMuestras.crearDocumentoConTabla());
        Random rnd = new Random(42);
        for (int i = 0; i < 300; i++) {
            byte[] b = base.clone();
            int cambios = 1 + rnd.nextInt(5);
            for (int k = 0; k < cambios; k++) {
                b[rnd.nextInt(b.length)] = (byte) rnd.nextInt(256);
            }
            if (rnd.nextBoolean()) {
                b = Arrays.copyOf(b, rnd.nextInt(b.length + 1));
            } else {
                ConstructorMuestras.recalcularCrc(b);
            }
            File f = archivoCon(b);
            try {
                EdtReader.abrir(f);
            } catch (EdtException e) {
            } catch (Throwable t) {
                fail("Excepcion no controlada en la vuelta " + i + ": " + t);
            }
        }
    }
}
