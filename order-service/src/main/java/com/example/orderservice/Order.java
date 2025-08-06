package com.example.orderservice;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

// order-service/src/main/java/com/example/order/model/Order.java
@Entity
@Data
@Table(name = "t_orders") // Utilise un nom de table non réservé
public class Order {
    @Id
    private String orderId;
    private String productId;
    private double amount;
    private String status;
}
