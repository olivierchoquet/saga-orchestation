# Exemple d'utilisation de SAGA avec le mode orchestrateur.

Services :
    - order-service
    - payment-service
    - stock-service
    - saga-orchestrator-service

un module en plus pour les DTO partagés : common-dtos

# Création 
    1. common-dtos : module intellij, generator archetype maven, maven archetype quickstart
    2. services : module intellij, spring boot dev tools, spring web, lombok, RabbitMQ, spring JPA, H2 database
    3. saga-orchestrator-service : module intellij, spring boot dev tools, spring web, lombok, RabbitMQ

# Lancement RAbbitMQ
    - docker run -d --hostname my-rabbit --name my-rabbit -p 5672:5672 -p 15672:15672 rabbitmq:3-management
    - interface: http://localhost:15672 (guest/guest)

# Tester
    - Lancer tous les micro-services
    - Se connecter à la base de données H2 du service orders et vérifier que l'on a bien 3 PRODUCT_A en stock
        - http://localhost:8083/h2-console
            - Remplacer JDBC URL par l'URL de la DB présent dans le répertoire ressources (application.properties). Ex (pour stockservice): jdbc:h2:mem:mydatabase;DB_CLOSE_DELAY=-1
            - sa / pas de mdp 
        - cliquer sur STOCK ( SELECT * FROM STOCK)
    - Lancer une requête POST pour commander 
        - http://localhost:8080/api/orders
        - POST
        - JSON 
            {
                "orderId": "ORD-001",
                "productId": "PRODUCT_A",
                "amount": 100.0
            }
    - Regarder les logs des services (en particulier le saga-orchestrator-service)
    - Relancer plusieurs fois la requête
        - quand le stock est épuisé (>3), on devrait le message "Démarrage d'une compensation" dans le saga-orchestrator-service.
    - On peut vérifier dans les DB des différents services ce qui a été persisté
    


    

