package paco;

import java.util.ArrayList;

public class Item {

		// Pociones (Curarse, bonificacione de stast, invisibilidad?...)
		// Armas (Arma de corto alcance (espada, dagas...)  y largo alcance (arco))
		// Libro (libro generico o distintos tipos de libros que tiene su propio poder? igual me he fumado 4 porros con eso)
		// Armadura (cuero, bronce, hierro...)
		// Objetos (Llaves, objetos de misiones?...)
		// Hojas (otra fumada de porro, poner hojas con lore? igual en un futuro puede estar bien)
		// Gemas (Gema de poderes?)
		// Economia (Dinero, con sistema de mercado (Otra fumada?))
		// Mochila (info en "Inventario")
	
	private String nombre;
	private TipoItem tipo;
	private Integer bonustohit;
	private Integer daño;
	private Integer cura;
	private Integer defensa;
	private Double peso;
	private static Integer bonofuerza;
	private static Integer bonodestreza;
	


	
	// Pociones (Curarse, bonificacione de stast, invisibilidad?...)
	// Armas (Arma de corto alcance (espada, dagas...)  y largo alcance (arco))
	// Libro (libro generico o distintos tipos de libros que tiene su propio poder? igual me he fumado 4 porros con eso)
	// Armadura (cuero, bronce, hierro...)
	// Objetos (Llaves, objetos de misiones?...)
	// Hojas (otra fumada de porro, poner hojas con lore? igual en un futuro puede estar bien)
	// Gemas (Gema de poderes?)
	// Economia (Dinero, con sistema de mercado (Otra fumada?))
	// Mochila (info en "Inventario")

	

	public Item(String nombre, TipoItem tipo, Integer bonustohit, Integer daño, Integer cura, Integer defensa,
			Double peso, Integer bonofuerza, Integer bonodestreza) {
		super();
		this.nombre = nombre;
		this.tipo = tipo;
		this.bonustohit = bonustohit;
		this.daño = daño;
		this.cura = cura;
		this.defensa = defensa;
		this.peso = peso;
		this.bonofuerza = bonofuerza;
		this.bonodestreza = bonodestreza;
	}
	




