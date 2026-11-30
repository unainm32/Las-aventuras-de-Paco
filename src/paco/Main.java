package paco;

import java.util.Scanner;

public class Main {

	public static void main(String[] args) {
		// TODO Auto-generated method stub

		Scanner teclado = new Scanner(System.in);
		int elec = 10000;
		Personaje pers1 = Guardado.cargarPartida();

		if (pers1 != null) {
			System.out.println(Colores.formatearJugador(
				"Partida guardada detectada: " + pers1.getNombre() + " " + pers1.getApellido(),
				pers1
			));
		}

		do {
			System.out.println(" ");
			System.out.println(" --- Las Aventuras de Paco ---");
			System.out.println("1. Creador de personaje");
			System.out.println("2. Empezar partida");
			System.out.println("3. Ver personaje");
			System.out.println("4. Continuar partida guardada");
			System.out.println("5. Eliminar personaje");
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
					Guardado.guardarPartida(pers1);
				}
				break;

			case 2:
				
				if (pers1 != null) {
					Jugar.Juparpartida(pers1);
					Guardado.guardarPartida(pers1);
					} else {
						System.out.println("No tienes ningun personaje creado");
					}
				break;

			case 3:

				if (pers1 != null) {
					pers1.info();
				} else {
					System.out.println("Debes crear un personaje para poder ver uno");
				}
				break;

			case 4:

				if (pers1 == null) {
					pers1 = Guardado.cargarPartida();
				}
				if (pers1 != null) {
					Jugar.Juparpartida(pers1);
					Guardado.guardarPartida(pers1);
				} else {
					System.out.println("No hay ninguna partida guardada.");
				}
				break;
				
			case 5:

				if (pers1 == null) {
					System.out.println("No tienes ningun personaje creado para eliminar.");
				} else {
					teclado.nextLine();
					System.out.println(Colores.error("¿Seguro que quieres eliminar a " + pers1.getNombre() + " y borrar la partida guardada? (Si/No)"));
					String conf = teclado.nextLine();
					if (conf.equalsIgnoreCase("si")) {
						pers1 = null;
						Guardado.borrarPartida();
						System.out.println("Personaje y partida guardada eliminados.");
					} else {
						System.out.println("Eliminacion cancelada.");
					}
				}
				break;

			default:
				System.out.println("Selecciona una opcion valida");
				break;
			case 0:
				Guardado.guardarPartida(pers1);
				System.out.println("Gracias por jugar");
				break;
			}

		} while (elec != 0);

	}
}