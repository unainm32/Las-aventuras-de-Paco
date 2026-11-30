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
		int maxFuerza = 20, maxDestreza = 20, maxConstitucion = 20, maxSabiduria = 20, maxInteligencia = 20, maxCarisma = 20;
		
		
		System.out.println("=== Creador del Personaje ===");
		System.out.println(" ");
		
		System.out.println("Mete el nombre del personaje: ");
		nombre = teklatua.nextLine();
		
		System.out.println(" ");
		System.out.println("Mete el apellido del personaje: ");
		apellido = teklatua.nextLine();

		
		System.out.println(" ");
		System.out.println(Colores.formatearFrase("Estas son las clases disponibles a elejir: " + java.util.Arrays.toString(TipoClase.values())));
		do {
		System.out.println(Colores.formatearFrase("Escribe la clase del personaje que quieras: "));
		String entrada = teklatua.next().toUpperCase();
		try {
		    clase = TipoClase.valueOf(entrada);
		    valido = true;
		} catch (IllegalArgumentException e) {
		    System.out.println(Colores.formatearFrase("Clase no válida. Usa: " + java.util.Arrays.toString(TipoClase.values())));
			System.out.println(" ");
		}
		} while (valido != true);
		
		valido = false;
		
		//Para que el jugador pueda ver desde el principio los tipos de armadura pero sin romper el metodo inicial que has puesto
		System.out.println(" ");
		System.out.println(Colores.formatearFrase("Estas son las opciones de armaduras que puedes usar: " + java.util.Arrays.toString(TipoArmadura.values())));
		do {
			System.out.println(Colores.formatearFrase("Escribe el tipo de armadura que quieras usar: "));
			String entrada = teklatua.next().toUpperCase();
			try {
			    armor = TipoArmadura.valueOf(entrada);
			    valido = true;
			} catch (IllegalArgumentException e) {
			    System.out.println(Colores.formatearFrase("Clase no válida. Usa: " + java.util.Arrays.toString(TipoArmadura.values())));
			    System.out.println(" ");
			}
			} while (valido != true);
		
		
		teklatua.nextLine();
		do {
			System.out.println("Tienes " + puntosAtributos + " puntos de atributo para agregar a las stast que quieras: ");
			System.out.println("");
			System.out.println("============= STAST =============");
			System.out.println(Colores.formatearFrase("1- Fuerza (" + fuerza + "/20)"));
			System.out.println(Colores.formatearFrase("2- Destreza (" + destreza + "/20)"));
			System.out.println(Colores.formatearFrase("3- Constitucion (" + constitucion + "/20)"));
			System.out.println(Colores.formatearFrase("4- Sabiduria (" + sabiduria + "/20)"));
			System.out.println(Colores.formatearFrase("5- Inteligencia (" + inteligencia + "/20)"));
			System.out.println(Colores.formatearFrase("6- Carisma (" + carisma + "/20)"));
			System.out.println("=================================");

			atributos = teklatua.nextLine();

			switch (atributos) {
			case "1": {
				System.out.println(" ");
				System.out.println(Colores.formatearFrase("Mete la Fuerza que quieres agregar: "));
				suma = teklatua.nextInt();
				teklatua.nextLine();

				if (suma < 0 || suma > puntosAtributos) {
					System.out.println(Colores.error("Cantidad no válida. Puntos disponibles: " + puntosAtributos));
				} else if (fuerza + suma > maxFuerza) {
					System.out.println(Colores.error("Superarías el máximo de " + maxFuerza + " en Fuerza (actual: " + fuerza + ")."));
				} else {
					fuerza += suma;
					puntosAtributos -= suma;
				}
				break;
			}
			case "2": {
				System.out.println(" ");
				System.out.println(Colores.formatearFrase("Mete la Destreza que quieres agregar: "));
				suma = teklatua.nextInt();
				teklatua.nextLine();

				if (suma < 0 || suma > puntosAtributos) {
					System.out.println(Colores.error("Cantidad no válida. Puntos disponibles: " + puntosAtributos));
				} else if (destreza + suma > maxDestreza) {
					System.out.println(Colores.error("Superarías el máximo de " + maxDestreza + " en Destreza (actual: " + destreza + ")."));
				} else {
					destreza += suma;
					puntosAtributos -= suma;
				}
				break;
			}
			case "3": {
				System.out.println(" ");
				System.out.println(Colores.formatearFrase("Mete la Constitucion que quieres agregar: "));
				suma = teklatua.nextInt();
				teklatua.nextLine();

				if (suma < 0 || suma > puntosAtributos) {
					System.out.println(Colores.error("Cantidad no válida. Puntos disponibles: " + puntosAtributos));
				} else if (constitucion + suma > maxConstitucion) {
					System.out.println(Colores.error("Superarías el máximo de " + maxConstitucion + " en Constitucion (actual: " + constitucion + ")."));
				} else {
					constitucion += suma;
					puntosAtributos -= suma;
				}
				break;
			}
			case "4": {
				System.out.println(" ");
				System.out.println(Colores.formatearFrase("Mete la Sabiduria que quieres agregar: "));
				suma = teklatua.nextInt();
				teklatua.nextLine();

				if (suma < 0 || suma > puntosAtributos) {
					System.out.println(Colores.error("Cantidad no válida. Puntos disponibles: " + puntosAtributos));
				} else if (sabiduria + suma > maxSabiduria) {
					System.out.println(Colores.error("Superarías el máximo de " + maxSabiduria + " en Sabiduria (actual: " + sabiduria + ")."));
				} else {
					sabiduria += suma;
					puntosAtributos -= suma;
				}
				break;
			}
			case "5": {
				System.out.println(" ");
				System.out.println(Colores.formatearFrase("Mete la Inteligencia que quieres agregar: "));
				suma = teklatua.nextInt();
				teklatua.nextLine();

				if (suma < 0 || suma > puntosAtributos) {
					System.out.println(Colores.error("Cantidad no válida. Puntos disponibles: " + puntosAtributos));
				} else if (inteligencia + suma > maxInteligencia) {
					System.out.println(Colores.error("Superarías el máximo de " + maxInteligencia + " en Inteligencia (actual: " + inteligencia + ")."));
				} else {
					inteligencia += suma;
					puntosAtributos -= suma;
				}
				break;
			}
			case "6": {
				System.out.println(" ");
				System.out.println(Colores.formatearFrase("Mete la Carisma que quieres agregar: "));
				suma = teklatua.nextInt();
				teklatua.nextLine();

				if (suma < 0 || suma > puntosAtributos) {
					System.out.println(Colores.error("Cantidad no válida. Puntos disponibles: " + puntosAtributos));
				} else if (carisma + suma > maxCarisma) {
					System.out.println(Colores.error("Superarías el máximo de " + maxCarisma + " en Carisma (actual: " + carisma + ")."));
				} else {
					carisma += suma;
					puntosAtributos -= suma;
				}
				break;
			}
			default: {
				System.out.println(Colores.error("Opción no válida."));
				break;
			}
			}
		} while (puntosAtributos != 0);
		
		Estadisticas est = new Estadisticas(fuerza, destreza, constitucion, sabiduria, inteligencia, carisma);
		


		Personaje pers = new Personaje(nombre, apellido, 1, clase, armor, est, 0, 0, destreza);
		
		Inventario inven = new Inventario(pers);

		
		System.out.println(pers.toString());
		
		pers.info();
		
		return pers;
	}

}
