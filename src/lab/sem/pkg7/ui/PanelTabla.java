package lab.sem.pkg7.ui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextPane;
import javax.swing.text.AttributeSet;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyledDocument;
import lab.sem.pkg7.Celda;
import lab.sem.pkg7.IO.RunHelper;
import lab.sem.pkg7.TablaEdt;
import lab.sem.pkg7.editor.Run;

public class PanelTabla extends JPanel {

    private final TablaEdt tabla;
    private final JTextPane[][] panes;

    public PanelTabla(TablaEdt tabla) {
        this.tabla = tabla;
        this.panes = new JTextPane[tabla.getFilas()][tabla.getColumnas()];

        setLayout(new GridLayout(tabla.getFilas(), tabla.getColumnas()));
        setBorder(BorderFactory.createLineBorder(Color.GRAY));

        for (int f = 0; f < tabla.getFilas(); f++) {
            for (int c = 0; c < tabla.getColumnas(); c++) {
                JTextPane pane = new JTextPane();
                pane.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
                pane.setPreferredSize(new Dimension(tabla.getAncho(c), 30));
                panes[f][c] = pane;
                add(new JScrollPane(pane));
            }
        }
        pintarModelo();
    }

    public void conectar(Runnable cambio, java.util.function.Consumer<JTextPane> foco) {
        for (JTextPane[] fila : panes) {
            for (JTextPane pane : fila) {
                pane.addFocusListener(new java.awt.event.FocusAdapter() {
                    public void focusGained(java.awt.event.FocusEvent e) { foco.accept(pane); }
                });
                pane.addCaretListener(e -> { if (pane.isFocusOwner()) foco.accept(pane); });
                pane.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
                    public void insertUpdate(javax.swing.event.DocumentEvent e) { cambio.run(); }
                    public void removeUpdate(javax.swing.event.DocumentEvent e) { cambio.run(); }
                    public void changedUpdate(javax.swing.event.DocumentEvent e) { cambio.run(); }
                });
            }
        }
    }

    public TablaEdt getTabla() {
        sincronizarModelo();
        return tabla;
    }

    public void sincronizarModelo() {
        for (int f = 0; f < tabla.getFilas(); f++) {
            for (int c = 0; c < tabla.getColumnas(); c++) {
                JTextPane pane = panes[f][c];
                Celda celda = tabla.getCelda(f, c);
                try {
                    celda.setTexto(pane.getDocument().getText(0, pane.getDocument().getLength()));
                } catch (javax.swing.text.BadLocationException e) {
                    throw new IllegalStateException(e);
                }
                celda.setRuns(leerRuns(pane));
            }
        }
    }

    public final void pintarModelo() {
        for (int f = 0; f < tabla.getFilas(); f++) {
            for (int c = 0; c < tabla.getColumnas(); c++) {
                JTextPane pane = panes[f][c];
                Celda celda = tabla.getCelda(f, c);

                try {
                    StyledDocument contenido = pane.getStyledDocument();
                    contenido.remove(0, contenido.getLength());
                    contenido.insertString(0, celda.getTexto(), null);
                } catch (javax.swing.text.BadLocationException e) {
                    throw new IllegalStateException(e);
                }
                pane.setBackground(celda.getFondo());

                StyledDocument doc = pane.getStyledDocument();
                for (Run run : celda.getRuns()) {
                    aplicarRun(doc, run);
                }
                aplicarAlineacion(doc, celda.getAlineacion());
            }
        }
    }

    private java.util.List<Run> leerRuns(JTextPane pane) {
        java.util.List<Run> runs = new java.util.ArrayList<Run>();
        StyledDocument doc = pane.getStyledDocument();

        int inicio = 0;
        AttributeSet anterior = null;

        for (int i = 0; i < doc.getLength(); i++) {
            AttributeSet actual = doc.getCharacterElement(i).getAttributes();
            if (anterior == null) {
                anterior = actual;
                inicio = i;
            } else if (!mismoEstilo(anterior, actual)) {
                runs.add(crearRun(inicio, i - inicio, anterior));
                anterior = actual;
                inicio = i;
            }
        }
        if (anterior != null) {
            runs.add(crearRun(inicio, doc.getLength() - inicio, anterior));
        }
        return runs;
    }

    private boolean mismoEstilo(AttributeSet a, AttributeSet b) {
        return igual(StyleConstants.getFontFamily(a), StyleConstants.getFontFamily(b))
                && StyleConstants.getFontSize(a) == StyleConstants.getFontSize(b)
                && StyleConstants.isBold(a) == StyleConstants.isBold(b)
                && StyleConstants.isItalic(a) == StyleConstants.isItalic(b)
                && StyleConstants.isUnderline(a) == StyleConstants.isUnderline(b)
                && StyleConstants.isStrikeThrough(a) == StyleConstants.isStrikeThrough(b)
                && igual(StyleConstants.getForeground(a), StyleConstants.getForeground(b))
                && igual(StyleConstants.getBackground(a), StyleConstants.getBackground(b));
    }

    private boolean igual(Object a, Object b) {
        return (a == null) ? b == null : a.equals(b);
    }

    private Run crearRun(int inicio, int longitud, AttributeSet a) {
        String fuente = StyleConstants.getFontFamily(a);
        if (fuente == null) {
            fuente = "Dialog";
        }
        int tamano = StyleConstants.getFontSize(a);
        if (tamano <= 0) {
            tamano = 12;
        }

        int banderas = 0;
        if (StyleConstants.isBold(a)) {
            banderas |= 1;
        }
        if (StyleConstants.isItalic(a)) {
            banderas |= 2;
        }
        if (StyleConstants.isUnderline(a)) {
            banderas |= 4;
        }
        if (StyleConstants.isStrikeThrough(a)) {
            banderas |= 8;
        }

        Color color = StyleConstants.getForeground(a);
        if (color == null) {
            color = Color.BLACK;
        }
        Color resaltado = StyleConstants.getBackground(a);
        if (resaltado == null || resaltado.equals(paneBackgroundSinResaltar())) {
            resaltado = Color.WHITE;
        }

        return RunHelper.crear(inicio, longitud, fuente, tamano, banderas, color, resaltado);
    }

    private Color paneBackgroundSinResaltar() {
        return new JTextPane().getBackground();
    }

    private void aplicarRun(StyledDocument doc, Run run) {
        if (run == null) {
            return;
        }
        int inicio = Math.max(0, run.getInicio());
        int fin = Math.min(doc.getLength(), inicio + run.getLongitud());
        if (inicio >= fin) {
            return;
        }

        SimpleAttributeSet a = new SimpleAttributeSet();
        StyleConstants.setFontFamily(a, run.getFuente());
        StyleConstants.setFontSize(a, run.getTamano());

        int banderas = run.getBanderas();
        StyleConstants.setBold(a, (banderas & 1) != 0);
        StyleConstants.setItalic(a, (banderas & 2) != 0);
        StyleConstants.setUnderline(a, (banderas & 4) != 0);
        StyleConstants.setStrikeThrough(a, (banderas & 8) != 0);

        StyleConstants.setForeground(a, RunHelper.color(run));

        doc.setCharacterAttributes(inicio, fin - inicio, a, false);
    }

    private void aplicarAlineacion(StyledDocument doc, byte alineacion) {
        SimpleAttributeSet a = new SimpleAttributeSet();
        switch (alineacion) {
            case 1:
                StyleConstants.setAlignment(a, StyleConstants.ALIGN_CENTER);
                break;
            case 2:
                StyleConstants.setAlignment(a, StyleConstants.ALIGN_RIGHT);
                break;
            case 3:
                StyleConstants.setAlignment(a, StyleConstants.ALIGN_JUSTIFIED);
                break;
            default:
                StyleConstants.setAlignment(a, StyleConstants.ALIGN_LEFT);
                break;
        }
        doc.setParagraphAttributes(0, doc.getLength(), a, false);
    }
}
