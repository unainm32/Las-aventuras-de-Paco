package juego2d;

import java.awt.Color;

import juego2d.ModelosMundo.Enemigo2D;
import juego2d.ReglasDnD.ArquetipoClase;
import juego2d.ReglasDnD.EstadoAlterado;
import paco.Item;
import paco.Personaje;

public class MotorCombate {

	public Enemigo2D enemigoActual;
	public int opcionCombate = 0;
	public int cooldownTecnica = 0;
	public int turnoCombate = 1;
	public boolean turnoJugador = true;
	public int esperaTurnoEnemigo = 0;

	public int bonoDefensaCombate = 0;
	public EstadoAlterado estadoJugador = EstadoAlterado.NINGUNO;
	public int turnosEstadoJugador = 0;
	public EstadoAlterado estadoEnemigo = EstadoAlterado.NINGUNO;
	public int turnosEstadoEnemigo = 0;

	public String mensajePrincipal = "";
	public String mensajeSecundario = "";

	public void iniciarCombate(Enemigo2D enemigo, Personaje paco, PanelJuego panel) {
		this.enemigoActual = enemigo;
		this.opcionCombate = 0;
		this.cooldownTecnica = 0;
		this.turnoCombate = 1;
		this.bonoDefensaCombate = 0;
		this.estadoJugador = EstadoAlterado.NINGUNO;
		this.turnosEstadoJugador = 0;
		this.estadoEnemigo = EstadoAlterado.NINGUNO;
		this.turnosEstadoEnemigo = 0;

		ReglasDnD.calcularCASegura(paco, 0);

		int d20Paco = ReglasDnD.tirarD20();
		int iniPaco = d20Paco + paco.getEst().calcularmoddest();
		int d20En = ReglasDnD.tirarD20();
		int iniEn = d20En + enemigo.modIniciativa;

		panel.lanzarDadoVisual(d20Paco, "INICIATIVA",
				"Paco: " + d20Paco + ReglasDnD.formatearMod(paco.getEst().calcularmoddest()) + "=" + iniPaco
				+ " vs " + iniEn);

		turnoJugador = (iniPaco >= iniEn);
		esperaTurnoEnemigo = turnoJugador ? 0 : 48;

		mensajePrincipal = enemigo.fraseEntrada;
		if (turnoJugador) {
			mensajeSecundario = "¡Ganas iniciativa (" + iniPaco + " vs " + iniEn + ")! Elige tu accion tactica.";
		} else {
			mensajeSecundario = "¡" + enemigo.nombre + " se adelanta (" + iniEn + " vs " + iniPaco + ") y ataca primero!";
		}
	}

	public void actualizar(Personaje paco, GestorMisiones misiones, PanelJuego panel) {
		if (!turnoJugador && enemigoActual != null && enemigoActual.vida > 0) {
			if (esperaTurnoEnemigo > 0) {
				esperaTurnoEnemigo--;
			} else {
				ejecutarTurnoEnemigo(paco, misiones, panel);
			}
		}
	}

	public void ejecutarAccionJugador(int opcion, Personaje paco, GestorMisiones misiones, PanelJuego panel) {
		if (!turnoJugador || enemigoActual == null) return;

		if (opcion == 0) {
			atacarEnemigo(false, paco, misiones, panel);
		} else if (opcion == 1) {
			if (cooldownTecnica > 0) {
				mensajeSecundario = "Habilidad en enfriamiento (" + cooldownTecnica + " turno/s). Elige otra accion.";
				return;
			}
			ejecutarHabilidadClase(paco, misiones, panel);
		} else if (opcion == 2) {
			ejecutarGuardiaCobertura(paco, panel);
		} else if (opcion == 3) {
			panel.abrirInventarioDesdeCombate();
		} else if (opcion == 4) {
			intentarHuir(paco, panel);
		}
	}

