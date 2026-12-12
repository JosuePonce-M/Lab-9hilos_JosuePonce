
package sistemalogistico;

import javax.swing.SwingUtilities;
import sistemalogistico.ventanas.VentanaPrincipal;

public class SistemaLogistico {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            VentanaPrincipal ventana = new VentanaPrincipal();
            ventana.setVisible(true);
        });
    }
}