package lab.sem.pkg7.ui;

import java.awt.BorderLayout;
import java.awt.GraphicsEnvironment;
import java.util.Arrays;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextPane;
import javax.swing.SwingUtilities;
import lab.sem.pkg7.IO.SeccionTablas;
import lab.sem.pkg7.TablaEdt;

public class DemoTablas {

    public static void main(String[] args) {
        try {
            byte[] bytes = comprobar();
            System.out.println("Parte D OK: ida y vuelta de " + bytes.length + " bytes");
        } catch (Exception e) {
            System.out.println("Parte D ERROR: " + e);
            return;
        }
        if (!GraphicsEnvironment.isHeadless()) {
            SwingUtilities.invokeLater(DemoTablas::ventana);
        }
    }

    private static byte[] comprobar() throws Exception {
        TablaEdt tabla = new TablaEdt(0, 2, 2);
        tabla.getCelda(0, 0).setTexto("Producto");
        tabla.getCelda(0, 1).setTexto("Precio");
        tabla.getCelda(1, 0).setTexto("Café");
        tabla.getCelda(1, 1).setTexto("12,50");

        byte[] bytes = SeccionTablas.serializar(Arrays.asList(tabla));
        TablaEdt leida = SeccionTablas.deserializar(bytes).get(0);
        if (!"Café".equals(leida.getCelda(1, 0).getTexto())) {
            throw new IllegalStateException("La tabla no conservó el texto");
        }
        return bytes;
    }

    private static void ventana() {
        JFrame frame = new JFrame("Demo tablas - parte D");
        JTextPane area = new JTextPane();

        JButton insertar = new JButton("Insertar tabla");
        JButton ver = new JButton("Ver tablas");
        JButton vuelta = new JButton("Ida y vuelta");

        insertar.addActionListener(e -> {
            TablaEdt t = DialogoTabla.mostrar(frame, area.getCaretPosition());
            if (t != null) {
                AdaptadorTablas.insertar(area, t);
            }
        });

        ver.addActionListener(e -> {
            List<TablaEdt> tablas = AdaptadorTablas.leer(area);
            StringBuilder s = new StringBuilder("Tablas en el texto: " + tablas.size() + "\n");
            for (TablaEdt t : tablas) {
                s.append("pos ").append(t.getPosicion()).append(": ")
                        .append(t.getFilas()).append("x").append(t.getColumnas()).append("\n");
            }
            JOptionPane.showMessageDialog(frame, s.toString());
        });

        vuelta.addActionListener(e -> {
            try {
                List<TablaEdt> tablas = AdaptadorTablas.leer(area);
                byte[] b = SeccionTablas.serializar(tablas);
                List<TablaEdt> leidas = SeccionTablas.deserializar(b);
                JOptionPane.showMessageDialog(frame,
                        "Serializadas " + tablas.size() + " tablas en " + b.length
                        + " bytes. Releídas: " + leidas.size());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(frame, ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        JPanel botones = new JPanel();
        botones.add(insertar);
        botones.add(ver);
        botones.add(vuelta);

        frame.setLayout(new BorderLayout());
        frame.add(botones, BorderLayout.NORTH);
        frame.add(new JScrollPane(area), BorderLayout.CENTER);
        frame.setSize(700, 450);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}
