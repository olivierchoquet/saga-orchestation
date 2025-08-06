package com.example.stockservice;

import com.example.SagaResponse;
import com.example.StockRequest;
import jakarta.persistence.OptimisticLockException;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StockService {

    @Autowired
    private RabbitTemplate rabbitTemplate;
    @Autowired
    private StockRepository stockRepository;

    private static final String ORCHESTRATOR_RESPONSE_QUEUE = "q.orchestrator.response";

    @RabbitListener(queues = "q.stock.request")
    @Transactional
    public void handleStockRequest(StockRequest request) { // Modification ici
        System.out.println("Received Stock Request for order ID: " + request.getOrderId());

        SagaResponse response;
        try {
            Stock stock = stockRepository.findById(request.getProductId())
                    .orElseThrow(() -> new IllegalArgumentException("Product not found"));

            if (stock.getQuantity() > 0) {
                stock.setQuantity(stock.getQuantity() - 1);
                stockRepository.save(stock);

                response = new SagaResponse(request.getOrderId(), true, "Stock_Updated_Success");
                System.out.println("Stock updated successfully for order: " + request.getOrderId());
            } else {
                response = new SagaResponse(request.getOrderId(), false, "Stock_Update_Failed");
                System.err.println("Insufficient stock for order: " + request.getOrderId());
            }
        } catch (OptimisticLockException e) {
            System.err.println("Optimistic lock error. Retrying transaction.");
            response = new SagaResponse(request.getOrderId(), false, "Stock_Update_Failed");
        } catch (Exception e) {
            System.err.println("Error updating stock for order: " + request.getOrderId() + ": " + e.getMessage());
            response = new SagaResponse(request.getOrderId(), false, "Stock_Update_Failed");
        }

        rabbitTemplate.convertAndSend(ORCHESTRATOR_RESPONSE_QUEUE, response);
    }
}