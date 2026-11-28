/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package lab.sem.pkg7.IO;
import java.io.*;
import java.util.*;
import java.util.zip.CRC32;
import lab.sem.pkg7.editor.DocumentoEdt;
import lab.sem.pkg7.Exceptions.*;

/**
 *
 * @author Abril
 */
public class EdtReader {
    public static DocumentoEdt abrir(File archivo) throws EdtException {
        return leer(archivo, false);
    }
    
    public static DocumentoEdt recuperarTexto(File archivo) throws EdtException {
        return leer(archivo, true);
    }
    
    private static DocumentoEdt leer(File archivo, boolean recuperar) throws EdtException{
        ValidadorRangos.extension(archivo);
        
        if (!archivo.exists()){
            throw new ArchivoNoEncontradoException();
        }
        
        try(RandomAccessFile in = new RandomAccessFile(archivo, "r")){
            Cabecera c = Cabecera.leer(in);
            long inicio = 25L + 17L * c.numeroSecciones, fin = in.length() - 4;
            
            if(inicio > fin){
                throw new ArchivoTruncadoException();
            }
            
            EntradaIndice[] entradas = new EntradaIndice[6];
            List<EntradaIndice> orden = new ArrayList<>();
            
            for (int i = 0; i < c.numeroSecciones; i++){
                EntradaIndice e = EntradaIndice.leer(in); e.validar(inicio, fin);
                if (entradas[e.tipo] != null) throw new CampoInvalidoException("Sección duplicada");
                entradas[e.tipo] = e; orden.add(e);
            }
            
            orden.sort(Comparator.comparingLong(e -> e.offset));
            long siguiente = inicio;
            for(EntradaIndice e : orden){
                if (e.offset != siguiente){
                    throw new CampoInvalidoException("Índice con huecos o solapamientos");
                }
                siguiente += e.longitudAlmacenada;
            }
            if (siguiente != fin){
                throw new CampoInvalidoException("Datos fuera del índice");
            }
            
            CRC32 crc = new CRC32(); in.seek(25); 
            byte[] buffer = new byte[8192];
            long restante = fin - 25;
            while(restante > 0){ 
                int n = (int)Math.min(restante, buffer.length); 
                in.readFully(buffer, 0, n); crc.update(buffer, 0, n); 
                restante -= n; 
            }
            boolean correcto = (int)crc.getValue() == in.readInt();
            
            if(!correcto && !recuperar){
                throw new ArchivoCorruptoException("CRC incorrecto. Puede intentar recuperarTexto()");
            }
            if(entradas[2] == null){
                throw new CampoInvalidoException("Falta sección de texto");
            }
            DocumentoEdt d = new DocumentoEdt();
            d.setCreacion(c.fechaCreacion); 
            d.setModificacion(c.fechaModificacion);
            try(DataInputStream s = seccion(in, entradas[2])){
                d.setTexto(SeccionTexto.leer(s)); terminar(s); 
            }
            if (recuperar) {
                d.setTexto(d.getTexto().replace('\uFFFC', ' ')); return d; 
            }
            for (int tipo = 1; tipo <= 5; tipo++) {
                if (tipo == 2) continue;
                if (entradas[tipo] == null) {
                    if (tipo == 5) continue;
                        throw new CampoInvalidoException("Falta sección " + tipo);
                }
                try (DataInputStream s = seccion(in, entradas[tipo])) {
                    switch (tipo) {
                        case 1: 
                            SeccionMetadatos.leer(s, d);
                        break;
                        case 3: 
                            d.setRuns(SeccionEstilos.leer(s, d.getTexto().length())); 
                            break;
                        case 4:
                            d.setParrafos(SeccionParrafos.leer(s, d.getTexto().length())); 
                        break;
                        case 5:
                            byte[] datosTablas = new byte[s.available()];
                            s.readFully(datosTablas);
                            try {
                                d.setTablas(SeccionTablas.deserializar(datosTablas));
                            } catch (EOFException e) {
                                throw new ArchivoTruncadoException();
                            } catch (IOException e) {
                                throw new CampoInvalidoException("Tablas: " + e.getMessage());
                            }
                            break;
                    }
                    terminar(s);
                }
            }
            SeccionTablas.validarPosiciones(d.getTablas(), d.getTexto());
            return d;
        } catch (EOFException e) { 
            throw new ArchivoTruncadoException(); 
        }
        catch (FileNotFoundException e) {
            throw new ArchivoNoEncontradoException();
        }
        catch (IOException e) {
            throw new EdtException("Error de lectura", e); 
        }
        catch (RuntimeException e) { 
            throw new CampoInvalidoException("Datos inválidos: " + e.getMessage())
                    ; }
        catch (OutOfMemoryError e) {
            throw new CampoInvalidoException("Datos exceden la memoria disponible"); 
        }
    }
    private static DataInputStream seccion(RandomAccessFile in, EntradaIndice e) throws IOException {
        in.seek(e.offset);
        byte[] bytes = new byte[e.longitudAlmacenada];
        in.readFully(bytes);
        return new DataInputStream(new ByteArrayInputStream(bytes));
    }
    private static void terminar(DataInputStream in) throws IOException, EdtException {
        if (in.available() != 0){
            throw new CampoInvalidoException("Bytes sobrantes en sección");
        }
    }
}
