package com.dss.p1.controller;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.dss.p1.model.Producto;
import com.dss.p1.service.ProductoService;
import org.springframework.web.bind.annotation.RequestParam;


@RestController
@RequestMapping("/api")
public class ApiController {

    @Autowired
    private ProductoService productService;

    // Body de POST /api/checkout: {"items":[{"productId":1,"quantity":2}]}
    record CheckoutRequest(List<Item> items) {}
    record Item(Long productId, Integer quantity) {}
    record Store(String name, double lat, double lon) {}
    record NuevoProducto(String name, Double price) {}

        //Añadimos los bares más top de granada. 
        // El moderno buen precio/calidad
        // EL clásico que no falla
        // El antiguo prestigioso
    @GetMapping("/stores")
    public List<Store> getStores() {
        return List.of(
                new Store("Tango Bar Granada", 37.17682169613821, -3.6089943048461643),
                new Store("Café Fútbol", 37.17237669859643, -3.5969862029986657),
                new Store("Restaurante Chikito", 37.1720404714834, -3.5977276925021227));
    }
    
    @GetMapping("/products")
    public List<Producto> getProducts() {
        return productService.getAllProducts().stream()
                .sorted(Comparator.comparing(Producto::getName))
                .toList();
    }

    // El carrito vive en el móvil; aquí llega en el checkout con HTTP Basic.
    // El total se calcula con los precios de la BD, no con los que mande la app.
    @PostMapping("/checkout")
    public ResponseEntity<?> checkout(@RequestBody CheckoutRequest req, Authentication auth) {
        if (req == null || req.items() == null || req.items().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "El carrito está vacío"));
        }
        List<Map<String, Object>> lineas = new ArrayList<>();
        double total = 0;
        for (Item item : req.items()) {
            int qty = item.quantity() == null ? 1 : item.quantity();
            Producto p = item.productId() == null ? null : productService.getProductById(item.productId());
            if (p == null || qty <= 0) {
                return ResponseEntity.badRequest().body(Map.of("error", "Producto o cantidad no válidos: " + item.productId()));
            }
            lineas.add(Map.of("id", p.getId(), "name", p.getName(), "price", p.getPrice(), "quantity", qty));
            total += p.getPrice() * qty;
        }
        return ResponseEntity.ok(Map.of(
                "username", auth.getName(),
                "items", lineas,
                "total", Math.round(total * 100) / 100.0));
    }
    
    @PostMapping("/products")
    public ResponseEntity<?> addProduct(@RequestBody NuevoProducto req) {
        if (req == null || req.name() == null || req.name().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "El nombre del producto es obligatorio"));
        }
        if (req.price() == null || req.price() < 0) {
            return ResponseEntity.badRequest().body(Map.of("error", "El precio es obligatorio y no puede ser negativo"));
        }
        Producto p = new Producto();
        p.setName(req.name().trim());
        p.setPrice(req.price());
        productService.saveProduct(p);
        return ResponseEntity.status(HttpStatus.CREATED).body(p);
    }

    @DeleteMapping("/products/{id}")
    public ResponseEntity<?> deleteProduct(@PathVariable("id") Long id) {
        if (productService.getProductById(id) == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "No existe ningún producto con id " + id));
        }
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }
}