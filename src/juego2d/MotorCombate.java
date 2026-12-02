package juego2d;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

import juego2d.ModelosMundo.Enemigo2D;
import juego2d.ReglasDnD.ArquetipoClase;
import juego2d.ReglasDnD.EstadoAlterado;
import paco.Item;
import paco.Personaje;
import paco.TipoItem;

public class MotorCombate {

	private final Personaje paco;
	private final GestorMundo mundo;
	private final GestorMisiones misiones;
	private final PanelJuego panel;

	public Enemigo2D enemigoActual;
	public boolean combateActivo = false;
	public boolean turnoJugador = true;
	public boolean victoriaFinalMultiverso = false;
	public boolean derrotaJugador = false;

	public int bonoDefensaTemporal = 0;
	public EstadoAlterado estadoJugador = EstadoAlterado.NINGUNO;
	public int turnosEstadoJugador = 0;
	public EstadoAlterado estadoEnemigo = EstadoAlterado.NINGUNO;
	public int turnosEstadoEnemigo = 0;

	public final List<String> logCombate = new ArrayList<>();

	public MotorCombate(Personaje paco, GestorMundo mundo, GestorMisiones misiones, PanelJuego panel) {
		this.paco = paco;
		this.mundo = mundo;
		this.misiones = misiones;
		this.panel = panel;
	}

	public void iniciarCombate(Enemigo2D enemigo) {
		this.enemigoActual = enemigo;
		this.combateActivo = true;
		this.derrotaJugador = false;
		limpiarEstados();
		logCombate.clear();

		int d20Paco = ReglasDnD.tirarD20();
		int iniPaco = d20Paco + paco.getEst().calcularmoddest();
		int iniEnemigo = ReglasDnD.tirarD20() + enemigo.modIniciativa;

		panel.lanzarDadoVisual(d20Paco, "INICIATIVA",
				"Paco: " + iniPaco + " vs " + enemigo.nombre + ": " + iniEnemigo);
		registrar("¡" + enemigo.nombre + "! «" + enemigo.fraseEntrada + "»");

		if (iniPaco >= iniEnemigo) {
			turnoJugador = true;
			registrar("¡Ganas la iniciativa (" + iniPaco + " vs " + iniEnemigo + ")! Tu turno.");
		} else {
			turnoJugador = false;
			registrar(enemigo.nombre + " se adelanta (" + iniEnemigo + " vs " + iniPaco + ").");
			ejecutarTurnoEnemigo();
		}
	}

	public void ejecutarAtaqueBasico() {
		if (!combateActivo || !turnoJugador || enemigoActual == null) return;
		if (procesarInicioTurnoJugador()) return;

		int d20 = ReglasDnD.tirarD20();
		int modAtq = ReglasDnD.obtenerModAtaque(paco) + ReglasDnD.bonificadorCompetencia(paco.getNivel());
		if (estadoJugador == EstadoAlterado.BENDECIDO) modAtq += 2;
		if (estadoJugador == EstadoAlterado.MIEDO) modAtq -= 2;
		int total = d20 + modAtq;

		panel.lanzarDadoVisual(d20, "ATAQUE (" + ReglasDnD.nombreAtributoPrincipal(paco) + ")",
				"d20(" + d20 + ") " + ReglasDnD.formatearMod(modAtq) + " = " + total + " vs CA " + enemigoActual.ca);

		if (d20 == 1) {
			registrar("¡PIFIA (1)! Tropiezas con las chanclas y fallas el golpe.");
			finalizarTurnoJugador();
			return;
		}

		boolean critico = (d20 == 20);
		if (critico || total >= enemigoActual.ca) {
			Item arma = paco.getArma_equipada();
			int baseArma = (arma != null && arma.getDaño() != null) ? arma.getDaño() : ReglasDnD.tirarDado(6);
			int dano = Math.max(1, baseArma + Math.max(0, ReglasDnD.obtenerModAtaque(paco)));
			if (critico) {
				dano *= 2;
				registrar("¡CRITICO (20)! Golpeas a " + enemigoActual.nombre + " por " + dano + " de daño.");
			} else {
				registrar("Impactas (" + total + " vs CA " + enemigoActual.ca + ") por " + dano + " de daño.");
			}
			aplicarDanoAEnemigo(dano);
		} else {
			registrar("Fallas (" + total + " vs CA " + enemigoActual.ca + ").");
		}

		if (combateActivo) finalizarTurnoJugador();
	}

