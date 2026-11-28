import java.awt.Color;
import java.io.File;
import lab.sem.pkg7.Celda;
import lab.sem.pkg7.IO.EdtWriter;
import lab.sem.pkg7.IO.RunHelper;
import lab.sem.pkg7.TablaEdt;
import lab.sem.pkg7.editor.DocumentoEdt;
import lab.sem.pkg7.editor.Parrafo;

public class GenerarMuestraTablas {

    public static void main(String[] args) throws Exception {
        String salida = (args.length > 0) ? args[0] : "muestras/ejemplo_tablas.edt";

        String texto = "Datos:" + '\n' + TablaEdt.MARCADOR + '\n' + "Fin.";

        DocumentoEdt doc = new DocumentoEdt();
        doc.setAutor("Equipo D");
        doc.setTitulo("Ejemplo de tablas EDT");
        doc.setTexto(texto);
        doc.getRuns().add(RunHelper.crear(0, texto.length(), "Arial", 12, 0, Color.BLACK, null));
        doc.getParrafos().clear();
        doc.getParrafos().add(new Parrafo(0));
        doc.getParrafos().add(new Parrafo(7));
        doc.getParrafos().add(new Parrafo(9));
        doc.getTablas().add(crearTabla());

        File archivo = new File(salida);
        EdtWriter.guardar(archivo, doc);

        System.out.println("Creado: " + archivo.getPath());
        System.out.println("Tamano total: " + archivo.length() + " bytes");
    }

    private static TablaEdt crearTabla() {
        TablaEdt tabla = new TablaEdt(7, 2, 3);
        tabla.setAncho(0, 120);
        tabla.setAncho(1, 90);
        tabla.setAncho(2, 140);

        Celda c = tabla.getCelda(0, 0);
        c.setTexto("Producto");
        c.setFondo(Color.YELLOW);
        c.setAlineacion((byte) 1);
        c.agregarRun(RunHelper.crear(0, 8, "Arial", 14, 1, Color.RED, null));

        c = tabla.getCelda(0, 1);
        c.setTexto("Precio");
        c.agregarRun(RunHelper.crear(0, 6, "Arial", 12, 0, Color.BLACK, null));

        c = tabla.getCelda(0, 2);
        c.setTexto("Observaci\u00f3n \uD83D\uDE00");
        c.agregarRun(RunHelper.crear(0, c.getTexto().length(), "Calibri", 11,
                2, new Color(0, 80, 160), null));

        c = tabla.getCelda(1, 0);
        c.setTexto("Caf\u00e9");
        c.setFondo(new Color(235, 245, 255));

        c = tabla.getCelda(1, 1);
        c.setTexto("12,50");
        c.setAlineacion((byte) 2);
        c.agregarRun(RunHelper.crear(0, 5, "Courier New", 11, 4,
                new Color(0, 100, 0), null));

        c = tabla.getCelda(1, 2);
        c.setTexto("Aprobado");

        return tabla;
    }
}
