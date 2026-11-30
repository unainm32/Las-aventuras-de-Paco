package paco;

public class Colores {

    // --- RESET (Obligatorio al final) ---
    public static final String RESET = "\u001B[0m";

    // --- ESTILOS DE TEXTO ---
    public static final String NEGRITA = "\u001B[1m";
    public static final String CURSIVA = "\u001B[3m";
    public static final String SUBRAYADO = "\u001B[4m";
    public static final String TACHADO = "\u001B[9m";

    // --- COLORES ESTÁNDAR ---
    public static final String NEGRO = "\u001B[30m";
    public static final String ROJO = "\u001B[31m";     // error
    public static final String VERDE = "\u001B[32m";    // vida
    public static final String AMARILLO = "\u001B[33m"; // nivel
    public static final String AZUL = "\u001B[34m";     // tipo armadura
    public static final String MORADO = "\u001B[35m";   // clase
    public static final String CIAN = "\u001B[36m";     // armadura

    // --- COLORES BRILLANTES (Más vivos y llamativos) ---
    public static final String GRIS = "\u001B[90m";
    public static final String ROJO_BRILLANTE = "\u001B[91m";     // Fuerza
    public static final String VERDE_BRILLANTE = "\u001B[92m";    // Destreza
    public static final String AMARILLO_BRILLANTE = "\u001B[93m"; // Inteligencia
    public static final String AZUL_BRILLANTE = "\u001B[94m";     // Constitucion
    public static final String MAGENTA_BRILLANTE = "\u001B[95m";  // Carisma
    public static final String CIAN_BRILLANTE = "\u001B[96m";     // Sabiduria

    // --- PALETA MODERNA (RGB Personalizados) ---
    public static final String NARANJA = "\u001B[38;2;255;140;0m"; // Narracion
    public static final String CORAL = "\u001B[38;2;255;107;107m"; // Jugador
    public static final String ROSA_PASTEL = "\u001B[38;2;255;182;193m";
    public static final String FUCSIA = "\u001B[38;2;255;0;128m";
    public static final String LIMA = "\u001B[38;2;166;226;46m"; 
    public static final String MENTA = "\u001B[38;2;102;255;178m"; //Paco
    public static final String TURQUESA = "\u001B[38;2;64;224;208m";
    public static final String AZUL_CIELO = "\u001B[38;2;135;206;250m";
    public static final String INDIGO = "\u001B[38;2;111;66;193m";
    public static final String LAVANDA = "\u001B[38;2;181;126;220m"; // avisos (se ha añadido, se ha guardado...)
    public static final String DORADO = "\u001B[38;2;255;215;0m";
    public static final String SALMON = "\u001B[38;2;250;128;114m";

    private Colores() {
        // Evita crear instancias de Colores
    }

    // --- MÉTODO GENERAL (acepta 1 o varios estilos/colores) ---
    public static String pintar(String texto, String... codigos) {
        if (texto == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        if (codigos != null) {
            for (String codigo : codigos) {
                if (codigo != null) {
                    sb.append(codigo);
                }
            }
        }
        sb.append(texto).append(RESET);
        return sb.toString();
    }

    // --- ATAJOS RÁPIDOS ---
    public static String error(String texto) {
        return pintar(texto, ROJO, NEGRITA);
    }

    public static String vida(String texto) {
        return pintar(texto, VERDE);
    }

    public static String nivel(String texto) {
        return pintar(texto, AMARILLO);
    }

    public static String clase(String texto) {
        return pintar(texto, MORADO);
    }

    public static String armadura(String texto) {
        return pintar(texto, CIAN);
    }

    public static String dorado(String texto) {
        return pintar(texto, DORADO);
    }

    public static String naranja(String texto) {
        return pintar(texto, NARANJA);
    }
    
    

    public static String formatearFrase(String frase) {
        if (frase == null) {
            return "";
        }

        // (?i) ignora mayúsculas/minúsculas y $0 mantiene la palabra original tal como la escribiste
        frase = frase.replaceAll("(?i)\\bFuerza\\b", pintar("$0", ROJO_BRILLANTE));
        frase = frase.replaceAll("(?i)\\bDestreza\\b", pintar("$0", VERDE_BRILLANTE));
        frase = frase.replaceAll("(?i)\\bInteligencia\\b", pintar("$0", AMARILLO_BRILLANTE));
        frase = frase.replaceAll("(?i)\\bConstituci[oó]n\\b", pintar("$0", AZUL_BRILLANTE));
        frase = frase.replaceAll("(?i)\\bCarisma\\b", pintar("$0", MAGENTA_BRILLANTE));
        frase = frase.replaceAll("(?i)\\bSabidur[ií]a\\b", pintar("$0", CIAN_BRILLANTE));
        frase = frase.replaceAll("(?i)\\bVida\\b", pintar("$0", VERDE));
        frase = frase.replaceAll("(?i)\\bNivel\\b", pintar("$0", AMARILLO));
        frase = frase.replaceAll("(?i)\\bArmadura\\b", pintar("$0", CIAN));
        frase = frase.replaceAll("(?i)\\bArmaduras\\b", pintar("$0", CIAN));
        frase = frase.replaceAll("(?i)\\bClase\\b", pintar("$0", MORADO));
        frase = frase.replaceAll("(?i)\\bClases\\b", pintar("$0", MORADO));
        frase = frase.replaceAll("(?i)\\bPaco\\b", pintar("$0", MENTA, NEGRITA));

        return frase;
    }
    
    public static String formatearJugador(String frase, Personaje pers1) {
        String resultado = formatearFrase(frase);

        if (pers1 != null && pers1.getNombre() != null && !pers1.getNombre().isBlank()) {
            String nombreEscapado = java.util.regex.Pattern.quote(pers1.getNombre().trim());
            resultado = resultado.replaceAll("(?i)\\b" + nombreEscapado + "\\b", pintar("$0", CORAL, NEGRITA));
        }

        return resultado;
    }
    
    public static String porRareza(String texto, Rareza rareza) {
        if (texto == null) {
            return "";
        }
        if (rareza == null) {
            return texto;
        }
        switch (rareza) {
            case COMUN:
                return pintar(texto, GRIS);
            case RARO:
                return pintar(texto, AZUL_CIELO);
            case EPICO:
                return pintar(texto, FUCSIA);
            case LEGENDARIO:
                return pintar(texto, DORADO, NEGRITA);
            default:
                return texto;
        }
    }

    public static String item(Item item) {
        if (item == null) {
            return "";
        }
        return porRareza(item.getNombre(), item.getRareza());
    }
}
