package juego2d;

import java.awt.Color;
import java.util.Random;

import juego2d.ModelosJuego.RolCombateClase;
import paco.Estadisticas;
import paco.Item;
import paco.Personaje;
import paco.Rareza;
import paco.TipoArmadura;
import paco.TipoClase;
import paco.TipoItem;

public class ReglasDnD {

	private static final Random RNG = new Random();

	public static int tirarDado(int caras) {
		return RNG.nextInt(Math.max(1, caras)) + 1;
	}

	public static int tirarD20() {
		return tirarDado(20);
	}

	public static int tirarD20ConVentaja() {
		return Math.max(tirarD20(), tirarD20());
	}

	public static int bonificadorCompetencia(int nivel) {
		return 2 + Math.max(0, (nivel - 1) / 4);
	}

	public static String formatearMod(int mod) {
		return (mod >= 0 ? "+" : "") + mod;
	}

	/**
	 * Calcula la Clase de Armadura (CA) siguiendo las reglas de Personaje.java
	 * pero evitando NullPointerException cuando armadura_equipada, escudo_equipado
	 * o arma_equipada son null.
	 */
	public static int calcularCASegura(Personaje p, int bonoTemporal) {
		if (p == null || p.getEst() == null) {
			return 10;
		}
		Estadisticas est = p.getEst();
		int modDes = est.calcularmoddest();
		int ca = 10 + modDes;

		Item armadura = p.getArmadura_equipada();
		if (armadura != null && armadura.getDefensa() != null) {
			int def = armadura.getDefensa();
			TipoArmadura tipo = armadura.getTipoarm();
			if (tipo == TipoArmadura.ARMLIGERA) {
				ca = def + modDes;
			} else if (tipo == TipoArmadura.ARMMEDIANA) {
				ca = def + Math.min(2, modDes);
			} else if (tipo == TipoArmadura.ARMPESADA) {
				ca = def;
			} else {
				ca = Math.max(ca, def);
			}
		} else {
			TipoArmadura base = p.getTipoarmadura();
			if (base == TipoArmadura.SINARM || base == TipoArmadura.ESCUDO || base == null) {
				ca = 10 + modDes;
			} else if (base == TipoArmadura.ARMLIGERA) {
				ca = base.getArmor() + modDes;
			} else if (base == TipoArmadura.ARMMEDIANA) {
				ca = base.getArmor() + Math.min(2, modDes);
			} else if (base == TipoArmadura.ARMPESADA) {
				ca = base.getArmor();
			}
		}

		Item escudo = p.getEscudo_equipado();
		if (escudo != null && escudo.getDefensa() != null && escudo.getTipoarm() == TipoArmadura.ESCUDO) {
			ca += escudo.getDefensa();
		}

		Item arma = p.getArma_equipada();
		if (arma != null && arma.getDefensa() != null && arma.getDefensa() > 0) {
			ca += arma.getDefensa();
		}

		ca += bonoTemporal;
		p.setArmor(ca);
		return ca;
	}

	/**
	 * Recalcula vida maxima, peso maximo y CA usando los metodos dinamicos
	 * de Estadisticas (tras subir de nivel o leer libros).
	 */
	public static void recalcularDerivados(Personaje p, int bonoDefensaTemporal) {
		if (p == null || p.getEst() == null || p.getClase() == null) {
			return;
		}
		int modCon = p.getEst().calcularmodconsti();
		int nivel = Math.max(1, p.getNivel() != null ? p.getNivel() : 1);
		int dadoVida = p.getClase().getDadoDeVida();
		int nuevaVidaTotal = Math.max(6, (dadoVida + modCon) * nivel);

		int vidaAnteriorTotal = p.getVida_total() != null ? p.getVida_total() : nuevaVidaTotal;
		int vidaActual = p.getVida() != null ? p.getVida() : nuevaVidaTotal;
		int diferencia = nuevaVidaTotal - vidaAnteriorTotal;

		p.setVida_total(nuevaVidaTotal);
		if (diferencia > 0) {
			vidaActual += diferencia;
		}
		p.setVida(Math.max(0, Math.min(vidaActual, nuevaVidaTotal)));
		p.setPeso_max(p.getEst().getFuerza() * 15);
		calcularCASegura(p, bonoDefensaTemporal);
	}