	private void atacarEnemigo(boolean ataquePoderoso, Personaje paco, GestorMisiones misiones, PanelJuego panel) {
		int d20 = ReglasDnD.tirarD20();
		int mod = ReglasDnD.obtenerModAtaque(paco);
		int comp = ReglasDnD.bonificadorCompetencia(paco.getNivel());
		Item arma = paco.getArma_equipada();
		int bonusArma = (arma != null && arma.getBonustohit() != null) ? arma.getBonustohit() : 0;
		int bonusEstado = (estadoJugador == EstadoAlterado.BENDECIDO) ? 2 : 0;
		int penalizacion = ataquePoderoso ? -2 : 0;
		int totalAtaque = d20 + mod + comp + bonusArma + bonusEstado + penalizacion;

		int caObjetivo = enemigoActual.ca - (estadoEnemigo == EstadoAlterado.ATURDIDO ? 2 : 0);
		String nombreArma = (arma != null) ? arma.getNombre() : "Puño castizo";
		String statTag = ReglasDnD.nombreAtributoPrincipal(paco);

		panel.lanzarDadoVisual(d20, ataquePoderoso ? "MANDOBLE CASTIZO" : "ATAQUE (" + statTag + ")",
				"d20(" + d20 + ") " + ReglasDnD.formatearMod(mod) + " +" + comp + (penalizacion != 0 ? " -2" : "")
				+ " = " + totalAtaque + " vs CA " + caObjetivo);

		if (d20 == 1) {
			paco.setVida(Math.max(1, paco.getVida() - 1));
			panel.activarShake(8);
			panel.agregarTextoFlotante(200, PanelJuego.HUD_ALTO + 185, "-1 (PIFIA)", new Color(255, 95, 95));
			mensajePrincipal = "¡PIFIA NATURAL (1)! Al blandir " + nombreArma + " te pisas los cordones.";
			mensajeSecundario = "Fallaste de forma gloriosa y sufres 1 de daño moral.";
			pasarTurnoAEnemigo();
			return;
		}

		boolean acierta = (d20 == 20) || (totalAtaque >= caObjetivo);
		if (acierta) {
			int baseArma = (arma != null && arma.getDaño() != null && arma.getDaño() > 0) ? arma.getDaño() : 2;
			int dadoExtra = ReglasDnD.tirarDado(6) + (ataquePoderoso ? ReglasDnD.tirarDado(6) : 0);
			int dano = Math.max(1, baseArma + dadoExtra + mod);

			if (d20 == 20) {
				dano *= 2;
				panel.activarShake(14);
				panel.agregarTextoFlotante(690, PanelJuego.HUD_ALTO + 145, "-" + dano + " ¡CRITICO!", new Color(255, 215, 65));
				mensajePrincipal = "¡CRITICO NATURAL (20)! ¡ZASCAA con " + nombreArma + " por " + dano + " de daño!";
			} else {
				panel.activarShake(6);
				panel.agregarTextoFlotante(700, PanelJuego.HUD_ALTO + 145, "-" + dano + " PV", new Color(255, 130, 95));
				mensajePrincipal = "¡Impacto (" + totalAtaque + " vs CA " + caObjetivo + ") con "
						+ nombreArma + " -> " + dano + " de daño!";
			}

			if (ataquePoderoso && ReglasDnD.tirarDado(100) <= 55 && !enemigoActual.esJefeFinal()) {
				aplicarEstadoEnemigo(EstadoAlterado.MIEDO, 2);
				mensajePrincipal += " ¡Impones MIEDO!";
			}
			aplicarDanoAEnemigo(dano, paco, misiones, panel);
		} else {
			panel.agregarTextoFlotante(700, PanelJuego.HUD_ALTO + 145, "¡FALLO!", new Color(185, 200, 220));
			mensajePrincipal = "Fallas el golpe (" + totalAtaque + " vs CA " + caObjetivo + ").";
			mensajeSecundario = enemigoActual.nombre + " se rie con sorna.";
			pasarTurnoAEnemigo();
		}
	}

