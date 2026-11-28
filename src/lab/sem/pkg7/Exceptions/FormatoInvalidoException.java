/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package lab.sem.pkg7.Exceptions;

/**
 *
 * @author Abril
 */
public class FormatoInvalidoException extends EdtException {
    public FormatoInvalidoException(){
        super("No es un archivo EDT");
     }
    public FormatoInvalidoException(String mensaje){
        super(mensaje);
    }
}
