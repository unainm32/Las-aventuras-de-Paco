package juego2d;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.Point;
import java.awt.Polygon;
import java.awt.RadialGradientPaint;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Stroke;
import java.awt.Window;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.geom.Point2D;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Properties;
import java.util.Set;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

import juego2d.ModelosMundo.Cofre2D;
import juego2d.ModelosMundo.ComportamientoIA;
import juego2d.ModelosMundo.Enemigo2D;
import juego2d.ModelosMundo.EventoMapa2D;
import juego2d.ModelosMundo.Npc2D;
import juego2d.ModelosMundo.ObjetoTienda;
import juego2d.ModelosMundo.TextoFlotante;
import juego2d.ModelosMundo.TiradaVisual;
import paco.Item;
import paco.Personaje;
import paco.Rareza;
import paco.TipoArmadura;
import paco.TipoItem;

public class PanelJuego extends JPanel {

	private static final long serialVersionUID = 1L;

	// Constantes publicas requeridas por GestorMundo y ModelosMundo
	public static final int TILE = 44;
	public static final int COLS = 20;
	public static final int FILAS = 11;
	public static final int ANCHO = COLS * TILE;
	public static final int MAPA_ALTO = FILAS * TILE;
	public static final int HUD_ALTO = 165;
	public static final int ALTO_TOTAL = MAPA_ALTO + HUD_ALTO;
	private static final int TAM_PACO = 32;
	private static final String SAVE_FILE = "paco_multiverso_save.properties";

	// Tipografias y trazos cacheados
	private static final Font FONT_LOGO = new Font("SansSerif", Font.BOLD, 34);
	private static final Font FONT_BANNER = new Font("SansSerif", Font.BOLD, 20);
	private static final Font FONT_TITLE = new Font("SansSerif", Font.BOLD, 16);
	private static final Font FONT_SUBTITLE = new Font("SansSerif", Font.BOLD, 13);
	private static final Font FONT_BODY = new Font("SansSerif", Font.PLAIN, 12);
	private static final Font FONT_SMALL = new Font("SansSerif", Font.BOLD, 11);
	private static final Font FONT_TINY = new Font("SansSerif", Font.BOLD, 9);

	private static final Stroke STROKE_1 = new BasicStroke(1.2f);
	private static final Stroke STROKE_2 = new BasicStroke(2.0f);
	private static final Stroke STROKE_3 = new BasicStroke(3.2f);

	private enum Pantalla {
		MENU_PRINCIPAL, EXPLORACION, PAUSA, COMBATE, TIENDA, FICHA_H, PORTAL, GAME_OVER, VICTORIA
	}

	private enum PerfilInicial {
		EQUILIBRADO("Castizo Equilibrado", "Atributos balanceados y +10 oro extra"),
		FUERZA("Forzudo del Barrio", "+2 Fuerza y +1 Constitucion"),
		AGILIDAD("Picaro de Barra", "+2 Destreza y +1 Carisma"),
		INTELECTO("Sabio de Sobremesa", "+2 Inteligencia y +1 Sabiduria");

		final String nombre;
		final String descripcion;

		PerfilInicial(String nombre, String descripcion) {
			this.nombre = nombre;
			this.descripcion = descripcion;
		}
	}

	private static class Particula {
		double x, y, vx, vy, tam;
		int vida, vidaMax;
		Color color;

		Particula(double x, double y, double vx, double vy, double tam, int vida, Color color) {
			this.x = x;
			this.y = y;
			this.vx = vx;
			this.vy = vy;
			this.tam = tam;
			this.vida = vida;
			this.vidaMax = vida;
			this.color = color;
		}
	}

	private Personaje paco;
	private GestorMundo mundo;
	private GestorMisiones misiones;
	private MotorCombate combate;

	private double pacoX = 4 * TILE + 6;
	private double pacoY = 5 * TILE + 6;
	private int direccionPaco = 0; // 0: abajo, 1: arriba, 2: izquierda, 3: derecha
	private boolean pacoMoviendose = false;
	private int xpActual = 0;
	private int inmunidadCombateFrames = 0;
	private long tickAnimacion = 0;
	private long segundosJugados = 0;
	private int acumuladorTicksSegundo = 0;

	// Pantalla completa y escalado dinamico
	private boolean pantallaCompleta = false;
	private Rectangle ventanaBoundsPrevios = null;
	private int ventanaEstadoPrevio = JFrame.NORMAL;
	private double renderScale = 1.0;
	private double renderOffsetX = 0.0;
	private double renderOffsetY = 0.0;

	// Estado de autoguardado y vista previa
	private int indicadorAutoSaveFrames = 0;
	private String textoIndicadorSave = "AUTOGUARDADO";
	private boolean existeGuardado = false;
	private String resumenGuardado = "No hay ninguna partida guardada todavia.";
	private boolean windowHookRegistrado = false;

	// Efectos visuales
	private final List<Particula> particulas = new ArrayList<>();
	private int shakeFrames = 0;
	private int shakeIntensidad = 0;
	private int bannerZonaFrames = 0;
	private String bannerZonaTitulo = "";
	private String bannerZonaSubtitulo = "";

	// Animaciones de combate
	private double hpVisualPaco = 20;
	private double hpVisualEnemigo = 20;
	private int ultimoHpPaco = -1;
	private int ultimoHpEnemigo = -1;
	private int lungeJugador = 0;
	private int lungeEnemigo = 0;
	private int flashJugador = 0;
	private int flashEnemigo = 0;
	private int slashJugadorFrames = 0;
	private int slashEnemigoFrames = 0;

	private Pantalla pantalla = Pantalla.MENU_PRINCIPAL;
	private final List<String> logs = new ArrayList<>();
	private final List<TextoFlotante> textosFlotantes = new ArrayList<>();
	private final TiradaVisual dadoVisual = new TiradaVisual();
	private final Set<Integer> teclasActivas = new HashSet<>();
	private Timer bucleTimer;

	// Navegacion de menus e interfaces + hitboxes clicables
	private int selMenuPrincipal = 0;
	private int selPerfilInicial = 0;
	private boolean mostrandoAyudaMenu = false;
	private final List<Rectangle> botonesMenuPrincipal = new ArrayList<>();

	private int selMenuPausa = 0;
	private final List<Rectangle> botonesMenuPausa = new ArrayList<>();

	private int tabFicha = 0;
	private int selMochila = 0;
	private int selLore = 0;
	private final List<Rectangle> tabsFichaRects = new ArrayList<>();
	private final List<Rectangle> slotsMochilaRects = new ArrayList<>();
	private Rectangle botonEquiparRect = new Rectangle();
	private Rectangle botonVenderFichaRect = new Rectangle();

	private int tabTienda = 0;
	private int selTienda = 0;
	private List<ObjetoTienda> tiendaActiva = new ArrayList<>();
	private String tituloTiendaActiva = "";
	private final List<Rectangle> tabsTiendaRects = new ArrayList<>();
	private final List<Rectangle> filasTiendaRects = new ArrayList<>();

	private int selPortal = 0;
	private int selPocionCombate = 0;

	public PanelJuego() {
		setPreferredSize(new Dimension(ANCHO, ALTO_TOTAL));
		setBackground(new Color(10, 11, 16));
		setFocusable(true);

		prepararObjetosBase();
		actualizarInfoGuardado();
		selMenuPrincipal = existeGuardado ? 0 : 1;

		addKeyListener(new KeyAdapter() {
			@Override
			public void keyPressed(KeyEvent e) {
				int code = e.getKeyCode();
				if (code == KeyEvent.VK_F11 || (code == KeyEvent.VK_ENTER && e.isAltDown())) {
					alternarPantallaCompleta();
					return;
				}
				teclasActivas.add(code);
				procesarTecla(code);
				repaint();
			}

			@Override
			public void keyReleased(KeyEvent e) {
				teclasActivas.remove(e.getKeyCode());
			}
		});

		MouseAdapter raton = new MouseAdapter() {
			@Override
			public void mouseMoved(MouseEvent e) {
				Point p = aCoordenadasLogicas(e.getX(), e.getY());
				manejarMovimientoRaton(p.x, p.y);
			}

			@Override
			public void mouseClicked(MouseEvent e) {
				requestFocusInWindow();
				Point p = aCoordenadasLogicas(e.getX(), e.getY());
				manejarClicRaton(p.x, p.y, e.getClickCount());
			}
		};
		addMouseListener(raton);
		addMouseMotionListener(raton);
	}

	private Point aCoordenadasLogicas(int mx, int my) {
		double lx = (mx - renderOffsetX) / Math.max(0.1, renderScale);
		double ly = (my - renderOffsetY) / Math.max(0.1, renderScale);
		return new Point((int) lx, (int) ly);
	}

	public void alternarPantallaCompleta() {
		Window win = SwingUtilities.getWindowAncestor(this);
		if (!(win instanceof JFrame frame)) return;

		pantallaCompleta = !pantallaCompleta;
		if (pantallaCompleta) {
			ventanaBoundsPrevios = frame.getBounds();
			ventanaEstadoPrevio = frame.getExtendedState();
		}

		frame.dispose();
		if (pantallaCompleta) {
			frame.setUndecorated(true);
			Rectangle screenBounds = GraphicsEnvironment.getLocalGraphicsEnvironment()
					.getDefaultScreenDevice().getDefaultConfiguration().getBounds();
			frame.setBounds(screenBounds);
			frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
		} else {
			frame.setUndecorated(false);
			if (ventanaBoundsPrevios != null) {
				frame.setBounds(ventanaBoundsPrevios);
			}
			frame.setExtendedState(ventanaEstadoPrevio);
			if (ventanaBoundsPrevios == null) {
				frame.pack();
				frame.setLocationRelativeTo(null);
			}
		}
		frame.setVisible(true);
		SwingUtilities.invokeLater(this::requestFocusInWindow);
		repaint();
	}

	private void prepararObjetosBase() {
		this.paco = ReglasDnD.crearPacoRapido();
		this.mundo = new GestorMundo();
		this.misiones = new GestorMisiones();
		this.combate = new MotorCombate(paco, mundo, misiones, this);
		this.xpActual = 0;
		this.inmunidadCombateFrames = 0;
		this.segundosJugados = 0;
		this.hpVisualPaco = paco.getVida();
		this.ultimoHpPaco = paco.getVida();
		this.logs.clear();
		this.textosFlotantes.clear();
		this.particulas.clear();
		this.teclasActivas.clear();

		redisenarTopologiaYMapasMundos();
		colocarJugadorEnSpawnSeguro(5 * TILE + 6, 5 * TILE + 6);
	}

	// =========================================================================
	// DISENO ARQUITECTONICO Y TOPOLOGIA UNICA POR MUNDO (3 DISENOS DISTINTOS)
	// =========================================================================

	private int obtenerZonaEste(int m, int z) {
		return switch (m) {
			case 0 -> switch (z) { // Mundo 0: Cruz del Barrio + Galeria Subterranea
				case 0 -> 1;
				case 1 -> 2;
				case 4 -> 5;
				case 6 -> 7;
				default -> -1;
			};
			case 1 -> switch (z) { // Mundo 1: Archipielago Costero en Zig-Zag
				case 1 -> 2;
				case 2 -> 4;
				case 5 -> 6;
				default -> -1;
			};
			default -> switch (z) { // Mundo 2: Espiral Burocratica del Catastro
				case 1 -> 2;
				case 2 -> 3;
				case 5 -> 6;
				default -> -1;
			};
		};
	}

	private int obtenerZonaOeste(int m, int z) {
		return switch (m) {
			case 0 -> switch (z) {
				case 1 -> 0;
				case 2 -> 1;
				case 5 -> 4;
				case 7 -> 6;
				default -> -1;
			};
			case 1 -> switch (z) {
				case 2 -> 1;
				case 4 -> 2;
				case 6 -> 5;
				default -> -1;
			};
			default -> switch (z) {
				case 2 -> 1;
				case 3 -> 2;
				case 6 -> 5;
				default -> -1;
			};
		};
	}

	private int obtenerZonaNorte(int m, int z) {
		return switch (m) {
			case 0 -> switch (z) {
				case 0 -> 3;
				case 4 -> 0;
				case 5 -> 2;
				case 6 -> 5;
				default -> -1;
			};
			case 1 -> switch (z) {
				case 1 -> 0;
				case 2 -> 3;
				case 5 -> 4;
				case 6 -> 7;
				default -> -1;
			};
			default -> switch (z) {
				case 0 -> 1;
				case 4 -> 3;
				case 5 -> 4;
				case 6 -> 7;
				default -> -1;
			};
		};
	}

	private int obtenerZonaSur(int m, int z) {
		return switch (m) {
			case 0 -> switch (z) {
				case 3 -> 0;
				case 0 -> 4;
				case 2 -> 5;
				case 5 -> 6;
				default -> -1;
			};
			case 1 -> switch (z) {
				case 0 -> 1;
				case 3 -> 2;
				case 4 -> 5;
				case 7 -> 6;
				default -> -1;
			};
			default -> switch (z) {
				case 1 -> 0;
				case 3 -> 4;
				case 4 -> 5;
				case 7 -> 6;
				default -> -1;
			};
		};
	}

	private void redisenarTopologiaYMapasMundos() {
		for (int m = 0; m < GestorMundo.TOTAL_MUNDOS; m++) {
			for (int z = 0; z < 8; z++) {
				construirSalaUnica(m, z);
				reubicarEntidadesEnSala(m, z);
			}
		}
	}

	private void construirSalaUnica(int m, int z) {
		int[][] map = mundo.mapas[m][z];
		int borde = (m == 0 && z >= 6) || m == 2 ? GestorMundo.ROCA : (m == 1 ? GestorMundo.AGUA : GestorMundo.ARBOL);

		for (int f = 0; f < FILAS; f++) {
			for (int c = 0; c < COLS; c++) {
				if (f == 0 || f == FILAS - 1 || c == 0 || c == COLS - 1) {
					map[f][c] = borde;
				} else {
					map[f][c] = 0;
				}
			}
		}

		if (m == 0) {
			construirArquitecturaMundo0(map, z);
		} else if (m == 1) {
			construirArquitecturaMundo1(map, z);
		} else {
			construirArquitecturaMundo2(map, z);
		}

		int cx = 10, cy = 5;
		if (obtenerZonaOeste(m, z) >= 0) {
			for (int f = 4; f <= 6; f++) map[f][0] = GestorMundo.CAMINO;
			trazarCamino(map, 1, cy, cx, cy);
		}
		if (obtenerZonaEste(m, z) >= 0) {
			for (int f = 4; f <= 6; f++) map[f][COLS - 1] = GestorMundo.CAMINO;
			trazarCamino(map, cx, cy, COLS - 2, cy);
		}
		if (obtenerZonaNorte(m, z) >= 0) {
			for (int c = 9; c <= 10; c++) map[0][c] = GestorMundo.CAMINO;
			trazarCamino(map, cx, 1, cx, cy);
		}
		if (obtenerZonaSur(m, z) >= 0) {
			for (int c = 9; c <= 10; c++) map[FILAS - 1][c] = GestorMundo.CAMINO;
			trazarCamino(map, cx, cy, cx, FILAS - 2);
		}

		if (m == 0) {
			if (z == 0) {
				map[2][3] = GestorMundo.PORTAL;
				map[8][16] = GestorMundo.HOGUERA;
			} else if (z == 3) {
				map[3][10] = GestorMundo.HOGUERA;
				map[3][15] = GestorMundo.MONOLITO;
			} else if (z == 4) {
				map[7][4] = GestorMundo.MONOLITO;
			} else if (z == 6) {
				map[2][4] = GestorMundo.HOGUERA;
			}
		} else if (m == 1) {
			if (z == 0) {
				map[2][16] = GestorMundo.PORTAL;
				map[2][4] = GestorMundo.HOGUERA;
			} else if (z == 3) {
				map[3][10] = GestorMundo.MONOLITO;
			} else if (z == 6) {
				map[8][5] = GestorMundo.HOGUERA;
				map[8][15] = GestorMundo.MONOLITO;
			}
		} else {
			if (z == 0) {
				map[8][3] = GestorMundo.PORTAL;
				map[8][16] = GestorMundo.MONOLITO;
			} else if (z == 2) {
				map[2][16] = GestorMundo.MONOLITO;
			} else if (z == 5) {
				map[8][4] = GestorMundo.HOGUERA;
			} else if (z == 6) {
				map[8][15] = GestorMundo.HOGUERA;
			}
		}
	}

	private void construirArquitecturaMundo0(int[][] map, int z) {
		switch (z) {
			case 0 -> { // Plaza del Barrio con fuente central y parterres en las esquinas
				for (int f = 4; f <= 6; f++) {
					for (int c = 8; c <= 11; c++) map[f][c] = GestorMundo.CAMINO;
				}
				map[5][9] = GestorMundo.AGUA;
				map[5][10] = GestorMundo.AGUA;
				map[2][6] = GestorMundo.ARBOL;
				map[2][13] = GestorMundo.ARBOL;
				map[8][6] = GestorMundo.ARBOL;
				map[8][13] = GestorMundo.ARBOL;
			}
			case 1 -> { // Callejon de las Tapas con terrazas alternas
				for (int c = 3; c <= 16; c += 4) {
					map[2][c] = GestorMundo.ARBOL;
					map[8][c + 1] = GestorMundo.ARBOL;
				}
				map[3][7] = GestorMundo.ROCA;
				map[7][12] = GestorMundo.ROCA;
			}
			case 2 -> { // Parque con estanque curvo y arboleda
				map[2][14] = GestorMundo.AGUA;
				map[2][15] = GestorMundo.AGUA;
				map[3][15] = GestorMundo.AGUA;
				map[3][16] = GestorMundo.AGUA;
				map[2][4] = GestorMundo.ARBOL;
				map[3][5] = GestorMundo.ARBOL;
				map[8][4] = GestorMundo.ARBOL;
			}
			case 3 -> { // Soportal Norte acogedor
				for (int c = 3; c <= 16; c++) {
					if (c != 9 && c != 10) map[1][c] = GestorMundo.ROCA;
				}
				map[4][4] = GestorMundo.ARBOL;
				map[4][15] = GestorMundo.ARBOL;
			}
			case 4 -> { // Descampado del Metro con muros en ruinas
				for (int c = 4; c <= 7; c++) map[3][c] = GestorMundo.ROCA;
				for (int c = 12; c <= 15; c++) map[7][c] = GestorMundo.ROCA;
				map[2][15] = GestorMundo.ARBOL;
			}
			case 5 -> { // Boca de las Minas Urbanas
				map[2][5] = GestorMundo.ROCA;
				map[2][6] = GestorMundo.ROCA;
				map[8][5] = GestorMundo.ROCA;
				map[8][6] = GestorMundo.ROCA;
				map[2][14] = GestorMundo.ROCA;
				map[8][14] = GestorMundo.ROCA;
			}
			case 6 -> { // Galeria Subterranea con columnas de piedra y charcos
				for (int f = 1; f < FILAS - 1; f++) {
					map[f][1] = GestorMundo.ROCA;
					map[f][COLS - 2] = GestorMundo.ROCA;
				}
				map[3][7] = GestorMundo.ROCA;
				map[7][7] = GestorMundo.ROCA;
				map[3][13] = GestorMundo.ROCA;
				map[7][13] = GestorMundo.ROCA;
				map[2][16] = GestorMundo.AGUA;
				map[8][16] = GestorMundo.AGUA;
			}
			case 7 -> { // Arena Circular del Jefe Final M1
				for (int f = 1; f < FILAS - 1; f++) {
					for (int c = 1; c < COLS - 1; c++) {
						double dist = Math.hypot(c - 11.5, (f - 5.0) * 1.4);
						if (dist > 7.5 && c > 3) map[f][c] = GestorMundo.ROCA;
					}
				}
				map[3][8] = GestorMundo.ROCA;
				map[7][8] = GestorMundo.ROCA;
			}
		}
	}

	private void construirArquitecturaMundo1(int[][] map, int z) {
		switch (z) {
			case 0 -> { // Paseo Maritimo Superior + Orilla de Arena
				for (int c = 2; c <= 17; c++) map[3][c] = GestorMundo.CAMINO;
				map[2][7] = GestorMundo.ARBOL;
				map[2][12] = GestorMundo.ARBOL;
				map[7][3] = GestorMundo.ROCA;
				map[7][16] = GestorMundo.ROCA;
			}
			case 1 -> { // Playa con Lagunas Turquesas y Palmeras
				for (int f = 2; f <= 3; f++) {
					for (int c = 3; c <= 6; c++) map[f][c] = GestorMundo.AGUA;
				}
				for (int f = 7; f <= 8; f++) {
					for (int c = 13; c <= 16; c++) map[f][c] = GestorMundo.AGUA;
				}
				map[2][14] = GestorMundo.ARBOL;
				map[8][4] = GestorMundo.ARBOL;
			}
			case 2 -> { // Chiringuito con Pasarela de Madera
				for (int f = 4; f <= 6; f++) {
					for (int c = 6; c <= 14; c++) map[f][c] = GestorMundo.CAMINO;
				}
				map[2][4] = GestorMundo.ARBOL;
				map[2][15] = GestorMundo.ARBOL;
				map[8][5] = GestorMundo.ARBOL;
				map[8][15] = GestorMundo.ARBOL;
			}
			case 3 -> { // Cala Escondida rodeada de Arrecifes
				for (int f = 1; f <= 3; f++) {
					map[f][2] = GestorMundo.ROCA;
					map[f][COLS - 3] = GestorMundo.ROCA;
				}
				map[2][5] = GestorMundo.ARBOL;
				map[2][14] = GestorMundo.ARBOL;
				map[6][4] = GestorMundo.AGUA;
				map[6][15] = GestorMundo.AGUA;
			}
			case 4 -> { // Espigon Estrecho sobre el Mar
				for (int c = 2; c <= 17; c++) {
					map[1][c] = GestorMundo.AGUA;
					map[2][c] = GestorMundo.AGUA;
					map[8][c] = GestorMundo.AGUA;
					map[9][c] = GestorMundo.AGUA;
				}
				for (int c = 1; c <= 18; c++) {
					map[4][c] = GestorMundo.CAMINO;
					map[5][c] = GestorMundo.CAMINO;
					map[6][c] = GestorMundo.CAMINO;
				}
			}
			case 5 -> { // Terraza del Bingo Nocturno
				map[3][5] = GestorMundo.ARBOL;
				map[3][14] = GestorMundo.ARBOL;
				map[7][5] = GestorMundo.ARBOL;
				map[7][14] = GestorMundo.ARBOL;
				map[2][10] = GestorMundo.ROCA;
			}
			case 6 -> { // Balneario Termal con Piscinas Simetricas
				for (int f = 2; f <= 3; f++) {
					for (int c = 4; c <= 7; c++) map[f][c] = GestorMundo.AGUA;
					for (int c = 12; c <= 15; c++) map[f][c] = GestorMundo.AGUA;
				}
				map[7][10] = GestorMundo.ARBOL;
			}
			case 7 -> { // Isla del Trono del Jefe Final M2
				for (int f = 1; f < FILAS - 1; f++) {
					map[f][1] = GestorMundo.AGUA;
					map[f][2] = GestorMundo.AGUA;
					map[f][COLS - 2] = GestorMundo.AGUA;
					map[f][COLS - 3] = GestorMundo.AGUA;
				}
				map[2][5] = GestorMundo.ARBOL;
				map[2][14] = GestorMundo.ARBOL;
				map[3][7] = GestorMundo.ROCA;
				map[3][12] = GestorMundo.ROCA;
			}
		}
	}

