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
        List<TablaEdt> tablas = new ArrayList<TablaEdt>();
        Set<Component> vistos = new HashSet<Component>();

        StyledDocument doc = area.getStyledDocument();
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
        if (tablas == null || tablas.isEmpty()) {
            return;
        }

        List<TablaEdt> ordenadas = new ArrayList<TablaEdt>(tablas);
        ordenadas.sort((t1, t2) -> Integer.compare(t1.getPosicion(), t2.getPosicion()));

        for (TablaEdt tabla : ordenadas) {
            insertarEn(area, tabla.getPosicion(), tabla);
        }
    }

    public static int contarMarcadores(JTextPane area) {
        return leer(area).size();
    }
}
