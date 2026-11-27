package paco;

import java.awt.Color;
import java.util.Scanner;

public class CreadorDePersonaje {

	public static Personaje main(String[] args) {
		// TODO Auto-generated method stub

		Scanner teklatua = new Scanner(System.in);
		String nombre, apellido;
		TipoClase clase = null;
		TipoArmadura armor = null;
		int fuerza = 10, destreza = 10, constitucion = 10, sabiduria = 10, inteligencia = 10, carisma = 10;
		boolean valido = false;
		int puntosAtributos = 27, suma;
		String atributos;
		
		
		System.out.println("=== Creador del Personaje ===");
		System.out.println(" ");
		
		System.out.println("Mete el nombre del personaje: ");
		nombre = teklatua.nextLine();
		
		System.out.println(" ");
		System.out.println("Mete el apellido del personaje: ");
		apellido = teklatua.nextLine();

		
		System.out.println(" ");
		System.out.println("Estas son las clases disponibles a elejir: " + java.util.Arrays.toString(TipoClase.values()));
		do {
		System.out.println("Escribe la clase del personaje que quieras: ");
		String entrada = teklatua.next().toUpperCase();
		try {
		    clase = TipoClase.valueOf(entrada);
		    valido = true;
		} catch (IllegalArgumentException e) {
		    System.out.println("Clase no válida. Usa: " + java.util.Arrays.toString(TipoClase.values()));
			System.out.println(" ");
		}
		} while (valido != true);
		
		valido = false;
		
		//Para que el jugador pueda ver desde el principio los tipos de armadura pero sin romper el metodo inicial que has puesto
		System.out.println(" ");
		System.out.println("Estas son las opciones de armaduras que puedes usar: " + java.util.Arrays.toString(TipoArmadura.values()));
		do {
			System.out.println("Escribe el tipo de armadura que quieras usar: ");
			String entrada = teklatua.next().toUpperCase();
			try {
			    armor = TipoArmadura.valueOf(entrada);
			    valido = true;
			} catch (IllegalArgumentException e) {
			    System.out.println("Clase no válida. Usa: " + java.util.Arrays.toString(TipoArmadura.values()));
			    System.out.println(" ");
			}
			} while (valido != true);
		
		
		teklatua.nextLine();
		do {
			System.out.println("Tienes " + puntosAtributos + " puntos de atributo para agregar a las stast que quieras: ");
			System.out.println("");
			System.out.println("============= STAST =============");
			System.out.println("1- " + Colores.ROJO_BRILLANTE+ "Fuerza "+Colores.RESET+ "("+ fuerza + ")");
			System.out.println("2- "+Colores.VERDE_BRILLANTE+"Destreza "+Colores.RESET+"("+destreza+")");
			System.out.println("3- "+Colores.AZUL_BRILLANTE+"Constitucion "+Colores.RESET+ "("+constitucion+")");
			System.out.println("4- "+Colores.CIAN_BRILLANTE+"Sabiduria "+Colores.RESET+"("+sabiduria+")");
			System.out.println("5- "+Colores.AMARILLO_BRILLANTE+"Inteligecia "+Colores.RESET+"("+inteligencia+")");
			System.out.println("6- "+Colores.MAGENTA_BRILLANTE+"Carisma "+Colores.RESET+"("+carisma+")");
			System.out.println("=================================");

			atributos = teklatua.nextLine();

			switch (atributos) {
			case "1": {
				System.out.println(" ");
				System.out.println("Mete la" + Colores.ROJO_BRILLANTE+ " Fuerza" +Colores.RESET+ " que quieres agregar: ");
				suma = teklatua.nextInt();
				fuerza = fuerza + suma;
				puntosAtributos = puntosAtributos - suma;
				teklatua.nextLine();
				break;
			}
			case "2": {
				System.out.println(" ");
				System.out.println("Mete la "+Colores.VERDE_BRILLANTE+"Destreza"+Colores.RESET+" que quieres agregar: ");
				suma = teklatua.nextInt();
				destreza = destreza + suma;
				puntosAtributos = puntosAtributos - suma;
				teklatua.nextLine();
				break;
			}
			case "3": {
				System.out.println(" ");
				System.out.println("Mete la "+Colores.AZUL_BRILLANTE+"Constitucion"+Colores.RESET+ " que quieres agregar: ");
				suma = teklatua.nextInt();
				constitucion = constitucion + suma;
				puntosAtributos = puntosAtributos - suma;
				teklatua.nextLine();
				break;
			}
			case "4": {
				System.out.println("");
				System.out.println("Mete la "+Colores.CIAN_BRILLANTE+"Sabiduria"+Colores.RESET+" que quieres agregar: ");
				suma = teklatua.nextInt();
				sabiduria = sabiduria + suma;
				puntosAtributos = puntosAtributos - suma;
				teklatua.nextLine();
				break;
			}
			case "5": {
				System.out.println(" ");
				System.out.println("Mete la "+Colores.AMARILLO_BRILLANTE+"Inteligecia "+Colores.RESET+" que quieres agregar: ");
				suma = teklatua.nextInt();
				inteligencia = inteligencia + suma;
				puntosAtributos = puntosAtributos - suma;
				teklatua.nextLine();
				break;
			}
			case "6": {
				System.out.println(" ");
				System.out.println("Mete la "+Colores.MAGENTA_BRILLANTE+"Carisma"+Colores.RESET+" que quieres agregar: ");
				suma = teklatua.nextInt();
				carisma = carisma + suma;
				puntosAtributos = puntosAtributos - suma;
				teklatua.nextLine();
				break;
			}
			default: {
				System.out.println(Colores.ROJO+"Opción no válida."+Colores.RESET);
				break;
			}
			}
		} while (puntosAtributos != 0);
		
		Estadisticas est = new Estadisticas(fuerza, destreza, constitucion, sabiduria, inteligencia, carisma);
		
<<<<<<< HEAD
		
		Personaje pers = new Personaje(nombre, apellido, 1, clase, armor, carisma, est, 0, 0);
=======
		Personaje pers = new Personaje(nombre, apellido, 1, clase, armor, est, 0, 0, destreza);
>>>>>>> 2d9a1ac95eb366f63c9aad8e3985e3799f03bc84
		
		System.out.println(pers.toString());
		
		pers.info();
		
		return pers;
	}

}
