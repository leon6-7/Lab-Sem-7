package lab.sem.pkg7;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import lab.sem.pkg7.editor.Run;

public class Celda {

    private String texto = "";
    private List<Run> runs = new ArrayList<Run>();
    private Color fondo = Color.WHITE;
    private byte alineacion = 0;

    public Celda() {
    }

    public Celda(String texto) {
        setTexto(texto);
    }

    public String getTexto() {
        return texto;
    }

    public void setTexto(String texto) {
        this.texto = (texto == null) ? "" : texto;
    }

    public List<Run> getRuns() {
        return runs;
    }

    public void setRuns(List<Run> runs) {
        this.runs = (runs == null) ? new ArrayList<Run>() : new ArrayList<Run>(runs);
    }

    public void agregarRun(Run run) {
        if (run != null) {
            runs.add(run);
        }
    }

    public void borrarRuns() {
        runs.clear();
    }

    public Color getFondo() {
        return fondo;
    }

    public void setFondo(Color fondo) {
        this.fondo = (fondo == null) ? Color.WHITE : new Color(fondo.getRGB());
    }

    public byte getAlineacion() {
        return alineacion;
    }

    public void setAlineacion(byte alineacion) {
        if (alineacion >= 0 && alineacion <= 3) {
            this.alineacion = alineacion;
        }
    }

    public Celda copia() {
        Celda copia = new Celda(this.texto);
        copia.setRuns(this.runs);
        copia.setFondo(this.fondo);
        copia.setAlineacion(this.alineacion);
        return copia;
    }
}
