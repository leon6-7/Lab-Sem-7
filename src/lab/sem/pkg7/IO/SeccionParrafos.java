/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package lab.sem.pkg7.IO;
import java.io.*;
import lab.sem.pkg7.Exceptions.*;
import java.util.*;
import lab.sem.pkg7.editor.Parrafo;

/**
 *
 * @author Abril
 */
public class SeccionParrafos {
    private static void validar(int inicio, int alineacion, float interlineado, int lista, int texto) throws EdtException {
        ValidadorRangos.rango("Inicio párrafo", inicio, 0, texto);
        ValidadorRangos.rango("Alineación", alineacion, 0, 3); ValidadorRangos.rango("Lista", lista, 0, 2);
        
        if (!Float.isFinite(interlineado) || interlineado < 0){
            throw new CampoInvalidoException("Interlineado inválido");
        }
    }
    
    public static void escribir(DataOutputStream out, List<Parrafo> parrafos, int texto) throws IOException, EdtException {
        out.writeInt(parrafos.size());
        for (Parrafo p : parrafos) {
            validar(p.getInicio(), p.getAlineacion(), p.getInterlineado(), p.getLista(), texto);
            out.writeInt(p.getInicio());
            out.writeByte(p.getAlineacion()); 
            out.writeFloat(p.getInterlineado());
            out.writeByte(p.getLista());
        }
    }
    
    public static List<Parrafo> leer(DataInputStream in, int texto) throws IOException, EdtException {
        int n = in.readInt(); ValidadorRangos.cantidad(n, in.available(), 10);
        List<Parrafo> lista = new ArrayList<>();
        
        for (int i = 0; i < n; i++) {
            int inicio = in.readInt(), alineacion = in.readUnsignedByte(); 
            float interlineado = in.readFloat(); 
            int tipo = in.readUnsignedByte();
            
            validar(inicio, alineacion, interlineado, tipo, texto); 
            Parrafo p = new Parrafo(inicio);
            p.setAlineacion(alineacion);
            p.setInterlineado(interlineado);
            p.setLista(tipo);

            lista.add(p);
        }
        
        return lista;
    }
}
