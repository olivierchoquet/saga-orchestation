package com.example.orderservice;

import com.example.OrderRequest;
import com.example.SagaResponse;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class OrderService {

    @Autowired
    private RabbitTemplate rabbitTemplate;
    @Autowired
    private OrderRepository orderRepository;

    private static final String ORCHESTRATOR_RESPONSE_QUEUE = "q.orchestrator.response";

    /**
     * Gère la requête de création de commande envoyée par l'orchestrateur.
     * Le convertisseur JSON de RabbitMQ désérialise automatiquement le message en un objet OrderRequest.
     */
    @RabbitListener(queues = "q.order.request")
    public void handleOrderRequest(OrderRequest request) {
        System.out.println("Received Order Request for ID: " + request.getOrderId());

        SagaResponse response;
        try {
            // Création de l'entité Order
            Order order = new Order();
            order.setOrderId(request.getOrderId());
            order.setProductId(request.getProductId());
            order.setAmount(request.getAmount());
            order.setStatus("PENDING_PAYMENT"); // Statut initial

            // Sauvegarde de la commande dans la base de données H2
            orderRepository.save(order);

            // Création d'une réponse de succès pour l'orchestrateur
            response = new SagaResponse(request.getOrderId(), true, "Order_Created_Success");
            System.out.println("Order " + request.getOrderId() + " created successfully. Sending response to orchestrator.");
        } catch (Exception e) {
            // En cas d'échec, capture l'erreur et prépare une réponse d'échec
            response = new SagaResponse(request.getOrderId(), false, "Order_Creation_Failed");
            System.err.println("Failed to create order " + request.getOrderId() + ": " + e.getMessage());
        }

        // Envoi de la réponse (succès ou échec) à la file d'attente de l'orchestrateur
        rabbitTemplate.convertAndSend(ORCHESTRATOR_RESPONSE_QUEUE, response);
    }
}