	private void construirArquitecturaMundo2(int[][] map, int z) {
		switch (z) {
			case 0 -> { // Vestibulo de Ventanillas con Alfombra Roja
				for (int f = 2; f <= 8; f++) {
					map[f][9] = GestorMundo.CAMINO;
					map[f][10] = GestorMundo.CAMINO;
				}
				map[3][5] = GestorMundo.ROCA;
				map[3][14] = GestorMundo.ROCA;
				map[6][5] = GestorMundo.ARBOL;
				map[6][14] = GestorMundo.ARBOL;
			}
			case 1 -> { // Pasillo en Zig-Zag de Archivadores
				for (int f = 2; f <= 6; f++) map[f][6] = GestorMundo.ARBOL;
				for (int f = 4; f <= 8; f++) map[f][13] = GestorMundo.ARBOL;
			}
			case 2 -> { // Sala de Expedientes con Pasillos Paralelos
				for (int c = 4; c <= 7; c++) {
					map[3][c] = GestorMundo.ARBOL;
					map[7][c] = GestorMundo.ARBOL;
				}
				for (int c = 12; c <= 15; c++) {
					map[3][c] = GestorMundo.ARBOL;
					map[7][c] = GestorMundo.ARBOL;
				}
			}
			case 3 -> { // Sala de Fotocopias y Columnas
				int[][] cols = { {4,3}, {15,3}, {4,7}, {15,7}, {10,3} };
				for (int[] p : cols) map[p[1]][p[0]] = GestorMundo.ROCA;
			}
			case 4 -> { // Negociado con Fosos de Tinta/Cafe
				for (int f = 2; f <= 8; f++) {
					if (f != 5) {
						map[f][5] = GestorMundo.AGUA;
						map[f][14] = GestorMundo.AGUA;
					}
				}
			}
			case 5 -> { // Sotano de Sellos Caducados
				for (int c = 5; c <= 14; c += 3) {
					map[3][c] = GestorMundo.ARBOL;
					map[7][c] = GestorMundo.ROCA;
				}
			}
			case 6 -> { // Antesala de Seguridad del Subinspector
				map[3][6] = GestorMundo.ROCA;
				map[3][13] = GestorMundo.ROCA;
				map[7][6] = GestorMundo.ROCA;
				map[7][13] = GestorMundo.ROCA;
			}
			case 7 -> { // Boveda Blindada del Gran Inspector (Jefe Final M3)
				for (int c = 4; c <= 15; c++) {
					if (c != 9 && c != 10) {
						map[2][c] = GestorMundo.AGUA;
						map[8][c] = GestorMundo.AGUA;
					}
				}
				for (int f = 3; f <= 7; f++) {
					map[f][4] = GestorMundo.AGUA;
					map[f][15] = GestorMundo.AGUA;
				}
				map[4][7] = GestorMundo.ROCA;
				map[4][12] = GestorMundo.ROCA;
			}
		}
	}

	private void trazarCamino(int[][] map, int x1, int y1, int x2, int y2) {
		int x = x1, y = y1;
		while (x != x2) {
			if (map[y][x] == 0 || map[y][x] == GestorMundo.AGUA) map[y][x] = GestorMundo.CAMINO;
			x += (x2 > x) ? 1 : -1;
		}
		while (y != y2) {
			if (map[y][x] == 0 || map[y][x] == GestorMundo.AGUA) map[y][x] = GestorMundo.CAMINO;
			y += (y2 > y) ? 1 : -1;
		}
		if (map[y][x] == 0) map[y][x] = GestorMundo.CAMINO;
	}

	private void reubicarEntidadesEnSala(int m, int z) {
		int[][] map = mundo.mapas[m][z];
		boolean[][] ocupado = new boolean[FILAS][COLS];

		for (int f = 0; f < FILAS; f++) {
			for (int c = 0; c < COLS; c++) {
				int t = map[f][c];
				if (t != 0 && t != GestorMundo.CAMINO) ocupado[f][c] = true;
				if (c <= 1 || c >= COLS - 2 || f <= 1 || f >= FILAS - 2) ocupado[f][c] = true;
			}
		}

		// Puntos rotados por mundo para que cada uno tenga una disposicion unica
		int[][] puntosNpc = (m == 0) ? new int[][] { {6, 3}, {13, 3}, {6, 7}, {13, 7} }
				: (m == 1 ? new int[][] { {4, 5}, {15, 5}, {7, 3}, {12, 7} }
						: new int[][] { {13, 3}, {6, 7}, {14, 6}, {5, 4} });
		int idxNpc = 0;
		for (Npc2D npc : mundo.npcs) {
			if (npc.mundo == m && npc.zona == z) {
				Point pt = buscarCasillaLibreCercana(map, ocupado,
						puntosNpc[idxNpc % puntosNpc.length][0],
						puntosNpc[idxNpc % puntosNpc.length][1]);
				npc.col = pt.x;
				npc.fila = pt.y;
				ocupado[pt.y][pt.x] = true;
				idxNpc++;
			}
		}

		int[][] puntosCofre = { {16, 2}, {3, 8}, {16, 8}, {3, 2}, {15, 4}, {4, 6} };
		int idxCofre = 0;
		for (Cofre2D cofre : mundo.cofres) {
			if (cofre.mundo == m && cofre.zona == z) {
				Point pt = buscarCasillaLibreCercana(map, ocupado,
						puntosCofre[(idxCofre + m * 2) % puntosCofre.length][0],
						puntosCofre[(idxCofre + z) % puntosCofre.length][1]);
				cofre.col = pt.x;
				cofre.fila = pt.y;
				ocupado[pt.y][pt.x] = true;
				idxCofre++;
			}
		}

		int[][] puntosEv = { {8, 3}, {12, 7}, {7, 6}, {13, 4} };
		int idxEv = 0;
		for (EventoMapa2D ev : mundo.eventosMapa) {
			if (ev.mundo == m && ev.zona == z) {
				Point pt = buscarCasillaLibreCercana(map, ocupado,
						puntosEv[(idxEv + m) % puntosEv.length][0],
						puntosEv[(idxEv + m) % puntosEv.length][1]);
				ev.col = pt.x;
				ev.fila = pt.y;
				if ("PUERTA".equals(ev.tipo) && !ev.resuelto) {
					map[pt.y][pt.x] = GestorMundo.ROCA;
				}
				ocupado[pt.y][pt.x] = true;
				idxEv++;
			}
		}

		int[][] puntosEn = { {11, 5}, {14, 4}, {14, 6}, {8, 4}, {8, 6}, {12, 3} };
		int idxEn = 0;
		for (Enemigo2D en : mundo.enemigos) {
			if (en.mundo == m && en.zona == z) {
				int prefX = (en.esJefeFinal() || en.esMiniboss()) ? 10 : puntosEn[(idxEn + m) % puntosEn.length][0];
				int prefY = (en.esJefeFinal() || en.esMiniboss()) ? 5 : puntosEn[(idxEn + m) % puntosEn.length][1];
				Point pt = buscarCasillaLibreCercana(map, ocupado, prefX, prefY);
				en.x = pt.x * TILE + 6;
				en.y = pt.y * TILE + 6;
				en.origenX = en.x;
				en.origenY = en.y;
				ocupado[pt.y][pt.x] = true;
				idxEn++;
			}
		}
	}

	private Point buscarCasillaLibreCercana(int[][] map, boolean[][] ocupado, int prefCol, int prefFila) {
		Point mejor = new Point(10, 5);
		double mejorDist = Double.MAX_VALUE;
		for (int f = 2; f < FILAS - 2; f++) {
			for (int c = 2; c < COLS - 2; c++) {
				int t = map[f][c];
				if (!ocupado[f][c] && (t == 0 || t == GestorMundo.CAMINO)) {
					double d = Math.hypot(c - prefCol, f - prefFila);
					if (d < mejorDist) {
						mejorDist = d;
						mejor = new Point(c, f);
					}
				}
			}
		}
		return mejor;
	}

	private void iniciarNuevaPartidaConPerfil(PerfilInicial perfil) {
		prepararObjetosBase();
		switch (perfil) {
			case EQUILIBRADO -> misiones.oroJugador += 10;
			case FUERZA -> {
				paco.getEst().setFuerza(paco.getEst().getFuerza() + 2);
				paco.getEst().setConstitucion(paco.getEst().getConstitucion() + 1);
			}
			case AGILIDAD -> {
				paco.getEst().setDestreza(paco.getEst().getDestreza() + 2);
				paco.getEst().setCarisma(paco.getEst().getCarisma() + 1);
			}
			case INTELECTO -> {
				paco.getEst().setInteligencia(paco.getEst().getInteligencia() + 2);
				paco.getEst().setSabiduria(paco.getEst().getSabiduria() + 1);
			}
		}
		ReglasDnD.recalcularDerivados(paco, 0);
		paco.setVida(paco.getVida_total());
		hpVisualPaco = paco.getVida();
		ultimoHpPaco = paco.getVida();

		pantalla = Pantalla.EXPLORACION;
		mostrarBannerZona();
		agregarLog("¡Comienza la aventura (" + perfil.nombre + ")! [ESC] Pausa | [H] Inventario | [F11] Pantalla Completa");
		guardarPartida(true);
	}

	public void iniciarJuego() {
		requestFocusInWindow();
		registrarHookCierreVentana();
		if (bucleTimer != null) bucleTimer.stop();
		bucleTimer = new Timer(33, e -> {
			tickAnimacion++;
			if (dadoVisual.framesRestantes > 0) dadoVisual.framesRestantes--;
			if (dadoVisual.framesGiro > 0) dadoVisual.framesGiro--;
			if (inmunidadCombateFrames > 0) inmunidadCombateFrames--;
			if (shakeFrames > 0) shakeFrames--;
			if (bannerZonaFrames > 0) bannerZonaFrames--;
			if (indicadorAutoSaveFrames > 0) indicadorAutoSaveFrames--;
			if (lungeJugador > 0) lungeJugador--;
			if (lungeEnemigo > 0) lungeEnemigo--;
			if (flashJugador > 0) flashJugador--;
			if (flashEnemigo > 0) flashEnemigo--;
			if (slashJugadorFrames > 0) slashJugadorFrames--;
			if (slashEnemigoFrames > 0) slashEnemigoFrames--;

			if (pantalla != Pantalla.MENU_PRINCIPAL && pantalla != Pantalla.PAUSA
					&& pantalla != Pantalla.GAME_OVER && pantalla != Pantalla.VICTORIA) {
				acumuladorTicksSegundo++;
				if (acumuladorTicksSegundo >= 30) {
					acumuladorTicksSegundo = 0;
					segundosJugados++;
				}
			}

			hpVisualPaco += (paco.getVida() - hpVisualPaco) * 0.18;
			if (combate.enemigoActual != null) {
				if (ultimoHpEnemigo != -1 && combate.enemigoActual.vida < ultimoHpEnemigo) {
					flashEnemigo = 8;
					lungeJugador = 8;
					slashJugadorFrames = 10;
					activarSacudida(5, 4);
					generarExplosionParticulas(ANCHO - 260, 215, new Color(255, 195, 70), 16);
					mostrarTextoFlotante(ANCHO - 275, 155, "-" + (ultimoHpEnemigo - combate.enemigoActual.vida) + " PV", new Color(255, 220, 85));
				}
				ultimoHpEnemigo = combate.enemigoActual.vida;
				hpVisualEnemigo += (combate.enemigoActual.vida - hpVisualEnemigo) * 0.18;
			} else {
				ultimoHpEnemigo = -1;
			}

			if (ultimoHpPaco != -1 && paco.getVida() < ultimoHpPaco) {
				int dano = ultimoHpPaco - paco.getVida();
				flashJugador = 8;
				if (pantalla == Pantalla.COMBATE) {
					lungeEnemigo = 8;
					slashEnemigoFrames = 10;
					mostrarTextoFlotante(235, 180, "-" + dano + " PV", new Color(255, 85, 85));
				}
				activarSacudida(7, 6);
				generarExplosionParticulas(
						pantalla == Pantalla.COMBATE ? 250 : pacoX + 16,
						pantalla == Pantalla.COMBATE ? 235 : pacoY + 16,
						new Color(235, 65, 65), 14);
			}
			ultimoHpPaco = paco.getVida();

			actualizarParticulas();

			Iterator<TextoFlotante> it = textosFlotantes.iterator();
			while (it.hasNext()) {
				TextoFlotante tf = it.next();
				tf.y -= 0.55;
				tf.framesRestantes--;
				if (tf.framesRestantes <= 0) it.remove();
			}

			if (pantalla == Pantalla.MENU_PRINCIPAL) {
				if (tickAnimacion % 3 == 0) {
					particulas.add(new Particula(
							Math.random() * ANCHO, ALTO_TOTAL,
							(Math.random() - 0.5) * 0.6, -0.7 - Math.random() * 1.1,
							3.2, 140, Math.random() < 0.5 ? new Color(155, 110, 255) : new Color(245, 200, 85)));
				}
			} else if (pantalla == Pantalla.EXPLORACION) {
				generarParticulasAmbientales();
				actualizarMovimientoContinuo();
				actualizarIAEnemigos();
			}
			repaint();
		});
		bucleTimer.start();
	}

	private void registrarHookCierreVentana() {
		if (windowHookRegistrado) return;
		Window win = SwingUtilities.getWindowAncestor(this);
		if (win != null) {
			windowHookRegistrado = true;
			win.addWindowListener(new WindowAdapter() {
				@Override
				public void windowClosing(WindowEvent e) {
					if (pantalla != Pantalla.MENU_PRINCIPAL && pantalla != Pantalla.GAME_OVER) {
						guardarPartida(true);
					}
				}
			});
		}
	}

	private void activarSacudida(int frames, int intensidad) {
		this.shakeFrames = Math.max(this.shakeFrames, frames);
		this.shakeIntensidad = Math.max(this.shakeIntensidad, intensidad);
	}

	private void mostrarBannerZona() {
		this.bannerZonaTitulo = mundo.nombresZonas[mundo.mundoActual][mundo.zonaActual];
		this.bannerZonaSubtitulo = mundo.nombresMundos[mundo.mundoActual];
		this.bannerZonaFrames = 75;
	}

	private void generarExplosionParticulas(double x, double y, Color color, int cantidad) {
		for (int i = 0; i < cantidad; i++) {
			double ang = (Math.PI * 2 * i) / cantidad + (Math.random() * 0.4);
			double vel = 1.2 + Math.random() * 2.8;
			particulas.add(new Particula(
					x, y, Math.cos(ang) * vel, Math.sin(ang) * vel,
					3 + Math.random() * 3.5, 16 + (int) (Math.random() * 12), color));
		}
	}

	private void generarParticulasAmbientales() {
		int[][] mapa = mundo.mapas[mundo.mundoActual][mundo.zonaActual];
		for (int f = 0; f < FILAS; f++) {
			for (int c = 0; c < COLS; c++) {
				int t = mapa[f][c];
				if (t == GestorMundo.HOGUERA && tickAnimacion % 3 == 0) {
					double px = c * TILE + TILE / 2.0 + (Math.random() - 0.5) * 10;
					double py = f * TILE + TILE / 2.0;
					Color cFuego = Math.random() < 0.5 ? new Color(255, 180, 50) : new Color(255, 95, 35);
					particulas.add(new Particula(px, py, (Math.random() - 0.5) * 0.6, -0.8 - Math.random() * 0.9, 3.2, 22, cFuego));
				} else if (t == GestorMundo.PORTAL && tickAnimacion % 2 == 0) {
					double ang = Math.random() * Math.PI * 2;
					double r = 14 + Math.random() * 6;
					double px = c * TILE + TILE / 2.0 + Math.cos(ang) * r;
					double py = f * TILE + TILE / 2.0 + Math.sin(ang) * r;
					particulas.add(new Particula(px, py, -Math.sin(ang) * 0.7, Math.cos(ang) * 0.7 - 0.3, 3.0, 20, new Color(165, 115, 255)));
				}
			}
		}
		if (tickAnimacion % 7 == 0) {
			Color ambiente = mundo.mundoActual == 0 ? new Color(210, 255, 130, 155)
					: (mundo.mundoActual == 1 ? new Color(255, 248, 210, 145) : new Color(225, 235, 250, 135));
			double vx = mundo.mundoActual == 2 ? 0.35 : (Math.random() - 0.5) * 0.5;
			double vy = mundo.mundoActual == 2 ? 0.45 : -0.25 - Math.random() * 0.3;
			particulas.add(new Particula(
					Math.random() * ANCHO, Math.random() * MAPA_ALTO,
					vx, vy, 2.8, 48, ambiente));
		}
	}

	private void actualizarParticulas() {
		Iterator<Particula> it = particulas.iterator();
		while (it.hasNext()) {
			Particula p = it.next();
			p.x += p.vx;
			p.y += p.vy;
			p.vida--;
			if (p.vida <= 0) it.remove();
		}
	}

	private void actualizarMovimientoContinuo() {
		double dx = 0, dy = 0;
		double vel = 4.2;
		if (teclasActivas.contains(KeyEvent.VK_W) || teclasActivas.contains(KeyEvent.VK_UP)) {
			dy -= vel;
			direccionPaco = 1;
		}
		if (teclasActivas.contains(KeyEvent.VK_S) || teclasActivas.contains(KeyEvent.VK_DOWN)) {
			dy += vel;
			direccionPaco = 0;
		}
		if (teclasActivas.contains(KeyEvent.VK_A) || teclasActivas.contains(KeyEvent.VK_LEFT)) {
			dx -= vel;
			direccionPaco = 2;
		}
		if (teclasActivas.contains(KeyEvent.VK_D) || teclasActivas.contains(KeyEvent.VK_RIGHT)) {
			dx += vel;
			direccionPaco = 3;
		}

		pacoMoviendose = (dx != 0 || dy != 0);
		if (dx != 0 && dy != 0) {
			dx *= 0.7071;
			dy *= 0.7071;
		}
		if (pacoMoviendose) {
			moverPaco(dx, dy);
			if (tickAnimacion % 6 == 0) {
				particulas.add(new Particula(
						pacoX + TAM_PACO / 2.0 + (Math.random() - 0.5) * 8,
						pacoY + TAM_PACO - 2,
						(Math.random() - 0.5) * 0.5, -0.3, 3.5, 12, new Color(210, 200, 180, 150)));
			}
		}
	}

	private void actualizarIAEnemigos() {
		if (inmunidadCombateFrames > 0) return;

		for (Enemigo2D en : mundo.enemigos) {
			if (en.mundo != mundo.mundoActual || en.zona != mundo.zonaActual || en.derrotado) continue;

			double distPaco = Math.hypot((en.x + 16) - (pacoX + 16), (en.y + 16) - (pacoY + 16));

			if (en.ia == ComportamientoIA.PATRULLA_H) {
				double nx = en.x + en.velocidadPatrulla * en.direccionPatrulla;
				if (Math.abs(nx - en.origenX) > TILE * 2.2
						|| !mundo.esPosicionSegura(en.mundo, en.zona, nx, en.y, TAM_PACO)) {
					en.direccionPatrulla *= -1;
				} else {
					en.x = nx;
				}
			} else if (en.ia == ComportamientoIA.PATRULLA_V) {
				double ny = en.y + en.velocidadPatrulla * en.direccionPatrulla;
				if (Math.abs(ny - en.origenY) > TILE * 1.6
						|| !mundo.esPosicionSegura(en.mundo, en.zona, en.x, ny, TAM_PACO)) {
					en.direccionPatrulla *= -1;
				} else {
					en.y = ny;
				}
			} else if (en.ia == ComportamientoIA.ACECHADOR) {
				if (distPaco < TILE * 4.5 && distPaco > 4) {
					en.enAlerta = true;
					double vx = ((pacoX - en.x) / distPaco) * en.velocidadPatrulla;
					double vy = ((pacoY - en.y) / distPaco) * en.velocidadPatrulla;
					if (mundo.esPosicionSegura(en.mundo, en.zona, en.x + vx, en.y, TAM_PACO)) en.x += vx;
					if (mundo.esPosicionSegura(en.mundo, en.zona, en.x, en.y + vy, TAM_PACO)) en.y += vy;
				} else {
					en.enAlerta = false;
				}
			} else if (en.ia == ComportamientoIA.GUARDIAN) {
				en.enAlerta = (distPaco < TILE * 3.0);
			}

			if (distPaco < TILE * 0.82) {
				teclasActivas.clear();
				pacoMoviendose = false;
				selPocionCombate = 0;
				hpVisualEnemigo = en.vida;
				ultimoHpEnemigo = en.vida;
				combate.iniciarCombate(en);
				pantalla = Pantalla.COMBATE;
				activarSacudida(6, 5);
				return;
			}
		}
	}

	public void colocarJugadorEnSpawnSeguro(double x, double y) {
		if (mundo.esPosicionSegura(mundo.mundoActual, mundo.zonaActual, x, y, TAM_PACO)) {
			this.pacoX = x;
			this.pacoY = y;
			return;
		}
		for (int f = 1; f < FILAS - 1; f++) {
			for (int c = 1; c < COLS - 1; c++) {
				double tx = c * TILE + 6;
				double ty = f * TILE + 6;
				if (mundo.esPosicionSegura(mundo.mundoActual, mundo.zonaActual, tx, ty, TAM_PACO)) {
					this.pacoX = tx;
					this.pacoY = ty;
					return;
				}
			}
		}
	}

	public void agregarLog(String mensaje) {
		if (mensaje == null || mensaje.isEmpty()) return;
		logs.add(mensaje);
		if (logs.size() > 4) logs.remove(0);
	}

	public void mostrarTextoFlotante(double x, double y, String texto, Color color) {
		textosFlotantes.add(new TextoFlotante(x, y, texto, color));
	}

