/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package lab.sem.pkg7.IO;
import lab.sem.pkg7.Exceptions.EdtException;
import lab.sem.pkg7.Exceptions.CampoInvalidoException;
import lab.sem.pkg7.Exceptions.ArchivoTruncadoException;
import java.io.*;
import java.nio.*;
import java.nio.charset.*;

/**
 *
 * @author Abril
 */
public final class Cadenas {
    private Cadenas() {}
    public static void escribir(DataOutput out, String texto) throws IOException, EdtException {
        if (texto == null){throw new CampoInvalidoException("Cadena nula");}
        ByteBuffer buffer;
        try { 
            buffer = StandardCharsets.UTF_8.newEncoder().encode(CharBuffer.wrap(texto)); 
        }
        catch(CharacterCodingException e){ 
            throw new CampoInvalidoException("UTF-16 inválido");
        }      
        ValidadorRangos.rango("Cadena", buffer.remaining(), 0, ConstantesEdt.MAX_BYTES);
        out.writeInt(buffer.remaining());
        
        byte[] bytes = new byte[buffer.remaining()]; 
        buffer.get(bytes); 
        out.write(bytes);
    }
    public static String leer(DataInputStream in) throws IOException, EdtException {
        int n = in.readInt();
        ValidadorRangos.rango("Cadena", n, 0, ConstantesEdt.MAX_BYTES);
        
        if (n > in.available()){
            throw new ArchivoTruncadoException();
        }
        byte[] bytes = new byte[n]; in.readFully(bytes);
        
        try{ 
            return StandardCharsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(bytes)).toString(); 
        }
        catch(CharacterCodingException e){ 
            throw new CampoInvalidoException("UTF-8 inválido");
        }
    }
}
