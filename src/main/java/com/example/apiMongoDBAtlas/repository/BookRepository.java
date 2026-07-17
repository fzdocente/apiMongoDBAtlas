package com.example.apiMongoDBAtlas.repository;

import com.example.apiMongoDBAtlas.model.Book; // Importa la clase del modelo Book para saber con qué entidad trabajar
import org.springframework.data.mongodb.repository.MongoRepository; // Importa la interfaz base con métodos CRUD para MongoDB

// Declaración de la interfaz que hereda de MongoRepository pasándole el Modelo (Book) y el tipo de su ID (String)
public interface BookRepository extends MongoRepository<Book, String> {
    // Al heredar de MongoRepository, Spring crea automáticamente métodos como findAll(), findById(), save() y deleteById()
} // Cierre de la interfaz BookRepository