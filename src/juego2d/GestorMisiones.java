package juego2d;

import java.awt.Color;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import juego2d.ModelosMundo.Npc2D;
import juego2d.ModelosMundo.ObjetoTienda;
import paco.Item;
import paco.Personaje;

public class GestorMisiones {

	public int oroJugador = 35;
	public int enemigosDerrotados = 0;

	// Misiones Mundo 1:
	// Tupper: 0=no aceptada, 1=activa, 2=tupper conseguido, 3=entregada
	public int misionTupperEstado = 0;
	// Vecina (encadenada): 0=no aceptada, 1=fase 1 (3 enemigos), 2=fase 2 (2 minijefes), 3=completada
	public int misionVecinaEstado = 0;
	// Capataz Minas: 0=no aceptada, 1=activa, 2=completada
	public int misionMinasEstado = 0;

	// Misiones Mundo 2:
	// Doña Puri (Hamacas / Buffet): 0=no aceptada, 1=activa, 2=completada
	public int misionBalnearioEstado = 0;
	// Don Braulio (Bingo): 0=no aceptada, 1=activa, 2=completada
	public int misionBingoEstado = 0;

	// Misiones Mundo 3:
	// Don Anselmo (Expedientes): 0=no aceptada, 1=activa, 2=completada
	public int misionCatastroEstado = 0;

	// Registro de Lore descubierto y mundos visitados
	public final Set<String> loreDescubierto = new LinkedHashSet<>();
	public final Set<Integer> mundosVisitados = new LinkedHashSet<>();

	// Catalogo maestro de entradas del Codice de Lore
	public static final Map<String, String[]> CODICE_LORE = new LinkedHashMap<>();

	static {
		CODICE_LORE.put("lore_inicio", new String[] {
			"El Acta de la Derrama de 800 Monedas",
			"Don Dragon de la Comunidad convoco una junta extraordinaria un domingo a la hora de la siesta para dorar los buzones y confiscar la tortilla comunal."
		});
		CODICE_LORE.put("lore_m1_bando", new String[] {
			"Bando Municipal del Torreznillo",
			"Queda terminantemente prohibido aparcar dragones en vado permanente, asi como cobrar tasas por respirar en el Pinar de Paco."
		});
		CODICE_LORE.put("lore_m1_manolo", new String[] {
			"La Receta Secreta de El Dado Cojo",
			"Manolo jura que la tortilla con cebolla bien pochada otorga +2 a la moral del barrio. Los morosos la escondieron bajo llave en la Bodega."
		});
		CODICE_LORE.put("lore_m1_fray", new String[] {
			"El Ermitaño y el Chorizo Sagrado",
			"Fray Choricero abandono la ciudad tras descubrir que Don Dragon queria aplicar un 21% de IVA espiritual a las bendiciones."
		});
		CODICE_LORE.put("lore_m1_acta", new String[] {
			"Acta de la Junta 47-B",
			"Los libros de contabilidad revelan que los cobradores desvian el oro del bloque hacia un portal oculto tras el trastero comunitario."
		});
		CODICE_LORE.put("lore_m1_cronista", new String[] {
			"Cronica de la Torre de la Comunidad",
			"Abuelo Eutiquio recuerda cuando los vecinos convivian en paz antes de que el Vicepresidente firmara el Reglamento Eterno."
		});
		CODICE_LORE.put("lore_m1_secreto", new String[] {
			"Debilidad de Don Dragon",
			"Cuando Don Dragon pierde la mitad de su vida entra en Modo Derrama Furiosa. Adoptar Guardia (3) reduce a la mitad su aliento."
		});
		CODICE_LORE.put("lore_m1_monolito", new String[] {
			"Runas del Pinar Antiguo",
			"Las piedras talladas del bosque narran que el dado d20 de la abuela de Paco fue forjado con baquelita estelar."
		});
		CODICE_LORE.put("lore_m2_playa", new String[] {
			"La Guerra de las Toallas de las 6 AM",
			"En Benidorm Arcano, reservar tumbonas antes del alba invoca espiritus veraniegos iracundos liderados por el Capitan Hamaca."
		});
		CODICE_LORE.put("lore_m2_puri", new String[] {
			"La Rebelion del Imserso",
			"Doña Puri lidera la resistencia contra las pulseritas magicas que obligan a pagar suplementos hasta por mirar el mar."
		});
		CODICE_LORE.put("lore_m2_pulsera", new String[] {
			"El Encantamiento del Todo Incluido",
			"El Archimago Torremolinos teje ilusiones en el Buffet Libre para que los aventureros se llenen de croquetas y olviden su mision."
		});
		CODICE_LORE.put("lore_m2_bingo", new String[] {
			"El Carton Maldito del 84",
			"Don Braulio cuenta que nadie ha cantado Bingo desde 1984 porque la bola del 90 cobro vida propia."
		});
		CODICE_LORE.put("lore_m2_rey", new String[] {
			"Debilidad del Rey Todo Incluido",
			"En el Solarium Dorado, el Archimago desata oleadas termales; mantener alta la Constitucion y llevar pociones es vital."
		});
		CODICE_LORE.put("lore_m3_ticket", new String[] {
			"La Maldicion del Ticket 9999",
			"En la Ciudadela del Catastro el tiempo se detiene: el marcador lleva tres siglos atascado en el numero 0003."
		});
		CODICE_LORE.put("lore_m3_anselmo", new String[] {
			"El Gestor Rebelde",
			"Don Anselmo descubrio que toda la burocracia del multiverso nace de un unico sello mal calibrado en el Salon del Trono."
		});
		CODICE_LORE.put("lore_m3_circular", new String[] {
			"Circular Interna 12/B",
			"Segun el reglamento astral, ninguna tortilla existe legalmente sin una fotocopia compulsada por triplicado."
		});
		CODICE_LORE.put("lore_m3_archivero", new String[] {
			"Los Servidores del Error 404",
			"Sabio Fulgencio advierte que los gremlins del sotano borran las citas previas de los heroes desprevenidos."
		});
		CODICE_LORE.put("lore_m3_interventor", new String[] {
			"El Supremo Interventor",
			"Guardian final del Catastro Cosmico. Derrotarlo anula para siempre los recargos, multas y derramas de todos los mundos."
		});
	}

