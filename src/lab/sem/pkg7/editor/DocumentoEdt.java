/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package lab.sem.pkg7.editor;

/**
 *
 * @author ANGILI PALACIOS
 */
import java.util.ArrayList;
import java.util.List;
import lab.sem.pkg7.TablaEdt;

public class DocumentoEdt {
    private String autor;
    private String titulo;
    private long creacion;
    private long modificacion;
    private String texto;
    private List<Run> runs;
    private List<Parrafo> parrafos;
    private List<TablaEdt> tablas;

    public DocumentoEdt() {
        autor = "";
        titulo = "Sin titulo";
        creacion = System.currentTimeMillis();
        modificacion = creacion;
        texto = "";
        runs = new ArrayList<Run>();
        parrafos = new ArrayList<Parrafo>();
        parrafos.add(new Parrafo(0));
        tablas = new ArrayList<TablaEdt>();
    }

    public String getAutor() {
        return autor;
    }

    public void setAutor(String autor) {
        this.autor = autor;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public long getCreacion() {
        return creacion;
    }

    public void setCreacion(long creacion) {
        this.creacion = creacion;
    }

    public long getModificacion() {
        return modificacion;
    }

    public void setModificacion(long modificacion) {
        this.modificacion = modificacion;
    }

    public String getTexto() {
        return texto;
    }

    public void setTexto(String texto) {
        this.texto = texto;
    }

    public List<Run> getRuns() {
        return runs;
    }

    public void setRuns(List<Run> runs) {
        this.runs = runs;
    }

    public List<Parrafo> getParrafos() {
        return parrafos;
    }

    public void setParrafos(List<Parrafo> parrafos) {
        this.parrafos = parrafos;
    }

    public List<TablaEdt> getTablas() {
        return tablas;
    }

    public void setTablas(List<TablaEdt> tablas) {
        this.tablas = tablas;
    }
}