	public static void items() {
	    // ==================== COMUN ====================
	    ArrayList<Item> comun = new ArrayList<Item>();

	    // Armas comunes
	    comun.add(new Item("Espada comun", TipoItem.ARMA, 0, 2, 0, 0, 0.9, bonofuerza, bonodestreza));
	    comun.add(new Item("Daga comun", TipoItem.ARMA, 0, 2, 0, 0, 0.2, bonofuerza, bonodestreza));
	    comun.add(new Item("Catana comun", TipoItem.ARMA, 0, 3, 0, 0, 0.5, bonofuerza, bonodestreza));
	    comun.add(new Item("Arco comun", TipoItem.ARMA, 0, 2, 0, 0, 0.3, bonofuerza, bonodestreza));
	    comun.add(new Item("Garrote de madera", TipoItem.ARMA, 0, 4, 0, 0, 1.4, bonofuerza, bonodestreza)); // Mas daño, mucho peso
	    comun.add(new Item("Baston de aprendiz", TipoItem.ARMA, 0, 2, 0, 0, 0.4, bonofuerza, bonodestreza));

	    // Armaduras comunes
	    comun.add(new Item("Armadura de cuero", TipoItem.ARMADURA, 0, 0, 0, 5, 0.3, 0, 0));
	    comun.add(new Item("Tunica de tela", TipoItem.ARMADURA, 0, 0, 0, 2, 0.1, 0, 0));
	    comun.add(new Item("Escudo de madera", TipoItem.ARMADURA, 0, 0, 0, 3, 0.4, 0, 0));

	    // Pociones comunes
	    comun.add(new Item("Pocion de curacion (5p)", TipoItem.POCION, 0, 0, 5, 0, 0.1, 0, 0));
	    comun.add(new Item("Vendas limpias", TipoItem.POCION, 0, 0, 3, 0, 0.05, 0, 0));
	    comun.add(new Item("Frasco de acido debil", TipoItem.POCION, 0, 4, 0, 0, 0.2, 0, 0)); // Pocion ofensiva

	    // Libros comunes (Boost +1)
	    comun.add(new Item("Libro de boost de fuerza", TipoItem.LIBRO, 0, 0, 0, 0, 0.3, 0, 0));
	    comun.add(new Item("Libro de boost de destreza", TipoItem.LIBRO, 0, 0, 0, 0, 0.3, 0, 0));
	    comun.add(new Item("Libro de boost de constitucion", TipoItem.LIBRO, 0, 0, 0, 0, 0.3, 0, 0));
	    comun.add(new Item("Libro de boost de sabiduria", TipoItem.LIBRO, 0, 0, 0, 0, 0.3, 0, 0));
	    comun.add(new Item("Libro de boost de inteligencia", TipoItem.LIBRO, 0, 0, 0, 0, 0.3, 0, 0));
	    comun.add(new Item("Libro de boost de carisma", TipoItem.LIBRO, 0, 0, 0, 0, 0.3, 0, 0));


	    // ==================== RARO ====================
	    ArrayList<Item> raro = new ArrayList<Item>();

	    // Armas raras
	    raro.add(new Item("Espada rara", TipoItem.ARMA, 0, 5, 0, 0, 0.9, bonofuerza, bonodestreza));
	    raro.add(new Item("Daga rara", TipoItem.ARMA, 0, 5, 0, 0, 0.2, bonofuerza, bonodestreza));
	    raro.add(new Item("Catana rara", TipoItem.ARMA, 0, 6, 0, 0, 0.5, bonofuerza, bonodestreza));
	    raro.add(new Item("Arco raro", TipoItem.ARMA, 0, 5, 0, 0, 0.3, bonofuerza, bonodestreza));
	    raro.add(new Item("Hacha de batalla", TipoItem.ARMA, 0, 7, 0, 0, 1.5, bonofuerza, bonodestreza));
	    raro.add(new Item("Ballesta pesada", TipoItem.ARMA, 0, 7, 0, 0, 1.1, bonofuerza, bonodestreza));
	    raro.add(new Item("Lanza de acero", TipoItem.ARMA, 0, 6, 0, 0, 0.8, bonofuerza, bonodestreza));

	    // Armaduras raras
	    raro.add(new Item("Armadura de hierro", TipoItem.ARMADURA, 0, 0, 0, 10, 0.6, 0, 0));
	    raro.add(new Item("Cota de malla", TipoItem.ARMADURA, 0, 0, 0, 8, 0.4, 0, 0));
	    raro.add(new Item("Escudo reforzado", TipoItem.ARMADURA, 0, 0, 0, 6, 0.5, 0, 0));

	    // Pociones raras
	    raro.add(new Item("Pocion de curacion (15p)", TipoItem.POCION, 0, 0, 15, 0, 0.2, 0, 0));
	    raro.add(new Item("Fuego alquimico", TipoItem.POCION, 0, 10, 0, 0, 0.3, 0, 0));
	    raro.add(new Item("Elixir mixto (Vida y Defensa)", TipoItem.POCION, 0, 0, 8, 3, 0.2, 0, 0));

	    // Libros raros
	    raro.add(new Item("Libro de boost de fuerza", TipoItem.LIBRO, 0, 0, 0, 0, 0.3, 0, 0));
	    raro.add(new Item("Libro de boost de destreza", TipoItem.LIBRO, 0, 0, 0, 0, 0.3, 0, 0));
	    raro.add(new Item("Libro de boost de constitucion", TipoItem.LIBRO, 0, 0, 0, 0, 0.3, 0, 0));
	    raro.add(new Item("Libro de boost de sabiduria", TipoItem.LIBRO, 0, 0, 0, 0, 0.3, 0, 0));
	    raro.add(new Item("Libro de boost de inteligencia", TipoItem.LIBRO, 0, 0, 0, 0, 0.3, 0, 0));
	    raro.add(new Item("Libro de boost de carisma", TipoItem.LIBRO, 0, 0, 0, 0, 0.3, 0, 0));
	    raro.add(new Item("Tomo de combate (Fuerza y Constitucion)", TipoItem.LIBRO, 0, 0, 0, 0, 0.5, 0, 0));


	    // ==================== EPICO ====================
	    ArrayList<Item> epico = new ArrayList<Item>();

	    // Armas epicas
	    epico.add(new Item("Espada epica", TipoItem.ARMA, 0, 8, 0, 0, 0.9, bonofuerza, bonodestreza));
	    epico.add(new Item("Daga epica", TipoItem.ARMA, 0, 8, 0, 0, 0.2, bonofuerza, bonodestreza));
	    epico.add(new Item("Catana epica", TipoItem.ARMA, 0, 9, 0, 0, 0.5, bonofuerza, bonodestreza));
	    epico.add(new Item("Arco epico", TipoItem.ARMA, 0, 8, 0, 0, 0.3, bonofuerza, bonodestreza));
	    epico.add(new Item("Mandoble de obsidiana", TipoItem.ARMA, 0, 12, 0, 0, 1.8, bonofuerza, bonodestreza));
	    epico.add(new Item("Guadaña sombria", TipoItem.ARMA, 0, 11, 0, 0, 0.7, bonofuerza, bonodestreza));
	    epico.add(new Item("Baston arcano", TipoItem.ARMA, 0, 10, 0, 0, 0.4, bonofuerza, bonodestreza));

	    // Armaduras epicas
	    epico.add(new Item("Armadura de oro", TipoItem.ARMADURA, 0, 0, 0, 15, 0.6, 0, 0));
	    epico.add(new Item("Armadura de placas", TipoItem.ARMADURA, 0, 0, 0, 18, 1.2, 0, 0));
	    epico.add(new Item("Tunica del archimago", TipoItem.ARMADURA, 0, 0, 0, 12, 0.2, 0, 0));
	    epico.add(new Item("Escudo torre", TipoItem.ARMADURA, 0, 0, 0, 10, 0.9, 0, 0));

	    // Pociones epicas
	    epico.add(new Item("Pocion de curacion (30p)", TipoItem.POCION, 0, 0, 30, 0, 0.2, 0, 0));
	    epico.add(new Item("Bomba de humo toxico", TipoItem.POCION, 0, 18, 0, 0, 0.3, 0, 0));
	    epico.add(new Item("Pocion de piel de piedra", TipoItem.POCION, 0, 0, 0, 8, 0.2, 0, 0));

	    // Libros epicos
	    epico.add(new Item("Libro de boost de fuerza", TipoItem.LIBRO, 0, 0, 0, 0, 0.3, 0, 0));
	    epico.add(new Item("Libro de boost de destreza", TipoItem.LIBRO, 0, 0, 0, 0, 0.3, 0, 0));
	    epico.add(new Item("Libro de boost de constitucion", TipoItem.LIBRO, 0, 0, 0, 0, 0.3, 0, 0));
	    epico.add(new Item("Libro de boost de sabiduria", TipoItem.LIBRO, 0, 0, 0, 0, 0.3, 0, 0));
	    epico.add(new Item("Libro de boost de inteligencia", TipoItem.LIBRO, 0, 0, 0, 0, 0.3, 0, 0));
	    epico.add(new Item("Libro de boost de carisma", TipoItem.LIBRO, 0, 0, 0, 0, 0.3, 0, 0));
	    epico.add(new Item("Grimorio antiguo (Int y Sab)", TipoItem.LIBRO, 0, 0, 0, 0, 0.6, 0, 0));


	    // ==================== LEGENDARIO ====================
	    ArrayList<Item> legendario = new ArrayList<Item>();

	    // Armas legendarias
	    legendario.add(new Item("Espada legendaria", TipoItem.ARMA, 0, 14, 0, 0, 0.9, bonofuerza, bonodestreza));
	    legendario.add(new Item("Daga legendaria", TipoItem.ARMA, 0, 14, 0, 0, 0.2, bonofuerza, bonodestreza));
	    legendario.add(new Item("Catana legendaria", TipoItem.ARMA, 0, 16, 0, 0, 0.5, bonofuerza, bonodestreza));
	    legendario.add(new Item("Arco legendario", TipoItem.ARMA, 0, 14, 0, 0, 0.3, bonofuerza, bonodestreza));
	    legendario.add(new Item("Excalibur", TipoItem.ARMA, 0, 22, 0, 2, 1.0, bonofuerza, bonodestreza)); // Daño + algo de defensa
	    legendario.add(new Item("Martillo de Thor", TipoItem.ARMA, 0, 25, 0, 0, 2.0, bonofuerza, bonodestreza));
	    
	    // Armas legendarias "Meme" (siguiendo tu idea del paraguas)
	    legendario.add(new Item("Un paraguas normal y corriente", TipoItem.ARMA, 0, 40, 0, 0, 0.3, bonofuerza, bonodestreza));
	    legendario.add(new Item("Sarten de hierro de la abuela", TipoItem.ARMA, 0, 35, 0, 5, 0.8, bonofuerza, bonodestreza));
	    legendario.add(new Item("Palo con forma de espada", TipoItem.ARMA, 0, 50, 0, 0, 0.1, bonofuerza, bonodestreza));

	    // Armaduras legendarias
	    legendario.add(new Item("Armadura de escamas de dragon", TipoItem.ARMADURA, 0, 0, 0, 30, 0.6, 0, 0));
	    legendario.add(new Item("Armadura celestial", TipoItem.ARMADURA, 0, 0, 0, 35, 0.4, 0, 0));
	    legendario.add(new Item("Egida de los dioses", TipoItem.ARMADURA, 0, 0, 0, 20, 0.5, 0, 0));

	    // Pociones legendarias
	    legendario.add(new Item("Pocion de curacion suprema (50p)", TipoItem.POCION, 0, 0, 50, 0, 0.2, 0, 0));
	    legendario.add(new Item("Lagrimas de fenix", TipoItem.POCION, 0, 0, 100, 0, 0.1, 0, 0));
	    legendario.add(new Item("Ambrosia de los dioses", TipoItem.POCION, 0, 10, 40, 10, 0.2, 0, 0));

	    // Libros legendarios
	    legendario.add(new Item("Libro de boost de fuerza", TipoItem.LIBRO, 0, 0, 0, 0, 0.3, 0, 0));
	    legendario.add(new Item("Libro de boost de destreza", TipoItem.LIBRO, 0, 0, 0, 0, 0.3, 0, 0));
	    legendario.add(new Item("Libro de boost de constitucion", TipoItem.LIBRO, 0, 0, 0, 0, 0.3, 0, 0));
	    legendario.add(new Item("Libro de boost de sabiduria", TipoItem.LIBRO, 0, 0, 0, 0, 0.3, 0, 0));
	    legendario.add(new Item("Libro de boost de inteligencia", TipoItem.LIBRO, 0, 0, 0, 0, 0.3, 0, 0));
	    legendario.add(new Item("Libro de boost de carisma", TipoItem.LIBRO, 0, 0, 0, 0, 0.3, 0, 0));
	    legendario.add(new Item("Codex Omnisciente (Boost a todo)", TipoItem.LIBRO, 0, 0, 0, 0, 0.5, 0, 0));
	}





