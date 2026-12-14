package com.example.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@SpringBootApplication
public class OrderServiceApp {
    public static void main(String[] args) {
        System.setProperty("server.port", "8082");
        SpringApplication.run(OrderServiceApp.class, args);
    }
}

@RestController
@RequestMapping("/orders")
class OrderController {

    private final List<String> orders = new CopyOnWriteArrayList<>();
    private final RestClient restaurantClient = RestClient.create("http://localhost:8081");

    @PostMapping
    public ResponseEntity<String> createOrder(@RequestParam String customer, @RequestParam String item) {
        try {
            Double price = restaurantClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/menu/price")
                            .queryParam("item", item)
                            .build())
                    .retrieve()
                    .body(Double.class);

            orders.add(customer + ":" + item + ":" + price);
            return ResponseEntity.ok("Order for " + item + " costs " + price + " EGP");

        } catch (HttpClientErrorException.NotFound e) {
            return ResponseEntity.badRequest().body("Error: " + item + " is not on the menu");
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error: Restaurant service unavailable");
        }
    }
}