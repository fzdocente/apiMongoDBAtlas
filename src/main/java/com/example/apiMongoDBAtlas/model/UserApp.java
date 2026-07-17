package com.example.apiMongoDBAtlas.model;

import org.springframework.data.annotation.Id; // Importa la anotación para el identificador único de la base de datos
import org.springframework.data.mongodb.core.mapping.Document; // Importa la anotación para definir un documento de MongoDB
import lombok.Data; // Importa Lombok para ahorrar código repetitivo (Boilerplate)
import java.util.List; // Importa la interfaz List para manejar colecciones de datos (roles)

@Data // Genera automáticamente métodos de acceso y modificación (getters/setters) mediante Lombok
@Document(collection = "users") // Vincula esta clase con la colección "users" en tu clúster de MongoDB Atlas
public class UserApp { // Declaración de la clase pública UserApp (se usa App para evitar conflictos con palabras reservadas)

    @Id // Define el identificador principal del documento dentro de la colección
    private String id; // Almacena el identificador único del usuario

    private String username; // Almacena el nombre de usuario (se usará para el inicio de sesión)

    private String password; // Almacena la contraseña del usuario (se guardará encriptada con BCrypt)

    private List<String> roles; // Almacena los roles del usuario (por ejemplo: "USER", "ADMIN") para Spring Security

    public UserApp() {
    }

    public UserApp(String id, String username, String password, List<String> roles) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.roles = roles;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public List<String> getRoles() {
        return roles;
    }

    public void setRoles(List<String> roles) {
        this.roles = roles;
    }
} // Cierre de la clase UserApp
