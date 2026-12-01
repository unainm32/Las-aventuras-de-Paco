package juego2d;

import java.awt.Color;
import java.util.List;

import juego2d.ModelosMundo.Npc2D;
import juego2d.ModelosMundo.ObjetoTienda;
import paco.Item;
import paco.Personaje;

public class GestorMisiones {

	public int oroJugador = 30;
	public int enemigosDerrotados = 0;

	// Estados de las 4 misiones:
	// Tupper: 0=no aceptada, 1=activa, 2=tupper conseguido, 3=entregada
	public int misionTupperEstado = 0;
	// Vecina (encadenada): 0=no aceptada, 1=fase 1 (3 enemigos), 2=fase 2 (2 minijefes), 3=completada
	public int misionVecinaEstado = 0;
	// Capataz Minas: 0=no aceptada, 1=activa, 2=completada
	public int misionMinasEstado = 0;
	// Ermitano / Lore: false -> true
	public boolean ermitanoBendecido = false;
	public boolean cronistaConsultado = false;
	public boolean monolitoPinarResuelto = false;
	public boolean monolitoRuinasResuelto = false;

	public void reiniciar() {
		oroJugador = 30;
		enemigosDerrotados = 0;
		misionTupperEstado = 0;
		misionVecinaEstado = 0;
		misionMinasEstado = 0;
		ermitanoBendecido = false;
		cronistaConsultado = false;
		monolitoPinarResuelto = false;
		monolitoRuinasResuelto = false;
	}

