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
import java.awt.Color;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;

public class BarraEstado extends JPanel {
    private JLabel texto;

    public BarraEstado() {
        setLayout(new BorderLayout());
        setBackground(new Color(245, 245, 245));
        setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        texto = new JLabel("Sin titulo");
        texto.setFont(new Font("Dialog", Font.PLAIN, 12));
        add(texto, BorderLayout.WEST);
    }

    public void mostrar(String nombre, boolean cambio) {
        if (cambio) {
            texto.setText(nombre + "  *");
        } else {
            texto.setText(nombre);
        }
    }
}