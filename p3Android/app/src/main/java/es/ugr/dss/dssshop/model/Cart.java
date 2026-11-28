package es.ugr.dss.dssshop.model;

import java.util.ArrayList;
import java.util.List;

public class Cart {

    private static final List<Product> items = new ArrayList<>();

    public static void add(Product p) { items.add(p); }

    public static void remove(int position) { items.remove(position); }

    public static List<Product> getItems() { return items; }
    public static void clear(){items.clear();}
    public static double getTotal() {
        double total = 0;
        for (int i = 0; i < items.size(); i++ ) {
            total += items.get(i).getPrice();
        }
        return total;
    }
}