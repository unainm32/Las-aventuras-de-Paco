package paco;

import java.io.Serializable;

public class Personaje implements Serializable {

	private static final long serialVersionUID = 1L;

	private String nombre;
	private String apellido;
	private Integer nivel;
	private TipoClase clase;
	private TipoArmadura tipoarmadura;
	private Integer armor;
	private Integer vida;
	private Integer vida_total;

	private Integer peso_max;
	private Item arma_equipada;
	private Item armadura_equipada;
	private Item escudo_equipado;

	private Inventario inventario;

	private Estadisticas est;

	public Personaje(String nombre, String apellido, Integer nivel, TipoClase clase, TipoArmadura tipoarmadura,
			Estadisticas est, Integer vida_total, Integer vida, Integer armor) {
		super();
		this.nombre = nombre;
		this.apellido = apellido;
		this.nivel = nivel;
		this.clase = clase;
		this.tipoarmadura = tipoarmadura;
		this.est = est;

		this.vida_total = calculadordevida();
		this.vida = this.vida_total;
		this.armor = calculadordearmor();
		this.peso_max = calculadordepesmax();
		this.inventario = new Inventario(this);
	}

	public int calculadordevida() {
		vida_total = (clase.getDadoDeVida() + est.getBonoconstitucion()) * nivel;
		return vida_total;
	}

	public int calculadordepesmax() {
		peso_max = est.getFuerza() * 15;
		return peso_max;
	}

	public int calculadordearmor() {
		int bondestreza = 0;

		if (tipoarmadura == TipoArmadura.SINARM) {
			armor = 10 + est.getBonodestreza();
		} else if (tipoarmadura == TipoArmadura.ESCUDO) {
			armor = 10 + est.getBonodestreza();
		} else if (tipoarmadura == TipoArmadura.ARMLIGERA) {
			armor = tipoarmadura.getArmor() + est.getBonodestreza();
		} else if (tipoarmadura == TipoArmadura.ARMMEDIANA) {
			if (est.getBonodestreza() > 2) {
				bondestreza = 2;
				armor = tipoarmadura.getArmor() + bondestreza;
			} else {
				armor = tipoarmadura.getArmor() + est.getBonodestreza();
			}
		} else if (tipoarmadura == TipoArmadura.ARMPESADA) {
			armor = tipoarmadura.getArmor();
		}

		if (armadura_equipada != null) {
			if (armadura_equipada.getTipoarm() == TipoArmadura.ARMLIGERA) {
				armor = armadura_equipada.getDefensa() + est.getBonodestreza();
			} else if (armadura_equipada.getTipoarm() == TipoArmadura.ARMMEDIANA) {
				if (est.getBonodestreza() > 2) {
					bondestreza = 2;
					armor = armadura_equipada.getDefensa() + bondestreza;
				} else {
					armor = armadura_equipada.getDefensa() + est.getBonodestreza();
				}
			} else if (armadura_equipada.getTipoarm() == TipoArmadura.ARMPESADA) {
				armor = armadura_equipada.getDefensa();
			}

			if (escudo_equipado.getTipoarm() == TipoArmadura.ESCUDO) {
				armor = armor + escudo_equipado.getDefensa();
			}
		}
		return armor;
	}

	public void guardarYEquiparArmadura(Item itemArmadura, boolean esEscudo) {
		if (itemArmadura == null) {
			return;
		}
		if (this.inventario != null) {
			this.inventario.agregarItem(itemArmadura);
		}
		if (esEscudo) {
			this.escudo_equipado = itemArmadura;
		} else {
			this.armadura_equipada = itemArmadura;
		}
	}

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	public String getApellido() {
		return apellido;
	}

	public void setApellido(String apellido) {
		this.apellido = apellido;
	}

	public Integer getNivel() {
		return nivel;
	}

	public void setNivel(Integer nivel) {
		this.nivel = nivel;
	}

	public TipoClase getClase() {
		return clase;
	}

	public void setClase(TipoClase clase) {
		this.clase = clase;
	}

