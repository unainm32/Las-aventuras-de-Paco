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
	private static Estadisticas bonofuerza;
	private static Estadisticas bonodestreza;
	private static Estadisticas bonoconstitucion;
	private static Estadisticas bonosabiduria;
	private static Estadisticas bonointeligencia;
	private static Estadisticas bonocarisma;
	


	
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
			Double peso) {
		super();
		this.nombre = nombre;
		this.tipo = tipo;
		this.bonustohit = bonustohit;
		this.daño = daño;
		this.cura = cura;
		this.defensa = defensa;
		this.peso = peso;
	}




	public static void items() {
	ArrayList<Item> comun = new ArrayList<Item>();
	
	Item Espada = new Item("Espada comun", TipoItem.ARMA, 0, 2, 0, 0, 0.9, bonofuerza, bonodestreza, 0, 0, 0, 0);
	Item Daga = new Item("Daga comun", TipoItem.ARMA, 0, 2, 0, 0, 0.2, bonofuerza, bonodestreza, 0, 0, 0, 0);
	Item Catana = new Item("Catana comun", TipoItem.ARMA, 0, 3, 0, 0, 0.5, bonofuerza, bonodestreza, 0, 0, 0, 0);
	Item Arco = new Item("Arco comun", TipoItem.ARMA, 0, 2, 0, 0, 0.3, bonofuerza, bonodestreza, 0, 0, 0, 0);
	Item Cura = new Item("Pocion de curacion (5p)", TipoItem.POCION, 0, 0, 5, 0, 0.1, bonofuerza, bonodestreza, 0, 0, 0, 0);
	Item ArmaduraCuero = new Item("Armadura de cuero", TipoItem.ARMADURA, 0, 0, 0, 5, 0.3, bonofuerza, bonodestreza, 0, 0, 0, 0);
	Item LibroFuerza = new Item("Libro de boost de fuerza", TipoItem.ARMADURA, 0, 0 , 0, 5, 0.3, 0, 0, 0, 0, 0, 0);
	
	comun.add(Espada);
    comun.add(Daga);
    comun.add(Catana);
    comun.add(Arco);
    comun.add(Cura);
    comun.add(ArmaduraCuero);
	
    
    ArrayList<Item> raro = new ArrayList<Item>();
	
	Item Espada2 = new Item("Espada rara", TipoItem.ARMA, 0, 5, 0, 0, 0.9);
	Item Daga2 = new Item("Daga rara", TipoItem.ARMA, 0, 5, 0, 0, 0.2);
	Item Catana2 = new Item("Catana rara", TipoItem.ARMA, 0, 6, 0, 0, 0.5);
	Item Arco2 = new Item("Arco raro", TipoItem.ARMA, 0, 5, 0, 0, 0.3);
	Item Cura2 = new Item("Pocion de curacion (15p)", TipoItem.POCION, 0, 0, 15, 0, 0.2);
	Item ArmaduraHierro = new Item("Armadura de hierro", TipoItem.ARMADURA, 0, 0, 0, 10, 0.6);
	
	comun.add(Espada2);
    comun.add(Daga2);
    comun.add(Catana2);
    comun.add(Arco2);
    comun.add(Cura2);
    comun.add(ArmaduraHierro);
    
    ArrayList<Item> epico = new ArrayList<Item>();
	
   	Item Espada3 = new Item("Espada rara", TipoItem.ARMA, 0, 8, 0, 0, 0.9);
   	Item Daga3 = new Item("Daga rara", TipoItem.ARMA, 0, 8, 0, 0, 0.2);
   	Item Catana3 = new Item("Catana rara", TipoItem.ARMA, 0, 9, 0, 0, 0.5);
   	Item Arco3 = new Item("Arco raro", TipoItem.ARMA, 0, 8, 0, 0, 0.3);
   	Item Cura3 = new Item("Pocion de curacion (15p)", TipoItem.POCION, 0, 0, 30, 0, 0.2);
   	Item ArmaduraOro = new Item("Armadura de oro", TipoItem.ARMADURA, 0, 0, 0, 15, 0.6);
   	
   	comun.add(Espada3);
   	comun.add(Daga3);
   	comun.add(Catana3);
   	comun.add(Arco3);
   	comun.add(Cura3);
   	comun.add(ArmaduraOro);
       
     ArrayList<Item> legendario = new ArrayList<Item>();
   	
     Item Espada4 = new Item("Espada rara", TipoItem.ARMA, 0, 12, 0, 0, 0.9);
     Item Daga4 = new Item("Daga rara", TipoItem.ARMA, 0, 12, 0, 0, 0.2);
     Item Catana4 = new Item("Catana rara", TipoItem.ARMA, 0, 16, 0, 0, 0.5);
     Item Arco4 = new Item("Arco raro", TipoItem.ARMA, 0, 12, 0, 0, 0.3);
     Item Cura4 = new Item("Pocion de curacion (15p)", TipoItem.POCION, 0, 0, 50, 0, 0.2);
     Item ArmaduraDragon = new Item("Armadura de oro", TipoItem.ARMADURA, 0, 0, 0, 30, 0.6);
      	
     comun.add(Espada4);
     comun.add(Daga4);
     comun.add(Catana4);
     comun.add(Arco4);
     comun.add(Cura4);
     comun.add(ArmaduraDragon);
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




	public Estadisticas getBonofuerza() {
		return bonofuerza;
	}




	public void setBonofuerza(Estadisticas bonofuerza) {
		this.bonofuerza = bonofuerza;
	}




	public Estadisticas getBonodestreza() {
		return bonodestreza;
	}




	public void setBonodestreza(Estadisticas bonodestreza) {
		this.bonodestreza = bonodestreza;
	}


<<<<<<< HEAD


	public Estadisticas getBonoconstitucion() {
		return bonoconstitucion;
	}




	public void setBonoconstitucion(Estadisticas bonoconstitucion) {
		this.bonoconstitucion = bonoconstitucion;
	}




	public Estadisticas getBonosabiduria() {
		return bonosabiduria;
	}




	public void setBonosabiduria(Estadisticas bonosabiduria) {
		this.bonosabiduria = bonosabiduria;
	}




	public Estadisticas getBonointeligencia() {
		return bonointeligencia;
	}




	public void setBonointeligencia(Estadisticas bonointeligencia) {
		this.bonointeligencia = bonointeligencia;
	}




	public Estadisticas getBonocarisma() {
		return bonocarisma;
	}




	public void setBonocarisma(Estadisticas bonocarisma) {
		this.bonocarisma = bonocarisma;
	}

	
=======
>>>>>>> e12b2578eb947a9e0e0e96c59714f9b0f3ca9dcb
}

