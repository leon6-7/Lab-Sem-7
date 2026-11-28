/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package lab.sem.pkg7.ui;

/**
 *
 * @author marlo
 */
import lab.sem.pkg7.IO.MapaEstructura;
import lab.sem.pkg7.IO.MapaEstructura.Rango;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextPane;
import javax.swing.text.BadLocationException;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyledDocument;
public class VisorHex extends JDialog{
    private static final int BYTES_POR_LINEA = 16;
    private static final int MAX_BYTES = 64 * 1024; 
    public static void mostrar(JFrame padre, byte[] datos, String nombre) {
        new VisorHex(padre, datos, nombre).setVisible(true);
    }

    private VisorHex(JFrame padre, byte[] datos, String nombre) {
        super(padre, "Estructura de " + nombre + " (" + datos.length + " bytes)", false);
        List<Rango> rangos = MapaEstructura.analizar(datos);
        JPanel leyenda = new JPanel(new FlowLayout(FlowLayout.LEFT));
        for (Rango r : rangos) {
            JLabel l = new JLabel(" " + r.getNombre() + " ");
            l.setOpaque(true);
            l.setBackground(colorDe(r.getNombre()));
            l.setBorder(BorderFactory.createLineBorder(Color.GRAY));
            leyenda.add(l);
        }
        JTextPane hex = new JTextPane();
        hex.setEditable(false);
        hex.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        llenarHex((StyledDocument) hex.getDocument(), datos, rangos);
        hex.setCaretPosition(0);
        JTextArea lista = new JTextArea(6, 40);
        lista.setEditable(false);
        lista.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        for (Rango r : rangos) {
            lista.append(String.format("%-22s bytes %6d - %6d  (%d B)%n",
                    r.getNombre(), r.getInicio(), r.getFin() - 1, r.getLongitud()));
        }
        if (datos.length > MAX_BYTES) {
            lista.append("(solo se muestran los primeros " + MAX_BYTES + " bytes)\n");
        }

        setLayout(new BorderLayout());
        add(leyenda, BorderLayout.NORTH);
        add(new JScrollPane(hex), BorderLayout.CENTER);
        add(new JScrollPane(lista), BorderLayout.SOUTH);
        setSize(760, 560);
        setLocationRelativeTo(padre);
    }

    private void llenarHex(StyledDocument sd, byte[] datos, List<Rango> rangos) {
        int total = Math.min(datos.length, MAX_BYTES);
        SimpleAttributeSet normal = new SimpleAttributeSet();
        try {
            for (int inicio = 0; inicio < total; inicio += BYTES_POR_LINEA) {
               
                sd.insertString(sd.getLength(), String.format("%08X  ", inicio), normal);

                StringBuilder ascii = new StringBuilder();
                for (int i = inicio; i < inicio + BYTES_POR_LINEA; i++) {
                    if (i < total) {
                        Rango r = MapaEstructura.buscar(rangos, i);
                        SimpleAttributeSet a = new SimpleAttributeSet();
                        StyleConstants.setBackground(a, colorDe(r == null ? "" : r.getNombre()));
                        sd.insertString(sd.getLength(), String.format("%02X", datos[i] & 0xFF), a);
                        sd.insertString(sd.getLength(), " ", normal);
                        int b = datos[i] & 0xFF;
                        ascii.append(b >= 32 && b < 127 ? (char) b : '.');
                    } else {
                        sd.insertString(sd.getLength(), "   ", normal);
                    }
                }
                sd.insertString(sd.getLength(), " |" + ascii + "|\n", normal);
            }
        } catch (BadLocationException e) {
           
        }
    }
    private static Color colorDe(String nombre) {
        if (nombre.startsWith("Cabecera")){
            return new Color(0xD0D0D0);
        }
        if (nombre.startsWith("Indice")){
            return new Color(0xFFF2A8);
        }
        if (nombre.startsWith("Metadatos")){
            return new Color(0xBFDFFF);
        }
        if (nombre.startsWith("Texto")){
            return new Color(0xC6F0C6);
        }
        if (nombre.startsWith("Estilos")){
            return new Color(0xFFD5A8);
        }
        if (nombre.startsWith("Parrafos")){
            return new Color(0xF7C6E0);
        }
        if (nombre.startsWith("Tablas")){
            return new Color(0xDCC8F5);
        }
        if (nombre.startsWith("CRC")){
            return new Color(0xFF9E9E);
        }
        return Color.WHITE;
    }
}
