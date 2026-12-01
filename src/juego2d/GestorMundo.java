package juego2d;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

import juego2d.ModelosMundo.Cofre2D;
import juego2d.ModelosMundo.ComportamientoIA;
import juego2d.ModelosMundo.Enemigo2D;
import juego2d.ModelosMundo.EventoMapa2D;
import juego2d.ModelosMundo.Npc2D;
import juego2d.ModelosMundo.ObjetoTienda;
import juego2d.ModelosMundo.RangoEnemigo;
import juego2d.ReglasDnD.EstadoAlterado;
import paco.Rareza;

public class GestorMundo {

	public static final int SUELO = 0;
	public static final int ARBOL = 1;
	public static final int ROCA = 2;
	public static final int CAMINO = 3;
	public static final int AGUA = 4;
	public static final int HOGUERA = 5;
	public static final int MONOLITO = 6;

	public static final int TOTAL_ZONAS = 6;

	public final String[] nombresZonas = {
		"Zona 1: Plaza del Bar «El Dado Cojo» (Pueblo)",
		"Zona 2: Bosque del Pinar de Paco",
		"Zona 3: Bodega Subterranea de los Morosos",
		"Zona 4: Minas del Chorizo y Cueva del Impago",
		"Zona 5: Ruinas de la Torre de la Comunidad",
		"Zona 6: Claro de la Tortilla Maldita (Jefe Final)"
	};

	public int zonaActual = 0;
	public int[][][] mapas;

	public final List<Cofre2D> cofres = new ArrayList<>();
	public final List<Enemigo2D> enemigos = new ArrayList<>();
	public final List<Npc2D> npcs = new ArrayList<>();
	public final List<EventoMapa2D> eventosMapa = new ArrayList<>();
	public final List<ObjetoTienda> catalogoTaberna = new ArrayList<>();
	public final List<ObjetoTienda> catalogoMinas = new ArrayList<>();

	public GestorMundo() {
		construirMapas();
	}

