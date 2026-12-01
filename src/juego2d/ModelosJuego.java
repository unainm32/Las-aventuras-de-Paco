package juego2d;

import java.awt.Color;

import paco.Item;
import paco.Rareza;
import paco.TipoItem;

public class ModelosJuego {

	public enum EstadoJuego {
		MENU,
		CREAR_PERSONAJE,
		INTRO,
		JUGANDO,
		COMBATE,
		INVENTARIO,
		TIENDA,
		FICHA_AYUDA,
		VICTORIA,
		GAME_OVER
	}

	public enum ComportamientoIA {
		PATRULLA_H,
		PATRULLA_V,
		ACECHADOR,
		GUARDIAN
	}

	public enum RolCombateClase {
		MARCIAL_PESADO,
		FURTIVO_AGIL,
		ARCANO,
		DIVINO_SOPORTE
	}

	public enum EstadoTemporal {
		ATURDIDO,
		MIEDO,
		QUEMADURA,
		DEFENSA,
		BENDECIDO
	}

	public interface ContextoJuego {
		void agregarLog(String texto);
		void agregarTextoFlotante(double x, double y, String texto, Color color);
		void activarShake(int frames);
		void ganarExperiencia(int xp);
		void iniciarCombateCon(Enemigo2D enemigo);
		void abrirTienda();
	}

	public static class TiradaVisual {
		public int d20;
		public String titulo;
		public String detalle;
		public boolean critico;
		public boolean pifia;
		public int framesRestantes;
		public int framesGiro;

		public void lanzar(int d20, String titulo, String detalle) {
			this.d20 = d20;
			this.titulo = titulo;
			this.detalle = detalle;
			this.critico = (d20 == 20);
			this.pifia = (d20 == 1);
			this.framesGiro = 18;
			this.framesRestantes = 220;
		}
	}

	public static class TextoFlotante {
		public double x;
		public double y;
		public String texto;
		public Color color;
		public int framesRestantes;

		public TextoFlotante(double x, double y, String texto, Color color) {
			this.x = x;
			this.y = y;
			this.texto = texto;
			this.color = color;
			this.framesRestantes = 65;
		}
	}

	public static class Cofre2D {
		public int zona;
		public int col;
		public int fila;
		public boolean abierto;
		public boolean esMeme;
		public boolean contieneTupperMision;
		public int oroExtra;
		public Rareza rareza;
		public Item contenidoFijo;
		public String nombre;

		public Cofre2D(int zona, int col, int fila, String nombre, Rareza rareza,
				Item contenidoFijo, boolean esMeme, boolean contieneTupperMision, int oroExtra) {
			this.zona = zona;
			this.col = col;
			this.fila = fila;
			this.nombre = nombre;
			this.rareza = rareza;
			this.contenidoFijo = contenidoFijo;
			this.esMeme = esMeme;
			this.contieneTupperMision = contieneTupperMision;
			this.oroExtra = oroExtra;
			this.abierto = false;
		}

		public Item obtenerBotin() {
			if (contenidoFijo != null) {
				return contenidoFijo;
			}
			if (esMeme) {
				return ReglasDnD.crearObjetoMemeAleatorio();
			}
			return Item.obtenerItemAleatorio(rareza);
		}
	}

	public static class Npc2D {
		public String id;
		public int zona;
		public int col;
		public int fila;
		public String nombre;
		public String titulo;
		public Color colorRopa;
		public boolean tieneBigote;
		public boolean esMercader;

		public Npc2D(String id, int zona, int col, int fila, String nombre, String titulo,
				Color colorRopa, boolean tieneBigote, boolean esMercader) {
			this.id = id;
			this.zona = zona;
			this.col = col;
			this.fila = fila;
			this.nombre = nombre;
			this.titulo = titulo;
			this.colorRopa = colorRopa;
			this.tieneBigote = tieneBigote;
			this.esMercader = esMercader;
		}
	}

	public static class EventoMapa2D {
		public String id;
		public String tipo; // "TRAMPA" o "PUERTA"
		public int zona;
		public int col;
		public int fila;
		public String nombre;
		public String statCheck;
		public int cd;
		public boolean detectado;
		public boolean resuelto;

		public EventoMapa2D(String id, String tipo, int zona, int col, int fila,
				String nombre, String statCheck, int cd) {
			this.id = id;
			this.tipo = tipo;
			this.zona = zona;
			this.col = col;
			this.fila = fila;
			this.nombre = nombre;
			this.statCheck = statCheck;
			this.cd = cd;
			this.detectado = tipo.equals("PUERTA");
			this.resuelto = false;
		}
	}

