/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package lab.sem.pkg7.editor;

/**
 *
 * @author ANGILI PALACIOS
 */
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Insets;
import java.awt.GraphicsEnvironment;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextPane;
import javax.swing.JToggleButton;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;

public class BarraHerramientas extends JPanel {
    private JTextPane pane;
    private Runnable alInsertarTabla;
    private JComboBox<String> fuente;
    private JSpinner tamano;
    private JToggleButton negrita;
    private JToggleButton cursiva;
    private JToggleButton subrayado;
    private JToggleButton tachado;
    private JButton color;
    private boolean actualizando;

    public BarraHerramientas(JTextPane pane, Runnable alInsertarTabla) {
        this.pane = pane;
        this.alInsertarTabla = alInsertarTabla;
        setLayout(new FlowLayout(FlowLayout.LEFT, 6, 4));
        setBackground(new Color(250, 250, 250));

        fuente = new JComboBox<String>(GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames());
        fuente.setPreferredSize(new Dimension(170, 26));
        fuente.setSelectedItem("Dialog");
        fuente.addActionListener(e -> {
            if (actualizando || fuente.getSelectedItem() == null) {
                return;
            }
            SimpleAttributeSet as = new SimpleAttributeSet();
            StyleConstants.setFontFamily(as, fuente.getSelectedItem().toString());
            pane.setCharacterAttributes(as, false);
        });

        tamano = new JSpinner(new SpinnerNumberModel(14, 8, 72, 1));
        tamano.setPreferredSize(new Dimension(60, 26));
        tamano.addChangeListener(e -> {
            if (actualizando) {
                return;
            }
            SimpleAttributeSet as = new SimpleAttributeSet();
            StyleConstants.setFontSize(as, ((Number) tamano.getValue()).intValue());
            pane.setCharacterAttributes(as, false);
        });

        negrita = boton("N", "Negrita");
        cursiva = boton("K", "Cursiva");
        subrayado = boton("S", "Subrayado");
        tachado = boton("T", "Tachado");
        negrita.addActionListener(e -> aplicarBit(StyleConstants.Bold, negrita.isSelected()));
        cursiva.addActionListener(e -> aplicarBit(StyleConstants.Italic, cursiva.isSelected()));
        subrayado.addActionListener(e -> aplicarBit(StyleConstants.Underline, subrayado.isSelected()));
        tachado.addActionListener(e -> aplicarBit(StyleConstants.StrikeThrough, tachado.isSelected()));

        color = new JButton("Color");
        color.addActionListener(e -> {
            if (actualizando) {
                return;
            }
            Color elegido = javax.swing.JColorChooser.showDialog(this, "Color de fuente", pane.getForeground());
            if (elegido == null) {
                return;
            }
            SimpleAttributeSet as = new SimpleAttributeSet();
            StyleConstants.setForeground(as, elegido);
            pane.setCharacterAttributes(as, false);
            color.setForeground(elegido);
        });

        JButton tabla = new JButton("Tabla");
        tabla.addActionListener(e -> {
            if (alInsertarTabla != null) {
                alInsertarTabla.run();
            }
        });

        add(new JLabel("Fuente"));
        add(fuente);
        add(new JLabel("Tamano"));
        add(tamano);
        add(negrita);
        add(cursiva);
        add(subrayado);
        add(tachado);
        add(color);
        add(tabla);
    }

    private JToggleButton boton(String letra, String ayuda) {
        JToggleButton b = new JToggleButton(letra);
        b.setToolTipText(ayuda);
        b.setMargin(new Insets(2, 2, 2, 2));
        b.setPreferredSize(new Dimension(42, 26));
        b.setHorizontalAlignment(SwingConstants.CENTER);
        return b;
    }

    private void aplicarBit(Object clave, boolean activo) {
        if (actualizando) {
            return;
        }
        SimpleAttributeSet as = new SimpleAttributeSet();
        if (clave == StyleConstants.Bold) {
            StyleConstants.setBold(as, activo);
        } else if (clave == StyleConstants.Italic) {
            StyleConstants.setItalic(as, activo);
        } else if (clave == StyleConstants.Underline) {
            StyleConstants.setUnderline(as, activo);
        } else if (clave == StyleConstants.StrikeThrough) {
            StyleConstants.setStrikeThrough(as, activo);
        }
        pane.setCharacterAttributes(as, false);
    }

    public void reflejar() {
        actualizando = true;
        javax.swing.text.AttributeSet as = pane.getCharacterAttributes();
        negrita.setSelected(StyleConstants.isBold(as));
        cursiva.setSelected(StyleConstants.isItalic(as));
        subrayado.setSelected(StyleConstants.isUnderline(as));
        tachado.setSelected(StyleConstants.isStrikeThrough(as));
        fuente.setSelectedItem(StyleConstants.getFontFamily(as));
        int n = StyleConstants.getFontSize(as);
        if (n < 8) {
            n = 8;
        }
        if (n > 72) {
            n = 72;
        }
        tamano.setValue(n);
        color.setForeground(StyleConstants.getForeground(as));
        actualizando = false;
    }
}