	public void interactuarConNPC(Npc2D npc, Personaje paco, GestorMundo mundo, PanelJuego panel) {
		if (npc.id.equals("manolo")) {
			if (misionTupperEstado == 0) {
				misionTupperEstado = 1;
				panel.agregarLog("Manolo: «¡Paco! Unos morosos bajaron mi tupper a la Bodega (Sur). ¡Recuperalo! (Pulsa T para ver mi tienda)»");
			} else if (misionTupperEstado == 1) {
				panel.agregarLog("Manolo: «La Bodega esta al Sur de la plaza. ¡Pulsa [T] junto a mi si quieres comprar provisiones!»");
			} else if (misionTupperEstado == 2) {
				Item recompensa = ReglasDnD.crearPocionSegura("Pocion de curacion (30p)");
				if (paco.getInventario().agregarItem(recompensa)) {
					misionTupperEstado = 3;
					oroJugador += 45;
					panel.ganarExperiencia(55);
					panel.agregarLog("Manolo: «¡Mi tortilla! Toma +55 XP, +45 oro y " + recompensa.getNombre() + ". ¡Mira mi tienda con [T]!»");
				} else {
					panel.agregarLog("Manolo: «¡Lo tienes! Haz hueco en la mochila (I) para darte tu recompensa.»");
				}
			} else {
				panel.agregarLog("Manolo: «¡Buen provecho, Paco! Pulsa [T] si quieres comprar o vender equipo.»");
			}
		} else if (npc.id.equals("angustias")) {
			if (misionVecinaEstado == 0) {
				misionVecinaEstado = 1;
				panel.agregarLog("Doña Angustias: «¡Ay Paco! Limpia el barrio de 3 cobradores o bichos y te dare una buena paga.»");
			} else if (misionVecinaEstado == 1) {
				if (enemigosDerrotados >= 3) {
					misionVecinaEstado = 2;
					oroJugador += 50;
					panel.ganarExperiencia(60);
					paco.setVida(paco.getVida_total());
					panel.agregarLog("Doña Angustias: «¡Bravo! +60 XP y +50 oro. Ahora derrota a 2 MINIJEFES y te dare mi reliquia familiar.»");
				} else {
					panel.agregarLog("Doña Angustias: «Llevas " + enemigosDerrotados + "/3 enemigos derrotados. ¡Tu puedes, Paco!»");
				}
			} else if (misionVecinaEstado == 2) {
				int minijefes = mundo.contarMinijefesDerrotados();
				if (minijefes >= 2) {
					Item reliquia = ReglasDnD.crearArmaSegura("Sarten de hierro de la abuela");
					if (paco.getInventario().agregarItem(reliquia)) {
						misionVecinaEstado = 3;
						oroJugador += 90;
						panel.ganarExperiencia(100);
						panel.agregarLog("Doña Angustias: «¡Heroe del bloque! Toma +100 XP, +90 oro y [" + reliquia.getRareza() + "] " + reliquia.getNombre() + ".»");
					} else {
						panel.agregarLog("Doña Angustias: «¡Ya venciste a 2 minijefes! Haz un hueco en tu mochila (I).»");
					}
				} else {
					panel.agregarLog("Doña Angustias (Fase 2): «Llevas " + minijefes + "/2 Minijefes derrotados (Bosque, Minas o Ruinas).»");
				}
			} else {
				panel.agregarLog("Doña Angustias: «¡A por Don Dragon, Paco! Todo el portal esta contigo.»");
			}
		} else if (npc.id.equals("fray")) {
			if (ermitanoBendecido) {
				panel.agregarLog("Fray Choricero: «Cruza el Bosque al Este hacia las Ruinas. ¡Que el d20 te proteja!»");
				return;
			}
			int d20 = ReglasDnD.tirarD20();
			int modCar = paco.getEst().calcularmodcari();
			int total = d20 + modCar;
			panel.lanzarDadoVisual(d20, "PERSUASION (CAR)",
					"d20(" + d20 + ") " + ReglasDnD.formatearMod(modCar) + " = " + total + " vs CD 11");

			if (d20 == 20 || (d20 != 1 && total >= 11)) {
				Item regalo = ReglasDnD.crearPocionSegura("Fuego alquimico");
				if (paco.getInventario().agregarItem(regalo)) {
					ermitanoBendecido = true;
					oroJugador += 20;
					panel.ganarExperiencia(35);
					panel.agregarLog("Fray Choricero (" + total + " vs CD 11): «¡Me caes bien! +35 XP, +20 oro y " + regalo.getNombre() + ".»");
				} else {
					panel.agregarLog("Fray Choricero iba a darte un frasco, pero llevas la mochila llena.");
				}
			} else {
				panel.agregarLog("Fray Choricero (" + total + " vs CD 11): «Hoy estoy meditando sobre el chorizo, prueba luego.»");
			}
		} else if (npc.id.equals("chispas")) {
			boolean capatazVencido = mundo.estaDerrotadoEnemigo("miniboss_chorizo");
			if (misionMinasEstado == 0) {
				if (capatazVencido) {
					misionMinasEstado = 2;
					oroJugador += 65;
					panel.ganarExperiencia(70);
					panel.agregarLog("Buhonero Chispas: «¡Ya tumbaste al Capataz del Chorizo! Toma +70 XP y +65 oro. Pulsa [T] para comerciar.»");
				} else {
					misionMinasEstado = 1;
					panel.agregarLog("Buhonero Chispas: «El Capataz del Chorizo bloquea el paso al Este de la mina. ¡Tumbalo y te recompenso! ([T] Tienda)»");
				}
			} else if (misionMinasEstado == 1) {
				if (capatazVencido) {
					misionMinasEstado = 2;
					oroJugador += 65;
					panel.ganarExperiencia(70);
					panel.agregarLog("Buhonero Chispas: «¡Via libre al Norte hacia las Ruinas! Toma +70 XP y +65 oro. ([T] Tienda)»");
				} else {
					panel.agregarLog("Buhonero Chispas: «El Capataz esta al Este de esta mina. ¡Pulsa [T] si necesitas elixir o libros!»");
				}
			} else {
				panel.agregarLog("Buhonero Chispas: «Sube por el tunel Norte hacia las Ruinas de la Torre. Pulsa [T] para ver mi mercancia.»");
			}
		} else if (npc.id.equals("cronista")) {
			if (!cronistaConsultado) {
				cronistaConsultado = true;
				panel.ganarExperiencia(40);
				panel.agregarLog("Abuelo Eutiquio: «LORE: Don Dragon se vuelve furioso a mitad de vida. ¡Usa Guardia (3) para resistir! (+40 XP)»");
			} else {
				panel.agregarLog("Abuelo Eutiquio: «Descansa en la hoguera de aqui al lado antes de cruzar al Este hacia Don Dragon.»");
			}
		}
	}

