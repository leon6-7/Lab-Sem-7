/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package lab.sem.pkg7.IO;
import java.io.*;
import java.util.*;
import lab.sem.pkg7.editor.Run;
import lab.sem.pkg7.Exceptions.EdtException;

/**
 *
 * @author Abril
 */
public class SeccionEstilos {
    public static void escribir(DataOutputStream out, List<Run> runs, int texto) throws IOException, EdtException {
        out.writeInt(runs.size());
        for (Run r : runs) {
            ValidadorRangos.run(r.getInicio(), r.getLongitud(), texto);
            ValidadorRangos.rango("Fuente", r.getTamano(), 6, 200);
            ValidadorRangos.banderas(r.getBanderas(), 15);
            out.writeInt(r.getInicio()); 
            out.writeInt(r.getLongitud()); 
            Cadenas.escribir(out, r.getFuente());
            out.writeShort(r.getTamano()); 
            out.writeByte(r.getBanderas()); 
            escribirRGB(out, r.getRojo(), r.getVerde(), r.getAzul());
        }
    }
    public static List<Run> leer(DataInputStream in, int texto) throws IOException, EdtException {
        int n = in.readInt(); ValidadorRangos.cantidad(n, in.available(), 18);
        List<Run> runs = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            
            int inicio = in.readInt(), longitud = in.readInt(); 
            ValidadorRangos.run(inicio, longitud, texto);
            String fuente = Cadenas.leer(in);
            short tamano = in.readShort();
            int banderas = in.readUnsignedByte();
            ValidadorRangos.rango("Fuente", tamano, 6, 200); ValidadorRangos.banderas(banderas, 15);
            int[] rgb = leerRGB(in);

            runs.add(new Run(inicio, longitud, fuente, tamano,
                    banderas, rgb[0], rgb[1], rgb[2]));        }
        return runs;
    }
    public static void escribirRGB(DataOutput out, int rojo, int verde, int azul)
        throws IOException, EdtException {

    ValidadorRangos.rango("Rojo", rojo, 0, 255);
    ValidadorRangos.rango("Verde", verde, 0, 255);
    ValidadorRangos.rango("Azul", azul, 0, 255);

    out.writeByte(rojo);
    out.writeByte(verde);
    out.writeByte(azul);
    }
    public static int[] leerRGB(DataInput in) throws IOException {
    int rojo = in.readUnsignedByte();
    int verde = in.readUnsignedByte();
    int azul = in.readUnsignedByte();

    return new int[]{rojo, verde, azul};
}
}