	public void construirMapas() {
		cofres.clear();
		enemigos.clear();
		npcs.clear();
		eventosMapa.clear();
		catalogoTaberna.clear();
		catalogoMinas.clear();

		mapas = new int[TOTAL_ZONAS][PanelJuego.FILAS][PanelJuego.COLS];

		// ZONA 0: Plaza del Bar "El Dado Cojo" (Este -> Zona 1 filas 4-6; Sur -> Zona 2 cols 8-10)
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

		// ZONA 1: Bosque del Pinar de Paco (Oeste -> Zona 0 filas 4-6; Este -> Zona 4 filas 4-6)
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

		// ZONA 2: Bodega Subterranea de los Morosos (Norte -> Zona 0 cols 8-10; Este -> Zona 3 filas 4-6; Camara cerrada en (14,2))
		mapas[2] = new int[][] {
			{ 2, 2, 2, 2, 2, 2, 2, 2, 3, 3, 3, 2, 2, 2, 2, 2, 2, 2, 2, 2 },
			{ 2, 0, 0, 0, 0, 0, 0, 0, 3, 3, 3, 0, 0, 0, 2, 0, 0, 0, 0, 2 },
			{ 2, 0, 1, 1, 0, 0, 0, 0, 3, 3, 3, 0, 0, 0, 2, 3, 3, 3, 0, 2 },
			{ 2, 0, 0, 0, 0, 5, 0, 0, 3, 3, 3, 0, 0, 0, 2, 2, 2, 2, 2, 2 },
			{ 2, 0, 0, 0, 0, 0, 0, 0, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3 },
			{ 2, 0, 4, 4, 0, 0, 0, 0, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3 },
			{ 2, 0, 4, 4, 0, 0, 0, 0, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3 },
			{ 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 0, 0, 2 },
			{ 2, 0, 0, 0, 0, 0, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 0, 0, 2 },
			{ 2, 0, 0, 0, 0, 0, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 2 },
			{ 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2 }
		};

		// ZONA 3: Minas del Chorizo y Cueva del Impago (Oeste -> Zona 2 filas 4-6; Norte -> Zona 4 cols 8-10)
		mapas[3] = new int[][] {
			{ 2, 2, 2, 2, 2, 2, 2, 2, 3, 3, 3, 2, 2, 2, 2, 2, 2, 2, 2, 2 },
			{ 2, 0, 0, 0, 0, 0, 2, 0, 3, 3, 3, 0, 0, 2, 0, 0, 0, 0, 0, 2 },
			{ 2, 0, 1, 0, 5, 0, 0, 0, 3, 3, 3, 0, 0, 0, 0, 0, 1, 0, 0, 2 },
			{ 2, 0, 0, 0, 0, 0, 0, 0, 3, 3, 3, 0, 0, 0, 0, 0, 0, 0, 0, 2 },
			{ 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 0, 0, 2 },
			{ 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 0, 0, 2 },
			{ 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 0, 0, 2 },
			{ 2, 0, 0, 2, 0, 0, 0, 0, 4, 4, 4, 0, 0, 2, 0, 0, 0, 0, 0, 2 },
			{ 2, 0, 0, 2, 0, 0, 0, 0, 4, 4, 4, 0, 0, 2, 0, 0, 0, 0, 0, 2 },
			{ 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 2 },
			{ 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2 }
		};

		// ZONA 4: Ruinas de la Torre de la Comunidad (Oeste -> Zona 1; Sur -> Zona 3; Este -> Zona 5)
		mapas[4] = new int[][] {
			{ 2, 2, 2, 1, 1, 2, 2, 2, 2, 2, 2, 2, 2, 1, 1, 2, 2, 2, 2, 2 },
			{ 2, 0, 0, 0, 0, 0, 0, 2, 0, 0, 0, 2, 0, 0, 0, 0, 0, 0, 0, 2 },
			{ 2, 0, 1, 0, 5, 0, 0, 0, 0, 0, 0, 0, 0, 0, 6, 0, 0, 0, 0, 2 },
			{ 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 2 },
			{ 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3 },
			{ 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3 },
			{ 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3 },
			{ 2, 0, 0, 0, 0, 0, 0, 0, 3, 3, 3, 0, 0, 0, 0, 0, 2, 0, 0, 2 },
			{ 2, 0, 4, 4, 0, 0, 0, 0, 3, 3, 3, 0, 0, 0, 0, 0, 2, 0, 0, 2 },
			{ 2, 0, 4, 4, 0, 0, 0, 0, 3, 3, 3, 0, 0, 0, 0, 0, 0, 0, 0, 2 },
			{ 2, 2, 1, 1, 2, 2, 2, 2, 3, 3, 3, 2, 2, 2, 1, 1, 2, 2, 2, 2 }
		};

		// ZONA 5: Claro de la Tortilla Maldita (Oeste -> Zona 4; Jefe Final al Este)
		mapas[5] = new int[][] {
			{ 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2 },
			{ 2, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 2 },
			{ 2, 0, 0, 0, 0, 4, 4, 0, 0, 0, 0, 0, 4, 4, 0, 0, 0, 0, 0, 2 },
			{ 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 2 },
			{ 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 0, 0, 2 },
			{ 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 0, 0, 2 },
			{ 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 0, 0, 2 },
			{ 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 2 },
			{ 2, 0, 0, 0, 0, 4, 4, 0, 0, 0, 0, 0, 4, 4, 0, 0, 0, 0, 0, 2 },
			{ 2, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 2 },
			{ 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2 }
		};

		poblarNPCs();
		poblarCofres();
		poblarEventosMapa();
		poblarEnemigos();
		poblarTiendas();
	}

