/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package lab.sem.pkg7.IO;

/**
 *
 * @author Abril
 */
import lab.sem.pkg7.Exceptions.ExtensionInvalidaException;
import lab.sem.pkg7.Exceptions.CampoInvalidoException;
import java.io.*;
public final class ValidadorRangos {
    private ValidadorRangos() {}
    public static void rango(String campo, long valor, long min, long max) throws CampoInvalidoException {
        if(valor < min || valor > max) 
            throw new CampoInvalidoException(campo + ": " + valor);
    }
    public static void banderas(int valor, int mascara) throws CampoInvalidoException {
        if ((valor & ~mascara) != 0) throw new CampoInvalidoException("Banderas inválidas");
    }
    public static void cantidad(int n, int disponibles, int minimo) throws CampoInvalidoException {
        rango("Cantidad", n, 0, disponibles / minimo);
    }
    public static void run(int inicio, int longitud, int texto) throws CampoInvalidoException {
        rango("Inicio", inicio, 0, texto);
        rango("Longitud", longitud, 0, texto - inicio);
    }
    public static void tabla(int filas, int columnas) throws CampoInvalidoException {
        rango("Filas", filas, 1, 50); rango("Columnas", columnas, 1, 20);
    }
    public static void extension(File archivo) throws ExtensionInvalidaException {
        if (!archivo.getName().endsWith(".edt")) throw new ExtensionInvalidaException();
    }
}
