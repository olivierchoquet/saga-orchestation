package com.example.stockservice;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.Data;

@Entity
@Data
public class Stock {
    @Id
    private String productId;  // L'ID du produit
    private int quantity;      // La quantité de stock disponible
}