	public void ejecutarHabilidadClase() {
		if (!combateActivo || !turnoJugador || enemigoActual == null) return;
		if (procesarInicioTurnoJugador()) return;

		ArquetipoClase arq = ReglasDnD.obtenerArquetipo(paco.getClase());
		int d20 = ReglasDnD.tirarD20();
		int mod = ReglasDnD.obtenerModAtaque(paco) + ReglasDnD.bonificadorCompetencia(paco.getNivel());
		int total = d20 + mod;

		panel.lanzarDadoVisual(d20, ReglasDnD.nombreHabilidadClase(paco.getClase()).toUpperCase(),
				"d20(" + d20 + ") " + ReglasDnD.formatearMod(mod) + " = " + total + " vs CA " + enemigoActual.ca);

		if (arq == ArquetipoClase.LANZADOR) {
			int dano = ReglasDnD.tirarDado(8) + ReglasDnD.tirarDado(6) + Math.max(1, mod);
			if (d20 == 1) {
				registrar("¡Pifia arcana! El conjuro chisporrotea sin efecto.");
			} else {
				estadoEnemigo = EstadoAlterado.QUEMADURA;
				turnosEstadoEnemigo = 2;
				registrar("¡Fuego de Sobremesa! " + dano + " de daño y QUEMADURA (2 turnos).");
				aplicarDanoAEnemigo(dano);
			}
		} else if (arq == ArquetipoClase.AGIL) {
			boolean crit = (d20 >= 19);
			if (d20 != 1 && (crit || total >= enemigoActual.ca)) {
				int dano = ReglasDnD.tirarDado(8) + ReglasDnD.tirarDado(6) + Math.max(1, mod);
				if (crit) dano += ReglasDnD.tirarDado(6);
				registrar((crit ? "¡GOLPE FURTIVO CRITICO! " : "¡Golpe Furtivo! ") + dano + " de daño.");
				aplicarDanoAEnemigo(dano);
			} else {
				registrar("El enemigo esquiva tu finta (" + total + " vs CA " + enemigoActual.ca + ").");
			}
		} else {
			if (d20 != 1 && (d20 == 20 || total >= enemigoActual.ca)) {
				int dano = ReglasDnD.tirarDado(10) + ReglasDnD.tirarDado(6) + Math.max(1, mod);
				estadoEnemigo = EstadoAlterado.MIEDO;
				turnosEstadoEnemigo = 2;
				registrar("¡Mandoble Castizo! " + dano + " de daño e infundes MIEDO (-2 ataque).");
				aplicarDanoAEnemigo(dano);
			} else {
				registrar("Fallas el mandoble (" + total + " vs CA " + enemigoActual.ca + ").");
			}
		}

		if (combateActivo) finalizarTurnoJugador();
	}

	public void ejecutarGuardia() {
		if (!combateActivo || !turnoJugador) return;
		if (procesarInicioTurnoJugador()) return;

		bonoDefensaTemporal = 3;
		estadoJugador = EstadoAlterado.COBERTURA;
		turnosEstadoJugador = 1;
		int nuevaCA = ReglasDnD.calcularCASegura(paco, bonoDefensaTemporal);
		registrar("Adoptas Guardia Cerrada (+3 CA -> CA " + nuevaCA + " y reduces especiales a la mitad).");
		finalizarTurnoJugador();
	}

	public boolean usarConsumibleCombate(int indiceMochila) {
		if (!combateActivo || !turnoJugador) return false;
		List<Item> items = paco.getInventario().getItems();
		if (indiceMochila < 0 || indiceMochila >= items.size()) return false;

		Item it = items.get(indiceMochila);
		if (it.getTipo() != TipoItem.POCION) {
			registrar("Solo puedes usar pociones o frascos arrojadizos en combate.");
			return false;
		}
		if (procesarInicioTurnoJugador()) return true;

		items.remove(indiceMochila);
		if (it.getCura() != null && it.getCura() > 0) {
			int nuevaVida = Math.min(paco.getVida_total(), paco.getVida() + it.getCura());
			paco.setVida(nuevaVida);
			registrar("Bebes " + it.getNombre() + " y recuperas +" + it.getCura() + " PV.");
		}
		if (it.getDefensa() != null && it.getDefensa() > 0) {
			bonoDefensaTemporal += it.getDefensa();
			ReglasDnD.calcularCASegura(paco, bonoDefensaTemporal);
			registrar("Obtienes +" + it.getDefensa() + " CA temporal.");
		}
		if (it.getDaño() != null && it.getDaño() > 0) {
			registrar("Arrojas " + it.getNombre() + " e infliges " + it.getDaño() + " de daño.");
			aplicarDanoAEnemigo(it.getDaño());
		}

		if (combateActivo) finalizarTurnoJugador();
		return true;
	}

