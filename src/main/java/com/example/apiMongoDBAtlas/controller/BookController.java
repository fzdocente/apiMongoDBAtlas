package com.example.apiMongoDBAtlas.controller;

import com.example.apiMongoDBAtlas.model.Book; // Importa el modelo de la entidad libro
import com.example.apiMongoDBAtlas.repository.BookRepository; // Importa el puente de datos directo a la colección en MongoDB Atlas
import org.springframework.http.ResponseEntity; // Importa la clase contenedora que permite controlar estados de respuesta HTTP (200 OK, 404 Not Found, etc.)
import org.springframework.web.bind.annotation.*; // Importa todas las anotaciones para el ruteo de peticiones REST
import java.util.List; // Importa List para retornar arreglos de libros

@RestController // Indica que esta clase expone endpoints RESTful protegidos por Spring Security (según configuramos antes)
@RequestMapping("/api/books") // Define el prefijo de ruta base "/api/books" para interactuar con el CRUD de libros
@CrossOrigin(origins = "*") // CORS
public class BookController { // Declaración de la clase controladora

    private final BookRepository bookRepository; // Declaración del repositorio inyectable de libros

    // Constructor encargado de recibir el repositorio inyectado por el motor de Spring
    public BookController(BookRepository bookRepository) {
        this.bookRepository = bookRepository; // Asigna el repositorio inyectado a la variable local
    } // Cierre del constructor

    @GetMapping // Define una petición HTTP GET en la ruta raíz "/api/books" para listar el catálogo entero
    public List<Book> getAllBooks() {
        return bookRepository.findAll(); // Busca todos los documentos dentro de la colección "books" de MongoDB Atlas y los retorna como una lista JSON
    } // Cierre del método getAllBooks

    @GetMapping("/{id}") // Define una petición HTTP GET con una variable dinámica en la URL (ejemplo: /api/books/60c72b)
    public ResponseEntity<Book> getBookById(@PathVariable String id) { // Captura el parámetro de la URL llamado {id} en la variable String id
        return bookRepository.findById(id) // Busca el libro por su identificador único dentro de MongoDB Atlas
                .map(ResponseEntity::ok) // Si el libro existe en la base de datos, lo envuelve en un ResponseEntity con código de estado HTTP 200 OK
                .orElse(ResponseEntity.notFound().build()); // Si no existe, genera una respuesta vacía pero con estado HTTP 404 Not Found
    } // Cierre del método getBookById

    @PostMapping // Define una petición HTTP POST en la ruta raíz para crear un nuevo registro de libro
    public Book createBook(@RequestBody Book book) { // Lee el cuerpo JSON enviado por el cliente y lo formateara como un objeto Book completo
        return bookRepository.save(book); // Guarda el nuevo libro en MongoDB Atlas y retorna el objeto guardado incluyendo el ID autogenerado
    } // Cierre del método createBook

    @PutMapping("/{id}") // Define una petición HTTP PUT para modificar un libro existente enviando su ID en la URL
    public ResponseEntity<Book> updateBook(@PathVariable String id, @RequestBody Book bookDetails) { // Captura el ID de la ruta y los datos nuevos en el Body
        return bookRepository.findById(id) // Busca en el clúster si el libro que se quiere modificar realmente existe primero
                .map(book -> { // Si existe, abre una expresión lambda usando el libro original encontrado
                    book.setTitle(bookDetails.getTitle()); // Sobrescribe el título viejo por el título nuevo enviado en el JSON
                    book.setAuthor(bookDetails.getAuthor()); // Sobrescribe el autor viejo por el autor nuevo enviado en el JSON
                    book.setIsbn(bookDetails.getIsbn()); // Sobrescribe el código ISBN viejo por el nuevo
                    book.setPrice(bookDetails.getPrice()); // Sobrescribe el precio viejo por el precio modificado
                    return ResponseEntity.ok(bookRepository.save(book)); // Guarda los cambios en MongoDB Atlas y retorna un HTTP 200 OK con el libro actualizado
                }).orElse(ResponseEntity.notFound().build()); // Si el ID no correspondía a ningún libro de la base de datos, responde con HTTP 404 Not Found
    } // Cierre del método updateBook

    @DeleteMapping("/{id}") // Define una petición HTTP DELETE vinculada a un ID específico en la URL para dar de baja un documento
    public ResponseEntity<Void> deleteBook(@PathVariable String id) { // Recibe el ID del libro a eliminar
        if (bookRepository.existsById(id)) { // Consulta rápida a MongoDB Atlas para verificar si el registro existe mediante su clave ID
            bookRepository.deleteById(id); // Si existe, elimina de forma permanente el documento de la colección de libros
            return ResponseEntity.noContent().build(); // Retorna una respuesta exitosa sin contenido físico en el cuerpo con estado HTTP 204 No Content
        } // Fin del bloque de validación de existencia
        return ResponseEntity.notFound().build(); // Si no existía el ID, rompe el flujo retornando un estado HTTP 404 Not Found al usuario
    } // Cierre del método deleteBook
} // Cierre de la clase BookController