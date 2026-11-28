/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package lab.sem.pkg7.Exceptions;

/**
 *
 * @author Abril
 */
public class ArchivoTruncadoException extends EdtException {
    public ArchivoTruncadoException(){
        super("Archivo incompleto"); 
    }
    public ArchivoTruncadoException(String mensaje){
        super(mensaje); 
    }
}