	public void ganarExperiencia(int xp) {
		xpActual += xp;
		int xpNecesaria = paco.getNivel() * 100;
		while (xpActual >= xpNecesaria) {
			xpActual -= xpNecesaria;
			paco.setNivel(paco.getNivel() + 1);
			String mejora = ReglasDnD.mejorarAtributoPorNivel(paco);
			ReglasDnD.recalcularDerivados(paco, combate != null ? combate.bonoDefensaTemporal : 0);
			paco.setVida(paco.getVida_total());
			generarExplosionParticulas(pacoX + 16, pacoY + 16, new Color(255, 225, 85), 24);
			mostrarTextoFlotante(pacoX, pacoY - 10, "¡NIVEL " + paco.getNivel() + "!", new Color(115, 255, 165));
			agregarLog("¡NIVEL " + paco.getNivel() + " ALCANZADO!" + mejora + " PV restaurados al maximo.");
			xpNecesaria = paco.getNivel() * 100;
			guardarPartida(true);
		}
	}

	public void lanzarDadoVisual(int d20, String titulo, String detalle) {
		dadoVisual.lanzar(d20, titulo, detalle);
	}

	// =========================================================================
	// CONTROLES DE TECLADO Y RATON
	// =========================================================================

	private void procesarTecla(int code) {
		if (pantalla == Pantalla.MENU_PRINCIPAL) {
			teclasMenuPrincipal(code);
			return;
		}
		if (pantalla == Pantalla.PAUSA) {
			teclasMenuPausa(code);
			return;
		}

		if (code == KeyEvent.VK_F5) {
			guardarPartida(false);
			return;
		}
		if (code == KeyEvent.VK_F9) {
			cargarPartida(false);
			return;
		}

		switch (pantalla) {
			case EXPLORACION -> teclasExploracion(code);
			case COMBATE -> teclasCombate(code);
			case TIENDA -> teclasTienda(code);
			case FICHA_H -> teclasFicha(code);
			case PORTAL -> teclasPortal(code);
			case GAME_OVER, VICTORIA -> {
				if (code == KeyEvent.VK_R) {
					iniciarNuevaPartidaConPerfil(PerfilInicial.values()[selPerfilInicial]);
				} else if (code == KeyEvent.VK_ESCAPE) {
					actualizarInfoGuardado();
					selMenuPrincipal = existeGuardado ? 0 : 1;
					pantalla = Pantalla.MENU_PRINCIPAL;
				}
			}
			default -> {}
		}
	}

	private void teclasMenuPrincipal(int code) {
		if (mostrandoAyudaMenu) {
			if (code == KeyEvent.VK_ESCAPE || code == KeyEvent.VK_ENTER || code == KeyEvent.VK_SPACE) {
				mostrandoAyudaMenu = false;
			}
			return;
		}

		int totalOpciones = 5;
		if (code == KeyEvent.VK_UP || code == KeyEvent.VK_W) {
			selMenuPrincipal = (selMenuPrincipal - 1 + totalOpciones) % totalOpciones;
		} else if (code == KeyEvent.VK_DOWN || code == KeyEvent.VK_S) {
			selMenuPrincipal = (selMenuPrincipal + 1) % totalOpciones;
		} else if (selMenuPrincipal == 1 && (code == KeyEvent.VK_LEFT || code == KeyEvent.VK_A)) {
			PerfilInicial[] perfiles = PerfilInicial.values();
			selPerfilInicial = (selPerfilInicial - 1 + perfiles.length) % perfiles.length;
		} else if (selMenuPrincipal == 1 && (code == KeyEvent.VK_RIGHT || code == KeyEvent.VK_D)) {
			PerfilInicial[] perfiles = PerfilInicial.values();
			selPerfilInicial = (selPerfilInicial + 1) % perfiles.length;
		} else if (code == KeyEvent.VK_ENTER || code == KeyEvent.VK_SPACE) {
			ejecutarOpcionMenuPrincipal(selMenuPrincipal);
		}
	}

	private void ejecutarOpcionMenuPrincipal(int opcion) {
		switch (opcion) {
			case 0 -> {
				if (existeGuardado) cargarPartida(false);
			}
			case 1 -> iniciarNuevaPartidaConPerfil(PerfilInicial.values()[selPerfilInicial]);
			case 2 -> alternarPantallaCompleta();
			case 3 -> mostrandoAyudaMenu = true;
			case 4 -> System.exit(0);
		}
	}

	private void teclasMenuPausa(int code) {
		int total = 7;
		if (code == KeyEvent.VK_ESCAPE || code == KeyEvent.VK_P) {
			pantalla = Pantalla.EXPLORACION;
		} else if (code == KeyEvent.VK_UP || code == KeyEvent.VK_W) {
			selMenuPausa = (selMenuPausa - 1 + total) % total;
		} else if (code == KeyEvent.VK_DOWN || code == KeyEvent.VK_S) {
			selMenuPausa = (selMenuPausa + 1) % total;
		} else if (code == KeyEvent.VK_ENTER || code == KeyEvent.VK_SPACE) {
			ejecutarOpcionMenuPausa(selMenuPausa);
		}
	}

	private void ejecutarOpcionMenuPausa(int opcion) {
		switch (opcion) {
			case 0 -> pantalla = Pantalla.EXPLORACION;
			case 1 -> {
				tabFicha = 0;
				pantalla = Pantalla.FICHA_H;
			}
			case 2 -> alternarPantallaCompleta();
			case 3 -> guardarPartida(false);
			case 4 -> cargarPartida(false);
			case 5 -> {
				guardarPartida(true);
				actualizarInfoGuardado();
				selMenuPrincipal = 0;
				pantalla = Pantalla.MENU_PRINCIPAL;
			}
			case 6 -> {
				guardarPartida(true);
				System.exit(0);
			}
		}
	}

	private void manejarMovimientoRaton(int mx, int my) {
		if (pantalla == Pantalla.MENU_PRINCIPAL && !mostrandoAyudaMenu) {
			for (int i = 0; i < botonesMenuPrincipal.size(); i++) {
				if (botonesMenuPrincipal.get(i).contains(mx, my)) {
					selMenuPrincipal = i;
					repaint();
					break;
				}
			}
		} else if (pantalla == Pantalla.PAUSA) {
			for (int i = 0; i < botonesMenuPausa.size(); i++) {
				if (botonesMenuPausa.get(i).contains(mx, my)) {
					selMenuPausa = i;
					repaint();
					break;
				}
			}
		} else if (pantalla == Pantalla.FICHA_H && tabFicha == 0) {
			for (int i = 0; i < slotsMochilaRects.size(); i++) {
				if (slotsMochilaRects.get(i).contains(mx, my)) {
					selMochila = i;
					repaint();
					break;
				}
			}
		} else if (pantalla == Pantalla.TIENDA) {
			for (int i = 0; i < filasTiendaRects.size(); i++) {
				if (filasTiendaRects.get(i).contains(mx, my)) {
					selTienda = i;
					repaint();
					break;
				}
			}
		}
	}

	private void manejarClicRaton(int mx, int my, int clickCount) {
		if (pantalla == Pantalla.MENU_PRINCIPAL) {
			if (mostrandoAyudaMenu) {
				mostrandoAyudaMenu = false;
				repaint();
				return;
			}
			for (int i = 0; i < botonesMenuPrincipal.size(); i++) {
				if (botonesMenuPrincipal.get(i).contains(mx, my)) {
					selMenuPrincipal = i;
					ejecutarOpcionMenuPrincipal(i);
					repaint();
					return;
				}
			}
		} else if (pantalla == Pantalla.PAUSA) {
			for (int i = 0; i < botonesMenuPausa.size(); i++) {
				if (botonesMenuPausa.get(i).contains(mx, my)) {
					selMenuPausa = i;
					ejecutarOpcionMenuPausa(i);
					repaint();
					return;
				}
			}
		} else if (pantalla == Pantalla.FICHA_H) {
			for (int i = 0; i < tabsFichaRects.size(); i++) {
				if (tabsFichaRects.get(i).contains(mx, my)) {
					tabFicha = i;
					repaint();
					return;
				}
			}
			if (tabFicha == 0) {
				for (int i = 0; i < slotsMochilaRects.size(); i++) {
					if (slotsMochilaRects.get(i).contains(mx, my)) {
						selMochila = i;
						if (clickCount >= 2) {
							usarOEquiparItem(selMochila);
						}
						repaint();
						return;
					}
				}
				if (botonEquiparRect.contains(mx, my)) {
					usarOEquiparItem(selMochila);
					repaint();
				} else if (botonVenderFichaRect.contains(mx, my)) {
					agregarLog(misiones.venderItemMochila(selMochila, paco, combate.bonoDefensaTemporal));
					selMochila = Math.max(0, Math.min(selMochila, paco.getInventario().getItems().size() - 1));
					repaint();
				}
			}
		} else if (pantalla == Pantalla.TIENDA) {
			for (int i = 0; i < tabsTiendaRects.size(); i++) {
				if (tabsTiendaRects.get(i).contains(mx, my)) {
					tabTienda = i;
					selTienda = 0;
					repaint();
					return;
				}
			}
			for (int i = 0; i < filasTiendaRects.size(); i++) {
				if (filasTiendaRects.get(i).contains(mx, my)) {
					selTienda = i;
					ejecutarAccionTienda();
					repaint();
					return;
				}
			}
		}
	}

	private void teclasExploracion(int code) {
		if (code == KeyEvent.VK_ESCAPE || code == KeyEvent.VK_P) {
			teclasActivas.clear();
			pacoMoviendose = false;
			selMenuPausa = 0;
			pantalla = Pantalla.PAUSA;
		} else if (code == KeyEvent.VK_E || code == KeyEvent.VK_SPACE) {
			interactuar();
		} else if (code == KeyEvent.VK_T) {
			abrirTiendaCercana();
		} else if (code == KeyEvent.VK_H || code == KeyEvent.VK_I) {
			teclasActivas.clear();
			pacoMoviendose = false;
			tabFicha = (code == KeyEvent.VK_I) ? 0 : tabFicha;
			pantalla = Pantalla.FICHA_H;
		}
	}

	private void moverPaco(double dx, double dy) {
		double nx = pacoX + dx;
		double ny = pacoY + dy;
		int m = mundo.mundoActual;

		if (nx < 0) {
			int dest = obtenerZonaOeste(m, mundo.zonaActual);
			if (dest >= 0) {
				mundo.zonaActual = dest;
				colocarJugadorEnSpawnSeguro(ANCHO - TILE - 10, pacoY);
				mostrarBannerZona();
				agregarLog("Entras en: " + mundo.nombresZonas[m][mundo.zonaActual]);
				guardarPartida(true);
			}
			return;
		}
		if (nx + TAM_PACO > ANCHO) {
			int dest = obtenerZonaEste(m, mundo.zonaActual);
			if (dest >= 0) {
				mundo.zonaActual = dest;
				colocarJugadorEnSpawnSeguro(10, pacoY);
				mostrarBannerZona();
				agregarLog("Entras en: " + mundo.nombresZonas[m][mundo.zonaActual]);
				guardarPartida(true);
			}
			return;
		}
		if (ny < 0) {
			int dest = obtenerZonaNorte(m, mundo.zonaActual);
			if (dest >= 0) {
				mundo.zonaActual = dest;
				colocarJugadorEnSpawnSeguro(pacoX, MAPA_ALTO - TILE - 10);
				mostrarBannerZona();
				agregarLog("Entras en: " + mundo.nombresZonas[m][mundo.zonaActual]);
				guardarPartida(true);
			}
			return;
		}
		if (ny + TAM_PACO > MAPA_ALTO) {
			int dest = obtenerZonaSur(m, mundo.zonaActual);
			if (dest >= 0) {
				mundo.zonaActual = dest;
				colocarJugadorEnSpawnSeguro(pacoX, 10);
				mostrarBannerZona();
				agregarLog("Entras en: " + mundo.nombresZonas[m][mundo.zonaActual]);
				guardarPartida(true);
			}
			return;
		}

		if (mundo.esPosicionSegura(m, mundo.zonaActual, nx, pacoY, TAM_PACO)) {
			pacoX = nx;
		}
		if (mundo.esPosicionSegura(m, mundo.zonaActual, pacoX, ny, TAM_PACO)) {
			pacoY = ny;
		}

		int colCentro = (int) ((pacoX + TAM_PACO / 2.0) / TILE);
		int filaCentro = (int) ((pacoY + TAM_PACO / 2.0) / TILE);
		int tileActual = mundo.mapas[m][mundo.zonaActual][filaCentro][colCentro];

		if (tileActual == GestorMundo.PORTAL) {
			teclasActivas.clear();
			pacoMoviendose = false;
			selPortal = m;
			pantalla = Pantalla.PORTAL;
			return;
		}

		for (EventoMapa2D ev : mundo.eventosMapa) {
			if (ev.mundo == m && ev.zona == mundo.zonaActual
					&& !ev.resuelto && "TRAMPA".equals(ev.tipo)
					&& ev.col == colCentro && ev.fila == filaCentro) {
				teclasActivas.clear();
				pacoMoviendose = false;
				resolverEvento(ev);
			}
		}
	}

	private void interactuar() {
		int colP = (int) ((pacoX + TAM_PACO / 2.0) / TILE);
		int filaP = (int) ((pacoY + TAM_PACO / 2.0) / TILE);

		for (int df = -1; df <= 1; df++) {
			for (int dc = -1; dc <= 1; dc++) {
				int c = colP + dc;
				int f = filaP + df;
				if (c < 0 || c >= COLS || f < 0 || f >= FILAS) continue;

				int tile = mundo.mapas[mundo.mundoActual][mundo.zonaActual][f][c];
				if (tile == GestorMundo.PORTAL) {
					teclasActivas.clear();
					selPortal = mundo.mundoActual;
					pantalla = Pantalla.PORTAL;
					return;
				}
				if (tile == GestorMundo.HOGUERA) {
					paco.setVida(paco.getVida_total());
					generarExplosionParticulas(pacoX + 16, pacoY + 16, new Color(115, 245, 165), 18);
					mostrarTextoFlotante(pacoX, pacoY - 8, "+PV MAX", new Color(115, 245, 165));
					agregarLog("Descansas junto a la hoguera. ¡Vitalidad restaurada al 100%!");
					guardarPartida(true);
					return;
				}
				if (tile == GestorMundo.MONOLITO) {
					generarExplosionParticulas(c * TILE + 22, f * TILE + 22, new Color(90, 225, 255), 18);
					misiones.resolverMonolito(mundo.mundoActual, mundo.zonaActual, paco, this);
					guardarPartida(true);
					return;
				}

				for (Npc2D npc : mundo.npcs) {
					if (npc.mundo == mundo.mundoActual && npc.zona == mundo.zonaActual && npc.col == c && npc.fila == f) {
						misiones.interactuarConNPC(npc, paco, mundo, this);
						guardarPartida(true);
						return;
					}
				}

				for (Cofre2D cofre : mundo.cofres) {
					if (cofre.mundo == mundo.mundoActual && cofre.zona == mundo.zonaActual && cofre.col == c && cofre.fila == f) {
						if (cofre.abierto) {
							agregarLog(cofre.nombre + " ya esta vacio.");
						} else {
							cofre.abierto = true;
							misiones.oroJugador += cofre.oroExtra;
							if (cofre.contieneTupperMision && misiones.misionTupperEstado < 2) {
								misiones.misionTupperEstado = 2;
								agregarLog("¡Has encontrado el Tupper de Tortilla de Manolo!");
							}
							Item botin = cofre.obtenerBotin();
							String msgBotin = "+" + cofre.oroExtra + " oro";
							if (botin != null && paco.getInventario().agregarItem(botin)) {
								msgBotin += " y [" + botin.getNombre() + "]";
							}
							generarExplosionParticulas(cofre.col * TILE + 22, cofre.fila * TILE + 22, new Color(255, 215, 75), 16);
							mostrarTextoFlotante(cofre.col * TILE, cofre.fila * TILE, "+" + cofre.oroExtra + " Oro", Color.YELLOW);
							agregarLog("Abres " + cofre.nombre + ": " + msgBotin + ".");
							guardarPartida(true);
						}
						return;
					}
				}

				for (EventoMapa2D ev : mundo.eventosMapa) {
					if (ev.mundo == mundo.mundoActual && ev.zona == mundo.zonaActual && ev.col == c && ev.fila == f) {
						resolverEvento(ev);
						return;
					}
				}
			}
		}
		agregarLog("No hay nada cerca con lo que interactuar.");
	}

	private void resolverEvento(EventoMapa2D ev) {
		if ("CARTEL".equals(ev.tipo)) {
			ev.resuelto = true;
			agregarLog(ev.nombre + ": «" + ev.textoLore + "»");
			if (ev.idEntradaLore != null) misiones.descubrirLore(ev.idEntradaLore, this);
			guardarPartida(true);
			return;
		}
		if (ev.resuelto) {
			agregarLog(ev.nombre + " ya ha sido superado.");
			return;
		}
		int d20 = ReglasDnD.tirarD20();
		int mod = "FUE".equals(ev.statCheck) ? paco.getEst().calcularmodfuerz()
				: ("SAB".equals(ev.statCheck) ? paco.getEst().calcularmodsabi() : paco.getEst().calcularmoddest());
		int total = d20 + mod;
		lanzarDadoVisual(d20, ev.nombre.toUpperCase(),
				"d20(" + d20 + ") " + ReglasDnD.formatearMod(mod) + " = " + total + " vs CD " + ev.cd);

		if (d20 == 20 || (d20 != 1 && total >= ev.cd)) {
			ev.resuelto = true;
			ev.detectado = true;
			if ("PUERTA".equals(ev.tipo)) {
				mundo.mapas[ev.mundo][ev.zona][ev.fila][ev.col] = GestorMundo.CAMINO;
				generarExplosionParticulas(ev.col * TILE + 22, ev.fila * TILE + 22, new Color(210, 175, 110), 15);
				agregarLog("¡Exito (" + total + " vs CD " + ev.cd + ")! Abres " + ev.nombre + ".");
			} else {
				agregarLog("¡Desactivas " + ev.nombre + " (" + total + " vs CD " + ev.cd + ")!");
			}
			guardarPartida(true);
		} else {
			ev.detectado = true;
			if ("TRAMPA".equals(ev.tipo)) {
				ev.resuelto = true;
				int dano = 3 + mundo.mundoActual * 2;
				paco.setVida(Math.max(1, paco.getVida() - dano));
				activarSacudida(8, 6);
				mostrarTextoFlotante(pacoX, pacoY - 8, "-" + dano + " PV", Color.RED);
				agregarLog("¡Activas " + ev.nombre + "! Sufres -" + dano + " PV.");
				guardarPartida(true);
			} else {
				agregarLog("No logras abrir " + ev.nombre + " (" + total + " vs CD " + ev.cd + ").");
			}
		}
	}

	private void abrirTiendaCercana() {
		int colP = (int) ((pacoX + TAM_PACO / 2.0) / TILE);
		int filaP = (int) ((pacoY + TAM_PACO / 2.0) / TILE);
		for (Npc2D npc : mundo.npcs) {
			if (npc.mundo == mundo.mundoActual && npc.zona == mundo.zonaActual && npc.esMercader
					&& Math.abs(npc.col - colP) <= 2 && Math.abs(npc.fila - filaP) <= 2) {
				tiendaActiva = switch (npc.id) {
					case "manolo" -> mundo.catalogoTaberna;
					case "chispas" -> mundo.catalogoMinas;
					case "pepe_chiringuito" -> mundo.catalogoChiringuito;
					case "chef_nigromante" -> mundo.catalogoBuffet;
					case "merche_ventanilla" -> mundo.catalogoVentanilla;
					default -> mundo.catalogoGestor;
				};
				tituloTiendaActiva = npc.nombre + " · " + npc.titulo;
				tabTienda = 0;
				selTienda = 0;
				teclasActivas.clear();
				pantalla = Pantalla.TIENDA;
				return;
			}
		}
		agregarLog("Acercate a un mercader ($) y pulsa [T] para abrir su tienda.");
	}

	// =========================================================================
	// PANTALLAS SECUNDARIAS (COMBATE, TIENDA, INVENTARIO VISUAL [H], PORTAL)
	// =========================================================================

	private List<Integer> obtenerIndicesPocionesMochila() {
		List<Integer> indices = new ArrayList<>();
		List<Item> items = paco.getInventario().getItems();
		for (int i = 0; i < items.size(); i++) {
			if (items.get(i).getTipo() == TipoItem.POCION) {
				indices.add(i);
			}
		}
		return indices;
	}

	private void teclasCombate(int code) {
		List<Integer> pociones = obtenerIndicesPocionesMochila();
		if (!pociones.isEmpty()) {
			selPocionCombate = Math.max(0, Math.min(selPocionCombate, pociones.size() - 1));
		}

		if (code == KeyEvent.VK_1) {
			lungeJugador = 8;
			combate.ejecutarAtaqueBasico();
		} else if (code == KeyEvent.VK_2) {
			lungeJugador = 10;
			generarExplosionParticulas(ANCHO - 260, 215, new Color(110, 210, 255), 18);
			combate.ejecutarHabilidadClase();
		} else if (code == KeyEvent.VK_3) {
			generarExplosionParticulas(250, 235, new Color(120, 235, 175), 14);
			combate.ejecutarGuardia();
		} else if (code == KeyEvent.VK_Q || code == KeyEvent.VK_TAB) {
			if (!pociones.isEmpty()) {
				selPocionCombate = (selPocionCombate + 1) % pociones.size();
			}
		} else if (code == KeyEvent.VK_4) {
			if (pociones.isEmpty()) {
				agregarLog("No te quedan pociones ni frascos en la mochila.");
			} else {
				generarExplosionParticulas(250, 235, new Color(115, 255, 165), 16);
				combate.usarConsumibleCombate(pociones.get(selPocionCombate));
				selPocionCombate = 0;
			}
		} else if (code == KeyEvent.VK_5) {
			if (combate.intentarHuir()) {
				inmunidadCombateFrames = 55;
				pantalla = Pantalla.EXPLORACION;
				return;
			}
		}

		if (combate.derrotaJugador) {
			pantalla = Pantalla.GAME_OVER;
		} else if (combate.victoriaFinalMultiverso) {
			pantalla = Pantalla.VICTORIA;
			guardarPartida(true);
		} else if (!combate.combateActivo) {
			pantalla = Pantalla.EXPLORACION;
			guardarPartida(true);
		}
	}

