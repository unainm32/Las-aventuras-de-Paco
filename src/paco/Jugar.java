package paco;

import java.util.Scanner;

public class Jugar {

	public static void Juparpartida(Personaje pers1) {
		// TODO Auto-generated method stub
		Scanner teclado = new Scanner(System.in);
		String afirmar;
		
		System.out.println(Colores.NARANJA+"Bienvenido a las aventuras de paco "+pers1.getNombre()+" "+pers1.getApellido()+" , solo queriamos decirte que no te vamos a dar ayudas,"+Colores.RESET);
		System.out.println(Colores.NARANJA+"mas que nada porque no son necesarios, Sistema de combate, almacenamiento, armas... si eso tendras todo en onpciones, por"+Colores.RESET);
		System.out.println(Colores.NARANJA+"si tienes alguna duda o algo. Gracias por leer todo y te deseamos suerte con tu aventura "+Colores.RESET);
		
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
	    asignarEquipoInicial(pers1);

	    System.out.println("");
	    System.out.println(Colores.NARANJA + "Eres un fiel guerrero del reino de *** y te han enviado a explorar las montañas de Norte tras ser");
	    System.out.println("informado de una catastrofe del grupo de exploracion. Te adentras a las montañas y la niebla te deja aturdido");
	    System.out.println("y pierdes la orientacion. Tras un rato buscas el mapa en la mochila, pero te lo has dejado en casa. Tras un");
	    System.out.println("rato caminando te encuentras a uno de los supervivientes del grupo de exploracion." + Colores.RESET);
	    System.out.println("");
	    System.out.println(Colores.formatearFrase("Paco: Hola viajero, te veo algo perdido en estas montañas, que te trae por aqui?"));
	    System.out.println(Colores.formatearJugador(pers1.getNombre() + ": Me manda el reino a investigar el suceso con del grupo de exploracion", pers1));
	    
	    pers1.getInventario().infoinve();
	}

	private static void asignarEquipoInicial(Personaje pers1) {
	    if (pers1 == null || pers1.getClase() == null || pers1.getInventario() == null) {
	        return;
	    }
	    
	    asignarArmaduraElegida(pers1);

	    switch (pers1.getClase()) {
        case CLÉRIGO:
            equiparInicial(pers1, Item.crearArma("Baston de aprendiz"));
            equiparInicial(pers1, Item.crearPocion("Pocion de curacion (5p)"));
            break;

        case PALADIN:
            equiparInicial(pers1, Item.crearArma("Espada comun"));
            break;

        case MAGO:
            equiparInicial(pers1, Item.crearArma("Baston de aprendiz"));
            break;

        case BÁRBARO:
            equiparInicial(pers1, Item.crearArma("Garrote de madera"));
            equiparInicial(pers1, Item.crearPocion("Vendas limpias"));
            break;

        case GUERRERO:
            equiparInicial(pers1, Item.crearArma("Espada comun"));
            break;

        case MONJE:
            equiparInicial(pers1, Item.crearArma("Baston de aprendiz"));
            equiparInicial(pers1, Item.crearPocion("Vendas limpias"));
            break;

        case PICARO:
            equiparInicial(pers1, Item.crearArma("Daga comun"));
            break;

        case BARDO:
            equiparInicial(pers1, Item.crearArma("Daga comun"));
            equiparInicial(pers1, Item.crearPocion("Pocion de curacion (5p)"));
            break;

        case BRUJO:
            equiparInicial(pers1, Item.crearArma("Baston de aprendiz"));
            equiparInicial(pers1, Item.crearPocion("Frasco de acido debil"));
            break;

        case DRUIDA:
            equiparInicial(pers1, Item.crearArma("Baston de aprendiz"));
            equiparInicial(pers1, Item.crearPocion("Pocion de curacion (5p)"));
            break;

        case HECHICERO:
            equiparInicial(pers1, Item.crearArma("Baston de aprendiz"));
            equiparInicial(pers1, Item.crearPocion("Frasco de acido debil"));
            break;

        case ARTIFICE:
            equiparInicial(pers1, Item.crearPocion("Frasco de acido debil"));
            equiparInicial(pers1, Item.crearArma("Baston de aprendiz"));
            break;

        case EXPLORADOR:
            equiparInicial(pers1, Item.crearArma("Arco comun"));
            equiparInicial(pers1, Item.crearPocion("Vendas limpias"));
            break;
    }
}

	private static void asignarArmaduraElegida(Personaje pers1) {
		if (pers1.getTipoarmadura() == null) {
			return;
		}

		Item itemArmadura = null;
		boolean esEscudo = false;

		switch (pers1.getTipoarmadura()) {
			case SINARM:
				System.out.println(Colores.LAVANDA+"No tienes armadura (Por lo que sea te la has dejado en casa)"+Colores.RESET);
				return;

			case ESCUDO:
				itemArmadura = Item.crearArmadura("Escudo de madera");
				esEscudo = true;
				break;

			case ARMLIGERA:
				itemArmadura = Item.crearArmadura("Armadura de cuero");
				break;

			case ARMMEDIANA:
				itemArmadura = Item.crearArmadura("Cota de malla");
				break;

			case ARMPESADA:
				itemArmadura = Item.crearArmadura("Armadura de placas");
				break;
		}

		if (itemArmadura != null) {
			pers1.guardarYEquiparArmadura(itemArmadura, esEscudo);
			System.out.println(Colores.formatearJugador(
				Colores.LAVANDA+"Se ha equipado y guardado en tu inventario: " + itemArmadura.getNombreColoreado(),
				pers1
			
			));
			pers1.calculadordearmor();
		}
	}

	private static void equiparInicial(Personaje pers1, Item item) {
		if (item != null && pers1.getInventario().agregarItem(item)) {
			System.out.println(Colores.formatearJugador(
				Colores.LAVANDA+"Recibes para tu aventura: " + item.getNombreColoreado(),
				pers1
			));
		}
	}

}
