/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package lab.sem.pkg7;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.nio.charset.StandardCharsets;
import lab.sem.pkg7.Exceptions.ArchivoTruncadoException;
import lab.sem.pkg7.Exceptions.CampoInvalidoException;
import lab.sem.pkg7.IO.Cadenas;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 *
 * @author marlo
 */
public class CaracteresEspecialesTest {

    private static byte[] escribir(String texto) throws Exception {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        DataOutputStream out = new DataOutputStream(bytes);
        Cadenas.escribir(out, texto);
        out.flush();
        return bytes.toByteArray();
    }

    private static String leer(byte[] bytes) throws Exception {
        return Cadenas.leer(new DataInputStream(new ByteArrayInputStream(bytes)));
    }

    private static String idaYVuelta(String texto) throws Exception {
        byte[] b1 = escribir(texto);
        String leido = leer(b1);
        byte[] b2 = escribir(leido);
        assertArrayEquals(b1, b2, "guardar-abrir-guardar debe dar los mismos bytes");
        return leido;
    }

    @Test
    public void textoVacio() throws Exception {
        byte[] b = escribir("");
        assertArrayEquals(new byte[]{0, 0, 0, 0}, b);
        assertEquals("", leer(b));
    }

    @Test
    public void tildesYEnie() throws Exception {
        String texto = "Canción, ñandú, ÁÉÍÓÚ, pingüino, año";
        assertEquals(texto, idaYVuelta(texto));
    }

    @Test
    public void laLongitudEsEnBytesUtf8() throws Exception {
        String texto = "ñ";
        byte[] b = escribir(texto);
        assertEquals(1, texto.length());
        assertEquals(4 + 2, b.length);
        assertEquals(2, b[3]);
    }

    @Test
    public void emojis() throws Exception {
        String emoji = "😀";
        String texto = "Hola " + emoji + " fin";
        assertEquals(2, emoji.length());
        assertEquals(4, emoji.getBytes(StandardCharsets.UTF_8).length);
        assertEquals(texto, idaYVuelta(texto));
    }

    @Test
    public void seGuardaEnUtf8Estandar() throws Exception {
        String texto = "ñ😀";
        byte[] b = escribir(texto);
        byte[] utf8 = texto.getBytes(StandardCharsets.UTF_8);
        assertEquals(6, utf8.length);
        assertEquals(4 + utf8.length, b.length);
        for (int i = 0; i < utf8.length; i++) {
            assertEquals(utf8[i], b[4 + i]);
        }
    }

    @Test
    public void textoDeMasDe65535Bytes() throws Exception {
        StringBuilder sb = new StringBuilder();
        while (sb.length() < 70000) {
            sb.append("ñandú ");
        }
        String texto = sb.toString();
        assertEquals(texto, idaYVuelta(texto));
    }

    @Test
    public void textoNuloNoSePuedeGuardar() {
        assertThrows(CampoInvalidoException.class, () -> escribir(null));
    }

    @Test
    public void bytesQueNoSonUtf8() {
        byte[] malo = {0, 0, 0, 2, (byte) 0xC3, (byte) 0x28};
        assertThrows(CampoInvalidoException.class, () -> leer(malo));
    }

    @Test
    public void longitudMayorALoQueHay() {
        byte[] cortado = {0, 0, 0, 10, 'H', 'o', 'l', 'a'};
        assertThrows(ArchivoTruncadoException.class, () -> leer(cortado));
    }

    @Test
    public void longitudNegativa() {
        byte[] negativo = {(byte) 0xFF, (byte) 0xFF, (byte) 0xFF, (byte) 0xFF};
        assertThrows(CampoInvalidoException.class, () -> leer(negativo));
    }
}
