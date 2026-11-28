package paco;

import java.util.ArrayList;

public class Inventario {

	public static void main(String[] args) {
		// TODO Auto-generated method stub

			/* creo que podemos limitar el imventario y que se mejore con mochilas. Para limitar podemos crear un INT
			   de capacidad de espacio, no solo la limitacion del peso, que eso ya es curro, implementar tambien por espacio del imventario
			   es facil(creo)*/

		int capacidadMax = 0, inventarioActual = 0;
		double pesoMax = 0.0, pesoActual = 0.0;
		boolean mochilaNorm = false;
		
		
		if (mochilaNorm == true) {
			capacidadMax = 15;
		}
		if (inventarioActual == capacidadMax) {
			System.out.println("Tienes el inventario lleno, no puedes coger nada más");
		}
		if (pesoActual == pesoMax) {
			System.out.println("Llevas mas peso de lo que tu cuerpo puede, se ha reducido las stats de agilidad");
			System.out.println("y  te cuesta mas escapar de los enemigos y tambien defenderte y esquivar sus ataques");
		}
		ArrayList<Item> inventario = new ArrayList<>();
	}

}
