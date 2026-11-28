/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package lab.sem.pkg7.Exceptions;

/**
 *
 * @author Abril
 */
public class ArchivoCorruptoException extends EdtException {
    public ArchivoCorruptoException() { super("CRC incorrecto"); }
    public ArchivoCorruptoException(String mensaje) { super(mensaje); }
}
