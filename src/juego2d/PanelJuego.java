package juego2d;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import javax.swing.JPanel;
import javax.swing.Timer;

import juego2d.ReglasDnD.Cofre2D;
import juego2d.ReglasDnD.ComportamientoIA;
import juego2d.ReglasDnD.Enemigo2D;
import juego2d.ReglasDnD.EventoMapa2D;
import juego2d.ReglasDnD.Npc2D;
import juego2d.ReglasDnD.TextoFlotante;
import juego2d.ReglasDnD.TiradaVisual;
import paco.Estadisticas;
import paco.Item;
import paco.Personaje;
import paco.Rareza;
import paco.TipoArmadura;
import paco.TipoClase;
import paco.TipoItem;

public class PanelJuego extends JPanel implements ActionListener, KeyListener {

	private static final long serialVersionUID = 1L;

	// Dimensiones de ventana (comoda en portatiles 1366x768 y monitores 1080p)
	public static final int TILE = 48;
	public static final int COLS = 20;
	public static final int FILAS = 11;
	public static final int HUD_ALTO = 92;
	public static final int LOG_ALTO = 86;
	public static final int ANCHO = COLS * TILE; // 960
	public static final int MAPA_ALTO = FILAS * TILE; // 528
	public static final int ALTO = HUD_ALTO + MAPA_ALTO + LOG_ALTO; // 706

	// Tipos de casilla
	private static final int SUELO = 0;
	private static final int ARBOL = 1; // Arbol en exterior / Barril en bodega
	private static final int ROCA = 2;  // Roca en exterior / Muro de piedra en bodega
	private static final int CAMINO = 3;
	private static final int AGUA = 4;  // Arroyo en exterior / Charco de vino en bodega
	private static final int HOGUERA = 5;
	private static final int MONOLITO = 6; // Monolito en bosque / Tablon en pueblo

	public enum EstadoJuego {
		MENU,
		CREAR_PERSONAJE,
		INTRO,
		JUGANDO,
		COMBATE,
		INVENTARIO,
		FICHA_AYUDA,
		VICTORIA,
		GAME_OVER
	}

	private EstadoJuego estado = EstadoJuego.MENU;
	private EstadoJuego estadoPrevioModal = EstadoJuego.JUGANDO;

	private Timer timer;
	private int tickAnimacion = 0;
	private int shakeFrames = 0;

	// Jugador (instancia real del paquete paco)
	private Personaje paco;
	private double jugadorX = 4 * TILE + 8;
	private double jugadorY = 5 * TILE + 8;
	private final int jugadorTam = 32;
	private double velocidadJugador = 3.2;
	private int xpActual = 0;
	private int xpSiguienteNivel = 60;
	private int enemigosDerrotados = 0;
	private int bonoDefensaCombate = 0;

	// Progreso de misiones y eventos del mundo
	private boolean monolitoResuelto = false;
	private boolean ermitanoBendecido = false;
	private int misionTupperEstado = 0; // 0=no aceptada, 1=activa, 2=tupper conseguido, 3=entregada
	private int misionVecinaEstado = 0; // 0=no aceptada, 1=activa, 2=completada

	// Controles de movimiento continuo
	private boolean movArriba, movAbajo, movIzquierda, movDerecha;

	// Mundo: 4 zonas interconectadas
	private int zonaActual = 0;
	private int[][][] mapas;
	private final String[] nombresZonas = {
		"Zona 1: Plaza del Bar «El Dado Cojo» (Pueblo)",
		"Zona 2: Bosque del Pinar de Paco",
		"Zona 3: Bodega Subterranea de los Morosos",
		"Zona 4: Claro de la Tortilla Maldita (Jefe)"
	};

	private List<Cofre2D> cofres = new ArrayList<>();
	private List<Enemigo2D> enemigos = new ArrayList<>();
	private List<Npc2D> npcs = new ArrayList<>();
	private List<EventoMapa2D> eventosMapa = new ArrayList<>();
	private List<TextoFlotante> textosFlotantes = new ArrayList<>();

	// Pantalla de Introduccion / Lore
	private int paginaIntro = 0;
	private final String[][] paginasIntro = {
		{
			"CAPITULO I: LA REUNION DE VECINOS DEL MAL",
			"Todo empezo un domingo tranquilo en el Barrio del Torreznillo.",
			"Mientras Paco se disponia a hincarle el diente a una tortilla de patata",
			"con cebolla recien hecha, sonaron tres golpes secos en la puerta...",
			"Era Don Dragon de la Comunidad: ¡habia aprobado una derrama de 800 monedas",
			"de oro para pintar el buzon de dorado y confiscado la tortilla comunal!"
		},
		{
			"CAPITULO II: EL DADO DE 20 DE LA ABUELA",
			"Indignado pero con el estomago rugiendo, Paco abrio el cajon de los trastos",
			"y rescato el legendario d20 de baquelita de su abuela y su equipo de aventurero.",
			"«Nadie me quita a mi la tortilla sin una tirada de iniciativa», juro Paco",
			"ajustandose el bigote antes de bajar a la Plaza del Bar «El Dado Cojo»."
		},
		{
			"CAPITULO III: TU MISION EN ESTA AVENTURA",
			"• Habla con los vecinos de la Plaza (E) para aceptar encargos y conseguir equipo.",
			"• Explora el Bosque del Pinar (Este) y la Bodega Subterranea (Sur).",
			"• Supera tiradas de d20 en trampas, puertas, monolitos y combates por turnos.",
			"• Encuentra un arma legendaria meme y derrota a Don Dragon de la Comunidad!"
		}
	};

	// Menu principal
	private int opcionMenu = 0;
	private final String[] opcionesMenu = {
		"Nueva Aventura (Crear a Paco)",
		"Partida Rapida (Paco el Guerrero)",
		"Salir del Juego"
	};

	// Creador de personaje
	private int cursorCreador = 0;
	private int indiceClase = 4; // GUERRERO
	private int indiceArmadura = 2; // ARMMEDIANA
	private int[] statsCreador = { 12, 12, 12, 10, 10, 10 };
	private int puntosLibres = 15;

	// Combate por turnos
	private Enemigo2D enemigoActual;
	private int opcionCombate = 0;
	private int cooldownTecnica = 0;
	private int turnoCombate = 1;
	private boolean turnoJugador = true;
	private int esperaTurnoEnemigo = 0;
	private String mensajeCombatePrincipal = "";
	private String mensajeCombateSecundario = "";

	// Inventario
	private int cursorInventario = 0;
	private String mensajeInventario = "ENTER: Equipar/Usar | X: Tirar | ESC/I: Volver";

	// Visualizacion de tiradas d20 y registro de eventos
	private TiradaVisual tiradaVisual = new TiradaVisual();
	private List<String> logEventos = new ArrayList<>();

	public PanelJuego() {
		setPreferredSize(new Dimension(ANCHO, ALTO));
		setBackground(new Color(22, 24, 30));
		setFocusable(true);
		addKeyListener(this);

		construirMapas();
		agregarLog("¡Bienvenido a Las Aventuras de Paco! Elige una opcion en el menu.");
		timer = new Timer(16, this); // ~60 FPS
	}

	public void iniciarJuego() {
		requestFocusInWindow();
		timer.start();
	}

	private void construirMapas() {
		mapas = new int[4][FILAS][COLS];

		// ZONA 0: Plaza del Bar "El Dado Cojo" (Este -> Zona 1 en filas 4-6; Sur -> Zona 2 en cols 8-10)
		mapas[0] = new int[][] {
			{ 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2 },
			{ 2, 0, 0, 0, 0, 0, 0, 0, 0, 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 2 },
			{ 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 4, 4, 0, 0, 1 },
			{ 1, 0, 0, 0, 0, 0, 5, 0, 0, 0, 0, 0, 6, 0, 0, 4, 4, 0, 0, 1 },
			{ 1, 0, 0, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3 },
			{ 1, 0, 0, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3 },
			{ 1, 0, 0, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3 },
			{ 1, 0, 0, 0, 0, 0, 0, 0, 3, 3, 3, 0, 0, 0, 0, 0, 1, 0, 0, 1 },
			{ 2, 0, 1, 0, 0, 0, 0, 0, 3, 3, 3, 0, 0, 0, 0, 0, 1, 0, 0, 2 },
			{ 2, 0, 0, 0, 0, 0, 0, 0, 3, 3, 3, 0, 0, 0, 0, 0, 0, 0, 0, 2 },
			{ 2, 2, 1, 1, 1, 2, 2, 2, 3, 3, 3, 2, 2, 2, 1, 1, 1, 2, 2, 2 }
		};

		// ZONA 1: Bosque del Pinar de Paco (Oeste -> Zona 0 en filas 4-6; Este -> Zona 3 en filas 4-6)
		mapas[1] = new int[][] {
			{ 2, 2, 1, 1, 1, 1, 1, 2, 2, 2, 1, 1, 1, 1, 2, 2, 1, 1, 2, 2 },
			{ 2, 0, 0, 0, 1, 0, 0, 0, 0, 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 2 },
			{ 1, 0, 0, 0, 0, 0, 0, 6, 0, 0, 0, 0, 1, 0, 0, 0, 0, 0, 0, 1 },
			{ 1, 0, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 0, 0, 4, 4, 0, 0, 1 },
			{ 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3 },
			{ 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3 },
			{ 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3 },
			{ 1, 0, 0, 0, 3, 0, 1, 0, 0, 2, 0, 0, 0, 0, 0, 1, 0, 0, 0, 1 },
			{ 2, 0, 4, 4, 3, 0, 1, 0, 0, 0, 0, 0, 2, 0, 0, 0, 0, 0, 0, 2 },
			{ 2, 0, 4, 4, 0, 0, 0, 0, 0, 0, 0, 0, 2, 0, 0, 0, 1, 0, 0, 2 },
			{ 2, 2, 1, 1, 1, 2, 2, 1, 1, 1, 1, 2, 2, 2, 1, 1, 1, 2, 2, 2 }
		};

		// ZONA 2: Bodega Subterranea de los Morosos (Norte -> Zona 0 en cols 8-10; puerta en (14,5))
		mapas[2] = new int[][] {
			{ 2, 2, 2, 2, 2, 2, 2, 2, 3, 3, 3, 2, 2, 2, 2, 2, 2, 2, 2, 2 },
			{ 2, 0, 0, 0, 0, 0, 0, 0, 3, 3, 3, 0, 0, 0, 2, 0, 0, 0, 0, 2 },
			{ 2, 0, 1, 1, 0, 0, 0, 0, 3, 3, 3, 0, 0, 0, 2, 0, 0, 0, 0, 2 },
			{ 2, 0, 0, 0, 0, 5, 0, 0, 3, 3, 3, 0, 0, 0, 2, 0, 0, 0, 0, 2 },
			{ 2, 0, 0, 0, 0, 0, 0, 0, 3, 3, 3, 3, 3, 3, 2, 0, 0, 0, 0, 2 },
			{ 2, 0, 4, 4, 0, 0, 0, 0, 3, 3, 3, 3, 3, 3, 2, 3, 3, 3, 0, 2 },
			{ 2, 0, 4, 4, 0, 0, 0, 0, 3, 3, 3, 3, 3, 3, 2, 0, 0, 0, 0, 2 },
			{ 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 2, 0, 0, 0, 0, 2 },
			{ 2, 0, 0, 0, 0, 0, 1, 0, 0, 0, 0, 0, 0, 0, 2, 0, 0, 0, 0, 2 },
			{ 2, 0, 0, 0, 0, 0, 1, 0, 0, 0, 0, 0, 0, 0, 2, 0, 0, 0, 0, 2 },
			{ 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2 }
		};

		// ZONA 3: Claro de la Tortilla Maldita (Oeste -> Zona 1 en filas 4-6; Jefe en (16,5))
		mapas[3] = new int[][] {
			{ 2, 2, 2, 1, 1, 2, 2, 2, 1, 1, 1, 2, 2, 2, 2, 2, 1, 1, 2, 2 },
			{ 2, 0, 0, 0, 0, 0, 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 2 },
			{ 1, 0, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 2, 0, 0, 0, 2, 0, 2 },
			{ 1, 0, 1, 0, 0, 5, 0, 0, 4, 4, 0, 0, 0, 0, 0, 0, 0, 0, 0, 2 },
			{ 3, 3, 3, 3, 3, 3, 3, 0, 0, 0, 0, 0, 3, 3, 3, 3, 0, 0, 0, 2 },
			{ 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 0, 0, 2 },
			{ 3, 3, 3, 3, 3, 3, 3, 0, 0, 0, 0, 0, 3, 3, 3, 3, 0, 0, 0, 2 },
			{ 1, 0, 0, 2, 0, 0, 1, 0, 0, 0, 2, 0, 0, 0, 2, 0, 0, 1, 0, 2 },
			{ 1, 0, 0, 2, 0, 0, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 0, 2 },
			{ 2, 0, 0, 0, 0, 0, 0, 0, 0, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 2 },
			{ 2, 2, 2, 1, 1, 1, 2, 2, 2, 1, 1, 2, 2, 2, 2, 2, 1, 1, 2, 2 }
		};
	}

