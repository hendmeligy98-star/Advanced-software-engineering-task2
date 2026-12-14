package com.example.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@SpringBootApplication
public class RestaurantServiceApp {
    public static void main(String[] args) {
        System.setProperty("server.port", "8081");
        SpringApplication.run(RestaurantServiceApp.class, args);
    }
}

@RestController
@RequestMapping("/menu")
class MenuController {
    private final Map<String, Double> menuPrices = new ConcurrentHashMap<>(
            Map.of("pizza", 120.0, "burger", 90.0)
    );

    @GetMapping("/price")
    public ResponseEntity<Double> getPrice(@RequestParam String item) {
        Double price = menuPrices.get(item.toLowerCase());
        if (price == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(price);
    }
    @PutMapping("/price")
    public ResponseEntity<String> updatePrice(@RequestParam String item, @RequestParam Double price) {
        menuPrices.put(item.toLowerCase(), price);
        return ResponseEntity.ok("Updated " + item + " price to " + price + " EGP");
    }
}