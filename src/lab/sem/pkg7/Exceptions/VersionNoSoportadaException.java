/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package lab.sem.pkg7.Exceptions;

/**
 *
 * @author Abril
 */
public class VersionNoSoportadaException extends EdtException {
    private final int version;
    public VersionNoSoportadaException(int version){
        super("Versión no soportada: " + version); 
        this.version = version; 
    }
    public int getVersion(){
        return version; 
    }
}
