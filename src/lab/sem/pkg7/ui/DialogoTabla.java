package lab.sem.pkg7.ui;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Frame;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import lab.sem.pkg7.TablaEdt;

public class DialogoTabla extends JDialog {

    private final JSpinner spinFilas =
            new JSpinner(new SpinnerNumberModel(3, 1, TablaEdt.MAX_FILAS, 1));
    private final JSpinner spinColumnas =
            new JSpinner(new SpinnerNumberModel(3, 1, TablaEdt.MAX_COLUMNAS, 1));

    private TablaEdt resultado;
    private final int posicion;

    public DialogoTabla(Frame padre, int posicion) {
        super(padre, "Insertar tabla", true);
        this.posicion = posicion;
        montarInterfaz();
        pack();
        setLocationRelativeTo(padre);
    }

    private void montarInterfaz() {
        JPanel preguntas = new JPanel(new GridLayout(2, 2, 8, 8));
        preguntas.add(new JLabel("Filas (1-50):"));
        preguntas.add(spinFilas);
        preguntas.add(new JLabel("Columnas (1-20):"));
        preguntas.add(spinColumnas);

        JButton aceptar = new JButton("Aceptar");
        JButton cancelar = new JButton("Cancelar");

        aceptar.addActionListener(e -> {
            try {
                int filas = (Integer) spinFilas.getValue();
                int columnas = (Integer) spinColumnas.getValue();
                resultado = new TablaEdt(posicion, filas, columnas);
                dispose();
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(),
                        "Datos incorrectos", JOptionPane.ERROR_MESSAGE);
            }
        });

        cancelar.addActionListener(e -> {
            resultado = null;
            dispose();
        });

        JPanel botones = new JPanel();
        botones.add(aceptar);
        botones.add(cancelar);

        JPanel principal = new JPanel(new BorderLayout(8, 8));
        principal.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        principal.add(preguntas, BorderLayout.CENTER);
        principal.add(botones, BorderLayout.SOUTH);
        setContentPane(principal);

        getRootPane().setDefaultButton(aceptar);
    }

    public TablaEdt getResultado() {
        return resultado;
    }

    public static TablaEdt mostrar(Component padre, int posicion) {
        Frame frame = null;
        Component actual = padre;
        while (actual != null) {
            if (actual instanceof Frame) {
                frame = (Frame) actual;
                break;
            }
            actual = actual.getParent();
        }

        DialogoTabla dialogo = new DialogoTabla(frame, posicion);
        dialogo.setVisible(true);
        return dialogo.getResultado();
    }
}
