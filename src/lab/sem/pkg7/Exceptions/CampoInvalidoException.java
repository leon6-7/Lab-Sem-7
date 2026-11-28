/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package lab.sem.pkg7.Exceptions;

/**
 *
 * @author Abril
 */
public class CampoInvalidoException extends EdtException {
    public CampoInvalidoException(){
        super("Campo inválido"); 
    }
    public CampoInvalidoException(String mensaje){ 
        super(mensaje); 
    }
}
