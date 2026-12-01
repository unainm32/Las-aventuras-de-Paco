package paco;

public class mapa {

	public static void zonaMontaña1() {
		String b = Colores.AZUL_CIELO; // Bordes y flechas
		String c = Colores.AMARILLO + Colores.NEGRITA; // Puntos cardinales
		String t = Colores.LIMA; // Árboles / pinos / vegetación
		String r = Colores.GRIS; // Rocas / formaciones

		String[] lineas = {
			Colores.pintar("┌─────────────────────────────────────────────  ▲▲  ──────────────────────────────────────────────────────┐", b),
			Colores.pintar("│", b) + "    " + Colores.pintar("████", r) + "                                       " + Colores.pintar("││", b) + "                                                        " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "    " + Colores.pintar("████", r) + "                                       " + Colores.pintar("││", b) + "                                        " + Colores.pintar("███", t) + "       " + Colores.pintar("███", t) + "   " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "    " + Colores.pintar("████", r) + "                          " + Colores.pintar("████", r) + "        " + Colores.pintar("Norte", c) + "                                     " + Colores.pintar("█████", t) + "      " + Colores.pintar("███", t) + "   " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                                  " + Colores.pintar("████", r) + "                    " + Colores.pintar("███", t) + "                   " + Colores.pintar("███", t) + "       " + Colores.pintar("█", t) + "        " + Colores.pintar("███", t) + "   " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                    " + Colores.pintar("███", t) + "                                  " + Colores.pintar("█████", t) + "                 " + Colores.pintar("█████", t) + "                     " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                   " + Colores.pintar("█████", t) + "                                   " + Colores.pintar("█", t) + "                     " + Colores.pintar("█", t) + "                       " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                     " + Colores.pintar("█", t) + "                                     " + Colores.pintar("█", t) + "                                             " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                                                                                                         " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                                         " + Colores.pintar("███", t) + "                                                             " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                                        " + Colores.pintar("█████", t) + "           " + Colores.pintar("████", r) + "                                             " + Colores.pintar("│", b),
			Colores.pintar("", b) + "                                          " + Colores.pintar(" █", t) + "             " + Colores.pintar("████", r) + "                                              " + Colores.pintar("", b),
			Colores.pintar("", b) + Colores.pintar("◄────", b) + "                                                                                                 " + Colores.pintar("────►", b) + Colores.pintar("", b),
			Colores.pintar("", b) + Colores.pintar("◄──── ", b) + Colores.pintar("Oeste", c) + "                                                                                      " + Colores.pintar("Este", c) + Colores.pintar(" ────►", b) + Colores.pintar("", b),
			Colores.pintar("", b) + "                                                                                                         " + Colores.pintar("", b),
			Colores.pintar("│", b) + "                                            " + Colores.pintar("████", r) + "               " + Colores.pintar("███", t) + "                                       " + Colores.pintar("|", b),
			Colores.pintar("│", b) + "                                          " + Colores.pintar("██████", r) + "              " + Colores.pintar("█████", t) + "                                      " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                   " + Colores.pintar("███", t) + "                      " + Colores.pintar("████", r) + "                " + Colores.pintar("█", t) + "                                        " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                  " + Colores.pintar("█████", t) + "                                                                                  " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "   " + Colores.pintar("████", r) + "             " + Colores.pintar("█", t) + "                                                                                    " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "   " + Colores.pintar("█████", r) + "            " + Colores.pintar("█", t) + "                                                                        " + Colores.pintar("██", r) + "          " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "   " + Colores.pintar("███████", r) + "                                     " + Colores.pintar("Sur", c) + "                                         " + Colores.pintar("████", r) + "          " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "   " + Colores.pintar("████████", r) + "                                    " + Colores.pintar("││", b) + "                                          " + Colores.pintar("████", r) + "          " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "   " + Colores.pintar("████████", r) + "                                    " + Colores.pintar("││", b) + "                                                        " + Colores.pintar("│", b),
			Colores.pintar("└─────────────────────────────────────────────  ▼▼  ──────────────────────────────────────────────────────┘", b)
		};

		for (String linea : lineas) {
			System.out.println(linea);		}
	}
	public static void zonaMontaña2() {
		String b = Colores.AZUL_CIELO; // Bordes y flechas
		String c = Colores.AMARILLO + Colores.NEGRITA; // Puntos cardinales
		String t = Colores.LIMA; // Árboles / pinos / vegetación
		String r = Colores.GRIS; // Rocas / formaciones

		String[] lineas = {
			Colores.pintar("┌─────────────────────────────────────────────  ▲▲  ────────────────────────────────────────────────────────┐", b),
			Colores.pintar("│", b) + "               " + Colores.pintar("█", t) + "                               " + Colores.pintar("││", b) + "              " + Colores.pintar("█████", r) + "                      " + Colores.pintar("█", t) + "                " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "              " + Colores.pintar("███", t) + "                              " + Colores.pintar("││", b) + "             " + Colores.pintar("██████", r) + "                     " + Colores.pintar("███", t) + "               " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "             " + Colores.pintar("█████", t) + "                           " + Colores.pintar("Norte", c) + "           " + Colores.pintar("███████", r) + "                    " + Colores.pintar("█████", t) + "              " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "            " + Colores.pintar("███████", t) + "                                          " + Colores.pintar("██████", r) + "                       " + Colores.pintar("█", t) + "                " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "               " + Colores.pintar("█", t) + "                                                                                           " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                                                                                                           " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                                                                                              " + Colores.pintar("█████████████", r) + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                                               " + Colores.pintar("█", t) + "                                              " + Colores.pintar("█████████████", r) + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                                              " + Colores.pintar("███", t) + "                           " + Colores.pintar("█", t) + "                 " + Colores.pintar("█████████████", r) + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                                             " + Colores.pintar("█████", t) + "                         " + Colores.pintar("███", t) + "                    " + Colores.pintar("█████████", r) + Colores.pintar("│", b),
			"                         " + Colores.pintar("████", r) + "                " + Colores.pintar("███████", t) + "                       " + Colores.pintar("█████", t) + "                       " + Colores.pintar("█████", r) + Colores.pintar("│", b),
			Colores.pintar("◄────", b) + "   " + Colores.pintar("Oeste", c) + "           " + Colores.pintar("█████", r) + "                   " + Colores.pintar("█", t) + "                         " + Colores.pintar("███████", t) + "                           " + Colores.pintar("│", b),
			Colores.pintar("◄────", b) + "                   " + Colores.pintar("█████", r) + "                   " + Colores.pintar("█", t) + "                            " + Colores.pintar("█", t) + "                              " + Colores.pintar("│", b),
			"                                                                                                            " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                                                 " + Colores.pintar("██", r) + "                                      " + Colores.pintar("█", t) + "                 " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                                                 " + Colores.pintar("██", r) + "                                     " + Colores.pintar("███", t) + "                " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                                                                " + Colores.pintar("███", r) + "                    " + Colores.pintar("█████", t) + "               " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                                                                " + Colores.pintar("███", r) + "                   " + Colores.pintar("███████", t) + "              " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "               " + Colores.pintar("█", t) + "                                                                         " + Colores.pintar("█", t) + "                 " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "              " + Colores.pintar("███", t) + "                                                                                          " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "             " + Colores.pintar("█████", t) + "                              " + Colores.pintar("Sur", c) + "                                                        " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "               " + Colores.pintar("█", t) + "                                 " + Colores.pintar("││", b) + "                     " + Colores.pintar("██████", r) + "                             " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                                                 " + Colores.pintar("││", b) + "                    " + Colores.pintar("███████", r) + "                             " + Colores.pintar("│", b),
			Colores.pintar("└───────────────────────────────────────────────  ▼▼  ──────────────────────────────────────────────────────┘", b)
		};

		for (String linea : lineas) {
			System.out.println(linea);
		}
	}

