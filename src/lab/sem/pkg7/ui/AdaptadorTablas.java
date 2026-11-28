package lab.sem.pkg7.ui;

import java.awt.Component;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.swing.JTextPane;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyledDocument;
import lab.sem.pkg7.TablaEdt;

public final class AdaptadorTablas {

    public static final char MARCADOR = TablaEdt.MARCADOR;

    private AdaptadorTablas() {
    }

    public static void insertar(JTextPane area, TablaEdt tabla) {
        insertarEn(area, area.getCaretPosition(), tabla);
    }

    public static void insertarEn(JTextPane area, int posicion, TablaEdt tabla) {
        StyledDocument doc = area.getStyledDocument();
        int pos = Math.max(0, Math.min(posicion, doc.getLength()));

        SimpleAttributeSet estilo = new SimpleAttributeSet();
        StyleConstants.setComponent(estilo, new PanelTabla(tabla));

        try {
            doc.insertString(pos, String.valueOf(MARCADOR), estilo);
            doc.setCharacterAttributes(pos, 1, estilo, false);
        } catch (BadLocationException e) {
            throw new IllegalArgumentException("No se pudo insertar la tabla en " + pos, e);
        }
    }

    public static List<TablaEdt> leer(JTextPane area) {
        return leer(area.getStyledDocument());
    }

    public static List<TablaEdt> leer(StyledDocument doc) {
        List<TablaEdt> tablas = new ArrayList<TablaEdt>();
        Set<Component> vistos = new HashSet<Component>();

        for (int i = 0; i < doc.getLength(); i++) {
            AttributeSet atributos = doc.getCharacterElement(i).getAttributes();
            Component componente = StyleConstants.getComponent(atributos);

            if (componente instanceof PanelTabla && !vistos.contains(componente)) {
                vistos.add(componente);
                TablaEdt tabla = ((PanelTabla) componente).getTabla();
                tabla.setPosicion(i);
                tablas.add(tabla);
            }
        }
        return tablas;
    }

    public static void colocar(JTextPane area, List<TablaEdt> tablas) {
        colocar(area.getStyledDocument(), tablas);
    }

    public static void colocar(StyledDocument doc, List<TablaEdt> tablas) {
        if (tablas == null || tablas.isEmpty()) {
            return;
        }

        for (TablaEdt tabla : tablas) {
            int pos = tabla.getPosicion();
            if (pos < 0 || pos >= doc.getLength()) {
                throw new IllegalArgumentException("Posicion de tabla invalida");
            }
            try {
                if (doc.getText(pos, 1).charAt(0) != MARCADOR) {
                    throw new IllegalArgumentException("No existe marcador para la tabla");
                }
                SimpleAttributeSet estilo = new SimpleAttributeSet();
                StyleConstants.setComponent(estilo, new PanelTabla(tabla));
                doc.setCharacterAttributes(pos, 1, estilo, false);
            } catch (BadLocationException e) {
                throw new IllegalArgumentException("No se pudo colocar la tabla", e);
            }
        }
    }

    public static int contarMarcadores(JTextPane area) {
        return leer(area).size();
    }
}