	private void poblarMundo() {
		construirMapas(); // Restaura puertas cerradas si se reinicia partida
		cofres.clear();
		enemigos.clear();
		npcs.clear();
		eventosMapa.clear();
		textosFlotantes.clear();

		zonaActual = 0;
		jugadorX = 4 * TILE + 8;
		jugadorY = 5 * TILE + 8;
		xpActual = 0;
		xpSiguienteNivel = 60;
		enemigosDerrotados = 0;
		bonoDefensaCombate = 0;
		monolitoResuelto = false;
		ermitanoBendecido = false;
		misionTupperEstado = 0;
		misionVecinaEstado = 0;
		limpiarTeclasMovimiento();

		// --- NPCs ---
		npcs.add(new Npc2D("manolo", 0, 5, 3, "Tabernero Manolo", "Encargo: El Tupper Perdido",
				new Color(210, 145, 55), true));
		npcs.add(new Npc2D("angustias", 0, 13, 7, "Doña Angustias", "Encargo: Limpiar el Barrio",
				new Color(145, 85, 175), false));
		npcs.add(new Npc2D("fray", 1, 14, 2, "Fray Choricero", "Ermitaño del Pinar",
				new Color(120, 85, 55), true));

		// --- TRAMPAS Y PUERTAS CON TIRADAS DE HABILIDAD ---
		eventosMapa.add(new EventoMapa2D("trampa_pinar", "TRAMPA", 1, 10, 5,
				"Cepo Camuflado entre Piñas", "DES", 11));
		eventosMapa.add(new EventoMapa2D("trampa_bodega", "TRAMPA", 2, 9, 6,
				"Charco de Aceite de Oliva Virgen", "DES", 11));
		eventosMapa.add(new EventoMapa2D("puerta_bodega", "PUERTA", 2, 14, 5,
				"Puerta Reforzada de la Despensa", "DES", 12));

		// --- COFRES ---
		cofres.add(new Cofre2D(0, 2, 2, "Baul del Vecino", Rareza.COMUN,
				Item.crearArmadura("Escudo de madera"), false, false));
		cofres.add(new Cofre2D(1, 10, 8, "Fiambrera Olvidada", Rareza.RARO,
				Item.crearLibro("Libro de boost de fuerza"), false, false));
		cofres.add(new Cofre2D(1, 17, 1, "Cofre de la Siesta", Rareza.RARO,
				null, false, false));
		cofres.add(new Cofre2D(2, 2, 8, "Barrica del Moroso", Rareza.EPICO,
				null, false, false));
		cofres.add(new Cofre2D(2, 17, 5, "Cofre del Tupper Sagrado", Rareza.EPICO,
				Item.crearLibro("Tomo de combate (Fuerza y Constitucion)"), false, true));
		cofres.add(new Cofre2D(3, 18, 1, "Cofre Legendario de la Abuela", Rareza.LEGENDARIO,
				null, true, false));
		cofres.add(new Cofre2D(3, 17, 9, "Botiquin de Fiesta Mayor", Rareza.EPICO,
				Item.crearPocion("Pocion de curacion (30p)"), false, false));

		// --- ENEMIGOS (con comportamientos variados) ---
		// Zona 1: Bosque
		enemigos.add(new Enemigo2D(
				1, 8, 3,
				"Goblin Cobrador del Frac",
				"¡Paco, debes tres cuotas del gremio de aventureros!",
				16, 12, 3, 6, 1, 2, 30, Rareza.COMUN, false,
				new Color(95, 175, 75), "GOBLIN", ComportamientoIA.PATRULLA_H,
				"Factura con Recargo", "SAB", 11));

		enemigos.add(new Enemigo2D(
				1, 13, 7,
				"Jabali con Boina de Soria",
				"¡Oink! ¡Nadie pisa mis setas sin tirada de iniciativa!",
				22, 13, 4, 8, 2, 1, 40, Rareza.RARO, false,
				new Color(145, 95, 65), "JABALI", ComportamientoIA.ACECHADOR,
				"Cabezazo Castellano", "CON", 12));

		// Zona 2: Bodega Subterranea
		enemigos.add(new Enemigo2D(
				2, 6, 6,
				"Esqueleto Becario sin Cotizar",
				"Llevo 300 años de practicas y hoy me desquito contigo.",
				24, 13, 4, 8, 2, 3, 45, Rareza.RARO, false,
				new Color(220, 220, 210), "ESQUELETO", ComportamientoIA.PATRULLA_V,
				"Lluvia de Fotocopias Malditas", "SAB", 12));

		enemigos.add(new Enemigo2D(
				2, 11, 8,
				"Rata Gigante del Jamon",
				"¡Chirr! ¡Este iberico de bellota tiene dueño!",
				26, 14, 5, 8, 2, 3, 50, Rareza.EPICO, false,
				new Color(130, 110, 125), "RATA", ComportamientoIA.ACECHADOR,
				"Mordisco de Bellota", "CON", 12));

		// Zona 3: Claro del Jefe
		enemigos.add(new Enemigo2D(
				3, 9, 2,
				"Bandido del Tupper Vacio",
				"¡Suelta las croquetas o saca el dado de 20!",
				30, 14, 5, 8, 3, 2, 55, Rareza.EPICO, false,
				new Color(185, 75, 75), "BANDIDO", ComportamientoIA.ACECHADOR,
				"Trampa de Salsa Brava", "CON", 13));

		enemigos.add(new Enemigo2D(
				3, 12, 7,
				"Alguacil de la Derrama",
				"¡Alto ahi! Se requiere sello municipal para molestar al Presidente.",
				32, 15, 5, 8, 3, 1, 60, Rareza.EPICO, false,
				new Color(70, 105, 165), "ALGUACIL", ComportamientoIA.GUARDIAN,
				"Multa por Ruidos", "SAB", 13));

		enemigos.add(new Enemigo2D(
				3, 16, 5,
				"Don Dragon de la Comunidad",
				"¡SOY EL PRESIDENTE DE LA ESCALERA Y VOY A APROBAR UNA DERRAMA!",
				50, 15, 6, 10, 3, 2, 140, Rareza.LEGENDARIO, true,
				new Color(150, 40, 185), "JEFE", ComportamientoIA.GUARDIAN,
				"Derrama Extraordinaria", "SAB", 13));
	}

	private void iniciarPartidaRapida() {
		paco = ReglasDnD.crearPacoRapido();
		poblarMundo();
		paginaIntro = 0;
		estado = EstadoJuego.INTRO;
	}

	private void iniciarDesdeCreador() {
		TipoClase clase = TipoClase.values()[indiceClase];
		TipoArmadura armaduraTipo = TipoArmadura.values()[indiceArmadura];
		Estadisticas est = new Estadisticas(
				statsCreador[0], statsCreador[1], statsCreador[2],
				statsCreador[3], statsCreador[4], statsCreador[5]);

		paco = new Personaje("Paco", "del Dado", 1, clase, armaduraTipo, est, 0, 0, 0);

		Item armaInicial;
		if (ReglasDnD.esLanzadorDeConjuros(clase)) {
			armaInicial = Item.crearArma("Baston de aprendiz");
		} else if (clase == TipoClase.PICARO || clase == TipoClase.EXPLORADOR) {
			armaInicial = Item.crearArma("Daga comun");
		} else {
			armaInicial = Item.crearArma("Espada comun");
		}

		paco.getInventario().agregarItem(armaInicial);
		paco.setArma_equipada(armaInicial);

		if (armaduraTipo == TipoArmadura.ARMLIGERA) {
			Item tunica = Item.crearArmadura("Tunica de tela");
			paco.getInventario().agregarItem(tunica);
			paco.setArmadura_equipada(tunica);
		} else if (armaduraTipo == TipoArmadura.ARMMEDIANA) {
			Item cuero = Item.crearArmadura("Armadura de cuero");
			paco.getInventario().agregarItem(cuero);
			paco.setArmadura_equipada(cuero);
		} else if (armaduraTipo == TipoArmadura.ARMPESADA) {
			Item hierro = Item.crearArmadura("Armadura de hierro");
			paco.getInventario().agregarItem(hierro);
			paco.setArmadura_equipada(hierro);
		} else if (armaduraTipo == TipoArmadura.ESCUDO) {
			Item escudo = Item.crearArmadura("Escudo de madera");
			paco.getInventario().agregarItem(escudo);
			paco.setEscudo_equipado(escudo);
		}

		paco.getInventario().agregarItem(Item.crearPocion("Pocion de curacion (15p)"));
		paco.getInventario().agregarItem(Item.crearPocion("Vendas limpias"));
		ReglasDnD.recalcularDerivados(paco, 0);

		poblarMundo();
		paginaIntro = 0;
		estado = EstadoJuego.INTRO;
	}

	private void entrarAlMapaTrasIntro() {
		logEventos.clear();
		agregarLog("¡Bienvenido a la Plaza del Bar «El Dado Cojo»! Habla con los vecinos (E) o pulsa H para ayuda.");
		agregarLog("Caminos abiertos: Este -> Bosque del Pinar | Sur -> Bodega Subterranea.");
		estado = EstadoJuego.JUGANDO;
	}

	private void agregarLog(String texto) {
		logEventos.add(texto);
		while (logEventos.size() > 3) {
			logEventos.remove(0);
		}
	}

	private void agregarTextoFlotante(double x, double y, String texto, Color color) {
		textosFlotantes.add(new TextoFlotante(x, y, texto, color));
	}

	private void limpiarTeclasMovimiento() {
		movArriba = false;
		movAbajo = false;
		movIzquierda = false;
		movDerecha = false;
	}

	// =========================================================================
	// GAME LOOP (~60 FPS)
	// =========================================================================

	@Override
	public void actionPerformed(ActionEvent e) {
		tickAnimacion++;
		if (shakeFrames > 0) shakeFrames--;

		if (tiradaVisual.framesRestantes > 0) {
			tiradaVisual.framesRestantes--;
			if (tiradaVisual.framesGiro > 0) {
				tiradaVisual.framesGiro--;
			}
		}

		Iterator<TextoFlotante> it = textosFlotantes.iterator();
		while (it.hasNext()) {
			TextoFlotante tf = it.next();
			tf.y -= 0.65;
			tf.framesRestantes--;
			if (tf.framesRestantes <= 0) {
				it.remove();
			}
		}

		if (estado == EstadoJuego.JUGANDO) {
			actualizarExploracion();
		} else if (estado == EstadoJuego.COMBATE) {
			actualizarCombate();
		}

		repaint();
	}

	private void actualizarExploracion() {
		double dx = 0;
		double dy = 0;
		if (movArriba) dy -= velocidadJugador;
		if (movAbajo) dy += velocidadJugador;
		if (movIzquierda) dx -= velocidadJugador;
		if (movDerecha) dx += velocidadJugador;

		if (dx != 0 && dy != 0) {
			dx *= 0.7071;
			dy *= 0.7071;
		}

		// --- TRANSICIONES ENTRE LAS 4 ZONAS (con ajuste seguro de coordenadas) ---
		int filaCentro = (int) ((jugadorY + jugadorTam / 2.0) / TILE);
		int colCentro = (int) ((jugadorX + jugadorTam / 2.0) / TILE);

		// Este / Oeste
		if (jugadorX + dx + jugadorTam >= ANCHO - 4 && filaCentro >= 4 && filaCentro <= 6) {
			if (zonaActual == 0) {
				zonaActual = 1;
				jugadorX = 12;
				jugadorY = Math.max(4 * TILE + 8, Math.min(6 * TILE + 8, jugadorY));
				agregarLog("Entras en la Zona 2: Bosque del Pinar de Paco.");
				return;
			} else if (zonaActual == 1) {
				zonaActual = 3;
				jugadorX = 12;
				jugadorY = Math.max(4 * TILE + 8, Math.min(6 * TILE + 8, jugadorY));
				agregarLog("Entras en la Zona 4: Claro de la Tortilla Maldita. ¡Aqui aguarda el Jefe!");
				return;
			}
		} else if (jugadorX + dx <= 4 && filaCentro >= 4 && filaCentro <= 6) {
			if (zonaActual == 1) {
				zonaActual = 0;
				jugadorX = ANCHO - jugadorTam - 14;
				jugadorY = Math.max(4 * TILE + 8, Math.min(6 * TILE + 8, jugadorY));
				agregarLog("Regresas a la Plaza del Bar «El Dado Cojo».");
				return;
			} else if (zonaActual == 3) {
				zonaActual = 1;
				jugadorX = ANCHO - jugadorTam - 14;
				jugadorY = Math.max(4 * TILE + 8, Math.min(6 * TILE + 8, jugadorY));
				agregarLog("Vuelves al Bosque del Pinar de Paco.");
				return;
			}
		}

		// Sur / Norte (Zona 0 <-> Zona 2)
		if (zonaActual == 0 && jugadorY + dy + jugadorTam >= MAPA_ALTO - 4 && colCentro >= 8 && colCentro <= 10) {
			zonaActual = 2;
			jugadorY = 12;
			jugadorX = Math.max(8 * TILE + 8, Math.min(10 * TILE + 8, jugadorX));
			agregarLog("Bajas a la Zona 3: Bodega Subterranea de los Morosos.");
			return;
		} else if (zonaActual == 2 && jugadorY + dy <= 4 && colCentro >= 8 && colCentro <= 10) {
			zonaActual = 0;
			jugadorY = MAPA_ALTO - jugadorTam - 14;
			jugadorX = Math.max(8 * TILE + 8, Math.min(10 * TILE + 8, jugadorX));
			agregarLog("Subes de vuelta a la Plaza del Bar «El Dado Cojo».");
			return;
		}

		// Colision limpia por ejes
		double nuevaX = jugadorX + dx;
		if (!colisionaConMapa(nuevaX, jugadorY)) {
			jugadorX = nuevaX;
		}

		double nuevaY = jugadorY + dy;
		if (!colisionaConMapa(jugadorX, nuevaY)) {
			jugadorY = nuevaY;
		}

		// Comprobacion pasiva de trampas cercanas (Percepcion SAB y activacion)
		actualizarTrampas();

		// IA de enemigos y deteccion de combate
		for (Enemigo2D en : enemigos) {
			if (en.derrotado || en.zona != zonaActual) continue;

			actualizarIAEnemigo(en);

			double dist = Math.hypot((jugadorX + 16) - (en.x + 18), (jugadorY + 16) - (en.y + 18));
			if (dist < 32) {
				iniciarCombate(en);
				return;
			}
		}
	}

	private void actualizarIAEnemigo(Enemigo2D en) {
		double distJugador = Math.hypot((jugadorX + 16) - (en.x + 18), (jugadorY + 16) - (en.y + 18));

		if (en.ia == ComportamientoIA.GUARDIAN) {
			en.enAlerta = distJugador < TILE * 3.5;
			return;
		}

		if (en.ia == ComportamientoIA.ACECHADOR && distJugador < TILE * 3.8) {
			en.enAlerta = true;
			double ang = Math.atan2(jugadorY - en.y, jugadorX - en.x);
			double vx = Math.cos(ang) * en.velocidadPatrulla;
			double vy = Math.sin(ang) * en.velocidadPatrulla;
			if (!colisionaConMapa(en.x + vx, en.y)) en.x += vx;
			if (!colisionaConMapa(en.x, en.y + vy)) en.y += vy;
			return;
		}

		en.enAlerta = distJugador < TILE * 3.5;
		if (en.ia == ComportamientoIA.PATRULLA_V) {
			double sigY = en.y + en.velocidadPatrulla * en.direccionPatrulla;
			if (Math.abs(sigY - en.origenY) > TILE * 1.4 || colisionaConMapa(en.x, sigY)) {
				en.direccionPatrulla *= -1;
			} else {
				en.y = sigY;
			}
		} else {
			double sigX = en.x + en.velocidadPatrulla * en.direccionPatrulla;
			if (Math.abs(sigX - en.origenX) > TILE * 1.4 || colisionaConMapa(sigX, en.y)) {
				en.direccionPatrulla *= -1;
			} else {
				en.x = sigX;
			}
		}
	}

	private void actualizarTrampas() {
		double cx = jugadorX + jugadorTam / 2.0;
		double cy = jugadorY + jugadorTam / 2.0;

		for (EventoMapa2D ev : eventosMapa) {
			if (ev.zona != zonaActual || ev.resuelto || !ev.tipo.equals("TRAMPA")) continue;
			double tx = ev.col * TILE + TILE / 2.0;
			double ty = ev.fila * TILE + TILE / 2.0;
			double dist = Math.hypot(cx - tx, cy - ty);

			// Tirada pasiva de Percepcion (SAB) al acercarse
			if (!ev.detectado && dist < TILE * 1.65) {
				int d20 = ReglasDnD.tirarD20();
				int modSab = paco.getEst().calcularmodsabi();
				int total = d20 + modSab;
				ev.detectado = true;
				tiradaVisual.lanzar(d20, "PERCEPCION (SAB)",
						"d20(" + d20 + ") " + ReglasDnD.formatearMod(modSab) + " = " + total + " vs CD " + ev.cd);

				if (d20 == 20 || (d20 != 1 && total >= ev.cd)) {
					agregarLog("¡OJO! Detectas '" + ev.nombre + "' (" + total + " vs CD " + ev.cd + "). Pulsa E para desactivarla.");
					agregarTextoFlotante(tx - 30, HUD_ALTO + ty - 20, "¡TRAMPA DETECTADA!", new Color(255, 225, 90));
				} else {
					agregarLog("Notas algo raro en el suelo, pero no distingues que es...");
				}
			}

			// Si la pisa sin haberla resuelto -> Salvacion de Destreza
			if (dist < 22) {
				ev.resuelto = true;
				int d20 = ReglasDnD.tirarD20();
				int modDes = paco.getEst().calcularmoddest();
				int total = d20 + modDes;
				tiradaVisual.lanzar(d20, "SALVACION TRAMPA (DES)",
						"d20(" + d20 + ") " + ReglasDnD.formatearMod(modDes) + " = " + total + " vs CD " + ev.cd);

				if (d20 == 20 || (d20 != 1 && total >= ev.cd)) {
					agregarLog("¡Activas '" + ev.nombre + "', pero saltas a tiempo (" + total + " vs CD " + ev.cd + ")!");
					agregarTextoFlotante(jugadorX, HUD_ALTO + jugadorY - 12, "¡ESQUIVADA!", new Color(115, 245, 165));
				} else {
					int dano = 3;
					paco.setVida(Math.max(1, paco.getVida() - dano));
					shakeFrames = 10;
					agregarLog("¡CLANG! Cae en '" + ev.nombre + "' (" + total + " vs CD " + ev.cd + "). -" + dano + " PV.");
					agregarTextoFlotante(jugadorX, HUD_ALTO + jugadorY - 12, "-" + dano + " PV", new Color(255, 95, 95));
				}
			}
		}
	}

