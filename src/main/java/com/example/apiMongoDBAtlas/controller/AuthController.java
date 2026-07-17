package com.example.apiMongoDBAtlas.controller;

import com.example.apiMongoDBAtlas.model.UserApp; // Importa el modelo de usuario para capturar cuerpos JSON
import com.example.apiMongoDBAtlas.repository.UserRepository; // Importa el repositorio para interactuar con la colección de usuarios en Atlas
import com.example.apiMongoDBAtlas.security.JwtUtil; // Importa la clase utilitaria para emitir nuevos tokens firmados
import org.springframework.security.authentication.AuthenticationManager; // Importa el motor de autenticación central de Spring Security
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken; // Importa la estructura para empaquetar credenciales enviadas en el login
import org.springframework.security.crypto.password.PasswordEncoder; // Importa la herramienta de encriptación para procesar passwords nuevos
import org.springframework.web.bind.annotation.*; // Importa todas las anotaciones del ecosistema Web de Spring Rest (PostMapping, RequestBody, etc.)
import java.util.List; // Importa List para añadir el rol por defecto
import java.util.Map; // Importa Map para estructurar una respuesta JSON clave-valor rápida de un token

@RestController // Define esta clase como un controlador de servicios REST que retorna las respuestas formateadas en JSON de manera directa
@RequestMapping("/api/auth") // Establece la ruta base obligatoria para consumir este controlador
@CrossOrigin(origins = "*") // CORS
public class AuthController { // Declaración del controlador público

    // Declaración de dependencias inyectadas por constructor de forma final e inmutables
    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    // Constructor explícito para inyectar los Beans obligatorios necesarios en el flujo de login y registro
    public AuthController(AuthenticationManager authenticationManager, UserRepository userRepository,
                          PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    } // Cierre del constructor

    @PostMapping("/register") // Endpoint expuesto mediante el método HTTP POST para dar de alta nuevos usuarios externos
    public String register(@RequestBody UserApp user) { // Lee el JSON entrante del cliente y lo mapea a un objeto UserApp
        user.setPassword(passwordEncoder.encode(user.getPassword())); // Encripta la contraseña usando BCrypt antes de persistirla
        user.setRoles(List.of("USER")); // Asigna automáticamente el rol "USER" por defecto al nuevo registro
        userRepository.save(user); // Guarda el nuevo documento de usuario en la base de datos MongoDB Atlas
        return "Usuario registrado con éxito"; // Retorna un mensaje plano confirmando el éxito del registro al cliente HTTP
    } // Cierre del método de registro

    @PostMapping("/login") // Endpoint expuesto mediante HTTP POST para procesar credenciales de inicio de sesión
    public Map<String, String> login(@RequestBody UserApp user) { // Captura el JSON con username y password planos
        // Invoca al gestor central de Spring para comprobar si el usuario existe y si la contraseña coincide con la encriptada de la base de datos
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(user.getUsername(), user.getPassword())
        ); // Si las credenciales están erróneas, Spring aborta de inmediato levantando una excepción HTTP 403/401 de forma automática

        // Si el hilo de ejecución continúa, significa que las credenciales fueron completamente válidas y correctas
        String token = jwtUtil.generateToken(user.getUsername()); // Llama al JwtUtil para fabricar un token firmado para este usuario
        return Map.of("token", token); // Retorna un mapa transformado a formato JSON del estilo: {"token": "eyJhbGciOi..."}
    } // Cierre del método de login
} // Cierre de la clase AuthController
