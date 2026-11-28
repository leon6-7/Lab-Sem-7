/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package lab.sem.pkg7.editor;

/**
 *
 * @author ANGILI PALACIOS
 */
public class Run {
    private int inicio;
    private int longitud;
    private String fuente;
    private short tamano;
    private int banderas;
    private int rojo;
    private int verde;
    private int azul;
    private int rojoFondo;
    private int verdeFondo;
    private int azulFondo;
    private boolean resaltado;

    public Run(int inicio, int longitud, String fuente, short tamano, int banderas,
               int rojo, int verde, int azul) {
        this.inicio = inicio;
        this.longitud = longitud;
        this.fuente = fuente;
        this.tamano = tamano;
        this.banderas = banderas;
        this.rojo = rojo;
        this.verde = verde;
        this.azul = azul;
        this.rojoFondo = 255;
        this.verdeFondo = 255;
        this.azulFondo = 255;
        this.resaltado = false;
    }

    public int getInicio() {
        return inicio;
    }

    public void setInicio(int inicio) {
        this.inicio = inicio;
    }

    public int getLongitud() {
        return longitud;
    }

    public void setLongitud(int longitud) {
        this.longitud = longitud;
    }

    public String getFuente() {
        return fuente;
    }

    public void setFuente(String fuente) {
        this.fuente = fuente;
    }

    public short getTamano() {
        return tamano;
    }

    public void setTamano(short tamano) {
        this.tamano = tamano;
    }

    public int getBanderas() {
        return banderas;
    }

    public void setBanderas(int banderas) {
        this.banderas = banderas;
    }

    public int getRojo() {
        return rojo;
    }

    public int getVerde() {
        return verde;
    }

    public int getAzul() {
        return azul;
    }

    public void setColor(int rojo, int verde, int azul) {
        this.rojo = rojo;
        this.verde = verde;
        this.azul = azul;
    }

    public boolean isResaltado() {
        return resaltado;
    }

    public int getRojoFondo() {
        return rojoFondo;
    }

    public int getVerdeFondo() {
        return verdeFondo;
    }

    public int getAzulFondo() {
        return azulFondo;
    }

    public void setResaltado(int rojo, int verde, int azul) {
        this.resaltado = true;
        this.rojoFondo = rojo;
        this.verdeFondo = verde;
        this.azulFondo = azul;
    }

    public void quitarResaltado() {
        this.resaltado = false;
    }
}