	private boolean colisionaConMapa(double x, double y) {
		int margen = 4;
		int izq = (int) (x + margen);
		int der = (int) (x + jugadorTam - margen);
		int arr = (int) (y + margen);
		int aba = (int) (y + jugadorTam - margen);

		if (izq < 0 || arr < 0 || der >= ANCHO || aba >= MAPA_ALTO) {
			return true;
		}

		int[][] mapa = mapas[zonaActual];
		int[] cols = { izq / TILE, der / TILE };
		int[] filas = { arr / TILE, aba / TILE };

		for (int f : filas) {
			for (int c : cols) {
				if (f < 0 || f >= FILAS || c < 0 || c >= COLS) return true;
				int tile = mapa[f][c];
				if (tile == ARBOL || tile == ROCA || tile == AGUA) {
					return true;
				}
			}
		}
		return false;
	}

	private void interactuarEnMapa() {
		double cx = jugadorX + jugadorTam / 2.0;
		double cy = jugadorY + jugadorTam / 2.0;

		// 1. NPCs cercanos
		for (Npc2D npc : npcs) {
			if (npc.zona != zonaActual) continue;
			double dist = Math.hypot(cx - (npc.col * TILE + TILE / 2.0), cy - (npc.fila * TILE + TILE / 2.0));
			if (dist < TILE * 1.45) {
				interactuarConNPC(npc);
				return;
			}
		}

		// 2. Puertas cerradas o trampas detectadas cercanas
		for (EventoMapa2D ev : eventosMapa) {
			if (ev.zona != zonaActual || ev.resuelto || !ev.detectado) continue;
			double dist = Math.hypot(cx - (ev.col * TILE + TILE / 2.0), cy - (ev.fila * TILE + TILE / 2.0));
			if (dist < TILE * 1.55) {
				resolverEventoMapa(ev);
				return;
			}
		}

		// 3. Cofres cercanos
		for (Cofre2D cofre : cofres) {
			if (cofre.zona != zonaActual || cofre.abierto) continue;
			double dist = Math.hypot(cx - (cofre.col * TILE + TILE / 2.0), cy - (cofre.fila * TILE + TILE / 2.0));
			if (dist < TILE * 1.35) {
				Item botin = cofre.obtenerBotin();
				if (botin == null) {
					cofre.abierto = true;
					agregarLog("El cofre '" + cofre.nombre + "' solo tenia pelusa y un recibo caducado.");
					return;
				}
				boolean guardado = paco.getInventario().agregarItem(botin);
				if (guardado) {
					cofre.abierto = true;
					if (cofre.contieneTupperMision && misionTupperEstado < 2) {
						misionTupperEstado = 2;
						agregarLog("¡Recuperas el Tupper de Tortilla de Manolo y [" + botin.getRareza() + "] " + botin.getNombre() + "!");
					} else {
						String extra = cofre.esMeme ? " ¡ITEM LEGENDARIO MEME!" : "";
						agregarLog("Abres " + cofre.nombre + " -> Obtienes [" + botin.getRareza() + "] "
								+ botin.getNombre() + "!" + extra);
					}
					agregarTextoFlotante(cofre.col * TILE, HUD_ALTO + cofre.fila * TILE, "+BOTIN", ReglasDnD.colorPorRareza(botin.getRareza()));
				} else {
					agregarLog("¡Mochila llena o demasiado peso! Abre el inventario (I) y haz hueco.");
				}
				return;
			}
		}

		// 4. Hoguera o Tablon / Monolito
		int colJugador = (int) (cx / TILE);
		int filaJugador = (int) (cy / TILE);
		for (int f = Math.max(0, filaJugador - 1); f <= Math.min(FILAS - 1, filaJugador + 1); f++) {
			for (int c = Math.max(0, colJugador - 1); c <= Math.min(COLS - 1, colJugador + 1); c++) {
				if (mapas[zonaActual][f][c] == HOGUERA) {
					int curado = paco.getVida_total() - paco.getVida();
					paco.setVida(paco.getVida_total());
					agregarLog("Descansas junto al fuego con unas buenas tapas. ¡Vida al maximo ("
							+ paco.getVida() + "/" + paco.getVida_total() + ")!");
					if (curado > 0) {
						agregarTextoFlotante(jugadorX, HUD_ALTO + jugadorY - 12, "+" + curado + " PV", new Color(95, 245, 130));
					}
					return;
				}
				if (mapas[zonaActual][f][c] == MONOLITO) {
					if (zonaActual == 0) {
						agregarLog("TABLON DEL BARRIO: 1) Se busca tupper en Bodega Sur. 2) Se gratifica limpieza de cobradores.");
					} else {
						resolverMonolito();
					}
					return;
				}
			}
		}

		// 5. Enemigo cercano con E
		for (Enemigo2D en : enemigos) {
			if (en.derrotado || en.zona != zonaActual) continue;
			double dist = Math.hypot(cx - (en.x + 18), cy - (en.y + 18));
			if (dist < TILE * 1.5) {
				iniciarCombate(en);
				return;
			}
		}

		agregarLog("Miras alrededor con cara de Paco... No hay nada con lo que interactuar aqui.");
	}

	private void interactuarConNPC(Npc2D npc) {
		if (npc.id.equals("manolo")) {
			if (misionTupperEstado == 0) {
				misionTupperEstado = 1;
				agregarLog("Manolo: «¡Paco! Unos morosos bajaron mi tupper de tortilla a la Bodega (Sur). ¡Traemelo!»");
			} else if (misionTupperEstado == 1) {
				agregarLog("Manolo: «La Bodega esta bajando al Sur de la plaza. ¡Cuidado con las ratas del jamon!»");
			} else if (misionTupperEstado == 2) {
				Item recompensa = Item.crearPocion("Pocion de curacion (30p)");
				if (paco.getInventario().agregarItem(recompensa)) {
					misionTupperEstado = 3;
					ganarExperiencia(45);
					agregarLog("Manolo: «¡Mi tortilla con cebolla! Toma +45 XP y una " + recompensa.getNombre() + ".»");
				} else {
					agregarLog("Manolo: «¡Lo tienes! Haz un hueco en tu mochila (I) para darte tu recompensa.»");
				}
			} else {
				agregarLog("Manolo: «Esta barra siempre tendra un taburete reservado para ti, Paco.»");
			}
		} else if (npc.id.equals("angustias")) {
			if (misionVecinaEstado == 0) {
				misionVecinaEstado = 1;
				agregarLog("Doña Angustias: «¡Ay Paco! Derrota al menos a 3 bichos o cobradores y te doy una reliquia.»");
			} else if (misionVecinaEstado == 1) {
				if (enemigosDerrotados >= 3) {
					Item premio = Item.crearArma("Espada rara");
					if (paco.getInventario().agregarItem(premio)) {
						misionVecinaEstado = 2;
						ganarExperiencia(50);
						paco.setVida(paco.getVida_total());
						agregarLog("Doña Angustias: «¡Que hombre! Toma +50 XP, salud completa y una " + premio.getNombre() + ".»");
					} else {
						agregarLog("Doña Angustias: «¡Ya venciste a 3! Haz hueco en la mochila (I) para tu premio.»");
					}
				} else {
					agregarLog("Doña Angustias: «Llevas " + enemigosDerrotados + "/3 enemigos derrotados. ¡Sigue asi!»");
				}
			} else {
				agregarLog("Doña Angustias: «En la proxima junta de vecinos te voto a ti de presidente, Paco.»");
			}
		} else if (npc.id.equals("fray")) {
			if (ermitanoBendecido) {
				agregarLog("Fray Choricero: «Don Dragon te espera al Este. ¡Que el d20 te acompañe!»");
				return;
			}
			int d20 = ReglasDnD.tirarD20();
			int modCar = paco.getEst().calcularmodcari();
			int total = d20 + modCar;
			tiradaVisual.lanzar(d20, "PERSUASION (CAR)",
					"d20(" + d20 + ") " + ReglasDnD.formatearMod(modCar) + " = " + total + " vs CD 11");

			if (d20 == 20 || (d20 != 1 && total >= 11)) {
				Item regalo = Item.crearPocion("Fuego alquimico");
				if (paco.getInventario().agregarItem(regalo)) {
					ermitanoBendecido = true;
					ganarExperiencia(25);
					agregarLog("Fray Choricero (" + total + " vs CD 11): «¡Me caes bien! Toma +25 XP y " + regalo.getNombre() + ".»");
				} else {
					agregarLog("Fray Choricero iba a darte un frasco, pero llevas la mochila llena.");
				}
			} else {
				agregarLog("Fray Choricero (" + total + " vs CD 11): «Hoy no estoy para charlas, vuelve luego.»");
			}
		}
	}

	private void resolverEventoMapa(EventoMapa2D ev) {
		if (ev.tipo.equals("PUERTA")) {
			int modDes = paco.getEst().calcularmoddest();
			int modFue = paco.getEst().calcularmodfuerz();
			boolean usaFue = modFue > modDes;
			int mod = usaFue ? modFue : modDes;
			String statNombre = usaFue ? "FUE" : "DES";
			int d20 = ReglasDnD.tirarD20();
			int total = d20 + mod;

			tiradaVisual.lanzar(d20, "ABRIR PUERTA (" + statNombre + ")",
					"d20(" + d20 + ") " + ReglasDnD.formatearMod(mod) + " = " + total + " vs CD " + ev.cd);

			if (d20 == 20 || (d20 != 1 && total >= ev.cd)) {
				ev.resuelto = true;
				mapas[ev.zona][ev.fila][ev.col] = CAMINO;
				ganarExperiencia(20);
				agregarLog("¡EXITO (" + total + " vs CD " + ev.cd + ")! Abres la " + ev.nombre + " (+20 XP).");
				agregarTextoFlotante(ev.col * TILE, HUD_ALTO + ev.fila * TILE, "¡ABIERTA!", new Color(115, 245, 165));
			} else {
				agregarLog("No cede (" + total + " vs CD " + ev.cd + "). Puedes volver a intentarlo con E.");
			}
		} else if (ev.tipo.equals("TRAMPA")) {
			int d20 = ReglasDnD.tirarD20();
			int modDes = paco.getEst().calcularmoddest();
			int total = d20 + modDes;
			tiradaVisual.lanzar(d20, "DESACTIVAR (DES)",
					"d20(" + d20 + ") " + ReglasDnD.formatearMod(modDes) + " = " + total + " vs CD " + ev.cd);

			ev.resuelto = true;
			if (d20 == 20 || (d20 != 1 && total >= ev.cd)) {
				ganarExperiencia(20);
				agregarLog("¡Desactivas '" + ev.nombre + "' con maestria (" + total + " vs CD " + ev.cd + ")! +20 XP.");
				agregarTextoFlotante(ev.col * TILE, HUD_ALTO + ev.fila * TILE, "+20 XP", new Color(115, 245, 165));
			} else {
				int dano = 2;
				paco.setVida(Math.max(1, paco.getVida() - dano));
				shakeFrames = 8;
				agregarLog("¡Se dispara al manipularla (" + total + " vs CD " + ev.cd + ")! -" + dano + " PV.");
				agregarTextoFlotante(jugadorX, HUD_ALTO + jugadorY - 12, "-" + dano + " PV", new Color(255, 95, 95));
			}
		}
	}

	private void resolverMonolito() {
		if (monolitoResuelto) {
			agregarLog("El Monolito del Refranero ya te dio su bendicion.");
			return;
		}
		int d20 = ReglasDnD.tirarD20();
		int modSab = paco.getEst().calcularmodsabi();
		int total = d20 + modSab;
		tiradaVisual.lanzar(d20, "PRUEBA DE SABIDURIA",
				"d20(" + d20 + ") " + ReglasDnD.formatearMod(modSab) + " = " + total + " vs CD 12");

		if (d20 == 20 || (d20 != 1 && total >= 12)) {
			monolitoResuelto = true;
			Item premio = Item.crearPocion("Elixir mixto (Vida y Defensa)");
			if (paco.getInventario().agregarItem(premio)) {
				ganarExperiencia(25);
				agregarLog("¡EXITO (" + total + " vs CD 12)! Descifras el monolito -> +25 XP y " + premio.getNombre());
			} else {
				agregarLog("Descifras el monolito, pero llevas la mochila llena. ¡Haz espacio!");
				monolitoResuelto = false;
			}
		} else if (d20 == 1) {
			int dano = 2;
			paco.setVida(Math.max(1, paco.getVida() - dano));
			agregarLog("¡PIFIA (1)! Te das un coscorron leyendo las runas al reves. -" + dano + " PV.");
		} else {
			agregarLog("Fallas la prueba (" + total + " vs CD 12). Las runas parecen receta de medico.");
		}
	}

	private void ganarExperiencia(int xp) {
		xpActual += xp;
		while (xpActual >= xpSiguienteNivel) {
			xpActual -= xpSiguienteNivel;
			paco.setNivel(paco.getNivel() + 1);
			xpSiguienteNivel = (int) (xpSiguienteNivel * 1.5);
			ReglasDnD.recalcularDerivados(paco, 0);
			paco.setVida(paco.getVida_total());
			agregarLog("¡SUBES A NIVEL " + paco.getNivel() + "! Vida max: " + paco.getVida_total()
					+ " (d" + paco.getClase().getDadoDeVida() + " + CON). ¡Salud restaurada!");
			agregarTextoFlotante(jugadorX, HUD_ALTO + jugadorY - 24, "¡NIVEL " + paco.getNivel() + "!", new Color(255, 220, 75));
		}
	}

	// =========================================================================
	// SISTEMA DE COMBATE D&D POR TURNOS
	// =========================================================================

	private void iniciarCombate(Enemigo2D enemigo) {
		limpiarTeclasMovimiento();
		this.enemigoActual = enemigo;
		this.opcionCombate = 0;
		this.cooldownTecnica = 0;
		this.turnoCombate = 1;
		this.bonoDefensaCombate = 0;
		ReglasDnD.calcularCASegura(paco, 0);

		int d20Paco = ReglasDnD.tirarD20();
		int iniPaco = d20Paco + paco.getEst().calcularmoddest();
		int d20En = ReglasDnD.tirarD20();
		int iniEn = d20En + enemigo.modIniciativa;

		tiradaVisual.lanzar(d20Paco, "INICIATIVA",
				"Paco: " + d20Paco + ReglasDnD.formatearMod(paco.getEst().calcularmoddest()) + "=" + iniPaco
				+ " vs " + iniEn);

		turnoJugador = (iniPaco >= iniEn);
		esperaTurnoEnemigo = turnoJugador ? 0 : 48;

		mensajeCombatePrincipal = enemigo.fraseEntrada;
		if (turnoJugador) {
			mensajeCombateSecundario = "¡Ganas iniciativa (" + iniPaco + " vs " + iniEn + ")! Elige tu accion.";
		} else {
			mensajeCombateSecundario = "¡" + enemigo.nombre + " madruga mas (" + iniEn + " vs " + iniPaco + ") y ataca primero!";
		}

		agregarLog("¡COMBATE contra " + enemigo.nombre + " (CA " + enemigo.ca + ", " + enemigo.vida + " PV)!");
		estado = EstadoJuego.COMBATE;
	}

	private void actualizarCombate() {
		if (!turnoJugador && enemigoActual != null && enemigoActual.vida > 0) {
			if (esperaTurnoEnemigo > 0) {
				esperaTurnoEnemigo--;
			} else {
				ejecutarTurnoEnemigo();
			}
		}
	}

