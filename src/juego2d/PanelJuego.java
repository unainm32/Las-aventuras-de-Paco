package juego2d;

import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

public class PanelJuego extends JPanel implements ActionListener, KeyListener {

    private final int ancho = 800;
    private final int alto = 600;
    private final int tamanoTile = 40;

    // Posición de Paco en píxeles
    private int pacoX = 120;
    private int pacoY = 120;
    private int velocidad = 5;

    // Estado de teclas pulsadas
    private boolean arriba, abajo, izquierda, derecha;

    private Timer timer;

    public PanelJuego() {
        setPreferredSize(new Dimension(ancho, alto));
        setBackground(new Color(34, 34, 42));
        setFocusable(true);
        addKeyListener(this);

        // ~60 FPS (16 ms por tick)
        timer = new Timer(16, this);
        timer.start();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        actualizar();
        repaint();
    }

    private void actualizar() {
        if (arriba) pacoY -= velocidad;
        if (abajo) pacoY += velocidad;
        if (izquierda) pacoX -= velocidad;
        if (derecha) pacoX += velocidad;

        // Evitar que Paco se salga de los bordes de la ventana
        if (pacoX < 0) pacoX = 0;
        if (pacoY < 0) pacoY = 0;
        if (pacoX > ancho - tamanoTile) pacoX = ancho - tamanoTile;
        if (pacoY > alto - tamanoTile) pacoY = alto - tamanoTile;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;

        // 1. Dibujar cuadrícula de casillas (estilo retro / orígenes)
        g2.setColor(new Color(55, 55, 68));
        for (int x = 0; x < ancho; x += tamanoTile) {
            for (int y = 0; y < alto; y += tamanoTile) {
                g2.drawRect(x, y, tamanoTile, tamanoTile);
            }
        }

        // 2. Dibujar a Paco (por ahora un bloque llamativo)
        g2.setColor(new Color(60, 180, 120));
        g2.fillRect(pacoX, pacoY, tamanoTile, tamanoTile);

        // Borde del personaje para que destaque
        g2.setColor(Color.WHITE);
        g2.drawRect(pacoX, pacoY, tamanoTile, tamanoTile);
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int codigo = e.getKeyCode();
        if (codigo == KeyEvent.VK_W || codigo == KeyEvent.VK_UP) arriba = true;
        if (codigo == KeyEvent.VK_S || codigo == KeyEvent.VK_DOWN) abajo = true;
        if (codigo == KeyEvent.VK_A || codigo == KeyEvent.VK_LEFT) izquierda = true;
        if (codigo == KeyEvent.VK_D || codigo == KeyEvent.VK_RIGHT) derecha = true;
    }

    @Override
    public void keyReleased(KeyEvent e) {
        int codigo = e.getKeyCode();
        if (codigo == KeyEvent.VK_W || codigo == KeyEvent.VK_UP) arriba = false;
        if (codigo == KeyEvent.VK_S || codigo == KeyEvent.VK_DOWN) abajo = false;
        if (codigo == KeyEvent.VK_A || codigo == KeyEvent.VK_LEFT) izquierda = false;
        if (codigo == KeyEvent.VK_D || codigo == KeyEvent.VK_RIGHT) derecha = false;
    }

    @Override
    public void keyTyped(KeyEvent e) {
        // No necesario aquí
    }
}