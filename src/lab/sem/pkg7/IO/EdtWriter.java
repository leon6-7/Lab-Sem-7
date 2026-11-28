/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package lab.sem.pkg7.IO;
import java.io.*;
import java.util.*;
import java.util.zip.CRC32;
import lab.sem.pkg7.editor.DocumentoEdt;
import lab.sem.pkg7.Exceptions.EdtException;

/**
 *
 * @author Abril
 */
public class EdtWriter {
    public static void guardar(File archivo, DocumentoEdt d) throws EdtException {
        ValidadorRangos.extension(archivo);
        try {
            SeccionTablas.validarPosiciones(d.getTablas(), d.getTexto());
            List<byte[]> datos = new ArrayList<>();
            for (int tipo = 1; tipo <= 5; tipo++) {
                if (tipo == 5 && d.getTablas().isEmpty()) break;
                ByteArrayOutputStream bytes = new ByteArrayOutputStream();
                DataOutputStream out = new DataOutputStream(bytes);
                switch (tipo) {
                    case 1: SeccionMetadatos.escribir(out, d);
                    break;
                    case 2: SeccionTexto.escribir(out, d.getTexto());
                    break;
                    case 3: SeccionEstilos.escribir(out, d.getRuns(), d.getTexto().length());
                    break;
                    case 4: SeccionParrafos.escribir(out, d.getParrafos(), d.getTexto().length());
                    break;
                    case 5:
                    out.write(SeccionTablas.serializar(d.getTablas()));
                    break;
                }
                ValidadorRangos.rango("Sección", bytes.size(), 0, ConstantesEdt.MAX_BYTES);
                datos.add(bytes.toByteArray());
            }
            
            long ahora = System.currentTimeMillis();
            Cabecera c = new Cabecera(1, 0, d.getCreacion(), ahora, datos.size());
            ByteArrayOutputStream indice = new ByteArrayOutputStream();
            DataOutputStream idx = new DataOutputStream(indice);
            long offset = 25L + 17L * datos.size();
            
            for (int i = 0; i < datos.size(); i++){
                int n = datos.get(i).length; new EntradaIndice(i + 1, offset, n, n).escribir(idx); offset += n;
            }
            CRC32 crc = new CRC32();
            
            try(DataOutputStream out = new DataOutputStream(new BufferedOutputStream(new FileOutputStream(archivo)))){
                c.escribir(out); byte[] b = indice.toByteArray(); out.write(b); crc.update(b);
                for (byte[] seccion : datos) { out.write(seccion); crc.update(seccion); }
                out.writeInt((int) crc.getValue());
            }
            d.setModificacion(ahora);
        } catch (IOException e) {
            throw new EdtException("No se pudo guardar el archivo", e);
        }
        catch (RuntimeException e) { 
            throw new EdtException("Modelo inválido", e);
        }
    }
}