	public static void zonaMontaña3() {
		String b = Colores.AZUL_CIELO;
		String c = Colores.AMARILLO + Colores.NEGRITA;
		String t = Colores.LIMA;
		String r = Colores.GRIS;

		String[] lineas = {
			Colores.pintar("┌─────────────────────────────────────────────  ▲▲  ────────────────────────────────────────────────────────┐", b),
			Colores.pintar("│", b) + "                                               " + Colores.pintar("││", b) + "                                         " + Colores.pintar("█", t) + "                " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                                     " + Colores.pintar("█████", r) + "     " + Colores.pintar("││", b) + "                   " + Colores.pintar("█", t) + "                    " + Colores.pintar("███", t) + "               " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                 " + Colores.pintar("████", r) + "               " + Colores.pintar("██████", r) + "   " + Colores.pintar("Norte", c) + "                 " + Colores.pintar("███", t) + "                  " + Colores.pintar("█████", t) + "              " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                " + Colores.pintar("█████", r) + "              " + Colores.pintar("███████", r) + "                        " + Colores.pintar("█████", t) + "                   " + Colores.pintar("█", t) + "                " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                " + Colores.pintar("█████", r) + "              " + Colores.pintar("██████", r) + "                        " + Colores.pintar("███████", t) + "                                   " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                                                                    " + Colores.pintar("█", t) + "                                      " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                                                                                              " + Colores.pintar("█████████████", r) + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                                                                                              " + Colores.pintar("█████████████", r) + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                                                                                              " + Colores.pintar("█████████████", r) + Colores.pintar("│", b),
			Colores.pintar("│", b) + "       " + Colores.pintar("█", t) + "                         " + Colores.pintar("█", t) + "                                                                " + Colores.pintar("█████████", r) + Colores.pintar("│", b),
			Colores.pintar("│", b) + "      " + Colores.pintar("███", t) + "                       " + Colores.pintar("███", t) + "                 " + Colores.pintar("██", r) + "                                                " + Colores.pintar("█████", r) + Colores.pintar("│", b),
			Colores.pintar("│", b) + "     " + Colores.pintar("█████", t) + "                     " + Colores.pintar("█████", t) + "                " + Colores.pintar("██", r) + "                                                     " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "    " + Colores.pintar("███████", t) + "                   " + Colores.pintar("███████", t) + "                                                                      " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "       " + Colores.pintar("█", t) + "                         " + Colores.pintar("█", t) + "                                                                         " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                                 " + Colores.pintar("█", t) + "                                                       " + Colores.pintar("█", t) + "                 " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                                                                                        " + Colores.pintar("███", t) + "                " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                                                                " + Colores.pintar("███", r) + "                    " + Colores.pintar("█████", t) + "               " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                                                                " + Colores.pintar("███", r) + "                   " + Colores.pintar("███████", t) + "              " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "               " + Colores.pintar("█", t) + "                                                                         " + Colores.pintar("█", t) + "                 " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "              " + Colores.pintar("███", t) + "                                                                                          " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "             " + Colores.pintar("█████", t) + "                              " + Colores.pintar("Sur", c) + "                                                        " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "               " + Colores.pintar("█", t) + "                                 " + Colores.pintar("││", b) + "                     " + Colores.pintar("██████", r) + "                             " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                                                 " + Colores.pintar("││", b) + "                    " + Colores.pintar("███████", r) + "                             " + Colores.pintar("│", b),
			Colores.pintar("└───────────────────────────────────────────────  ▼▼  ──────────────────────────────────────────────────────┘", b)
		};

		for (String linea : lineas) {
			System.out.println(linea);
		}
	}

	public static void zonaMontaña4() {
		String b = Colores.AZUL_CIELO;
		String c = Colores.AMARILLO + Colores.NEGRITA;
		String t = Colores.LIMA;
		String r = Colores.GRIS;

		String[] lineas = {
			Colores.pintar("┌───────────────────────────────────────────────────────────────────────────────────────────────────────────┐", b),
			Colores.pintar("│", b) + "                                                                                          " + Colores.pintar("█", t) + "                " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                                     " + Colores.pintar("█████", r) + "                          " + Colores.pintar("█", t) + "                    " + Colores.pintar("███", t) + "               " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                 " + Colores.pintar("████", r) + "               " + Colores.pintar("██████", r) + "                         " + Colores.pintar("███", t) + "                  " + Colores.pintar("█████", t) + "              " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                " + Colores.pintar("█████", r) + "              " + Colores.pintar("███████", r) + "                        " + Colores.pintar("█████", t) + "                   " + Colores.pintar("█", t) + "                " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                " + Colores.pintar("█████", r) + "              " + Colores.pintar("██████", r) + "                        " + Colores.pintar("███████", t) + "                                   " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                                                                    " + Colores.pintar("█", t) + "                                      " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                                                                                              " + Colores.pintar("█████████████", r) + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                                                                                              " + Colores.pintar("█████████████", r) + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                                                                                              " + Colores.pintar("█████████████", r) + Colores.pintar("│", b),
			Colores.pintar("│", b) + "       " + Colores.pintar("█", t) + "                         " + Colores.pintar("█", t) + "                                                                " + Colores.pintar("█████████", r) + Colores.pintar("│", b),
			Colores.pintar("│", b) + "      " + Colores.pintar("███", t) + "                       " + Colores.pintar("███", t) + "                 " + Colores.pintar("██", r) + "                                                " + Colores.pintar("█████", r) + Colores.pintar("│", b),
			Colores.pintar("│", b) + "     " + Colores.pintar("█████", t) + "                     " + Colores.pintar("█████", t) + "                " + Colores.pintar("██", r) + "                                                     " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "    " + Colores.pintar("███████", t) + "                   " + Colores.pintar("███████", t) + "                                                                      " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "       " + Colores.pintar("█", t) + "                         " + Colores.pintar("█", t) + "                                                                         " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                                 " + Colores.pintar("█", t) + "                                                       " + Colores.pintar("█", t) + "                 " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                                                                                        " + Colores.pintar("███", t) + "                " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                                                                " + Colores.pintar("███", r) + "                    " + Colores.pintar("█████", t) + "               " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                                                                " + Colores.pintar("███", r) + "                   " + Colores.pintar("███████", t) + "              " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "               " + Colores.pintar("█", t) + "                                                                         " + Colores.pintar("█", t) + "                 " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "              " + Colores.pintar("███", t) + "                                                                                          " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "             " + Colores.pintar("█████", t) + "                              " + Colores.pintar("Sur", c) + "                                                        " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "               " + Colores.pintar("█", t) + "                                 " + Colores.pintar("││", b) + "                     " + Colores.pintar("██████", r) + "                             " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                                                 " + Colores.pintar("││", b) + "                    " + Colores.pintar("███████", r) + "                             " + Colores.pintar("│", b),
			Colores.pintar("└───────────────────────────────────────────────  ▼▼  ──────────────────────────────────────────────────────┘", b)
		};

		for (String linea : lineas) {
			System.out.println(linea);
		}
	}

