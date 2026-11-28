/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package lab.sem.pkg7;

import java.awt.Color;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import lab.sem.pkg7.Exceptions.CampoInvalidoException;
import lab.sem.pkg7.IO.ConstantesEdt;
import lab.sem.pkg7.IO.RunHelper;
import lab.sem.pkg7.IO.ValidadorRangos;
import lab.sem.pkg7.editor.EstiloCaracter;
import lab.sem.pkg7.editor.Run;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 *
 * @author marlo
 */
public class EstiloTest {

    @Test
    public void lasDieciseisCombinacionesSeArmanBien() {
        for (int b = 0; b < 16; b++) {
            boolean negrita = (b & 1) != 0;
            boolean cursiva = (b & 2) != 0;
            boolean subrayado = (b & 4) != 0;
            boolean tachado = (b & 8) != 0;

            int banderas = EstiloCaracter.unir(negrita, cursiva, subrayado, tachado);

            assertEquals(b, banderas, "combinacion " + b);
            assertEquals(negrita, EstiloCaracter.tiene(banderas, EstiloCaracter.NEGRITA));
            assertEquals(cursiva, EstiloCaracter.tiene(banderas, EstiloCaracter.CURSIVA));
            assertEquals(subrayado, EstiloCaracter.tiene(banderas, EstiloCaracter.SUBRAYADO));
            assertEquals(tachado, EstiloCaracter.tiene(banderas, EstiloCaracter.TACHADO));
        }
    }

    @Test
    public void lasDieciseisCombinacionesIdaYVueltaEnUnByte() throws Exception {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        DataOutputStream out = new DataOutputStream(bytes);
        for (int b = 0; b < 16; b++) {
            out.writeByte(b);
        }
        out.flush();
        assertEquals(16, bytes.size());

        DataInputStream in = new DataInputStream(new ByteArrayInputStream(bytes.toByteArray()));
        for (int b = 0; b < 16; b++) {
            int leido = in.readUnsignedByte();
            assertEquals(b, leido);
            final int valor = leido;
            assertDoesNotThrow(() -> ValidadorRangos.banderas(valor, ConstantesEdt.BANDERAS_ESTILO));
        }
    }

    @Test
    public void bitsNoDefinidosSonInvalidos() {
        for (int b = 16; b < 256; b++) {
            final int valor = b;
            assertThrows(CampoInvalidoException.class,
                    () -> ValidadorRangos.banderas(valor, ConstantesEdt.BANDERAS_ESTILO),
                    "deberia fallar con " + b);
        }
    }

    @Test
    public void ponerYQuitarUnBit() {
        int b = 0;
        b = EstiloCaracter.poner(b, EstiloCaracter.NEGRITA, true);
        b = EstiloCaracter.poner(b, EstiloCaracter.TACHADO, true);
        assertEquals(EstiloCaracter.NEGRITA | EstiloCaracter.TACHADO, b);

        b = EstiloCaracter.poner(b, EstiloCaracter.NEGRITA, false);
        assertEquals(EstiloCaracter.TACHADO, b);
        assertFalse(EstiloCaracter.tiene(b, EstiloCaracter.NEGRITA));

        b = EstiloCaracter.poner(b, EstiloCaracter.TACHADO, true);
        assertEquals(EstiloCaracter.TACHADO, b);
    }

    @Test
    public void todoCombinadoEnElMismoRun() {
        int banderas = EstiloCaracter.unir(true, true, true, true);
        Run run = RunHelper.crear(0, 5, "Arial", 16, banderas, Color.RED, Color.YELLOW);

        assertEquals("Arial", run.getFuente());
        assertEquals(16, run.getTamano());
        assertEquals(15, run.getBanderas());
        assertEquals(Color.RED, RunHelper.color(run));
        assertTrue(run.isResaltado());
        assertEquals(Color.YELLOW, RunHelper.resaltado(run));
    }

    @Test
    public void sinResaltadoQuedaBlanco() {
        Run run = RunHelper.crear(0, 3, "Arial", 12, 0, Color.BLACK, null);

        assertFalse(run.isResaltado());
        assertEquals(Color.WHITE, RunHelper.resaltado(run));
        assertEquals(Color.BLACK, RunHelper.color(run));
    }
}
