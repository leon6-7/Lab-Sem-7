/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package lab.sem.pkg7.IO;

/**
 *
 * @author Abril
 */
public final class ConstantesEdt {
    private ConstantesEdt(){
    }
    
    public static final int MAGIC = 0x45445400, VERSION = 1;
    public static final int CABECERA = 25, ENTRADA_INDICE = 17, PIE = 4;
    public static final int METADATOS = 1, TEXTO = 2, ESTILOS = 3, PARRAFOS = 4, TABLAS = 5, IMAGENES = 6;
    public static final int COMPRIMIDO = 1, CIFRADO = 2;
    public static final int MAX_SECCIONES = 16, MAX_BYTES = 64 * 1024 * 1024;
    public static final int MIN_FUENTE = 6, MAX_FUENTE = 200, MAX_FILAS = 50, MAX_COLUMNAS = 20;
    public static final int BANDERAS_ESTILO = 15;
}