	private void ejecutarAccionCombate(int opcion) {
		if (!turnoJugador || enemigoActual == null) return;

		if (opcion == 0) {
			atacarEnemigo(false);
		} else if (opcion == 1) {
			if (cooldownTecnica > 0) {
				mensajeCombateSecundario = "Tecnica en enfriamiento (" + cooldownTecnica + " turno/s). Usa otra accion.";
				return;
			}
			ejecutarTecnicaClase();
		} else if (opcion == 2) {
			estadoPrevioModal = EstadoJuego.COMBATE;
			cursorInventario = 0;
			mensajeInventario = "COMBATE -> ENTER: Beber/Arrojar pocion o equipar | ESC: Volver";
			estado = EstadoJuego.INVENTARIO;
		} else if (opcion == 3) {
			intentarHuir();
		}
	}

	private void atacarEnemigo(boolean ataquePoderoso) {
		int d20 = ReglasDnD.tirarD20();
		int mod = ReglasDnD.obtenerModAtaque(paco);
		int comp = ReglasDnD.bonificadorCompetencia(paco.getNivel());
		Item arma = paco.getArma_equipada();
		int bonusArma = (arma != null && arma.getBonustohit() != null) ? arma.getBonustohit() : 0;
		int penalizacion = ataquePoderoso ? -2 : 0;
		int totalAtaque = d20 + mod + comp + bonusArma + penalizacion;

		String nombreArma = (arma != null) ? arma.getNombre() : "Puño castizo";
		String statTag = ReglasDnD.nombreAtributoPrincipal(paco);
		tiradaVisual.lanzar(d20, ataquePoderoso ? "MANDOBLE CASTIZO" : "ATAQUE (" + statTag + ")",
				"d20(" + d20 + ") " + ReglasDnD.formatearMod(mod) + " +" + comp + (penalizacion != 0 ? " -2" : "")
				+ " = " + totalAtaque + " vs CA " + enemigoActual.ca);

		if (d20 == 1) {
			int autohit = 1;
			paco.setVida(Math.max(1, paco.getVida() - autohit));
			shakeFrames = 8;
			agregarTextoFlotante(200, HUD_ALTO + 185, "-1 (PIFIA)", new Color(255, 95, 95));
			mensajeCombatePrincipal = "¡PIFIA NATURAL (1)! Al blandir " + nombreArma + " te pisas los cordones.";
			mensajeCombateSecundario = "Fallaste de forma gloriosa y te haces " + autohit + " de daño moral.";
			pasarTurnoAEnemigo();
			return;
		}

		boolean acierta = (d20 == 20) || (totalAtaque >= enemigoActual.ca);
		if (acierta) {
			int baseArma = (arma != null && arma.getDaño() != null && arma.getDaño() > 0) ? arma.getDaño() : 2;
			int dadoExtra = ReglasDnD.tirarDado(6) + (ataquePoderoso ? ReglasDnD.tirarDado(6) : 0);
			int dano = Math.max(1, baseArma + dadoExtra + mod);

			if (d20 == 20) {
				dano *= 2;
				shakeFrames = 14;
				agregarTextoFlotante(690, HUD_ALTO + 145, "-" + dano + " ¡CRITICO!", new Color(255, 215, 65));
				mensajeCombatePrincipal = "¡CRITICO NATURAL (20)! ¡ZASCAA con " + nombreArma + " por " + dano + " de daño!";
			} else {
				shakeFrames = 6;
				agregarTextoFlotante(700, HUD_ALTO + 145, "-" + dano + " PV", new Color(255, 130, 95));
				mensajeCombatePrincipal = "¡Impacto (" + totalAtaque + " vs CA " + enemigoActual.ca + ") con "
						+ nombreArma + " -> " + dano + " de daño!";
			}
			aplicarDanoAEnemigo(dano);
		} else {
			agregarTextoFlotante(700, HUD_ALTO + 145, "¡FALLO!", new Color(185, 200, 220));
			mensajeCombatePrincipal = "Fallas el golpe (" + totalAtaque + " vs CA " + enemigoActual.ca + ").";
			mensajeCombateSecundario = enemigoActual.nombre + " se rie con sorna.";
			pasarTurnoAEnemigo();
		}
	}

	private void ejecutarTecnicaClase() {
		cooldownTecnica = 2;
		if (ReglasDnD.esLanzadorDeConjuros(paco.getClase())) {
			int d20 = ReglasDnD.tirarD20();
			int mod = ReglasDnD.obtenerModAtaque(paco);
			int comp = ReglasDnD.bonificadorCompetencia(paco.getNivel());
			int total = d20 + mod + comp;
			tiradaVisual.lanzar(d20, "CONJURO DE PACO",
					"d20(" + d20 + ") " + ReglasDnD.formatearMod(mod) + " +" + comp + " = " + total + " vs CA " + enemigoActual.ca);

			if (d20 == 1) {
				mensajeCombatePrincipal = "¡PIFIA (1)! En vez de bola de fuego invocas una nube de humo de churros.";
				mensajeCombateSecundario = "Huele de maravilla, pero no hace daño.";
				pasarTurnoAEnemigo();
			} else if (d20 == 20 || total >= enemigoActual.ca) {
				int dano = ReglasDnD.tirarDado(8) + ReglasDnD.tirarDado(8) + Math.max(1, mod);
				if (d20 == 20) dano *= 2;
				shakeFrames = 12;
				agregarTextoFlotante(690, HUD_ALTO + 145, "-" + dano + " ARC", new Color(195, 130, 255));
				mensajeCombatePrincipal = (d20 == 20 ? "¡CRITICO ARCANO (20)! " : "¡Conjuro exitoso! ")
						+ "'Rayo de la Siesta' inflige " + dano + " de daño.";
				aplicarDanoAEnemigo(dano);
			} else {
				agregarTextoFlotante(700, HUD_ALTO + 145, "¡FALLO!", new Color(185, 200, 220));
				mensajeCombatePrincipal = "El conjuro roza la oreja del enemigo (" + total + " vs CA " + enemigoActual.ca + ").";
				mensajeCombateSecundario = "La magia hoy anda vaga.";
				pasarTurnoAEnemigo();
			}
		} else {
			atacarEnemigo(true);
		}
	}

	private void intentarHuir() {
		int d20 = ReglasDnD.tirarD20();
		int modDes = paco.getEst().calcularmoddest();
		int total = d20 + modDes;
		tiradaVisual.lanzar(d20, "PRUEBA DE HUIDA (DES)",
				"d20(" + d20 + ") " + ReglasDnD.formatearMod(modDes) + " = " + total + " vs CD 12");

		if (d20 == 20 || (d20 != 1 && total >= 12)) {
			agregarLog("¡Huyes por patas (" + total + " vs CD 12)! Mejor vivir para almorzar otro dia.");
			jugadorX = Math.max(TILE, jugadorX - TILE);
			bonoDefensaCombate = 0;
			ReglasDnD.calcularCASegura(paco, 0);
			enemigoActual = null;
			estado = EstadoJuego.JUGANDO;
		} else {
			mensajeCombatePrincipal = (d20 == 1 ? "¡PIFIA (1)! " : "No consigues escapar (" + total + " vs CD 12). ")
					+ "Te enredas con la capa.";
			mensajeCombateSecundario = enemigoActual.nombre + " aprovecha para atacar.";
			pasarTurnoAEnemigo();
		}
	}

	private void aplicarDanoAEnemigo(int dano) {
		enemigoActual.vida = Math.max(0, enemigoActual.vida - dano);
		if (enemigoActual.vida <= 0) {
			victoriaEnCombate();
		} else {
			mensajeCombateSecundario = enemigoActual.nombre + " aguanta con " + enemigoActual.vida + "/" + enemigoActual.vidaMax + " PV.";
			pasarTurnoAEnemigo();
		}
	}

	private void pasarTurnoAEnemigo() {
		turnoJugador = false;
		esperaTurnoEnemigo = 52;
	}

	private void ejecutarTurnoEnemigo() {
		if (enemigoActual == null || enemigoActual.vida <= 0) return;

		int caPaco = ReglasDnD.calcularCASegura(paco, bonoDefensaCombate);

		if (turnoCombate % 3 == 0) {
			int d20 = ReglasDnD.tirarD20();
			int modSalv = enemigoActual.statSalvacion.equals("SAB")
					? paco.getEst().calcularmodsabi()
					: paco.getEst().calcularmodconsti();
			int total = d20 + modSalv;
			int danoBase = ReglasDnD.tirarDado(enemigoActual.dadoDano) + enemigoActual.bonoDano;

			tiradaVisual.lanzar(d20, "SALVACION (" + enemigoActual.statSalvacion + ")",
					"d20(" + d20 + ") " + ReglasDnD.formatearMod(modSalv) + " = " + total + " vs CD " + enemigoActual.cdSalvacion);

			if (d20 == 20 || (d20 != 1 && total >= enemigoActual.cdSalvacion)) {
				int danoReducido = Math.max(1, danoBase / 2);
				paco.setVida(Math.max(0, paco.getVida() - danoReducido));
				agregarTextoFlotante(200, HUD_ALTO + 185, "-" + danoReducido + " (SALV)", new Color(255, 200, 95));
				mensajeCombatePrincipal = enemigoActual.nombre + " usa '" + enemigoActual.ataqueEspecialNombre + "'.";
				mensajeCombateSecundario = "¡Salvacion superada (" + total + ")! Solo recibes " + danoReducido + " de daño.";
			} else {
				int danoFinal = (d20 == 1) ? danoBase + 3 : danoBase;
				paco.setVida(Math.max(0, paco.getVida() - danoFinal));
				shakeFrames = 12;
				agregarTextoFlotante(200, HUD_ALTO + 185, "-" + danoFinal + " PV", new Color(255, 85, 85));
				mensajeCombatePrincipal = enemigoActual.nombre + " desata '" + enemigoActual.ataqueEspecialNombre + "'!";
				mensajeCombateSecundario = (d20 == 1 ? "¡PIFIA en salvacion! " : "Fallas la salvacion (" + total + "). ")
						+ "Recibes " + danoFinal + " de daño.";
			}
		} else {
			int d20 = ReglasDnD.tirarD20();
			int totalAtaque = d20 + enemigoActual.bonoAtaque;
			tiradaVisual.lanzar(d20, "ATAQUE ENEMIGO",
					"d20(" + d20 + ") +" + enemigoActual.bonoAtaque + " = " + totalAtaque + " vs tu CA " + caPaco);

			if (d20 == 1) {
				agregarTextoFlotante(700, HUD_ALTO + 145, "¡PIFIA!", new Color(115, 245, 165));
				mensajeCombatePrincipal = "¡" + enemigoActual.nombre + " saca PIFIA (1) y tropieza solo!";
				mensajeCombateSecundario = "Te libras por los pelos. ¡Tu turno!";
			} else if (d20 == 20 || totalAtaque >= caPaco) {
				int dano = Math.max(1, ReglasDnD.tirarDado(enemigoActual.dadoDano) + enemigoActual.bonoDano);
				if (d20 == 20) {
					dano *= 2;
					shakeFrames = 14;
					mensajeCombatePrincipal = "¡CRITICO ENEMIGO (20)! " + enemigoActual.nombre + " te suelta un golpetazo de " + dano + "!";
				} else {
					shakeFrames = 7;
					mensajeCombatePrincipal = enemigoActual.nombre + " acierta (" + totalAtaque + " vs CA " + caPaco + ") por " + dano + " de daño.";
				}
				paco.setVida(Math.max(0, paco.getVida() - dano));
				agregarTextoFlotante(200, HUD_ALTO + 185, "-" + dano + " PV", new Color(255, 85, 85));
				mensajeCombateSecundario = "Te quedan " + paco.getVida() + "/" + paco.getVida_total() + " PV.";
			} else {
				agregarTextoFlotante(200, HUD_ALTO + 185, "¡BLOQUEO CA " + caPaco + "!", new Color(115, 205, 255));
				mensajeCombatePrincipal = "¡Bloqueado! " + enemigoActual.nombre + " saca " + totalAtaque + " contra tu CA " + caPaco + ".";
				mensajeCombateSecundario = "¡Tu turno, Paco!";
			}
		}

		if (paco.getVida() <= 0) {
			bonoDefensaCombate = 0;
			estado = EstadoJuego.GAME_OVER;
			return;
		}

		turnoCombate++;
		if (cooldownTecnica > 0) cooldownTecnica--;
		turnoJugador = true;
	}

	private void victoriaEnCombate() {
		enemigoActual.derrotado = true;
		enemigosDerrotados++;
		int xpGanada = enemigoActual.xpRecompensa;
		bonoDefensaCombate = 0;
		ReglasDnD.calcularCASegura(paco, 0);

		Item botin = enemigoActual.esJefe
				? ReglasDnD.crearObjetoMemeAleatorio()
				: Item.obtenerItemAleatorio(enemigoActual.rarezaDrop);

		String textoBotin = "";
		if (botin != null) {
			if (paco.getInventario().agregarItem(botin)) {
				textoBotin = " Botin: " + botin.getNombre() + " [" + botin.getRareza() + "].";
			} else {
				textoBotin = " Solto " + botin.getNombre() + ", pero tu mochila esta llena.";
			}
		}

		agregarLog("¡Has vencido a " + enemigoActual.nombre + "! +" + xpGanada + " XP." + textoBotin);
		ganarExperiencia(xpGanada);

		boolean eraJefe = enemigoActual.esJefe;
		enemigoActual = null;
		if (eraJefe) {
			estado = EstadoJuego.VICTORIA;
		} else {
			estado = EstadoJuego.JUGANDO;
		}
	}

	// =========================================================================
	// INVENTARIO INTERACTIVO CONECTADO A paco.Inventario
	// =========================================================================

	private void usarOEquiparSeleccionado() {
		List<Item> items = paco.getInventario().getItems();
		if (items.isEmpty() || cursorInventario < 0 || cursorInventario >= items.size()) {
			mensajeInventario = "Tu mochila suena a eco. Abre cofres con E en el mapa.";
			return;
		}

		Item sel = items.get(cursorInventario);
		if (sel == null) return;

		if (sel.getTipo() == TipoItem.ARMA) {
			paco.setArma_equipada(sel);
			ReglasDnD.calcularCASegura(paco, bonoDefensaCombate);
			mensajeInventario = "Equipas el arma: " + sel.getNombre() + " (Dano +" + sel.getDaño() + ").";
		} else if (sel.getTipo() == TipoItem.ARMADURA) {
			if (sel.getTipoarm() == TipoArmadura.ESCUDO) {
				paco.setEscudo_equipado(sel);
				ReglasDnD.calcularCASegura(paco, bonoDefensaCombate);
				mensajeInventario = "Equipas el escudo: " + sel.getNombre() + ". Nueva CA: " + paco.getArmor() + ".";
			} else {
				paco.setArmadura_equipada(sel);
				if (sel.getTipoarm() != null) {
					paco.setTipoarmadura(sel.getTipoarm());
				}
				ReglasDnD.calcularCASegura(paco, bonoDefensaCombate);
				mensajeInventario = "Te enfundas: " + sel.getNombre() + ". Nueva CA: " + paco.getArmor() + ".";
			}
		} else if (sel.getTipo() == TipoItem.LIBRO) {
			mensajeInventario = ReglasDnD.aplicarLibro(paco, sel);
			items.remove(cursorInventario);
			ajustarCursorInventario();
		} else if (sel.getTipo() == TipoItem.POCION) {
			int cura = sel.getCura() != null ? sel.getCura() : 0;
			int danoArrojadizo = sel.getDaño() != null ? sel.getDaño() : 0;
			int defExtra = sel.getDefensa() != null ? sel.getDefensa() : 0;

			if (danoArrojadizo > 0 && cura == 0 && defExtra == 0) {
				if (estadoPrevioModal == EstadoJuego.COMBATE && enemigoActual != null) {
					items.remove(cursorInventario);
					ajustarCursorInventario();
					estado = EstadoJuego.COMBATE;
					int d20 = ReglasDnD.tirarD20();
					tiradaVisual.lanzar(d20, "OBJETO ARROJADIZO", sel.getNombre() + " -> " + danoArrojadizo + " daño");
					agregarTextoFlotante(700, HUD_ALTO + 145, "-" + danoArrojadizo + " PV", new Color(255, 165, 65));
					mensajeCombatePrincipal = "¡Lanzas " + sel.getNombre() + " a " + enemigoActual.nombre + " (" + danoArrojadizo + " daño)!";
					aplicarDanoAEnemigo(danoArrojadizo);
					return;
				} else {
					mensajeInventario = sel.getNombre() + " se lanza en COMBATE contra enemigos.";
					return;
				}
			}

			StringBuilder efecto = new StringBuilder("Usas " + sel.getNombre() + ": ");
			if (cura > 0) {
				int nuevaVida = Math.min(paco.getVida_total(), paco.getVida() + cura);
				paco.setVida(nuevaVida);
				efecto.append("+").append(cura).append(" PV ");
				agregarTextoFlotante(200, HUD_ALTO + 185, "+" + cura + " PV", new Color(95, 245, 130));
			}
			if (defExtra > 0) {
				bonoDefensaCombate += defExtra;
				ReglasDnD.calcularCASegura(paco, bonoDefensaCombate);
				efecto.append("+").append(defExtra).append(" CA ");
			}
			if (danoArrojadizo > 0 && estadoPrevioModal == EstadoJuego.COMBATE && enemigoActual != null) {
				efecto.append("y ").append(danoArrojadizo).append(" daño al enemigo");
				items.remove(cursorInventario);
				ajustarCursorInventario();
				estado = EstadoJuego.COMBATE;
				mensajeCombatePrincipal = efecto.toString();
				aplicarDanoAEnemigo(danoArrojadizo);
				return;
			}

			items.remove(cursorInventario);
			ajustarCursorInventario();
			mensajeInventario = efecto.toString();

			if (estadoPrevioModal == EstadoJuego.COMBATE && enemigoActual != null) {
				estado = EstadoJuego.COMBATE;
				mensajeCombatePrincipal = efecto.toString();
				mensajeCombateSecundario = "Te limpias el bigote mientras el enemigo prepara su golpe.";
				pasarTurnoAEnemigo();
			}
		}
	}

