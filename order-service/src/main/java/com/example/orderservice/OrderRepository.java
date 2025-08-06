package com.example.orderservice;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Interface de repository pour l'entité Order.
 * Elle fournit automatiquement des méthodes CRUD (Create, Read, Update, Delete).
 * JpaRepository<T, ID> où T est la classe de l'entité et ID le type de sa clé primaire.
 */
@Repository
public interface OrderRepository extends JpaRepository<Order, String> {

}
