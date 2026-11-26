package paco;

public class Estadisticas {
<<<<<<< HEAD
	
	// stas normales
=======

>>>>>>> fd77c5c2b973540525fb0874ba9144fac1b3334e
	private Integer fuerza;
	private Integer destreza;
	private Integer constitucion;
	private Integer sabiduria;
	private Integer inteligencia;
	private Integer carisma;

<<<<<<< HEAD
	// stas bufeados por items
=======
>>>>>>> fd77c5c2b973540525fb0874ba9144fac1b3334e
	private Integer bonofuerza;
	private Integer bonodestreza;
	private Integer bonoconstitucion;
	private Integer bonosabiduria;
	private Integer bonointeligencia;
	private Integer bonocarisma;

	public Estadisticas(Integer fuerza, Integer destreza, Integer constitucion, Integer sabiduria, Integer inteligencia,
			Integer carisma) {
		super();
		this.fuerza = fuerza;
		this.destreza = destreza;
		this.constitucion = constitucion;
		this.sabiduria = sabiduria;
		this.inteligencia = inteligencia;
		this.carisma = carisma;

		this.bonofuerza = calcularmodfuerz();
		this.bonoconstitucion = calcularmodconsti();
		this.bonodestreza = calcularmoddest();
		this.bonosabiduria = calcularmodinte();
		this.bonocarisma = calcularmodcari();
		this.bonointeligencia = calcularmodinte();
	}

	public int calcularmodconsti() {

		int consti = constitucion;

		int bonusconsti = Math.floorDiv(consti - 10, 2);

		return bonusconsti;
	}

	public int calcularmodfuerz() {

		int fuerz = fuerza;

		int bonusfuerz = Math.floorDiv(fuerz - 10, 2);

		return bonusfuerz;
	}
	
	public int calcularmoddest() {

		int dest = destreza;

		int bonusdest = Math.floorDiv(dest - 10, 2);

		return bonusdest;
	}
	
	public int calcularmodinte() {

		int inte = inteligencia;

		int bonusinte = Math.floorDiv(inte - 10, 2);

		return bonusinte;
	}
	
	public int calcularmodsabi() {

		int sabi = sabiduria;

		int bonussabi = Math.floorDiv(sabi - 10, 2);

		return bonussabi;
	}
	
	public int calcularmodcari() {

		int cari = carisma;

		int bonuscari = Math.floorDiv(cari - 10, 2);

		return bonuscari;
	}

	public Integer getFuerza() {
		return fuerza;
	}

	public void setFuerza(Integer fuerza) {
		this.fuerza = fuerza;
	}

	public Integer getDestreza() {
		return destreza;
	}

	public void setDestreza(Integer destreza) {
		this.destreza = destreza;
	}

	public Integer getConstitucion() {
		return constitucion;
	}

	public void setConstitucion(Integer constitucion) {
		this.constitucion = constitucion;
	}

	public Integer getSabiduria() {
		return sabiduria;
	}

	public void setSabiduria(Integer sabiduria) {
		this.sabiduria = sabiduria;
	}

	public Integer getInteligencia() {
		return inteligencia;
	}

	public void setInteligencia(Integer inteligencia) {
		this.inteligencia = inteligencia;
	}

	public Integer getCarisma() {
		return carisma;
	}

	public void setCarisma(Integer carisma) {
		this.carisma = carisma;
	}

	public Integer getBonofuerza() {
		return bonofuerza;
	}

	public Integer getBonodestreza() {
		return bonodestreza;
	}

	public Integer getBonoconstitucion() {
		return bonoconstitucion;
	}

	public Integer getBonosabiduria() {
		return bonosabiduria;
	}

	public Integer getBonointeligencia() {
		return bonointeligencia;
	}

	public Integer getBonocarisma() {
		return bonocarisma;
	}

	@Override
	public String toString() {
		return "Estadisticas [fuerza=" + fuerza + ", destreza=" + destreza + ", constitucion=" + constitucion
				+ ", sabiduria=" + sabiduria + ", inteligencia=" + inteligencia + ", carisma=" + carisma
				+ ", bonofuerza=" + bonofuerza + ", bonodestreza=" + bonodestreza + ", bonoconstitucion="
				+ bonoconstitucion + ", bonosabiduria=" + bonosabiduria + ", bonointeligencia=" + bonointeligencia
				+ ", bonocarisma=" + bonocarisma + "]";
	}

}