	/**
	 * Aplica mejora de atributo principal en niveles pares (2, 4, 6, 8...)
	 * y devuelve un mensaje descriptivo del progreso.
	 */
	public static String aplicarMejoraNivel(Personaje p, int nuevoNivel) {
		if (p == null || p.getEst() == null || nuevoNivel % 2 != 0) {
			return "";
		}
		Estadisticas e = p.getEst();
		RolCombateClase rol = obtenerRolCombate(p.getClase());
		if (rol == RolCombateClase.MARCIAL_PESADO && e.getFuerza() < 20) {
			e.setFuerza(e.getFuerza() + 1);
			return " (+1 FUE por maestria)";
		} else if (rol == RolCombateClase.FURTIVO_AGIL && e.getDestreza() < 20) {
			e.setDestreza(e.getDestreza() + 1);
			return " (+1 DES por reflejos)";
		} else if (rol == RolCombateClase.ARCANO && e.getInteligencia() < 20) {
			e.setInteligencia(e.getInteligencia() + 1);
			return " (+1 INT por estudio)";
		} else if (rol == RolCombateClase.DIVINO_SOPORTE && e.getSabiduria() < 20) {
			e.setSabiduria(e.getSabiduria() + 1);
			return " (+1 SAB por devocion)";
		} else if (e.getConstitucion() < 20) {
			e.setConstitucion(e.getConstitucion() + 1);
			return " (+1 CON por aguante)";
		}
		return "";
	}

	public static int obtenerModAtaque(Personaje p) {
		Estadisticas e = p.getEst();
		Item arma = p.getArma_equipada();
		if (arma != null && arma.getNombre() != null) {
			String n = arma.getNombre().toLowerCase();
			if (n.contains("arco") || n.contains("ballesta") || n.contains("daga") || n.contains("catana")) {
				return Math.max(e.calcularmoddest(), e.calcularmodfuerz());
			}
			if (n.contains("baston")) {
				return Math.max(e.calcularmodinte(), Math.max(e.calcularmodsabi(), e.calcularmodcari()));
			}
		}
		String clase = p.getClase().name();
		if (clase.equals("MAGO") || clase.equals("ARTIFICE")) {
			return e.calcularmodinte();
		} else if (clase.equals("DRUIDA") || clase.startsWith("CL")) {
			return e.calcularmodsabi();
		} else if (clase.equals("BARDO") || clase.equals("BRUJO") || clase.equals("HECHICERO")) {
			return e.calcularmodcari();
		} else if (clase.equals("PICARO") || clase.equals("MONJE") || clase.equals("EXPLORADOR")) {
			return Math.max(e.calcularmoddest(), e.calcularmodfuerz());
		}
		return e.calcularmodfuerz();
	}

	public static String nombreAtributoPrincipal(Personaje p) {
		String clase = p.getClase().name();
		Item arma = p.getArma_equipada();
		if (arma != null && arma.getNombre() != null) {
			String n = arma.getNombre().toLowerCase();
			if (n.contains("arco") || n.contains("ballesta") || n.contains("daga") || n.contains("catana")) {
				return p.getEst().calcularmoddest() >= p.getEst().calcularmodfuerz() ? "DES" : "FUE";
			}
			if (n.contains("baston")) {
				return "ARC";
			}
		}
		if (clase.equals("MAGO") || clase.equals("ARTIFICE")) return "INT";
		if (clase.equals("DRUIDA") || clase.startsWith("CL")) return "SAB";
		if (clase.equals("BARDO") || clase.equals("BRUJO") || clase.equals("HECHICERO")) return "CAR";
		if (clase.equals("PICARO") || clase.equals("MONJE") || clase.equals("EXPLORADOR")) return "DES";
		return "FUE";
	}

