/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package lab.sem.pkg7.IO;
import lab.sem.pkg7.Exceptions.EdtException;
import lab.sem.pkg7.Exceptions.CampoInvalidoException;
import lab.sem.pkg7.Exceptions.ArchivoTruncadoException;
import java.io.*;

/**
 *
 * @author Abril
 */
public class EntradaIndice {
    public final int tipo, longitudAlmacenada, longitudOriginal;
    public final long offset;
    public EntradaIndice(int tipo, long offset, int almacenada, int original) {
        this.tipo = tipo; this.offset = offset; longitudAlmacenada = almacenada; longitudOriginal = original;
    }
    public void escribir(DataOutput out) throws IOException {
        out.writeByte(tipo); out.writeLong(offset); out.writeInt(longitudAlmacenada); out.writeInt(longitudOriginal);
    }
    public static EntradaIndice leer(DataInput in) throws IOException {
        return new EntradaIndice(in.readUnsignedByte(), in.readLong(), in.readInt(), in.readInt());
    }
    public void validar(long inicio, long fin) throws EdtException {
        ValidadorRangos.rango("Tipo", tipo, 1, 5);
        ValidadorRangos.rango("Longitud original", longitudOriginal, 0, ConstantesEdt.MAX_BYTES);
        ValidadorRangos.rango("Longitud almacenada", longitudAlmacenada, 0, ConstantesEdt.MAX_BYTES);
        if (offset > fin || (offset >= inicio && longitudAlmacenada > fin - offset)) throw new ArchivoTruncadoException();
        ValidadorRangos.rango("Offset", offset, inicio, fin);
        if (longitudOriginal != longitudAlmacenada) throw new CampoInvalidoException("Longitudes distintas sin compresión");
    }
}