	public static void zonaMontaña5() {
		String b = Colores.AZUL_CIELO;
		String c = Colores.AMARILLO + Colores.NEGRITA;
		String t = Colores.LIMA;
		String r = Colores.GRIS;

		String[] lineas = {
			Colores.pintar("┌────────────────────────────────────────────────────  ▲▲  ─────────────────────────────────────────────────┐", b),
			Colores.pintar("│", b) + "                                                      " + Colores.pintar("││", b) + "                                  " + Colores.pintar("█", t) + "                " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                                        " + Colores.pintar("█", t) + "             " + Colores.pintar("││", b) + "                                 " + Colores.pintar("███", t) + "               " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                 " + Colores.pintar("████", r) + "                  " + Colores.pintar("███", t) + "           " + Colores.pintar("Norte", c) + "                              " + Colores.pintar("█████", t) + "              " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                " + Colores.pintar("█████", r) + "                 " + Colores.pintar("█████", t) + "                                               " + Colores.pintar("█", t) + "                " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                " + Colores.pintar("█████", r) + "                " + Colores.pintar("███████", t) + "                           " + Colores.pintar("█████", r) + "                               " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                                        " + Colores.pintar("█", t) + "                             " + Colores.pintar("██████", r) + "                               " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                                                                     " + Colores.pintar("███████", r) + "                  " + Colores.pintar("█████████████", r) + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                                                                     " + Colores.pintar("██████", r) + "                   " + Colores.pintar("█████████████", r) + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                                                                                              " + Colores.pintar("█████████████", r) + Colores.pintar("│", b),
			Colores.pintar("│", b) + "       " + Colores.pintar("█", t) + "                                                                                          " + Colores.pintar("█████████", r) + Colores.pintar("│", b),
			Colores.pintar("│", b) + "      " + Colores.pintar("███", t) + "                                           " + Colores.pintar("██", r) + "                                                " + Colores.pintar("█████", r) + Colores.pintar("│", b),
			Colores.pintar("│", b) + "     " + Colores.pintar("█████", t) + "                   " + Colores.pintar("███", r) + "                    " + Colores.pintar("██", r) + "                                                     " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "    " + Colores.pintar("███████", t) + "                  " + Colores.pintar("███", r) + "                                                                           " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "       " + Colores.pintar("█", t) + "                                                                                                   " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                                                                                         " + Colores.pintar("█", t) + "                 " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                                                  " + Colores.pintar("█", t) + "                                     " + Colores.pintar("███", t) + "                " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                                                 " + Colores.pintar("███", t) + "                                   " + Colores.pintar("█████", t) + "               " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                                                " + Colores.pintar("█████", t) + "                                 " + Colores.pintar("███████", t) + "              " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "               " + Colores.pintar("█", t) + "                               " + Colores.pintar("███████", t) + "                                   " + Colores.pintar("█", t) + "                 " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "              " + Colores.pintar("███", t) + "                                 " + Colores.pintar("█", t) + "                                                        " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "             " + Colores.pintar("█████", t) + "                                " + Colores.pintar("█", t) + "                                                        " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "               " + Colores.pintar("█", t) + "                                                        " + Colores.pintar("██████", r) + "                             " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                                                                       " + Colores.pintar("███████", r) + "                             " + Colores.pintar("│", b),
			Colores.pintar("└───────────────────────────────────────────────────────────────────────────────────────────────────────────┘", b)
		};

		for (String linea : lineas) {
			System.out.println(linea);
		}
	}

	public static void zonaMontaña6() {
		String b = Colores.AZUL_CIELO;
		String c = Colores.AMARILLO + Colores.NEGRITA;
		String t = Colores.LIMA;
		String r = Colores.GRIS;

		String[] lineas = {
			Colores.pintar("┌────────────────────────────────────────────────────  ▲▲  ─────────────────────────────────────────────────┐", b),
			Colores.pintar("│", b) + Colores.pintar("█████████████", r) + "                                         " + Colores.pintar("││", b) + "                                  " + Colores.pintar("█", t) + "                " + Colores.pintar("│", b),
			Colores.pintar("│", b) + Colores.pintar("█████████████", r) + "                                         " + Colores.pintar("││", b) + "                                 " + Colores.pintar("███", t) + "               " + Colores.pintar("│", b),
			Colores.pintar("│", b) + Colores.pintar("█████████████", r) + "                                        " + Colores.pintar("Norte", c) + "                              " + Colores.pintar("█████", t) + "              " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "    " + Colores.pintar("█████████", r) + "                                                                             " + Colores.pintar("█", t) + "                " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "        " + Colores.pintar("█████", r) + "               " + Colores.pintar("█", t) + "                " + Colores.pintar("█████", r) + "                                                         " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                           " + Colores.pintar("███", t) + "              " + Colores.pintar("██████", r) + "                                                         " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                          " + Colores.pintar("█████", t) + "            " + Colores.pintar("███████", r) + "                                                         " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                         " + Colores.pintar("███████", t) + "           " + Colores.pintar("██████", r) + "                                  " + Colores.pintar("████", r) + "                    " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                            " + Colores.pintar("█", t) + "                                                     " + Colores.pintar("█████", r) + "                     ",
			Colores.pintar("│", b) + "       " + Colores.pintar("█", t) + "                    " + Colores.pintar("█", t) + "                                                     " + Colores.pintar("█████", r) + "                 " + Colores.pintar("───►", b),
			Colores.pintar("│", b) + "      " + Colores.pintar("███", t) + "                                           " + Colores.pintar("██", r) + "                                              " + Colores.pintar("Este", c) + Colores.pintar("───►", b),
			Colores.pintar("│", b) + "     " + Colores.pintar("█████", t) + "                   " + Colores.pintar("███", r) + "                    " + Colores.pintar("██", r) + "           " + Colores.pintar("█", t) + "                                          ",
			Colores.pintar("│", b) + "    " + Colores.pintar("███████", t) + "                  " + Colores.pintar("███", r) + "                                " + Colores.pintar("███", t) + "                                        " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "       " + Colores.pintar("█", t) + "                                                       " + Colores.pintar("█████", t) + "                                       " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                                                              " + Colores.pintar("███████", t) + "                    " + Colores.pintar("█", t) + "                 " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                                                                 " + Colores.pintar("█", t) + "                      " + Colores.pintar("███", t) + "                " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                                                                                       " + Colores.pintar("█████", t) + "               " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                                                                                      " + Colores.pintar("███████", t) + "              " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "               " + Colores.pintar("█", t) + "                                                                         " + Colores.pintar("█", t) + "                 " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "              " + Colores.pintar("███", t) + "                                                                                          " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "             " + Colores.pintar("█████", t) + "                                     " + Colores.pintar("Sur", c) + "                                                 " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "               " + Colores.pintar("█", t) + "                                       " + Colores.pintar("││", b) + "               " + Colores.pintar("██████", r) + "                             " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                                                       " + Colores.pintar("││", b) + "              " + Colores.pintar("███████", r) + "                             " + Colores.pintar("│", b),
			Colores.pintar("└─────────────────────────────────────────────────────  ▼▼ ─────────────────────────────────────────────────┘", b)
		};

		for (String linea : lineas) {
			System.out.println(linea);
		}
	}