	public void resolverMonolito(int zona, Personaje paco, PanelJuego panel) {
		boolean yaResuelto = (zona == 1) ? monolitoPinarResuelto : monolitoRuinasResuelto;
		if (yaResuelto) {
			panel.agregarLog("Este monolito ancestral ya te entrego su sabiduria.");
			return;
		}
		int cd = (zona == 1) ? 12 : 13;
		int d20 = ReglasDnD.tirarD20();
		int modSab = paco.getEst().calcularmodsabi();
		int total = d20 + modSab;
		panel.lanzarDadoVisual(d20, "SABIDURIA ANCESTRAL",
				"d20(" + d20 + ") " + ReglasDnD.formatearMod(modSab) + " = " + total + " vs CD " + cd);

		if (d20 == 20 || (d20 != 1 && total >= cd)) {
			Item premio = (zona == 1)
					? ReglasDnD.crearPocionSegura("Elixir mixto (Vida y Defensa)")
					: ReglasDnD.crearPocionSegura("Pocion de curacion (30p)");
			if (paco.getInventario().agregarItem(premio)) {
				if (zona == 1) monolitoPinarResuelto = true;
				else monolitoRuinasResuelto = true;
				int xp = (zona == 1) ? 35 : 55;
				panel.ganarExperiencia(xp);
				panel.agregarLog("¡EXITO (" + total + " vs CD " + cd + ")! Descifras las runas -> +" + xp + " XP y " + premio.getNombre());
			} else {
				panel.agregarLog("Descifras el monolito, pero llevas la mochila llena. ¡Haz espacio con [I]!");
			}
		} else if (d20 == 1) {
			paco.setVida(Math.max(1, paco.getVida() - 2));
			panel.agregarLog("¡PIFIA (1)! Te das un coscorron leyendo las runas al reves. -2 PV.");
		} else {
			panel.agregarLog("Fallas la prueba (" + total + " vs CD " + cd + "). Las runas parecen letra de medico.");
		}
	}

	public String comprarEnTienda(ObjetoTienda oferta, Personaje paco) {
		if (oferta == null) return "Selecciona un articulo valido.";
		if (oferta.stock <= 0) return "Agotado: no quedan existencias de " + oferta.nombreMostrar + ".";
		if (oroJugador < oferta.precioOro) {
			return "Oro insuficiente (" + oroJugador + "/" + oferta.precioOro + " monedas).";
		}
		Item nuevo = oferta.instanciarItem();
		if (nuevo == null) return "No se pudo preparar el articulo.";
		if (!paco.getInventario().agregarItem(nuevo)) {
			return "¡Mochila llena o demasiado peso! Vende o tira algo primero.";
		}
		oroJugador -= oferta.precioOro;
		oferta.stock--;
		return "¡Comprado " + nuevo.getNombre() + " por " + oferta.precioOro + " oro!";
	}

	public String venderItemMochila(int indice, Personaje paco, int bonoDefensa) {
		List<Item> items = paco.getInventario().getItems();
		if (items.isEmpty() || indice < 0 || indice >= items.size()) {
			return "No hay ningun objeto en tu mochila para vender.";
		}
		Item sel = items.get(indice);
		if (sel == paco.getArma_equipada()) paco.setArma_equipada(null);
		if (sel == paco.getArmadura_equipada()) paco.setArmadura_equipada(null);
		if (sel == paco.getEscudo_equipado()) paco.setEscudo_equipado(null);

		int valor = ReglasDnD.calcularValorVenta(sel);
		items.remove(indice);
		oroJugador += valor;
		ReglasDnD.calcularCASegura(paco, bonoDefensa);
		return "Vendes " + sel.getNombre() + " por +" + valor + " monedas de oro.";
	}

	public Color colorMisionCompletada() {
		return new Color(115, 245, 165);
	}
}