	public boolean intentarHuir() {
		if (!combateActivo || !turnoJugador || enemigoActual == null) return false;
		if (enemigoActual.esJefeFinal()) {
			registrar("¡No puedes huir del Jefe Final del mundo!");
			return false;
		}
		int d20 = ReglasDnD.tirarD20();
		int modDes = paco.getEst().calcularmoddest();
		int total = d20 + modDes;
		int cd = 10 + Math.max(0, enemigoActual.modIniciativa);
		panel.lanzarDadoVisual(d20, "HUIR (DES)",
				"d20(" + d20 + ") " + ReglasDnD.formatearMod(modDes) + " = " + total + " vs CD " + cd);

		if (d20 == 20 || (d20 != 1 && total >= cd)) {
			registrar("¡Escapas del combate (" + total + " vs CD " + cd + ")!");
			limpiarEstados();
			combateActivo = false;
			enemigoActual = null;
			return true;
		}
		registrar("No logras escapar (" + total + " vs CD " + cd + ").");
		finalizarTurnoJugador();
		return false;
	}

	private boolean procesarInicioTurnoJugador() {
		if (turnosEstadoJugador > 0) {
			if (estadoJugador == EstadoAlterado.QUEMADURA) {
				int d = ReglasDnD.tirarDado(4);
				paco.setVida(Math.max(0, paco.getVida() - d));
				registrar("Sufres " + d + " de daño por QUEMADURA.");
				if (paco.getVida() <= 0) {
					derrotaJugador = true;
					combateActivo = false;
					return true;
				}
			} else if (estadoJugador == EstadoAlterado.ATURDIDO) {
				turnosEstadoJugador--;
				if (turnosEstadoJugador <= 0) estadoJugador = EstadoAlterado.NINGUNO;
				registrar("¡Estás ATURDIDO y pierdes el turno!");
				finalizarTurnoJugador();
				return true;
			}
		}
		return false;
	}

	private void finalizarTurnoJugador() {
		if (turnosEstadoJugador > 0 && estadoJugador != EstadoAlterado.COBERTURA) {
			turnosEstadoJugador--;
			if (turnosEstadoJugador <= 0) estadoJugador = EstadoAlterado.NINGUNO;
		}
		turnoJugador = false;
		ejecutarTurnoEnemigo();
	}

	public void ejecutarTurnoEnemigo() {
		if (!combateActivo || enemigoActual == null) return;

		if (turnosEstadoEnemigo > 0) {
			if (estadoEnemigo == EstadoAlterado.QUEMADURA) {
				int d = ReglasDnD.tirarDado(4);
				registrar(enemigoActual.nombre + " sufre " + d + " de daño por quemadura.");
				aplicarDanoAEnemigo(d);
				if (!combateActivo) return;
			} else if (estadoEnemigo == EstadoAlterado.ATURDIDO) {
				turnosEstadoEnemigo--;
				if (turnosEstadoEnemigo <= 0) estadoEnemigo = EstadoAlterado.NINGUNO;
				registrar(enemigoActual.nombre + " está aturdido y pierde su turno.");
				terminarTurnoEnemigo();
				return;
			}
			turnosEstadoEnemigo--;
			if (turnosEstadoEnemigo <= 0) estadoEnemigo = EstadoAlterado.NINGUNO;
		}

		int bonoAtqEnemigo = enemigoActual.bonoAtaque + (enemigoActual.fase2Activada ? 2 : 0);
		if (estadoEnemigo == EstadoAlterado.MIEDO) bonoAtqEnemigo -= 2;

		boolean usaEspecial = (enemigoActual.esJefeFinal() || enemigoActual.esMiniboss()) && ReglasDnD.tirarDado(100) <= 35;
		if (usaEspecial) {
			int d20Salv = ReglasDnD.tirarD20();
			int modSalv = obtenerModSalvacionPaco(enemigoActual.statSalvacion);
			int totalSalv = d20Salv + modSalv;
			int dano = ReglasDnD.tirarDado(enemigoActual.dadoDano) + enemigoActual.bonoDano;
			if (bonoDefensaTemporal > 0) dano = Math.max(1, dano / 2);

			if (d20Salv != 1 && (d20Salv == 20 || totalSalv >= enemigoActual.cdSalvacion)) {
				dano = Math.max(1, dano / 2);
				paco.setVida(Math.max(0, paco.getVida() - dano));
				registrar(enemigoActual.nombre + " usa " + enemigoActual.ataqueEspecialNombre
						+ ". ¡Resistes (" + totalSalv + " vs CD " + enemigoActual.cdSalvacion + ")! Recibes " + dano + " daño.");
			} else {
				paco.setVida(Math.max(0, paco.getVida() - dano));
				if (enemigoActual.efectoEspecial != EstadoAlterado.NINGUNO) {
					estadoJugador = enemigoActual.efectoEspecial;
					turnosEstadoJugador = 2;
				}
				registrar("¡" + enemigoActual.nombre + " desata " + enemigoActual.ataqueEspecialNombre
						+ "! -" + dano + " PV y estado " + enemigoActual.efectoEspecial.etiqueta + ".");
			}
		} else {
			int d20 = ReglasDnD.tirarD20();
			int total = d20 + bonoAtqEnemigo;
			int caPaco = ReglasDnD.calcularCASegura(paco, bonoDefensaTemporal);

			if (d20 == 1) {
				registrar(enemigoActual.nombre + " falla su ataque (1 natural).");
			} else if (d20 == 20 || total >= caPaco) {
				int dano = Math.max(1, ReglasDnD.tirarDado(enemigoActual.dadoDano) + enemigoActual.bonoDano);
				if (d20 == 20) dano *= 2;
				if (bonoDefensaTemporal > 0) dano = Math.max(1, dano / 2);
				paco.setVida(Math.max(0, paco.getVida() - dano));
				registrar(enemigoActual.nombre + (d20 == 20 ? " mete CRITICO" : " golpea")
						+ " (" + total + " vs CA " + caPaco + ") por " + dano + " de daño.");
			} else {
				registrar(enemigoActual.nombre + " falla (" + total + " vs CA " + caPaco + ").");
			}
		}

		if (paco.getVida() <= 0) {
			derrotaJugador = true;
			combateActivo = false;
			limpiarEstados();
			return;
		}

		terminarTurnoEnemigo();
	}

