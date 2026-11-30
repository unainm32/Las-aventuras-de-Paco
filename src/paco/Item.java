package paco;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Item implements Serializable {

	private static final long serialVersionUID = 1L;

	private String nombre;
	private TipoItem tipo;
	private Rareza rareza;
	private Integer bonustohit;
	private Integer daño;
	private Integer cura;
	private TipoArmadura tipoarm;
	private Integer defensa;
	private Double peso;
	private Integer bonofuerza;
	private Integer bonodestreza;

	public Item(String nombre, TipoItem tipo, Rareza rareza, Integer bonustohit, Integer daño, Integer cura,
			TipoArmadura tipoarm, Integer defensa, Double peso, Integer bonofuerza, Integer bonodestreza) {
		super();
		this.nombre = nombre;
		this.tipo = tipo;
		this.rareza = rareza;
		this.bonustohit = bonustohit;
		this.daño = daño;
		this.cura = cura;
		this.tipoarm = tipoarm;
		this.defensa = defensa;
		this.peso = peso;
		this.bonofuerza = bonofuerza;
		this.bonodestreza = bonodestreza;
	}

	public static Item crearArma(String nombre) {
		if (nombre == null) {
			return null;
		}
		switch (nombre.toLowerCase()) {
			// --- COMUN ---
			case "espada comun":
				return new Item("Espada comun", TipoItem.ARMA, Rareza.COMUN, 0, 2, 0, null, 0, 0.9, 0, 0);
			case "daga comun":
				return new Item("Daga comun", TipoItem.ARMA, Rareza.COMUN, 0, 2, 0, null, 0, 0.2, 0, 0);
			case "catana comun":
				return new Item("Catana comun", TipoItem.ARMA, Rareza.COMUN, 0, 3, 0, null, 0, 0.5, 0, 0);
			case "arco comun":
				return new Item("Arco comun", TipoItem.ARMA, Rareza.COMUN, 0, 2, 0, null, 0, 0.3, 0, 0);
			case "garrote de madera":
				return new Item("Garrote de madera", TipoItem.ARMA, Rareza.COMUN, 0, 4, 0, null, 0, 1.4, 0, 0);
			case "baston de aprendiz":
				return new Item("Baston de aprendiz", TipoItem.ARMA, Rareza.COMUN, 0, 2, 0, null, 0, 0.4, 0, 0);

			// --- RARO ---
			case "espada rara":
				return new Item("Espada rara", TipoItem.ARMA, Rareza.RARO, 0, 5, 0, null, 0, 0.9, 0, 0);
			case "daga rara":
				return new Item("Daga rara", TipoItem.ARMA, Rareza.RARO, 0, 5, 0, null, 0, 0.2, 0, 0);
			case "catana rara":
				return new Item("Catana rara", TipoItem.ARMA, Rareza.RARO, 0, 6, 0, null, 0, 0.5, 0, 0);
			case "arco raro":
				return new Item("Arco raro", TipoItem.ARMA, Rareza.RARO, 0, 5, 0, null, 0, 0.3, 0, 0);
			case "hacha de batalla":
				return new Item("Hacha de batalla", TipoItem.ARMA, Rareza.RARO, 0, 7, 0, null, 0, 1.5, 0, 0);
			case "ballesta pesada":
				return new Item("Ballesta pesada", TipoItem.ARMA, Rareza.RARO, 0, 7, 0, null, 0, 1.1, 0, 0);
			case "lanza de acero":
				return new Item("Lanza de acero", TipoItem.ARMA, Rareza.RARO, 0, 6, 0, null, 0, 0.8, 0, 0);

			// --- EPICO ---
			case "espada epica":
				return new Item("Espada epica", TipoItem.ARMA, Rareza.EPICO, 0, 8, 0, null, 0, 0.9, 0, 0);
			case "daga epica":
				return new Item("Daga epica", TipoItem.ARMA, Rareza.EPICO, 0, 8, 0, null, 0, 0.2, 0, 0);
			case "catana epica":
				return new Item("Catana epica", TipoItem.ARMA, Rareza.EPICO, 0, 9, 0, null, 0, 0.5, 0, 0);
			case "arco epico":
				return new Item("Arco epico", TipoItem.ARMA, Rareza.EPICO, 0, 8, 0, null, 0, 0.3, 0, 0);
			case "mandoble de obsidiana":
				return new Item("Mandoble de obsidiana", TipoItem.ARMA, Rareza.EPICO, 0, 12, 0, null, 0, 1.8, 0, 0);
			case "guadaña sombria":
				return new Item("Guadaña sombria", TipoItem.ARMA, Rareza.EPICO, 0, 11, 0, null, 0, 0.7, 0, 0);
			case "baston arcano":
				return new Item("Baston arcano", TipoItem.ARMA, Rareza.EPICO, 0, 10, 0, null, 0, 0.4, 0, 0);

			// --- LEGENDARIO ---
			case "espada legendaria":
				return new Item("Espada legendaria", TipoItem.ARMA, Rareza.LEGENDARIO, 0, 14, 0, null, 0, 0.9, 0, 0);
			case "daga legendaria":
				return new Item("Daga legendaria", TipoItem.ARMA, Rareza.LEGENDARIO, 0, 14, 0, null, 0, 0.2, 0, 0);
			case "catana legendaria":
				return new Item("Catana legendaria", TipoItem.ARMA, Rareza.LEGENDARIO, 0, 16, 0, null, 0, 0.5, 0, 0);
			case "arco legendario":
				return new Item("Arco legendario", TipoItem.ARMA, Rareza.LEGENDARIO, 0, 14, 0, null, 0, 0.3, 0, 0);
			case "excalibur":
				return new Item("Excalibur", TipoItem.ARMA, Rareza.LEGENDARIO, 0, 22, 0, null, 2, 1.0, 0, 0);
			case "martillo de thor":
				return new Item("Martillo de Thor", TipoItem.ARMA, Rareza.LEGENDARIO, 0, 25, 0, null, 0, 2.0, 0, 0);

			// --- LEGENDARIO MEME ---
			case "un paraguas normal y corriente":
				return new Item("Un paraguas normal y corriente", TipoItem.ARMA, Rareza.LEGENDARIO, 0, 40, 0, null, 0, 0.3, 0, 0);
			case "sarten de hierro de la abuela":
				return new Item("Sarten de hierro de la abuela", TipoItem.ARMA, Rareza.LEGENDARIO, 0, 35, 0, null, 5, 0.8, 0, 0);
			case "palo con forma de espada":
				return new Item("Palo con forma de espada", TipoItem.ARMA, Rareza.LEGENDARIO, 0, 50, 0, null, 0, 0.1, 0, 0);

			default:
				return null;
		}
	}

	public static Item crearArmadura(String nombre) {
		if (nombre == null) {
			return null;
		}
		switch (nombre.toLowerCase()) {
			// --- COMUN ---
			case "armadura de cuero":
				return new Item("Armadura de cuero", TipoItem.ARMADURA, Rareza.COMUN, 0, 0, 0, TipoArmadura.ARMMEDIANA, 12, 0.3, 0, 0);
			case "tunica de tela":
				return new Item("Tunica de tela", TipoItem.ARMADURA, Rareza.COMUN, 0, 0, 0, TipoArmadura.ARMLIGERA, 11, 0.1, 0, 0);
			case "escudo de madera":
				return new Item("Escudo de madera", TipoItem.ARMADURA, Rareza.COMUN, 0, 0, 0, TipoArmadura.ESCUDO, 2, 0.4, 0, 0);

			// --- RARO ---
			case "armadura de hierro":
				return new Item("Armadura de hierro", TipoItem.ARMADURA, Rareza.RARO, 0, 0, 0, TipoArmadura.ARMPESADA, 16, 0.6, 0, 0);
			case "cota de malla":
				return new Item("Cota de malla", TipoItem.ARMADURA, Rareza.RARO, 0, 0, 0, TipoArmadura.ARMLIGERA, 13, 0.4, 0, 0);
			case "escudo reforzado":
				return new Item("Escudo reforzado", TipoItem.ARMADURA, Rareza.RARO, 0, 0, 0, TipoArmadura.ESCUDO, 3, 0.5, 0, 0);

			// --- EPICO ---
			case "armadura de bañada en oro":
				return new Item("Armadura de bañada en oro", TipoItem.ARMADURA, Rareza.EPICO, 0, 0, 0, TipoArmadura.ARMMEDIANA, 15, 0.6, 0, 0);
			case "armadura de placas":
				return new Item("Armadura de placas", TipoItem.ARMADURA, Rareza.EPICO, 0, 0, 0, TipoArmadura.ARMPESADA, 18, 1.2, 0, 0);
			case "tunica del archimago":
				return new Item("Tunica del archimago", TipoItem.ARMADURA, Rareza.EPICO, 0, 0, 0, TipoArmadura.ARMLIGERA, 15, 0.2, 0, 0);
			case "escudo torre":
				return new Item("Escudo torre", TipoItem.ARMADURA, Rareza.EPICO, 0, 0, 0, TipoArmadura.ESCUDO, 4, 0.9, 0, 0);

			// --- LEGENDARIO ---
			case "armadura de escamas de dragon":
				return new Item("Armadura de escamas de dragon", TipoItem.ARMADURA, Rareza.LEGENDARIO, 0, 0, 0, TipoArmadura.ARMPESADA, 19, 0.6, 0, 0);
			case "armadura celestial":
				return new Item("Armadura celestial", TipoItem.ARMADURA, Rareza.LEGENDARIO, 0, 0, 0, TipoArmadura.ARMMEDIANA, 18, 0.4, 0, 0);
			case "egida de los dioses":
				return new Item("Egida de los dioses", TipoItem.ARMADURA, Rareza.LEGENDARIO, 0, 0, 0, TipoArmadura.ESCUDO, 5, 0.5, 0, 0);

			default:
				return null;
		}
	}

	public static Item crearPocion(String nombre) {
		if (nombre == null) {
			return null;
		}
		switch (nombre.toLowerCase()) {
			// --- COMUN ---
			case "pocion de curacion (5p)":
				return new Item("Pocion de curacion (5p)", TipoItem.POCION, Rareza.COMUN, 0, 0, 5, null, 0, 0.1, 0, 0);
			case "vendas limpias":
				return new Item("Vendas limpias", TipoItem.POCION, Rareza.COMUN, 0, 0, 3, null, 0, 0.05, 0, 0);
			case "frasco de acido debil":
				return new Item("Frasco de acido debil", TipoItem.POCION, Rareza.COMUN, 0, 4, 0, null, 0, 0.2, 0, 0);

			// --- RARO ---
			case "pocion de curacion (15p)":
				return new Item("Pocion de curacion (15p)", TipoItem.POCION, Rareza.RARO, 0, 0, 15, null, 0, 0.2, 0, 0);
			case "fuego alquimico":
				return new Item("Fuego alquimico", TipoItem.POCION, Rareza.RARO, 0, 10, 0, null, 0, 0.3, 0, 0);
			case "elixir mixto (vida y defensa)":
				return new Item("Elixir mixto (Vida y Defensa)", TipoItem.POCION, Rareza.RARO, 0, 0, 8, null, 2, 0.2, 0, 0);

			// --- EPICO ---
			case "pocion de curacion (30p)":
				return new Item("Pocion de curacion (30p)", TipoItem.POCION, Rareza.EPICO, 0, 0, 30, null, 0, 0.2, 0, 0);
			case "bomba de humo toxico":
				return new Item("Bomba de humo toxico", TipoItem.POCION, Rareza.EPICO, 0, 18, 0, null, 0, 0.3, 0, 0);
			case "pocion de piel de piedra":
				return new Item("Pocion de piel de piedra", TipoItem.POCION, Rareza.EPICO, 0, 0, 0, null, 8, 0.2, 0, 0);

			// --- LEGENDARIO ---
			case "pocion de curacion suprema (50p)":
				return new Item("Pocion de curacion suprema (50p)", TipoItem.POCION, Rareza.LEGENDARIO, 0, 0, 50, null, 0, 0.2, 0, 0);
			case "lagrimas de fenix":
				return new Item("Lagrimas de fenix", TipoItem.POCION, Rareza.LEGENDARIO, 0, 0, 100, null, 0, 0.1, 0, 0);
			case "ambrosia de los dioses":
				return new Item("Ambrosia de los dioses", TipoItem.POCION, Rareza.LEGENDARIO, 0, 10, 40, null, 10, 0.2, 0, 0);

			default:
				return null;
		}
	}

	public static Item crearLibro(String nombre) {
		if (nombre == null) {
			return null;
		}
		switch (nombre.toLowerCase()) {
			case "libro de boost de fuerza":
				return new Item("Libro de boost de fuerza", TipoItem.LIBRO, Rareza.RARO, 0, 0, 0, null, 0, 0.3, 0, 0);
			case "libro de boost de destreza":
				return new Item("Libro de boost de destreza", TipoItem.LIBRO, Rareza.RARO, 0, 0, 0, null, 0, 0.3, 0, 0);
			case "libro de boost de constitucion":
				return new Item("Libro de boost de constitucion", TipoItem.LIBRO, Rareza.RARO, 0, 0, 0, null, 0, 0.3, 0, 0);
			case "libro de boost de sabiduria":
				return new Item("Libro de boost de sabiduria", TipoItem.LIBRO, Rareza.RARO, 0, 0, 0, null, 0, 0.3, 0, 0);
			case "libro de boost de inteligencia":
				return new Item("Libro de boost de inteligencia", TipoItem.LIBRO, Rareza.RARO, 0, 0, 0, null, 0, 0.3, 0, 0);
			case "libro de boost de carisma":
				return new Item("Libro de boost de carisma", TipoItem.LIBRO, Rareza.RARO, 0, 0, 0, null, 0, 0.3, 0, 0);
			case "tomo de combate (fuerza y constitucion)":
				return new Item("Tomo de combate (Fuerza y Constitucion)", TipoItem.LIBRO, Rareza.RARO, 0, 0, 0, null, 0, 0.5, 0, 0);
			default:
				return null;
		}
	}

	public static Item crearItemPorNombre(String nombre) {
		if (nombre == null) {
			return null;
		}
		Item item = crearArma(nombre);
		if (item != null) return item;

		item = crearArmadura(nombre);
		if (item != null) return item;

		item = crearPocion(nombre);
		if (item != null) return item;

		return crearLibro(nombre);
	}

	public static List<Item> obtenerCatalogoPorRareza(Rareza rareza) {
		List<String> nombres = new ArrayList<>();
		if (rareza == Rareza.COMUN) {
			nombres.add("Espada comun");
			nombres.add("Daga comun");
			nombres.add("Catana comun");
			nombres.add("Arco comun");
			nombres.add("Garrote de madera");
			nombres.add("Baston de aprendiz");
			nombres.add("Armadura de cuero");
			nombres.add("Tunica de tela");
			nombres.add("Escudo de madera");
			nombres.add("Pocion de curacion (5p)");
			nombres.add("Vendas limpias");
			nombres.add("Frasco de acido debil");
		} else if (rareza == Rareza.RARO) {
			nombres.add("Espada rara");
			nombres.add("Daga rara");
			nombres.add("Catana rara");
			nombres.add("Arco raro");
			nombres.add("Hacha de batalla");
			nombres.add("Ballesta pesada");
			nombres.add("Lanza de acero");
			nombres.add("Armadura de hierro");
			nombres.add("Cota de malla");
			nombres.add("Escudo reforzado");
			nombres.add("Pocion de curacion (15p)");
			nombres.add("Fuego alquimico");
			nombres.add("Elixir mixto (Vida y Defensa)");
			nombres.add("Libro de boost de fuerza");
			nombres.add("Libro de boost de destreza");
			nombres.add("Libro de boost de constitucion");
			nombres.add("Libro de boost de sabiduria");
			nombres.add("Libro de boost de inteligencia");
			nombres.add("Libro de boost de carisma");
			nombres.add("Tomo de combate (Fuerza y Constitucion)");
		} else if (rareza == Rareza.EPICO) {
			nombres.add("Espada epica");
			nombres.add("Daga epica");
			nombres.add("Catana epica");
			nombres.add("Arco epico");
			nombres.add("Mandoble de obsidiana");
			nombres.add("Guadaña sombria");
			nombres.add("Baston arcano");
			nombres.add("Armadura de bañada en oro");
			nombres.add("Armadura de placas");
			nombres.add("Tunica del archimago");
			nombres.add("Escudo torre");
			nombres.add("Pocion de curacion (30p)");
			nombres.add("Bomba de humo toxico");
			nombres.add("Pocion de piel de piedra");
		} else if (rareza == Rareza.LEGENDARIO) {
			nombres.add("Espada legendaria");
			nombres.add("Daga legendaria");
			nombres.add("Catana legendaria");
			nombres.add("Arco legendario");
			nombres.add("Excalibur");
			nombres.add("Martillo de Thor");
			nombres.add("Un paraguas normal y corriente");
			nombres.add("Sarten de hierro de la abuela");
			nombres.add("Palo con forma de espada");
			nombres.add("Armadura de escamas de dragon");
			nombres.add("Armadura celestial");
			nombres.add("Egida de los dioses");
			nombres.add("Pocion de curacion suprema (50p)");
			nombres.add("Lagrimas de fenix");
			nombres.add("Ambrosia de los dioses");
		}

		List<Item> resultado = new ArrayList<>();
		for (String n : nombres) {
			Item creado = crearItemPorNombre(n);
			if (creado != null) {
				resultado.add(creado);
			}
		}
		return resultado;
	}

	public static Item obtenerItemAleatorio(Rareza rareza) {
		List<Item> catalogo = obtenerCatalogoPorRareza(rareza);
		if (catalogo.isEmpty()) {
			return null;
		}
		Random rand = new Random();
		Item elegido = catalogo.get(rand.nextInt(catalogo.size()));
		return crearItemPorNombre(elegido.getNombre());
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

	public Rareza getRareza() {
		return rareza;
	}

	public void setRareza(Rareza rareza) {
		this.rareza = rareza;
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

	public TipoArmadura getTipoarm() {
		return tipoarm;
	}

	public void setTipoarm(TipoArmadura tipoarm) {
		this.tipoarm = tipoarm;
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
	
	public String getNombreColoreado() {
		return Colores.item(this);
	}
}