	private void teclasTienda(int code) {
		if (code == KeyEvent.VK_ESCAPE || code == KeyEvent.VK_T) {
			pantalla = Pantalla.EXPLORACION;
			guardarPartida(true);
			return;
		}
		if (code == KeyEvent.VK_TAB || code == KeyEvent.VK_LEFT || code == KeyEvent.VK_RIGHT
				|| code == KeyEvent.VK_A || code == KeyEvent.VK_D) {
			tabTienda = (tabTienda + 1) % 2;
			selTienda = 0;
			return;
		}

		int listaSize = (tabTienda == 0) ? tiendaActiva.size() : paco.getInventario().getItems().size();
		if (listaSize == 0) return;
		selTienda = Math.max(0, Math.min(selTienda, listaSize - 1));

		if (code == KeyEvent.VK_UP || code == KeyEvent.VK_W) {
			selTienda = (selTienda - 1 + listaSize) % listaSize;
		} else if (code == KeyEvent.VK_DOWN || code == KeyEvent.VK_S) {
			selTienda = (selTienda + 1) % listaSize;
		} else if (code == KeyEvent.VK_ENTER || code == KeyEvent.VK_E) {
			ejecutarAccionTienda();
		}
	}

	private void ejecutarAccionTienda() {
		if (tabTienda == 0) {
			if (selTienda >= 0 && selTienda < tiendaActiva.size()) {
				agregarLog(misiones.comprarEnTienda(tiendaActiva.get(selTienda), paco));
			}
		} else {
			List<Item> mochila = paco.getInventario().getItems();
			if (selTienda >= 0 && selTienda < mochila.size()) {
				agregarLog(misiones.venderItemMochila(selTienda, paco, combate.bonoDefensaTemporal));
				selTienda = Math.max(0, Math.min(selTienda, mochila.size() - 1));
			}
		}
	}

	private void teclasFicha(int code) {
		if (code == KeyEvent.VK_ESCAPE || code == KeyEvent.VK_H || code == KeyEvent.VK_I) {
			pantalla = Pantalla.EXPLORACION;
			return;
		}
		if (code == KeyEvent.VK_TAB) {
			tabFicha = (tabFicha + 1) % 3;
			return;
		}

		List<Item> items = paco.getInventario().getItems();
		if (tabFicha == 0) {
			if (items.isEmpty()) return;
			selMochila = Math.max(0, Math.min(selMochila, items.size() - 1));
			int colsGrid = 4;
			if (code == KeyEvent.VK_LEFT || code == KeyEvent.VK_A) {
				selMochila = (selMochila - 1 + items.size()) % items.size();
			} else if (code == KeyEvent.VK_RIGHT || code == KeyEvent.VK_D) {
				selMochila = (selMochila + 1) % items.size();
			} else if (code == KeyEvent.VK_UP || code == KeyEvent.VK_W) {
				selMochila = (selMochila - colsGrid >= 0) ? selMochila - colsGrid : selMochila;
			} else if (code == KeyEvent.VK_DOWN || code == KeyEvent.VK_S) {
				selMochila = (selMochila + colsGrid < items.size()) ? selMochila + colsGrid : selMochila;
			} else if (code == KeyEvent.VK_ENTER || code == KeyEvent.VK_E) {
				usarOEquiparItem(selMochila);
			} else if (code == KeyEvent.VK_V) {
				agregarLog(misiones.venderItemMochila(selMochila, paco, combate.bonoDefensaTemporal));
				selMochila = Math.max(0, Math.min(selMochila, paco.getInventario().getItems().size() - 1));
			}
		} else if (tabFicha == 2) {
			if (code == KeyEvent.VK_LEFT || code == KeyEvent.VK_A) {
				tabFicha = 1;
				return;
			}
			int total = GestorMisiones.CODICE_LORE.size();
			if (code == KeyEvent.VK_UP || code == KeyEvent.VK_W) selLore = (selLore - 1 + total) % total;
			else if (code == KeyEvent.VK_DOWN || code == KeyEvent.VK_S) selLore = (selLore + 1) % total;
		} else if (tabFicha == 1) {
			if (code == KeyEvent.VK_LEFT || code == KeyEvent.VK_A) tabFicha = 0;
			else if (code == KeyEvent.VK_RIGHT || code == KeyEvent.VK_D) tabFicha = 2;
		}
	}

	private boolean estaEquipado(Item it) {
		if (it == null) return false;
		return it == paco.getArma_equipada() || it == paco.getArmadura_equipada() || it == paco.getEscudo_equipado();
	}

	private void usarOEquiparItem(int idx) {
		List<Item> items = paco.getInventario().getItems();
		if (idx < 0 || idx >= items.size()) return;
		Item it = items.get(idx);

		if (it.getTipo() == TipoItem.ARMA) {
			paco.setArma_equipada(it);
			ReglasDnD.calcularCASegura(paco, combate.bonoDefensaTemporal);
			agregarLog("Equipas arma: " + it.getNombre());
		} else if (it.getTipo() == TipoItem.ARMADURA) {
			if (it.getTipoarm() == TipoArmadura.ESCUDO) paco.setEscudo_equipado(it);
			else paco.setArmadura_equipada(it);
			ReglasDnD.calcularCASegura(paco, combate.bonoDefensaTemporal);
			agregarLog("Equipas proteccion: " + it.getNombre());
		} else if (it.getTipo() == TipoItem.LIBRO) {
			items.remove(idx);
			agregarLog(ReglasDnD.aplicarLibro(paco, it));
		} else if (it.getTipo() == TipoItem.POCION && it.getCura() != null && it.getCura() > 0) {
			items.remove(idx);
			paco.setVida(Math.min(paco.getVida_total(), paco.getVida() + it.getCura()));
			agregarLog("Bebes " + it.getNombre() + " (+" + it.getCura() + " PV).");
		}
		selMochila = Math.max(0, Math.min(selMochila, items.size() - 1));
	}

	private void teclasPortal(int code) {
		if (code == KeyEvent.VK_ESCAPE) {
			pantalla = Pantalla.EXPLORACION;
		} else if (code == KeyEvent.VK_UP || code == KeyEvent.VK_W) {
			selPortal = (selPortal + 2) % 3;
		} else if (code == KeyEvent.VK_DOWN || code == KeyEvent.VK_S) {
			selPortal = (selPortal + 1) % 3;
		} else if (code == KeyEvent.VK_1) viajarPortal(0);
		else if (code == KeyEvent.VK_2) viajarPortal(1);
		else if (code == KeyEvent.VK_3) viajarPortal(2);
		else if (code == KeyEvent.VK_ENTER || code == KeyEvent.VK_E) viajarPortal(selPortal);
	}

	private void viajarPortal(int destino) {
		mundo.viajarAMundo(destino, this);
		misiones.registrarMundoVisitado(destino);
		pantalla = Pantalla.EXPLORACION;
		int[][] mapaDest = mundo.mapas[destino][0];
		for (int f = 1; f < FILAS - 1; f++) {
			for (int c = 1; c < COLS - 1; c++) {
				if (mapaDest[f][c] == GestorMundo.PORTAL) {
					colocarJugadorEnSpawnSeguro((c + 1) * TILE + 6, f * TILE + 6);
					break;
				}
			}
		}
		mostrarBannerZona();
		generarExplosionParticulas(pacoX + 16, pacoY + 16, new Color(175, 115, 255), 26);
		agregarLog("Viajas por el Portal a: " + mundo.nombresMundos[destino]);
		guardarPartida(true);
	}

	// =========================================================================
	// SISTEMA DE GUARDADO, AUTOGUARDADO Y CARGA
	// =========================================================================

	private String formatearTiempo(long seg) {
		long h = seg / 3600;
		long m = (seg % 3600) / 60;
		long s = seg % 60;
		if (h > 0) return String.format("%02d:%02d:%02d", h, m, s);
		return String.format("%02d:%02d", m, s);
	}

	private void actualizarInfoGuardado() {
		File f = new File(SAVE_FILE);
		if (!f.exists()) {
			existeGuardado = false;
			resumenGuardado = "No hay ninguna partida guardada todavia.";
			return;
		}
		try (InputStreamReader r = new InputStreamReader(new FileInputStream(f), StandardCharsets.UTF_8)) {
			Properties p = new Properties();
			p.load(r);
			int nv = Integer.parseInt(p.getProperty("nivel", "1"));
			int m = Integer.parseInt(p.getProperty("mundo", "0"));
			int z = Integer.parseInt(p.getProperty("zona", "0"));
			int oro = Integer.parseInt(p.getProperty("oro", "0"));
			long seg = Long.parseLong(p.getProperty("segundosJugados", "0"));
			String nombreZona = (m >= 0 && m < mundo.nombresZonas.length && z >= 0 && z < mundo.nombresZonas[m].length)
					? mundo.nombresZonas[m][z] : "Zona desconocida";
			existeGuardado = true;
			resumenGuardado = "Paco Nv." + nv + "  ·  " + nombreZona + "  ·  " + oro + " Oro  ·  Tiempo: " + formatearTiempo(seg);
		} catch (Exception ex) {
			existeGuardado = false;
			resumenGuardado = "Archivo de guardado no legible.";
		}
	}

	private String serializarItem(Item it) {
		if (it == null) return "";
		return it.getTipo().name() + "|" + it.getNombre() + "|" + it.getRareza().name();
	}

	private Item deserializarItem(String raw) {
		if (raw == null || raw.isEmpty()) return null;
		String[] parts = raw.split("\\|");
		if (parts.length != 3) return null;
		return ReglasDnD.reconstruirItemGuardado(
				TipoItem.valueOf(parts[0]), parts[1], Rareza.valueOf(parts[2]));
	}

	public void guardarPartida() {
		guardarPartida(false);
	}

	public void guardarPartida(boolean esAuto) {
		try (OutputStreamWriter w = new OutputStreamWriter(new FileOutputStream(SAVE_FILE), StandardCharsets.UTF_8)) {
			Properties p = new Properties();
			p.setProperty("nivel", String.valueOf(paco.getNivel()));
			p.setProperty("xp", String.valueOf(xpActual));
			p.setProperty("vida", String.valueOf(paco.getVida()));
			p.setProperty("oro", String.valueOf(misiones.oroJugador));
			p.setProperty("segundosJugados", String.valueOf(segundosJugados));
			p.setProperty("enemigosDerrotados", String.valueOf(misiones.enemigosDerrotados));
			p.setProperty("fue", String.valueOf(paco.getEst().getFuerza()));
			p.setProperty("des", String.valueOf(paco.getEst().getDestreza()));
			p.setProperty("con", String.valueOf(paco.getEst().getConstitucion()));
			p.setProperty("int", String.valueOf(paco.getEst().getInteligencia()));
			p.setProperty("sab", String.valueOf(paco.getEst().getSabiduria()));
			p.setProperty("car", String.valueOf(paco.getEst().getCarisma()));
			p.setProperty("mundo", String.valueOf(mundo.mundoActual));
			p.setProperty("zona", String.valueOf(mundo.zonaActual));
			p.setProperty("pacoX", String.valueOf(pacoX));
			p.setProperty("pacoY", String.valueOf(pacoY));
			p.setProperty("mTupper", String.valueOf(misiones.misionTupperEstado));
			p.setProperty("mVecina", String.valueOf(misiones.misionVecinaEstado));
			p.setProperty("mMinas", String.valueOf(misiones.misionMinasEstado));
			p.setProperty("mBalneario", String.valueOf(misiones.misionBalnearioEstado));
			p.setProperty("mBingo", String.valueOf(misiones.misionBingoEstado));
			p.setProperty("mCatastro", String.valueOf(misiones.misionCatastroEstado));
			p.setProperty("lore", String.join(",", misiones.loreDescubierto));

			p.setProperty("armaEq", serializarItem(paco.getArma_equipada()));
			p.setProperty("armaduraEq", serializarItem(paco.getArmadura_equipada()));
			p.setProperty("escudoEq", serializarItem(paco.getEscudo_equipado()));

			StringBuilder inv = new StringBuilder();
			for (Item it : paco.getInventario().getItems()) {
				if (inv.length() > 0) inv.append(";");
				inv.append(serializarItem(it));
			}
			p.setProperty("inventario", inv.toString());

			StringBuilder der = new StringBuilder();
			for (int i = 0; i < mundo.enemigos.size(); i++) {
				if (mundo.enemigos.get(i).derrotado) {
					if (der.length() > 0) der.append(",");
					der.append(i);
				}
			}
			p.setProperty("enemigosIdx", der.toString());

			StringBuilder cof = new StringBuilder();
			for (int i = 0; i < mundo.cofres.size(); i++) {
				if (mundo.cofres.get(i).abierto) {
					if (cof.length() > 0) cof.append(",");
					cof.append(i);
				}
			}
			p.setProperty("cofresIdx", cof.toString());

			p.store(w, "Guardado Paco Multiverso D&D");
			existeGuardado = true;

			if (esAuto) {
				textoIndicadorSave = "AUTOGUARDADO";
				indicadorAutoSaveFrames = 55;
			} else {
				textoIndicadorSave = "PARTIDA GUARDADA";
				indicadorAutoSaveFrames = 65;
				agregarLog("[F5] Partida guardada correctamente.");
			}
		} catch (Exception ex) {
			agregarLog("Error al guardar: " + ex.getMessage());
		}
	}

	public void cargarPartida() {
		cargarPartida(false);
	}

	public void cargarPartida(boolean silencioso) {
		File f = new File(SAVE_FILE);
		if (!f.exists()) {
			agregarLog("[F9] No hay ninguna partida guardada.");
			return;
		}
		try (InputStreamReader r = new InputStreamReader(new FileInputStream(f), StandardCharsets.UTF_8)) {
			Properties p = new Properties();
			p.load(r);
			prepararObjetosBase();

			paco.setNivel(Integer.parseInt(p.getProperty("nivel", "1")));
			xpActual = Integer.parseInt(p.getProperty("xp", "0"));
			segundosJugados = Long.parseLong(p.getProperty("segundosJugados", "0"));
			paco.getEst().setFuerza(Integer.parseInt(p.getProperty("fue", "16")));
			paco.getEst().setDestreza(Integer.parseInt(p.getProperty("des", "13")));
			paco.getEst().setConstitucion(Integer.parseInt(p.getProperty("con", "15")));
			paco.getEst().setInteligencia(Integer.parseInt(p.getProperty("int", "12")));
			paco.getEst().setSabiduria(Integer.parseInt(p.getProperty("sab", "10")));
			paco.getEst().setCarisma(Integer.parseInt(p.getProperty("car", "14")));

			paco.getInventario().getItems().clear();
			String invRaw = p.getProperty("inventario", "");
			if (!invRaw.isEmpty()) {
				for (String entry : invRaw.split(";")) {
					Item rec = deserializarItem(entry);
					if (rec != null) paco.getInventario().agregarItem(rec);
				}
			}

			Item armaEq = deserializarItem(p.getProperty("armaEq", ""));
			Item armaduraEq = deserializarItem(p.getProperty("armaduraEq", ""));
			Item escudoEq = deserializarItem(p.getProperty("escudoEq", ""));
			paco.setArma_equipada(buscarEnMochilaOUsar(armaEq));
			paco.setArmadura_equipada(buscarEnMochilaOUsar(armaduraEq));
			paco.setEscudo_equipado(buscarEnMochilaOUsar(escudoEq));

			ReglasDnD.recalcularDerivados(paco, 0);
			paco.setVida(Math.min(paco.getVida_total(), Integer.parseInt(p.getProperty("vida", "15"))));
			hpVisualPaco = paco.getVida();
			ultimoHpPaco = paco.getVida();

			misiones.oroJugador = Integer.parseInt(p.getProperty("oro", "35"));
			misiones.enemigosDerrotados = Integer.parseInt(p.getProperty("enemigosDerrotados", "0"));
			misiones.misionTupperEstado = Integer.parseInt(p.getProperty("mTupper", "0"));
			misiones.misionVecinaEstado = Integer.parseInt(p.getProperty("mVecina", "0"));
			misiones.misionMinasEstado = Integer.parseInt(p.getProperty("mMinas", "0"));
			misiones.misionBalnearioEstado = Integer.parseInt(p.getProperty("mBalneario", "0"));
			misiones.misionBingoEstado = Integer.parseInt(p.getProperty("mBingo", "0"));
			misiones.misionCatastroEstado = Integer.parseInt(p.getProperty("mCatastro", "0"));

			String loreRaw = p.getProperty("lore", "");
			if (!loreRaw.isEmpty()) {
				for (String id : loreRaw.split(",")) {
					if (!id.isEmpty()) misiones.loreDescubierto.add(id);
				}
			}

			String derRaw = p.getProperty("enemigosIdx", "");
			if (!derRaw.isEmpty()) {
				for (String idx : derRaw.split(",")) {
					int i = Integer.parseInt(idx);
					if (i >= 0 && i < mundo.enemigos.size()) mundo.enemigos.get(i).derrotado = true;
				}
			}

			String cofRaw = p.getProperty("cofresIdx", "");
			if (!cofRaw.isEmpty()) {
				for (String idx : cofRaw.split(",")) {
					int i = Integer.parseInt(idx);
					if (i >= 0 && i < mundo.cofres.size()) mundo.cofres.get(i).abierto = true;
				}
			}

			mundo.mundoActual = Integer.parseInt(p.getProperty("mundo", "0"));
			mundo.zonaActual = Integer.parseInt(p.getProperty("zona", "0"));
			colocarJugadorEnSpawnSeguro(
					Double.parseDouble(p.getProperty("pacoX", "226")),
					Double.parseDouble(p.getProperty("pacoY", "226")));
			pantalla = Pantalla.EXPLORACION;
			mostrarBannerZona();
			if (!silencioso) {
				agregarLog("Partida cargada (" + mundo.nombresZonas[mundo.mundoActual][mundo.zonaActual] + ").");
			}
		} catch (Exception ex) {
			agregarLog("Error al cargar: " + ex.getMessage());
		}
	}

	private Item buscarEnMochilaOUsar(Item objetivo) {
		if (objetivo == null) return null;
		for (Item it : paco.getInventario().getItems()) {
			if (it.getNombre() != null && it.getNombre().equals(objetivo.getNombre())) {
				return it;
			}
		}
		return objetivo;
	}

	// =========================================================================
	// RENDERIZADO: ESCALADO FULLSCREEN, MOTOR 2.5D E ILUMINACION AVANZADA
	// =========================================================================

	private int hash2D(int x, int y, int seed) {
		int h = x * 374761393 + y * 668265263 + seed * 1442695041;
		h = (h ^ (h >> 13)) * 1274126177;
		return h ^ (h >> 16);
	}

	@Override
	protected void paintComponent(Graphics g) {
		super.paintComponent(g);
		Graphics2D g2 = (Graphics2D) g;
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_LCD_HRGB);

		g2.setColor(new Color(10, 11, 16));
		g2.fillRect(0, 0, getWidth(), getHeight());

		renderScale = Math.min((double) getWidth() / ANCHO, (double) getHeight() / ALTO_TOTAL);
		if (renderScale <= 0) renderScale = 1.0;
		renderOffsetX = (getWidth() - ANCHO * renderScale) / 2.0;
		renderOffsetY = (getHeight() - ALTO_TOTAL * renderScale) / 2.0;

		g2.translate(renderOffsetX, renderOffsetY);
		g2.scale(renderScale, renderScale);

		if (pantalla == Pantalla.MENU_PRINCIPAL) {
			dibujarMenuPrincipal(g2);
			return;
		}

		int sx = 0, sy = 0;
		if (shakeFrames > 0) {
			sx = (int) ((Math.random() - 0.5) * 2 * shakeIntensidad);
			sy = (int) ((Math.random() - 0.5) * 2 * shakeIntensidad);
			g2.translate(sx, sy);
		}

		if (pantalla == Pantalla.COMBATE) {
			dibujarEscenarioCombate(g2);
		} else {
			dibujarMapaProfesional(g2);
			dibujarIluminacionYVignette(g2);
			dibujarPromptsProximidad(g2);
			dibujarMinimapaRadar(g2);
			dibujarBannerZona(g2);
		}

		dibujarHudProfesional(g2);

		if (pantalla == Pantalla.PAUSA) dibujarMenuPausa(g2);
		else if (pantalla == Pantalla.TIENDA) dibujarTienda(g2);
		else if (pantalla == Pantalla.FICHA_H) dibujarFicha(g2);
		else if (pantalla == Pantalla.PORTAL) dibujarPortal(g2);
		else if (pantalla == Pantalla.GAME_OVER) {
			dibujarFin(g2, "PACO HA CAIDO EN LA DERRAMA", "Pulsa [R] para reintentar o [ESC] para volver al Menu Principal.", new Color(215, 55, 55));
		} else if (pantalla == Pantalla.VICTORIA) {
			dibujarFin(g2, "¡MULTIVERSO CASTIZO LIBERADO!", "Has derrotado a los 3 Jefes Finales. Pulsa [R] para nueva partida o [ESC] para Menu.", new Color(55, 195, 115));
		}

		if (dadoVisual.framesRestantes > 0) dibujarDado3D(g2);
		if (indicadorAutoSaveFrames > 0) dibujarIndicadorAutoGuardado(g2);

