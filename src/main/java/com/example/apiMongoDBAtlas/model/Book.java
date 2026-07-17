package com.example.apiMongoDBAtlas.model;

import org.springframework.data.annotation.Id; // Importa la anotación para marcar la clave primaria de MongoDB
import org.springframework.data.mongodb.core.mapping.Document; // Importa la anotación para definir una colección en MongoDB
import lombok.Data; // Importa Lombok para generar automáticamente getters, setters, toString, etc.

@Data // Anotación de Lombok que crea automáticamente los getters, setters, constructores y métodos equals/hashCode
@Document(collection = "books") // Indica a Spring Data que esta clase mapea a la colección llamada "books" en MongoDB Atlas
public class Book { // Declaración de la clase pública Book

    @Id // Marca este campo como el identificador único (_id) dentro del documento de MongoDB
    private String id; // Variable para almacenar el ID del libro (MongoDB lo genera automáticamente como String/ObjectId)

    private String title; // Variable para almacenar el título del libro

    private String author; // Variable para almacenar el autor del libro

    private String isbn; // Variable para almacenar el código estándar internacional del libro (ISBN)

    private double price; // Variable de tipo flotante para almacenar el precio del libro

    public Book() {
    }

    public Book(String id, String title, String author, String isbn, double price) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.isbn = isbn;
        this.price = price;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }
} // Cierre de la clase Book
