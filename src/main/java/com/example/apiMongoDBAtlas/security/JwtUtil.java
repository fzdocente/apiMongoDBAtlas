package com.example.apiMongoDBAtlas.security;

import io.jsonwebtoken.Jwts; // Importa la clase principal de la librería para construir y parsear tokens JWT
import io.jsonwebtoken.SignatureAlgorithm; // Importa el catálogo de algoritmos de firma criptográfica
import io.jsonwebtoken.security.Keys; // Importa la clase de utilidad para generar claves secretas seguras
import org.springframework.beans.factory.annotation.Value; // Anotación para inyectar valores desde application.properties
import org.springframework.stereotype.Component; // Indica que esta clase es un componente gestionado por Spring (Bean)
import java.security.Key; // Importa la interfaz genérica para llaves criptográficas de Java
import java.util.Date; // Importa la clase Date para manejar marcas de tiempo de emisión y expiración

@Component // Registra esta clase en el contenedor de Spring para poder inyectarla en filtros y controladores
public class JwtUtil { // Declaración de la clase utilitaria JwtUtil

    @Value("${jwt.secret}") // Inyecta la cadena de texto de la clave secreta configurada en las propiedades
    private String secretKey; // Almacena la clave secreta en formato String

    @Value("${jwt.expiration}") // Inyecta el tiempo de vida del token en milisegundos desde las propiedades
    private long jwtExpiration; // Almacena la duración de validez del token

    // Método privado para transformar la clave String en una firma criptográfica secreta y segura
    private Key getSigningKey() {
        return Keys.hmacShaKeyFor(secretKey.getBytes()); // Convierte los bytes de la clave en una clave HMAC-SHA válida
    } // Cierre del método getSigningKey

    // Método público para generar un token JWT a partir de un nombre de usuario
    public String generateToken(String username) {
        return Jwts.builder() // Inicia el constructor del token JWT
                .setSubject(username) // Define el "Subject" (sujeto/dueño) del token, en este caso el username
                .setIssuedAt(new Date()) // Define la fecha y hora exacta en la que se emite el token (ahora mismo)
                .setExpiration(new Date(System.currentTimeMillis() + jwtExpiration)) // Calcula y setea la fecha de expiración
                .signWith(getSigningKey(), SignatureAlgorithm.HS256) // Firma el token usando la clave criptográfica y el algoritmo HS256
                .compact(); // Compacta el JWT construido y lo convierte en una cadena de texto utilizable (String)
    } // Cierre del método generateToken

    // Método público para extraer el nombre de usuario (Subject) contenido dentro de un token
    public String extractUsername(String token) {
        return Jwts.parserBuilder() // Inicia el configurador del analizador (parser) de JWT
                .setSigningKey(getSigningKey()) // Establece la clave de firma obligatoria para verificar que el token sea verídico
                .build() // Construye el analizador estructurado
                .parseClaimsJws(token) // Analiza y valida la firma del token recibido
                .getBody() // Obtiene el cuerpo (Claims) del token descifrado
                .getSubject(); // Extrae el campo Subject del cuerpo, el cual contiene el username
    } // Cierre del método extractUsername

    // Método público para validar si el token pertenece al usuario y si aún está vigente
    public boolean validateToken(String token, String username) {
        return (extractUsername(token).equals(username) && !isTokenExpired(token)); // Devuelve verdadero si coincide el usuario y no ha expirado
    } // Cierre del método validateToken

    // Método privado para comprobar si el token ya superó su fecha límite de expiración
    private boolean isTokenExpired(String token) {
        Date expiration = Jwts.parserBuilder() // Inicia el analizador de JWT
                .setSigningKey(getSigningKey()) // Provee la clave criptográfica para desencriptar de forma segura
                .build() // Construye el validador
                .parseClaimsJws(token) // Abre el token
                .getBody() // Extrae los metadatos internos
                .getExpiration(); // Captura exclusivamente la propiedad de fecha de expiración (exp)
        return expiration.before(new Date()); // Retorna true si la fecha de expiración es anterior al momento actual
    } // Cierre del método isTokenExpired
} // Cierre de la clase JwtUtil