	private void terminarTurnoEnemigo() {
		bonoDefensaTemporal = 0;
		if (estadoJugador == EstadoAlterado.COBERTURA) {
			estadoJugador = EstadoAlterado.NINGUNO;
			turnosEstadoJugador = 0;
		}
		ReglasDnD.calcularCASegura(paco, 0);
		turnoJugador = true;
	}

	private void aplicarDanoAEnemigo(int dano) {
		enemigoActual.vida = Math.max(0, enemigoActual.vida - dano);
		if (enemigoActual.esJefeFinal() && !enemigoActual.fase2Activada
				&& enemigoActual.vida > 0 && enemigoActual.vida <= enemigoActual.vidaMax / 2) {
			enemigoActual.fase2Activada = true;
			registrar("¡ALERTA! " + enemigoActual.nombre + " entra en FASE 2 FURIOSA (+2 ataque).");
		}
		if (enemigoActual.vida <= 0) {
			victoriaEnCombate();
		}
	}

	private void victoriaEnCombate() {
		enemigoActual.derrotado = true;
		combateActivo = false;
		limpiarEstados();
		ReglasDnD.calcularCASegura(paco, 0);

		misiones.enemigosDerrotados++;
		misiones.oroJugador += enemigoActual.oroRecompensa;
		panel.ganarExperiencia(enemigoActual.xpRecompensa);
		panel.mostrarTextoFlotante(enemigoActual.x, enemigoActual.y,
				"+" + enemigoActual.xpRecompensa + " XP  +" + enemigoActual.oroRecompensa + " Oro", new Color(255, 220, 80));

		Item botin = Item.obtenerItemAleatorio(enemigoActual.rarezaDrop);
		String extraBotin = "";
		if (botin != null && paco.getInventario().agregarItem(botin)) {
			extraBotin = " y botin [" + botin.getNombre() + "]";
		}
		registrar("¡Vences a " + enemigoActual.nombre + "! +" + enemigoActual.xpRecompensa
				+ " XP, +" + enemigoActual.oroRecompensa + " oro" + extraBotin + ".");

		if (enemigoActual.esJefeFinal()) {
			int jefesVencidos = mundo.contarJefesFinalesDerrotados();
			if (jefesVencidos >= GestorMundo.TOTAL_MUNDOS) {
				victoriaFinalMultiverso = true;
				panel.agregarLog("¡VICTORIA TOTAL! Has derrotado a los 3 Jefes Finales del Multiverso.");
			} else {
				panel.agregarLog("¡JEFE DE MUNDO DERROTADO (" + jefesVencidos + "/3)! Usa el Portal [E] para viajar a otro mundo.");
			}
		}
		enemigoActual = null;
	}

	private int obtenerModSalvacionPaco(String stat) {
		if ("DES".equalsIgnoreCase(stat)) return paco.getEst().calcularmoddest();
		if ("SAB".equalsIgnoreCase(stat)) return paco.getEst().calcularmodsabi();
		return paco.getEst().calcularmodconsti();
	}

	public void limpiarEstados() {
		bonoDefensaTemporal = 0;
		estadoJugador = EstadoAlterado.NINGUNO;
		turnosEstadoJugador = 0;
		estadoEnemigo = EstadoAlterado.NINGUNO;
		turnosEstadoEnemigo = 0;
	}

	private void registrar(String msg) {
		logCombate.add(msg);
		if (logCombate.size() > 7) logCombate.remove(0);
		panel.agregarLog(msg);
	}
}