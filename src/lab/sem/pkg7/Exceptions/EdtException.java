/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package lab.sem.pkg7.Exceptions;

/**
 *
 * @author Abril
 */
public class EdtException extends Exception{
    public EdtException(String mensaje){ 
        super(mensaje); 
    }
    
    public EdtException(String mensaje, Throwable causa){
            super(mensaje, causa); 
    }
}
