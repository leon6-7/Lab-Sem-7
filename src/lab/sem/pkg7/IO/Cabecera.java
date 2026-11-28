/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package lab.sem.pkg7.IO;
import lab.sem.pkg7.Exceptions.EdtException;
import lab.sem.pkg7.Exceptions.VersionNoSoportadaException;
import lab.sem.pkg7.Exceptions.FormatoInvalidoException;
import lab.sem.pkg7.Exceptions.CampoInvalidoException;
import java.io.*;
/**
 *
 * @author Abril
 */

public class Cabecera {
    public final int version, banderas, numeroSecciones;
    public final long fechaCreacion, fechaModificacion;
    
    public Cabecera(int version, int banderas, long creacion, long modificacion, int n){
        this.version = version;
        this.banderas = banderas;
        fechaCreacion = creacion;
        fechaModificacion = modificacion;
        numeroSecciones = n;
        
    }
    public void validar() throws EdtException {
        if (version != 1){
            throw new VersionNoSoportadaException(version);
        }
        ValidadorRangos.banderas(banderas, 3);
        
        if (banderas != 0){
            throw new CampoInvalidoException("Compresión y cifrado no implementados");
        }
        ValidadorRangos.rango("Secciones", numeroSecciones, 1, 16);
    }
    public void escribir(DataOutput out) throws IOException, EdtException {
        validar();
        out.writeInt(ConstantesEdt.MAGIC); 
        out.writeShort(version); out.writeByte(banderas);
        out.writeLong(fechaCreacion);
        out.writeLong(fechaModificacion);
        out.writeShort(numeroSecciones);
    }
    public static Cabecera leer(DataInput in) throws IOException, EdtException {
        if(in.readInt() != ConstantesEdt.MAGIC){
            throw new FormatoInvalidoException();
        }
        int v = in.readUnsignedShort();
        if (v != 1){
            throw new VersionNoSoportadaException(v);
        }
        Cabecera c = new Cabecera(v, in.readUnsignedByte(), in.readLong(), in.readLong(), in.readUnsignedShort());
        c.validar(); 
        return c;
    }
}
