package juego2d;

import java.awt.Color;

import paco.Item;
import paco.Rareza;

public class ModelosMundo {

	public enum ComportamientoIA {
		PATRULLA_H,
		PATRULLA_V,
		ACECHADOR,
		GUARDIAN
	}

	public enum RangoEnemigo {
		NORMAL,
		MINIBOSS,
		JEFE_FINAL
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
		public String id;
		public int mundo;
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

		public Cofre2D(String id, int mundo, int zona, int col, int fila, String nombre, Rareza rareza,
				Item contenidoFijo, boolean esMeme, boolean contieneTupperMision, int oroExtra) {
			this.id = id;
			this.mundo = mundo;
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
		public int mundo;
		public int zona;
		public int col;
		public int fila;
		public String nombre;
		public String titulo;
		public Color colorRopa;
		public boolean tieneBigote;
		public boolean esMercader;

		public Npc2D(String id, int mundo, int zona, int col, int fila, String nombre, String titulo,
				Color colorRopa, boolean tieneBigote, boolean esMercader) {
			this.id = id;
			this.mundo = mundo;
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
		public String tipo; // "TRAMPA", "PUERTA" o "CARTEL"
		public int mundo;
		public int zona;
		public int col;
		public int fila;
		public String nombre;
		public String textoLore;
		public String idEntradaLore;
		public String statCheck; // "DES", "FUE", "SAB"
		public int cd;
		public boolean detectado;
		public boolean resuelto;

		public EventoMapa2D(String id, String tipo, int mundo, int zona, int col, int fila,
				String nombre, String textoLore, String idEntradaLore, String statCheck, int cd) {
			this.id = id;
			this.tipo = tipo;
			this.mundo = mundo;
			this.zona = zona;
			this.col = col;
			this.fila = fila;
			this.nombre = nombre;
			this.textoLore = textoLore;
			this.idEntradaLore = idEntradaLore;
			this.statCheck = statCheck;
			this.cd = cd;
			this.detectado = !tipo.equals("TRAMPA");
			this.resuelto = false;
		}
	}

	public static class ObjetoTienda {
		public String categoria; // "ARMA", "ARMADURA", "POCION", "LIBRO"
		public String idCreacion;
		public String nombreMostrar;
		public int precioOro;
		public int stock;

		public ObjetoTienda(String categoria, String idCreacion, String nombreMostrar, int precioOro, int stock) {
			this.categoria = categoria;
			this.idCreacion = idCreacion;
			this.nombreMostrar = nombreMostrar;
			this.precioOro = precioOro;
			this.stock = stock;
		}

		public Item instanciarItem() {
			if ("ARMA".equals(categoria)) {
				return ReglasDnD.crearArmaSegura(idCreacion);
			} else if ("ARMADURA".equals(categoria)) {
				return ReglasDnD.crearArmaduraSegura(idCreacion);
			} else if ("LIBRO".equals(categoria)) {
				return ReglasDnD.crearLibroSegura(idCreacion);
			}
			return ReglasDnD.crearPocionSegura(idCreacion);
		}
	}

	public static class Enemigo2D {
		public String id;
		public int mundo;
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
		public String statSalvacion; // "SAB", "DES" o "CON"
		public int cdSalvacion;
		public ReglasDnD.EstadoAlterado efectoEspecial;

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
		public RangoEnemigo rango;
		public boolean derrotado;
		public boolean fase2Activada;
		public Color colorPrincipal;
		public String tipoVisual;

		public Enemigo2D(String id, int mundo, int zona, int col, int fila, String nombre, String fraseEntrada,
				int vidaMax, int ca, int bonoAtaque, int dadoDano, int bonoDano,
				int modIniciativa, int xpRecompensa, int oroRecompensa, Rareza rarezaDrop,
				RangoEnemigo rango, Color colorPrincipal, String tipoVisual, ComportamientoIA ia,
				String ataqueEspecialNombre, String statSalvacion, int cdSalvacion,
				ReglasDnD.EstadoAlterado efectoEspecial) {
			this.id = id;
			this.mundo = mundo;
			this.zona = zona;
			this.x = col * PanelJuego.TILE + 6;
			this.y = fila * PanelJuego.TILE + 6;
			this.origenX = this.x;
			this.origenY = this.y;
			this.ia = ia;
			this.rango = rango;
			this.velocidadPatrulla = (rango == RangoEnemigo.JEFE_FINAL) ? 0.0
					: (ia == ComportamientoIA.ACECHADOR ? 1.2 : 0.85);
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
			this.derrotado = false;
			this.fase2Activada = false;
			this.colorPrincipal = colorPrincipal;
			this.tipoVisual = tipoVisual;
			this.ataqueEspecialNombre = ataqueEspecialNombre;
			this.statSalvacion = statSalvacion;
			this.cdSalvacion = cdSalvacion;
			this.efectoEspecial = efectoEspecial;
		}

		public boolean esJefeFinal() {
			return rango == RangoEnemigo.JEFE_FINAL;
		}

		public boolean esMiniboss() {
			return rango == RangoEnemigo.MINIBOSS;
		}
	}
}