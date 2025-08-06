package com.example.sagaorchestratorservice;

import org.springframework.amqp.core.Queue;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// saga-orchestrator-service/src/main/java/com/example/orchestrator/config/RabbitMQConfig.java
@Configuration
public class RabbitMQConfig {
    // Les files d'attente pour les requêtes vers les services participants
    @Bean
    public Queue orderRequestQueue() { return new Queue("q.order.request"); }
    @Bean public Queue paymentRequestQueue() { return new Queue("q.payment.request"); }
    @Bean public Queue stockRequestQueue() { return new Queue("q.stock.request"); }

    // La file d'attente pour les réponses des services participants
    @Bean public Queue orchestratorResponseQueue() { return new Queue("q.orchestrator.response"); }

    // Pour sérialiser/désérialiser les objets Java en JSON et vice-versa.
    // Spring Boot va automatiquement détecter ce bean et l'utiliser comme convertisseur par défaut pour RabbitTemplate.
    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}