	private void poblarNPCs() {
		npcs.add(new Npc2D("manolo", 0, 5, 3, "Manolo el Tabernero", "Posadero",
				new Color(195, 115, 55), true, true));
		npcs.add(new Npc2D("angustias", 0, 11, 3, "Doña Angustias", "Presidenta Honoraria",
				new Color(150, 80, 165), false, false));
		npcs.add(new Npc2D("fray", 1, 10, 2, "Fray Choricero", "Ermitaño del Pinar",
				new Color(120, 85, 55), true, false));
		npcs.add(new Npc2D("chispas", 3, 5, 2, "Buhonero Chispas", "Mercader Minero",
				new Color(65, 145, 175), true, true));
		npcs.add(new Npc2D("cronista", 4, 5, 2, "Abuelo Eutiquio", "Cronista del Bloque",
				new Color(115, 130, 155), true, false));
	}

	private void poblarCofres() {
		// Zona 0: Plaza
		cofres.add(new Cofre2D(0, 2, 2, "Caja de Olivas de la Plaza", Rareza.COMUN,
				ReglasDnD.crearPocionSegura("Pocion de curacion (15p)"), false, false, 15));

		// Zona 1: Bosque
		cofres.add(new Cofre2D(1, 17, 1, "Tocon Hueco del Pinar", Rareza.RARO,
				null, false, false, 20));

		// Zona 2: Bodega (Camara cerrada con el Tupper de Manolo + cofre extra)
		cofres.add(new Cofre2D(2, 17, 2, "Despensa del Tupper", Rareza.RARO,
				ReglasDnD.crearPocionSegura("Elixir mixto (Vida y Defensa)"), false, true, 25));
		cofres.add(new Cofre2D(2, 2, 1, "Barril de Reserva", Rareza.COMUN,
				null, false, false, 18));

		// Zona 3: Minas
		cofres.add(new Cofre2D(3, 17, 9, "Vagoneta de Contrabando", Rareza.EPICO,
				null, false, false, 35));

		// Zona 4: Ruinas (Cofre meme legendario)
		cofres.add(new Cofre2D(4, 17, 1, "Reliquia del Trastero", Rareza.LEGENDARIO,
				null, true, false, 50));

		// Zona 5: Claro del Jefe
		cofres.add(new Cofre2D(5, 17, 2, "Arca de las Derramas", Rareza.LEGENDARIO,
				null, true, false, 150));
	}

	private void poblarEventosMapa() {
		// Puerta cerrada en Bodega (abre el acceso al Tupper de Tortilla)
		eventosMapa.add(new EventoMapa2D("puerta_bodega", "PUERTA", 2, 14, 2,
				"Puerta de la Despensa Morosa", "Cerrada con candado de comunidad.", "DES", 12));

		// Cartel informativo en la Plaza
		eventosMapa.add(new EventoMapa2D("cartel_plaza", "CARTEL", 0, 7, 3,
				"Bando Municipal", "Prohibido aparcar dragones en vado permanente.", "SAB", 8));

		// Trampas en zonas de exploracion
		eventosMapa.add(new EventoMapa2D("trampa_pinar", "TRAMPA", 1, 12, 5,
				"Cepo de Piñas Explosivas", "Trampa oculta entre la hojarasca.", "DES", 11));
		eventosMapa.add(new EventoMapa2D("trampa_bodega", "TRAMPA", 2, 9, 2,
				"Baldosa Resbaladiza de Aceite", "Cuidado con el paso en la bodega.", "DES", 12));
		eventosMapa.add(new EventoMapa2D("trampa_mina", "TRAMPA", 3, 11, 5,
				"Cable de Alarma Minero", "Un hilo tenso cruza la galeria.", "DES", 13));
		eventosMapa.add(new EventoMapa2D("trampa_ruinas", "TRAMPA", 4, 14, 5,
				"Runa de Derrama Sorpresa", "Sello magico en las losas antiguas.", "DES", 14));
	}

