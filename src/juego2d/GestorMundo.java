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
	public static final int PORTAL = 7;

	public static final int TOTAL_MUNDOS = 3;
	public static final int ZONAS_POR_MUNDO = 8;

	public final String[] nombresMundos = {
		"Mundo 1: Barrio del Torreznillo y la Comunidad",
		"Mundo 2: Balneario Termal de Benidorm Arcano",
		"Mundo 3: Ciudadela del Catastro y Ministerio Astral"
	};

	public final String[] descripcionesMundos = {
		"Nv. 1-3 | Tabernas, pinar, bodega morosa, minas y Don Dragon.",
		"Nv. 2-4 | Playas con toallas reservadas, buffet nigromante y Rey Todo Incluido.",
		"Nv. 3-6 | Ventanillas eternas, archivos malditos y Supremo Interventor."
	};

	public final String[][] nombresZonas = {
		// MUNDO 0: Barrio del Torreznillo (8 Zonas)
		{
			"M1-Z1: Plaza del Bar «El Dado Cojo» (Nexo)",
			"M1-Z2: Bosque del Pinar de Paco",
			"M1-Z3: Bodega Subterranea de los Morosos",
			"M1-Z4: Minas del Chorizo y Cueva del Impago",
			"M1-Z5: Galeria de las Facturas Perdidas",
			"M1-Z6: Ruinas de la Torre de la Comunidad",
			"M1-Z7: Patio de Luces del Eco Eterno",
			"M1-Z8: Claro de la Tortilla Maldita (Jefe Mundo 1)"
		},
		// MUNDO 1: Balneario de Benidorm Arcano (8 Zonas)
		{
			"M2-Z1: Paseo Maritimo del Chiringuito Astral (Nexo)",
			"M2-Z2: Playa de las Toallas Reservadas",
			"M2-Z3: Piscina Olimpica de Agua Tibia",
			"M2-Z4: Buffet Libre del Inframundo",
			"M2-Z5: Spas de Barro Rejuvenecedor",
			"M2-Z6: Bingo Nocturno de los Ancianos",
			"M2-Z7: Mirador del Atardecer Dorado",
			"M2-Z8: Solarium del Rey Todo Incluido (Jefe Mundo 2)"
		},
		// MUNDO 2: Ciudadela del Catastro (8 Zonas)
		{
			"M3-Z1: Vestibulo del Ticket Numero 9999 (Nexo)",
			"M3-Z2: Pasillo de las Ventanillas Cerradas",
			"M3-Z3: Archivo de los Expedientes Castizos",
			"M3-Z4: Sala de Espera sin Sillas",
			"M3-Z5: Puente de la Fotocopia Compulsada",
			"M3-Z6: Sotano de los Servidores Caidos",
			"M3-Z7: Antecamara de la Firma Digital",
			"M3-Z8: Salon del Trono del Gran Interventor (Jefe Mundo 3)"
		}
	};

	public int mundoActual = 0;
	public int zonaActual = 0;
	public int[][][][] mapas;

	public final List<Cofre2D> cofres = new ArrayList<>();
	public final List<Enemigo2D> enemigos = new ArrayList<>();
	public final List<Npc2D> npcs = new ArrayList<>();
	public final List<EventoMapa2D> eventosMapa = new ArrayList<>();

	public final List<ObjetoTienda> catalogoTaberna = new ArrayList<>();
	public final List<ObjetoTienda> catalogoMinas = new ArrayList<>();
	public final List<ObjetoTienda> catalogoChiringuito = new ArrayList<>();
	public final List<ObjetoTienda> catalogoBuffet = new ArrayList<>();
	public final List<ObjetoTienda> catalogoVentanilla = new ArrayList<>();
	public final List<ObjetoTienda> catalogoGestor = new ArrayList<>();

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
		catalogoChiringuito.clear();
		catalogoBuffet.clear();
		catalogoVentanilla.clear();
		catalogoGestor.clear();

		mapas = new int[TOTAL_MUNDOS][ZONAS_POR_MUNDO][PanelJuego.FILAS][PanelJuego.COLS];

		construirMapasMundo1();
		construirMapasMundo2();
		construirMapasMundo3();

		poblarNPCs();
		poblarCofres();
		poblarEventosMapa();
		poblarEnemigos();
		poblarTiendas();

		asegurarSpawnsYConexiones();
	}

	// =========================================================================
	// TOPOLOGIA DE 8 ZONAS POR MUNDO:
	// Z0 (Nexo) --Este--> Z1 --Este--> Z4 --Este--> Z5 --Este--> Z6 --Este--> Z7 (Jefe)
	// Z0 --Sur--> Z2 --Este--> Z3 --Norte--> Z4
	// =========================================================================

	private void construirMapasMundo1() {
		// Z0: Plaza del Bar "El Dado Cojo" (Hoguera en (6,3), Tablon en (11,3), Portal en (14,3))
		mapas[0][0] = new int[][] {
			{ 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2 },
			{ 2, 0, 0, 0, 0, 0, 0, 0, 0, 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 2 },
			{ 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 4, 4, 0, 0, 1 },
			{ 1, 0, 0, 0, 0, 0, 5, 0, 0, 0, 0, 6, 0, 0, 7, 4, 4, 0, 0, 1 },
			{ 1, 0, 0, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3 },
			{ 1, 0, 0, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3 },
			{ 1, 0, 0, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3 },
			{ 1, 0, 0, 0, 0, 0, 0, 0, 3, 3, 3, 0, 0, 0, 0, 0, 1, 0, 0, 1 },
			{ 2, 0, 1, 0, 0, 0, 0, 0, 3, 3, 3, 0, 0, 0, 0, 0, 1, 0, 0, 2 },
			{ 2, 0, 0, 0, 0, 0, 0, 0, 3, 3, 3, 0, 0, 0, 0, 0, 0, 0, 0, 2 },
			{ 2, 2, 1, 1, 1, 2, 2, 2, 3, 3, 3, 2, 2, 2, 1, 1, 1, 2, 2, 2 }
		};

		// Z1: Bosque del Pinar de Paco
		mapas[0][1] = new int[][] {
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

		// Z2: Bodega Subterranea de los Morosos (Camara secreta en (14,2))
		mapas[0][2] = new int[][] {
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

		// Z3: Minas del Chorizo y Cueva del Impago
		mapas[0][3] = new int[][] {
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

		// Z4: Galeria de las Facturas Perdidas (Oeste Z1, Sur Z3, Este Z5)
		mapas[0][4] = new int[][] {
			{ 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2 },
			{ 2, 0, 0, 0, 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 2, 0, 0, 0, 0, 2 },
			{ 2, 0, 5, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 2 },
			{ 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 2 },
			{ 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3 },
			{ 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3 },
			{ 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3 },
			{ 2, 0, 0, 0, 0, 0, 0, 0, 3, 3, 3, 0, 0, 0, 0, 0, 0, 0, 0, 2 },
			{ 2, 0, 4, 4, 0, 0, 0, 0, 3, 3, 3, 0, 0, 0, 0, 4, 4, 0, 0, 2 },
			{ 2, 0, 4, 4, 0, 0, 0, 0, 3, 3, 3, 0, 0, 0, 0, 4, 4, 0, 0, 2 },
			{ 2, 2, 2, 2, 2, 2, 2, 2, 3, 3, 3, 2, 2, 2, 2, 2, 2, 2, 2, 2 }
		};

		// Z5: Ruinas de la Torre de la Comunidad (Oeste Z4, Este Z6)
		mapas[0][5] = new int[][] {
			{ 2, 2, 2, 1, 1, 2, 2, 2, 2, 2, 2, 2, 2, 1, 1, 2, 2, 2, 2, 2 },
			{ 2, 0, 0, 0, 0, 0, 0, 2, 0, 0, 0, 2, 0, 0, 0, 0, 0, 0, 0, 2 },
			{ 2, 0, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 6, 0, 0, 0, 0, 2 },
			{ 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 2 },
			{ 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3 },
			{ 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3 },
			{ 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3 },
			{ 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 2, 0, 0, 2 },
			{ 2, 0, 4, 4, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 2, 0, 0, 2 },
			{ 2, 0, 4, 4, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 2 },
			{ 2, 2, 1, 1, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 1, 1, 2, 2, 2, 2 }
		};

		// Z6: Patio de Luces del Eco Eterno (Oeste Z5, Este Z7)
		mapas[0][6] = new int[][] {
			{ 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2 },
			{ 2, 0, 0, 0, 0, 0, 2, 0, 0, 0, 0, 0, 2, 0, 0, 0, 0, 0, 0, 2 },
			{ 2, 0, 5, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 2 },
			{ 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 2 },
			{ 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3 },
			{ 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3 },
			{ 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3 },
			{ 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 2 },
			{ 2, 0, 0, 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 2, 0, 0, 0, 2 },
			{ 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 2 },
			{ 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2 }
		};

		// Z7: Claro de la Tortilla Maldita (Jefe Final Mundo 1)
		mapas[0][7] = new int[][] {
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
	}

	private void construirMapasMundo2() {
		// Z0: Paseo Maritimo del Chiringuito Astral (Nexo)
		mapas[1][0] = new int[][] {
			{ 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1 },
			{ 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1 },
			{ 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 4, 4, 0, 0, 1 },
			{ 1, 0, 0, 0, 0, 0, 5, 0, 0, 0, 0, 6, 0, 0, 7, 4, 4, 0, 0, 1 },
			{ 1, 0, 0, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3 },
			{ 1, 0, 0, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3 },
			{ 1, 0, 0, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3 },
			{ 1, 0, 0, 0, 0, 0, 0, 0, 3, 3, 3, 0, 0, 0, 0, 0, 1, 0, 0, 1 },
			{ 1, 0, 4, 4, 0, 0, 0, 0, 3, 3, 3, 0, 0, 0, 0, 0, 1, 0, 0, 1 },
			{ 1, 0, 4, 4, 0, 0, 0, 0, 3, 3, 3, 0, 0, 0, 0, 0, 0, 0, 0, 1 },
			{ 1, 1, 1, 1, 1, 1, 1, 1, 3, 3, 3, 1, 1, 1, 1, 1, 1, 1, 1, 1 }
		};

		// Z1: Playa de las Toallas Reservadas
		mapas[1][1] = new int[][] {
			{ 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1 },
			{ 1, 0, 0, 0, 0, 4, 4, 0, 0, 0, 0, 0, 4, 4, 0, 0, 0, 0, 0, 1 },
			{ 1, 0, 0, 0, 0, 0, 0, 6, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1 },
			{ 1, 0, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 0, 0, 0, 0, 0, 0, 1 },
			{ 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3 },
			{ 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3 },
			{ 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3 },
			{ 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 0, 0, 0, 1 },
			{ 1, 0, 4, 4, 4, 0, 0, 0, 0, 0, 0, 0, 4, 4, 4, 0, 0, 0, 0, 1 },
			{ 1, 0, 4, 4, 4, 0, 0, 0, 0, 0, 0, 0, 4, 4, 4, 0, 0, 0, 0, 1 },
			{ 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1 }
		};

		// Z2: Piscina Olimpica de Agua Tibia (Camara VIP cerrada en (14,2))
		mapas[1][2] = new int[][] {
			{ 2, 2, 2, 2, 2, 2, 2, 2, 3, 3, 3, 2, 2, 2, 2, 2, 2, 2, 2, 2 },
			{ 2, 0, 0, 0, 0, 0, 0, 0, 3, 3, 3, 0, 0, 0, 2, 0, 0, 0, 0, 2 },
			{ 2, 0, 4, 4, 0, 0, 0, 0, 3, 3, 3, 0, 0, 0, 2, 3, 3, 3, 0, 2 },
			{ 2, 0, 0, 0, 0, 5, 0, 0, 3, 3, 3, 0, 0, 0, 2, 2, 2, 2, 2, 2 },
			{ 2, 0, 0, 0, 0, 0, 0, 0, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3 },
			{ 2, 0, 4, 4, 4, 0, 0, 0, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3 },
			{ 2, 0, 4, 4, 4, 0, 0, 0, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3 },
			{ 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 2 },
			{ 2, 0, 0, 0, 0, 4, 4, 4, 0, 0, 0, 4, 4, 4, 0, 0, 0, 0, 0, 2 },
			{ 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 2 },
			{ 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2 }
		};

		// Z3: Buffet Libre del Inframundo
		mapas[1][3] = new int[][] {
			{ 2, 2, 2, 2, 2, 2, 2, 2, 3, 3, 3, 2, 2, 2, 2, 2, 2, 2, 2, 2 },
			{ 2, 0, 0, 0, 0, 0, 1, 0, 3, 3, 3, 0, 0, 1, 0, 0, 0, 0, 0, 2 },
			{ 2, 0, 0, 0, 5, 0, 0, 0, 3, 3, 3, 0, 0, 0, 0, 0, 0, 0, 0, 2 },
			{ 2, 0, 0, 0, 0, 0, 0, 0, 3, 3, 3, 0, 0, 0, 0, 0, 0, 0, 0, 2 },
			{ 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 0, 0, 2 },
			{ 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 0, 0, 2 },
			{ 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 0, 0, 2 },
			{ 2, 0, 0, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 0, 0, 0, 0, 0, 2 },
			{ 2, 0, 0, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 0, 0, 0, 0, 0, 2 },
			{ 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 2 },
			{ 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2 }
		};

		// Z4: Spas de Barro Rejuvenecedor
		mapas[1][4] = new int[][] {
			{ 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2 },
			{ 2, 0, 0, 0, 4, 4, 0, 0, 0, 0, 0, 0, 4, 4, 0, 0, 0, 0, 0, 2 },
			{ 2, 0, 5, 0, 4, 4, 0, 0, 0, 0, 0, 0, 4, 4, 0, 0, 0, 0, 0, 2 },
			{ 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 2 },
			{ 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3 },
			{ 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3 },
			{ 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3 },
			{ 2, 0, 0, 0, 0, 0, 0, 0, 3, 3, 3, 0, 0, 0, 0, 0, 0, 0, 0, 2 },
			{ 2, 0, 4, 4, 0, 0, 0, 0, 3, 3, 3, 0, 0, 0, 0, 4, 4, 0, 0, 2 },
			{ 2, 0, 4, 4, 0, 0, 0, 0, 3, 3, 3, 0, 0, 0, 0, 4, 4, 0, 0, 2 },
			{ 2, 2, 2, 2, 2, 2, 2, 2, 3, 3, 3, 2, 2, 2, 2, 2, 2, 2, 2, 2 }
		};

		// Z5: Bingo Nocturno de los Ancianos
		mapas[1][5] = new int[][] {
			{ 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2 },
			{ 2, 0, 0, 0, 0, 0, 0, 1, 0, 0, 0, 1, 0, 0, 0, 0, 0, 0, 0, 2 },
			{ 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 6, 0, 0, 0, 0, 2 },
			{ 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 2 },
			{ 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3 },
			{ 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3 },
			{ 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3 },
			{ 2, 0, 0, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 0, 0, 0, 2 },
			{ 2, 0, 0, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 0, 0, 0, 2 },
			{ 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 2 },
			{ 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2 }
		};

		// Z6: Mirador del Atardecer Dorado
		mapas[1][6] = new int[][] {
			{ 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1 },
			{ 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1 },
			{ 1, 0, 5, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1 },
			{ 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1 },
			{ 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3 },
			{ 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3 },
			{ 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3 },
			{ 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1 },
			{ 1, 0, 4, 4, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 4, 4, 0, 0, 1 },
			{ 1, 0, 4, 4, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 4, 4, 0, 0, 1 },
			{ 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1 }
		};

		// Z7: Solarium del Rey Todo Incluido (Jefe Final Mundo 2)
		mapas[1][7] = new int[][] {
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
	}

	private void construirMapasMundo3() {
		// Z0: Vestibulo del Ticket Numero 9999 (Nexo)
		mapas[2][0] = new int[][] {
			{ 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2 },
			{ 2, 0, 0, 0, 0, 0, 0, 0, 0, 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 2 },
			{ 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1, 0, 0, 2 },
			{ 2, 0, 0, 0, 0, 0, 5, 0, 0, 0, 0, 6, 0, 0, 7, 1, 1, 0, 0, 2 },
			{ 2, 0, 0, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3 },
			{ 2, 0, 0, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3 },
			{ 2, 0, 0, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3 },
			{ 2, 0, 0, 0, 0, 0, 0, 0, 3, 3, 3, 0, 0, 0, 0, 0, 2, 0, 0, 2 },
			{ 2, 0, 1, 0, 0, 0, 0, 0, 3, 3, 3, 0, 0, 0, 0, 0, 2, 0, 0, 2 },
			{ 2, 0, 0, 0, 0, 0, 0, 0, 3, 3, 3, 0, 0, 0, 0, 0, 0, 0, 0, 2 },
			{ 2, 2, 2, 2, 2, 2, 2, 2, 3, 3, 3, 2, 2, 2, 2, 2, 2, 2, 2, 2 }
		};

		// Z1: Pasillo de las Ventanillas Cerradas
		mapas[2][1] = new int[][] {
			{ 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2 },
			{ 2, 0, 0, 0, 2, 0, 0, 0, 0, 2, 0, 0, 0, 0, 2, 0, 0, 0, 0, 2 },
			{ 2, 0, 0, 0, 0, 0, 0, 6, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 2 },
			{ 2, 0, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 0, 0, 0, 0, 0, 0, 2 },
			{ 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3 },
			{ 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3 },
			{ 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3 },
			{ 2, 0, 0, 0, 0, 0, 1, 0, 0, 2, 0, 0, 0, 0, 0, 1, 0, 0, 0, 2 },
			{ 2, 0, 0, 0, 0, 0, 1, 0, 0, 0, 0, 0, 2, 0, 0, 0, 0, 0, 0, 2 },
			{ 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 2, 0, 0, 0, 1, 0, 0, 2 },
			{ 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2 }
		};

		// Z2: Archivo de los Expedientes Castizos (Camara secreta en (14,2))
		mapas[2][2] = new int[][] {
			{ 2, 2, 2, 2, 2, 2, 2, 2, 3, 3, 3, 2, 2, 2, 2, 2, 2, 2, 2, 2 },
			{ 2, 0, 0, 0, 0, 0, 0, 0, 3, 3, 3, 0, 0, 0, 2, 0, 0, 0, 0, 2 },
			{ 2, 0, 1, 1, 0, 0, 0, 0, 3, 3, 3, 0, 0, 0, 2, 3, 3, 3, 0, 2 },
			{ 2, 0, 0, 0, 0, 5, 0, 0, 3, 3, 3, 0, 0, 0, 2, 2, 2, 2, 2, 2 },
			{ 2, 0, 0, 0, 0, 0, 0, 0, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3 },
			{ 2, 0, 1, 1, 0, 0, 0, 0, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3 },
			{ 2, 0, 1, 1, 0, 0, 0, 0, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3 },
			{ 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 0, 0, 2 },
			{ 2, 0, 0, 0, 0, 0, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 0, 0, 2 },
			{ 2, 0, 0, 0, 0, 0, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 2 },
			{ 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2 }
		};

		// Z3: Sala de Espera sin Sillas
		mapas[2][3] = new int[][] {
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

		// Z4: Puente de la Fotocopia Compulsada
		mapas[2][4] = new int[][] {
			{ 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2 },
			{ 2, 4, 4, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 4, 4, 0, 2 },
			{ 2, 4, 4, 0, 5, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 4, 4, 0, 2 },
			{ 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 2 },
			{ 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3 },
			{ 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3 },
			{ 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3 },
			{ 2, 0, 0, 0, 0, 0, 0, 0, 3, 3, 3, 0, 0, 0, 0, 0, 0, 0, 0, 2 },
			{ 2, 0, 4, 4, 0, 0, 0, 0, 3, 3, 3, 0, 0, 0, 0, 4, 4, 0, 0, 2 },
			{ 2, 0, 4, 4, 0, 0, 0, 0, 3, 3, 3, 0, 0, 0, 0, 4, 4, 0, 0, 2 },
			{ 2, 2, 2, 2, 2, 2, 2, 2, 3, 3, 3, 2, 2, 2, 2, 2, 2, 2, 2, 2 }
		};

		// Z5: Sotano de los Servidores Caidos
		mapas[2][5] = new int[][] {
			{ 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2 },
			{ 2, 0, 0, 0, 0, 0, 0, 2, 0, 0, 0, 2, 0, 0, 0, 0, 0, 0, 0, 2 },
			{ 2, 0, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 6, 0, 0, 0, 0, 2 },
			{ 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 2 },
			{ 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3 },
			{ 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3 },
			{ 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3 },
			{ 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 2, 0, 0, 2 },
			{ 2, 0, 1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 2, 0, 0, 2 },
			{ 2, 0, 1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 2 },
			{ 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2 }
		};

		// Z6: Antecamara de la Firma Digital
		mapas[2][6] = new int[][] {
			{ 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2 },
			{ 2, 0, 0, 0, 0, 0, 2, 0, 0, 0, 0, 0, 2, 0, 0, 0, 0, 0, 0, 2 },
			{ 2, 0, 5, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 2 },
			{ 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 2 },
			{ 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3 },
			{ 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3 },
			{ 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3 },
			{ 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 2 },
			{ 2, 0, 0, 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 2, 0, 0, 0, 2 },
			{ 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 2 },
			{ 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2 }
		};

		// Z7: Salon del Trono del Gran Interventor (Jefe Final Mundo 3)
		mapas[2][7] = new int[][] {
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
	}

	private void poblarNPCs() {
		// MUNDO 1
		npcs.add(new Npc2D("manolo", 0, 0, 5, 3, "Manolo el Tabernero", "Posadero del Dado Cojo",
				new Color(195, 115, 55), true, true));
		npcs.add(new Npc2D("angustias", 0, 0, 10, 3, "Doña Angustias", "Presidenta Honoraria",
				new Color(150, 80, 165), false, false));
		npcs.add(new Npc2D("fray", 0, 1, 10, 2, "Fray Choricero", "Ermitaño del Pinar",
				new Color(120, 85, 55), true, false));
		npcs.add(new Npc2D("chispas", 0, 3, 5, 2, "Buhonero Chispas", "Mercader Minero",
				new Color(65, 145, 175), true, true));
		npcs.add(new Npc2D("cronista", 0, 5, 5, 2, "Abuelo Eutiquio", "Cronista del Bloque",
				new Color(115, 130, 155), true, false));

		// MUNDO 2
		npcs.add(new Npc2D("pepe_chiringuito", 1, 0, 5, 3, "Pepe el Chiringuitero", "Maestro del Espeto",
				new Color(225, 155, 55), true, true));
		npcs.add(new Npc2D("puri_veraneante", 1, 0, 10, 3, "Doña Puri", "Veterana del Imserso",
				new Color(210, 95, 145), false, false));
		npcs.add(new Npc2D("chef_nigromante", 1, 3, 5, 2, "Chef Croqueton", "Alquimista del Buffet",
				new Color(110, 75, 155), true, true));
		npcs.add(new Npc2D("don_braulio", 1, 5, 5, 2, "Don Braulio", "Campeon del Bingo 1984",
				new Color(95, 145, 165), true, false));

		// MUNDO 3
		npcs.add(new Npc2D("merche_ventanilla", 2, 0, 5, 3, "Merche de Ventanilla", "Guardiana del Sello",
				new Color(85, 125, 175), false, true));
		npcs.add(new Npc2D("anselmo_gestor", 2, 0, 10, 3, "Don Anselmo", "Gestor Rebelde",
				new Color(145, 115, 75), true, false));
		npcs.add(new Npc2D("gestor_sombra", 2, 3, 5, 2, "El Tramitador", "Mercader de Impresos",
				new Color(75, 95, 130), true, true));
		npcs.add(new Npc2D("archivero_mayor", 2, 5, 5, 2, "Sabio Fulgencio", "Archivero Ancestral",
				new Color(135, 115, 165), true, false));
	}

	private void poblarCofres() {
		// MUNDO 1
		cofres.add(new Cofre2D("m1_c0", 0, 0, 2, 2, "Caja de Olivas de la Plaza", Rareza.COMUN,
				ReglasDnD.crearPocionSegura("Pocion de curacion (15p)"), false, false, 15));
		cofres.add(new Cofre2D("m1_c1", 0, 1, 17, 1, "Tocon Hueco del Pinar", Rareza.RARO,
				null, false, false, 20));
		cofres.add(new Cofre2D("m1_c2_tupper", 0, 2, 17, 2, "Despensa del Tupper", Rareza.RARO,
				ReglasDnD.crearPocionSegura("Elixir mixto (Vida y Defensa)"), false, true, 25));
		cofres.add(new Cofre2D("m1_c2_barril", 0, 2, 2, 1, "Barril de Reserva", Rareza.COMUN,
				null, false, false, 18));
		cofres.add(new Cofre2D("m1_c3", 0, 3, 17, 9, "Vagoneta de Contrabando", Rareza.EPICO,
				null, false, false, 35));
		cofres.add(new Cofre2D("m1_c4", 0, 4, 17, 1, "Archivador de Morosos", Rareza.RARO,
				null, false, false, 30));
		cofres.add(new Cofre2D("m1_c5", 0, 5, 17, 1, "Reliquia del Trastero", Rareza.LEGENDARIO,
				null, true, false, 50));
		cofres.add(new Cofre2D("m1_c6", 0, 6, 17, 1, "Baul del Patio de Luces", Rareza.EPICO,
				ReglasDnD.crearPocionSegura("Pocion de curacion (30p)"), false, false, 45));
		cofres.add(new Cofre2D("m1_c7_jefe", 0, 7, 17, 2, "Arca de las Derramas", Rareza.LEGENDARIO,
				null, true, false, 150));

		// MUNDO 2
		cofres.add(new Cofre2D("m2_c0", 1, 0, 2, 2, "Nevera Azul de Playa", Rareza.COMUN,
				ReglasDnD.crearPocionSegura("Pocion de curacion (15p)"), false, false, 25));
		cofres.add(new Cofre2D("m2_c1", 1, 1, 17, 1, "Sombrilla Enterrada", Rareza.RARO,
				null, false, false, 30));
		cofres.add(new Cofre2D("m2_c2_vip", 1, 2, 17, 2, "Taquilla VIP de Doña Puri", Rareza.EPICO,
				ReglasDnD.crearPocionSegura("Elixir mixto (Vida y Defensa)"), false, false, 55));
		cofres.add(new Cofre2D("m2_c3", 1, 3, 17, 9, "Bandeja de Langostinos Dorados", Rareza.EPICO,
				null, false, false, 45));
		cofres.add(new Cofre2D("m2_c4", 1, 4, 17, 1, "Anfora de Barro Termal", Rareza.RARO,
				null, false, false, 40));
		cofres.add(new Cofre2D("m2_c5", 1, 5, 17, 1, "Bombo de la Suerte", Rareza.LEGENDARIO,
				null, true, false, 65));
		cofres.add(new Cofre2D("m2_c6", 1, 6, 17, 1, "Maleta del Imserso", Rareza.EPICO,
				ReglasDnD.crearPocionSegura("Pocion de curacion (30p)"), false, false, 60));
		cofres.add(new Cofre2D("m2_c7_jefe", 1, 7, 17, 2, "Tesoro del Todo Incluido", Rareza.LEGENDARIO,
				null, true, false, 200));

		// MUNDO 3
		cofres.add(new Cofre2D("m3_c0", 2, 0, 2, 2, "Caja de Clips Sagrados", Rareza.RARO,
				ReglasDnD.crearPocionSegura("Pocion de curacion (30p)"), false, false, 35));
		cofres.add(new Cofre2D("m3_c1", 2, 1, 17, 1, "Buzon de Sugerencias", Rareza.EPICO,
				null, false, false, 50));
		cofres.add(new Cofre2D("m3_c2_exp", 2, 2, 17, 2, "Caja Fuerte del Expediente 001", Rareza.LEGENDARIO,
				ReglasDnD.crearLibroSegura("Libro de boost de fuerza"), false, false, 80));
		cofres.add(new Cofre2D("m3_c3", 2, 3, 17, 9, "Maquina Expendedora Rota", Rareza.EPICO,
				null, false, false, 65));
		cofres.add(new Cofre2D("m3_c4", 2, 4, 17, 3, "Maletin Compulsado", Rareza.EPICO,
				null, false, false, 70));
		cofres.add(new Cofre2D("m3_c5", 2, 5, 17, 1, "Servidor de Respaldo", Rareza.LEGENDARIO,
				null, true, false, 90));
		cofres.add(new Cofre2D("m3_c6", 2, 6, 17, 1, "Urna del Presupuesto", Rareza.LEGENDARIO,
				ReglasDnD.crearPocionSegura("Elixir mixto (Vida y Defensa)"), false, false, 95));
		cofres.add(new Cofre2D("m3_c7_jefe", 2, 7, 17, 2, "Arca Suprema del Catastro", Rareza.LEGENDARIO,
				null, true, false, 300));
	}

	private void poblarEventosMapa() {
		// MUNDO 1
		eventosMapa.add(new EventoMapa2D("m1_puerta_bodega", "PUERTA", 0, 2, 14, 2,
				"Puerta de la Despensa Morosa", "Cerrada con candado de comunidad.", null, "DES", 12));
		eventosMapa.add(new EventoMapa2D("m1_cartel_plaza", "CARTEL", 0, 0, 7, 3,
				"Bando Municipal", "Prohibido aparcar dragones en vado permanente.", "lore_m1_bando", "SAB", 8));
		eventosMapa.add(new EventoMapa2D("m1_cartel_facturas", "CARTEL", 0, 4, 8, 2,
				"Acta de la Junta 47-B", "El Dragon exige 800 monedas de oro para dorar los buzones.", "lore_m1_acta", "SAB", 10));
		eventosMapa.add(new EventoMapa2D("m1_cartel_patio", "CARTEL", 0, 6, 8, 2,
				"Pintada del Vecino Anonimo", "Consejo: cuando Don Dragon ruja en Fase 2, usa Guardia (3).", "lore_m1_secreto", "SAB", 10));
		eventosMapa.add(new EventoMapa2D("m1_trampa_pinar", "TRAMPA", 0, 1, 12, 5,
				"Cepo de Piñas Explosivas", "Trampa oculta entre la hojarasca.", null, "DES", 11));
		eventosMapa.add(new EventoMapa2D("m1_trampa_bodega", "TRAMPA", 0, 2, 9, 2,
				"Baldosa Resbaladiza de Aceite", "Cuidado con el paso en la bodega.", null, "DES", 12));
		eventosMapa.add(new EventoMapa2D("m1_trampa_mina", "TRAMPA", 0, 3, 11, 5,
				"Cable de Alarma Minero", "Un hilo tenso cruza la galeria.", null, "DES", 13));
		eventosMapa.add(new EventoMapa2D("m1_trampa_ruinas", "TRAMPA", 0, 5, 14, 5,
				"Runa de Derrama Sorpresa", "Sello magico en las losas antiguas.", null, "DES", 14));

		// MUNDO 2
		eventosMapa.add(new EventoMapa2D("m2_puerta_piscina", "PUERTA", 1, 2, 14, 2,
				"Cancelilla del Vestuario VIP", "Cerradura oxidada por el cloro.", null, "DES", 13));
		eventosMapa.add(new EventoMapa2D("m2_cartel_paseo", "CARTEL", 1, 0, 7, 3,
				"Normas de la Playa", "Reservar hamacas a las 6:00 AM conlleva maldicion arcana.", "lore_m2_playa", "SAB", 8));
		eventosMapa.add(new EventoMapa2D("m2_cartel_spa", "CARTEL", 1, 4, 8, 2,
				"Folleto del Balneario", "El Archimago Torremolinos hipnotizo a los turistas con pulseritas.", "lore_m2_pulsera", "SAB", 10));
		eventosMapa.add(new EventoMapa2D("m2_cartel_mirador", "CARTEL", 1, 6, 8, 2,
				"Placa del Mirador", "El Rey del Todo Incluido teme el acero frio y las salvaciones de CON.", "lore_m2_rey", "SAB", 11));
		eventosMapa.add(new EventoMapa2D("m2_trampa_arena", "TRAMPA", 1, 1, 10, 5,
				"Castillo de Arena Minado", "Un cubo de playa sospechosamente pesado.", null, "DES", 12));
		eventosMapa.add(new EventoMapa2D("m2_trampa_spa", "TRAMPA", 1, 4, 10, 5,
				"Chorros de Vapor Hirviendo", "Valvula de barro a punto de saltar.", null, "DES", 13));

		// MUNDO 3
		eventosMapa.add(new EventoMapa2D("m3_puerta_archivo", "PUERTA", 2, 2, 14, 2,
				"Puerta Blindada del Expediente 001", "Sellada con triple lacre ministerial.", null, "DES", 14));
		eventosMapa.add(new EventoMapa2D("m3_cartel_ticket", "CARTEL", 2, 0, 7, 3,
				"Pantalla de Turnos", "Turno actual: 0003. Su ticket: 9999. Tiempo estimado: 4 siglos.", "lore_m3_ticket", "SAB", 9));
		eventosMapa.add(new EventoMapa2D("m3_cartel_puente", "CARTEL", 2, 4, 8, 2,
				"Circular Interna 12/B", "Toda realidad fisica requiere fotocopia compulsada por duplicado.", "lore_m3_circular", "SAB", 11));
		eventosMapa.add(new EventoMapa2D("m3_cartel_antecamara", "CARTEL", 2, 6, 8, 2,
				"Grabado de la Firma Digital", "El Supremo Interventor domina el fuego fiscal en Fase 2.", "lore_m3_interventor", "SAB", 12));
		eventosMapa.add(new EventoMapa2D("m3_trampa_ventanilla", "TRAMPA", 2, 1, 11, 5,
				"Escanner Laser de Tasas", "Haz rojo que detecta bolsillos sin declarar.", null, "DES", 13));
		eventosMapa.add(new EventoMapa2D("m3_trampa_servidores", "TRAMPA", 2, 5, 11, 5,
				"Cableado de Alta Tension 404", "Chispas arcanas recorren el suelo tecnico.", null, "DES", 14));
	}

	private void poblarEnemigos() {
		// ==================== MUNDO 1 (8 ZONAS) ====================
		// Z1: Bosque
		enemigos.add(new Enemigo2D("m1_cobrador", 0, 1, 6, 5,
				"Cobrador del Fracaso", "¡Traigo una notificacion certificada para Paco!",
				18, 11, 3, 6, 1, 1, 30, 14, Rareza.COMUN,
				RangoEnemigo.NORMAL, new Color(185, 85, 65), "COBRADOR", ComportamientoIA.PATRULLA_H,
				"Burofax Cortante", "SAB", 11, EstadoAlterado.MIEDO));
		enemigos.add(new Enemigo2D("m1_ardilla", 0, 1, 14, 2,
				"Ardilla Inspectora", "¡Esas bellotas no estan declaradas!",
				16, 12, 4, 4, 2, 3, 28, 12, Rareza.COMUN,
				RangoEnemigo.NORMAL, new Color(165, 105, 50), "ARDILLA", ComportamientoIA.ACECHADOR,
				"Mordisco Fiscal", "CON", 11, EstadoAlterado.NINGUNO));
		enemigos.add(new Enemigo2D("m1_miniboss_bosque", 0, 1, 17, 5,
				"Guardabosques de la Derrama", "¡Nadie cruza el Pinar sin pagar cuota!",
				36, 13, 5, 8, 2, 2, 65, 35, Rareza.RARO,
				RangoEnemigo.MINIBOSS, new Color(45, 135, 75), "GUARDIAN", ComportamientoIA.GUARDIAN,
				"Multa Forestal", "SAB", 12, EstadoAlterado.MIEDO));

		// Z2: Bodega
		enemigos.add(new Enemigo2D("m1_rata", 0, 2, 4, 5,
				"Rata Morosa Gigante", "¡Chiii! ¡Esta tortilla ahora es nuestra!",
				20, 11, 4, 6, 1, 2, 32, 15, Rareza.COMUN,
				RangoEnemigo.NORMAL, new Color(120, 105, 115), "RATA", ComportamientoIA.ACECHADOR,
				"Aliento de Queso Viejo", "CON", 11, EstadoAlterado.QUEMADURA));
		enemigos.add(new Enemigo2D("m1_barril", 0, 2, 12, 5,
				"Barril de Vinagre Poseido", "¡Gluglu! ¡Te voy a avinagrar el dia!",
				24, 12, 4, 6, 2, 0, 36, 18, Rareza.RARO,
				RangoEnemigo.NORMAL, new Color(135, 75, 45), "BARRIL", ComportamientoIA.PATRULLA_V,
				"Chorro Acido", "DES", 12, EstadoAlterado.QUEMADURA));

		// Z3: Minas
		enemigos.add(new Enemigo2D("m1_murcielago", 0, 3, 6, 5,
				"Murcielago del 21% IVA", "¡Chillido recaudatorio en la oscuridad!",
				24, 13, 5, 6, 2, 3, 40, 20, Rareza.RARO,
				RangoEnemigo.NORMAL, new Color(95, 75, 135), "MURCIELAGO", ComportamientoIA.PATRULLA_H,
				"Ultrasonido Impositivo", "SAB", 12, EstadoAlterado.ATURDIDO));
		enemigos.add(new Enemigo2D("m1_golem", 0, 3, 14, 2,
				"Golem de Embutido Curado", "¡Soy puro pimenton y roca!",
				30, 14, 5, 8, 2, 0, 45, 22, Rareza.RARO,
				RangoEnemigo.NORMAL, new Color(175, 65, 55), "GOLEM", ComportamientoIA.ACECHADOR,
				"Aplastamiento Iberico", "CON", 13, EstadoAlterado.ATURDIDO));
		enemigos.add(new Enemigo2D("m1_miniboss_chorizo", 0, 3, 16, 5,
				"Capataz del Chorizo", "¡Esta mina es propiedad privada de Don Dragon!",
				46, 14, 6, 8, 3, 2, 85, 45, Rareza.EPICO,
				RangoEnemigo.MINIBOSS, new Color(195, 75, 40), "CAPATAZ", ComportamientoIA.GUARDIAN,
				"Martillazo de Cantimpalo", "CON", 13, EstadoAlterado.ATURDIDO));

		// Z4: Galeria de Facturas
		enemigos.add(new Enemigo2D("m1_archivador", 0, 4, 10, 5,
				"Archivador de Recargos", "¡CLACK! ¡Intereses de demora del 300%!",
				32, 14, 5, 8, 2, 1, 50, 25, Rareza.RARO,
				RangoEnemigo.NORMAL, new Color(110, 120, 140), "ARCHIVO", ComportamientoIA.PATRULLA_V,
				"Cajonazo Burocratico", "DES", 12, EstadoAlterado.ATURDIDO));

		// Z5: Ruinas
		enemigos.add(new Enemigo2D("m1_armadura", 0, 5, 11, 5,
				"Armadura de Portero Automatico", "¡BZZZ! ¡Acceso denegado sin llave magnetica!",
				34, 15, 6, 8, 3, 1, 55, 28, Rareza.EPICO,
				RangoEnemigo.NORMAL, new Color(115, 135, 160), "ARMADURA", ComportamientoIA.PATRULLA_V,
				"Descarga de Interfono", "CON", 13, EstadoAlterado.ATURDIDO));
		enemigos.add(new Enemigo2D("m1_miniboss_presidente", 0, 5, 17, 5,
				"Vicepresidente de la Escalera", "¡Tengo el acta firmada y no pienso ceder!",
				54, 15, 7, 10, 3, 2, 100, 55, Rareza.EPICO,
				RangoEnemigo.MINIBOSS, new Color(145, 55, 165), "VICEPRESI", ComportamientoIA.GUARDIAN,
				"Lectura del Reglamento", "SAB", 14, EstadoAlterado.MIEDO));

		// Z6: Patio de Luces
		enemigos.add(new Enemigo2D("m1_gargola", 0, 6, 12, 5,
				"Gargola de Tendedero", "¡Nadie tiende sabanas en domingo sin permiso!",
				38, 15, 6, 8, 3, 2, 65, 32, Rareza.EPICO,
				RangoEnemigo.NORMAL, new Color(130, 130, 145), "GARGOLA", ComportamientoIA.ACECHADOR,
				"Latigazo de Pinza", "DES", 13, EstadoAlterado.MIEDO));

		// Z7: Jefe Final Mundo 1
		enemigos.add(new Enemigo2D("m1_jefe_dragon", 0, 7, 14, 5,
				"Don Dragon de la Comunidad", "¡La derrama de 800 monedas es INAPELABLE, Paco!",
				95, 16, 8, 10, 4, 3, 250, 200, Rareza.LEGENDARIO,
				RangoEnemigo.JEFE_FINAL, new Color(215, 50, 45), "JEFE M1", ComportamientoIA.GUARDIAN,
				"Aliento de Derrama Extraordinaria", "CON", 14, EstadoAlterado.QUEMADURA));

		// ==================== MUNDO 2 (8 ZONAS) ====================
		// Z1: Playa
		enemigos.add(new Enemigo2D("m2_cangrejo", 1, 1, 7, 5,
				"Cangrejo Pinza-Multa", "¡Clac-clac! ¡Esta parcela de arena es privada!",
				28, 13, 5, 8, 2, 2, 45, 22, Rareza.RARO,
				RangoEnemigo.NORMAL, new Color(215, 75, 55), "CANGREJO", ComportamientoIA.PATRULLA_H,
				"Tenaza Recaudadora", "CON", 12, EstadoAlterado.NINGUNO));
		enemigos.add(new Enemigo2D("m2_miniboss_hamaca", 1, 1, 17, 5,
				"Capitan Hamaca", "¡Puse mi toalla a las cinco de la mañana!",
				52, 14, 6, 8, 3, 2, 95, 50, Rareza.EPICO,
				RangoEnemigo.MINIBOSS, new Color(225, 135, 45), "HAMACA", ComportamientoIA.GUARDIAN,
				"Parasol Giratorio", "DES", 13, EstadoAlterado.ATURDIDO));

		// Z2: Piscina
		enemigos.add(new Enemigo2D("m2_flotador", 1, 2, 6, 5,
				"Flotador Flamenco Poseido", "¡Floto con furia veraniega!",
				30, 13, 5, 8, 2, 3, 48, 24, Rareza.RARO,
				RangoEnemigo.NORMAL, new Color(235, 95, 165), "FLAMENCO", ComportamientoIA.ACECHADOR,
				"Salpicadura de Cloro", "CON", 12, EstadoAlterado.QUEMADURA));

		// Z3: Buffet
		enemigos.add(new Enemigo2D("m2_langostino", 1, 3, 7, 5,
				"Langostino Zombi", "¡Aun estoy congelado por dentro!",
				34, 14, 6, 8, 2, 2, 55, 28, Rareza.RARO,
				RangoEnemigo.NORMAL, new Color(205, 85, 75), "MARISCO", ComportamientoIA.PATRULLA_H,
				"Bigotazo Helado", "CON", 13, EstadoAlterado.ATURDIDO));
		enemigos.add(new Enemigo2D("m2_miniboss_maitre", 1, 3, 16, 5,
				"Maitre del Todo Incluido", "¡Prohibido llevarse bollos en servilleta!",
				62, 15, 7, 10, 3, 2, 115, 65, Rareza.EPICO,
				RangoEnemigo.MINIBOSS, new Color(155, 55, 115), "MAITRE", ComportamientoIA.GUARDIAN,
				"Cuenta Abultada", "SAB", 14, EstadoAlterado.MIEDO));

		// Z4: Spas
		enemigos.add(new Enemigo2D("m2_lodo", 1, 4, 11, 5,
				"Elemental de Barro Termal", "¡Tratamiento facial a golpetazos!",
				38, 14, 6, 8, 3, 1, 60, 30, Rareza.EPICO,
				RangoEnemigo.NORMAL, new Color(130, 105, 75), "BARRO", ComportamientoIA.ACECHADOR,
				"Mascarilla Hirviendo", "CON", 13, EstadoAlterado.QUEMADURA));

		// Z5: Bingo
		enemigos.add(new Enemigo2D("m2_bola90", 1, 5, 10, 5,
				"Bola del 90 Rodante", "¡EL ABUELO! ¡Aplastando tobillos desde 1970!",
				42, 15, 6, 8, 3, 3, 68, 35, Rareza.EPICO,
				RangoEnemigo.NORMAL, new Color(220, 210, 175), "BOLA 90", ComportamientoIA.PATRULLA_V,
				"Rebote de Carton", "DES", 13, EstadoAlterado.ATURDIDO));
		enemigos.add(new Enemigo2D("m2_miniboss_bingo", 1, 5, 17, 5,
				"Locutor del Bingo Eterno", "¡LINEA NO VALIDA! ¡SEGUIMOS PARA BINGO!",
				68, 16, 7, 10, 4, 2, 130, 75, Rareza.EPICO,
				RangoEnemigo.MINIBOSS, new Color(185, 65, 145), "LOCUTOR", ComportamientoIA.GUARDIAN,
				"Cantico Hipnotico", "SAB", 14, EstadoAlterado.MIEDO));

		// Z6: Mirador
		enemigos.add(new Enemigo2D("m2_guardia_vip", 1, 6, 12, 5,
				"Portero de Discoteca Playera", "¡Con chanclas no pasas al Solarium!",
				46, 16, 7, 8, 3, 2, 75, 40, Rareza.EPICO,
				RangoEnemigo.NORMAL, new Color(65, 75, 105), "SEGURATA", ComportamientoIA.GUARDIAN,
				"Derecho de Admision", "CON", 14, EstadoAlterado.MIEDO));

		// Z7: Jefe Final Mundo 2
		enemigos.add(new Enemigo2D("m2_jefe_torremolinos", 1, 7, 14, 5,
				"Archimago Torremolinos", "¡Tu pulserita ha caducado, Paco! ¡Paga el suplemento!",
				125, 17, 9, 10, 5, 3, 340, 280, Rareza.LEGENDARIO,
				RangoEnemigo.JEFE_FINAL, new Color(235, 130, 35), "JEFE M2", ComportamientoIA.GUARDIAN,
				"Oleada de Suplemento Termal", "CON", 15, EstadoAlterado.QUEMADURA));

		// ==================== MUNDO 3 (8 ZONAS) ====================
		// Z1: Ventanillas
		enemigos.add(new Enemigo2D("m3_impresora", 2, 1, 7, 5,
				"Impresora Atascada Infernal", "¡PC LOAD LETTER! ¡Tinta en tus ojos!",
				40, 15, 6, 8, 3, 2, 65, 35, Rareza.EPICO,
				RangoEnemigo.NORMAL, new Color(90, 95, 110), "IMPRESORA", ComportamientoIA.PATRULLA_H,
				"Chorro de Toner Negro", "DES", 13, EstadoAlterado.QUEMADURA));
		enemigos.add(new Enemigo2D("m3_miniboss_negociado", 2, 1, 17, 5,
				"Jefe de Negociado", "¡Le falta la poliza azul del año pasado!",
				72, 16, 8, 10, 4, 2, 140, 80, Rareza.EPICO,
				RangoEnemigo.MINIBOSS, new Color(75, 105, 165), "NEGOCIADO", ComportamientoIA.GUARDIAN,
				"Vuelva Usted Mañana", "SAB", 14, EstadoAlterado.MIEDO));

		// Z2: Archivo
		enemigos.add(new Enemigo2D("m3_legajo", 2, 2, 6, 5,
				"Legajo Viviente de 900 Folios", "¡Te sepultare en anexos!",
				44, 15, 7, 8, 3, 2, 72, 38, Rareza.EPICO,
				RangoEnemigo.NORMAL, new Color(175, 155, 115), "LEGAJO", ComportamientoIA.ACECHADOR,
				"Corte de Papel", "DES", 14, EstadoAlterado.NINGUNO));

		// Z3: Sala de Espera
		enemigos.add(new Enemigo2D("m3_reloj", 2, 3, 7, 5,
				"Reloj de Arena Parado", "¡Aqui el tiempo no corre pero tu vida si!",
				48, 16, 7, 8, 3, 3, 80, 42, Rareza.EPICO,
				RangoEnemigo.NORMAL, new Color(165, 135, 65), "RELOJ", ComportamientoIA.PATRULLA_H,
				"Tic-Tac Desesperante", "SAB", 14, EstadoAlterado.ATURDIDO));
		enemigos.add(new Enemigo2D("m3_miniboss_hacienda", 2, 3, 16, 5,
				"Inspector de Hacienda Astral", "¡Declarame hasta las migas de la tortilla!",
				82, 17, 8, 10, 4, 3, 165, 95, Rareza.LEGENDARIO,
				RangoEnemigo.MINIBOSS, new Color(55, 75, 135), "INSPECTOR", ComportamientoIA.GUARDIAN,
				"Embargo Preventivo", "SAB", 15, EstadoAlterado.MIEDO));

		// Z4: Puente Fotocopia
		enemigos.add(new Enemigo2D("m3_trituradora", 2, 4, 11, 5,
				"Trituradora de Papel Maldita", "¡BRRRRR! ¡Dame tus derechos ciudadanos!",
				52, 16, 7, 10, 3, 2, 88, 48, Rareza.EPICO,
				RangoEnemigo.NORMAL, new Color(85, 90, 100), "TRITURADORA", ComportamientoIA.ACECHADOR,
				"Engranaje Voraz", "CON", 14, EstadoAlterado.ATURDIDO));

		// Z5: Servidores
		enemigos.add(new Enemigo2D("m3_gremlin404", 2, 5, 10, 5,
				"Gremlin del Error 404", "¡Pagina no encontrada! ¡Cita previa anulada!",
				56, 17, 8, 10, 4, 4, 95, 52, Rareza.EPICO,
				RangoEnemigo.NORMAL, new Color(65, 165, 125), "ERROR 404", ComportamientoIA.PATRULLA_V,
				"Pantalla Azul", "SAB", 14, EstadoAlterado.ATURDIDO));
		enemigos.add(new Enemigo2D("m3_miniboss_sysadmin", 2, 5, 17, 5,
				"Administrador de Sistemas Arcanos", "¡El sistema se ha caido justo cuando te tocaba!",
				92, 17, 9, 10, 5, 3, 190, 110, Rareza.LEGENDARIO,
				RangoEnemigo.MINIBOSS, new Color(95, 65, 165), "SYSADMIN", ComportamientoIA.GUARDIAN,
				"Reinicio Forzoso", "CON", 15, EstadoAlterado.ATURDIDO));

		// Z6: Antecamara
		enemigos.add(new Enemigo2D("m3_automata", 2, 6, 12, 5,
				"Automata Notarial", "¡Fe publica a golpes de mazo!",
				62, 17, 8, 10, 4, 2, 110, 60, Rareza.EPICO,
				RangoEnemigo.NORMAL, new Color(155, 145, 125), "NOTARIO", ComportamientoIA.GUARDIAN,
				"Sellado Compulsivo", "CON", 15, EstadoAlterado.MIEDO));

		// Z7: Jefe Final Mundo 3
		enemigos.add(new Enemigo2D("m3_jefe_interventor", 2, 7, 14, 5,
				"Supremo Interventor Burocratico", "¡Tu existencia carece de sello oficial, Paco!",
				160, 18, 10, 12, 5, 4, 500, 400, Rareza.LEGENDARIO,
				RangoEnemigo.JEFE_FINAL, new Color(135, 45, 185), "JEFE M3", ComportamientoIA.GUARDIAN,
				"Decreto Ley de Aniquilacion Fiscal", "CON", 16, EstadoAlterado.QUEMADURA));
	}

	private void poblarTiendas() {
		// Mundo 1 - Manolo (Plaza)
		catalogoTaberna.add(new ObjetoTienda("POCION", "Pocion de curacion (15p)", "Pocion de Curacion (+15 PV)", 15, 5));
		catalogoTaberna.add(new ObjetoTienda("POCION", "Pocion de curacion (30p)", "Pocion Mayor (+30 PV)", 30, 3));
		catalogoTaberna.add(new ObjetoTienda("POCION", "Frasco de acido debil", "Frasco de Acido (Arrojadizo)", 20, 3));
		catalogoTaberna.add(new ObjetoTienda("ARMA", "Espada comun", "Espada de Acero", 35, 2));
		catalogoTaberna.add(new ObjetoTienda("ARMADURA", "Armadura de cuero", "Cota de Cuero Reforzado", 40, 2));
		catalogoTaberna.add(new ObjetoTienda("ARMADURA", "Escudo de madera", "Escudo de Roble (+2 CA)", 30, 2));

		// Mundo 1 - Chispas (Minas)
		catalogoMinas.add(new ObjetoTienda("POCION", "Pocion de curacion (30p)", "Pocion Mayor (+30 PV)", 28, 4));
		catalogoMinas.add(new ObjetoTienda("POCION", "Elixir mixto (Vida y Defensa)", "Elixir Mixto (PV + CA)", 45, 2));
		catalogoMinas.add(new ObjetoTienda("POCION", "Fuego alquimico", "Fuego Alquimico (Arrojadizo)", 35, 3));
		catalogoMinas.add(new ObjetoTienda("ARMADURA", "Armadura de hierro", "Armadura Pesada de Hierro", 75, 1));
		catalogoMinas.add(new ObjetoTienda("LIBRO", "Libro de boost de fuerza", "Manual de Fuerza (+2 FUE)", 65, 1));
		catalogoMinas.add(new ObjetoTienda("LIBRO", "Libro de boost de constitucion", "Tratado de Salud (+2 CON)", 65, 1));

		// Mundo 2 - Pepe el Chiringuitero (Paseo Maritimo)
		catalogoChiringuito.add(new ObjetoTienda("POCION", "Pocion de curacion (30p)", "Gazpacho Curativo (+30 PV)", 28, 5));
		catalogoChiringuito.add(new ObjetoTienda("POCION", "Elixir mixto (Vida y Defensa)", "Crema Solar Arcana (PV + CA)", 45, 3));
		catalogoChiringuito.add(new ObjetoTienda("ARMA", "Sarten de hierro de la abuela", "Sarten Espetera de Hierro", 70, 1));
		catalogoChiringuito.add(new ObjetoTienda("ARMADURA", "Escudo de madera", "Tabla de Surf Reforzada", 35, 2));
		catalogoChiringuito.add(new ObjetoTienda("LIBRO", "Libro de boost de destreza", "Guia de Esquivar Sombrillas (+2 DES)", 65, 1));

		// Mundo 2 - Chef Croqueton (Buffet)
		catalogoBuffet.add(new ObjetoTienda("POCION", "Pocion de curacion (30p)", "Caldo de Croqueta (+30 PV)", 26, 5));
		catalogoBuffet.add(new ObjetoTienda("POCION", "Fuego alquimico", "Salsa Brava Infernal (Arrojadizo)", 35, 4));
		catalogoBuffet.add(new ObjetoTienda("ARMADURA", "Armadura de hierro", "Delantal Blindado de Acero", 75, 1));
		catalogoBuffet.add(new ObjetoTienda("LIBRO", "Libro de boost de carisma", "Arte de Colarse en el Buffet (+2 CAR)", 65, 1));
		catalogoBuffet.add(new ObjetoTienda("LIBRO", "Libro de boost de sabiduria", "Almanaque del Imserso (+2 SAB)", 65, 1));

		// Mundo 3 - Merche de Ventanilla (Vestibulo)
		catalogoVentanilla.add(new ObjetoTienda("POCION", "Pocion de curacion (30p)", "Cafe de Maquina Doble (+30 PV)", 28, 6));
		catalogoVentanilla.add(new ObjetoTienda("POCION", "Elixir mixto (Vida y Defensa)", "Sello Oficial Protector (PV + CA)", 45, 3));
		catalogoVentanilla.add(new ObjetoTienda("POCION", "Fuego alquimico", "Tinta Acida Ministerial", 35, 4));
		catalogoVentanilla.add(new ObjetoTienda("LIBRO", "Libro de boost de inteligencia", "Ley Procedimental (+2 INT)", 70, 1));
		catalogoVentanilla.add(new ObjetoTienda("LIBRO", "Libro de boost de sabiduria", "Manual de Paciencia Infinita (+2 SAB)", 70, 1));

		// Mundo 3 - El Tramitador (Sala de Espera)
		catalogoGestor.add(new ObjetoTienda("POCION", "Pocion de curacion (30p)", "Pocion Mayor (+30 PV)", 25, 6));
		catalogoGestor.add(new ObjetoTienda("POCION", "Elixir mixto (Vida y Defensa)", "Elixir Mixto (PV + CA)", 42, 3));
		catalogoGestor.add(new ObjetoTienda("ARMA", "Sarten de hierro de la abuela", "Mazo de Sello Compulsado", 85, 1));
		catalogoGestor.add(new ObjetoTienda("LIBRO", "Tomo de combate", "Tomo Supremo de Combate (+2 FUE/CON)", 110, 1));
	}

	/**
	 * Garantiza que todas las entradas/salidas entre zonas y posiciones clave sean siempre pisables.
	 */
	private void asegurarSpawnsYConexiones() {
		for (int m = 0; m < TOTAL_MUNDOS; m++) {
			for (int z = 0; z < ZONAS_POR_MUNDO; z++) {
				// Spawn seguro de entrada en Zona 0
				if (z == 0) {
					mapas[m][z][5][4] = CAMINO;
					mapas[m][z][5][3] = CAMINO;
				}
				// Pasillo Oeste libre en zonas que tienen entrada Oeste (1,3,4,5,6,7)
				if (z == 1 || z == 3 || z == 4 || z == 5 || z == 6 || z == 7) {
					for (int f = 4; f <= 6; f++) {
						mapas[m][z][f][0] = CAMINO;
						mapas[m][z][f][1] = CAMINO;
					}
				}
				// Pasillo Este libre en zonas que tienen salida Este (0,1,2,4,5,6)
				if (z == 0 || z == 1 || z == 2 || z == 4 || z == 5 || z == 6) {
					for (int f = 4; f <= 6; f++) {
						mapas[m][z][f][PanelJuego.COLS - 1] = CAMINO;
						mapas[m][z][f][PanelJuego.COLS - 2] = CAMINO;
					}
				}
				// Pasillo Sur libre en zonas 0 y 4
				if (z == 0 || z == 4) {
					for (int c = 8; c <= 10; c++) {
						mapas[m][z][PanelJuego.FILAS - 1][c] = CAMINO;
						mapas[m][z][PanelJuego.FILAS - 2][c] = CAMINO;
					}
				}
				// Pasillo Norte libre en zonas 2 y 3
				if (z == 2 || z == 3) {
					for (int c = 8; c <= 10; c++) {
						mapas[m][z][0][c] = CAMINO;
						mapas[m][z][1][c] = CAMINO;
					}
				}
			}
		}
	}

	public boolean esPosicionSegura(int mundo, int zona, double x, double y, int tam) {
		if (mundo < 0 || mundo >= TOTAL_MUNDOS || zona < 0 || zona >= ZONAS_POR_MUNDO) return false;
		int izq = (int) (x + 4);
		int der = (int) (x + tam - 4);
		int arr = (int) (y + 4);
		int aba = (int) (y + tam - 4);
		if (izq < 0 || arr < 0 || der >= PanelJuego.ANCHO || aba >= PanelJuego.MAPA_ALTO) return false;

		int[][] mapa = mapas[mundo][zona];
		int[] cols = { izq / PanelJuego.TILE, der / PanelJuego.TILE };
		int[] filas = { arr / PanelJuego.TILE, aba / PanelJuego.TILE };
		for (int f : filas) {
			for (int c : cols) {
				int t = mapa[f][c];
				if (t == ARBOL || t == ROCA || t == AGUA) return false;
			}
		}
		return true;
	}

	public void viajarAMundo(int destinoMundo, PanelJuego panel) {
		if (destinoMundo < 0 || destinoMundo >= TOTAL_MUNDOS) return;
		this.mundoActual = destinoMundo;
		this.zonaActual = 0;
		panel.colocarJugadorEnSpawnSeguro(4 * PanelJuego.TILE + 8, 5 * PanelJuego.TILE + 8);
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

	public int contarJefesFinalesDerrotados() {
		int total = 0;
		for (Enemigo2D en : enemigos) {
			if (en.esJefeFinal() && en.derrotado) {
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