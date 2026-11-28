/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package lab.sem.pkg7.editor;

/**
 *
 * @author ANGILI PALACIOS
 */
public class Parrafo {
    public static final int IZQUIERDA = 0;
    public static final int CENTRO = 1;
    public static final int DERECHA = 2;
    public static final int JUSTIFICADO = 3;
    public static final int SIN_LISTA = 0;
    public static final int VINETA = 1;
    public static final int NUMERADA = 2;

    private int inicio;
    private int alineacion;
    private float interlineado;
    private int lista;

    public Parrafo(int inicio) {
        this.inicio = inicio;
        this.alineacion = IZQUIERDA;
        this.interlineado = 1.0f;
        this.lista = SIN_LISTA;
    }

    public int getInicio() {
        return inicio;
    }

    public void setInicio(int inicio) {
        this.inicio = inicio;
    }

    public int getAlineacion() {
        return alineacion;
    }

    public void setAlineacion(int alineacion) {
        this.alineacion = alineacion;
    }

    public float getInterlineado() {
        return interlineado;
    }

    public void setInterlineado(float interlineado) {
        this.interlineado = interlineado;
    }

    public int getLista() {
        return lista;
    }

    public void setLista(int lista) {
        this.lista = lista;
    }
}