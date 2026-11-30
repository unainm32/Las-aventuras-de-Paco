package paco;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

public class Guardado {

    private static final String RUTA_GUARDADO = "partida_guardada.dat";

    public static void guardarPartida(Personaje pers) {
        if (pers == null) {
            return;
        }
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(RUTA_GUARDADO))) {
            oos.writeObject(pers);
        } catch (IOException e) {
            System.out.println(Colores.error("No se pudo guardar la partida: " + e.getMessage()));
        }
    }

    public static Personaje cargarPartida() {
        File archivo = new File(RUTA_GUARDADO);
        if (!archivo.exists()) {
            return null;
        }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(archivo))) {
            return (Personaje) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.out.println(Colores.error("No se pudo cargar la partida guardada: " + e.getMessage()));
            return null;
        }
        
    }
    public static boolean borrarPartida() {
        File archivo = new File(RUTA_GUARDADO);
        if (!archivo.exists()) {
            return false;
        }
        return archivo.delete();
    }
}