	public GestorMisiones() {
		reiniciar();
	}

	public void reiniciar() {
		oroJugador = 35;
		enemigosDerrotados = 0;
		misionTupperEstado = 0;
		misionVecinaEstado = 0;
		misionMinasEstado = 0;
		misionBalnearioEstado = 0;
		misionBingoEstado = 0;
		misionCatastroEstado = 0;
		loreDescubierto.clear();
		mundosVisitados.clear();
		loreDescubierto.add("lore_inicio");
		mundosVisitados.add(0);
	}

	public void registrarMundoVisitado(int mundo) {
		mundosVisitados.add(mundo);
	}

	public void descubrirLore(String idLore, PanelJuego panel) {
		if (idLore == null || !CODICE_LORE.containsKey(idLore)) return;
		if (loreDescubierto.add(idLore)) {
			String titulo = CODICE_LORE.get(idLore)[0];
			if (panel != null) {
				panel.agregarLog("[CODICE +1] Nueva entrada desbloqueada: «" + titulo + "» (Mirala en [H] -> Pestaña 3).");
			}
		}
	}

	public List<String[]> obtenerEntradasLoreDescubiertas() {
		List<String[]> lista = new ArrayList<>();
		for (String id : loreDescubierto) {
			String[] datos = CODICE_LORE.get(id);
			if (datos != null) {
				lista.add(datos);
			}
		}
		return lista;
	}

