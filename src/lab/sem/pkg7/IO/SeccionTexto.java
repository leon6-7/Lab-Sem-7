/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package lab.sem.pkg7.IO;
import java.io.*;
import lab.sem.pkg7.Exceptions.*;
/**
 *
 * @author Abril
 */
public class SeccionTexto {
    public static void escribir(DataOutputStream out, String texto) throws IOException, EdtException{ 
        Cadenas.escribir(out, texto);
    }
    public static String leer(DataInputStream in) throws IOException, EdtException{ 
        return Cadenas.leer(in);
    }
}