	public TipoArmadura getTipoarmadura() {
		return tipoarmadura;
	}

	public void setTipoarmadura(TipoArmadura tipoarmadura) {

		this.tipoarmadura = tipoarmadura;

	}

	public Integer getArmor() {
		return armor;
	}

	public void setArmor(Integer armor) {
		this.armor = armor;
	}

	public Integer getVida() {
		return vida;
	}

	public void setVida(Integer vida) {
		this.vida = vida;
	}

	public Integer getVida_total() {
		return vida_total;
	}

	public void setVida_total(Integer vida_total) {
		this.vida_total = vida_total;
	}

	public Integer getPeso_max() {
		return peso_max;
	}

	public void setPeso_max(Integer peso_max) {
		this.peso_max = peso_max;
	}

	public Item getArma_equipada() {
		return arma_equipada;
	}

	public void setArma_equipada(Item arma_equipada) {
		this.arma_equipada = arma_equipada;
	}

	public Item getArmadura_equipada() {
		return armadura_equipada;
	}

	public void setArmadura_equipada(Item armadura_equipada) {
		this.armadura_equipada = armadura_equipada;
	}

	public Item getEscudo_equipado() {
		return escudo_equipado;
	}

	public void setEscudo_equipado(Item escudo_equipado) {
		this.escudo_equipado = escudo_equipado;
	}

	public Estadisticas getEst() {
		return est;
	}

	public void setEst(Estadisticas est) {
		this.est = est;
	}

	public Inventario getInventario() {
		return inventario;
	}

	public void setInventario(Inventario inventario) {
		this.inventario = inventario;
	}

	public void info() {
		System.out.println(" ");
		System.out.println("════════════════════════════════════════");
		System.out.println("       --- Ficha de Personaje ---       ");
		System.out.println("════════════════════════════════════════");
		System.out.println("  ");

		System.out.println("            ={     " + vida + "/" + vida_total + "     }=");
		System.out.println("={            <●●●●●●●●●●>            }=");
//		System.out.println("={    		 <●●●●●●○○○○>     }=");
		System.out.println(Colores.formatearFrase("Armadura: " + armor));

		System.out.println(" ");
		System.out.println("Nombre: " + nombre);
		System.out.println("Apellido: " + apellido);
		System.out.println(Colores.formatearFrase("Nivel: " + nivel));
		System.out.println(Colores.formatearFrase("Clase: " + clase));
		System.out.println(Colores.formatearFrase("Tipo de armadura: " + tipoarmadura));
		System.out.println(" ");

		System.out.println("");

		System.out.println("════════════════════════════════════════");
		System.out.println("         --- Estadisticas ---           ");
		System.out.println("════════════════════════════════════════");
		System.out.println(" ");

		System.out.println(Colores.formatearFrase("Fuerza: " + est.getFuerza() + " ||bonus: " + est.getBonofuerza()));
		System.out.println(
				Colores.formatearFrase("Destreza: " + est.getDestreza() + " ||bonus: " + est.getBonodestreza()));
		System.out.println(Colores
				.formatearFrase("Constitucion: " + est.getConstitucion() + " ||bonus: " + est.getBonoconstitucion()));
		System.out.println(
				Colores.formatearFrase("Sabiduria: " + est.getSabiduria() + " ||bonus: " + est.getBonosabiduria()));
		System.out.println(Colores
				.formatearFrase("Inteligencia: " + est.getInteligencia() + " ||bonus: " + est.getBonointeligencia()));
		System.out
				.println(Colores.formatearFrase("Carisma: " + est.getCarisma() + " ||bonus: " + est.getBonocarisma()));
		System.out.println("════════════════════════════════════════");
	}

	@Override
	public String toString() {
		return "Personaje [nombre=" + nombre + ", apellido=" + apellido + ", nivel=" + nivel + ", clase=" + clase
				+ ", vida=" + vida + ", vida_total=" + vida_total + ", est=" + est + "]";
	}
}