	private void poblarEnemigos() {
		// ZONA 1: Bosque del Pinar
		enemigos.add(new Enemigo2D("cobrador_pinar", 1, 6, 5,
				"Cobrador del Fracaso", "¡Traigo una notificacion certificada para Paco!",
				18, 11, 3, 6, 1, 1, 30, 14, Rareza.COMUN,
				RangoEnemigo.NORMAL, new Color(185, 85, 65), "COBRADOR", ComportamientoIA.PATRULLA_H,
				"Burofax Cortante", "SAB", 11, EstadoAlterado.MIEDO));

		enemigos.add(new Enemigo2D("ardilla_fisco", 1, 14, 2,
				"Ardilla Inspectora", "¡Esas bellotas no estan declaradas!",
				16, 12, 4, 4, 2, 3, 28, 12, Rareza.COMUN,
				RangoEnemigo.NORMAL, new Color(165, 105, 50), "ARDILLA", ComportamientoIA.ACECHADOR,
				"Mordisco Fiscal", "CON", 11, EstadoAlterado.NINGUNO));

		enemigos.add(new Enemigo2D("miniboss_bosque", 1, 17, 5,
				"Guardabosques de la Derrama", "¡Nadie cruza el Pinar sin pagar cuota!",
				36, 13, 5, 8, 2, 2, 65, 35, Rareza.RARO,
				RangoEnemigo.MINIBOSS, new Color(45, 135, 75), "GUARDIAN", ComportamientoIA.GUARDIAN,
				"Multa Forestal", "SAB", 12, EstadoAlterado.MIEDO));

		// ZONA 2: Bodega Subterranea
		enemigos.add(new Enemigo2D("rata_morosa", 2, 4, 5,
				"Rata Morosa Gigante", "¡Chiii! ¡Esta tortilla ahora es nuestra!",
				20, 11, 4, 6, 1, 2, 32, 15, Rareza.COMUN,
				RangoEnemigo.NORMAL, new Color(120, 105, 115), "RATA", ComportamientoIA.ACECHADOR,
				"Aliento de Queso Viejo", "CON", 11, EstadoAlterado.QUEMADURA));

		enemigos.add(new Enemigo2D("tonel_poseido", 2, 12, 5,
				"Barril de Vinagre Poseido", "¡Gluglu! ¡Te voy a avinagrar el dia!",
				24, 12, 4, 6, 2, 0, 36, 18, Rareza.RARO,
				RangoEnemigo.NORMAL, new Color(135, 75, 45), "BARRIL", ComportamientoIA.PATRULLA_V,
				"Chorro Acido", "DES", 12, EstadoAlterado.QUEMADURA));

		// ZONA 3: Minas del Chorizo
		enemigos.add(new Enemigo2D("murcielago_iva", 3, 6, 5,
				"Murcielago del 21% IVA", "¡Chillido recaudatorio en la oscuridad!",
				24, 13, 5, 6, 2, 3, 40, 20, Rareza.RARO,
				RangoEnemigo.NORMAL, new Color(95, 75, 135), "MURCIELAGO", ComportamientoIA.PATRULLA_H,
				"Ultrasonido Impositivo", "SAB", 12, EstadoAlterado.ATURDIDO));

		enemigos.add(new Enemigo2D("golem_embutido", 3, 14, 2,
				"Golem de Embutido Curado", "¡Soy puro pimenton y roca!",
				30, 14, 5, 8, 2, 0, 45, 22, Rareza.RARO,
				RangoEnemigo.NORMAL, new Color(175, 65, 55), "GOLEM", ComportamientoIA.ACECHADOR,
				"Aplastamiento Iberico", "CON", 13, EstadoAlterado.ATURDIDO));

		enemigos.add(new Enemigo2D("miniboss_chorizo", 3, 16, 5,
				"Capataz del Chorizo", "¡Esta mina es propiedad privada de Don Dragon!",
				46, 14, 6, 8, 3, 2, 85, 45, Rareza.EPICO,
				RangoEnemigo.MINIBOSS, new Color(195, 75, 40), "CAPATAZ", ComportamientoIA.GUARDIAN,
				"Martillazo de Cantimpalo", "CON", 13, EstadoAlterado.ATURDIDO));

		// ZONA 4: Ruinas de la Torre
		enemigos.add(new Enemigo2D("armadura_portero", 4, 11, 5,
				"Armadura de Portero Automatico", "¡BZZZ! ¡Acceso denegado sin llave magnetica!",
				34, 15, 6, 8, 3, 1, 55, 28, Rareza.EPICO,
				RangoEnemigo.NORMAL, new Color(115, 135, 160), "ARMADURA", ComportamientoIA.PATRULLA_V,
				"Descarga de Interfono", "CON", 13, EstadoAlterado.ATURDIDO));

		enemigos.add(new Enemigo2D("miniboss_presidente", 4, 17, 5,
				"Vicepresidente de la Escalera", "¡Tengo el acta firmada y no pienso ceder!",
				54, 15, 7, 10, 3, 2, 100, 55, Rareza.EPICO,
				RangoEnemigo.MINIBOSS, new Color(145, 55, 165), "VICEPRESI", ComportamientoIA.GUARDIAN,
				"Lectura del Reglamento", "SAB", 14, EstadoAlterado.MIEDO));

		// ZONA 5: Jefe Final
		enemigos.add(new Enemigo2D("jefe_dragon", 5, 14, 5,
				"Don Dragon de la Comunidad", "¡La derrama de 800 monedas es INAPELABLE, Paco!",
				95, 16, 8, 10, 4, 3, 250, 200, Rareza.LEGENDARIO,
				RangoEnemigo.JEFE_FINAL, new Color(215, 50, 45), "JEFE FINAL", ComportamientoIA.GUARDIAN,
				"Aliento de Derrama Extraordinaria", "CON", 14, EstadoAlterado.QUEMADURA));
	}

