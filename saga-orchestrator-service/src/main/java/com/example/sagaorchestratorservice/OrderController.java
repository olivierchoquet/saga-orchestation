package com.example.sagaorchestratorservice;

import com.example.OrderRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// saga-orchestrator-service
@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Autowired
    private SagaOrchestratorService orchestratorService;

    @PostMapping
    public ResponseEntity<String> createOrder(@RequestBody OrderRequest orderRequest) {
        // Lance le Saga
        orchestratorService.initiateOrderSaga(orderRequest);
        return ResponseEntity.ok("Saga de commande démarré.");
    }
}