	private void tirarItemSeleccionado() {
		List<Item> items = paco.getInventario().getItems();
		if (items.isEmpty() || cursorInventario < 0 || cursorInventario >= items.size()) return;
		Item sel = items.get(cursorInventario);
		if (sel == paco.getArma_equipada()) paco.setArma_equipada(null);
		if (sel == paco.getArmadura_equipada()) paco.setArmadura_equipada(null);
		if (sel == paco.getEscudo_equipado()) paco.setEscudo_equipado(null);
		items.remove(cursorInventario);
		ReglasDnD.calcularCASegura(paco, bonoDefensaCombate);
		ajustarCursorInventario();
		mensajeInventario = "Has soltado " + sel.getNombre() + " entre los matorrales.";
	}

	private void ajustarCursorInventario() {
		int n = paco.getInventario().getItems().size();
		if (n == 0) {
			cursorInventario = 0;
		} else if (cursorInventario >= n) {
			cursorInventario = n - 1;
		}
	}

	// =========================================================================
	// RENDERIZADO (Graphics2D)
	// =========================================================================

	@Override
	protected void paintComponent(Graphics g) {
		super.paintComponent(g);
		Graphics2D g2 = (Graphics2D) g;
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

		if (shakeFrames > 0) {
			int sx = (shakeFrames % 2 == 0) ? 4 : -4;
			g2.translate(sx, 0);
		}

		switch (estado) {
			case MENU:
				dibujarMenu(g2);
				break;
			case CREAR_PERSONAJE:
				dibujarCreadorPersonaje(g2);
				break;
			case INTRO:
				dibujarIntro(g2);
				break;
			case JUGANDO:
				dibujarHUD(g2);
				dibujarMapaYEntidades(g2);
				dibujarTextosFlotantes(g2);
				dibujarLogInferior(g2);
				if (tiradaVisual.framesRestantes > 0) {
					dibujarOverlayDadoD20(g2, ANCHO - 260, HUD_ALTO + 16);
				}
				break;
			case COMBATE:
				dibujarHUD(g2);
				dibujarEscenaCombate(g2);
				dibujarTextosFlotantes(g2);
				dibujarLogInferior(g2);
				break;
			case INVENTARIO:
				dibujarHUD(g2);
				dibujarInventario(g2);
				dibujarLogInferior(g2);
				break;
			case FICHA_AYUDA:
				dibujarHUD(g2);
				dibujarFichaYAyuda(g2);
				dibujarLogInferior(g2);
				break;
			case VICTORIA:
				dibujarPantallaFinal(g2, true);
				break;
			case GAME_OVER:
				dibujarPantallaFinal(g2, false);
				break;
		}
	}

	private void dibujarMenu(Graphics2D g2) {
		g2.setColor(new Color(20, 26, 36));
		g2.fillRect(0, 0, ANCHO, ALTO);

		g2.setColor(new Color(255, 220, 120, 50));
		for (int i = 0; i < 26; i++) {
			int sx = (i * 137 + tickAnimacion / 3) % ANCHO;
			int sy = (i * 89) % ALTO;
			g2.fillOval(sx, sy, 4, 4);
		}

		dibujarCajaRPG(g2, 130, 70, 700, 550);

		g2.setFont(new Font("Serif", Font.BOLD, 46));
		g2.setColor(new Color(255, 205, 75));
		centrarTexto(g2, "LAS AVENTURAS DE PACO", ANCHO / 2, 155);

		g2.setFont(new Font("SansSerif", Font.ITALIC, 19));
		g2.setColor(new Color(185, 210, 235));
		centrarTexto(g2, "Rol D&D 2D de humor absurdo, 4 zonas, misiones y sartenes legendarias", ANCHO / 2, 195);

		dibujarDadoD20(g2, ANCHO / 2, 268, 36, (tickAnimacion / 12) % 20 + 1, false, false);

		g2.setFont(new Font("SansSerif", Font.BOLD, 22));
		for (int i = 0; i < opcionesMenu.length; i++) {
			int y = 365 + i * 56;
			boolean sel = (i == opcionMenu);
			if (sel) {
				g2.setColor(new Color(255, 200, 65, 45));
				g2.fillRoundRect(245, y - 32, 470, 42, 12, 12);
				g2.setColor(new Color(255, 205, 75));
				g2.drawRoundRect(245, y - 32, 470, 42, 12, 12);
			}
			g2.setColor(sel ? new Color(255, 225, 110) : new Color(210, 215, 225));
			centrarTexto(g2, (sel ? "▶  " : "   ") + opcionesMenu[i], ANCHO / 2, y - 4);
		}

		g2.setFont(new Font("SansSerif", Font.PLAIN, 14));
		g2.setColor(new Color(165, 175, 195));
		centrarTexto(g2, "WASD/Flechas mover | E interactuar | I inventario | H/C ficha y ayuda | ESC salir", ANCHO / 2, 575);
	}

	private void dibujarIntro(Graphics2D g2) {
		g2.setColor(new Color(18, 22, 32));
		g2.fillRect(0, 0, ANCHO, ALTO);
		dibujarCajaRPG(g2, 85, 65, ANCHO - 170, ALTO - 130);

		String[] lineas = paginasIntro[paginaIntro];

		g2.setFont(new Font("Serif", Font.BOLD, 28));
		g2.setColor(new Color(255, 205, 75));
		centrarTexto(g2, lineas[0], ANCHO / 2, 130);

		// Ilustracion central tematica por capitulo
		int cx = ANCHO / 2;
		int cy = 215;
		if (paginaIntro == 0) {
			// Tortilla de patata dorada
			g2.setColor(new Color(245, 195, 55));
			g2.fillOval(cx - 46, cy - 26, 92, 52);
			g2.setColor(new Color(210, 145, 30));
			g2.drawOval(cx - 46, cy - 26, 92, 52);
			g2.setFont(new Font("SansSerif", Font.BOLD, 12));
			g2.setColor(new Color(90, 50, 15));
			centrarTexto(g2, "CON CEBOLLA", cx, cy + 5);
		} else if (paginaIntro == 1) {
			dibujarDadoD20(g2, cx, cy, 34, 20, true, false);
		} else {
			dibujarSpritePaco(g2, cx - 16, cy - 16, paco != null ? paco.getClase() : TipoClase.GUERRERO);
		}

		g2.setFont(new Font("SansSerif", Font.PLAIN, 18));
		g2.setColor(new Color(235, 240, 248));
		for (int i = 1; i < lineas.length; i++) {
			centrarTexto(g2, lineas[i], ANCHO / 2, 290 + (i - 1) * 38);
		}

		// Indicador de pagina y controles
		g2.setFont(new Font("SansSerif", Font.BOLD, 15));
		g2.setColor(new Color(255, 215, 95));
		centrarTexto(g2, "Viñeta " + (paginaIntro + 1) + " de " + paginasIntro.length, ANCHO / 2, 525);

		g2.setFont(new Font("SansSerif", Font.PLAIN, 14));
		g2.setColor(new Color(165, 205, 240));
		String accion = (paginaIntro < paginasIntro.length - 1) ? "Siguiente viñeta" : "Comenzar aventura";
		centrarTexto(g2, "[ENTER / ESPACIO] " + accion + "     |     [ESC / S] Saltar prologo", ANCHO / 2, 565);
	}

	private void dibujarCreadorPersonaje(Graphics2D g2) {
		g2.setColor(new Color(22, 26, 36));
		g2.fillRect(0, 0, ANCHO, ALTO);
		dibujarCajaRPG(g2, 60, 40, ANCHO - 120, ALTO - 80);

		g2.setFont(new Font("Serif", Font.BOLD, 32));
		g2.setColor(new Color(255, 205, 75));
		centrarTexto(g2, "CREADOR DE PACO (D&D 5e CASTIZO)", ANCHO / 2, 92);

		TipoClase claseSel = TipoClase.values()[indiceClase];
		TipoArmadura armSel = TipoArmadura.values()[indiceArmadura];

		String[] etiquetas = {
			"Clase (Dado d" + claseSel.getDadoDeVida() + ")",
			"Armadura Inicial (base " + armSel.getArmor() + ")",
			"Fuerza (FUE)",
			"Destreza (DES)",
			"Constitucion (CON)",
			"Sabiduria (SAB)",
			"Inteligencia (INT)",
			"Carisma (CAR)",
			">>> CONTINUAR AL PROLOGO <<<"
		};

		int xIzq = 110;
		for (int i = 0; i < etiquetas.length; i++) {
			int y = 148 + i * 48;
			boolean sel = (i == cursorCreador);
			if (sel) {
				g2.setColor(new Color(255, 200, 70, 40));
				g2.fillRoundRect(xIzq - 14, y - 28, 490, 38, 10, 10);
			}
			g2.setFont(new Font("SansSerif", sel ? Font.BOLD : Font.PLAIN, 18));
			g2.setColor(sel ? new Color(255, 225, 110) : Color.WHITE);

			if (i == 0) {
				g2.drawString(etiquetas[i] + ":  ◄ " + claseSel.name() + " ►", xIzq, y);
			} else if (i == 1) {
				g2.drawString(etiquetas[i] + ":  ◄ " + armSel.name() + " ►", xIzq, y);
			} else if (i >= 2 && i <= 7) {
				int val = statsCreador[i - 2];
				int mod = Math.floorDiv(val - 10, 2);
				g2.drawString(String.format("%-20s  ◄ %2d ►   (Mod %s)", etiquetas[i], val, ReglasDnD.formatearMod(mod)), xIzq, y);
			} else {
				g2.setColor(sel ? new Color(115, 255, 145) : new Color(130, 210, 150));
				g2.drawString(etiquetas[i], xIzq + 70, y + 6);
			}
		}

		dibujarCajaRPG(g2, 630, 130, 240, 390);
		g2.setFont(new Font("SansSerif", Font.BOLD, 18));
		g2.setColor(new Color(255, 205, 75));
		g2.drawString("VISTA PREVIA", 685, 165);

		dibujarSpritePaco(g2, 728, 195, claseSel);

		int modCon = Math.floorDiv(statsCreador[2] - 10, 2);
		int modDes = Math.floorDiv(statsCreador[1] - 10, 2);
		int pvPrev = Math.max(6, claseSel.getDadoDeVida() + modCon);
		int caPrev = (armSel == TipoArmadura.SINARM || armSel == TipoArmadura.ESCUDO) ? 10 + modDes
				: (armSel == TipoArmadura.ARMLIGERA ? armSel.getArmor() + modDes
				: (armSel == TipoArmadura.ARMMEDIANA ? armSel.getArmor() + Math.min(2, modDes) : armSel.getArmor()));

		g2.setFont(new Font("SansSerif", Font.PLAIN, 16));
		g2.setColor(Color.WHITE);
		g2.drawString("Puntos libres: " + puntosLibres, 655, 280);
		g2.drawString("Dado de Golpe: d" + claseSel.getDadoDeVida(), 655, 312);
		g2.drawString("Vida Inicial: " + pvPrev + " PV", 655, 344);
		g2.drawString("CA Estimada: " + caPrev, 655, 376);
		g2.drawString("Peso Maximo: " + (statsCreador[0] * 15) + " kg", 655, 408);

		g2.setFont(new Font("SansSerif", Font.PLAIN, 13));
		g2.setColor(new Color(175, 190, 210));
		g2.drawString("Arriba/Abajo: elegir campo", 655, 462);
		g2.drawString("Izq/Der: cambiar / +/- stat", 655, 482);
		g2.drawString("ENTER: empezar | ESC: menu", 655, 502);
	}

	private void dibujarHUD(Graphics2D g2) {
		g2.setColor(new Color(24, 28, 38));
		g2.fillRect(0, 0, ANCHO, HUD_ALTO);
		g2.setColor(new Color(210, 170, 75));
		g2.drawLine(0, HUD_ALTO - 1, ANCHO, HUD_ALTO - 1);

		if (paco == null) return;

		g2.setFont(new Font("SansSerif", Font.BOLD, 16));
		g2.setColor(new Color(255, 215, 95));
		g2.drawString(paco.getNombre() + " " + paco.getApellido() + " | " + paco.getClase() + " Nv." + paco.getNivel(), 14, 24);

		int bx = 14, by = 34, bw = 200, bh = 20;
		g2.setColor(new Color(65, 25, 25));
		g2.fillRoundRect(bx, by, bw, bh, 8, 8);
		double ratio = paco.getVida_total() > 0 ? (double) paco.getVida() / paco.getVida_total() : 0;
		g2.setColor(ratio > 0.35 ? new Color(60, 195, 95) : new Color(220, 65, 65));
		g2.fillRoundRect(bx, by, (int) (bw * Math.max(0, Math.min(1, ratio))), bh, 8, 8);
		g2.setColor(Color.WHITE);
		g2.drawRoundRect(bx, by, bw, bh, 8, 8);
		g2.setFont(new Font("SansSerif", Font.BOLD, 12));
		g2.drawString("PV: " + paco.getVida() + " / " + paco.getVida_total(), bx + 60, by + 15);

		g2.setFont(new Font("SansSerif", Font.BOLD, 14));
		g2.setColor(new Color(110, 200, 255));
		g2.drawString("CA: " + paco.getArmor(), 228, 49);
		g2.setColor(new Color(215, 190, 255));
		g2.drawString("XP: " + xpActual + "/" + xpSiguienteNivel, 292, 49);

		Estadisticas e = paco.getEst();
		g2.setFont(new Font("Monospaced", Font.BOLD, 12));
		g2.setColor(new Color(225, 230, 240));
		String lineaStats = String.format("FUE:%2d(%s) DES:%2d(%s) CON:%2d(%s) SAB:%2d(%s) INT:%2d(%s) CAR:%2d(%s)",
				e.getFuerza(), ReglasDnD.formatearMod(e.calcularmodfuerz()),
				e.getDestreza(), ReglasDnD.formatearMod(e.calcularmoddest()),
				e.getConstitucion(), ReglasDnD.formatearMod(e.calcularmodconsti()),
				e.getSabiduria(), ReglasDnD.formatearMod(e.calcularmodsabi()),
				e.getInteligencia(), ReglasDnD.formatearMod(e.calcularmodinte()),
				e.getCarisma(), ReglasDnD.formatearMod(e.calcularmodcari()));
		g2.drawString(lineaStats, 14, 78);

		String armaTxt = paco.getArma_equipada() != null ? paco.getArma_equipada().getNombre() : "A puño limpio";
		String armTxt = paco.getArmadura_equipada() != null ? paco.getArmadura_equipada().getNombre() : "Bata de casa";
		String escTxt = paco.getEscudo_equipado() != null ? paco.getEscudo_equipado().getNombre() : "Ninguno";

		g2.setFont(new Font("SansSerif", Font.PLAIN, 12));
		g2.setColor(new Color(255, 220, 140));
		g2.drawString("Arma: " + armaTxt, 430, 22);
		g2.setColor(new Color(165, 220, 255));
		g2.drawString("Armadura: " + armTxt + " | Escudo: " + escTxt, 430, 42);
		g2.setColor(new Color(165, 235, 175));
		g2.drawString(nombresZonas[zonaActual] + "   [H/C: Ficha y Misiones]", 430, 60);
	}

