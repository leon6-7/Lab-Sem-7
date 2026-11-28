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
import lab.sem.pkg7.ui.AdaptadorTablas;
import java.util.ArrayList;
import java.util.List;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.Element;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyledDocument;

public class AdaptadorDocumento {
    private static final String TIPO_LISTA = "edt.tipoLista";

    public static DocumentoEdt sacar(StyledDocument doc, DocumentoEdt actual) {
        DocumentoEdt salida = actual;
        if (salida == null) {
            salida = new DocumentoEdt();
        }
        String texto = "";
        try {
            texto = doc.getText(0, doc.getLength());
        } catch (BadLocationException e) {
            texto = "";
        }
        salida.setTexto(texto);
        salida.setRuns(leerRuns(doc, texto.length()));
        salida.setParrafos(leerParrafos(doc, texto.length()));
        salida.setTablas(AdaptadorTablas.leer(doc));
        return salida;
    }

    public static void poner(StyledDocument doc, DocumentoEdt modelo) {
        try {
            doc.remove(0, doc.getLength());
            String texto = modelo.getTexto();
            if (texto == null) {
                texto = "";
            }
            if (texto.length() > 0) {
                doc.insertString(0, texto, null);
            }
            List<Run> runs = modelo.getRuns();
            for (int i = 0; i < runs.size(); i++) {
                Run r = runs.get(i);
                if (r.getLongitud() <= 0 || r.getInicio() >= doc.getLength()) {
                    continue;
                }
                int len = r.getLongitud();
                if (r.getInicio() + len > doc.getLength()) {
                    len = doc.getLength() - r.getInicio();
                }
                doc.setCharacterAttributes(r.getInicio(), len, atributos(r), false);
            }
            List<Parrafo> parrafos = modelo.getParrafos();
            for (int i = 0; i < parrafos.size(); i++) {
                Parrafo p = parrafos.get(i);
                if (p.getInicio() > doc.getLength()) {
                    continue;
                }
                SimpleAttributeSet as = new SimpleAttributeSet();
                StyleConstants.setAlignment(as, alineacionSwing(p.getAlineacion()));
                StyleConstants.setLineSpacing(as, p.getInterlineado() - 1.0f);
                as.addAttribute(TIPO_LISTA, p.getLista());
                doc.setParagraphAttributes(p.getInicio(), 1, as, false);
            }
            AdaptadorTablas.colocar(doc, modelo.getTablas());
        } catch (BadLocationException e) {
            throw new IllegalArgumentException("No se pudo reconstruir el documento", e);
        }
    }

    private static List<Run> leerRuns(StyledDocument doc, int n) {
        List<Run> lista = new ArrayList<Run>();
        int pos = 0;
        while (pos < n) {
            Element el = doc.getCharacterElement(pos);
            int ini = el.getStartOffset();
            int fin = el.getEndOffset();
            if (fin > n) {
                fin = n;
            }
            if (fin > ini) {
                Run nuevo = crearRun(ini, fin - ini, el.getAttributes());
                Run anterior = lista.isEmpty() ? null : lista.get(lista.size() - 1);
                if (anterior != null && anterior.getInicio() + anterior.getLongitud() == ini
                        && mismoFormato(anterior, nuevo)) {
                    anterior.setLongitud(anterior.getLongitud() + nuevo.getLongitud());
                } else {
                    lista.add(nuevo);
                }
            }
            if (el.getEndOffset() <= pos) {
                break;
            }
            pos = el.getEndOffset();
        }
        return lista;
    }

    private static boolean mismoFormato(Run a, Run b) {
        return a.getFuente().equals(b.getFuente())
                && a.getTamano() == b.getTamano()
                && a.getBanderas() == b.getBanderas()
                && a.getRojo() == b.getRojo()
                && a.getVerde() == b.getVerde()
                && a.getAzul() == b.getAzul()
                && a.isResaltado() == b.isResaltado()
                && a.getRojoFondo() == b.getRojoFondo()
                && a.getVerdeFondo() == b.getVerdeFondo()
                && a.getAzulFondo() == b.getAzulFondo();
    }