	public static RolCombateClase obtenerRolCombate(TipoClase clase) {
		if (clase == null) return RolCombateClase.MARCIAL_PESADO;
		String c = clase.name();
		if (c.equals("MAGO") || c.equals("HECHICERO") || c.equals("BRUJO") || c.equals("ARTIFICE")) {
			return RolCombateClase.ARCANO;
		}
		if (c.equals("DRUIDA") || c.equals("BARDO") || c.startsWith("CL")) {
			return RolCombateClase.DIVINO_SOPORTE;
		}
		if (c.equals("PICARO") || c.equals("MONJE") || c.equals("EXPLORADOR")) {
			return RolCombateClase.FURTIVO_AGIL;
		}
		return RolCombateClase.MARCIAL_PESADO;
	}

	public static String nombreHabilidadClase(TipoClase clase) {
		switch (obtenerRolCombate(clase)) {
			case ARCANO:
				return "Rayo de la Siesta (Arde)";
			case DIVINO_SOPORTE:
				return "Sermon de Barra (Cura+Miedo)";
			case FURTIVO_AGIL:
				return "Golpe Trapacero (Ventaja)";
			default:
				return "Mandoble Castizo (Aturde)";
		}
	}

	public static String descripcionHabilidadClase(TipoClase clase) {
		switch (obtenerRolCombate(clase)) {
			case ARCANO:
				return "Conjuro que ignora armadura pesada y deja QUEMADURA (2 turnos).";
			case DIVINO_SOPORTE:
				return "Daño sagrado, cura 1d6+mod PV a Paco y puede causar MIEDO.";
			case FURTIVO_AGIL:
				return "Tira con VENTAJA (2d20) e inflige +1d6 de daño furtivo.";
			default:
				return "Golpe brutal (-2 ataque, +1d8 daño) que puede ATURDIR 1 turno.";
		}
	}

	public static boolean esLanzadorDeConjuros(TipoClase clase) {
		RolCombateClase rol = obtenerRolCombate(clase);
		return rol == RolCombateClase.ARCANO || rol == RolCombateClase.DIVINO_SOPORTE;
	}

	public static String aplicarLibro(Personaje p, Item libro) {
		Estadisticas e = p.getEst();
		String nombre = libro.getNombre().toLowerCase();
		if (nombre.contains("tomo de combate")) {
			e.setFuerza(Math.min(20, e.getFuerza() + 2));
			e.setConstitucion(Math.min(20, e.getConstitucion() + 2));
			recalcularDerivados(p, 0);
			return "¡Leido! +2 Fuerza y +2 Constitucion. Paco abre botes de aceitunas con la mirada.";
		} else if (nombre.contains("fuerza")) {
			e.setFuerza(Math.min(20, e.getFuerza() + 2));
			recalcularDerivados(p, 0);
			return "¡Leido! +2 Fuerza. Ahora Paco levanta bombonas de butano con un dedo.";
		} else if (nombre.contains("destreza")) {
			e.setDestreza(Math.min(20, e.getDestreza() + 2));
			recalcularDerivados(p, 0);
			return "¡Leido! +2 Destreza. Esquivas hasta las llamadas de spam a la hora de la siesta.";
		} else if (nombre.contains("constitucion")) {
			e.setConstitucion(Math.min(20, e.getConstitucion() + 2));
			recalcularDerivados(p, 0);
			return "¡Leido! +2 Constitucion. Tu estomago tolera croquetas de hace tres dias.";
		} else if (nombre.contains("sabiduria")) {
			e.setSabiduria(Math.min(20, e.getSabiduria() + 2));
			return "¡Leido! +2 Sabiduria. Dominas el arte milenario del refranero castellano.";
		} else if (nombre.contains("inteligencia")) {
			e.setInteligencia(Math.min(20, e.getInteligencia() + 2));
			return "¡Leido! +2 Inteligencia. Por fin sabes doblar una sabana bajera.";
		} else if (nombre.contains("carisma")) {
			e.setCarisma(Math.min(20, e.getCarisma() + 2));
			return "¡Leido! +2 Carisma. Te ponen tapa gratis de torreznos en cada taberna.";
		}
		return "Has hojeado " + libro.getNombre() + " con cara de entendido.";
	}