	private void dibujarMapaYEntidades(Graphics2D g2) {
		int[][] mapa = mapas[zonaActual];
		boolean esBodega = (zonaActual == 2);
		boolean esPueblo = (zonaActual == 0);

		for (int f = 0; f < FILAS; f++) {
			for (int c = 0; c < COLS; c++) {
				int x = c * TILE;
				int y = HUD_ALTO + f * TILE;
				int tile = mapa[f][c];

				// Suelo base segun bioma de la zona
				if (esBodega) {
					g2.setColor((f + c) % 2 == 0 ? new Color(56, 54, 64) : new Color(50, 48, 58));
				} else if (esPueblo) {
					g2.setColor((f + c) % 2 == 0 ? new Color(82, 128, 72) : new Color(75, 120, 66));
				} else {
					g2.setColor((f + c) % 2 == 0 ? new Color(60, 116, 58) : new Color(54, 108, 53));
				}
				g2.fillRect(x, y, TILE, TILE);

				if (tile == CAMINO) {
					g2.setColor(esBodega ? new Color(96, 82, 74) : new Color(156, 126, 86));
					g2.fillRect(x, y, TILE, TILE);
					g2.setColor(esBodega ? new Color(78, 66, 60) : new Color(138, 108, 72));
					g2.fillOval(x + 10, y + 14, 6, 4);
					g2.fillOval(x + 30, y + 32, 5, 4);
				} else if (tile == ARBOL) {
					if (esBodega) {
						// Barril gigante de vino
						g2.setColor(new Color(125, 78, 42));
						g2.fillRoundRect(x + 8, y + 6, 32, 36, 12, 12);
						g2.setColor(new Color(70, 75, 85));
						g2.fillRect(x + 8, y + 14, 32, 3);
						g2.fillRect(x + 8, y + 30, 32, 3);
					} else {
						g2.setColor(new Color(92, 60, 38));
						g2.fillRect(x + 19, y + 28, 10, 16);
						g2.setColor(new Color(32, 86, 42));
						g2.fillPolygon(new int[] { x + 24, x + 6, x + 42 }, new int[] { y + 4, y + 32, y + 32 }, 3);
						g2.setColor(new Color(44, 112, 54));
						g2.fillPolygon(new int[] { x + 24, x + 10, x + 38 }, new int[] { y + 10, y + 26, y + 26 }, 3);
					}
				} else if (tile == ROCA) {
					if (esBodega) {
						g2.setColor(new Color(78, 82, 94));
						g2.fillRect(x + 2, y + 2, TILE - 4, TILE - 4);
						g2.setColor(new Color(105, 110, 124));
						g2.drawRect(x + 4, y + 4, TILE - 8, TILE - 8);
					} else {
						g2.setColor(new Color(98, 104, 114));
						g2.fillRoundRect(x + 4, y + 8, 40, 34, 14, 14);
						g2.setColor(new Color(130, 138, 150));
						g2.fillRoundRect(x + 8, y + 10, 24, 14, 8, 8);
					}
				} else if (tile == AGUA) {
					g2.setColor(esBodega ? new Color(115, 32, 54) : new Color(42, 118, 185));
					g2.fillRect(x, y, TILE, TILE);
					g2.setColor(esBodega ? new Color(175, 65, 90, 140) : new Color(105, 185, 240, 140));
					int ola = (tickAnimacion / 10 + c) % 10;
					g2.drawLine(x + 6 + ola, y + 16, x + 22 + ola, y + 16);
					g2.drawLine(x + 14 - ola / 2, y + 34, x + 34 - ola / 2, y + 34);
				} else if (tile == HOGUERA) {
					g2.setColor(new Color(110, 72, 42));
					g2.fillRect(x + 12, y + 30, 24, 6);
					g2.fillRect(x + 16, y + 26, 16, 12);
					int llama = (tickAnimacion / 5) % 4;
					g2.setColor(new Color(255, 110, 30));
					g2.fillOval(x + 14, y + 12 - llama, 20, 22);
					g2.setColor(new Color(255, 220, 70));
					g2.fillOval(x + 18, y + 18 - llama / 2, 12, 14);
				} else if (tile == MONOLITO) {
					if (esPueblo) {
						// Tablon de anuncios de madera
						g2.setColor(new Color(125, 80, 42));
						g2.fillRect(x + 10, y + 26, 6, 18);
						g2.fillRect(x + 32, y + 26, 6, 18);
						g2.setColor(new Color(175, 125, 70));
						g2.fillRoundRect(x + 6, y + 6, 36, 24, 4, 4);
						g2.setColor(new Color(245, 235, 205));
						g2.fillRect(x + 11, y + 10, 10, 14);
						g2.fillRect(x + 25, y + 12, 11, 12);
					} else {
						g2.setColor(new Color(135, 142, 158));
						g2.fillRoundRect(x + 11, y + 6, 26, 38, 6, 6);
						g2.setColor(monolitoResuelto ? new Color(100, 255, 155) : new Color(110, 205, 255));
						g2.setFont(new Font("Serif", Font.BOLD, 16));
						g2.drawString("?", x + 20, y + 30);
					}
				}
			}
		}

		// Indicadores claros de salidas entre las 4 zonas
		g2.setFont(new Font("SansSerif", Font.BOLD, 13));
		g2.setColor(new Color(255, 235, 120));
		if (zonaActual == 0) {
			g2.drawString("BOSQUE ►", ANCHO - 82, HUD_ALTO + 5 * TILE + 28);
			g2.drawString("▼ BODEGA", 8 * TILE + 26, HUD_ALTO + MAPA_ALTO - 8);
		} else if (zonaActual == 1) {
			g2.drawString("◄ PLAZA", 8, HUD_ALTO + 5 * TILE + 28);
			g2.drawString("JEFE ►", ANCHO - 64, HUD_ALTO + 5 * TILE + 28);
		} else if (zonaActual == 2) {
			g2.drawString("▲ PLAZA", 8 * TILE + 34, HUD_ALTO + 18);
		} else if (zonaActual == 3) {
			g2.drawString("◄ BOSQUE", 8, HUD_ALTO + 5 * TILE + 28);
		}

		// Trampas detectadas y Puertas
		for (EventoMapa2D ev : eventosMapa) {
			if (ev.zona != zonaActual || ev.resuelto || !ev.detectado) continue;
			int x = ev.col * TILE;
			int y = HUD_ALTO + ev.fila * TILE;
			if (ev.tipo.equals("PUERTA")) {
				g2.setColor(new Color(145, 85, 38));
				g2.fillRect(x + 4, y + 4, TILE - 8, TILE - 8);
				g2.setColor(new Color(255, 205, 75));
				g2.drawRect(x + 4, y + 4, TILE - 8, TILE - 8);
				g2.fillOval(x + 30, y + 22, 6, 6);
				g2.setFont(new Font("SansSerif", Font.BOLD, 10));
				g2.drawString("[E]", x + 15, y + 27);
			} else if (ev.tipo.equals("TRAMPA")) {
				g2.setColor(new Color(235, 75, 75, 190));
				g2.drawOval(x + 10, y + 10, 28, 28);
				g2.setFont(new Font("SansSerif", Font.BOLD, 12));
				g2.drawString("!", x + 22, y + 29);
			}
		}

		// Cofres
		for (Cofre2D cofre : cofres) {
			if (cofre.zona != zonaActual) continue;
			int x = cofre.col * TILE + 8;
			int y = HUD_ALTO + cofre.fila * TILE + 12;
			g2.setColor(cofre.abierto ? new Color(90, 72, 55) : (cofre.esMeme ? new Color(215, 160, 35) : new Color(150, 94, 42)));
			g2.fillRoundRect(x, y, 32, 24, 6, 6);
			g2.setColor(ReglasDnD.colorPorRareza(cofre.rareza));
			g2.drawRoundRect(x, y, 32, 24, 6, 6);
			g2.fillRect(x + 13, y + 9, 6, 7);
		}

		// NPCs
		for (Npc2D npc : npcs) {
			if (npc.zona != zonaActual) continue;
			dibujarSpriteNPC(g2, npc.col * TILE + 8, HUD_ALTO + npc.fila * TILE + 8, npc);
		}

		// Enemigos (con barra de vida al acercarse)
		for (Enemigo2D en : enemigos) {
			if (en.derrotado || en.zona != zonaActual) continue;
			dibujarSpriteEnemigo(g2, (int) en.x, HUD_ALTO + (int) en.y, en, true);
		}

		// Paco
		int bob = (movArriba || movAbajo || movIzquierda || movDerecha) ? (int) (Math.sin(tickAnimacion * 0.35) * 2) : 0;
		dibujarSpritePaco(g2, (int) jugadorX, HUD_ALTO + (int) jugadorY + bob, paco.getClase());
	}

	private void dibujarSpriteNPC(Graphics2D g2, int x, int y, Npc2D npc) {
		g2.setColor(new Color(0, 0, 0, 90));
		g2.fillOval(x + 4, y + 26, 24, 8);
		g2.setColor(npc.colorRopa);
		g2.fillRoundRect(x + 5, y + 12, 22, 18, 6, 6);
		g2.setColor(new Color(245, 208, 175));
		g2.fillOval(x + 7, y + 1, 18, 16);
		if (npc.tieneBigote) {
			g2.setColor(new Color(85, 65, 55));
			g2.fillRect(x + 11, y + 11, 10, 3);
		}
		g2.setColor(Color.BLACK);
		g2.fillOval(x + 11, y + 6, 3, 3);
		g2.fillOval(x + 18, y + 6, 3, 3);

		// Bocadillo de interaccion sobre el NPC
		g2.setFont(new Font("SansSerif", Font.BOLD, 10));
		g2.setColor(new Color(130, 235, 255));
		g2.drawString(npc.nombre.split(" ")[0], x - 2, y - 5);
	}

	private void dibujarSpritePaco(Graphics2D g2, int x, int y, TipoClase clase) {
		g2.setColor(new Color(0, 0, 0, 90));
		g2.fillOval(x + 4, y + 26, 24, 8);
		g2.setColor(ReglasDnD.colorPorClase(clase));
		g2.fillRoundRect(x + 5, y + 12, 22, 18, 6, 6);
		g2.setColor(new Color(245, 208, 175));
		g2.fillOval(x + 7, y + 1, 18, 16);
		g2.setColor(new Color(65, 40, 25));
		g2.fillRect(x + 11, y + 11, 10, 3);
		g2.setColor(Color.BLACK);
		g2.fillOval(x + 11, y + 6, 3, 3);
		g2.fillOval(x + 18, y + 6, 3, 3);
		if (paco != null && paco.getArma_equipada() != null) {
			g2.setColor(ReglasDnD.colorPorRareza(paco.getArma_equipada().getRareza()));
			g2.fillRect(x + 27, y + 8, 4, 16);
		}
	}

	private void dibujarSpriteEnemigo(Graphics2D g2, int x, int y, Enemigo2D en, boolean mostrarBarraCercana) {
		int bob = (int) (Math.sin(tickAnimacion * 0.18 + x) * 2);
		int tam = en.esJefe ? 42 : 34;

		g2.setColor(new Color(0, 0, 0, 95));
		g2.fillOval(x + 2, y + tam - 6, tam - 4, 9);

		g2.setColor(en.colorPrincipal);
		g2.fillRoundRect(x, y + bob, tam, tam - 4, 12, 12);

		g2.setColor(Color.WHITE);
		g2.fillOval(x + 7, y + 8 + bob, 7, 7);
		g2.fillOval(x + tam - 14, y + 8 + bob, 7, 7);
		g2.setColor(Color.RED);
		g2.fillOval(x + 9, y + 10 + bob, 3, 3);
		g2.fillOval(x + tam - 12, y + 10 + bob, 3, 3);

		if (en.esJefe) {
			g2.setColor(new Color(255, 215, 55));
			g2.fillPolygon(
					new int[] { x + 6, x + 12, x + 21, x + 30, x + 36, x + 36, x + 6 },
					new int[] { y + bob, y - 9 + bob, y - 2 + bob, y - 9 + bob, y + bob, y + 5 + bob, y + 5 + bob },
					7);
		}

		// Barra de vida y etiqueta en mapa al acercarse
		if (mostrarBarraCercana) {
			double dist = Math.hypot((jugadorX + 16) - (en.x + 18), (jugadorY + 16) - (en.y + 18));
			if (dist < TILE * 4.5 || en.esJefe) {
				int bw = 42;
				int bx = x + (tam - bw) / 2;
				int by = y - 14 + bob;
				g2.setColor(new Color(45, 18, 18));
				g2.fillRect(bx, by, bw, 5);
				g2.setColor(new Color(230, 70, 70));
				g2.fillRect(bx, by, (int) (bw * ((double) en.vida / en.vidaMax)), 5);
				g2.setColor(Color.WHITE);
				g2.drawRect(bx, by, bw, 5);

				g2.setFont(new Font("SansSerif", Font.BOLD, 10));
				g2.setColor(en.enAlerta ? new Color(255, 120, 100) : (en.esJefe ? new Color(255, 215, 75) : Color.WHITE));
				String tag = (en.enAlerta && !en.esJefe ? "!" : "") + (en.esJefe ? "JEFE" : en.tipoVisual);
				g2.drawString(tag, bx, by - 2);
			}
		}
	}