    private static Run crearRun(int inicio, int longitud, AttributeSet a) {
        int tam = StyleConstants.getFontSize(a);
        if (tam < 6) {
            tam = 6;
        }
        if (tam > 200) {
            tam = 200;
        }
        Color c = StyleConstants.getForeground(a);
        String familia = StyleConstants.getFontFamily(a);
        int bits = EstiloCaracter.unir(
                StyleConstants.isBold(a),
                StyleConstants.isItalic(a),
                StyleConstants.isUnderline(a),
                StyleConstants.isStrikeThrough(a));
        Run r = new Run(inicio, longitud, familia, (short) tam, bits, c.getRed(), c.getGreen(), c.getBlue());
        if (a.isDefined(StyleConstants.Background)) {
            Color f = StyleConstants.getBackground(a);
            r.setResaltado(f.getRed(), f.getGreen(), f.getBlue());
        }
        return r;
    }

    private static List<Parrafo> leerParrafos(StyledDocument doc, int n) {
        List<Parrafo> lista = new ArrayList<Parrafo>();
        Element raiz = doc.getDefaultRootElement();
        for (int i = 0; i < raiz.getElementCount(); i++) {
            Element p = raiz.getElement(i);
            int ini = p.getStartOffset();
            if (ini > n) {
                continue;
            }
            Parrafo par = new Parrafo(ini);
            par.setInterlineado(1.0f + StyleConstants.getLineSpacing(p.getAttributes()));
            int al = StyleConstants.getAlignment(p.getAttributes());
            if (al == StyleConstants.ALIGN_CENTER) {
                par.setAlineacion(Parrafo.CENTRO);
            } else if (al == StyleConstants.ALIGN_RIGHT) {
                par.setAlineacion(Parrafo.DERECHA);
            } else if (al == StyleConstants.ALIGN_JUSTIFIED) {
                par.setAlineacion(Parrafo.JUSTIFICADO);
            } else {
                par.setAlineacion(Parrafo.IZQUIERDA);
            }
            Object tipo = p.getAttributes().getAttribute(TIPO_LISTA);
            if (tipo instanceof Integer) par.setLista((Integer) tipo);
            lista.add(par);
        }
        if (lista.isEmpty()) {
            lista.add(new Parrafo(0));
        }
        return lista;
    }

    private static SimpleAttributeSet atributos(Run r) {
        SimpleAttributeSet as = new SimpleAttributeSet();
        int b = r.getBanderas();
        StyleConstants.setBold(as, EstiloCaracter.tiene(b, EstiloCaracter.NEGRITA));
        StyleConstants.setItalic(as, EstiloCaracter.tiene(b, EstiloCaracter.CURSIVA));
        StyleConstants.setUnderline(as, EstiloCaracter.tiene(b, EstiloCaracter.SUBRAYADO));
        StyleConstants.setStrikeThrough(as, EstiloCaracter.tiene(b, EstiloCaracter.TACHADO));
        String familia = r.getFuente();
        if (familia == null || familia.length() == 0) {
            familia = "Dialog";
        }
        StyleConstants.setFontFamily(as, familia);
        int tam = r.getTamano();
        if (tam < 6) {
            tam = 6;
        }
        if (tam > 200) {
            tam = 200;
        }
        StyleConstants.setFontSize(as, tam);
        StyleConstants.setForeground(as, new Color(limite(r.getRojo()), limite(r.getVerde()), limite(r.getAzul())));
        if (r.isResaltado()) {
            StyleConstants.setBackground(as, new Color(limite(r.getRojoFondo()), limite(r.getVerdeFondo()), limite(r.getAzulFondo())));
        }
        return as;
    }

    private static int alineacionSwing(int alineacion) {
        if (alineacion == Parrafo.CENTRO) {
            return StyleConstants.ALIGN_CENTER;
        }
        if (alineacion == Parrafo.DERECHA) {
            return StyleConstants.ALIGN_RIGHT;
        }
        if (alineacion == Parrafo.JUSTIFICADO) {
            return StyleConstants.ALIGN_JUSTIFIED;
        }
        return StyleConstants.ALIGN_LEFT;
    }

    private static int limite(int n) {
        if (n < 0) {
            return 0;
        }
        if (n > 255) {
            return 255;
        }
        return n;
    }
}