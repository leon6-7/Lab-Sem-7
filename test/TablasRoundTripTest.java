import java.awt.Color;
import lab.sem.pkg7.Celda;
import lab.sem.pkg7.IO.RunHelper;
import lab.sem.pkg7.IO.SeccionTablas;
import lab.sem.pkg7.TablaEdt;
import lab.sem.pkg7.editor.Run;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;








public class TablasRoundTripTest {

    @Test
    public void idaYVueltaConFormatoDentroDeCeldas() throws Exception {
        TablaEdt original = tablaDeEjemplo();

        byte[] bytes1 = SeccionTablas.serializar(Arrays.asList(original));
        List<TablaEdt> leidas = SeccionTablas.deserializar(bytes1);
        byte[] bytes2 = SeccionTablas.serializar(leidas);

        assertEquals(1, leidas.size());
        assertTrue(mismaTabla(original, leidas.get(0)));
        assertArrayEquals(bytes1, bytes2, "Guardar-Abrir-Guardar debe dar los mismos bytes");
    }

    @Test
    public void caracteresEspecialesYDosRuns() throws Exception {
        TablaEdt tabla = new TablaEdt(0, 1, 1);
        Celda celda = tabla.getCelda(0, 0);

        String texto = "Áñez 😀 café";
        celda.setTexto(texto);
        celda.setFondo(new Color(255, 240, 200));
        celda.setAlineacion((byte) 1);
        celda.agregarRun(RunHelper.crear(0, 5, "Arial", 16, 3,
                Color.RED, Color.YELLOW));
        celda.agregarRun(RunHelper.crear(5, texto.length() - 5, "Calibri", 12,
                4, Color.BLUE, Color.WHITE));

        byte[] bytes = SeccionTablas.serializar(Arrays.asList(tabla));
        TablaEdt leida = SeccionTablas.deserializar(bytes).get(0);

        assertTrue(mismaTabla(tabla, leida));
        assertEquals(texto, leida.getCelda(0, 0).getTexto());
        assertEquals(2, leida.getCelda(0, 0).getRuns().size());
    }

    @Test
    public void agregarYQuitarFilasYColumnas() throws Exception {
        TablaEdt tabla = new TablaEdt(3, 2, 2);
        tabla.getCelda(0, 0).setTexto("A");
        tabla.getCelda(1, 1).setTexto("B");
        tabla.setAncho(0, 150);

        tabla.agregarFila();
        tabla.agregarColumna();
        assertEquals(3, tabla.getFilas());
        assertEquals(3, tabla.getColumnas());

        tabla.eliminarFila(1);
        tabla.eliminarColumna(1);
        assertEquals(2, tabla.getFilas());
        assertEquals(2, tabla.getColumnas());
        assertEquals(150, tabla.getAncho(0));

        byte[] bytes = SeccionTablas.serializar(Arrays.asList(tabla));
        assertTrue(mismaTabla(tabla, SeccionTablas.deserializar(bytes).get(0)));
    }

    @Test
    public void tablaVaciaTambienFunciona() throws Exception {
        TablaEdt tabla = new TablaEdt(0, 1, 1);
        byte[] bytes = SeccionTablas.serializar(Arrays.asList(tabla));
        List<TablaEdt> leidas = SeccionTablas.deserializar(bytes);

        assertEquals(1, leidas.size());
        assertEquals("", leidas.get(0).getCelda(0, 0).getTexto());
        assertEquals(0, leidas.get(0).getCelda(0, 0).getRuns().size());
    }

    @Test
    public void limitesDelEnunciado() throws Exception {
        assertThrows(IllegalArgumentException.class, () -> new TablaEdt(0, 51, 2));
        assertThrows(IllegalArgumentException.class, () -> new TablaEdt(0, 2, 21));
        assertThrows(IllegalArgumentException.class, () -> new TablaEdt(0, 0, 2));
    }

    @Test
    public void seccionTruncadaDaError() throws Exception {
        TablaEdt tabla = tablaDeEjemplo();
        byte[] bytes = SeccionTablas.serializar(Arrays.asList(tabla));
        byte[] cortado = Arrays.copyOf(bytes, bytes.length / 2);

        assertThrows(Exception.class, () -> SeccionTablas.deserializar(cortado));
    }

    
    
    

    private TablaEdt tablaDeEjemplo() {
        TablaEdt tabla = new TablaEdt(7, 2, 3);
        tabla.setAncho(0, 120);
        tabla.setAncho(1, 90);
        tabla.setAncho(2, 140);

        Celda c00 = tabla.getCelda(0, 0);
        c00.setTexto("Producto");
        c00.setFondo(Color.YELLOW);
        c00.setAlineacion((byte) 1);
        c00.agregarRun(RunHelper.crear(0, 8, "Arial", 14, 1,
                new Color(10, 20, 30), Color.WHITE));

        Celda c01 = tabla.getCelda(0, 1);
        c01.setTexto("Precio");
        c01.agregarRun(RunHelper.crear(0, 6, "Arial", 12, 0,
                Color.BLACK, Color.WHITE));

        Celda c11 = tabla.getCelda(1, 1);
        c11.setTexto("12,50");
        c11.setFondo(new Color(230, 230, 230));
        c11.setAlineacion((byte) 2);
        c11.agregarRun(RunHelper.crear(0, 5, "Courier New", 11, 4,
                new Color(0, 100, 0), Color.WHITE));

        return tabla;
    }

    private boolean mismaTabla(TablaEdt a, TablaEdt b) {
        if (a.getPosicion() != b.getPosicion()
                || a.getFilas() != b.getFilas()
                || a.getColumnas() != b.getColumnas()) {
            return false;
        }
        for (int c = 0; c < a.getColumnas(); c++) {
            if (a.getAncho(c) != b.getAncho(c)) {
                return false;
            }
        }
        for (int f = 0; f < a.getFilas(); f++) {
            for (int c = 0; c < a.getColumnas(); c++) {
                if (!mismaCelda(a.getCelda(f, c), b.getCelda(f, c))) {
                    return false;
                }
            }
        }
        return true;
    }

    private boolean mismaCelda(Celda a, Celda b) {
        if (!a.getTexto().equals(b.getTexto())
                || !a.getFondo().equals(b.getFondo())
                || a.getAlineacion() != b.getAlineacion()
                || a.getRuns().size() != b.getRuns().size()) {
            return false;
        }
        for (int i = 0; i < a.getRuns().size(); i++) {
            if (!mismoRun(a.getRuns().get(i), b.getRuns().get(i))) {
                return false;
            }
        }
        return true;
    }

    private boolean mismoRun(Run a, Run b) {
        return a.getInicio() == b.getInicio()
                && a.getLongitud() == b.getLongitud()
                && a.getFuente().equals(b.getFuente())
                && a.getTamano() == b.getTamano()
                && a.getBanderas() == b.getBanderas()
                && RunHelper.color(a).equals(RunHelper.color(b))
                && RunHelper.resaltado(a).equals(RunHelper.resaltado(b));
    }
}
