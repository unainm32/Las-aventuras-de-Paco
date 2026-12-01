package paco;

public class mapa {

	public void zonaMontaña() {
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
			Colores.pintar("│", b) + "                                          " + Colores.pintar("█", t) + "             " + Colores.pintar("████", r) + "                                              " + Colores.pintar("│", b),
			Colores.pintar("│", b) + Colores.pintar("◄────", b) + "                                                                                                 " + Colores.pintar("────►", b) + Colores.pintar("│", b),
			Colores.pintar("│", b) + Colores.pintar("◄──── ", b) + Colores.pintar("Oeste", c) + "                                                                                      " + Colores.pintar("Este", c) + Colores.pintar(" ────►", b) + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                                                                                                         " + Colores.pintar("│", b),
			Colores.pintar("│", b) + "                                            " + Colores.pintar("████", r) + "               " + Colores.pintar("███", t) + "                                       " + Colores.pintar("│", b),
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
			System.out.println(linea);
		}
	}
}