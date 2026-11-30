package paco;

import java.util.ArrayList;

import java.io.Serializable;

public class Inventario implements Serializable {

	private static final long serialVersionUID = 1L;

    private ArrayList<Item> items = new ArrayList<>();
    private int capacidadMax = 10;
    private double pesoMax = 15.0;

    public boolean agregarItem(Item item) {
        if (item == null) {
            return false;
        }
        if (items.size() >= capacidadMax) {
            System.out.println(Colores.error("Tienes el inventario lleno, no puedes coger nada más."));
            return false;
        }
        if (item.getPeso() != null && getPesoActual() + item.getPeso() > pesoMax) {
            System.out.println(Colores.error("Llevas más peso de lo que tu cuerpo puede."));
            return false;
        }
        items.add(item);
        return true;
    }

    public double getPesoActual() {
        double total = 0.0;
        for (Item i : items) {
            if (i.getPeso() != null) {
                total += i.getPeso();
            }
        }
        return total;
    }

    public ArrayList<Item> getItems() {
        return items;
    }
}