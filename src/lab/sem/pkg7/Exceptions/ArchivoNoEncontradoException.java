/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package lab.sem.pkg7.Exceptions;

/**
 *
 * @author Abril
 */
public class ArchivoNoEncontradoException extends EdtException {
    public ArchivoNoEncontradoException(){ 
        super("Archivo no encontrado"); 
    }
    public ArchivoNoEncontradoException(String mensaje){ 
        super(mensaje); 
    }
}
