package com.example.paymentservice;

import com.example.PaymentRequest;
import com.example.SagaResponse;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class PaymentService {

    @Autowired
    private RabbitTemplate rabbitTemplate;
    @Autowired
    private PaymentRepository paymentRepository;

    private static final String ORCHESTRATOR_RESPONSE_QUEUE = "q.orchestrator.response";

    @RabbitListener(queues = "q.payment.request")
    public void handlePaymentRequest(PaymentRequest request) { // Modification ici
        System.out.println("Received Payment Request for order ID: " + request.getOrderId());

        SagaResponse response;
        try {
            boolean paymentSuccess = processPayment(request);

            if (paymentSuccess) {
                Payment payment = new Payment();
                payment.setTransactionId(UUID.randomUUID().toString());
                payment.setOrderId(request.getOrderId());
                payment.setAmount(request.getAmount());
                payment.setStatus("SUCCESS");
                paymentRepository.save(payment);

                response = new SagaResponse(request.getOrderId(), true, "Payment_Success");
                System.out.println("Payment processed successfully for order: " + request.getOrderId());
            } else {
                response = new SagaResponse(request.getOrderId(), false, "Payment_Failed");
                System.err.println("Payment failed for order: " + request.getOrderId());
            }
        } catch (Exception e) {
            System.err.println("Error processing payment for order: " + request.getOrderId() + ": " + e.getMessage());
            response = new SagaResponse(request.getOrderId(), false, "Payment_Failed");
        }

        rabbitTemplate.convertAndSend(ORCHESTRATOR_RESPONSE_QUEUE, response);
    }

    /**
     * Logique de compensation (remboursement).
     * Dans notre architecture, l'orchestrateur pourrait envoyer un message de compensation
     * spécifique au PaymentService si une étape ultérieure échoue.
     * Pour l'instant, nous pouvons simplifier en supposant que le Payment_Failed dans la
     * réponse du service de paiement suffit à l'orchestrateur pour gérer la suite.
     * Pour un vrai cas de compensation, on aurait une nouvelle méthode @RabbitListener.
     */

    private boolean processPayment(PaymentRequest request) {
        // Simuler un paiement qui réussit toujours pour l'exemple
        return true;
        // return Math.random() > 0.1; // Pour simuler des échecs occasionnels
    }
}

