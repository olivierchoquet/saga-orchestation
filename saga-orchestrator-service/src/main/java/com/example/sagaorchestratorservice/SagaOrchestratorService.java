package com.example.sagaorchestratorservice;

import com.example.*;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class SagaOrchestratorService {

    @Autowired
    private RabbitTemplate rabbitTemplate;

    // 1. Point de départ : L'API REST appelle cette méthode pour lancer un Saga
    public void initiateOrderSaga(OrderRequest request) {
        // Envoi de la commande de création à l'OrderService
        rabbitTemplate.convertAndSend("q.order.request", request);
        System.out.println("Saga démarré. Requête de commande envoyée à l'OrderService pour l'ID: " + request.getOrderId());
    }

    // 2. Écoute les réponses de tous les services participants
    @RabbitListener(queues = "q.orchestrator.response")
    public void handleParticipantResponse(SagaResponse response) {
        System.out.println("Réponse reçue pour l'ordre " + response.getOrderId() + ": " + response.getMessage());

        switch (response.getMessage()) {
            case "Order_Created_Success":
                // L'OrderService a réussi, passons au PaymentService
                PaymentRequest paymentRequest = new PaymentRequest(response.getOrderId(), 100.0); // Montant statique pour l'exemple
                rabbitTemplate.convertAndSend("q.payment.request", paymentRequest);
                break;
            case "Payment_Success":
                // Le PaymentService a réussi, passons au StockService
                StockRequest stockRequest = new StockRequest(response.getOrderId(), "PRODUCT_A"); // Produit statique
                rabbitTemplate.convertAndSend("q.stock.request", stockRequest);
                break;
            case "Stock_Updated_Success":
                System.out.println("Saga terminé avec succès pour l'ordre: " + response.getOrderId());
                // Ici, tu pourrais envoyer une confirmation au client
                break;
            case "Payment_Failed":
            case "Stock_Update_Failed":
                // Un échec est survenu, démarrons la compensation
                System.err.println("Échec du Saga pour l'ordre " + response.getOrderId() + ". Démarrage de la compensation.");
                // si on laisse le code ci-dessous comme il n'y a pas de gestion des objets CompensationRequest cela va boucler !
                //CompensationRequest compensationRequest = new CompensationRequest(response.getOrderId(), response.getMessage());
                //rabbitTemplate.convertAndSend("q.order.request", compensationRequest);
                break;
            default:
                System.err.println("Réponse inconnue reçue.");
        }
    }
}