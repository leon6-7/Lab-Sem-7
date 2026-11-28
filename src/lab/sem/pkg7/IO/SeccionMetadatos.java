/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package lab.sem.pkg7.IO;
import java.io.*;
import lab.sem.pkg7.editor.DocumentoEdt;
import lab.sem.pkg7.Exceptions.EdtException;
/**
 *
 * @author Abril
 */
public class SeccionMetadatos {
    public static void escribir(DataOutputStream out, DocumentoEdt d) throws IOException, EdtException {
        Cadenas.escribir(out, d.getAutor()); Cadenas.escribir(out, d.getTitulo());
    }
    public static void leer(DataInputStream in, DocumentoEdt d) throws IOException, EdtException {
        d.setAutor(Cadenas.leer(in)); d.setTitulo(Cadenas.leer(in));
    }
}