	private void ejecutarHabilidadClase(Personaje paco, GestorMisiones misiones, PanelJuego panel) {
		cooldownTecnica = 2;
		ArquetipoClase arq = ReglasDnD.obtenerArquetipo(paco.getClase());

		if (arq == ArquetipoClase.LANZADOR) {
			int d20 = ReglasDnD.tirarD20();
			int mod = ReglasDnD.obtenerModAtaque(paco);
			int comp = ReglasDnD.bonificadorCompetencia(paco.getNivel());
			int total = d20 + mod + comp;
			panel.lanzarDadoVisual(d20, "CONJURO ARCANO",
					"d20(" + d20 + ") " + ReglasDnD.formatearMod(mod) + " +" + comp + " = " + total + " vs CA " + enemigoActual.ca);

			if (d20 == 1) {
				mensajePrincipal = "¡PIFIA (1)! En vez de fuego invocas una nube de humo de churros.";
				mensajeSecundario = "Huele de maravilla, pero no hace daño.";
				pasarTurnoAEnemigo();
			} else if (d20 == 20 || total >= enemigoActual.ca) {
				int dano = ReglasDnD.tirarDado(8) + ReglasDnD.tirarDado(8) + Math.max(1, mod);
				if (d20 == 20) dano *= 2;
				panel.activarShake(12);
				aplicarEstadoEnemigo(EstadoAlterado.QUEMADURA, 2);
				panel.agregarTextoFlotante(690, PanelJuego.HUD_ALTO + 145, "-" + dano + " +QUEMADURA", new Color(255, 145, 75));
				mensajePrincipal = (d20 == 20 ? "¡CRITICO ARCANO (20)! " : "¡Conjuro exitoso! ")
						+ "Infliges " + dano + " de daño y aplicas QUEMADURA (2 turnos).";
				aplicarDanoAEnemigo(dano, paco, misiones, panel);
			} else {
				panel.agregarTextoFlotante(700, PanelJuego.HUD_ALTO + 145, "¡FALLO!", new Color(185, 200, 220));
				mensajePrincipal = "El conjuro roza la oreja del enemigo (" + total + " vs CA " + enemigoActual.ca + ").";
				mensajeSecundario = "La magia hoy anda vaga.";
				pasarTurnoAEnemigo();
			}
		} else if (arq == ArquetipoClase.AGIL) {
			int d20 = ReglasDnD.tirarD20();
			int mod = ReglasDnD.obtenerModAtaque(paco);
			int comp = ReglasDnD.bonificadorCompetencia(paco.getNivel());
			int total = d20 + mod + comp + 1;
			panel.lanzarDadoVisual(d20, "GOLPE FURTIVO (DES)",
					"d20(" + d20 + ") " + ReglasDnD.formatearMod(mod) + " +" + (comp + 1) + " = " + total + " vs CA " + enemigoActual.ca);

			if (d20 == 1) {
				mensajePrincipal = "¡PIFIA (1)! Haces una voltereta tan elegante que te mareas tu solo.";
				mensajeSecundario = "Pierdes la oportunidad de ataque.";
				pasarTurnoAEnemigo();
			} else if (d20 >= 19 || total >= enemigoActual.ca) {
				Item arma = paco.getArma_equipada();
				int base = (arma != null && arma.getDaño() != null) ? arma.getDaño() : 2;
				int dano = base + ReglasDnD.tirarDado(6) + ReglasDnD.tirarDado(6) + Math.max(1, mod);
				boolean crit = (d20 >= 19);
				if (crit) dano *= 2;
				panel.activarShake(12);
				if (!enemigoActual.esJefeFinal()) {
					aplicarEstadoEnemigo(EstadoAlterado.ATURDIDO, 1);
				}
				panel.agregarTextoFlotante(690, PanelJuego.HUD_ALTO + 145, "-" + dano + (crit ? " ¡CRIT!" : ""), new Color(135, 240, 195));
				mensajePrincipal = (crit ? "¡CRITICO FURTIVO (" + d20 + ")! " : "¡Punto vital! ")
						+ dano + " de daño" + (!enemigoActual.esJefeFinal() ? " y ATURDES al rival." : ".");
				aplicarDanoAEnemigo(dano, paco, misiones, panel);
			} else {
				mensajePrincipal = "Tu finta no logra abrir hueco en su defensa (" + total + " vs CA " + enemigoActual.ca + ").";
				mensajeSecundario = "El enemigo cubre su flanco.";
				pasarTurnoAEnemigo();
			}
		} else {
			atacarEnemigo(true, paco, misiones, panel);
		}
	}

	private void ejecutarGuardiaCobertura(Personaje paco, PanelJuego panel) {
		estadoJugador = EstadoAlterado.COBERTURA;
		turnosEstadoJugador = 2;
		bonoDefensaCombate = 3;
		int nuevaCA = ReglasDnD.calcularCASegura(paco, bonoDefensaCombate);

		int curaFoco = Math.max(2, paco.getEst().calcularmodconsti() + 2);
		int vidaAntes = paco.getVida();
		paco.setVida(Math.min(paco.getVida_total(), paco.getVida() + curaFoco));
		int curadoReal = paco.getVida() - vidaAntes;

		panel.lanzarDadoVisual(20, "POSTURA DE GUARDIA", "CA sube a " + nuevaCA + " (2 turnos)");
		panel.agregarTextoFlotante(190, PanelJuego.HUD_ALTO + 185, "CA " + nuevaCA + " (+" + curadoReal + " PV)", new Color(115, 210, 255));
		mensajePrincipal = "¡Adoptas Guardia y Cobertura! Tu CA sube a " + nuevaCA + " durante 2 turnos.";
		mensajeSecundario = "Respiras hondo (+" + curadoReal + " PV) y reduces a la mitad los ataques especiales.";
		pasarTurnoAEnemigo();
	}