	public static void zonaMontaña7() {
		String b = Colores.AZUL_CIELO;
		String c = Colores.AMARILLO + Colores.NEGRITA;
		String t = Colores.LIMA;
		String r = Colores.GRIS;

		String[] lineas = {
			Colores.pintar("┌────────────────────────────────────────────────────  ▲▲  ─────────────────────────────────────────────────┐", b),
			Colores.pintar("│", b) + Colores.pintar("█████████████", r) + "                                         " + Colores.pintar("││", b) + "                                                   " + Colores.pintar("│", b),
			Colores.pintar("│", b) + Colores.pintar("█████████████", r) + "                                         " + Colores.pintar("││", b) + "                                                   " + Colores.pintar("│", b),
			Colores.pintar("│", b) + Colores.pintar("█████████████", r) + "                                        " + Colores.pintar("Norte", c) + "                                " + Colores.pintar("█", t) + "                " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "    " + Colores.pintar("█████████", r) + "                                                                " + Colores.pintar("█", t) + "           " + Colores.pintar("███", t) + "               " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "        " + Colores.pintar("█████", r) + "                                                               " + Colores.pintar("███", t) + "         " + Colores.pintar("█████", t) + "              " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                               " + Colores.pintar("████", r) + "                                        " + Colores.pintar("█████", t) + "          " + Colores.pintar("█", t) + "                " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                              " + Colores.pintar("█████", r) + "                                       " + Colores.pintar("███████", t) + "                          " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                              " + Colores.pintar("█████", r) + "                                          " + Colores.pintar("█", t) + "                             " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                                                                                                            ",
			Colores.pintar("│", b) + "         " + Colores.pintar("█", t) + "                                                                                              " + Colores.pintar("───►", b),
			Colores.pintar("│", b) + "        " + Colores.pintar("███", t) + "                                         " + Colores.pintar("██", r) + "                                              " + Colores.pintar("Este", c) + Colores.pintar("───►", b),
			Colores.pintar("│", b) + "       " + Colores.pintar("█████", t) + "                 " + Colores.pintar("███", r) + "                    " + Colores.pintar("██", r) + "           " + Colores.pintar("█", t) + "                                          ",
			Colores.pintar("│", b) + "      " + Colores.pintar("███████", t) + "                " + Colores.pintar("███", r) + "                                " + Colores.pintar("███", t) + "                                        " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "         " + Colores.pintar("█", t) + "                                                     " + Colores.pintar("█████", t) + "                                       " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "         " + Colores.pintar("█", t) + "                                                    " + Colores.pintar("███████", t) + "                                      " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                                                  " + Colores.pintar("█", t) + "              " + Colores.pintar("█", t) + "                                         " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                                                 " + Colores.pintar("███", t) + "                                        " + Colores.pintar("█████", r) + "          " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                                                " + Colores.pintar("█████", t) + "                                      " + Colores.pintar("██████", r) + "          " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "               " + Colores.pintar("█", t) + "                               " + Colores.pintar("███████", t) + "                                    " + Colores.pintar("███████", r) + "          " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "              " + Colores.pintar("███", t) + "                                 " + Colores.pintar("█", t) + "                                       " + Colores.pintar("██████", r) + "           " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "             " + Colores.pintar("█████", t) + "                                                                                         " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "               " + Colores.pintar("█", t) + "                                                        " + Colores.pintar("██████", r) + "                             " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                                                                       " + Colores.pintar("███████", r) + "                             " + Colores.pintar("│", b),
			Colores.pintar("└───────────────────────────────────────────────────────────────────────────────────────────────────────────┘", b)
		};

		for (String linea : lineas) {
			System.out.println(linea);
		}
	}

	public static void zonaMontaña8() {
		String b = Colores.AZUL_CIELO;
		String c = Colores.AMARILLO + Colores.NEGRITA;
		String t = Colores.LIMA;
		String r = Colores.GRIS;

		String[] lineas = {
			Colores.pintar("┌───────────────────────────────────────────────────────────────────────────────────────────────────────────┐", b),
			Colores.pintar("│", b) + Colores.pintar("█████████████", r) + "                                                                                         " + Colores.pintar("█████", r) + Colores.pintar("│", b),
			Colores.pintar("│", b) + Colores.pintar("█████████████", r) + "                                                                                        " + Colores.pintar("██████", r) + Colores.pintar("│", b),
			Colores.pintar("│", b) + Colores.pintar("█████████████", r) + "                                                                                       " + Colores.pintar("███████", r) + Colores.pintar("│", b),
			Colores.pintar("│", b) + "    " + Colores.pintar("█████████", r) + "                  " + Colores.pintar("█", t) + "                                                                    " + Colores.pintar("██████", r) + " " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "        " + Colores.pintar("█████", r) + "                 " + Colores.pintar("███", t) + "                                            " + Colores.pintar("████", r) + "                          " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                             " + Colores.pintar("█████", t) + "                                          " + Colores.pintar("█████", r) + "                          " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                            " + Colores.pintar("███████", t) + "                                         " + Colores.pintar("█████", r) + "                          " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                               " + Colores.pintar("█", t) + "                                                                           " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                                                                                                            ",
			Colores.pintar("│", b) + "           " + Colores.pintar("█", t) + "                                                                                            " + Colores.pintar("───►", b),
			Colores.pintar("│", b) + "          " + Colores.pintar("███", t) + "                                       " + Colores.pintar("██", r) + "               " + Colores.pintar("█", t) + "                              " + Colores.pintar("Este", c) + Colores.pintar("───►", b),
			Colores.pintar("│", b) + "         " + Colores.pintar("█████", t) + "               " + Colores.pintar("███", r) + "                    " + Colores.pintar("██", r) + "              " + Colores.pintar("███", t) + "                                     ",
			Colores.pintar("│", b) + "        " + Colores.pintar("███████", t) + "              " + Colores.pintar("███", r) + "                                   " + Colores.pintar("█████", t) + "                                   " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "           " + Colores.pintar("█", t) + "                                                      " + Colores.pintar("███████", t) + "                                  " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                                                                     " + Colores.pintar("█", t) + "                                     " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                                                                     " + Colores.pintar("█", t) + "                                     " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                                                                                                           " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                                                 " + Colores.pintar("█", t) + "                                                    " + Colores.pintar("█", t) + "    " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "               " + Colores.pintar("█", t) + "                                " + Colores.pintar("███", t) + "                                                  " + Colores.pintar("███", t) + "   " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "              " + Colores.pintar("███", t) + "                              " + Colores.pintar("█████", t) + "                                                " + Colores.pintar("█████", t) + "  " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "             " + Colores.pintar("█████", t) + "                            " + Colores.pintar("███████", t) + "                                                 " + Colores.pintar("█", t) + "    " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "               " + Colores.pintar("█", t) + "                                 " + Colores.pintar("█", t) + "                      " + Colores.pintar("██████", r) + "                             " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                                                                       " + Colores.pintar("███████", r) + "                             " + Colores.pintar("│", b),
			Colores.pintar("└───────────────────────────────────────────────────────────────────────────────────────────────────────────┘", b)
		};

		for (String linea : lineas) {
			System.out.println(linea);
		}
	}

