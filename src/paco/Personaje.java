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
		this.inventario = new Inventario();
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

		return armor;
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

	public Estadisticas getEst() {
		return est;
	}

	public void setEst(Estadisticas est) {
		this.est = est;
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
		System.out.println("Armadura: " + armor);

		System.out.println(" ");
		System.out.println("Nombre: " + nombre);
		System.out.println("Apellido: " + apellido);
		System.out.println("Nivel: " + nivel);
		System.out.println("Clase: " + clase);
		System.out.println("Tipo de armadura: " + tipoarmadura);
		System.out.println(" ");

		System.out.println("");

		System.out.println("════════════════════════════════════════");
		System.out.println("         --- Estadisticas ---           ");
		System.out.println("════════════════════════════════════════");
		System.out.println(" ");

		System.out.println("Fuerza: " + est.getFuerza() + " ||bonus: " + est.getBonofuerza());
		System.out.println("Destreza: " + est.getDestreza() + " ||bonus: " + est.getBonodestreza());
		System.out.println("Constitucion: " + est.getConstitucion() + " ||bonus: " + est.getBonoconstitucion());
		System.out.println("Sabiduria: " + est.getSabiduria() + " ||bonus: " + est.getBonosabiduria());
		System.out.println("Inteligencia: " + est.getInteligencia() + " ||bonus: " + est.getBonointeligencia());
		System.out.println("Carisma: " + est.getCarisma() + " ||bonus: " + est.getBonocarisma());
		System.out.println("════════════════════════════════════════");
	}

	@Override
	public String toString() {
		return "Personaje [nombre=" + nombre + ", apellido=" + apellido + ", nivel=" + nivel + ", clase=" + clase
				+ ", vida=" + vida + ", vida_total=" + vida_total + ", est=" + est + "]";
	}

	public Inventario getInventario() {
		return inventario;
	}

	public void setInventario(Inventario inventario) {
		this.inventario = inventario;
	}
}