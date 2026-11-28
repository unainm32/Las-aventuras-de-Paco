package paco;

import java.util.Scanner;

public class Main {

	public static void main(String[] args) {
		// TODO Auto-generated method stub

		Scanner teclado = new Scanner(System.in);
		int elec = 10000;
		Personaje pers1 = null;

		do {
			System.out.println(" ");
			System.out.println(" --- Las Aventuras de Paco ---");
			System.out.println("1. Creador de personaje");
			System.out.println("2. Empezar partida");
			System.out.println("3. Ver personaje");
			System.out.println("0. Salir");
			System.out.println(" -----------------------------");
			System.out.println("  ");
			elec = teclado.nextInt();

			switch (elec) {

			case 1:

				if (pers1 != null) {
					System.out.println("Ya existe un personaje, no puedes crear otro.");
				} else {
					pers1 = CreadorDePersonaje.main(args);
				}
				break;

			case 2:
				
				if (pers1 != null) {
					Jugar.Juparpartida(pers1);
					} else {
						System.out.println("No tienes ningun personaje creado");
					}
				// Sistema de guardado? (Hablan con Ander xD)

				break;

			case 3:

				if (pers1 != null) {
					pers1.info();
				} else {
					System.out.println("Debes crear un personaje para poder ver uno");
				}
				break;

			default:
				System.out.println("Selecciona una opcion valida");
			case 0:
				System.out.println("Gracias por jugar");
				break;
			}

		} while (elec != 0);

	}
}