	public static void zonaMontaña9() {
		String b = Colores.AZUL_CIELO;
		String c = Colores.AMARILLO + Colores.NEGRITA;
		String t = Colores.LIMA;
		String r = Colores.GRIS;

		String[] lineas = {
			Colores.pintar("┌───────────────────────────────────────────────────────────────────────────────────────────────────────────┐", b),
			Colores.pintar("│", b) + "                                                                                                      " + Colores.pintar("█████", r) + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                                                                                                     " + Colores.pintar("██████", r) + Colores.pintar("│", b),
			Colores.pintar("│", b) + "        " + Colores.pintar("█", t) + "                                               " + Colores.pintar("███", r) + "                                         " + Colores.pintar("███████", r) + Colores.pintar("│", b),
			Colores.pintar("│", b) + "       " + Colores.pintar("███", t) + "                     " + Colores.pintar("█", t) + "                        " + Colores.pintar("███", r) + "                                         " + Colores.pintar("██████", r) + " " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "      " + Colores.pintar("█████", t) + "                   " + Colores.pintar("███", t) + "                                            " + Colores.pintar("████", r) + "                          " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "     " + Colores.pintar("███████", t) + "                 " + Colores.pintar("█████", t) + "                                          " + Colores.pintar("█████", r) + "                          " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "        " + Colores.pintar("█", t) + "                   " + Colores.pintar("███████", t) + "                                         " + Colores.pintar("█████", r) + "                          " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                               " + Colores.pintar("█", t) + "                                                                           " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                                                                                                           " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                                                                                          " + Colores.pintar("█████████████", r) + "    " + Colores.pintar("│", b),
			"                                                     " + Colores.pintar("██", r) + "               " + Colores.pintar("█", t) + "                    " + Colores.pintar("█████████████", r) + "    " + Colores.pintar("│", b),
			Colores.pintar("◄───", b) + "                                                 " + Colores.pintar("██", r) + "              " + Colores.pintar("███", t) + "                   " + Colores.pintar("█████████████", r) + "    " + Colores.pintar("│", b),
			Colores.pintar("◄───", b) + " " + Colores.pintar("Oeste", c) + "                 " + Colores.pintar("██████", r) + "                                   " + Colores.pintar("█████", t) + "                      " + Colores.pintar("█████████", r) + "    " + Colores.pintar("│", b),
			"                          " + Colores.pintar("███████", r) + "                                  " + Colores.pintar("███████", t) + "                         " + Colores.pintar("█████", r) + "    " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                                                                     " + Colores.pintar("█", t) + "                                     " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                                                                     " + Colores.pintar("█", t) + "                                     " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                                                                                                           " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                                                 " + Colores.pintar("█", t) + "                                                    " + Colores.pintar("█", t) + "    " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "               " + Colores.pintar("█", t) + "                                " + Colores.pintar("███", t) + "                                                  " + Colores.pintar("███", t) + "   " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "              " + Colores.pintar("███", t) + "                              " + Colores.pintar("█████", t) + "                                                " + Colores.pintar("█████", t) + "  " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "             " + Colores.pintar("█████", t) + "                            " + Colores.pintar("███████", t) + "                                                 " + Colores.pintar("█", t) + "    " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "               " + Colores.pintar("█", t) + "                                 " + Colores.pintar("█", t) + "                                                         " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                                                                                                           " + Colores.pintar("│", b),
			Colores.pintar("└───────────────────────────────────────────────────────────────────────────────────────────────────────────┘", b)
		};

		for (String linea : lineas) {
			System.out.println(linea);
		}
	}