	private void poblarTiendas() {
		// Tienda de Manolo (Zona 0 - Plaza)
		catalogoTaberna.add(new ObjetoTienda("POCION", "Pocion de curacion (15p)", "Pocion de Curacion (+15 PV)", 15, 5));
		catalogoTaberna.add(new ObjetoTienda("POCION", "Pocion de curacion (30p)", "Pocion Mayor (+30 PV)", 30, 3));
		catalogoTaberna.add(new ObjetoTienda("POCION", "Frasco de acido debil", "Frasco de Acido (Arrojadizo)", 20, 3));
		catalogoTaberna.add(new ObjetoTienda("ARMA", "Espada comun", "Espada de Acero", 35, 2));
		catalogoTaberna.add(new ObjetoTienda("ARMADURA", "Armadura de cuero", "Cota de Cuero Reforzado", 40, 2));
		catalogoTaberna.add(new ObjetoTienda("ARMADURA", "Escudo de madera", "Escudo de Roble (+2 CA)", 30, 2));

		// Tienda de Chispas (Zona 3 - Minas)
		catalogoMinas.add(new ObjetoTienda("POCION", "Pocion de curacion (30p)", "Pocion Mayor (+30 PV)", 28, 4));
		catalogoMinas.add(new ObjetoTienda("POCION", "Elixir mixto (Vida y Defensa)", "Elixir Mixto (PV + CA)", 45, 2));
		catalogoMinas.add(new ObjetoTienda("POCION", "Fuego alquimico", "Fuego Alquimico (Arrojadizo)", 35, 3));
		catalogoMinas.add(new ObjetoTienda("ARMADURA", "Armadura de hierro", "Armadura Pesada de Hierro", 75, 1));
		catalogoMinas.add(new ObjetoTienda("LIBRO", "Libro de boost de fuerza", "Manual de Fuerza (+2 FUE)", 65, 1));
		catalogoMinas.add(new ObjetoTienda("LIBRO", "Libro de boost de constitucion", "Tratado de Salud (+2 CON)", 65, 1));
	}

	public int contarMinijefesDerrotados() {
		int total = 0;
		for (Enemigo2D en : enemigos) {
			if (en.esMiniboss() && en.derrotado) {
				total++;
			}
		}
		return total;
	}

	public boolean estaDerrotadoEnemigo(String id) {
		for (Enemigo2D en : enemigos) {
			if (en.id != null && en.id.equals(id)) {
				return en.derrotado;
			}
		}
		return false;
	}
}