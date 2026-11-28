/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package lab.sem.pkg7.editor;

/**
 *
 * @author ANGILI PALACIOS
 */
import java.awt.BorderLayout;
import lab.sem.pkg7.TablaEdt;
import lab.sem.pkg7.ui.DialogoTabla;
import lab.sem.pkg7.ui.AdaptadorTablas;
import java.io.File;
import java.nio.file.Files;
import lab.sem.pkg7.IO.EdtWriter;
import lab.sem.pkg7.ui.VisorHex;
import javax.swing.JFileChooser;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTextPane;
import javax.swing.KeyStroke;
import javax.swing.event.CaretEvent;
import javax.swing.event.CaretListener;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

public class VentanaPrincipal extends JFrame {
    private JTextPane pane;
    private final java.util.Set<lab.sem.pkg7.ui.PanelTabla> conectadas = java.util.Collections.newSetFromMap(new java.util.WeakHashMap<>());
    private BarraHerramientas barra;
    private BarraEstado estado;
    private ControladorArchivo controlador;
    private DocumentoEdt modelo;
    private boolean cambio;
    private boolean cargando;
    private String nombre;

    public VentanaPrincipal() {
        modelo = new DocumentoEdt();
        nombre = "Sin titulo";
        pane = new JTextPane();
        barra = new BarraHerramientas(pane, new Runnable() {
            public void run() {
                insertarTabla();
            }
        });
        estado = new BarraEstado();
        controlador = new ControladorArchivo(this);

        setTitle("Editor EDT");
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        setSize(980, 640);
        setLocationRelativeTo(null);
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                controlador.salir();
            }
        });

        setJMenuBar(menu());
        add(barra, BorderLayout.NORTH);
        add(new JScrollPane(pane), BorderLayout.CENTER);
        add(estado, BorderLayout.SOUTH);

        pane.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) {
                marcar();
            }

            public void removeUpdate(DocumentEvent e) {
                marcar();
            }

            public void changedUpdate(DocumentEvent e) {
                marcar();
            }
        });
        pane.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent e) { barra.seleccionarPane(pane); }
        });
        pane.addCaretListener(new CaretListener() {
            public void caretUpdate(CaretEvent e) {
                barra.reflejar();
            }
        });
        barra.reflejar();
        actualizar();
    }

    private JMenuBar menu() {
        JMenuBar bar = new JMenuBar();
        JMenu archivo = new JMenu("Archivo");
        archivo.add(item("Nuevo", KeyEvent.VK_N, new Runnable() {
            public void run() {
                controlador.nuevo();
            }
        }));
        archivo.add(item("Abrir", KeyEvent.VK_O, new Runnable() {
            public void run() {
                controlador.abrir();
            }
        }));
        archivo.add(item("Guardar", KeyEvent.VK_S, new Runnable() {
            public void run() {
                controlador.guardar();
            }
        }));
        archivo.add(item("Guardar como", 0, new Runnable() {
            public void run() {
                controlador.guardarComo();
            }
        }));
        archivo.addSeparator();
        archivo.add(item("Salir", 0, new Runnable() {
            public void run() {
                controlador.salir();
            }
        }));
        bar.add(archivo);

        JMenu herramientas = new JMenu("Herramientas");
        herramientas.add(item("Ver estructura", 0, new Runnable() {
            public void run() {
                verEstructura();
            }
        }));
        herramientas.add(item("Ver estructura de otro archivo", 0, new Runnable() {
            public void run() {
                verEstructuraOtro();
            }
        }));
        bar.add(herramientas);
        return bar;
    }

    private void verEstructura() {
        try {
            File temporal = File.createTempFile("estructura", ".edt");
            try {
                EdtWriter.guardar(temporal, sacarDocumento());
                VisorHex.mostrar(this, Files.readAllBytes(temporal.toPath()), nombre);
            } finally {
                temporal.delete();
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "No se pudo ver la estructura: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void verEstructuraOtro() {
        JFileChooser selector = new JFileChooser();
        if (selector.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File archivo = selector.getSelectedFile();
        try {
            VisorHex.mostrar(this, Files.readAllBytes(archivo.toPath()), archivo.getName());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "No se pudo leer el archivo: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private JMenuItem item(String texto, int tecla, Runnable accion) {
        JMenuItem item = new JMenuItem(texto);
        if (tecla != 0) {
            item.setAccelerator(KeyStroke.getKeyStroke(tecla, InputEvent.CTRL_DOWN_MASK));
        }
        item.addActionListener(e -> accion.run());
        return item;
    }

    public DocumentoEdt sacarDocumento() {
        modelo = AdaptadorDocumento.sacar(pane.getStyledDocument(), modelo);
        return modelo;
    }

    public void ponerDocumento(DocumentoEdt doc, String nombreArchivo) {
        cargando = true;
        modelo = doc;
        try {
            AdaptadorDocumento.poner(pane.getStyledDocument(), doc);
            conectarCeldas();
            barra.seleccionarPane(pane);
        } finally {
            cargando = false;
        }
        cambio = false;
        if (nombreArchivo == null || nombreArchivo.length() == 0) {
            nombre = "Sin titulo";
        } else {
            nombre = nombreArchivo;
        }
        barra.reflejar();
        actualizar();
    }

    public boolean pedirContinuar() {
        if (!cambio) {
            return true;
        }
        int r = JOptionPane.showConfirmDialog(this, "Hay cambios sin guardar. Desea guardar?", "Editor", JOptionPane.YES_NO_CANCEL_OPTION);
        if (r == JOptionPane.CANCEL_OPTION || r == JOptionPane.CLOSED_OPTION) {
            return false;
        }
        if (r == JOptionPane.YES_OPTION) {
            return controlador.guardar();
        }
        return true;
    }

    public void insertarTabla() {
        barra.seleccionarPane(pane);
        TablaEdt tabla = DialogoTabla.mostrar(this, pane.getCaretPosition());
        if (tabla != null) {
            AdaptadorTablas.insertar(pane, tabla);
            conectarCeldas();
            marcar();
        }
    }

    private void conectarCeldas() {
        javax.swing.text.StyledDocument doc = pane.getStyledDocument();
        for (int i = 0; i < doc.getLength(); i++) {
            java.awt.Component c = javax.swing.text.StyleConstants.getComponent(doc.getCharacterElement(i).getAttributes());
            if (c instanceof lab.sem.pkg7.ui.PanelTabla tabla && conectadas.add(tabla)) {
                tabla.conectar(this::marcar, barra::seleccionarPane);
            }
        }
    }

    void marcar() {
        if (cargando || cambio) {
            return;
        }
        cambio = true;
        actualizar();
    }

    private void actualizar() {
        estado.mostrar(nombre, cambio);
        if (cambio) {
            setTitle("Editor EDT - " + nombre + " *");
        } else {
            setTitle("Editor EDT - " + nombre);
        }
    }
}