	private void intentarHuir(Personaje paco, PanelJuego panel) {
		if (enemigoActual.esJefeFinal()) {
			mensajePrincipal = "¡Don Dragon cierra la puerta con llave de comunidad! ¡No puedes huir del Jefe Final!";
			mensajeSecundario = "Toca plantar cara con el d20 en mano.";
			return;
		}
		int d20 = ReglasDnD.tirarD20();
		int modDes = paco.getEst().calcularmoddest();
		int total = d20 + modDes;
		panel.lanzarDadoVisual(d20, "PRUEBA DE HUIDA (DES)",
				"d20(" + d20 + ") " + ReglasDnD.formatearMod(modDes) + " = " + total + " vs CD 12");

		if (d20 == 20 || (d20 != 1 && total >= 12)) {
			limpiarEstadosCombate(paco);
			enemigoActual = null;
			panel.finalizarHuidaCombate("¡Huyes por patas (" + total + " vs CD 12)! Mejor vivir para almorzar otro dia.");
		} else {
			mensajePrincipal = (d20 == 1 ? "¡PIFIA (1)! " : "No consigues escapar (" + total + " vs CD 12). ")
					+ "Te enredas con la capa.";
			mensajeSecundario = enemigoActual.nombre + " aprovecha para atacar.";
			pasarTurnoAEnemigo();
		}
	}

	public void aplicarEstadoEnemigo(EstadoAlterado estado, int turnos) {
		this.estadoEnemigo = estado;
		this.turnosEstadoEnemigo = turnos;
	}

	public void aplicarDanoAEnemigo(int dano, Personaje paco, GestorMisiones misiones, PanelJuego panel) {
		enemigoActual.vida = Math.max(0, enemigoActual.vida - dano);

		// Segunda fase del Jefe Final al bajar del 50% de vida
		if (enemigoActual.esJefeFinal() && !enemigoActual.fase2Activada
				&& enemigoActual.vida > 0 && enemigoActual.vida <= enemigoActual.vidaMax / 2) {
			enemigoActual.fase2Activada = true;
			enemigoActual.bonoAtaque += 2;
			enemigoActual.bonoDano += 2;
			enemigoActual.colorPrincipal = new Color(210, 35, 95);
			panel.activarShake(16);
			mensajeSecundario = "¡FASE 2! Don Dragon entra en MODO DERRAMA FURIOSA (+2 Atq / +2 Daño)!";
			pasarTurnoAEnemigo();
			return;
		}

		if (enemigoActual.vida <= 0) {
			victoriaEnCombate(paco, misiones, panel);
		} else {
			mensajeSecundario = enemigoActual.nombre + " aguanta con " + enemigoActual.vida + "/" + enemigoActual.vidaMax + " PV.";
			pasarTurnoAEnemigo();
		}
	}

	public void pasarTurnoAEnemigo() {
		turnoJugador = false;
		esperaTurnoEnemigo = 50;
	}