	private void dibujarEscenaCombate(Graphics2D g2) {
		g2.setColor(new Color(28, 34, 48));
		g2.fillRect(0, HUD_ALTO, ANCHO, MAPA_ALTO);

		g2.setColor(new Color(48, 72, 54));
		g2.fillOval(90, HUD_ALTO + 245, 240, 70);
		g2.fillOval(610, HUD_ALTO + 170, 250, 75);

		dibujarCajaRPG(g2, 70, HUD_ALTO + 35, 310, 95);
		g2.setFont(new Font("SansSerif", Font.BOLD, 18));
		g2.setColor(new Color(255, 215, 95));
		g2.drawString(paco.getNombre() + " " + paco.getApellido(), 90, HUD_ALTO + 65);
		g2.setFont(new Font("SansSerif", Font.PLAIN, 14));
		g2.setColor(Color.WHITE);
		g2.drawString("PV: " + paco.getVida() + "/" + paco.getVida_total() + "  |  CA: " + paco.getArmor()
				+ (bonoDefensaCombate > 0 ? " (+" + bonoDefensaCombate + ")" : ""), 90, HUD_ALTO + 90);
		g2.drawString("Turno: " + turnoCombate + (turnoJugador ? " (TU TURNO)" : " (ENEMIGO)"), 90, HUD_ALTO + 112);

		Graphics2D gPaco = (Graphics2D) g2.create();
		gPaco.translate(185, HUD_ALTO + 200);
		gPaco.scale(2.2, 2.2);
		dibujarSpritePaco(gPaco, 0, 0, paco.getClase());
		gPaco.dispose();

		if (enemigoActual != null) {
			dibujarCajaRPG(g2, 550, HUD_ALTO + 35, 355, 105);
			g2.setFont(new Font("SansSerif", Font.BOLD, 17));
			g2.setColor(enemigoActual.esJefe ? new Color(255, 195, 70) : new Color(255, 125, 125));
			g2.drawString(enemigoActual.nombre, 570, HUD_ALTO + 63);

			int ebx = 570, eby = HUD_ALTO + 75, ebw = 230, ebh = 18;
			g2.setColor(new Color(65, 25, 25));
			g2.fillRoundRect(ebx, eby, ebw, ebh, 8, 8);
			double er = (double) enemigoActual.vida / enemigoActual.vidaMax;
			g2.setColor(new Color(220, 75, 75));
			g2.fillRoundRect(ebx, eby, (int) (ebw * Math.max(0, er)), ebh, 8, 8);
			g2.setColor(Color.WHITE);
			g2.drawRoundRect(ebx, eby, ebw, ebh, 8, 8);
			g2.setFont(new Font("SansSerif", Font.BOLD, 12));
			g2.drawString(enemigoActual.vida + " / " + enemigoActual.vidaMax + " PV", ebx + 80, eby + 14);
			g2.drawString("CA " + enemigoActual.ca, ebx + 245, eby + 14);

			g2.setFont(new Font("SansSerif", Font.PLAIN, 12));
			g2.setColor(new Color(205, 210, 225));
			g2.drawString("Ataque +" + enemigoActual.bonoAtaque + " | Daño 1d" + enemigoActual.dadoDano + "+" + enemigoActual.bonoDano, 570, HUD_ALTO + 118);

			Graphics2D gEn = (Graphics2D) g2.create();
			gEn.translate(700, HUD_ALTO + 150);
			gEn.scale(2.0, 2.0);
			dibujarSpriteEnemigo(gEn, 0, 0, enemigoActual, false);
			gEn.dispose();
		}

		dibujarOverlayDadoD20(g2, 360, HUD_ALTO + 170);

		dibujarCajaRPG(g2, 40, HUD_ALTO + 345, 520, 165);
		g2.setFont(new Font("SansSerif", Font.BOLD, 15));
		g2.setColor(new Color(255, 225, 130));
		g2.drawString(recortar(mensajeCombatePrincipal, 62), 58, HUD_ALTO + 382);
		g2.setFont(new Font("SansSerif", Font.PLAIN, 14));
		g2.setColor(Color.WHITE);
		g2.drawString(recortar(mensajeCombateSecundario, 66), 58, HUD_ALTO + 414);
		g2.setColor(new Color(160, 180, 205));
		g2.setFont(new Font("SansSerif", Font.PLAIN, 12));
		g2.drawString("Nat 20 = Critico (x2) | Nat 1 = Pifia | [H/C] Ver Ficha | Cada 3 turnos: Salvacion!", 58, HUD_ALTO + 485);

		dibujarCajaRPG(g2, 580, HUD_ALTO + 345, 340, 165);
		String nombreTecnica = ReglasDnD.esLanzadorDeConjuros(paco.getClase())
				? "2. Conjuro: Rayo de la Siesta"
				: "2. Mandoble Castizo (-2/+1d6)";
		if (cooldownTecnica > 0) nombreTecnica += " [CD:" + cooldownTecnica + "]";

		String[] acciones = {
			"1. Atacar (" + (paco.getArma_equipada() != null ? paco.getArma_equipada().getNombre() : "Puño") + ")",
			nombreTecnica,
			"3. Mochila (Pociones / Equipo)",
			"4. Huir por Patas (DES vs 12)"
		};

		g2.setFont(new Font("SansSerif", Font.BOLD, 15));
		for (int i = 0; i < acciones.length; i++) {
			int y = HUD_ALTO + 378 + i * 33;
			boolean sel = (i == opcionCombate && turnoJugador);
			if (sel) {
				g2.setColor(new Color(255, 200, 70, 50));
				g2.fillRoundRect(592, y - 20, 316, 26, 8, 8);
			}
			g2.setColor(!turnoJugador ? Color.GRAY : (sel ? new Color(255, 225, 110) : Color.WHITE));
			g2.drawString((sel ? "▶ " : "  ") + recortar(acciones[i], 34), 600, y);
		}
	}

	private void dibujarInventario(Graphics2D g2) {
		g2.setColor(new Color(22, 26, 36));
		g2.fillRect(0, HUD_ALTO, ANCHO, MAPA_ALTO);
		dibujarCajaRPG(g2, 35, HUD_ALTO + 20, ANCHO - 70, MAPA_ALTO - 40);

		List<Item> items = paco.getInventario().getItems();
		g2.setFont(new Font("Serif", Font.BOLD, 26));
		g2.setColor(new Color(255, 205, 75));
		g2.drawString("MOCHILA DE PACO", 60, HUD_ALTO + 58);

		g2.setFont(new Font("SansSerif", Font.PLAIN, 14));
		g2.setColor(new Color(185, 205, 225));
		String cap = String.format("Huecos: %d/10  |  Peso: %.1f / %d kg",
				items.size(), paco.getInventario().getPesoActual(), paco.getPeso_max());
		g2.drawString(cap, 340, HUD_ALTO + 56);

		if (items.isEmpty()) {
			g2.setFont(new Font("SansSerif", Font.ITALIC, 18));
			g2.setColor(new Color(170, 175, 185));
			g2.drawString("Tu inventario esta vacio. ¡Ve a abrir cofres!", 70, HUD_ALTO + 130);
		} else {
			for (int i = 0; i < items.size(); i++) {
				Item it = items.get(i);
				int y = HUD_ALTO + 98 + i * 34;
				boolean sel = (i == cursorInventario);
				if (sel) {
					g2.setColor(new Color(255, 200, 75, 45));
					g2.fillRoundRect(56, y - 22, 540, 30, 8, 8);
				}

				boolean equipado = (it == paco.getArma_equipada()
						|| it == paco.getArmadura_equipada()
						|| it == paco.getEscudo_equipado());

				g2.setFont(new Font("SansSerif", sel ? Font.BOLD : Font.PLAIN, 15));
				g2.setColor(ReglasDnD.colorPorRareza(it.getRareza()));
				String prefijo = (sel ? "▶ " : "  ") + (equipado ? "[EQ] " : "");
				g2.drawString(prefijo + it.getNombre(), 64, y);

				g2.setFont(new Font("SansSerif", Font.PLAIN, 12));
				g2.setColor(new Color(190, 200, 215));
				g2.drawString(ReglasDnD.descripcionCortaItem(it), 370, y);
			}
		}

		dibujarCajaRPG(g2, 620, HUD_ALTO + 75, 280, 320);
		g2.setFont(new Font("SansSerif", Font.BOLD, 16));
		g2.setColor(new Color(255, 205, 75));
		g2.drawString("EQUIPO ACTUAL", 685, HUD_ALTO + 108);

		g2.setFont(new Font("SansSerif", Font.PLAIN, 14));
		g2.setColor(Color.WHITE);
		g2.drawString("Arma:", 638, HUD_ALTO + 145);
		g2.setColor(new Color(255, 220, 125));
		g2.drawString(recortar(paco.getArma_equipada() != null ? paco.getArma_equipada().getNombre() : "Ninguna (puño)", 28), 638, HUD_ALTO + 167);

		g2.setColor(Color.WHITE);
		g2.drawString("Armadura:", 638, HUD_ALTO + 207);
		g2.setColor(new Color(140, 215, 255));
		g2.drawString(recortar(paco.getArmadura_equipada() != null ? paco.getArmadura_equipada().getNombre() : "Ninguna", 28), 638, HUD_ALTO + 229);

		g2.setColor(Color.WHITE);
		g2.drawString("Escudo:", 638, HUD_ALTO + 269);
		g2.setColor(new Color(140, 245, 175));
		g2.drawString(recortar(paco.getEscudo_equipado() != null ? paco.getEscudo_equipado().getNombre() : "Ninguno", 28), 638, HUD_ALTO + 291);

		g2.setColor(Color.WHITE);
		g2.drawString("CA Total: " + paco.getArmor() + "  |  PV: " + paco.getVida() + "/" + paco.getVida_total(), 638, HUD_ALTO + 350);

		g2.setFont(new Font("SansSerif", Font.BOLD, 14));
		g2.setColor(new Color(145, 240, 175));
		g2.drawString(recortar(mensajeInventario, 95), 60, HUD_ALTO + MAPA_ALTO - 44);
	}

	private void dibujarFichaYAyuda(Graphics2D g2) {
		g2.setColor(new Color(20, 24, 34));
		g2.fillRect(0, HUD_ALTO, ANCHO, MAPA_ALTO);
		dibujarCajaRPG(g2, 30, HUD_ALTO + 16, ANCHO - 60, MAPA_ALTO - 32);

		if (paco == null) return;

		g2.setFont(new Font("Serif", Font.BOLD, 25));
		g2.setColor(new Color(255, 205, 75));
		g2.drawString("FICHA DE PERSONAJE, MISIONES Y CONTROLES", 55, HUD_ALTO + 52);

		// Columna 1: Estadisticas y derivadas D&D
		dibujarCajaRPG(g2, 50, HUD_ALTO + 72, 270, 385);
		g2.setFont(new Font("SansSerif", Font.BOLD, 16));
		g2.setColor(new Color(130, 215, 255));
		g2.drawString("ATRIBUTOS D&D", 68, HUD_ALTO + 100);

		Estadisticas e = paco.getEst();
		String[] filasStats = {
			"Fuerza (FUE):       " + e.getFuerza() + " (" + ReglasDnD.formatearMod(e.calcularmodfuerz()) + ")",
			"Destreza (DES):     " + e.getDestreza() + " (" + ReglasDnD.formatearMod(e.calcularmoddest()) + ")",
			"Constitucion (CON): " + e.getConstitucion() + " (" + ReglasDnD.formatearMod(e.calcularmodconsti()) + ")",
			"Sabiduria (SAB):    " + e.getSabiduria() + " (" + ReglasDnD.formatearMod(e.calcularmodsabi()) + ")",
			"Inteligencia (INT): " + e.getInteligencia() + " (" + ReglasDnD.formatearMod(e.calcularmodinte()) + ")",
			"Carisma (CAR):      " + e.getCarisma() + " (" + ReglasDnD.formatearMod(e.calcularmodcari()) + ")"
		};

		g2.setFont(new Font("Monospaced", Font.PLAIN, 13));
		g2.setColor(Color.WHITE);
		for (int i = 0; i < filasStats.length; i++) {
			g2.drawString(filasStats[i], 68, HUD_ALTO + 132 + i * 26);
		}

		g2.setFont(new Font("SansSerif", Font.PLAIN, 13));
		g2.setColor(new Color(255, 225, 135));
		g2.drawString("Dado de Golpe: d" + paco.getClase().getDadoDeVida(), 68, HUD_ALTO + 310);
		g2.drawString("Competencia: +" + ReglasDnD.bonificadorCompetencia(paco.getNivel())
				+ " (" + ReglasDnD.nombreAtributoPrincipal(paco) + ")", 68, HUD_ALTO + 334);
		g2.drawString(String.format("Carga: %.1f / %d kg",
				paco.getInventario().getPesoActual(), paco.getPeso_max()), 68, HUD_ALTO + 358);
		g2.drawString("Enemigos vencidos: " + enemigosDerrotados, 68, HUD_ALTO + 382);

		// Columna 2: Misiones / Encargos
		dibujarCajaRPG(g2, 338, HUD_ALTO + 72, 295, 385);
		g2.setFont(new Font("SansSerif", Font.BOLD, 16));
		g2.setColor(new Color(255, 205, 75));
		g2.drawString("DIARIO DE ENCARGOS", 356, HUD_ALTO + 100);

		String estTupper = (misionTupperEstado == 0) ? "Sin aceptar (Habla con Manolo)"
				: (misionTupperEstado == 1) ? "Activa: Busca en Bodega (Sur)"
				: (misionTupperEstado == 2) ? "¡Conseguido! Entrega a Manolo"
				: "COMPLETADA";
		String estVecina = (misionVecinaEstado == 0) ? "Sin aceptar (Habla con Angustias)"
				: (misionVecinaEstado == 1) ? "Activa: " + enemigosDerrotados + "/3 derrotados"
				: "COMPLETADA";

		g2.setFont(new Font("SansSerif", Font.BOLD, 13));
		g2.setColor(new Color(145, 240, 175));
		g2.drawString("1. El Tupper de Tortilla:", 356, HUD_ALTO + 135);
		g2.setFont(new Font("SansSerif", Font.PLAIN, 13));
		g2.setColor(Color.WHITE);
		g2.drawString(estTupper, 356, HUD_ALTO + 156);

		g2.setFont(new Font("SansSerif", Font.BOLD, 13));
		g2.setColor(new Color(145, 240, 175));
		g2.drawString("2. Limpieza del Barrio:", 356, HUD_ALTO + 195);
		g2.setFont(new Font("SansSerif", Font.PLAIN, 13));
		g2.setColor(Color.WHITE);
		g2.drawString(estVecina, 356, HUD_ALTO + 216);

		g2.setFont(new Font("SansSerif", Font.BOLD, 13));
		g2.setColor(new Color(255, 195, 85));
		g2.drawString("3. Objetivo Principal:", 356, HUD_ALTO + 255);
		g2.setFont(new Font("SansSerif", Font.PLAIN, 13));
		g2.setColor(Color.WHITE);
		g2.drawString("Cruza el Bosque (Este) y vence", 356, HUD_ALTO + 276);
		g2.drawString("a Don Dragon de la Comunidad.", 356, HUD_ALTO + 296);

		// Columna 3: Controles y reglas rapidas
		dibujarCajaRPG(g2, 650, HUD_ALTO + 72, 260, 385);
		g2.setFont(new Font("SansSerif", Font.BOLD, 16));
		g2.setColor(new Color(130, 215, 255));
		g2.drawString("CONTROLES RAPIDOS", 668, HUD_ALTO + 100);

		String[] controles = {
			"WASD / Flechas: Moverse",
			"E / Espacio: Hablar / Cofres",
			"I: Abrir Mochila / Equipo",
			"H / C: Abrir/Cerrar esta Ficha",
			"1-4 (Combate): Elegir accion",
			"ESC: Huir / Volver / Menu",
			"",
			"REGLAS D&D CASTIZAS:",
			"• d20 = 20: Critico (x2 daño)",
			"• d20 = 1: Pifia comica",
			"• Hogueras: Curan 100% PV"
		};

		g2.setFont(new Font("SansSerif", Font.PLAIN, 13));
		g2.setColor(Color.WHITE);
		for (int i = 0; i < controles.length; i++) {
			if (controles[i].startsWith("REGLAS")) {
				g2.setColor(new Color(255, 205, 75));
			}
			g2.drawString(controles[i], 668, HUD_ALTO + 132 + i * 26);
		}

		g2.setFont(new Font("SansSerif", Font.BOLD, 14));
		g2.setColor(new Color(145, 240, 175));
		centrarTexto(g2, "Pulsa [H], [C], [ENTER] o [ESC] para volver", ANCHO / 2, HUD_ALTO + MAPA_ALTO - 26);
	}

	private void dibujarTextosFlotantes(Graphics2D g2) {
		g2.setFont(new Font("SansSerif", Font.BOLD, 14));
		for (TextoFlotante tf : textosFlotantes) {
			g2.setColor(Color.BLACK);
			g2.drawString(tf.texto, (int) tf.x + 1, (int) tf.y + 1);
			g2.setColor(tf.color);
			g2.drawString(tf.texto, (int) tf.x, (int) tf.y);
		}
	}

