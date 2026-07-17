package com.example.apiMongoDBAtlas.repository;

import com.example.apiMongoDBAtlas.model.UserApp; // Importa el modelo de usuario
import org.springframework.data.mongodb.repository.MongoRepository; // Importa la interfaz de persistencia de Spring Data MongoDB
import java.util.Optional; // Importa el contenedor Optional para evitar retornos nulos (NullPointerException)

// Declaración de la interfaz encargada de las consultas a la colección de usuarios
public interface UserRepository extends MongoRepository<UserApp, String> {

    // Método personalizado que Spring Data implementa automáticamente analizando el nombre "findByUsername"
    Optional<UserApp> findByUsername(String username); // Busca un usuario en MongoDB según su nombre de usuario
} // Cierre de la interfaz UserRepository