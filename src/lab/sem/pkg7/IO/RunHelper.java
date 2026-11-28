package lab.sem.pkg7.IO;

import java.awt.Color;
import lab.sem.pkg7.editor.Run;

public final class RunHelper {

    private RunHelper() {
    }

    public static Color color(Run run) {
        return new Color(run.getRojo(), run.getVerde(), run.getAzul());
    }

    public static Color resaltado(Run run) {
        if (!run.isResaltado()) {
            return Color.WHITE;
        }
        return new Color(run.getRojoFondo(), run.getVerdeFondo(), run.getAzulFondo());
    }

    public static Run crear(int inicio, int longitud, String fuente, int tamano,
                            int banderas, Color color, Color resaltado) {
        Color c = (color == null) ? Color.BLACK : color;
        Run run = new Run(inicio, longitud, fuente, (short) tamano, banderas,
                c.getRed(), c.getGreen(), c.getBlue());

        Color r = (resaltado == null) ? Color.WHITE : resaltado;
        if (r.getRed() != 255 || r.getGreen() != 255 || r.getBlue() != 255) {
            run.setResaltado(r.getRed(), r.getGreen(), r.getBlue());
        }
        return run;
    }
}
