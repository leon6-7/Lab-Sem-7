import java.awt.Color;
import lab.sem.pkg7.Celda;
import lab.sem.pkg7.IO.RunHelper;
import lab.sem.pkg7.IO.SeccionTablas;
import lab.sem.pkg7.TablaEdt;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.zip.CRC32;










public class GenerarMuestraTablas {

    public static void main(String[] args) throws Exception {
        String salida = (args.length > 0) ? args[0] : "muestras/ejemplo_tablas.edt";

        
        byte[] metadatos = seccionMetadatos();
        byte[] texto = seccionTexto();
        byte[] estilos = seccionEstilos();
        byte[] parrafos = seccionParrafos();
        byte[] tablas = seccionTablas();

        byte[][] secciones = {metadatos, texto, estilos, parrafos, tablas};
        int[] tipos = {1, 2, 3, 4, 5};

        
        ByteArrayOutputStream cuerpoBytes = new ByteArrayOutputStream();
        DataOutputStream cuerpo = new DataOutputStream(cuerpoBytes);

        int offset = 25 + 17 * secciones.length; 
        for (int i = 0; i < secciones.length; i++) {
            cuerpo.writeByte(tipos[i]);
            cuerpo.writeLong(offset);
            cuerpo.writeInt(secciones[i].length); 
            cuerpo.writeInt(secciones[i].length); 
            offset += secciones[i].length;
        }
        for (byte[] seccion : secciones) {
            cuerpo.write(seccion);
        }
        cuerpo.flush();
        byte[] cuerpoArray = cuerpoBytes.toByteArray();

        
        CRC32 crc = new CRC32();
        crc.update(cuerpoArray);

        
        long ahora = System.currentTimeMillis();
        FileOutputStream archivo = new FileOutputStream(salida);
        DataOutputStream out = new DataOutputStream(archivo);

        out.writeByte('E');
        out.writeByte('D');
        out.writeByte('T');
        out.writeByte(0);
        out.writeShort(1);          
        out.writeByte(0);           
        out.writeLong(ahora);       
        out.writeLong(ahora);       
        out.writeShort(secciones.length);

        out.write(cuerpoArray);
        out.writeInt((int) crc.getValue());
        out.flush();
        out.close();

        System.out.println("Creado: " + salida);
        System.out.println("Tamano total: " + (25 + cuerpoArray.length + 4) + " bytes");
        System.out.println("Offset de la seccion de tablas: " + (25 + 17 * 5
                + metadatos.length + texto.length + estilos.length + parrafos.length));
    }

    

    private static byte[] seccionMetadatos() throws Exception {
        ByteArrayOutputStream b = new ByteArrayOutputStream();
        DataOutputStream out = new DataOutputStream(b);
        escribirCadena(out, "Equipo D");
        escribirCadena(out, "Ejemplo de tablas EDT");
        out.flush();
        return b.toByteArray();
    }

    private static byte[] seccionTexto() throws Exception {
        ByteArrayOutputStream b = new ByteArrayOutputStream();
        DataOutputStream out = new DataOutputStream(b);

        String texto = "Datos:" + '\n' + TablaEdt.MARCADOR + '\n' + "Fin.";
        byte[] utf8 = texto.getBytes(StandardCharsets.UTF_8);
        out.writeInt(utf8.length);
        out.write(utf8);
        out.flush();
        return b.toByteArray();
    }

    private static byte[] seccionEstilos() throws Exception {
        ByteArrayOutputStream b = new ByteArrayOutputStream();
        DataOutputStream out = new DataOutputStream(b);

        out.writeInt(1);            
        out.writeInt(0);            
        out.writeInt(13);           
        escribirCadena(out, "Arial");
        out.writeShort(12);
        out.writeByte(0);           
        escribirColor(out, Color.BLACK);
        escribirColor(out, Color.WHITE);
        out.flush();
        return b.toByteArray();
    }

    private static byte[] seccionParrafos() throws Exception {
        ByteArrayOutputStream b = new ByteArrayOutputStream();
        DataOutputStream out = new DataOutputStream(b);

        out.writeInt(1);            
        out.writeInt(0);            
        out.writeByte(0);           
        out.writeFloat(1.0f);       
        out.writeByte(0);           
        out.flush();
        return b.toByteArray();
    }

    private static byte[] seccionTablas() throws Exception {
        TablaEdt tabla = new TablaEdt(7, 2, 3); 
        tabla.setAncho(0, 120);
        tabla.setAncho(1, 90);
        tabla.setAncho(2, 140);

        Celda c = tabla.getCelda(0, 0);
        c.setTexto("Producto");
        c.setFondo(Color.YELLOW);
        c.setAlineacion((byte) 1);
        c.agregarRun(RunHelper.crear(0, 8, "Arial", 14, 1, Color.RED, Color.WHITE));

        c = tabla.getCelda(0, 1);
        c.setTexto("Precio");
        c.agregarRun(RunHelper.crear(0, 6, "Arial", 12, 0, Color.BLACK, Color.WHITE));

        c = tabla.getCelda(0, 2);
        c.setTexto("Observación 😀");
        c.agregarRun(RunHelper.crear(0, c.getTexto().length(), "Calibri", 11,
                2, new Color(0, 80, 160), Color.WHITE));

        c = tabla.getCelda(1, 0);
        c.setTexto("Café");
        c.setFondo(new Color(235, 245, 255));

        c = tabla.getCelda(1, 1);
        c.setTexto("12,50");
        c.setAlineacion((byte) 2);
        c.agregarRun(RunHelper.crear(0, 5, "Courier New", 11, 4,
                new Color(0, 100, 0), Color.WHITE));

        c = tabla.getCelda(1, 2);
        c.setTexto("Aprobado");

        return SeccionTablas.serializar(Arrays.asList(tabla));
    }

    

    private static void escribirCadena(DataOutputStream out, String s) throws Exception {
        byte[] bytes = s.getBytes(StandardCharsets.UTF_8);
        out.writeInt(bytes.length);
        out.write(bytes);
    }

    private static void escribirColor(DataOutputStream out, Color c) throws Exception {
        out.writeByte(c.getRed());
        out.writeByte(c.getGreen());
        out.writeByte(c.getBlue());
    }
}