	public void interactuarConNPC(Npc2D npc, Personaje paco, GestorMundo mundo, PanelJuego panel) {
		// ==================== NPCs MUNDO 1 ====================
		if ("manolo".equals(npc.id)) {
			descubrirLore("lore_m1_manolo", panel);
			if (misionTupperEstado == 0) {
				misionTupperEstado = 1;
				panel.agregarLog("Manolo: «¡Paco! Unos morosos bajaron mi tupper de tortilla a la Bodega (Sur). ¡Recuperalo! ([T] Tienda)»");
			} else if (misionTupperEstado == 1) {
				panel.agregarLog("Manolo: «La Bodega esta al Sur de la plaza. ¡Pulsa [T] junto a mi si quieres provisiones!»");
			} else if (misionTupperEstado == 2) {
				Item recompensa = ReglasDnD.crearPocionSegura("Pocion de curacion (30p)");
				if (paco.getInventario().agregarItem(recompensa)) {
					misionTupperEstado = 3;
					oroJugador += 45;
					panel.ganarExperiencia(55);
					panel.agregarLog("Manolo: «¡Mi tortilla! Toma +55 XP, +45 oro y " + recompensa.getNombre() + ".»");
				} else {
					panel.agregarLog("Manolo: «¡Lo tienes! Haz hueco en la mochila [I] para darte tu recompensa.»");
				}
			} else {
				panel.agregarLog("Manolo: «¡Buen provecho, Paco! Usa el Portal al Este de la plaza si quieres viajar a otros mundos.»");
			}
		} else if ("angustias".equals(npc.id)) {
			if (misionVecinaEstado == 0) {
				misionVecinaEstado = 1;
				panel.agregarLog("Doña Angustias: «¡Ay Paco! Limpia el barrio de 3 cobradores o bichos y te dare una buena paga.»");
			} else if (misionVecinaEstado == 1) {
				if (enemigosDerrotados >= 3) {
					misionVecinaEstado = 2;
					oroJugador += 50;
					panel.ganarExperiencia(60);
					paco.setVida(paco.getVida_total());
					panel.agregarLog("Doña Angustias: «¡Bravo! +60 XP y +50 oro. Ahora vence a 2 MINIJEFES y te dare mi reliquia.»");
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
						panel.agregarLog("Doña Angustias: «¡Heroe! Toma +100 XP, +90 oro y [" + reliquia.getRareza() + "] " + reliquia.getNombre() + ".»");
					} else {
						panel.agregarLog("Doña Angustias: «¡Ya venciste a 2 minijefes! Haz hueco en tu mochila [I].»");
					}
				} else {
					panel.agregarLog("Doña Angustias (Fase 2): «Llevas " + minijefes + "/2 Minijefes derrotados.»");
				}
			} else {
				panel.agregarLog("Doña Angustias: «¡A por Don Dragon y los demas jefes, Paco! Todo el portal esta contigo.»");
			}
		} else if ("fray".equals(npc.id)) {
			boolean yaBendecido = loreDescubierto.contains("lore_m1_fray");
			descubrirLore("lore_m1_fray", panel);
			if (yaBendecido) {
				panel.agregarLog("Fray Choricero: «Cruza el Bosque al Este hacia las Facturas y Ruinas. ¡Que el d20 te proteja!»");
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
					oroJugador += 20;
					panel.ganarExperiencia(35);
					panel.agregarLog("Fray Choricero (" + total + " vs CD 11): «¡Me caes bien! +35 XP, +20 oro y " + regalo.getNombre() + ".»");
				} else {
					panel.agregarLog("Fray Choricero iba a darte un frasco, pero llevas la mochila llena.");
				}
			} else {
				panel.agregarLog("Fray Choricero (" + total + " vs CD 11): «Hoy estoy meditando sobre el chorizo, prueba luego.»");
			}
		} else if ("chispas".equals(npc.id)) {
			boolean capatazVencido = mundo.estaDerrotadoEnemigo("m1_miniboss_chorizo");
			if (misionMinasEstado == 0) {
				if (capatazVencido) {
					misionMinasEstado = 2;
					oroJugador += 65;
					panel.ganarExperiencia(70);
					panel.agregarLog("Buhonero Chispas: «¡Ya tumbaste al Capataz del Chorizo! +70 XP y +65 oro. ([T] Tienda)»");
				} else {
					misionMinasEstado = 1;
					panel.agregarLog("Buhonero Chispas: «El Capataz del Chorizo bloquea el Este de la mina. ¡Tumbalo! ([T] Tienda)»");
				}
			} else if (misionMinasEstado == 1) {
				if (capatazVencido) {
					misionMinasEstado = 2;
					oroJugador += 65;
					panel.ganarExperiencia(70);
					panel.agregarLog("Buhonero Chispas: «¡Via libre al Norte! Toma +70 XP y +65 oro. ([T] Tienda)»");
				} else {
					panel.agregarLog("Buhonero Chispas: «El Capataz esta al Este de esta mina. ¡Pulsa [T] si necesitas equipo!»");
				}
			} else {
				panel.agregarLog("Buhonero Chispas: «Sube por el tunel Norte hacia la Galeria de Facturas. ([T] Tienda)»");
			}
		} else if ("cronista".equals(npc.id)) {
			boolean ya = loreDescubierto.contains("lore_m1_cronista");
			descubrirLore("lore_m1_cronista", panel);
			if (!ya) {
				panel.ganarExperiencia(40);
				panel.agregarLog("Abuelo Eutiquio: «Don Dragon lleva siglos cobrando derramas. ¡Sigue al Este hacia el Patio y el Claro! (+40 XP)»");
			} else {
				panel.agregarLog("Abuelo Eutiquio: «En el Patio de Luces (Este) tienes una hoguera para descansar antes del Jefe Final.»");
			}
		}

		// ==================== NPCs MUNDO 2 ====================
		else if ("pepe_chiringuito".equals(npc.id)) {
			panel.agregarLog("Pepe el Chiringuitero: «¡Bienvenido a Benidorm Arcano, Paco! Pulsa [T] para espetos curativos o [E] en el Portal para viajar.»");
		} else if ("puri_veraneante".equals(npc.id)) {
			descubrirLore("lore_m2_puri", panel);
			boolean capHamaca = mundo.estaDerrotadoEnemigo("m2_miniboss_hamaca");
			if (misionBalnearioEstado == 0) {
				misionBalnearioEstado = capHamaca ? 2 : 1;
				if (capHamaca) {
					oroJugador += 80;
					panel.ganarExperiencia(85);
					panel.agregarLog("Doña Puri: «¡Ya venciste al Capitan Hamaca! Toma +85 XP y +80 oro.»");
				} else {
					panel.agregarLog("Doña Puri: «¡El Capitan Hamaca acapara toda la Playa (Este)! Dale su merecido y te recompensare.»");
				}
			} else if (misionBalnearioEstado == 1) {
				if (capHamaca) {
					misionBalnearioEstado = 2;
					oroJugador += 80;
					panel.ganarExperiencia(85);
					panel.agregarLog("Doña Puri: «¡Por fin podemos poner la sombrilla! +85 XP y +80 oro.»");
				} else {
					panel.agregarLog("Doña Puri: «El Capitan Hamaca sigue al Este de la Playa. ¡Animo, Paco!»");
				}
			} else {
				panel.agregarLog("Doña Puri: «Ahora ve al Solarium (Zona 8) y acaba con el Rey del Todo Incluido.»");
			}
		} else if ("chef_nigromante".equals(npc.id)) {
			panel.agregarLog("Chef Croqueton: «¡Todo incluido... excepto sobrevivir al buffet! Pulsa [T] para comprar salsas y equipo.»");
		} else if ("don_braulio".equals(npc.id)) {
			boolean ya = loreDescubierto.contains("lore_m2_bingo");
			descubrirLore("lore_m2_bingo", panel);
			boolean locutorVencido = mundo.estaDerrotadoEnemigo("m2_miniboss_bingo");
			if (misionBingoEstado == 0) {
				misionBingoEstado = locutorVencido ? 2 : 1;
				if (locutorVencido) {
					oroJugador += 95;
					panel.ganarExperiencia(95);
					panel.agregarLog("Don Braulio: «¡Callaste al Locutor del Bingo! +95 XP y +95 oro.»");
				} else {
					panel.agregarLog("Don Braulio: «El Locutor del Bingo Eterno (Este) tiene amañado el bombo. ¡Derrotalo!»");
				}
			} else if (misionBingoEstado == 1 && locutorVencido) {
				misionBingoEstado = 2;
				oroJugador += 95;
				panel.ganarExperiencia(95);
				panel.agregarLog("Don Braulio: «¡BINGO! +95 XP y +95 oro. Sigue al Este hacia el Mirador.»");
			} else {
				panel.agregarLog(ya ? "Don Braulio: «El Archimago Torremolinos te espera pasado el Mirador.»"
						: "Don Braulio: «Desenmascara al Locutor del Bingo al Este de esta sala.»");
			}
		}

		// ==================== NPCs MUNDO 3 ====================
		else if ("merche_ventanilla".equals(npc.id)) {
			panel.agregarLog("Merche de Ventanilla: «Sin cita previa no atiendo... bueno, por ser Paco pulsa [T] y te vendo cafe y sellos.»");
		} else if ("anselmo_gestor".equals(npc.id)) {
			descubrirLore("lore_m3_anselmo", panel);
			boolean inspVencido = mundo.estaDerrotadoEnemigo("m3_miniboss_hacienda");
			if (misionCatastroEstado == 0) {
				misionCatastroEstado = inspVencido ? 2 : 1;
				if (inspVencido) {
					oroJugador += 120;
					panel.ganarExperiencia(120);
					panel.agregarLog("Don Anselmo: «¡Venciste al Inspector Astral! Toma +120 XP y +120 oro.»");
				} else {
					panel.agregarLog("Don Anselmo: «El Inspector de Hacienda Astral (Sala de Espera, Sur-Este) embarga hasta el alma. ¡Detenlo!»");
				}
			} else if (misionCatastroEstado == 1) {
				if (inspVencido) {
					misionCatastroEstado = 2;
					oroJugador += 120;
					panel.ganarExperiencia(120);
					panel.agregarLog("Don Anselmo: «¡Expediente archivado! +120 XP y +120 oro.»");
				} else {
					panel.agregarLog("Don Anselmo: «El Inspector sigue en la Sala de Espera (Sur -> Este). ¡Usa [T] para equiparte!»");
				}
			} else {
				panel.agregarLog("Don Anselmo: «Cruza el Puente y los Servidores hasta el Trono del Supremo Interventor.»");
			}
		} else if ("gestor_sombra".equals(npc.id)) {
			panel.agregarLog("El Tramitador: «Tengo impresos legales, pociones y el Tomo Supremo de Combate. Pulsa [T].»");
		} else if ("archivero_mayor".equals(npc.id)) {
			boolean ya = loreDescubierto.contains("lore_m3_archivero");
			descubrirLore("lore_m3_archivero", panel);
			if (!ya) {
				panel.ganarExperiencia(60);
				panel.agregarLog("Sabio Fulgencio: «El Supremo Interventor creo las derramas de todos los mundos. ¡Acaba con el! (+60 XP)»");
			} else {
				panel.agregarLog("Sabio Fulgencio: «Descansa en la Antecamara (Este) antes de cruzar al Salon del Trono.»");
			}
		}
	}

	public void resolverMonolito(int mundoActual, int zona, Personaje paco, PanelJuego panel) {
		String clave = "monolito_m" + mundoActual + "_z" + zona;
		if (loreDescubierto.contains(clave)) {
			panel.agregarLog("Este monolito ancestral ya te entrego su sabiduria.");
			return;
		}
		int cd = 12 + mundoActual;
		int d20 = ReglasDnD.tirarD20();
		int modSab = paco.getEst().calcularmodsabi();
		int total = d20 + modSab;
		panel.lanzarDadoVisual(d20, "SABIDURIA ANCESTRAL",
				"d20(" + d20 + ") " + ReglasDnD.formatearMod(modSab) + " = " + total + " vs CD " + cd);

		if (d20 == 20 || (d20 != 1 && total >= cd)) {
			Item premio = ReglasDnD.crearPocionSegura("Elixir mixto (Vida y Defensa)");
			if (paco.getInventario().agregarItem(premio)) {
				loreDescubierto.add(clave);
				if (mundoActual == 0 && zona == 1) {
					descubrirLore("lore_m1_monolito", panel);
				}
				int xp = 45 + mundoActual * 20;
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