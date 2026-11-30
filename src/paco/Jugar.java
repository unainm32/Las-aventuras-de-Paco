package paco;

import java.util.Scanner;

public class Jugar {

	public static void Juparpartida(Personaje pers1) {
		// TODO Auto-generated method stub
		Scanner teclado = new Scanner(System.in);
		String afirmar;
		
		System.out.println("Bienvenido a las aventuras de paco "+" , solo queriamos decirte que no te vamos a dar ayudas,");

		System.out.println("Bienvenido a las aventuras de paco " +pers1.getNombre()+" "+pers1.getApellido()+ " , solo queriamos decirte que no te vamos a dar ayudas,");

		System.out.println("mas que nada porque no son necesarios, Sistema de combate, almacenamiento, armas... si eso tendras todo en onpciones, por");
		System.out.println("si tienes alguna duda o algo. Gracias por leer todo y te deseamos suerte con tu aventura ");
		
		System.out.println("Antes de jugar este es tu personaje: ");
		pers1.info();
		
		System.out.println("Ponga -> `Si` o `No`");
		afirmar = teclado.nextLine();
		switch (afirmar.toLowerCase()) {
	    case "si":
	        EmpezarJugar(pers1);
	        break;
	    case "no":
	        System.out.println("Has decidido no empezar la partida.");
	        break;
	    default:
	        System.out.println(Colores.error("Opción no válida."));
	        break;
		}}
	
	public static void EmpezarJugar(Personaje pers1) {
	    if (pers1.getClase() == TipoClase.ARTIFICE) {
	        Item itemArtifice = Item.obtenerItem("Frasco de acido debil");
	        if (itemArtifice != null && pers1.getInventario().agregarItem(itemArtifice)) {
	            System.out.println(Colores.formatearJugador(
	                "Por ser Artífice, llevas contigo: " + itemArtifice.getNombre(),
	                pers1
	            ));
	        }
	    }

	    System.out.println("");
	    System.out.println(Colores.NARANJA + "Eres un fiel guerrero del reino de *** y te han enviado a explorar las montañas de Norte tras ser");
	    System.out.println("informado de una catastrofe del grupo de exploracion. Te adentras a las montañas y la niebla te deja aturdido");
	    System.out.println("y pierdes la orientacion. Tras un rato buscas el mapa en la mochila, pero te lo has dejado en casa. Tras un");
	    System.out.println("rato caminando te encuentras a uno de los supervivientes del grupo de exploracion." + Colores.RESET);
	    System.out.println("");
	    System.out.println(Colores.formatearFrase("Paco: Hola viajero, te veo algo perdido en estas montañas, que te trae por aqui?"));
	    System.out.println(Colores.formatearJugador(pers1.getNombre() + ": Me manda el reino a investigar el suceso con del grupo de exploracion", pers1));

		System.out.println("");
		System.out.println(Colores.NARANJA+"Eres un fiel guerrero del reino de *** y te han enviado a explorar las montañas de Norte tras ser");
		System.out.println("informado de una catastrofe del grupo de exploracion. Te adentras a las montañas confiado aunque la niebla te deja aturdido");
		System.out.println("haciendote perder la orientacion. Tras un rato decides sacar el mapa de la mochila, pero te tragicamente lo has dejado en casa.");
		System.out.println("Tras un rato caminando te encuentras a uno de los supervivientes del grupo de exploracion. Un hombrecillo algo palido, con una barba mal cortada."+Colores.RESET);
		System.out.println("");
		System.out.println(Colores.formatearFrase("Paco: Oh... Saludos viajero, te veo algo perdido en estas montañas, que te trae por aqui? "+"\033[3mExclama el explorador\033[0m"));
		System.out.println(Colores.formatearFrase("\033[3mlevantandose de la roca en la cual estaba descansando.\033[0m"));
		System.out.println(Colores.formatearJugador(pers1.getNombre()+": Soy un enviado del reino culla mision es investigar el suceso con del grupo de exploracion", pers1));
	}

}