	public static void zonaMontaña10() {
		String b = Colores.AZUL_CIELO;
		String c = Colores.AMARILLO + Colores.NEGRITA;
		String t = Colores.LIMA;
		String r = Colores.GRIS;

		String[] lineas = {
			Colores.pintar("┌───────────────────────────────────────────────────────────────────────────────────────────────────────────┐", b),
			Colores.pintar("│", b) + "                                                                                                      " + Colores.pintar("█████", r) + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                  " + Colores.pintar("████", r) + "                                                                               " + Colores.pintar("██████", r) + Colores.pintar("│", b),
			Colores.pintar("│", b) + "        " + Colores.pintar("█", t) + "        " + Colores.pintar("█████", r) + "                                  " + Colores.pintar("███", r) + "                                         " + Colores.pintar("███████", r) + Colores.pintar("│", b),
			Colores.pintar("│", b) + "       " + Colores.pintar("███", t) + "       " + Colores.pintar("█████", r) + "         " + Colores.pintar("█", t) + "                        " + Colores.pintar("███", r) + "                                         " + Colores.pintar("██████", r) + " " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "      " + Colores.pintar("█████", t) + "                   " + Colores.pintar("███", t) + "                                                                          " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "     " + Colores.pintar("███████", t) + "                 " + Colores.pintar("█████", t) + "                                                                         " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "        " + Colores.pintar("█", t) + "                   " + Colores.pintar("███████", t) + "                                                                        " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                               " + Colores.pintar("█", t) + "                                                                           " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                                                               " + Colores.pintar("█████████████", r) + "                               " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                                                     " + Colores.pintar("██", r) + "        " + Colores.pintar("█████████████", r) + "                               " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                                                     " + Colores.pintar("██", r) + "        " + Colores.pintar("█████████████", r) + "                               " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                           " + Colores.pintar("██████", r) + "                                  " + Colores.pintar("█████████", r) + "                               " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                          " + Colores.pintar("███████", r) + "                                      " + Colores.pintar("█████", r) + "                               " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                                                                                                           " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                                                                     " + Colores.pintar("█", t) + "                                     " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                                                                    " + Colores.pintar("███", t) + "                                    " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                                                 " + Colores.pintar("█", t) + "                 " + Colores.pintar("█████", t) + "                   " + Colores.pintar("█", t) + "                " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "               " + Colores.pintar("█", t) + "                                " + Colores.pintar("███", t) + "               " + Colores.pintar("███████", t) + "                 " + Colores.pintar("███", t) + "               " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "              " + Colores.pintar("███", t) + "                              " + Colores.pintar("█████", t) + "                 " + Colores.pintar("█", t) + "                    " + Colores.pintar("█████", t) + "              " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "             " + Colores.pintar("█████", t) + "                            " + Colores.pintar("███████", t) + "                                        " + Colores.pintar("█", t) + "                " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "               " + Colores.pintar("█", t) + "                                 " + Colores.pintar("█", t) + "                       " + Colores.pintar("Sur", c) + "                               " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                                                                         " + Colores.pintar("││", b) + "                                " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                                                                         " + Colores.pintar("││", b) + "                                " + Colores.pintar("│", b),
			Colores.pintar("└────────────────────────────────────────────────────────────────────────  ▼▼  ─────────────────────────────┘", b)
		};

		for (String linea : lineas) {
			System.out.println(linea);
		}
	}
		public static void zonaMontaña11() {
			String b = Colores.AZUL_CIELO; // Bordes y flechas
			String c = Colores.AMARILLO + Colores.NEGRITA; // Puntos cardinales
			String t = Colores.LIMA; // Árboles / pinos / vegetación
			String r = Colores.GRIS; // Rocas / formaciones

			String[] lineas = {
				Colores.pintar("┌───────────────────────────────────────────────────────────────────────────────────────────────────────────┐", b),
				Colores.pintar("│", b) + "                                                                                                      " + Colores.pintar("█████", r) + Colores.pintar("│", b),
				Colores.pintar("│", b) + "                  " + Colores.pintar("████", r) + "                                                                               " + Colores.pintar("██████", r) + Colores.pintar("│", b),
				Colores.pintar("│", b) + "        " + Colores.pintar("█", t) + "        " + Colores.pintar("█████", r) + "                                  " + Colores.pintar("███", r) + "                                         " + Colores.pintar("███████", r) + Colores.pintar("│", b),
				Colores.pintar("│", b) + "       " + Colores.pintar("███", t) + "       " + Colores.pintar("█████", r) + "         " + Colores.pintar("█", t) + "                " + Colores.pintar("█", t) + "       " + Colores.pintar("███", r) + "                                         " + Colores.pintar("██████", r) + " " + Colores.pintar("│", b),
				Colores.pintar("│", b) + "      " + Colores.pintar("█████", t) + "                   " + Colores.pintar("███", t) + "              " + Colores.pintar("███", t) + "                                                         " + Colores.pintar("│", b),
				Colores.pintar("│", b) + "     " + Colores.pintar("███████", t) + "                 " + Colores.pintar("█████", t) + "            " + Colores.pintar("█████", t) + "                                                        " + Colores.pintar("│", b),
				Colores.pintar("│", b) + "        " + Colores.pintar("█", t) + "                   " + Colores.pintar("███████", t) + "          " + Colores.pintar("███████", t) + "                                                       " + Colores.pintar("│", b),
				Colores.pintar("│", b) + "                               " + Colores.pintar("█", t) + "                " + Colores.pintar("█", t) + "                                                          " + Colores.pintar("│", b),
				Colores.pintar("│", b) + "                                                               " + Colores.pintar("█████████████", r) + "                               " + Colores.pintar("│", b),
				Colores.pintar("│", b) + "                                                               " + Colores.pintar("█████████████", r) + "                               " + Colores.pintar("│", b),
				"                                                     " + Colores.pintar("██", r) + "         " + Colores.pintar("█████████████", r) + "                                ",
				Colores.pintar("◄───", b) + "                                                 " + Colores.pintar("██", r) + "             " + Colores.pintar("█████████", r) + "                          " + Colores.pintar("─────►", b),
				Colores.pintar("◄───", b) + " " + Colores.pintar("Oeste", c) + "                 " + Colores.pintar("██████", r) + "                                       " + Colores.pintar("█████", r) + "                      " + Colores.pintar("Este", c) + Colores.pintar("─────►", b),
				"                          " + Colores.pintar("███████", r) + "                                                        " + Colores.pintar("█", t) + "                   ",
				Colores.pintar("│", b) + "                                                                                       " + Colores.pintar("███", t) + "                 " + Colores.pintar("│", b),
				Colores.pintar("│", b) + "                                                                                      " + Colores.pintar("█████", t) + "                " + Colores.pintar("│", b),
				Colores.pintar("│", b) + "                                                                                     " + Colores.pintar("███████", t) + "               " + Colores.pintar("│", b),
				Colores.pintar("│", b) + "                                                                                        " + Colores.pintar("█", t) + "             " + Colores.pintar("█", t) + "    " + Colores.pintar("│", b),
				Colores.pintar("│", b) + "               " + Colores.pintar("█", t) + "                                                                        " + Colores.pintar("█", t) + "            " + Colores.pintar("███", t) + "   " + Colores.pintar("│", b),
				Colores.pintar("│", b) + "              " + Colores.pintar("███", t) + "                                                                                   " + Colores.pintar("█████", t) + "  " + Colores.pintar("│", b),
				Colores.pintar("│", b) + "             " + Colores.pintar("█████", t) + "                                                                                    " + Colores.pintar("█", t) + "    " + Colores.pintar("│", b),
				Colores.pintar("│", b) + "               " + Colores.pintar("█", t) + "                                 " + Colores.pintar("││", b) + "                                                        " + Colores.pintar("│", b),
				Colores.pintar("│", b) + "                                                 " + Colores.pintar("││", b) + "                                                        " + Colores.pintar("│", b),
				Colores.pintar("└─────────────────────────────────────────────    ▼▼    ────────────────────────────────────────────────────┘", b)
			};

			for (String linea : lineas) {
				System.out.println(linea);
			}
		}

