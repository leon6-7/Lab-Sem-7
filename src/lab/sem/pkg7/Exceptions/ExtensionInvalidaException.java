/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package lab.sem.pkg7.Exceptions;

/**
 *
 * @author Abril
 */
public class ExtensionInvalidaException extends EdtException{
    public ExtensionInvalidaException(){ 
        super("La extensión debe ser .edt");
     }
    
    public ExtensionInvalidaException(String mensaje){
        super(mensaje); 
    }
}
