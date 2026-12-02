package juego2d;

import javax.swing.JFrame;

public class VentanaJuego extends JFrame {

	private static final long serialVersionUID = 1L;
	private PanelJuego panelJuego;

	public VentanaJuego() {
		setTitle("Las Aventuras de Paco - Edicion Multiverso Castizo D&D 2D (3 Mundos / 24 Zonas)");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setResizable(false);

		panelJuego = new PanelJuego();
		add(panelJuego);
		pack();

		setLocationRelativeTo(null);
		panelJuego.iniciarJuego();
	}
}