		public static void zonaMontaña12() {
			String b = Colores.AZUL_CIELO;
			String c = Colores.AMARILLO + Colores.NEGRITA;
			String t = Colores.LIMA;
			String r = Colores.GRIS;

			String[] lineas = {
				Colores.pintar("┌──────────────────────────────────────────────   ▲▲   ─────────────────────────────────────────────────────┐", b),
				Colores.pintar("│", b) + "                                                 " + Colores.pintar("││", b) + "                                                   " + Colores.pintar("█████", r) + Colores.pintar("│", b),
				Colores.pintar("│", b) + "                  " + Colores.pintar("████", r) + "                           " + Colores.pintar("││", b) + "                       " + Colores.pintar("█████████████", r) + "              " + Colores.pintar("██████", r) + Colores.pintar("│", b),
				Colores.pintar("│", b) + "        " + Colores.pintar("█", t) + "        " + Colores.pintar("█████", r) + "                          " + Colores.pintar("Norte", c) + "   " + Colores.pintar("███", r) + "               " + Colores.pintar("█████████████", r) + "             " + Colores.pintar("███████", r) + Colores.pintar("│", b),
				Colores.pintar("│", b) + "       " + Colores.pintar("███", t) + "       " + Colores.pintar("█████", r) + "                                  " + Colores.pintar("███", r) + "               " + Colores.pintar("█████████████", r) + "             " + Colores.pintar("██████", r) + " " + Colores.pintar("│", b),
				Colores.pintar("│", b) + "      " + Colores.pintar("█████", t) + "                                                                   " + Colores.pintar("█████████", r) + "                    " + Colores.pintar("│", b),
				Colores.pintar("│", b) + "     " + Colores.pintar("███████", t) + "                                                                      " + Colores.pintar("█████", r) + "                    " + Colores.pintar("│", b),
				Colores.pintar("│", b) + "        " + Colores.pintar("█", t) + "                                                                                                  " + Colores.pintar("│", b),
				Colores.pintar("│", b) + "                                                                                                           " + Colores.pintar("│", b),
				Colores.pintar("│", b) + "                                         " + Colores.pintar("██", r) + "                                                                " + Colores.pintar("│", b),
				Colores.pintar("│", b) + "                         " + Colores.pintar("██████", r) + "          " + Colores.pintar("██", r) + "                   " + Colores.pintar("█", t) + "                                            " + Colores.pintar("│", b),
				"                         " + Colores.pintar("███████", r) + "                              " + Colores.pintar("███", t) + "                                            ",
				Colores.pintar("◄───", b) + "                                                         " + Colores.pintar("█████", t) + "                                     " + Colores.pintar("─────►", b),
				Colores.pintar("◄───", b) + " " + Colores.pintar("Oeste", c) + "                                                  " + Colores.pintar("███████", t) + "                                " + Colores.pintar("Este", c) + Colores.pintar("─────►", b),
				"                                                               " + Colores.pintar("█", t) + "                         " + Colores.pintar("█", t) + "                   ",
				Colores.pintar("│", b) + "                                                 " + Colores.pintar("█", t) + "                                     " + Colores.pintar("███", t) + "                 " + Colores.pintar("│", b),
				Colores.pintar("│", b) + "                                                " + Colores.pintar("███", t) + "                                   " + Colores.pintar("█████", t) + "                " + Colores.pintar("│", b),
				Colores.pintar("│", b) + "                                               " + Colores.pintar("█████", t) + "                                 " + Colores.pintar("███████", t) + "               " + Colores.pintar("│", b),
				Colores.pintar("│", b) + "                                              " + Colores.pintar("███████", t) + "                                   " + Colores.pintar("█", t) + "             " + Colores.pintar("█", t) + "    " + Colores.pintar("│", b),
				Colores.pintar("│", b) + "               " + Colores.pintar("█", t) + "                                 " + Colores.pintar("█", t) + "                                      " + Colores.pintar("█", t) + "            " + Colores.pintar("███", t) + "   " + Colores.pintar("│", b),
				Colores.pintar("│", b) + "              " + Colores.pintar("███", t) + "                                                                                   " + Colores.pintar("█████", t) + "  " + Colores.pintar("│", b),
				Colores.pintar("│", b) + "             " + Colores.pintar("█████", t) + "                                                                                    " + Colores.pintar("█", t) + "    " + Colores.pintar("│", b),
				Colores.pintar("│", b) + "               " + Colores.pintar("█", t) + "                                                                                           " + Colores.pintar("│", b),
				Colores.pintar("│", b) + "                                                                                                           " + Colores.pintar("│", b),
				Colores.pintar("└───────────────────────────────────────────────────────────────────────────────────────────────────────────┘", b)
			};

			for (String linea : lineas) {
				System.out.println(linea);
			}
		}

		public static void zonaMontaña13() {
			String b = Colores.AZUL_CIELO;
			String c = Colores.AMARILLO + Colores.NEGRITA;
			String t = Colores.LIMA;
			String r = Colores.GRIS;

			String[] lineas = {
				Colores.pintar("┌──────────────────────────────────────────────   ▲▲   ─────────────────────────────────────────────────────┐", b),
				Colores.pintar("│", b) + "                                                 " + Colores.pintar("││", b) + "                                                   " + Colores.pintar("█████", r) + Colores.pintar("│", b),
				Colores.pintar("│", b) + "                  " + Colores.pintar("████", r) + "                           " + Colores.pintar("││", b) + "                       " + Colores.pintar("█████████████", r) + "              " + Colores.pintar("██████", r) + Colores.pintar("│", b),
				Colores.pintar("│", b) + "        " + Colores.pintar("█", t) + "        " + Colores.pintar("█████", r) + "                          " + Colores.pintar("Norte", c) + "   " + Colores.pintar("███", r) + "               " + Colores.pintar("█████████████", r) + "             " + Colores.pintar("███████", r) + Colores.pintar("│", b),
				Colores.pintar("│", b) + "       " + Colores.pintar("███", t) + "       " + Colores.pintar("█████", r) + "                                  " + Colores.pintar("███", r) + "               " + Colores.pintar("█████████████", r) + "             " + Colores.pintar("██████", r) + " " + Colores.pintar("│", b),
				Colores.pintar("│", b) + "      " + Colores.pintar("█████", t) + "                                                                   " + Colores.pintar("█████████", r) + "                    " + Colores.pintar("│", b),
				Colores.pintar("│", b) + "     " + Colores.pintar("███████", t) + "                                                                      " + Colores.pintar("█████", r) + "                    " + Colores.pintar("│", b),
				Colores.pintar("│", b) + "        " + Colores.pintar("█", t) + "                                                                                                  " + Colores.pintar("│", b),
				Colores.pintar("│", b) + "                                                                                                           " + Colores.pintar("│", b),
				Colores.pintar("│", b) + "                                         " + Colores.pintar("██", r) + "                                                                " + Colores.pintar("│", b),
				Colores.pintar("│", b) + "                         " + Colores.pintar("██████", r) + "          " + Colores.pintar("██", r) + "                   " + Colores.pintar("█", t) + "                                            " + Colores.pintar("│", b),
				"                         " + Colores.pintar("███████", r) + "                              " + Colores.pintar("███", t) + "                                           " + Colores.pintar("│", b),
				Colores.pintar("◄───", b) + "                                                         " + Colores.pintar("█████", t) + "                                          " + Colores.pintar("│", b),
				Colores.pintar("◄───", b) + " " + Colores.pintar("Oeste", c) + "                                                  " + Colores.pintar("███████", t) + "                                         " + Colores.pintar("│", b),
				"                                                               " + Colores.pintar("█", t) + "                         " + Colores.pintar("█", t) + "                  " + Colores.pintar("│", b),
				Colores.pintar("│", b) + "                                                 " + Colores.pintar("█", t) + "                                     " + Colores.pintar("███", t) + "                 " + Colores.pintar("│", b),
				Colores.pintar("│", b) + "                                                " + Colores.pintar("███", t) + "                                   " + Colores.pintar("█████", t) + "                " + Colores.pintar("│", b),
				Colores.pintar("│", b) + "                                               " + Colores.pintar("█████", t) + "                                 " + Colores.pintar("███████", t) + "               " + Colores.pintar("│", b),
				Colores.pintar("│", b) + "                                              " + Colores.pintar("███████", t) + "                                   " + Colores.pintar("█", t) + "             " + Colores.pintar("█", t) + "    " + Colores.pintar("│", b),
				Colores.pintar("│", b) + "               " + Colores.pintar("█", t) + "                                 " + Colores.pintar("█", t) + "                                      " + Colores.pintar("█", t) + "            " + Colores.pintar("███", t) + "   " + Colores.pintar("│", b),
				Colores.pintar("│", b) + "              " + Colores.pintar("███", t) + "                                                                                   " + Colores.pintar("█████", t) + "  " + Colores.pintar("│", b),
				Colores.pintar("│", b) + "             " + Colores.pintar("█████", t) + "                                                                                    " + Colores.pintar("█", t) + "    " + Colores.pintar("│", b),
				Colores.pintar("│", b) + "               " + Colores.pintar("█", t) + "                                                                                           " + Colores.pintar("│", b),
				Colores.pintar("│", b) + "                                                                                                           " + Colores.pintar("│", b),
				Colores.pintar("└───────────────────────────────────────────────────────────────────────────────────────────────────────────┘", b)
			};

			for (String linea : lineas) {
				System.out.println(linea);
			}
		}

