package paco;

public class Personaje {

	private String nombre;
	private String apellido;
	private Integer nivel;
	private String clase;
	private Integer vida;
	private Integer vida_total;
	
	private Estadisticas est;
	
	

	public Personaje(String nombre, String apellido, Integer nivel, String clase, Estadisticas est, Integer vida_total, Integer vida) {
		super();
		this.nombre = nombre;
		this.apellido = apellido;
		this.nivel = nivel;
		this.clase = clase;
		this.est = est;
		this.vida_total = calculadordevida();
		this.vida = this.vida_total;
	}

	
	public int calculadordevida() {
		
		vida_total = 10 + est.getBonoconstitucion();
		
		return vida_total;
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


	public String getClase() {
		return clase;
	}


	public void setClase(String clase) {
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
		System.out.println("=== Ficha de Personaje ===");
		System.out.println("  ");
		
		System.out.println("={     "+vida + "/"+ vida_total+"     }=");
		
		System.out.println(" ");
		System.out.println("Nombre: "+ nombre);
		System.out.println("Apellido: "+ apellido);
		System.out.println("Nivel: "+ nivel);
		System.out.println("Clase: "+ clase);
		System.out.println(" ");
		
		System.out.println("--- Estadisticas ---");
		System.out.println(" ");
		
		System.out.println("Fuerza: "+est.getFuerza()+" ||bonus: "+est.getBonofuerza());
		System.out.println("Destreza: "+est.getDestreza()+" ||bonus: "+est.getBonodestreza());
		System.out.println("Constitucion: "+est.getConstitucion()+" ||bonus: "+est.getBonoconstitucion());
		System.out.println("Sabiduria: "+est.getSabiduria()+" ||bonus: "+est.getBonosabiduria());
		System.out.println("Inteligencia: "+est.getInteligencia()+" ||bonus: "+est.getBonointeligencia());
		System.out.println("Carisma: "+est.getCarisma()+" ||bonus: "+est.getBonocarisma());
		
	}
	
	
	@Override
	public String toString() {
		return "Personaje [nombre=" + nombre + ", apellido=" + apellido + ", nivel=" + nivel + ", clase=" + clase
				+ ", vida=" + vida + ", vida_total=" + vida_total + ", est=" + est + "]";
	}
	
}
