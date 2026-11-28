/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package lab.sem.pkg7;

/**
 *
 * @author Abril
 */
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import lab.sem.pkg7.editor.VentanaPrincipal;
public class LabSem7 {

    /**
     * @param args the command line arguments
     */
    
    public static void main(String[] args) {
      try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
        }
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                new VentanaPrincipal().setVisible(true);
            }
        });
    }  // TODO code application logic here
    
}
