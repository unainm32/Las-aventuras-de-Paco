package juego2d;

import javax.swing.JFrame;

public class Main2D {
    public static void main(String[] args) {
        JFrame ventana = new JFrame("Las aventuras de Paco - Prototipo 2D");
        PanelJuego panel = new PanelJuego();

        ventana.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        ventana.setResizable(false);
        ventana.add(panel);
        ventana.pack();
        ventana.setLocationRelativeTo(null);
        ventana.setVisible(true);

        // Asegura que el panel reciba las pulsaciones de teclado
        panel.requestFocusInWindow();
    }
}