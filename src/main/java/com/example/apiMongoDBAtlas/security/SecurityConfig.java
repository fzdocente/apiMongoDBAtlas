package com.example.apiMongoDBAtlas.security;

import com.example.apiMongoDBAtlas.repository.UserRepository; // Importa el acceso a datos del usuario para enlazarlo con la seguridad
import org.springframework.context.annotation.Bean; // Importa la anotación Bean para registrar métodos que producen objetos administrados por Spring
import org.springframework.context.annotation.Configuration; // Define esta clase como una clase de configuración del sistema
import org.springframework.security.authentication.AuthenticationManager; // Interfaz que de gestionar y procesar las peticiones de Login
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration; // Configuración para obtener el AuthenticationManager
import org.springframework.security.config.annotation.web.builders.HttpSecurity; // Permite configurar la seguridad web basada en rutas HTTP
import org.springframework.security.config.http.SessionCreationPolicy; // Catálogo para definir la política de creación de sesiones en el servidor
import org.springframework.security.core.userdetails.User; // Clase constructora de usuarios por defecto en Spring Security
import org.springframework.security.core.userdetails.UserDetailsService; // Interfaz obligatoria para mapear logins a la base de datos
import org.springframework.security.core.userdetails.UsernameNotFoundException; // Excepción lanzada cuando un usuario no existe en el sistema
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder; // Implementación del algoritmo de encriptación hashing segura para contraseñas
import org.springframework.security.crypto.password.PasswordEncoder; // Interfaz genérica para codificadores de contraseñas
import org.springframework.security.web.SecurityFilterChain; // El filtro principal que empaqueta todas las reglas de acceso HTTP
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter; // Filtro base de Spring para colocar el nuestro antes de él
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import java.util.List;

@Configuration // Le indica a Spring que analice esta clase al arrancar para configurar los Beans del sistema
public class SecurityConfig { // Declaración de la clase de configuración

    private final JwtFilter jwtFilter; // Referencia al filtro de interceptación personalizado de tokens JWT

    // Constructor que inyecta automáticamente el filtro JWT personalizado al inicializar la configuración
    public SecurityConfig(JwtFilter jwtFilter) {
        this.jwtFilter = jwtFilter; // Asigna el filtro JWT
    } // Cierre del constructor

    @Bean // Define un componente UserDetailsService personalizado que Spring Security usará para buscar los usuarios
    public UserDetailsService userDetailsService(UserRepository userRepository) {
        return username -> userRepository.findByUsername(username) // Intenta buscar en MongoDB el usuario por el nickname ingresado
                .map(user -> User.withUsername(user.getUsername()) // Si lo encuentra, mapea los datos de nuestra entidad a la entidad de Spring
                        .password(user.getPassword()) // Setea la contraseña ya encriptada guardada en MongoDB
                        .roles(user.getRoles().toArray(new String[0])) // Setea la colección de roles convirtiéndola en un arreglo de strings
                        .build()) // Construye el objeto User compatible con Spring Security
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado")); // Lanza un error estándar si el usuario no existe en Atlas
    } // Cierre del método userDetailsService

    @Bean // Define la cadena de filtros de seguridad que gobernará sobre los endpoints expuestos
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http // para CORS en la web
                .cors(cors -> {})
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/auth/**").permitAll()
                        .anyRequest().authenticated()
                )
                .sessionManagement(sess ->
                        sess.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                .addFilterBefore(
                        jwtFilter,
                        UsernamePasswordAuthenticationFilter.class
                );

        return http.build(); // Retorna la configuración empaquetada de filtros
    } // Cierre del método securityFilterChain

    @Bean // Define el algoritmo criptográfico que se usará para encriptar y comparar contraseñas
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(); // Retorna una instancia de BCrypt (el estándar más seguro y recomendado)
    } // Cierre del método passwordEncoder

    @Bean // Expone el Administrador de Autenticación central necesario para validar las credenciales en el controlador de Login
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager(); // Recupera el manejador nativo ya preconfigurado por Spring
    } // Cierre del método authenticationManager

    @Bean // CORS en este archivo para la Web
    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration configuration = new CorsConfiguration();

        configuration.setAllowedOriginPatterns(List.of("*"));
        configuration.setAllowedMethods(
                List.of("GET", "POST", "PUT", "DELETE", "OPTIONS")
        );
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/**", configuration);

        return source;
    }
} // Cierre de la clase SecurityConfig