	private void ejecutarTurnoEnemigo(Personaje paco, GestorMisiones misiones, PanelJuego panel) {
		if (enemigoActual == null || enemigoActual.vida <= 0) return;

		// 1. Tick de estado alterado del enemigo al inicio de su turno
		if (estadoEnemigo == EstadoAlterado.QUEMADURA && turnosEstadoEnemigo > 0) {
			int danoFuego = ReglasDnD.tirarDado(4) + 1;
			enemigoActual.vida = Math.max(0, enemigoActual.vida - danoFuego);
			turnosEstadoEnemigo--;
			if (turnosEstadoEnemigo <= 0) estadoEnemigo = EstadoAlterado.NINGUNO;
			panel.agregarTextoFlotante(700, PanelJuego.HUD_ALTO + 145, "-" + danoFuego + " FUEGO", new Color(255, 130, 55));
			if (enemigoActual.vida <= 0) {
				victoriaEnCombate(paco, misiones, panel);
				return;
			}
		}

		if (estadoEnemigo == EstadoAlterado.ATURDIDO && turnosEstadoEnemigo > 0) {
			turnosEstadoEnemigo--;
			if (turnosEstadoEnemigo <= 0) estadoEnemigo = EstadoAlterado.NINGUNO;
			mensajePrincipal = "¡" + enemigoActual.nombre + " esta ATURDIDO y pierde su turno!";
			mensajeSecundario = "¡Aprovecha la apertura, Paco!";
			finalizarTurnoEnemigo(paco);
			return;
		}

		int caPaco = ReglasDnD.calcularCASegura(paco, bonoDefensaCombate);
		int penalizacionMiedo = (estadoEnemigo == EstadoAlterado.MIEDO && turnosEstadoEnemigo > 0) ? -2 : 0;
		if (estadoEnemigo == EstadoAlterado.MIEDO && turnosEstadoEnemigo > 0) {
			turnosEstadoEnemigo--;
			if (turnosEstadoEnemigo <= 0) estadoEnemigo = EstadoAlterado.NINGUNO;
		}

		// 2. Cada 3 turnos (o cada 2 en Fase 2 del Jefe) lanza ataque especial con tirada de salvacion
		int cadenciaEspecial = (enemigoActual.esJefeFinal() && enemigoActual.fase2Activada) ? 2 : 3;
		if (turnoCombate % cadenciaEspecial == 0) {
			int d20 = ReglasDnD.tirarD20();
			int modSalv;
			if ("SAB".equals(enemigoActual.statSalvacion)) {
				modSalv = paco.getEst().calcularmodsabi();
			} else if ("DES".equals(enemigoActual.statSalvacion)) {
				modSalv = paco.getEst().calcularmoddest();
			} else {
				modSalv = paco.getEst().calcularmodconsti();
			}
			int bonusBendicion = (estadoJugador == EstadoAlterado.BENDECIDO) ? 2 : 0;
			int total = d20 + modSalv + bonusBendicion;
			int danoBase = ReglasDnD.tirarDado(enemigoActual.dadoDano) + enemigoActual.bonoDano;

			if (estadoJugador == EstadoAlterado.COBERTURA) {
				danoBase = Math.max(1, danoBase / 2);
			}

			panel.lanzarDadoVisual(d20, "SALVACION (" + enemigoActual.statSalvacion + ")",
					"d20(" + d20 + ") " + ReglasDnD.formatearMod(modSalv) + " = " + total + " vs CD " + enemigoActual.cdSalvacion);

			if (d20 == 20 || (d20 != 1 && total >= enemigoActual.cdSalvacion)) {
				int danoReducido = Math.max(1, danoBase / 2);
				paco.setVida(Math.max(0, paco.getVida() - danoReducido));
				panel.agregarTextoFlotante(200, PanelJuego.HUD_ALTO + 185, "-" + danoReducido + " (SALV)", new Color(255, 200, 95));
				mensajePrincipal = enemigoActual.nombre + " usa '" + enemigoActual.ataqueEspecialNombre + "'.";
				mensajeSecundario = "¡Salvacion superada (" + total + ")! Solo recibes " + danoReducido + " de daño.";
			} else {
				int danoFinal = (d20 == 1) ? danoBase + 3 : danoBase;
				paco.setVida(Math.max(0, paco.getVida() - danoFinal));
				panel.activarShake(12);
				panel.agregarTextoFlotante(200, PanelJuego.HUD_ALTO + 185, "-" + danoFinal + " PV", new Color(255, 85, 85));
				mensajePrincipal = enemigoActual.nombre + " desata '" + enemigoActual.ataqueEspecialNombre + "'!";
				mensajeSecundario = (d20 == 1 ? "¡PIFIA en salvacion! " : "Fallas la salvacion (" + total + "). ")
						+ "Recibes " + danoFinal + " de daño.";

				if (enemigoActual.efectoEspecial != null
						&& enemigoActual.efectoEspecial != EstadoAlterado.NINGUNO
						&& estadoJugador != EstadoAlterado.COBERTURA) {
					estadoJugador = enemigoActual.efectoEspecial;
					turnosEstadoJugador = 2;
					mensajeSecundario += " [" + estadoJugador.etiqueta + "]";
				}
			}
		} else {
			int d20 = ReglasDnD.tirarD20();
			int bonoAtqEnemigo = enemigoActual.bonoAtaque + penalizacionMiedo;
			int totalAtaque = d20 + bonoAtqEnemigo;
			panel.lanzarDadoVisual(d20, "ATAQUE ENEMIGO",
					"d20(" + d20 + ") " + ReglasDnD.formatearMod(bonoAtqEnemigo) + " = " + totalAtaque + " vs CA " + caPaco);

			if (d20 == 1) {
				panel.agregarTextoFlotante(700, PanelJuego.HUD_ALTO + 145, "¡PIFIA!", new Color(115, 245, 165));
				mensajePrincipal = "¡" + enemigoActual.nombre + " saca PIFIA (1) y tropieza solo!";
				mensajeSecundario = "Te libras por los pelos. ¡Tu turno!";
			} else if (d20 == 20 || totalAtaque >= caPaco) {
				int dano = Math.max(1, ReglasDnD.tirarDado(enemigoActual.dadoDano) + enemigoActual.bonoDano);
				if (d20 == 20) {
					dano *= 2;
					panel.activarShake(14);
					mensajePrincipal = "¡CRITICO ENEMIGO (20)! " + enemigoActual.nombre + " te suelta un golpetazo de " + dano + "!";
				} else {
					panel.activarShake(7);
					mensajePrincipal = enemigoActual.nombre + " acierta (" + totalAtaque + " vs CA " + caPaco + ") por " + dano + " de daño.";
				}
				paco.setVida(Math.max(0, paco.getVida() - dano));
				panel.agregarTextoFlotante(200, PanelJuego.HUD_ALTO + 185, "-" + dano + " PV", new Color(255, 85, 85));
				mensajeSecundario = "Te quedan " + paco.getVida() + "/" + paco.getVida_total() + " PV.";
			} else {
				panel.agregarTextoFlotante(200, PanelJuego.HUD_ALTO + 185, "¡BLOQUEO CA " + caPaco + "!", new Color(115, 205, 255));
				mensajePrincipal = "¡Bloqueado! " + enemigoActual.nombre + " saca " + totalAtaque + " contra tu CA " + caPaco + ".";
				mensajeSecundario = "¡Tu turno, Paco!";
			}
		}

		// 3. Tick de quemadura sobre Paco si la sufrio previamente
		if (paco.getVida() > 0 && estadoJugador == EstadoAlterado.QUEMADURA && turnosEstadoJugador > 0) {
			int dBurn = 2;
			paco.setVida(Math.max(0, paco.getVida() - dBurn));
			mensajeSecundario += " (-" + dBurn + " PV por quemadura)";
		}

		if (paco.getVida() <= 0) {
			limpiarEstadosCombate(paco);
			panel.activarGameOver();
			return;
		}

		finalizarTurnoEnemigo(paco);
	}

