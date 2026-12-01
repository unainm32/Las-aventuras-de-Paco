package juego2d;

import javax.swing.JFrame;

public class VentanaJuego extends JFrame {

    public VentanaJuego(PanelJuego panel) {
        super("Las aventuras de Paco - Prototipo 2D");

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        add(panel);
        pack();
        setLocationRelativeTo(null);
        setVisible(true);

        panel.requestFocusInWindow();
    }
}