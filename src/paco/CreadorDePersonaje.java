package paco;

import java.util.Scanner;

public class CreadorDePersonaje {

	public static Personaje main(String[] args) {
		// TODO Auto-generated method stub

		Scanner teklatua = new Scanner(System.in);
		String nombre, apellido;
		TipoClase clase = null;
		TipoArmadura armor = null;
		int fuerza, destreza, constitucion, sabiduria, inteligencia, carisma;
		boolean valido = false;
		
		
		System.out.println("=== Creador del Personaje ===");
		System.out.println(" ");
		
		System.out.println("Mete el nombre del personaje: ");
		nombre = teklatua.nextLine();
		
		System.out.println(" ");
		System.out.println("Mete el apellido del personaje: ");
		apellido = teklatua.nextLine();

		do {
		System.out.println(" ");
		System.out.println("Escribe la clase del personaje que quieras: ");
		String entrada = teklatua.next().toUpperCase();
		try {
		    clase = TipoClase.valueOf(entrada);
		    valido = true;
		} catch (IllegalArgumentException e) {
		    System.out.println("Clase no válida. Usa: " + java.util.Arrays.toString(TipoClase.values()));
		}
		} while (valido != true);
		
		valido = false;
		
		do {
			System.out.println(" ");
			System.out.println("Escribe el tipo de armadura que quieras: ");
			String entrada = teklatua.next().toUpperCase();
			try {
			    armor = TipoArmadura.valueOf(entrada);
			    valido = true;
			} catch (IllegalArgumentException e) {
			    System.out.println("Clase no válida. Usa: " + java.util.Arrays.toString(TipoArmadura.values()));
			}
			} while (valido != true);
		
		
		System.out.println(" ");
		System.out.println("Mete la FUERZA del personaje: ");
		fuerza = teklatua.nextInt();
		
		System.out.println(" ");
		System.out.println("Mete la DESTREZA del personaje: ");
		destreza = teklatua.nextInt();
		
		System.out.println(" ");
		System.out.println("Mete la CONSTITUCION del personaje: ");
		constitucion = teklatua.nextInt();
		
		System.out.println(" ");
		System.out.println("Mete la SABIDURIA del personaje: ");
		sabiduria = teklatua.nextInt();
		
		System.out.println(" ");
		System.out.println("Mete la INTELIGENCIA del personaje: ");
		inteligencia = teklatua.nextInt();
		
		System.out.println(" ");
		System.out.println("Mete la CARISMA del personaje: ");
		carisma = teklatua.nextInt();
		
		Estadisticas est = new Estadisticas(fuerza, destreza, constitucion, sabiduria, inteligencia, carisma);
		
		Personaje pers = new Personaje(nombre, apellido, 1, clase, armor, est, 0, 0, destreza);
		
		System.out.println(pers.toString());
		
		pers.info();
		
		return pers;
	}

}