	public String getNombre() {
		return nombre;
	}





	public void setNombre(String nombre) {
		this.nombre = nombre;
	}





	public TipoItem getTipo() {
		return tipo;
	}





	public void setTipo(TipoItem tipo) {
		this.tipo = tipo;
	}





	public Integer getBonustohit() {
		return bonustohit;
	}





	public void setBonustohit(Integer bonustohit) {
		this.bonustohit = bonustohit;
	}





	public Integer getDaño() {
		return daño;
	}





	public void setDaño(Integer daño) {
		this.daño = daño;
	}





	public Integer getCura() {
		return cura;
	}





	public void setCura(Integer cura) {
		this.cura = cura;
	}





	public Integer getDefensa() {
		return defensa;
	}





	public void setDefensa(Integer defensa) {
		this.defensa = defensa;
	}





	public Double getPeso() {
		return peso;
	}





	public void setPeso(Double peso) {
		this.peso = peso;
	}





	public Integer getBonofuerza() {
		return bonofuerza;
	}





	public void setBonofuerza(Integer bonofuerza) {
		this.bonofuerza = bonofuerza;
	}





	public Integer getBonodestreza() {
		return bonodestreza;
	}





	public void setBonodestreza(Integer bonodestreza) {
		this.bonodestreza = bonodestreza;
	}


	
}