	public static Item crearObjetoMemeAleatorio() {
		String[] memes = {
			"Un paraguas normal y corriente",
			"Sarten de hierro de la abuela",
			"Palo con forma de espada"
		};
		return Item.crearArma(memes[RNG.nextInt(memes.length)]);
	}

	public static int valorVentaItem(Item item) {
		if (item == null || item.getRareza() == null) return 8;
		switch (item.getRareza()) {
			case COMUN: return 10;
			case RARO: return 24;
			case EPICO: return 45;
			case LEGENDARIO: return 85;
			default: return 10;
		}
	}

	public static Color colorPorRareza(Rareza rareza) {
		if (rareza == null) return Color.WHITE;
		switch (rareza) {
			case COMUN: return new Color(220, 225, 230);
			case RARO: return new Color(90, 180, 255);
			case EPICO: return new Color(195, 115, 255);
			case LEGENDARIO: return new Color(255, 195, 55);
			default: return Color.WHITE;
		}
	}

	public static Color colorPorClase(TipoClase clase) {
		if (clase == null) return new Color(60, 140, 220);
		String c = clase.name();
		if (c.equals("GUERRERO") || c.equals("PALADIN")) return new Color(200, 65, 65);
		if (c.startsWith("B") && c.endsWith("RBARO")) return new Color(215, 105, 35);
		if (c.equals("MAGO") || c.equals("HECHICERO") || c.equals("BRUJO")) return new Color(115, 80, 220);
		if (c.equals("EXPLORADOR") || c.equals("DRUIDA")) return new Color(55, 165, 85);
		if (c.equals("PICARO") || c.equals("MONJE")) return new Color(75, 85, 110);
		if (c.equals("BARDO")) return new Color(215, 70, 155);
		return new Color(215, 180, 60);
	}

	public static Personaje crearPacoRapido() {
		Estadisticas est = new Estadisticas(16, 13, 15, 12, 10, 14);
		Personaje paco = new Personaje("Paco", "Porras", 1, TipoClase.GUERRERO, TipoArmadura.ARMMEDIANA, est, 0, 0, 0);

		Item espada = Item.crearArma("Espada comun");
		Item cuero = Item.crearArmadura("Armadura de cuero");
		Item pocion = Item.crearPocion("Pocion de curacion (15p)");
		Item acido = Item.crearPocion("Frasco de acido debil");

		if (espada != null) {
			paco.getInventario().agregarItem(espada);
			paco.setArma_equipada(espada);
		}
		if (cuero != null) {
			paco.getInventario().agregarItem(cuero);
			paco.setArmadura_equipada(cuero);
		}
		if (pocion != null) paco.getInventario().agregarItem(pocion);
		if (acido != null) paco.getInventario().agregarItem(acido);

		recalcularDerivados(paco, 0);
		return paco;
	}

	public static String descripcionCortaItem(Item item) {
		if (item == null) return "Vacio";
		StringBuilder sb = new StringBuilder();
		if (item.getTipo() == TipoItem.ARMA) {
			sb.append("Dano +").append(item.getDaño() != null ? item.getDaño() : 0);
			if (item.getDefensa() != null && item.getDefensa() > 0) {
				sb.append(" | CA +").append(item.getDefensa());
			}
		} else if (item.getTipo() == TipoItem.ARMADURA) {
			if (item.getTipoarm() == TipoArmadura.ESCUDO) {
				sb.append("Escudo CA +").append(item.getDefensa() != null ? item.getDefensa() : 0);
			} else {
				sb.append("Armadura base ").append(item.getDefensa() != null ? item.getDefensa() : 10);
			}
		} else if (item.getTipo() == TipoItem.POCION) {
			if (item.getCura() != null && item.getCura() > 0) sb.append("Cura +").append(item.getCura()).append(" PV ");
			if (item.getDaño() != null && item.getDaño() > 0) sb.append("Arrojadiza ").append(item.getDaño()).append(" dano ");
			if (item.getDefensa() != null && item.getDefensa() > 0) sb.append("CA +").append(item.getDefensa()).append(" (combate)");
		} else if (item.getTipo() == TipoItem.LIBRO) {
			sb.append("Lectura permanente (+2 stat)");
		}
		return sb.toString().trim();
	}
}