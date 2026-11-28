/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package lab.sem.pkg7.editor;

/**
 *
 * @author ANGILI PALACIOS
 */
import java.io.File;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.filechooser.FileNameExtensionFilter;
import lab.sem.pkg7.Exceptions.EdtException;
import lab.sem.pkg7.IO.EdtReader;
import lab.sem.pkg7.IO.EdtWriter;

public class ControladorArchivo {
    private VentanaPrincipal ventana;
    private File archivo;

    public ControladorArchivo(VentanaPrincipal ventana) {
        this.ventana = ventana;
    }

    public void nuevo() {
        if (!ventana.pedirContinuar()) {
            return;
        }
        archivo = null;
        ventana.ponerDocumento(new DocumentoEdt(), null);
    }

    public void abrir() {
        if (!ventana.pedirContinuar()) {
            return;
        }
        JFileChooser chooser = selector();
        if (chooser.showOpenDialog(ventana) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File elegido = chooser.getSelectedFile();
        try {
            DocumentoEdt doc = EdtReader.abrir(elegido);
            archivo = elegido;
            ventana.ponerDocumento(doc, elegido.getName());
        } catch (EdtException e) {
            JOptionPane.showMessageDialog(ventana, e.getMessage(), "No se pudo abrir", JOptionPane.WARNING_MESSAGE);
        }
    }

    public boolean guardar() {
        if (archivo == null) {
            return guardarComo();
        }
        return escribir(archivo);
    }

    public boolean guardarComo() {
        JFileChooser chooser = selector();
        if (archivo != null) {
            chooser.setSelectedFile(archivo);
        }
        if (chooser.showSaveDialog(ventana) != JFileChooser.APPROVE_OPTION) {
            return false;
        }
        File elegido = asegurarExtension(chooser.getSelectedFile());
        if (!escribir(elegido)) {
            return false;
        }
        archivo = elegido;
        ventana.ponerDocumento(ventana.sacarDocumento(), elegido.getName());
        return true;
    }

    public void salir() {
        if (!ventana.pedirContinuar()) {
            return;
        }
        ventana.dispose();
        System.exit(0);
    }

    private boolean escribir(File destino) {
        try {
            DocumentoEdt doc = ventana.sacarDocumento();
            EdtWriter.guardar(destino, doc);
            archivo = destino;
            ventana.ponerDocumento(doc, destino.getName());
            return true;
        } catch (EdtException e) {
            JOptionPane.showMessageDialog(ventana, e.getMessage(), "No se pudo guardar", JOptionPane.WARNING_MESSAGE);
            return false;
        }
    }

    private JFileChooser selector() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("Documento EDT", "edt"));
        return chooser;
    }

    private File asegurarExtension(File f) {
        String nombre = f.getName().toLowerCase();
        if (nombre.endsWith(".edt")) {
            return f;
        }
        return new File(f.getParentFile(), f.getName() + ".edt");
    }
}