		public static void zonaMontaña14() {
			String b = Colores.AZUL_CIELO;
			String c = Colores.AMARILLO + Colores.NEGRITA;
			String t = Colores.LIMA;
			String r = Colores.GRIS;

			String[] lineas = {
				Colores.pintar("┌───────────────────────────────────────────────────────────────────────────────────────────────────────────┐", b),
				Colores.pintar("│", b) + "                                                                                                      " + Colores.pintar("█████", r) + Colores.pintar("│", b),
				Colores.pintar("│", b) + "                  " + Colores.pintar("████", r) + "                                                                               " + Colores.pintar("██████", r) + Colores.pintar("│", b),
				Colores.pintar("│", b) + "        " + Colores.pintar("█", t) + "        " + Colores.pintar("█████", r) + "                                  " + Colores.pintar("███", r) + "                                         " + Colores.pintar("███████", r) + Colores.pintar("│", b),
				Colores.pintar("│", b) + "       " + Colores.pintar("███", t) + "       " + Colores.pintar("█████", r) + "                                  " + Colores.pintar("███", r) + "                   " + Colores.pintar("█", t) + "                     " + Colores.pintar("██████", r) + " " + Colores.pintar("│", b),
				Colores.pintar("│", b) + "      " + Colores.pintar("█████", t) + "                                                                  " + Colores.pintar("███", t) + "                           " + Colores.pintar("│", b),
				Colores.pintar("│", b) + "     " + Colores.pintar("███████", t) + "                      " + Colores.pintar("██████", r) + "                                    " + Colores.pintar("█████", t) + "                          " + Colores.pintar("│", b),
				Colores.pintar("│", b) + "        " + Colores.pintar("█", t) + "                        " + Colores.pintar("███████", r) + "                                   " + Colores.pintar("███████", t) + "                         " + Colores.pintar("│", b),
				Colores.pintar("│", b) + "                                                                              " + Colores.pintar("█", t) + "                            " + Colores.pintar("│", b),
				Colores.pintar("│", b) + "                                         " + Colores.pintar("██", r) + "                                                                " + Colores.pintar("│", b),
				Colores.pintar("│", b) + "                                         " + Colores.pintar("██", r) + "                                     " + Colores.pintar("█", t) + "                          " + Colores.pintar("│", b),
				"                                                                                " + Colores.pintar("███", t) + "                         " + Colores.pintar("│", b),
				Colores.pintar("◄───", b) + "                                                                           " + Colores.pintar("█████", t) + "                        " + Colores.pintar("│", b),
				Colores.pintar("◄───", b) + " " + Colores.pintar("Oeste", c) + "                        " + Colores.pintar("█", t) + "                                              " + Colores.pintar("█", t) + "                          " + Colores.pintar("│", b),
				"                                 " + Colores.pintar("███", t) + "                                                     " + Colores.pintar("█", t) + "                  " + Colores.pintar("│", b),
				Colores.pintar("│", b) + "                               " + Colores.pintar("█████", t) + "                                                   " + Colores.pintar("███", t) + "                 " + Colores.pintar("│", b),
				Colores.pintar("│", b) + "                              " + Colores.pintar("███████", t) + "                                                 " + Colores.pintar("█████", t) + "                " + Colores.pintar("│", b),
				Colores.pintar("│", b) + "                                 " + Colores.pintar("█", t) + "                                                   " + Colores.pintar("███████", t) + "               " + Colores.pintar("│", b),
				Colores.pintar("│", b) + "                                                                                        " + Colores.pintar("█", t) + "             " + Colores.pintar("█", t) + "    " + Colores.pintar("│", b),
				Colores.pintar("│", b) + Colores.pintar("█████████████", r) + "                                                                           " + Colores.pintar("█", t) + "            " + Colores.pintar("███", t) + "   " + Colores.pintar("│", b),
				Colores.pintar("│", b) + Colores.pintar("█████████████", r) + "                                         " + Colores.pintar("Sur", c) + "                                           " + Colores.pintar("█████", t) + "  " + Colores.pintar("│", b),
				Colores.pintar("│", b) + Colores.pintar("█████████████", r) + "                                                                                         " + Colores.pintar("█", t) + "    " + Colores.pintar("│", b),
				Colores.pintar("│", b) + "    " + Colores.pintar("█████████", r) + "                                        " + Colores.pintar("│ │", b) + "                                                   " + Colores.pintar("│", b),
				Colores.pintar("│", b) + "        " + Colores.pintar("█████", r) + "                                        " + Colores.pintar("│ │", b) + "                                                   " + Colores.pintar("│", b),
				Colores.pintar("└───────────────────────────────────────────────────  ▼ ▼    ───────────────────────────────────────────────┘", b)
			};

			for (String linea : lineas) {
				System.out.println(linea);
			}
		}
}