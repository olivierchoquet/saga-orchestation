package com.example.paymentservice;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.Data;

@Entity
@Data
public class Payment {
    @Id
    private String transactionId; // ID de la transaction de paiement
    private String orderId;       // L'ID de la commande associée
    private double amount;        // Montant du paiement
    private String status;        // Statut du paiement (e.g., "PENDING", "SUCCESS", "FAILED", "REFUNDED")
}