	private void dibujarOverlayDadoD20(Graphics2D g2, int x, int y) {
		dibujarCajaRPG(g2, x, y, 240, 138);
		int valorMostrado = tiradaVisual.framesGiro > 0 ? ReglasDnD.tirarD20() : (tiradaVisual.d20 > 0 ? tiradaVisual.d20 : 20);
		boolean crit = tiradaVisual.framesGiro == 0 && tiradaVisual.critico;
		boolean pifia = tiradaVisual.framesGiro == 0 && tiradaVisual.pifia;

		dibujarDadoD20(g2, x + 46, y + 66, 30, valorMostrado, crit, pifia);

		g2.setFont(new Font("SansSerif", Font.BOLD, 12));
		g2.setColor(crit ? new Color(255, 215, 60) : (pifia ? new Color(255, 95, 95) : new Color(155, 215, 255)));
		String titulo = tiradaVisual.titulo != null ? tiradaVisual.titulo : "DADO D20 LISTO";
		g2.drawString(recortar(titulo, 21), x + 86, y + 40);

		g2.setFont(new Font("SansSerif", Font.PLAIN, 11));
		g2.setColor(Color.WHITE);
		String det = tiradaVisual.detalle != null ? tiradaVisual.detalle : "Elige una accion...";
		if (det.length() > 24) {
			g2.drawString(det.substring(0, 24), x + 86, y + 64);
			g2.drawString(recortar(det.substring(24), 24), x + 86, y + 82);
		} else {
			g2.drawString(det, x + 86, y + 68);
		}

		if (crit) {
			g2.setFont(new Font("SansSerif", Font.BOLD, 12));
			g2.setColor(new Color(255, 215, 65));
			g2.drawString("¡CRITICO NATURAL!", x + 86, y + 112);
		} else if (pifia) {
			g2.setFont(new Font("SansSerif", Font.BOLD, 12));
			g2.setColor(new Color(255, 95, 95));
			g2.drawString("¡PIFIA LEGENDARIA!", x + 86, y + 112);
		}
	}

	private void dibujarDadoD20(Graphics2D g2, int cx, int cy, int radio, int numero, boolean crit, boolean pifia) {
		Polygon hex = new Polygon();
		for (int i = 0; i < 6; i++) {
			double ang = Math.toRadians(60 * i - 30);
			hex.addPoint(cx + (int) (Math.cos(ang) * radio), cy + (int) (Math.sin(ang) * radio));
		}
		g2.setColor(crit ? new Color(215, 155, 25) : (pifia ? new Color(170, 35, 35) : new Color(50, 95, 165)));
		g2.fillPolygon(hex);
		g2.setStroke(new BasicStroke(2.2f));
		g2.setColor(crit ? new Color(255, 240, 140) : Color.WHITE);
		g2.drawPolygon(hex);
		g2.setStroke(new BasicStroke(1f));

		g2.setFont(new Font("SansSerif", Font.BOLD, radio / 2 + 4));
		g2.setColor(Color.WHITE);
		String txt = String.valueOf(numero);
		FontMetrics fm = g2.getFontMetrics();
		g2.drawString(txt, cx - fm.stringWidth(txt) / 2, cy + fm.getAscent() / 2 - 2);
	}

	private void dibujarLogInferior(Graphics2D g2) {
		int yBase = HUD_ALTO + MAPA_ALTO;
		g2.setColor(new Color(18, 22, 30));
		g2.fillRect(0, yBase, ANCHO, LOG_ALTO);
		g2.setColor(new Color(210, 170, 75));
		g2.drawLine(0, yBase, ANCHO, yBase);

		g2.setFont(new Font("SansSerif", Font.PLAIN, 13));
		for (int i = 0; i < logEventos.size(); i++) {
			g2.setColor(i == logEventos.size() - 1 ? new Color(255, 235, 165) : new Color(175, 185, 200));
			g2.drawString("• " + recortar(logEventos.get(i), 112), 16, yBase + 22 + i * 20);
		}

		g2.setFont(new Font("SansSerif", Font.BOLD, 11));
		g2.setColor(new Color(135, 165, 200));
		g2.drawString("[WASD/Flechas] Mover  [E] Interactuar  [I] Inventario  [H/C] Ficha/Ayuda  [ENTER] Confirmar  [ESC] Menu", 16, ALTO - 6);
	}

	private void dibujarPantallaFinal(Graphics2D g2, boolean victoria) {
		g2.setColor(victoria ? new Color(20, 36, 28) : new Color(36, 18, 22));
		g2.fillRect(0, 0, ANCHO, ALTO);
		dibujarCajaRPG(g2, 130, 110, 700, 460);

		g2.setFont(new Font("Serif", Font.BOLD, 42));
		g2.setColor(victoria ? new Color(255, 215, 75) : new Color(255, 95, 95));
		centrarTexto(g2, victoria ? "¡VICTORIA CASTIZA!" : "PACO HA CAIDO...", ANCHO / 2, 195);

		g2.setFont(new Font("SansSerif", Font.PLAIN, 18));
		g2.setColor(Color.WHITE);
		if (victoria) {
			centrarTexto(g2, "Has derrotado a Don Dragon de la Comunidad y anulado la derrama.", ANCHO / 2, 260);
			centrarTexto(g2, "El pueblo entero celebra con tortilla de patata con cebolla.", ANCHO / 2, 292);
		} else {
			centrarTexto(g2, "Tus dados d20 te traicionaron en el peor momento.", ANCHO / 2, 260);
			centrarTexto(g2, "Paco se retira al bar de Manolo a recuperar fuerzas con unas olivas.", ANCHO / 2, 292);
		}

		g2.setColor(new Color(185, 215, 245));
		centrarTexto(g2, "Nivel alcanzado: " + paco.getNivel() + "  |  Enemigos derrotados: " + enemigosDerrotados, ANCHO / 2, 365);

		g2.setFont(new Font("SansSerif", Font.BOLD, 18));
		g2.setColor(new Color(255, 220, 110));
		centrarTexto(g2, "Pulsa ENTER para jugar de nuevo  |  ESC para volver al menu", ANCHO / 2, 470);
	}

	private void dibujarCajaRPG(Graphics2D g2, int x, int y, int w, int h) {
		g2.setColor(new Color(28, 34, 46, 235));
		g2.fillRoundRect(x, y, w, h, 14, 14);
		g2.setColor(new Color(210, 170, 75));
		g2.setStroke(new BasicStroke(2f));
		g2.drawRoundRect(x, y, w, h, 14, 14);
		g2.setStroke(new BasicStroke(1f));
	}

	private void centrarTexto(Graphics2D g2, String texto, int cx, int y) {
		FontMetrics fm = g2.getFontMetrics();
		g2.drawString(texto, cx - fm.stringWidth(texto) / 2, y);
	}

	private String recortar(String texto, int max) {
		if (texto == null) return "";
		return texto.length() <= max ? texto : texto.substring(0, max - 3) + "...";
	}

	// =========================================================================
	// CONTROLES DE TECLADO (KeyListener)
	// =========================================================================

	@Override
	public void keyPressed(KeyEvent e) {
		int code = e.getKeyCode();

		switch (estado) {
			case MENU:
				manejarTeclasMenu(code);
				break;
			case CREAR_PERSONAJE:
				manejarTeclasCreador(code);
				break;
			case INTRO:
				manejarTeclasIntro(code);
				break;
			case JUGANDO:
				manejarTeclasExploracion(code);
				break;
			case COMBATE:
				manejarTeclasCombate(code);
				break;
			case INVENTARIO:
				manejarTeclasInventario(code);
				break;
			case FICHA_AYUDA:
				if (code == KeyEvent.VK_H || code == KeyEvent.VK_C
						|| code == KeyEvent.VK_ESCAPE || code == KeyEvent.VK_ENTER || code == KeyEvent.VK_SPACE) {
					estado = estadoPrevioModal;
				}
				break;
			case VICTORIA:
			case GAME_OVER:
				if (code == KeyEvent.VK_ENTER || code == KeyEvent.VK_SPACE) {
					iniciarPartidaRapida();
				} else if (code == KeyEvent.VK_ESCAPE) {
					estado = EstadoJuego.MENU;
				}
				break;
		}
	}

	private void manejarTeclasMenu(int code) {
		if (code == KeyEvent.VK_W || code == KeyEvent.VK_UP) {
			opcionMenu = (opcionMenu - 1 + opcionesMenu.length) % opcionesMenu.length;
		} else if (code == KeyEvent.VK_S || code == KeyEvent.VK_DOWN) {
			opcionMenu = (opcionMenu + 1) % opcionesMenu.length;
		} else if (code == KeyEvent.VK_ENTER || code == KeyEvent.VK_SPACE) {
			if (opcionMenu == 0) {
				estado = EstadoJuego.CREAR_PERSONAJE;
			} else if (opcionMenu == 1) {
				iniciarPartidaRapida();
			} else {
				System.exit(0);
			}
		} else if (code == KeyEvent.VK_ESCAPE) {
			System.exit(0);
		}
	}

	private void manejarTeclasIntro(int code) {
		if (code == KeyEvent.VK_ESCAPE || code == KeyEvent.VK_S) {
			entrarAlMapaTrasIntro();
		} else if (code == KeyEvent.VK_ENTER || code == KeyEvent.VK_SPACE || code == KeyEvent.VK_D || code == KeyEvent.VK_RIGHT) {
			if (paginaIntro < paginasIntro.length - 1) {
				paginaIntro++;
			} else {
				entrarAlMapaTrasIntro();
			}
		} else if (code == KeyEvent.VK_A || code == KeyEvent.VK_LEFT) {
			if (paginaIntro > 0) {
				paginaIntro--;
			}
		}
	}

	private void manejarTeclasCreador(int code) {
		int totalFilas = 9;
		if (code == KeyEvent.VK_W || code == KeyEvent.VK_UP) {
			cursorCreador = (cursorCreador - 1 + totalFilas) % totalFilas;
		} else if (code == KeyEvent.VK_S || code == KeyEvent.VK_DOWN) {
			cursorCreador = (cursorCreador + 1) % totalFilas;
		} else if (code == KeyEvent.VK_A || code == KeyEvent.VK_LEFT) {
			if (cursorCreador == 0) {
				indiceClase = (indiceClase - 1 + TipoClase.values().length) % TipoClase.values().length;
			} else if (cursorCreador == 1) {
				indiceArmadura = (indiceArmadura - 1 + TipoArmadura.values().length) % TipoArmadura.values().length;
			} else if (cursorCreador >= 2 && cursorCreador <= 7) {
				int idx = cursorCreador - 2;
				if (statsCreador[idx] > 8) {
					statsCreador[idx]--;
					puntosLibres++;
				}
			}
		} else if (code == KeyEvent.VK_D || code == KeyEvent.VK_RIGHT) {
			if (cursorCreador == 0) {
				indiceClase = (indiceClase + 1) % TipoClase.values().length;
			} else if (cursorCreador == 1) {
				indiceArmadura = (indiceArmadura + 1) % TipoArmadura.values().length;
			} else if (cursorCreador >= 2 && cursorCreador <= 7) {
				int idx = cursorCreador - 2;
				if (puntosLibres > 0 && statsCreador[idx] < 20) {
					statsCreador[idx]++;
					puntosLibres--;
				}
			}
		} else if (code == KeyEvent.VK_ENTER || code == KeyEvent.VK_SPACE) {
			iniciarDesdeCreador();
		} else if (code == KeyEvent.VK_ESCAPE) {
			estado = EstadoJuego.MENU;
		}
	}

	private void manejarTeclasExploracion(int code) {
		if (code == KeyEvent.VK_W || code == KeyEvent.VK_UP) movArriba = true;
		if (code == KeyEvent.VK_S || code == KeyEvent.VK_DOWN) movAbajo = true;
		if (code == KeyEvent.VK_A || code == KeyEvent.VK_LEFT) movIzquierda = true;
		if (code == KeyEvent.VK_D || code == KeyEvent.VK_RIGHT) movDerecha = true;

		if (code == KeyEvent.VK_E || code == KeyEvent.VK_SPACE || code == KeyEvent.VK_ENTER) {
			interactuarEnMapa();
		} else if (code == KeyEvent.VK_I) {
			limpiarTeclasMovimiento();
			estadoPrevioModal = EstadoJuego.JUGANDO;
			cursorInventario = 0;
			mensajeInventario = "ENTER: Equipar/Usar | X: Tirar | ESC/I: Volver al mapa";
			estado = EstadoJuego.INVENTARIO;
		} else if (code == KeyEvent.VK_H || code == KeyEvent.VK_C) {
			limpiarTeclasMovimiento();
			estadoPrevioModal = EstadoJuego.JUGANDO;
			estado = EstadoJuego.FICHA_AYUDA;
		} else if (code == KeyEvent.VK_ESCAPE) {
			limpiarTeclasMovimiento();
			estado = EstadoJuego.MENU;
		}
	}

	private void manejarTeclasCombate(int code) {
		if (!turnoJugador) return;

		if (code == KeyEvent.VK_W || code == KeyEvent.VK_UP) {
			opcionCombate = (opcionCombate + 3) % 4;
		} else if (code == KeyEvent.VK_S || code == KeyEvent.VK_DOWN) {
			opcionCombate = (opcionCombate + 1) % 4;
		} else if (code == KeyEvent.VK_1) {
			opcionCombate = 0;
			ejecutarAccionCombate(0);
		} else if (code == KeyEvent.VK_2) {
			opcionCombate = 1;
			ejecutarAccionCombate(1);
		} else if (code == KeyEvent.VK_3 || code == KeyEvent.VK_I) {
			opcionCombate = 2;
			ejecutarAccionCombate(2);
		} else if (code == KeyEvent.VK_4) {
			opcionCombate = 3;
			ejecutarAccionCombate(3);
		} else if (code == KeyEvent.VK_H || code == KeyEvent.VK_C) {
			estadoPrevioModal = EstadoJuego.COMBATE;
			estado = EstadoJuego.FICHA_AYUDA;
		} else if (code == KeyEvent.VK_ENTER || code == KeyEvent.VK_SPACE) {
			ejecutarAccionCombate(opcionCombate);
		} else if (code == KeyEvent.VK_ESCAPE) {
			ejecutarAccionCombate(3);
		}
	}

	private void manejarTeclasInventario(int code) {
		int total = paco.getInventario().getItems().size();
		if (code == KeyEvent.VK_W || code == KeyEvent.VK_UP) {
			if (total > 0) cursorInventario = (cursorInventario - 1 + total) % total;
		} else if (code == KeyEvent.VK_S || code == KeyEvent.VK_DOWN) {
			if (total > 0) cursorInventario = (cursorInventario + 1) % total;
		} else if (code == KeyEvent.VK_ENTER || code == KeyEvent.VK_SPACE) {
			usarOEquiparSeleccionado();
		} else if (code == KeyEvent.VK_X || code == KeyEvent.VK_DELETE) {
			tirarItemSeleccionado();
		} else if (code == KeyEvent.VK_I || code == KeyEvent.VK_ESCAPE) {
			estado = estadoPrevioModal;
		}
	}

	@Override
	public void keyReleased(KeyEvent e) {
		int code = e.getKeyCode();
		if (code == KeyEvent.VK_W || code == KeyEvent.VK_UP) movArriba = false;
		if (code == KeyEvent.VK_S || code == KeyEvent.VK_DOWN) movAbajo = false;
		if (code == KeyEvent.VK_A || code == KeyEvent.VK_LEFT) movIzquierda = false;
		if (code == KeyEvent.VK_D || code == KeyEvent.VK_RIGHT) movDerecha = false;
	}

	@Override
	public void keyTyped(KeyEvent e) {
		// No necesario
	}
}