		if (sx != 0 || sy != 0) {
			g2.translate(-sx, -sy);
		}
	}

	private void dibujarIconoItem(Graphics2D g2, Item it, int x, int y, int size) {
		if (it == null) return;
		Color colR = ReglasDnD.colorPorRareza(it.getRareza());
		int cx = x + size / 2;

		g2.setColor(new Color(colR.getRed(), colR.getGreen(), colR.getBlue(), 45));
		g2.fillOval(x + 3, y + 3, size - 6, size - 6);

		TipoItem tipo = it.getTipo();
		if (tipo == TipoItem.ARMA) {
			g2.setStroke(STROKE_3);
			g2.setColor(new Color(220, 232, 245));
			g2.drawLine(x + 9, y + size - 10, x + size - 8, y + 8);
			g2.setColor(colR);
			g2.drawLine(x + 11, y + size - 12, x + size - 10, y + 10);
			g2.setColor(new Color(235, 190, 65));
			g2.drawLine(x + 7, y + size - 15, x + 15, y + size - 7);
			g2.fillOval(x + 5, y + size - 8, 5, 5);
			g2.setStroke(STROKE_1);
		} else if (tipo == TipoItem.ARMADURA) {
			if (it.getTipoarm() == TipoArmadura.ESCUDO) {
				int[] sx = { x + 8, x + size - 8, x + size - 9, cx, x + 9 };
				int[] sy = { y + 7, y + 7, y + size / 2 + 2, y + size - 6, y + size / 2 + 2 };
				g2.setColor(new Color(95, 115, 145));
				g2.fillPolygon(sx, sy, 5);
				g2.setColor(colR);
				g2.setStroke(STROKE_2);
				g2.drawPolygon(sx, sy, 5);
				g2.drawLine(cx, y + 10, cx, y + size - 9);
				g2.setStroke(STROKE_1);
			} else {
				int[] ax = { x + 9, x + 14, cx, x + size - 14, x + size - 9, x + size - 11, x + 11 };
				int[] ay = { y + 10, y + 7, y + 11, y + 7, y + 10, y + size - 8, y + size - 8 };
				g2.setColor(new Color(125, 135, 155));
				g2.fillPolygon(ax, ay, 7);
				g2.setColor(colR);
				g2.setStroke(STROKE_2);
				g2.drawPolygon(ax, ay, 7);
				g2.setStroke(STROKE_1);
			}
		} else if (tipo == TipoItem.POCION) {
			g2.setColor(new Color(180, 140, 95));
			g2.fillRect(cx - 3, y + 5, 6, 4);
			g2.setColor(new Color(210, 235, 255, 180));
			g2.fillOval(x + 8, y + 10, size - 16, size - 15);
			Color liquido = (it.getRareza() == Rareza.RARO || it.getRareza() == Rareza.EPICO)
					? new Color(85, 185, 255) : new Color(235, 65, 85);
			g2.setColor(liquido);
			g2.fillArc(x + 9, y + 12, size - 18, size - 18, 180, 180);
			g2.setColor(Color.WHITE);
			g2.fillOval(x + 12, y + 14, 3, 4);
		} else if (tipo == TipoItem.LIBRO) {
			g2.setColor(new Color(135, 55, 65));
			g2.fillRoundRect(x + 8, y + 7, size - 16, size - 14, 4, 4);
			g2.setColor(new Color(245, 235, 205));
			g2.fillRect(x + 10, y + 9, size - 21, size - 18);
			g2.setColor(colR);
			g2.drawRoundRect(x + 8, y + 7, size - 16, size - 14, 4, 4);
			g2.fillRect(cx - 1, y + 11, 3, 8);
		} else {
			g2.setColor(colR);
			g2.fillOval(x + 9, y + 9, size - 18, size - 18);
			g2.setColor(Color.WHITE);
			g2.drawOval(x + 9, y + 9, size - 18, size - 18);
		}
	}

	private void dibujarMenuPrincipal(Graphics2D g2) {
		g2.setPaint(new GradientPaint(0, 0, new Color(12, 16, 32), 0, ALTO_TOTAL, new Color(34, 24, 52)));
		g2.fillRect(0, 0, ANCHO, ALTO_TOTAL);

		for (int i = 0; i < 48; i++) {
			int ex = Math.abs(hash2D(i, 7, 99)) % ANCHO;
			int ey = Math.abs(hash2D(i, 19, 42)) % (ALTO_TOTAL - 160);
			int brillo = 120 + (int) (Math.sin(tickAnimacion * 0.08 + i) * 110);
			g2.setColor(new Color(255, 250, 225, Math.max(40, Math.min(255, brillo))));
			g2.fillOval(ex, ey, (i % 3 == 0) ? 3 : 2, (i % 3 == 0) ? 3 : 2);
		}

		g2.setColor(new Color(20, 24, 42));
		int[] mx = { 0, 140, 290, 450, 620, 780, ANCHO, ANCHO, 0 };
		int[] my = { ALTO_TOTAL - 110, ALTO_TOTAL - 210, ALTO_TOTAL - 140, ALTO_TOTAL - 245, ALTO_TOTAL - 155, ALTO_TOTAL - 215, ALTO_TOTAL - 130, ALTO_TOTAL, ALTO_TOTAL };
		g2.fillPolygon(mx, my, mx.length);

		g2.setColor(new Color(14, 16, 26));
		g2.fillRect(0, ALTO_TOTAL - 105, ANCHO, 105);

		int px = ANCHO - 195;
		int py = 335;
		for (int i = 5; i >= 1; i--) {
			int r = i * 24 + (int) (Math.sin(tickAnimacion * 0.12 + i) * 5);
			g2.setColor(i == 1 ? new Color(220, 245, 255, 210)
					: new Color(145 - i * 15, 75, 245, 45 + (5 - i) * 28));
			g2.fillOval(px - r, py - r, r * 2, r * 2);
		}
		dibujarPaco(g2, px - 34, py - 24, 68, true);

		dibujarParticulas(g2);

		g2.setFont(FONT_LOGO);
		g2.setColor(new Color(0, 0, 0, 180));
		g2.drawString("LAS AVENTURAS DE PACO", 64, 92);
		g2.setColor(new Color(250, 208, 78));
		g2.drawString("LAS AVENTURAS DE PACO", 60, 88);

		g2.setFont(FONT_SUBTITLE);
		g2.setColor(new Color(155, 215, 255));
		g2.drawString("EL MULTIVERSO CASTIZO  ·  ROL TACTICO D&D 2D", 62, 114);

		if (mostrandoAyudaMenu) {
			dibujarPanelAyudaMenu(g2);
			return;
		}

		g2.setColor(new Color(20, 24, 38, 225));
		g2.fillRoundRect(60, 134, 495, 50, 12, 12);
		g2.setColor(existeGuardado ? new Color(115, 235, 165) : new Color(95, 105, 130));
		g2.drawRoundRect(60, 134, 495, 50, 12, 12);

		g2.setFont(FONT_TINY);
		g2.setColor(existeGuardado ? new Color(115, 235, 165) : Color.GRAY);
		g2.drawString(existeGuardado ? "PARTIDA GUARDADA DETECTADA" : "ESTADO DE GUARDADO", 76, 152);

		g2.setFont(FONT_BODY);
		g2.setColor(existeGuardado ? Color.WHITE : Color.LIGHT_GRAY);
		g2.drawString(resumenGuardado, 76, 172);

		botonesMenuPrincipal.clear();
		PerfilInicial perfil = PerfilInicial.values()[selPerfilInicial];
		String[] etiquetas = {
			existeGuardado ? "Continuar Partida" : "Continuar Partida (Sin datos)",
			"Nueva Partida  ·  <" + perfil.nombre + ">",
			"Modo Pantalla: " + (pantallaCompleta ? "Pantalla Completa [F11]" : "Ventana [F11]"),
			"Controles y Guia del Juego",
			"Salir al Escritorio"
		};

		for (int i = 0; i < etiquetas.length; i++) {
			int bx = 60;
			int by = 200 + i * 56;
			int bw = 495;
			int bh = 46;
			botonesMenuPrincipal.add(new Rectangle(bx, by, bw, bh));

			boolean sel = (i == selMenuPrincipal);
			boolean deshabilitado = (i == 0 && !existeGuardado);

			g2.setColor(sel ? new Color(42, 48, 72, 240) : new Color(22, 25, 38, 220));
			g2.fillRoundRect(bx, by, bw, bh, 12, 12);

			g2.setColor(deshabilitado ? new Color(70, 75, 90)
					: (sel ? new Color(250, 205, 75) : new Color(90, 105, 140)));
			g2.setStroke(sel ? STROKE_2 : STROKE_1);
			g2.drawRoundRect(bx, by, bw, bh, 12, 12);
			g2.setStroke(STROKE_1);

			g2.setFont(FONT_TITLE);
			g2.setColor(deshabilitado ? Color.GRAY : (sel ? new Color(255, 225, 110) : Color.WHITE));
			g2.drawString((sel ? "▸ " : "  ") + etiquetas[i], bx + 16, by + 23);

			if (i == 1) {
				g2.setFont(FONT_TINY);
				g2.setColor(new Color(145, 225, 185));
				g2.drawString(perfil.descripcion + "  (Usa [A/D] o Flechas para cambiar)", bx + 32, by + 38);
			} else if (i == 0 && existeGuardado) {
				g2.setFont(FONT_TINY);
				g2.setColor(new Color(165, 205, 245));
				g2.drawString("Retoma exactamente donde lo dejaste", bx + 32, by + 38);
			}
		}

		g2.setFont(FONT_SMALL);
		g2.setColor(new Color(180, 190, 215));
		g2.drawString("[W/S] Navegar   [A/D] Perfil   [ENTER / Clic] Elegir   [F11] Pantalla Completa   ·   Autoguardado activo", 62, ALTO_TOTAL - 22);
	}

	private void dibujarPanelAyudaMenu(Graphics2D g2) {
		g2.setColor(new Color(18, 22, 34, 244));
		g2.fillRoundRect(60, 140, ANCHO - 120, 410, 16, 16);
		g2.setColor(new Color(110, 210, 255));
		g2.setStroke(STROKE_2);
		g2.drawRoundRect(60, 140, ANCHO - 120, 410, 16, 16);
		g2.setStroke(STROKE_1);

		g2.setFont(FONT_TITLE);
		g2.setColor(new Color(250, 208, 78));
		g2.drawString("GUIA RAPIDA Y CONTROLES", 88, 178);

		String[] lineas = {
			"• Movimiento: [W A S D] o [Flechas]. Cada mundo tiene un mapa distinto (Cruz, Archipielago y Espiral).",
			"• Interaccion: [E] o [ESPACIO] para hablar con NPCs, abrir cofres, descansar en hogueras o portales.",
			"• Comercio: Acercate a un mercader ($) y pulsa [T] para Comprar o Vender objetos (pestaña VENDER).",
			"• Inventario Visual: Pulsa [H] o [I] para ver tu equipo, cuadricula de mochila, misiones y Codice Lore.",
			"• Combate D&D: [1] Ataque, [2] Habilidad de clase, [3] Guardia (+3 CA), [4] Pocion ([Q] cambiar), [5] Huir.",
			"• Pausa y Pantalla Completa: [ESC] o [P] para pausar; [F11] o [ALT+ENTER] para Pantalla Completa.",
			"• Autoguardado: Guarda automaticamente al cambiar de zona, ganar combates o cerrar el juego."
		};

		g2.setFont(FONT_BODY);
		g2.setColor(Color.WHITE);
		for (int i = 0; i < lineas.length; i++) {
			g2.drawString(lineas[i], 88, 216 + i * 38);
		}

		g2.setFont(FONT_SUBTITLE);
		g2.setColor(new Color(115, 245, 165));
		g2.drawString("Pulsa [ENTER], [ESC] o haz clic para volver al Menu Principal", 88, 515);
	}

	private void dibujarMenuPausa(Graphics2D g2) {
		g2.setColor(new Color(8, 10, 16, 198));
		g2.fillRect(0, 0, ANCHO, ALTO_TOTAL);

		int pw = 470;
		int ph = 510;
		int px = (ANCHO - pw) / 2;
		int py = (ALTO_TOTAL - ph) / 2;

		g2.setColor(new Color(20, 23, 36, 248));
		g2.fillRoundRect(px, py, pw, ph, 18, 18);
		g2.setColor(new Color(245, 200, 75));
		g2.setStroke(STROKE_2);
		g2.drawRoundRect(px, py, pw, ph, 18, 18);
		g2.setStroke(STROKE_1);

		g2.setFont(FONT_BANNER);
		g2.setColor(new Color(250, 208, 78));
		g2.drawString("JUEGO EN PAUSA", px + 148, py + 40);

		g2.setFont(FONT_SMALL);
		g2.setColor(new Color(175, 195, 225));
		g2.drawString("Paco Nv." + paco.getNivel() + "  ·  " + mundo.nombresZonas[mundo.mundoActual][mundo.zonaActual]
				+ "  ·  Tiempo: " + formatearTiempo(segundosJugados), px + 36, py + 64);

		botonesMenuPausa.clear();
		String[] opciones = {
			"Reanudar Partida  [ESC]",
			"Inventario Visual y Ficha  [H]",
			pantallaCompleta ? "Cambiar a Modo Ventana  [F11]" : "Activar Pantalla Completa  [F11]",
			"Guardar Partida Ahora  [F5]",
			"Cargar Ultimo Guardado  [F9]",
			"Guardar y Volver al Menu Principal",
			"Guardar y Salir del Juego"
		};

		for (int i = 0; i < opciones.length; i++) {
			int bx = px + 34;
			int by = py + 84 + i * 52;
			int bw = pw - 68;
			int bh = 40;
			botonesMenuPausa.add(new Rectangle(bx, by, bw, bh));

			boolean sel = (i == selMenuPausa);
			g2.setColor(sel ? new Color(46, 54, 80) : new Color(28, 32, 48));
			g2.fillRoundRect(bx, by, bw, bh, 10, 10);
			g2.setColor(sel ? new Color(115, 245, 165) : new Color(80, 92, 125));
			g2.drawRoundRect(bx, by, bw, bh, 10, 10);

			g2.setFont(FONT_SUBTITLE);
			g2.setColor(sel ? new Color(115, 245, 165) : Color.WHITE);
			g2.drawString((sel ? "▸ " : "  ") + opciones[i], bx + 16, by + 25);
		}

		g2.setFont(FONT_TINY);
		g2.setColor(new Color(165, 175, 200));
		g2.drawString("El progreso se autoguarda al cambiar de zona, ganar combates o salir.", px + 60, py + ph - 16);
	}

	private void dibujarIndicadorAutoGuardado(Graphics2D g2) {
		float alpha = Math.min(1.0f, indicadorAutoSaveFrames / 15.0f);
		Composite orig = g2.getComposite();
		g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

		int bx = 14;
		int by = 14;
		int bw = 158;
		int bh = 28;

		g2.setColor(new Color(14, 18, 28, 220));
		g2.fillRoundRect(bx, by, bw, bh, 14, 14);
		g2.setColor(new Color(115, 245, 165));
		g2.drawRoundRect(bx, by, bw, bh, 14, 14);

		int cx = bx + 16;
		int cy = by + 14;
		int r = 6;
		double ang = tickAnimacion * 0.25;
		g2.drawOval(cx - r, cy - r, r * 2, r * 2);
		g2.drawLine(cx, cy, (int) (cx + Math.cos(ang) * r), (int) (cy + Math.sin(ang) * r));

		g2.setFont(FONT_TINY);
		g2.setColor(Color.WHITE);
		g2.drawString(textoIndicadorSave, bx + 28, by + 18);

		g2.setComposite(orig);
	}

	// =========================================================================
	// MOTOR GRAFICO 2.5D DEL MUNDO
	// =========================================================================

	private void dibujarMapaProfesional(Graphics2D g2) {
		int[][] mapa = mundo.mapas[mundo.mundoActual][mundo.zonaActual];

		for (int f = 0; f < FILAS; f++) {
			for (int c = 0; c < COLS; c++) {
				int x = c * TILE;
				int y = f * TILE;
				int t = mapa[f][c];
				int h = Math.abs(hash2D(c, f, mundo.mundoActual * 31 + mundo.zonaActual));

				dibujarSueloBase(g2, x, y, c, f, h);

				// Sombra proyectada desde muros/arboles superiores
				if (t != GestorMundo.ARBOL && t != GestorMundo.ROCA && f > 0
						&& (mapa[f - 1][c] == GestorMundo.ARBOL || mapa[f - 1][c] == GestorMundo.ROCA)) {
					g2.setColor(new Color(0, 0, 0, 50));
					g2.fillRect(x, y, TILE, 8);
				}

				if (t == GestorMundo.CAMINO) dibujarCamino(g2, x, y, c, f, h);
				else if (t == GestorMundo.AGUA) dibujarAgua(g2, x, y, c, f, mapa);
				else if (t == GestorMundo.ARBOL) dibujarArbolOObstaculo(g2, x, y, c, f, h);
				else if (t == GestorMundo.ROCA) dibujarRocaOMuro(g2, x, y, h);
				else if (t == GestorMundo.HOGUERA) dibujarHoguera(g2, x, y);
				else if (t == GestorMundo.MONOLITO) dibujarMonolito(g2, x, y);
				else if (t == GestorMundo.PORTAL) dibujarPortalTile(g2, x, y);
			}
		}

		dibujarFlechasSalidaZona(g2);

		for (Cofre2D c : mundo.cofres) {
			if (c.mundo == mundo.mundoActual && c.zona == mundo.zonaActual) {
				dibujarCofre(g2, c);
			}
		}

		for (EventoMapa2D ev : mundo.eventosMapa) {
			if (ev.mundo == mundo.mundoActual && ev.zona == mundo.zonaActual && ev.detectado) {
				dibujarEventoMapa(g2, ev);
			}
		}

		for (Npc2D npc : mundo.npcs) {
			if (npc.mundo == mundo.mundoActual && npc.zona == mundo.zonaActual) {
				dibujarNpc(g2, npc);
			}
		}

		for (Enemigo2D en : mundo.enemigos) {
			if (en.mundo == mundo.mundoActual && en.zona == mundo.zonaActual && !en.derrotado) {
				dibujarEnemigo(g2, en);
			}
		}

		if (inmunidadCombateFrames == 0 || (tickAnimacion % 4 < 2)) {
			dibujarPaco(g2, (int) pacoX, (int) pacoY, TAM_PACO, false);
		}

		dibujarParticulas(g2);
		g2.setFont(FONT_SMALL);
		for (TextoFlotante tf : textosFlotantes) {
			g2.setColor(new Color(0, 0, 0, 185));
			g2.drawString(tf.texto, (int) tf.x + 1, (int) tf.y + 1);
			g2.setColor(tf.color);
			g2.drawString(tf.texto, (int) tf.x, (int) tf.y);
		}
	}

	private void dibujarSueloBase(Graphics2D g2, int x, int y, int c, int f, int h) {
		if (mundo.mundoActual == 0) {
			if (mundo.zonaActual >= 6) {
				// Galeria subterranea con piedras y cristales bioluminiscentes
				g2.setColor((h % 2 == 0) ? new Color(54, 52, 62) : new Color(48, 46, 56));
				g2.fillRect(x, y, TILE, TILE);
				g2.setColor(new Color(72, 70, 84));
				g2.fillOval(x + 8 + (h % 18), y + 10 + ((h >> 3) % 18), 7, 4);
				if (h % 11 == 0) {
					g2.setColor(new Color(95, 225, 255, 165));
					int[] cx = { x + 16, x + 20, x + 24 };
					int[] cy = { y + 24, y + 14, y + 24 };
					g2.fillPolygon(cx, cy, 3);
				}
			} else {
				g2.setColor((h % 2 == 0) ? new Color(70, 118, 56) : new Color(78, 126, 62));
				g2.fillRect(x, y, TILE, TILE);
				g2.setColor(new Color(98, 152, 78));
				int gx = x + 6 + (h % 26);
				int gy = y + 8 + ((h >> 4) % 26);
				g2.drawLine(gx, gy, gx - 2, gy - 6);
				g2.drawLine(gx + 3, gy, gx + 5, gy - 5);
				g2.drawLine(gx + 1, gy, gx + 1, gy - 7);
				if (h % 8 == 0) {
					g2.setColor((h % 16 == 0) ? new Color(250, 225, 95) : new Color(245, 245, 255));
					g2.fillOval(x + 13, y + 17, 4, 4);
					g2.setColor(new Color(235, 145, 55));
					g2.fillOval(x + 14, y + 18, 2, 2);
				}
			}
		} else if (mundo.mundoActual == 1) {
			// Arena dorada de playa con ondas y conchas marinas
			g2.setColor((h % 2 == 0) ? new Color(228, 201, 140) : new Color(221, 193, 132));
			g2.fillRect(x, y, TILE, TILE);
			g2.setColor(new Color(196, 165, 105));
			g2.drawArc(x + 5 + (h % 16), y + 11 + ((h >> 3) % 18), 16, 6, 15, 150);
			if (h % 10 == 0) {
				g2.setColor(new Color(255, 236, 232));
				g2.fillOval(x + 22, y + 24, 5, 4);
				g2.setColor(new Color(235, 120, 110));
				g2.drawArc(x + 22, y + 24, 5, 4, 0, 180);
			}
		} else {
			// Marmol ajedrezado pulido del Catastro con brillo sutil
			boolean par = ((c + f) % 2 == 0);
			g2.setColor(par ? new Color(72, 76, 92) : new Color(56, 60, 74));
			g2.fillRect(x, y, TILE, TILE);
			g2.setColor(new Color(42, 45, 56));
			g2.drawRect(x, y, TILE, TILE);
			if (par) {
				g2.setColor(new Color(110, 118, 142, 55));
				g2.drawLine(x + 4, y + 4, x + 14, y + 4);
				g2.drawLine(x + 4, y + 4, x + 4, y + 14);
			}
		}
	}

	private void dibujarCamino(Graphics2D g2, int x, int y, int c, int f, int h) {
		if (mundo.mundoActual == 1) {
			// Pasarela de madera costera con clavos
			g2.setColor(new Color(165, 115, 68));
			g2.fillRect(x, y, TILE, TILE);
			g2.setColor(new Color(122, 80, 44));
			for (int i = 0; i < TILE; i += 11) {
				g2.drawLine(x, y + i, x + TILE, y + i);
				g2.setColor(new Color(95, 60, 32));
				g2.fillRect(x + 4, y + i + 4, 2, 2);
				g2.fillRect(x + TILE - 6, y + i + 4, 2, 2);
				g2.setColor(new Color(122, 80, 44));
			}
		} else if (mundo.mundoActual == 2) {
			// Alfombra roja oficial con ribete dorado
			g2.setColor(new Color(138, 38, 46));
			g2.fillRect(x, y, TILE, TILE);
			g2.setColor(new Color(220, 180, 75, 165));
			g2.drawRect(x + 3, y + 3, TILE - 6, TILE - 6);
		} else {
			// Adoquinado urbano del Barrio
			g2.setColor(new Color(148, 132, 108));
			g2.fillRect(x, y, TILE, TILE);
			g2.setColor(new Color(120, 104, 82));
			g2.fillRoundRect(x + 3, y + 4, 17, 15, 6, 6);
			g2.fillRoundRect(x + 23, y + 6, 17, 14, 6, 6);
			g2.fillRoundRect(x + 5, y + 23, 16, 16, 6, 6);
			g2.fillRoundRect(x + 24, y + 22, 16, 17, 6, 6);
			if (h % 3 == 0) {
				g2.setColor(new Color(178, 163, 140));
				g2.fillRoundRect(x + 6, y + 6, 11, 5, 4, 4);
			}
		}
	}

	private void dibujarAgua(Graphics2D g2, int x, int y, int c, int f, int[][] mapa) {
		g2.setColor(mundo.mundoActual == 2 ? new Color(28, 92, 78) : new Color(28, 116, 198));
		g2.fillRect(x, y, TILE, TILE);

		g2.setColor(mundo.mundoActual == 2 ? new Color(115, 235, 195, 145) : new Color(215, 242, 255, 175));
		if (f > 0 && mapa[f - 1][c] != GestorMundo.AGUA) g2.fillRect(x, y, TILE, 3);
		if (f < FILAS - 1 && mapa[f + 1][c] != GestorMundo.AGUA) g2.fillRect(x, y + TILE - 3, TILE, 3);
		if (c > 0 && mapa[f][c - 1] != GestorMundo.AGUA) g2.fillRect(x, y, 3, TILE);
		if (c < COLS - 1 && mapa[f][c + 1] != GestorMundo.AGUA) g2.fillRect(x + TILE - 3, y, 3, TILE);

		int onda = (int) (Math.sin((tickAnimacion * 0.14) + c + f) * 4);
		g2.setColor(mundo.mundoActual == 2 ? new Color(95, 210, 165, 165) : new Color(145, 225, 255, 185));
		g2.drawArc(x + 6 + onda, y + 11, 16, 6, 0, 180);
		g2.drawArc(x + 20 - onda, y + 27, 16, 6, 0, 180);
	}

	private void dibujarArbolOObstaculo(Graphics2D g2, int x, int y, int c, int f, int h) {
		g2.setColor(new Color(0, 0, 0, 80));
		g2.fillOval(x + 4, y + TILE - 12, TILE - 8, 11);

		if (mundo.mundoActual == 2) {
			// Archivador metalico 2.5D con cajones y tiradores
			g2.setColor(new Color(82, 90, 108));
			g2.fillRoundRect(x + 6, y + 3, TILE - 12, TILE - 7, 6, 6);
			g2.setColor(new Color(124, 134, 154));
			g2.fillRoundRect(x + 7, y + 3, TILE - 14, 8, 4, 4);
			g2.setColor(new Color(48, 54, 64));
			g2.drawRoundRect(x + 6, y + 3, TILE - 12, TILE - 7, 6, 6);
			g2.drawLine(x + 8, y + 18, x + TILE - 8, y + 18);
			g2.drawLine(x + 8, y + 30, x + TILE - 8, y + 30);
			g2.setColor(new Color(235, 240, 250));
			g2.fillRect(x + 19, y + 11, 6, 3);
			g2.fillRect(x + 19, y + 23, 6, 3);
		} else if (mundo.mundoActual == 1) {
			// Palmera costera con cocos
			g2.setColor(new Color(118, 78, 44));
			g2.fillRect(x + 19, y + 16, 6, 22);
			g2.setColor(new Color(88, 56, 30));
			g2.drawLine(x + 19, y + 22, x + 25, y + 22);
			g2.drawLine(x + 19, y + 29, x + 25, y + 29);
			g2.setColor(new Color(38, 132, 58));
			g2.fillArc(x + 3, y + 6, 21, 14, 20, 160);
			g2.fillArc(x + 20, y + 6, 21, 14, 0, 160);
			g2.setColor(new Color(62, 168, 82));
			g2.fillArc(x + 8, y + 2, 28, 14, 10, 160);
			g2.setColor(new Color(92, 58, 32));
			g2.fillOval(x + 17, y + 13, 5, 5);
			g2.fillOval(x + 22, y + 14, 5, 5);
		} else {
			// Arbol frondoso multicapa
			g2.setColor(new Color(96, 62, 36));
			g2.fillRect(x + 18, y + 25, 8, 14);
			g2.setColor(new Color(26, 78, 38));
			g2.fillOval(x + 3, y + 7, TILE - 6, TILE - 14);
			g2.setColor(new Color(40, 108, 52));
			g2.fillOval(x + 6, y + 4, TILE - 12, TILE - 15);
			g2.setColor(new Color(58, 138, 68));
			g2.fillOval(x + 10, y + 3, TILE - 20, TILE - 22);
			if (h % 4 == 0) {
				g2.setColor(new Color(225, 65, 55));
				g2.fillOval(x + 14, y + 12, 4, 4);
				g2.fillOval(x + 25, y + 16, 4, 4);
			}
		}
	}

	private void dibujarRocaOMuro(Graphics2D g2, int x, int y, int h) {
		g2.setColor(new Color(0, 0, 0, 85));
		g2.fillOval(x + 4, y + TILE - 10, TILE - 8, 9);

		// Cuerpo principal 2.5D con cara frontal mas oscura y corona iluminada
		g2.setColor(new Color(62, 65, 76));
		g2.fillRoundRect(x + 4, y + 6, TILE - 8, TILE - 10, 11, 11);
		g2.setColor(new Color(92, 96, 112));
		g2.fillRoundRect(x + 5, y + 6, TILE - 10, TILE - 16, 10, 10);
		g2.setColor(new Color(128, 134, 152));
		g2.fillRoundRect(x + 8, y + 8, TILE - 18, (TILE - 18) / 2, 7, 7);
		g2.setColor(new Color(42, 44, 54));
		g2.drawRoundRect(x + 4, y + 6, TILE - 8, TILE - 10, 11, 11);
		if (h % 3 == 0) {
			g2.drawLine(x + 14, y + 18, x + 22, y + 26);
		}
	}

	private void dibujarHoguera(Graphics2D g2, int x, int y) {
		int cx = x + TILE / 2;
		int cy = y + TILE / 2 + 4;
		g2.setColor(new Color(115, 115, 125));
		for (int i = 0; i < 8; i++) {
			double a = i * Math.PI / 4;
			g2.fillOval((int) (cx + Math.cos(a) * 13) - 3, (int) (cy + Math.sin(a) * 10) - 3, 6, 6);
		}
		g2.setColor(new Color(110, 65, 35));
		g2.setStroke(STROKE_3);
		g2.drawLine(cx - 9, cy + 4, cx + 9, cy - 3);
		g2.drawLine(cx - 9, cy - 3, cx + 9, cy + 4);
		g2.setStroke(STROKE_1);
		int parpadeo = (int) (Math.sin(tickAnimacion * 0.45) * 3);
		g2.setColor(new Color(255, 105, 30));
		g2.fillOval(cx - 8, cy - 13 - parpadeo, 16, 18 + parpadeo);
		g2.setColor(new Color(255, 220, 75));
		g2.fillOval(cx - 4, cy - 9 - parpadeo / 2, 8, 12);
	}

	private void dibujarMonolito(Graphics2D g2, int x, int y) {
		g2.setColor(new Color(0, 0, 0, 80));
		g2.fillOval(x + 8, y + TILE - 10, TILE - 16, 8);
		g2.setColor(new Color(54, 64, 82));
		int[] px = { x + 12, x + 22, x + 32, x + 30, x + 14 };
		int[] py = { y + 12, y + 4, y + 12, y + 38, y + 38 };
		g2.fillPolygon(px, py, 5);
		g2.setColor(new Color(82, 95, 118));
		g2.drawPolygon(px, py, 5);
		int brillo = 160 + (int) (Math.sin(tickAnimacion * 0.18) * 80);
		g2.setColor(new Color(70, 230, 255, Math.max(80, Math.min(255, brillo))));
		g2.fillOval(x + 19, y + 16, 6, 12);
	}

	private void dibujarPortalTile(Graphics2D g2, int x, int y) {
		int cx = x + TILE / 2;
		int cy = y + TILE / 2;
		for (int i = 3; i >= 1; i--) {
			int r = i * 6 + (int) (Math.sin(tickAnimacion * 0.2 + i) * 2);
			g2.setColor(i == 1 ? new Color(220, 245, 255)
					: (i == 2 ? new Color(155, 85, 255, 200) : new Color(85, 45, 185, 140)));
			g2.fillOval(cx - r, cy - r, r * 2, r * 2);
		}
	}

	private void dibujarFlechasSalidaZona(Graphics2D g2) {
		int m = mundo.mundoActual;
		int z = mundo.zonaActual;
		int pulso = (int) (Math.sin(tickAnimacion * 0.2) * 3);
		g2.setFont(FONT_SUBTITLE);
		g2.setColor(new Color(255, 235, 120, 210));
		if (obtenerZonaEste(m, z) >= 0) g2.drawString(">>", ANCHO - 24 + pulso, MAPA_ALTO / 2 + 4);
		if (obtenerZonaOeste(m, z) >= 0) g2.drawString("<<", 8 - pulso, MAPA_ALTO / 2 + 4);
		if (obtenerZonaNorte(m, z) >= 0) g2.drawString("^^", ANCHO / 2 - 8, 17 - pulso);
		if (obtenerZonaSur(m, z) >= 0) g2.drawString("vv", ANCHO / 2 - 8, MAPA_ALTO - 8 + pulso);
	}

	private void dibujarCofre(Graphics2D g2, Cofre2D c) {
		int x = c.col * TILE + 7;
		int y = c.fila * TILE + 10;
		int w = TILE - 14;
		int h = TILE - 18;
		g2.setColor(new Color(0, 0, 0, 80));
		g2.fillOval(x + 2, y + h - 3, w - 4, 8);

		Color borde = c.abierto ? new Color(130, 125, 120) : ReglasDnD.colorPorRareza(c.rareza);
		if (!c.abierto) {
			g2.setColor(new Color(borde.getRed(), borde.getGreen(), borde.getBlue(), 55));
			g2.fillOval(x - 3, y - 3, w + 6, h + 6);
		}

		Color base = c.abierto ? new Color(82, 72, 62) : new Color(152, 94, 44);
		g2.setColor(base);
		g2.fillRoundRect(x, y, w, h, 6, 6);

		g2.setColor(borde);
		g2.setStroke(STROKE_2);
		g2.drawRoundRect(x, y, w, h, 6, 6);
		if (c.abierto) {
			g2.setColor(new Color(28, 24, 22));
			g2.fillRect(x + 3, y + 4, w - 6, 7);
		} else {
			g2.drawLine(x, y + h / 2, x + w, y + h / 2);
			g2.fillRect(x + w / 2 - 2, y + h / 2 - 3, 5, 6);
		}
		g2.setStroke(STROKE_1);
	}

	private void dibujarEventoMapa(Graphics2D g2, EventoMapa2D ev) {
		int x = ev.col * TILE + 8;
		int y = ev.fila * TILE + 8;
		int s = TILE - 16;
		if ("PUERTA".equals(ev.tipo)) {
			g2.setColor(new Color(128, 76, 38));
			g2.fillRoundRect(x, y, s, s, 6, 6);
			g2.setColor(new Color(225, 190, 75));
			g2.drawRoundRect(x, y, s, s, 6, 6);
			g2.fillOval(x + s / 2 - 3, y + s / 2 - 3, 6, 6);
		} else {
			g2.setColor(new Color(215, 75, 65, 200));
			g2.drawLine(x + 4, y + 4, x + s - 4, y + s - 4);
			g2.drawLine(x + s - 4, y + 4, x + 4, y + s - 4);
		}
	}

	private void dibujarNpc(Graphics2D g2, Npc2D npc) {
		int x = npc.col * TILE + 6;
		int y = npc.fila * TILE + 6;
		int bob = (int) (Math.sin(tickAnimacion * 0.15 + npc.col) * 1.5);

		g2.setColor(new Color(0, 0, 0, 85));
		g2.fillOval(x + 3, y + TAM_PACO - 5, TAM_PACO - 6, 8);

		g2.setColor(npc.colorRopa.darker());
		g2.fillRoundRect(x + 4, y + 12 + bob, TAM_PACO - 8, TAM_PACO - 14, 8, 8);
		g2.setColor(npc.colorRopa);
		g2.fillRoundRect(x + 6, y + 13 + bob, TAM_PACO - 12, TAM_PACO - 16, 6, 6);

		g2.setColor(new Color(242, 204, 172));
		g2.fillOval(x + 7, y + 2 + bob, TAM_PACO - 14, 14);
		g2.setColor(new Color(30, 30, 35));
		g2.fillRect(x + 11, y + 8 + bob, 2, 2);
		g2.fillRect(x + 18, y + 8 + bob, 2, 2);

		int globoY = y - 15 + bob;
		g2.setColor(npc.esMercader ? new Color(245, 195, 55) : new Color(95, 210, 255));
		g2.fillRoundRect(x + 8, globoY, 16, 13, 6, 6);
		g2.setColor(Color.BLACK);
		g2.setFont(FONT_TINY);
		g2.drawString(npc.esMercader ? "$" : "!", x + 13, globoY + 10);
	}

	private void dibujarEnemigo(Graphics2D g2, Enemigo2D en) {
		int x = (int) en.x;
		int y = (int) en.y;
		int bob = (int) (Math.sin(tickAnimacion * 0.22 + x * 0.05) * 2);

		if (en.esJefeFinal() || en.esMiniboss()) {
			g2.setColor(en.esJefeFinal() ? new Color(235, 55, 75, 85) : new Color(245, 165, 55, 75));
			g2.fillOval(x - 6, y - 6, TAM_PACO + 12, TAM_PACO + 12);
		}

		g2.setColor(new Color(0, 0, 0, 95));
		g2.fillOval(x + 2, y + TAM_PACO - 5, TAM_PACO - 4, 8);

		g2.setColor(en.colorPrincipal.darker());
		g2.fillRoundRect(x + 2, y + 4 + bob, TAM_PACO - 4, TAM_PACO - 6, 10, 10);
		g2.setColor(en.colorPrincipal);
		g2.fillRoundRect(x + 4, y + 5 + bob, TAM_PACO - 8, TAM_PACO - 9, 8, 8);

		if (en.esJefeFinal() || en.esMiniboss()) {
			g2.setColor(new Color(255, 215, 75));
			int[] cx = { x + 7, x + 11, x + 16, x + 21, x + 25 };
			int[] cy = { y + 5 + bob, y - 2 + bob, y + 4 + bob, y - 2 + bob, y + 5 + bob };
			g2.fillPolygon(cx, cy, 5);
		}

		g2.setColor(Color.WHITE);
		g2.fillOval(x + 8, y + 11 + bob, 6, 5);
		g2.fillOval(x + 18, y + 11 + bob, 6, 5);
		g2.setColor(new Color(220, 30, 30));
		g2.fillOval(x + 10, y + 12 + bob, 3, 3);
		g2.fillOval(x + 20, y + 12 + bob, 3, 3);

		if (en.enAlerta) {
			g2.setColor(new Color(255, 65, 65));
			g2.setFont(FONT_SUBTITLE);
			g2.drawString("!", x + 13, y - 5);
		}

		if (en.vida < en.vidaMax || en.esJefeFinal() || en.esMiniboss()) {
			int bw = TAM_PACO + 6;
			int bx = x - 3;
			int by = y - 8;
			g2.setColor(new Color(20, 20, 25, 210));
			g2.fillRoundRect(bx, by, bw, 5, 3, 3);
			g2.setColor(new Color(230, 60, 60));
			g2.fillRoundRect(bx, by, (int) (bw * (en.vida / (double) Math.max(1, en.vidaMax))), 5, 3, 3);
		}
	}

	private void dibujarPaco(Graphics2D g2, int x, int y, int tam, boolean enCombate) {
		double escala = tam / (double) TAM_PACO;
		int bob = (pacoMoviendose || enCombate) ? (int) (Math.sin(tickAnimacion * 0.35) * 2 * escala) : 0;
		int paso = pacoMoviendose ? (int) (Math.sin(tickAnimacion * 0.45) * 3 * escala) : 0;

		g2.setColor(new Color(0, 0, 0, 90));
		g2.fillOval(x + (int) (3 * escala), y + tam - (int) (5 * escala), tam - (int) (6 * escala), (int) (8 * escala));

		Color colorClase = ReglasDnD.colorPorClase(paco.getClase());
		if (flashJugador > 0 && enCombate) colorClase = Color.WHITE;

		int ondeo = (int) (Math.sin(tickAnimacion * 0.25) * 2 * escala);
		g2.setColor(colorClase.darker().darker());
		g2.fillRoundRect(x + (int) ((3 - ondeo * 0.5) * escala), y + (int) (13 * escala) + bob,
				tam - (int) (6 * escala), tam - (int) (14 * escala), 8, 8);

		g2.setColor(new Color(65, 45, 35));
		g2.fillOval(x + (int) (7 * escala), y + tam - (int) ((7 - paso * 0.4) * escala), (int) (7 * escala), (int) (5 * escala));
		g2.fillOval(x + (int) (18 * escala), y + tam - (int) ((7 + paso * 0.4) * escala), (int) (7 * escala), (int) (5 * escala));

		g2.setColor(colorClase.darker());
		g2.fillRoundRect(x + (int) (4 * escala), y + (int) (11 * escala) + bob,
				tam - (int) (8 * escala), tam - (int) (14 * escala), 8, 8);

		g2.setColor(colorClase);
		g2.fillRoundRect(x + (int) (6 * escala), y + (int) (12 * escala) + bob,
				tam - (int) (12 * escala), tam - (int) (16 * escala), 6, 6);

		g2.setColor(new Color(245, 206, 174));
		g2.fillOval(x + (int) (7 * escala), y + (int) (2 * escala) + bob,
				tam - (int) (14 * escala), (int) (14 * escala));

		g2.setColor(new Color(78, 48, 32));
		g2.fillArc(x + (int) (7 * escala), y + (int) (1 * escala) + bob,
				tam - (int) (14 * escala), (int) (10 * escala), 0, 180);

		g2.setColor(new Color(25, 25, 30));
		if (direccionPaco != 1 || enCombate) {
			int ox = (direccionPaco == 2) ? -2 : (direccionPaco == 3 || enCombate ? 2 : 0);
			g2.fillRect(x + (int) ((11 + ox) * escala), y + (int) (8 * escala) + bob, (int) (2 * escala), (int) (3 * escala));
			g2.fillRect(x + (int) ((17 + ox) * escala), y + (int) (8 * escala) + bob, (int) (2 * escala), (int) (3 * escala));
		}

		if (paco.getEscudo_equipado() != null) {
			g2.setColor(new Color(175, 185, 205));
			g2.fillOval(x + (int) (1 * escala), y + (int) (14 * escala) + bob, (int) (8 * escala), (int) (10 * escala));
			g2.setColor(new Color(235, 195, 75));
			g2.drawOval(x + (int) (1 * escala), y + (int) (14 * escala) + bob, (int) (8 * escala), (int) (10 * escala));
		}

		if (paco.getArma_equipada() != null) {
			g2.setColor(new Color(225, 235, 245));
			g2.setStroke(STROKE_2);
			int wx = x + tam - (int) (4 * escala);
			int wy = y + (int) (16 * escala) + bob;
			g2.drawLine(wx, wy, wx + (int) (6 * escala), wy - (int) (10 * escala));
			g2.setColor(new Color(215, 165, 55));
			g2.drawLine(wx - 2, wy - 2, wx + 4, wy + 1);
			g2.setStroke(STROKE_1);
		}
	}

	private void dibujarParticulas(Graphics2D g2) {
		for (Particula p : particulas) {
			int alpha = Math.max(0, Math.min(255, (int) (255.0 * p.vida / Math.max(1, p.vidaMax))));
			g2.setColor(new Color(p.color.getRed(), p.color.getGreen(), p.color.getBlue(), alpha));
			int r = Math.max(2, (int) p.tam);
			g2.fillOval((int) p.x - r / 2, (int) p.y - r / 2, r, r);
		}
	}

	private void dibujarIluminacionYVignette(Graphics2D g2) {
		int[][] mapa = mundo.mapas[mundo.mundoActual][mundo.zonaActual];
		Composite original = g2.getComposite();
		g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.25f));
		for (int f = 0; f < FILAS; f++) {
			for (int c = 0; c < COLS; c++) {
				if (mapa[f][c] == GestorMundo.HOGUERA) {
					float radio = TILE * 2.6f + (float) (Math.sin(tickAnimacion * 0.3) * 5);
					RadialGradientPaint rgp = new RadialGradientPaint(
							new Point2D.Float(c * TILE + 22, f * TILE + 22),
							radio,
							new float[] { 0.0f, 1.0f },
							new Color[] { new Color(255, 175, 65, 220), new Color(255, 120, 30, 0) });
					g2.setPaint(rgp);
					g2.fillOval((int) (c * TILE + 22 - radio), (int) (f * TILE + 22 - radio), (int) (radio * 2), (int) (radio * 2));
				} else if (mapa[f][c] == GestorMundo.PORTAL) {
					float radio = TILE * 2.4f + (float) (Math.cos(tickAnimacion * 0.25) * 4);
					RadialGradientPaint rgp = new RadialGradientPaint(
							new Point2D.Float(c * TILE + 22, f * TILE + 22),
							radio,
							new float[] { 0.0f, 1.0f },
							new Color[] { new Color(175, 115, 255, 210), new Color(115, 60, 210, 0) });
					g2.setPaint(rgp);
					g2.fillOval((int) (c * TILE + 22 - radio), (int) (f * TILE + 22 - radio), (int) (radio * 2), (int) (radio * 2));
				}
			}
		}

		float radioPaco = TILE * 1.9f;
		RadialGradientPaint luzPaco = new RadialGradientPaint(
				new Point2D.Float((float) (pacoX + 16), (float) (pacoY + 16)),
				radioPaco,
				new float[] { 0.0f, 1.0f },
				new Color[] { new Color(255, 235, 190, 95), new Color(255, 235, 190, 0) });
		g2.setPaint(luzPaco);
		g2.fillOval((int) (pacoX + 16 - radioPaco), (int) (pacoY + 16 - radioPaco), (int) (radioPaco * 2), (int) (radioPaco * 2));
		g2.setComposite(original);

		RadialGradientPaint vignette = new RadialGradientPaint(
				new Point2D.Float(ANCHO / 2f, MAPA_ALTO / 2f),
				ANCHO * 0.62f,
				new float[] { 0.55f, 1.0f },
				new Color[] {
					new Color(0, 0, 0, 0),
					mundo.mundoActual == 2 ? new Color(8, 10, 18, 150) : new Color(10, 12, 18, 95)
				});
		g2.setPaint(vignette);
		g2.fillRect(0, 0, ANCHO, MAPA_ALTO);
	}

	private void dibujarPromptsProximidad(Graphics2D g2) {
		if (pantalla != Pantalla.EXPLORACION) return;
		int colP = (int) ((pacoX + TAM_PACO / 2.0) / TILE);
		int filaP = (int) ((pacoY + TAM_PACO / 2.0) / TILE);

		for (Npc2D npc : mundo.npcs) {
			if (npc.mundo == mundo.mundoActual && npc.zona == mundo.zonaActual
					&& Math.abs(npc.col - colP) <= 1 && Math.abs(npc.fila - filaP) <= 1) {
				String txt = npc.esMercader ? "[E] Hablar  ·  [T] Tienda" : "[E] Hablar: " + npc.nombre;
				dibujarEtiquetaFlotante(g2, npc.col * TILE + 22, npc.fila * TILE - 18, txt, new Color(250, 210, 75));
				return;
			}
		}

		for (Cofre2D cofre : mundo.cofres) {
			if (cofre.mundo == mundo.mundoActual && cofre.zona == mundo.zonaActual && !cofre.abierto
					&& Math.abs(cofre.col - colP) <= 1 && Math.abs(cofre.fila - filaP) <= 1) {
				dibujarEtiquetaFlotante(g2, cofre.col * TILE + 22, cofre.fila * TILE - 12, "[E] Abrir Cofre", new Color(115, 245, 165));
				return;
			}
		}

		int[][] mapa = mundo.mapas[mundo.mundoActual][mundo.zonaActual];
		for (int df = -1; df <= 1; df++) {
			for (int dc = -1; dc <= 1; dc++) {
				int c = colP + dc;
				int f = filaP + df;
				if (c < 0 || c >= COLS || f < 0 || f >= FILAS) continue;
				int t = mapa[f][c];
				if (t == GestorMundo.HOGUERA) {
					dibujarEtiquetaFlotante(g2, c * TILE + 22, f * TILE - 12, "[E] Descansar (Curar PV)", new Color(255, 180, 75));
					return;
				} else if (t == GestorMundo.MONOLITO) {
					dibujarEtiquetaFlotante(g2, c * TILE + 22, f * TILE - 12, "[E] Examinar Monolito", new Color(95, 225, 255));
					return;
				} else if (t == GestorMundo.PORTAL) {
					dibujarEtiquetaFlotante(g2, c * TILE + 22, f * TILE - 12, "[E] Viajar por Portal", new Color(185, 125, 255));
					return;
				}
			}
		}
	}

	private void dibujarEtiquetaFlotante(Graphics2D g2, int cx, int y, String texto, Color acento) {
		g2.setFont(FONT_TINY);
		FontMetrics fm = g2.getFontMetrics();
		int w = fm.stringWidth(texto) + 16;
		int h = 18;
		int x = Math.max(8, Math.min(ANCHO - w - 8, cx - w / 2));
		int py = Math.max(8, y);

		g2.setColor(new Color(14, 16, 26, 225));
		g2.fillRoundRect(x, py, w, h, 9, 9);
		g2.setColor(acento);
		g2.drawRoundRect(x, py, w, h, 9, 9);
		g2.setColor(Color.WHITE);
		g2.drawString(texto, x + 8, py + 13);
	}

	private void dibujarMinimapaRadar(Graphics2D g2) {
		int mw = 136;
		int mh = 76;
		int mx = ANCHO - mw - 12;
		int my = 12;

		g2.setColor(new Color(14, 16, 24, 215));
		g2.fillRoundRect(mx, my, mw, mh, 10, 10);
		g2.setColor(new Color(110, 125, 160, 180));
		g2.drawRoundRect(mx, my, mw, mh, 10, 10);

		g2.setFont(FONT_TINY);
		g2.setColor(new Color(185, 200, 230));
		g2.drawString("MAPA MUNDO " + (mundo.mundoActual + 1), mx + 8, my + 13);

		// Coordenadas y enlaces especificos para la topologia real de cada mundo
		int[][] posZonas;
		int[][] enlaces;
		if (mundo.mundoActual == 0) {
			// Cruz + Galeria Subterranea
			posZonas = new int[][] {
				{ 30, 36 }, { 54, 36 }, { 78, 36 }, { 30, 20 },
				{ 30, 52 }, { 54, 52 }, { 78, 52 }, { 104, 52 }
			};
			enlaces = new int[][] { {0,1}, {1,2}, {0,3}, {0,4}, {4,5}, {5,2}, {5,6}, {6,7} };
		} else if (mundo.mundoActual == 1) {
			// Archipielago en Zig-Zag
			posZonas = new int[][] {
				{ 14, 22 }, { 14, 46 }, { 42, 46 }, { 42, 22 },
				{ 72, 46 }, { 72, 24 }, { 104, 24 }, { 104, 50 }
			};
			enlaces = new int[][] { {0,1}, {1,2}, {2,3}, {2,4}, {4,5}, {5,6}, {6,7} };
		} else {
			// Espiral Burocratica
			posZonas = new int[][] {
				{ 16, 52 }, { 16, 24 }, { 44, 24 }, { 72, 24 },
				{ 72, 42 }, { 72, 58 }, { 104, 58 }, { 104, 30 }
			};
			enlaces = new int[][] { {0,1}, {1,2}, {2,3}, {3,4}, {4,5}, {5,6}, {6,7} };
		}

		g2.setColor(new Color(95, 110, 140));
		for (int[] e : enlaces) {
			g2.drawLine(mx + posZonas[e[0]][0] + 6, my + posZonas[e[0]][1] + 5,
					mx + posZonas[e[1]][0] + 6, my + posZonas[e[1]][1] + 5);
		}

		for (int z = 0; z < 8; z++) {
			int zx = mx + posZonas[z][0];
			int zy = my + posZonas[z][1];
			boolean activa = (z == mundo.zonaActual);
			g2.setColor(activa ? new Color(115, 245, 165) : (z == 7 ? new Color(225, 75, 75) : new Color(75, 85, 110)));
			g2.fillRoundRect(zx, zy, 12, 10, 4, 4);
			if (activa) {
				g2.setColor(Color.WHITE);
				g2.drawRoundRect(zx - 1, zy - 1, 14, 12, 4, 4);
			}
		}
	}

	private void dibujarBannerZona(Graphics2D g2) {
		if (bannerZonaFrames <= 0) return;
		float alpha = Math.min(1.0f, bannerZonaFrames / 20.0f);
		Composite orig = g2.getComposite();
		g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

		int bw = 380;
		int bh = 54;
		int bx = (ANCHO - bw) / 2;
		int by = 18;

		g2.setColor(new Color(14, 16, 26, 225));
		g2.fillRoundRect(bx, by, bw, bh, 14, 14);
		g2.setColor(new Color(235, 195, 80));
		g2.drawRoundRect(bx, by, bw, bh, 14, 14);

		g2.setFont(FONT_TINY);
		g2.setColor(new Color(235, 195, 80));
		g2.drawString(bannerZonaSubtitulo.toUpperCase(), bx + 18, by + 18);

		g2.setFont(FONT_SUBTITLE);
		g2.setColor(Color.WHITE);
		g2.drawString(bannerZonaTitulo, bx + 18, by + 39);

		g2.setComposite(orig);
	}

	private void dibujarHudProfesional(Graphics2D g2) {
		int y0 = MAPA_ALTO;
		GradientPaint gp = new GradientPaint(0, y0, new Color(22, 24, 34), 0, y0 + HUD_ALTO, new Color(13, 14, 21));
		g2.setPaint(gp);
		g2.fillRect(0, y0, ANCHO, HUD_ALTO);

		g2.setColor(new Color(210, 175, 75));
		g2.setStroke(STROKE_2);
		g2.drawLine(0, y0, ANCHO, y0);
		g2.setStroke(STROKE_1);

		g2.setColor(new Color(28, 31, 44));
		g2.fillRoundRect(12, y0 + 10, 290, 120, 12, 12);
		g2.setColor(new Color(85, 95, 125));
		g2.drawRoundRect(12, y0 + 10, 290, 120, 12, 12);

		g2.setColor(new Color(18, 20, 30));
		g2.fillRoundRect(22, y0 + 20, 56, 56, 10, 10);
		dibujarPaco(g2, 30, y0 + 28, 40, false);

		g2.setColor(Color.WHITE);
		g2.setFont(FONT_SUBTITLE);
		g2.drawString("PACO  ·  Nv." + paco.getNivel(), 88, y0 + 34);

		int bx = 88, by = y0 + 44, bw = 198, bh = 14;
		g2.setColor(new Color(18, 18, 24));
		g2.fillRoundRect(bx, by, bw, bh, 7, 7);
		double ratioHp = Math.max(0, Math.min(1.0, hpVisualPaco / Math.max(1, paco.getVida_total())));
		Color colHp = ratioHp > 0.5 ? new Color(65, 195, 105) : (ratioHp > 0.25 ? new Color(235, 185, 55) : new Color(220, 55, 55));
		g2.setColor(colHp);
		g2.fillRoundRect(bx, by, (int) (bw * ratioHp), bh, 7, 7);
		g2.setColor(Color.WHITE);
		g2.setFont(FONT_TINY);
		g2.drawString("PV " + paco.getVida() + " / " + paco.getVida_total(), bx + 8, by + 11);

		int yxp = y0 + 64;
		g2.setColor(new Color(18, 18, 24));
		g2.fillRoundRect(bx, yxp, bw, 10, 5, 5);
		double ratioXp = Math.max(0, Math.min(1.0, xpActual / (double) Math.max(1, paco.getNivel() * 100)));
		g2.setColor(new Color(85, 175, 245));
		g2.fillRoundRect(bx, yxp, (int) (bw * ratioXp), 10, 5, 5);

		g2.setFont(FONT_SMALL);
		g2.setColor(new Color(145, 215, 255));
		g2.drawString("CA " + paco.getArmor(), 24, y0 + 102);
		g2.setColor(new Color(250, 210, 75));
		g2.drawString("ORO " + misiones.oroJugador, 95, y0 + 102);
		g2.setColor(new Color(235, 125, 125));
		g2.drawString("JEFES " + mundo.contarJefesFinalesDerrotados() + "/3", 185, y0 + 102);

		g2.setFont(FONT_TINY);
		g2.setColor(new Color(175, 185, 210));
		g2.drawString(mundo.nombresZonas[mundo.mundoActual][mundo.zonaActual], 24, y0 + 120);

		int lx = 314;
		int lw = ANCHO - lx - 12;
		g2.setColor(new Color(24, 26, 38));
		g2.fillRoundRect(lx, y0 + 10, lw, 120, 12, 12);
		g2.setColor(new Color(75, 85, 115));
		g2.drawRoundRect(lx, y0 + 10, lw, 120, 12, 12);

		g2.setFont(FONT_TINY);
		g2.setColor(new Color(235, 195, 80));
		g2.drawString("CRONICA DE AVENTURA", lx + 12, y0 + 26);

		g2.setFont(FONT_BODY);
		for (int i = 0; i < logs.size(); i++) {
			boolean ultimo = (i == logs.size() - 1);
			g2.setColor(ultimo ? Color.WHITE : new Color(175, 182, 202));
			g2.drawString((ultimo ? "▸ " : "  ") + logs.get(i), lx + 12, y0 + 46 + i * 21);
		}

		g2.setFont(FONT_SMALL);
		g2.setColor(new Color(145, 230, 180));
		g2.drawString("[WASD] Mover  [E] Interactuar  [T] Tienda  [H] Inventario/Lore ("
				+ misiones.loreDescubierto.size() + "/" + GestorMisiones.CODICE_LORE.size() + ")  [ESC] Pausa  [F11] Pantalla Completa", 16, y0 + 152);
	}

	private void dibujarEscenarioCombate(Graphics2D g2) {
		Color cieloSup = mundo.mundoActual == 1 ? new Color(45, 115, 175)
				: (mundo.mundoActual == 2 ? new Color(22, 24, 38) : new Color(36, 58, 86));
		Color cieloInf = mundo.mundoActual == 1 ? new Color(235, 165, 95)
				: (mundo.mundoActual == 2 ? new Color(46, 48, 68) : new Color(82, 118, 96));
		g2.setPaint(new GradientPaint(0, 0, cieloSup, 0, 290, cieloInf));
		g2.fillRect(0, 0, ANCHO, 290);

		Color sueloCombate = mundo.mundoActual == 1 ? new Color(212, 184, 122)
				: (mundo.mundoActual == 2 ? new Color(56, 60, 76) : new Color(68, 108, 56));
		g2.setColor(sueloCombate);
		g2.fillRect(0, 270, ANCHO, MAPA_ALTO - 270);

		g2.setColor(new Color(0, 0, 0, 75));
		g2.fillOval(175, 260, 150, 34);
		g2.fillOval(ANCHO - 340, 240, 170, 38);

		int offsetPaco = lungeJugador * 4;
		dibujarPaco(g2, 218 + offsetPaco, 195, 76, true);

		Enemigo2D en = combate.enemigoActual;
		if (en != null) {
			int offsetEn = -lungeEnemigo * 4;
			int ex = ANCHO - 295 + offsetEn;
			int ey = 165;
			int tamEn = en.esJefeFinal() ? 94 : (en.esMiniboss() ? 84 : 74);

			if (en.fase2Activada || en.esJefeFinal()) {
				g2.setColor(new Color(235, 55, 65, 75));
				g2.fillOval(ex - 14, ey - 14, tamEn + 28, tamEn + 28);
			}

			g2.setColor(flashEnemigo > 0 ? Color.WHITE : en.colorPrincipal);
			g2.fillRoundRect(ex, ey, tamEn, tamEn, 18, 18);
			g2.setColor(en.colorPrincipal.darker());
			g2.setStroke(STROKE_2);
			g2.drawRoundRect(ex, ey, tamEn, tamEn, 18, 18);
			g2.setStroke(STROKE_1);

			if (en.esJefeFinal() || en.esMiniboss()) {
				g2.setColor(new Color(255, 215, 75));
				int[] cx = { ex + 16, ex + tamEn / 3, ex + tamEn / 2, ex + (tamEn * 2) / 3, ex + tamEn - 16 };
				int[] cy = { ey + 4, ey - 14, ey + 2, ey - 14, ey + 4 };
				g2.fillPolygon(cx, cy, 5);
			}

			g2.setColor(Color.WHITE);
			g2.fillOval(ex + tamEn / 4, ey + tamEn / 3, 12, 10);
			g2.fillOval(ex + (tamEn * 3) / 5, ey + tamEn / 3, 12, 10);
			g2.setColor(new Color(220, 30, 30));
			g2.fillOval(ex + tamEn / 4 + 3, ey + tamEn / 3 + 2, 6, 6);
			g2.fillOval(ex + (tamEn * 3) / 5 + 3, ey + tamEn / 3 + 2, 6, 6);

			// Efecto visual de tajo al golpear
			if (slashJugadorFrames > 0) {
				g2.setStroke(new BasicStroke(4.5f));
				g2.setColor(new Color(255, 235, 110, Math.min(255, slashJugadorFrames * 25)));
				g2.drawArc(ex - 16, ey - 10, tamEn + 30, tamEn + 20, 35, 130);
				g2.setStroke(STROKE_1);
			}
			if (slashEnemigoFrames > 0) {
				g2.setStroke(new BasicStroke(4.5f));
				g2.setColor(new Color(255, 75, 85, Math.min(255, slashEnemigoFrames * 25)));
				g2.drawArc(205, 185, 100, 95, 15, 130);
				g2.setStroke(STROKE_1);
			}

			g2.setColor(new Color(18, 20, 32, 232));
			g2.fillRoundRect(ANCHO - 395, 18, 370, 82, 12, 12);
			g2.setColor(new Color(225, 80, 75));
			g2.drawRoundRect(ANCHO - 395, 18, 370, 82, 12, 12);

			g2.setColor(Color.WHITE);
			g2.setFont(FONT_SUBTITLE);
			g2.drawString(en.nombre, ANCHO - 380, 40);

			int ebw = 250;
			g2.setColor(new Color(25, 25, 32));
			g2.fillRoundRect(ANCHO - 380, 50, ebw, 14, 7, 7);
			double ratioEn = Math.max(0, Math.min(1.0, hpVisualEnemigo / Math.max(1, en.vidaMax)));
			g2.setColor(new Color(225, 65, 65));
			g2.fillRoundRect(ANCHO - 380, 50, (int) (ebw * ratioEn), 14, 7, 7);
			g2.setColor(Color.WHITE);
			g2.setFont(FONT_TINY);
			g2.drawString("PV " + en.vida + " / " + en.vidaMax, ANCHO - 372, 61);

			g2.setFont(FONT_SMALL);
			g2.setColor(new Color(145, 215, 255));
			g2.drawString("CA " + en.ca, ANCHO - 115, 62);
			g2.setColor(new Color(245, 195, 85));
			g2.drawString("Estado: " + combate.estadoEnemigo.etiqueta + (en.fase2Activada ? " [FASE 2]" : ""), ANCHO - 380, 85);
		}

		dibujarParticulas(g2);
		g2.setFont(FONT_SUBTITLE);
		for (TextoFlotante tf : textosFlotantes) {
			g2.setColor(new Color(0, 0, 0, 200));
			g2.drawString(tf.texto, (int) tf.x + 1, (int) tf.y + 1);
			g2.setColor(tf.color);
			g2.drawString(tf.texto, (int) tf.x, (int) tf.y);
		}

		g2.setColor(new Color(16, 18, 28, 240));
		g2.fillRoundRect(18, 302, ANCHO - 36, MAPA_ALTO - 312, 14, 14);
		g2.setColor(new Color(220, 180, 75));
		g2.drawRoundRect(18, 302, ANCHO - 36, MAPA_ALTO - 312, 14, 14);

		g2.setFont(FONT_BODY);
		int startLog = Math.max(0, combate.logCombate.size() - 5);
		int row = 0;
		for (int i = startLog; i < combate.logCombate.size(); i++) {
			g2.setColor(i == combate.logCombate.size() - 1 ? Color.WHITE : new Color(185, 192, 215));
			g2.drawString("▸ " + combate.logCombate.get(i), 34, 326 + row * 22);
			row++;
		}

		List<Integer> pociones = obtenerIndicesPocionesMochila();
		String textoPocion = "Sin pociones";
		if (!pociones.isEmpty()) {
			int idx = Math.min(selPocionCombate, pociones.size() - 1);
			textoPocion = paco.getInventario().getItems().get(pociones.get(idx)).getNombre()
					+ (pociones.size() > 1 ? " [Q]" : "");
		}

		int bx = ANCHO - 365;
		dibujarBotonCombate(g2, bx, 314, 165, 32, "[1] Atacar", new Color(220, 85, 75));
		dibujarBotonCombate(g2, bx + 175, 314, 165, 32, "[2] " + ReglasDnD.nombreHabilidadClase(paco.getClase()), new Color(85, 165, 245));
		dibujarBotonCombate(g2, bx, 354, 165, 32, "[3] Guardia (+3 CA)", new Color(75, 185, 125));
		dibujarBotonCombate(g2, bx + 175, 354, 165, 32, "[5] Huir", new Color(165, 135, 95));
		dibujarBotonCombate(g2, bx, 394, 340, 32, "[4] Usar: " + textoPocion, new Color(185, 115, 235));
	}

	private void dibujarBotonCombate(Graphics2D g2, int x, int y, int w, int h, String texto, Color acento) {
		g2.setColor(new Color(28, 32, 48));
		g2.fillRoundRect(x, y, w, h, 8, 8);
		g2.setColor(acento);
		g2.drawRoundRect(x, y, w, h, 8, 8);
		g2.setColor(Color.WHITE);
		g2.setFont(FONT_SMALL);
		g2.drawString(texto, x + 10, y + 21);
	}

	// =========================================================================
	// COMERCIANTE VISUAL CON COMPRAR Y VENDER
	// =========================================================================

	private void dibujarTienda(Graphics2D g2) {
		int tx = 58;
		int ty = 24;
		int tw = ANCHO - 116;
		int th = MAPA_ALTO - 36;

		g2.setColor(new Color(14, 18, 26, 246));
		g2.fillRoundRect(tx, ty, tw, th, 16, 16);
		g2.setColor(new Color(235, 195, 70));
		g2.setStroke(STROKE_2);
		g2.drawRoundRect(tx, ty, tw, th, 16, 16);
		g2.setStroke(STROKE_1);

		g2.setColor(Color.WHITE);
		g2.setFont(FONT_TITLE);
		g2.drawString(tituloTiendaActiva, tx + 24, ty + 32);

		g2.setColor(new Color(38, 34, 22));
		g2.fillRoundRect(tx + tw - 165, ty + 14, 140, 26, 10, 10);
		g2.setColor(new Color(250, 210, 75));
		g2.drawRoundRect(tx + tw - 165, ty + 14, 140, 26, 10, 10);
		g2.setFont(FONT_SUBTITLE);
		g2.drawString("ORO: " + misiones.oroJugador, tx + tw - 148, ty + 32);

		tabsTiendaRects.clear();
		String[] nombresTabs = { "COMPRAR ARTICULOS", "VENDER DE MOCHILA (" + paco.getInventario().getItems().size() + ")" };
		for (int i = 0; i < 2; i++) {
			int bx = tx + 24 + i * 245;
			int by = ty + 48;
			int bw = 232;
			int bh = 28;
			tabsTiendaRects.add(new Rectangle(bx, by, bw, bh));

			boolean act = (tabTienda == i);
			g2.setColor(act ? new Color(46, 58, 52) : new Color(24, 28, 38));
			g2.fillRoundRect(bx, by, bw, bh, 8, 8);
			g2.setColor(act ? new Color(115, 245, 165) : new Color(85, 95, 120));
			g2.drawRoundRect(bx, by, bw, bh, 8, 8);
			g2.setFont(FONT_SMALL);
			g2.setColor(act ? new Color(115, 245, 165) : Color.LIGHT_GRAY);
			g2.drawString(nombresTabs[i], bx + 16, by + 18);
		}

		filasTiendaRects.clear();
		int listY = ty + 88;
		int rowH = 38;

		if (tabTienda == 0) {
			for (int i = 0; i < Math.min(8, tiendaActiva.size()); i++) {
				ObjetoTienda of = tiendaActiva.get(i);
				int ry = listY + i * rowH;
				Rectangle r = new Rectangle(tx + 24, ry, tw - 48, rowH - 4);
				filasTiendaRects.add(r);

				boolean sel = (i == selTienda);
				g2.setColor(sel ? new Color(38, 52, 48) : new Color(22, 26, 36));
				g2.fillRoundRect(r.x, r.y, r.width, r.height, 8, 8);
				g2.setColor(sel ? new Color(115, 245, 165) : new Color(65, 75, 98));
				g2.drawRoundRect(r.x, r.y, r.width, r.height, 8, 8);

				g2.setFont(FONT_BODY);
				g2.setColor(sel ? Color.WHITE : new Color(220, 225, 238));
				g2.drawString((sel ? "▸ " : "  ") + of.nombreMostrar, r.x + 12, r.y + 22);

				boolean puedePagar = misiones.oroJugador >= of.precioOro && of.stock > 0;
				g2.setFont(FONT_SMALL);
				g2.setColor(puedePagar ? new Color(250, 210, 75) : new Color(235, 85, 85));
				g2.drawString(of.precioOro + " oro  ·  Stock: " + of.stock, r.x + r.width - 155, r.y + 22);
			}
		} else {
			List<Item> mochila = paco.getInventario().getItems();
			if (mochila.isEmpty()) {
				g2.setFont(FONT_BODY);
				g2.setColor(Color.GRAY);
				g2.drawString("No llevas ningun objeto en la mochila.", tx + 34, listY + 30);
			} else {
				for (int i = 0; i < Math.min(8, mochila.size()); i++) {
					Item it = mochila.get(i);
					int ry = listY + i * rowH;
					Rectangle r = new Rectangle(tx + 24, ry, tw - 48, rowH - 4);
					filasTiendaRects.add(r);

					boolean sel = (i == selTienda);
					g2.setColor(sel ? new Color(54, 42, 34) : new Color(22, 26, 36));
					g2.fillRoundRect(r.x, r.y, r.width, r.height, 8, 8);
					g2.setColor(sel ? new Color(250, 195, 75) : new Color(65, 75, 98));
					g2.drawRoundRect(r.x, r.y, r.width, r.height, 8, 8);

					dibujarIconoItem(g2, it, r.x + 8, r.y + 2, 30);

					g2.setFont(FONT_BODY);
					g2.setColor(ReglasDnD.colorPorRareza(it.getRareza()));
					String sufijoEq = estaEquipado(it) ? "  [EQUIPADO]" : "";
					g2.drawString(it.getNombre() + sufijoEq, r.x + 44, r.y + 22);

					g2.setFont(FONT_SMALL);
					g2.setColor(new Color(185, 200, 225));
					g2.drawString(ReglasDnD.descripcionCortaItem(it), r.x + r.width - 210, r.y + 22);
				}
			}
		}

		g2.setColor(new Color(175, 185, 205));
		g2.setFont(FONT_SMALL);
		g2.drawString("[TAB / A-D] Cambiar Comprar/Vender   [Arriba/Abajo] Elegir   [ENTER / Clic] "
				+ (tabTienda == 0 ? "Comprar" : "Vender") + "   [ESC/T] Salir", tx + 24, ty + th - 14);
	}

	// =========================================================================
	// INVENTARIO VISUAL EN CUADRICULA + SILUETA DE EQUIPO + DIARIO Y LORE
	// =========================================================================

	private void dibujarFicha(Graphics2D g2) {
		int fx = 34;
		int fy = 18;
		int fw = ANCHO - 68;
		int fh = MAPA_ALTO - 26;

		g2.setColor(new Color(16, 18, 28, 248));
		g2.fillRoundRect(fx, fy, fw, fh, 16, 16);
		g2.setColor(new Color(220, 180, 75));
		g2.setStroke(STROKE_2);
		g2.drawRoundRect(fx, fy, fw, fh, 16, 16);
		g2.setStroke(STROKE_1);

		tabsFichaRects.clear();
		String[] tabs = {
			"[1] INVENTARIO VISUAL",
			"[2] DIARIO DE MISIONES",
			"[3] CODICE LORE (" + misiones.loreDescubierto.size() + "/" + GestorMisiones.CODICE_LORE.size() + ")"
		};
		for (int i = 0; i < 3; i++) {
			int tx = fx + 20 + i * 260;
			int ty = fy + 12;
			int tw = 248;
			int th = 26;
			tabsFichaRects.add(new Rectangle(tx, ty, tw, th));

			if (i == tabFicha) {
				g2.setColor(new Color(48, 44, 32));
				g2.fillRoundRect(tx, ty, tw, th, 8, 8);
				g2.setColor(new Color(245, 200, 75));
				g2.drawRoundRect(tx, ty, tw, th, 8, 8);
			} else {
				g2.setColor(Color.GRAY);
			}
			g2.setFont(FONT_SUBTITLE);
			g2.drawString(tabs[i], tx + 14, ty + 18);
		}

		if (tabFicha == 0) {
			dibujarInventarioVisual(g2, fx, fy + 46, fw, fh - 54);
		} else if (tabFicha == 1) {
			g2.setColor(Color.WHITE);
			g2.setFont(FONT_BODY);
			g2.drawString("• M1 Tupper de Manolo: estado " + misiones.misionTupperEstado + "/3", fx + 32, fy + 80);
			g2.drawString("• M1 Encargo Doña Angustias: estado " + misiones.misionVecinaEstado + "/3 (Enemigos: " + misiones.enemigosDerrotados + ", Minijefes: " + mundo.contarMinijefesDerrotados() + ")", fx + 32, fy + 112);
			g2.drawString("• M1 Capataz Minas: estado " + misiones.misionMinasEstado + "/2", fx + 32, fy + 144);
			g2.drawString("• M2 Capitan Hamaca (Doña Puri): estado " + misiones.misionBalnearioEstado + "/2", fx + 32, fy + 176);
			g2.drawString("• M2 Bingo Nocturno (Don Braulio): estado " + misiones.misionBingoEstado + "/2", fx + 32, fy + 208);
			g2.drawString("• M3 Inspector Hacienda (Don Anselmo): estado " + misiones.misionCatastroEstado + "/2", fx + 32, fy + 240);
			g2.setColor(new Color(245, 200, 75));
			g2.drawString("• Jefes Finales derrotados: " + mundo.contarJefesFinalesDerrotados() + "/3", fx + 32, fy + 282);
		} else {
			g2.setFont(FONT_BODY);
			List<String> ids = new ArrayList<>(GestorMisiones.CODICE_LORE.keySet());
			for (int i = 0; i < ids.size(); i++) {
				String id = ids.get(i);
				boolean desb = misiones.loreDescubierto.contains(id);
				String[] datos = GestorMisiones.CODICE_LORE.get(id);
				g2.setColor(i == selLore ? new Color(110, 230, 255) : (desb ? Color.WHITE : Color.GRAY));
				g2.drawString((i == selLore ? "▸ " : "  ") + (desb ? datos[0] : "??? (Bloqueado)"), fx + 26, fy + 74 + i * 19);
			}
			String idSel = ids.get(selLore);
			String[] datosSel = GestorMisiones.CODICE_LORE.get(idSel);
			g2.setColor(new Color(28, 30, 44));
			g2.fillRoundRect(fx + 330, fy + 56, fw - 355, fh - 80, 10, 10);
			g2.setColor(new Color(110, 210, 245));
			g2.drawRoundRect(fx + 330, fy + 56, fw - 355, fh - 80, 10, 10);

			g2.setColor(Color.WHITE);
			String texto = misiones.loreDescubierto.contains(idSel)
					? datosSel[1]
					: "Explora los 3 mundos y lee carteles o habla con NPCs para desbloquear esta entrada.";
			dibujarTextoMultilinea(g2, texto, fx + 345, fy + 84, fw - 385, 20);
		}
	}

	private void dibujarInventarioVisual(Graphics2D g2, int x, int y, int w, int h) {
		int pwIzq = 235;
		g2.setColor(new Color(24, 27, 40));
		g2.fillRoundRect(x + 16, y, pwIzq, h - 18, 12, 12);
		g2.setColor(new Color(75, 85, 115));
		g2.drawRoundRect(x + 16, y, pwIzq, h - 18, 12, 12);

		g2.setFont(FONT_TINY);
		g2.setColor(new Color(245, 205, 85));
		g2.drawString("EQUIPO ACTIVO DE PACO", x + 28, y + 18);

		int cxPaco = x + 16 + pwIzq / 2;
		g2.setColor(new Color(16, 18, 28));
		g2.fillRoundRect(cxPaco - 32, y + 66, 64, 64, 12, 12);
		dibujarPaco(g2, cxPaco - 24, y + 74, 48, false);

		dibujarSlotEquipoVisual(g2, paco.getArmadura_equipada(), "ARMADURA", cxPaco - 24, y + 24);
		dibujarSlotEquipoVisual(g2, paco.getArma_equipada(), "ARMA", x + 28, y + 76);
		dibujarSlotEquipoVisual(g2, paco.getEscudo_equipado(), "ESCUDO", x + pwIzq - 36, y + 76);

		String[] nombresStat = { "FUE", "DES", "CON", "INT", "SAB", "CAR" };
		int[] valsStat = {
			paco.getEst().getFuerza(), paco.getEst().getDestreza(), paco.getEst().getConstitucion(),
			paco.getEst().getInteligencia(), paco.getEst().getSabiduria(), paco.getEst().getCarisma()
		};
		for (int i = 0; i < 6; i++) {
			int col = i % 3;
			int row = i / 3;
			int sx = x + 26 + col * 72;
			int sy = y + 150 + row * 56;
			g2.setColor(new Color(18, 20, 32));
			g2.fillRoundRect(sx, sy, 66, 48, 8, 8);
			g2.setColor(new Color(65, 75, 102));
			g2.drawRoundRect(sx, sy, 66, 48, 8, 8);

			g2.setFont(FONT_TINY);
			g2.setColor(new Color(155, 205, 250));
			g2.drawString(nombresStat[i], sx + 22, sy + 14);

			g2.setFont(FONT_SUBTITLE);
			g2.setColor(Color.WHITE);
			g2.drawString(String.valueOf(valsStat[i]), sx + 24, sy + 30);

			int mod = (valsStat[i] - 10) / 2;
			g2.setFont(FONT_TINY);
			g2.setColor(mod >= 0 ? new Color(115, 245, 165) : new Color(235, 95, 95));
			g2.drawString((mod >= 0 ? "+" : "") + mod, sx + 25, sy + 43);
		}

		g2.setFont(FONT_SMALL);
		g2.setColor(new Color(250, 210, 75));
		g2.drawString("CA: " + paco.getArmor() + "   ·   Oro: " + misiones.oroJugador, x + 46, y + h - 32);

		int gx0 = x + 264;
		int gy0 = y;
		int colsGrid = 4;
		int rowsGrid = 4;
		int slotSize = 72;
		int gap = 8;

		slotsMochilaRects.clear();
		List<Item> items = paco.getInventario().getItems();
		if (!items.isEmpty()) {
			selMochila = Math.max(0, Math.min(selMochila, items.size() - 1));
		}

		for (int i = 0; i < colsGrid * rowsGrid; i++) {
			int c = i % colsGrid;
			int r = i / colsGrid;
			int sx = gx0 + c * (slotSize + gap);
			int sy = gy0 + r * (slotSize + gap);
			Rectangle rect = new Rectangle(sx, sy, slotSize, slotSize);

			boolean tieneItem = (i < items.size());
			if (tieneItem) slotsMochilaRects.add(rect);
			boolean sel = (tieneItem && i == selMochila);

			g2.setColor(tieneItem ? new Color(26, 30, 44) : new Color(18, 20, 30));
			g2.fillRoundRect(sx, sy, slotSize, slotSize, 10, 10);

			if (tieneItem) {
				Item it = items.get(i);
				Color colR = ReglasDnD.colorPorRareza(it.getRareza());
				g2.setColor(sel ? new Color(115, 245, 165) : colR);
				g2.setStroke(sel ? STROKE_2 : STROKE_1);
				g2.drawRoundRect(sx, sy, slotSize, slotSize, 10, 10);
				g2.setStroke(STROKE_1);

				dibujarIconoItem(g2, it, sx + 16, sy + 8, 40);

				if (estaEquipado(it)) {
					g2.setColor(new Color(245, 200, 75));
					g2.fillRoundRect(sx + slotSize - 24, sy + 4, 20, 13, 5, 5);
					g2.setColor(Color.BLACK);
					g2.setFont(FONT_TINY);
					g2.drawString("EQ", sx + slotSize - 21, sy + 14);
				}

				String nombreCorto = it.getNombre();
				if (nombreCorto.length() > 11) nombreCorto = nombreCorto.substring(0, 10) + ".";
				g2.setFont(FONT_TINY);
				g2.setColor(Color.WHITE);
				g2.drawString(nombreCorto, sx + 6, sy + slotSize - 7);
			} else {
				g2.setColor(new Color(45, 50, 68));
				g2.drawRoundRect(sx, sy, slotSize, slotSize, 10, 10);
			}
		}

		int ix = gx0 + colsGrid * (slotSize + gap) + 6;
		int iw = x + w - ix - 16;
		g2.setColor(new Color(24, 27, 40));
		g2.fillRoundRect(ix, y, iw, h - 18, 12, 12);
		g2.setColor(new Color(75, 85, 115));
		g2.drawRoundRect(ix, y, iw, h - 18, 12, 12);

		if (!items.isEmpty() && selMochila < items.size()) {
			Item selIt = items.get(selMochila);
			Color colR = ReglasDnD.colorPorRareza(selIt.getRareza());

			g2.setColor(new Color(16, 18, 28));
			g2.fillRoundRect(ix + iw / 2 - 34, y + 16, 68, 68, 14, 14);
			g2.setColor(colR);
			g2.drawRoundRect(ix + iw / 2 - 34, y + 16, 68, 68, 14, 14);
			dibujarIconoItem(g2, selIt, ix + iw / 2 - 26, y + 24, 52);

			g2.setFont(FONT_SUBTITLE);
			g2.setColor(colR);
			dibujarTextoMultilinea(g2, selIt.getNombre(), ix + 14, y + 105, iw - 28, 17);

			g2.setFont(FONT_TINY);
			g2.setColor(new Color(175, 190, 215));
			g2.drawString(selIt.getTipo().name() + "  ·  " + selIt.getRareza().name(), ix + 14, y + 145);

			g2.setFont(FONT_BODY);
			g2.setColor(Color.WHITE);
			dibujarTextoMultilinea(g2, ReglasDnD.descripcionCortaItem(selIt), ix + 14, y + 170, iw - 28, 18);

			botonEquiparRect = new Rectangle(ix + 14, y + h - 98, iw - 28, 32);
			g2.setColor(new Color(38, 68, 56));
			g2.fillRoundRect(botonEquiparRect.x, botonEquiparRect.y, botonEquiparRect.width, botonEquiparRect.height, 8, 8);
			g2.setColor(new Color(115, 245, 165));
			g2.drawRoundRect(botonEquiparRect.x, botonEquiparRect.y, botonEquiparRect.width, botonEquiparRect.height, 8, 8);
			g2.setFont(FONT_SMALL);
			g2.drawString("[ENTER] Equipar / Usar", botonEquiparRect.x + 14, botonEquiparRect.y + 20);

			botonVenderFichaRect = new Rectangle(ix + 14, y + h - 58, iw - 28, 30);
			g2.setColor(new Color(62, 42, 34));
			g2.fillRoundRect(botonVenderFichaRect.x, botonVenderFichaRect.y, botonVenderFichaRect.width, botonVenderFichaRect.height, 8, 8);
			g2.setColor(new Color(245, 190, 75));
			g2.drawRoundRect(botonVenderFichaRect.x, botonVenderFichaRect.y, botonVenderFichaRect.width, botonVenderFichaRect.height, 8, 8);
			g2.drawString("[V] Vender Objeto", botonVenderFichaRect.x + 14, botonVenderFichaRect.y + 19);
		} else {
			g2.setFont(FONT_BODY);
			g2.setColor(Color.GRAY);
			g2.drawString("Mochila vacia", ix + 24, y + 40);
		}

		g2.setFont(FONT_TINY);
		g2.setColor(new Color(175, 185, 205));
		g2.drawString("[WASD / Clic] Seleccionar   [ENTER / Doble Clic] Equipar/Usar   [TAB] Pestaña   [ESC] Cerrar", x + 18, y + h - 4);
	}

	private void dibujarSlotEquipoVisual(Graphics2D g2, Item it, String etiqueta, int x, int y) {
		int s = 44;
		g2.setColor(new Color(16, 18, 28));
		g2.fillRoundRect(x, y, s, s, 9, 9);
		Color borde = (it != null) ? ReglasDnD.colorPorRareza(it.getRareza()) : new Color(65, 72, 95);
		g2.setColor(borde);
		g2.drawRoundRect(x, y, s, s, 9, 9);

		if (it != null) {
			dibujarIconoItem(g2, it, x + 5, y + 5, 34);
		} else {
			g2.setFont(FONT_TINY);
			g2.setColor(Color.GRAY);
			g2.drawString(etiqueta.substring(0, 3), x + 12, y + 26);
		}
	}

	private void dibujarPortal(Graphics2D g2) {
		g2.setColor(new Color(16, 14, 30, 244));
		g2.fillRoundRect(115, 70, ANCHO - 230, 295, 16, 16);
		g2.setColor(new Color(155, 85, 255));
		g2.setStroke(STROKE_2);
		g2.drawRoundRect(115, 70, ANCHO - 230, 295, 16, 16);
		g2.setStroke(STROKE_1);

		g2.setColor(Color.WHITE);
		g2.setFont(FONT_TITLE);
		g2.drawString("PORTAL DIMENSIONAL DEL MULTIVERSO", 160, 112);

		g2.setFont(FONT_SUBTITLE);
		for (int i = 0; i < GestorMundo.TOTAL_MUNDOS; i++) {
			int py = 160 + i * 48;
			if (i == selPortal) {
				g2.setColor(new Color(45, 35, 75));
				g2.fillRoundRect(145, py - 20, ANCHO - 290, 32, 8, 8);
				g2.setColor(new Color(125, 245, 175));
			} else {
				g2.setColor(Color.WHITE);
			}
			g2.drawString((i == selPortal ? "▸ [" : "  [") + (i + 1) + "] " + mundo.nombresMundos[i], 155, py);
		}
		g2.setColor(Color.LIGHT_GRAY);
		g2.setFont(FONT_SMALL);
		g2.drawString("[1/2/3] o [Arriba/Abajo + ENTER] Viajar   [ESC] Cancelar", 160, 332);
	}

	private void dibujarDado3D(Graphics2D g2) {
		int valorMostrado = (dadoVisual.framesGiro > 0) ? ReglasDnD.tirarD20() : dadoVisual.d20;
		int bx = ANCHO - 310;
		int by = 96;
		int bw = 296;
		int bh = 66;

		Color acento = dadoVisual.critico ? new Color(255, 215, 65)
				: (dadoVisual.pifia ? new Color(235, 65, 65) : new Color(95, 210, 255));

		g2.setColor(new Color(18, 20, 34, 242));
		g2.fillRoundRect(bx, by, bw, bh, 12, 12);
		g2.setColor(acento);
		g2.setStroke(STROKE_2);
		g2.drawRoundRect(bx, by, bw, bh, 12, 12);
		g2.setStroke(STROKE_1);

		int cx = bx + 32;
		int cy = by + 33;
		int r = 22;
		Polygon hex = new Polygon();
		for (int i = 0; i < 6; i++) {
			double a = Math.toRadians(60 * i - 30);
			hex.addPoint((int) (cx + Math.cos(a) * r), (int) (cy + Math.sin(a) * r));
		}

		g2.setColor(new Color(30, 34, 54));
		g2.fillPolygon(hex);

		// Facetas internas estilo d20
		Polygon triInterno = new Polygon();
		for (int i = 0; i < 3; i++) {
			double a = Math.toRadians(120 * i - 90);
			triInterno.addPoint((int) (cx + Math.cos(a) * (r - 5)), (int) (cy + Math.sin(a) * (r - 5)));
		}
		g2.setColor(new Color(acento.getRed(), acento.getGreen(), acento.getBlue(), 55));
		g2.drawPolygon(triInterno);

		g2.setColor(acento);
		g2.setStroke(STROKE_2);
		g2.drawPolygon(hex);
		g2.setStroke(STROKE_1);

		String numTxt = String.valueOf(valorMostrado);
		g2.setFont(FONT_SUBTITLE);
		FontMetrics fmNum = g2.getFontMetrics();
		g2.setColor((dadoVisual.framesGiro == 0 && (dadoVisual.critico || dadoVisual.pifia)) ? acento : Color.WHITE);
		g2.drawString(numTxt, cx - fmNum.stringWidth(numTxt) / 2, cy + fmNum.getAscent() / 2 - 2);

		g2.setFont(FONT_SMALL);
		g2.setColor(acento);
		g2.drawString(dadoVisual.titulo != null ? dadoVisual.titulo : "TIRADA D20", bx + 64, by + 26);

		g2.setFont(FONT_TINY);
		g2.setColor(Color.WHITE);
		g2.drawString(dadoVisual.detalle != null ? dadoVisual.detalle : "", bx + 64, by + 46);
	}

	private void dibujarFin(Graphics2D g2, String titulo, String subtitulo, Color acento) {
		g2.setColor(new Color(8, 10, 16, 218));
		g2.fillRect(0, 0, ANCHO, ALTO_TOTAL);

		int pw = 660;
		int ph = 220;
		int px = (ANCHO - pw) / 2;
		int py = (ALTO_TOTAL - ph) / 2;

		g2.setColor(new Color(18, 20, 32, 248));
		g2.fillRoundRect(px, py, pw, ph, 18, 18);
		g2.setColor(acento);
		g2.setStroke(STROKE_2);
		g2.drawRoundRect(px, py, pw, ph, 18, 18);
		g2.setStroke(STROKE_1);

		g2.setFont(FONT_BANNER);
		FontMetrics fmTit = g2.getFontMetrics();
		g2.setColor(acento);
		g2.drawString(titulo, px + (pw - fmTit.stringWidth(titulo)) / 2, py + 56);

		String resumen = "Paco Nv." + paco.getNivel()
				+ "  ·  Enemigos derrotados: " + misiones.enemigosDerrotados
				+ "  ·  Jefes: " + mundo.contarJefesFinalesDerrotados() + "/3"
				+ "  ·  Tiempo: " + formatearTiempo(segundosJugados);
		g2.setFont(FONT_SUBTITLE);
		FontMetrics fmRes = g2.getFontMetrics();
		g2.setColor(new Color(195, 210, 235));
		g2.drawString(resumen, px + (pw - fmRes.stringWidth(resumen)) / 2, py + 106);

		g2.setFont(FONT_BODY);
		FontMetrics fmSub = g2.getFontMetrics();
		g2.setColor(Color.WHITE);
		g2.drawString(subtitulo, px + (pw - fmSub.stringWidth(subtitulo)) / 2, py + 162);
	}

	private void dibujarTextoMultilinea(Graphics2D g2, String texto, int x, int y, int maxAncho, int altoLinea) {
		if (texto == null || texto.isEmpty()) return;
		FontMetrics fm = g2.getFontMetrics();
		String[] parrafos = texto.split("\n");
		int curY = y;

		for (String parrafo : parrafos) {
			String[] palabras = parrafo.split(" ");
			StringBuilder linea = new StringBuilder();
			for (String palabra : palabras) {
				String prueba = linea.length() == 0 ? palabra : linea + " " + palabra;
				if (fm.stringWidth(prueba) <= maxAncho) {
					linea = new StringBuilder(prueba);
				} else {
					g2.drawString(linea.toString(), x, curY);
					curY += altoLinea;
					linea = new StringBuilder(palabra);
				}
			}
			if (linea.length() > 0) {
				g2.drawString(linea.toString(), x, curY);
				curY += altoLinea;
			}
		}
	}

	public static void main(String[] args) {
		SwingUtilities.invokeLater(() -> {
			JFrame frame = new JFrame("Las Aventuras de Paco - El Multiverso Castizo");
			PanelJuego panel = new PanelJuego();
			frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
			frame.add(panel);
			frame.pack();
			frame.setLocationRelativeTo(null);
			frame.setVisible(true);
			panel.iniciarJuego();
		});
	}
}