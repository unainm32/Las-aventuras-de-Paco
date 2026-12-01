package juego2d;

import javax.swing.SwingUtilities;

public class Main2D {

	public static void main(String[] args) {
		SwingUtilities.invokeLater(() -> {
			VentanaJuego ventana = new VentanaJuego();
			ventana.setVisible(true);
		});
	}
}