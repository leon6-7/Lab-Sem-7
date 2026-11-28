/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package lab.sem.pkg7.editor;

/**
 *
 * @author ANGILI PALACIOS
 */
public final class EstiloCaracter {
    public static final int NEGRITA = 1;
    public static final int CURSIVA = 2;
    public static final int SUBRAYADO = 4;
    public static final int TACHADO = 8;

    private EstiloCaracter() {
    }

    public static boolean tiene(int banderas, int bit) {
        return (banderas & bit) != 0;
    }

    public static int poner(int banderas, int bit, boolean activo) {
        if (activo) {
            return banderas | bit;
        }
        return banderas & ~bit;
    }

    public static int unir(boolean negrita, boolean cursiva, boolean subrayado, boolean tachado) {
        int b = 0;
        b = poner(b, NEGRITA, negrita);
        b = poner(b, CURSIVA, cursiva);
        b = poner(b, SUBRAYADO, subrayado);
        b = poner(b, TACHADO, tachado);
        return b;
    }
}