package com.example.paymentservice;

import org.springframework.amqp.core.Queue;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {
    // La file d'attente pour les requêtes de l'orchestrateur
    @Bean
    public Queue orderRequestQueue() { return new Queue("q.order.request"); }

    // La file d'attente pour les réponses à l'orchestrateur
    @Bean public Queue orchestratorResponseQueue() { return new Queue("q.orchestrator.response"); }

    // Pour sérialiser/désérialiser les objets Java en JSON et vice-versa.
    // Spring Boot va automatiquement détecter ce bean et l'utiliser comme convertisseur par défaut pour RabbitTemplate.
    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}