	private void finalizarTurnoEnemigo(Personaje paco) {
		turnoCombate++;
		if (cooldownTecnica > 0) cooldownTecnica--;

		if (turnosEstadoJugador > 0) {
			turnosEstadoJugador--;
			if (turnosEstadoJugador <= 0) {
				estadoJugador = EstadoAlterado.NINGUNO;
				bonoDefensaCombate = 0;
				ReglasDnD.calcularCASegura(paco, 0);
			}
		}
		turnoJugador = true;
	}

	private void victoriaEnCombate(Personaje paco, GestorMisiones misiones, PanelJuego panel) {
		enemigoActual.derrotado = true;
		misiones.enemigosDerrotados++;
		int xpGanada = enemigoActual.xpRecompensa;
		int oroGanado = enemigoActual.oroRecompensa;
		misiones.oroJugador += oroGanado;
		limpiarEstadosCombate(paco);

		Item botin = enemigoActual.esJefeFinal()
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

		boolean eraJefeFinal = enemigoActual.esJefeFinal();
		String nombreVencido = enemigoActual.nombre;
		enemigoActual = null;

		panel.completarVictoriaCombate(nombreVencido, xpGanada, oroGanado, textoBotin, eraJefeFinal);
	}

	public void limpiarEstadosCombate(Personaje paco) {
		bonoDefensaCombate = 0;
		estadoJugador = EstadoAlterado.NINGUNO;
		turnosEstadoJugador = 0;
		estadoEnemigo = EstadoAlterado.NINGUNO;
		turnosEstadoEnemigo = 0;
		ReglasDnD.calcularCASegura(paco, 0);
	}
}