	public static class ArticuloTienda {
		public String nombre;
		public String descripcion;
		public int precioOro;
		public TipoItem tipoItem;
		public String claveCreacion;
		public Rareza rareza;

		public ArticuloTienda(String nombre, String descripcion, int precioOro,
				TipoItem tipoItem, String claveCreacion, Rareza rareza) {
			this.nombre = nombre;
			this.descripcion = descripcion;
			this.precioOro = precioOro;
			this.tipoItem = tipoItem;
			this.claveCreacion = claveCreacion;
			this.rareza = rareza;
		}

		public Item crearInstanciaItem() {
			if (tipoItem == TipoItem.ARMA) {
				return Item.crearArma(claveCreacion);
			} else if (tipoItem == TipoItem.ARMADURA) {
				return Item.crearArmadura(claveCreacion);
			} else if (tipoItem == TipoItem.POCION) {
				return Item.crearPocion(claveCreacion);
			} else if (tipoItem == TipoItem.LIBRO) {
				return Item.crearLibro(claveCreacion);
			}
			return null;
		}
	}

	public static class Enemigo2D {
		public int zona;
		public double x;
		public double y;
		public double origenX;
		public double origenY;
		public double velocidadPatrulla;
		public int direccionPatrulla = 1;
		public ComportamientoIA ia;
		public boolean enAlerta = false;

		public String nombre;
		public String fraseEntrada;
		public String ataqueEspecialNombre;
		public String statSalvacion; // "SAB" o "CON"
		public int cdSalvacion;
		public EstadoTemporal estadoAplicadoEspecial;

		public int vidaMax;
		public int vida;
		public int ca;
		public int bonoAtaque;
		public int dadoDano;
		public int bonoDano;
		public int modIniciativa;
		public int xpRecompensa;
		public int oroRecompensa;
		public Rareza rarezaDrop;
		public boolean esMinijefe;
		public boolean esJefe;
		public boolean fase2Activada;
		public boolean sueltaSelloComunidad;
		public boolean derrotado;
		public Color colorPrincipal;
		public String tipoVisual;

		// Estados temporales en combate
		public int turnosAturdido = 0;
		public int turnosMiedo = 0;
		public int turnosQuemadura = 0;

		public Enemigo2D(int zona, int col, int fila, String nombre, String fraseEntrada,
				int vidaMax, int ca, int bonoAtaque, int dadoDano, int bonoDano,
				int modIniciativa, int xpRecompensa, int oroRecompensa, Rareza rarezaDrop,
				boolean esMinijefe, boolean esJefe, Color colorPrincipal, String tipoVisual,
				ComportamientoIA ia, String ataqueEspecialNombre, String statSalvacion,
				int cdSalvacion, EstadoTemporal estadoAplicadoEspecial) {
			this.zona = zona;
			this.x = col * 48 + 6;
			this.y = fila * 48 + 6;
			this.origenX = this.x;
			this.origenY = this.y;
			this.ia = ia;
			this.velocidadPatrulla = (esJefe || esMinijefe) ? 0.0
					: (ia == ComportamientoIA.ACECHADOR ? 1.15 : 0.85);
			this.nombre = nombre;
			this.fraseEntrada = fraseEntrada;
			this.vidaMax = vidaMax;
			this.vida = vidaMax;
			this.ca = ca;
			this.bonoAtaque = bonoAtaque;
			this.dadoDano = dadoDano;
			this.bonoDano = bonoDano;
			this.modIniciativa = modIniciativa;
			this.xpRecompensa = xpRecompensa;
			this.oroRecompensa = oroRecompensa;
			this.rarezaDrop = rarezaDrop;
			this.esMinijefe = esMinijefe;
			this.esJefe = esJefe;
			this.fase2Activada = false;
			this.sueltaSelloComunidad = false;
			this.derrotado = false;
			this.colorPrincipal = colorPrincipal;
			this.tipoVisual = tipoVisual;
			this.ataqueEspecialNombre = ataqueEspecialNombre;
			this.statSalvacion = statSalvacion;
			this.cdSalvacion = cdSalvacion;
			this.estadoAplicadoEspecial = estadoAplicadoEspecial;
		}

		public void limpiarEstados() {
			turnosAturdido = 0;
			turnosMiedo = 0;
			turnosQuemadura = 0;
		}

		public String textoEstados() {
			StringBuilder sb = new StringBuilder();
			if (turnosAturdido > 0) sb.append("[ATURDIDO:").append(turnosAturdido).append("] ");
			if (turnosMiedo > 0) sb.append("[MIEDO:").append(turnosMiedo).append("] ");
			if (turnosQuemadura > 0) sb.append("[ARDIENDO:").append(turnosQuemadura).append("] ");
			return sb.toString().trim();
		}
	}
}