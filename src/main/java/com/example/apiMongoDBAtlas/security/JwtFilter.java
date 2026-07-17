package com.example.apiMongoDBAtlas.security;

import jakarta.servlet.FilterChain; // Importa la cadena de filtros para dar continuidad a la petición HTTP
import jakarta.servlet.ServletException; // Importa la excepción base del contenedor de Servlets
import jakarta.servlet.http.HttpServletRequest; // Permite leer los datos entrantes de la petición del cliente (cabeceras, métodos)
import jakarta.servlet.http.HttpServletResponse; // Permite modificar la respuesta saliente hacia el cliente
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken; // Token que representa una autenticación válida en Spring
import org.springframework.security.core.context.SecurityContextHolder; // Contenedor central donde Spring Security busca quién está autenticado
import org.springframework.security.core.userdetails.UserDetails; // Interfaz que encapsula los detalles esenciales de un usuario autenticado
import org.springframework.security.core.userdetails.UserDetailsService; // Servicio requerido para cargar datos de usuario desde la base de datos
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource; // Construye detalles adicionales de la petición (como IP, sesión)
import org.springframework.stereotype.Component; // Registra la clase como un componente inyectable de Spring
import org.springframework.web.filter.OncePerRequestFilter; // Clase abstracta que garantiza que el filtro se ejecute exactamente una vez por petición HTTP
import java.io.IOException; // Importa la excepción de entrada/salida para el manejo de flujos de datos
import org.springframework.context.annotation.Lazy;

@Component // Define esta clase como un Bean para que Spring pueda incorporarlo en el ciclo de seguridad
public class JwtFilter extends OncePerRequestFilter { // Hereda de OncePerRequestFilter para interceptar peticiones entrantes

    //private final JwtUtil jwtUtil; // Declaración de la referencia a la herramienta de utilidad JWT
    //private final UserDetailsService userDetailsService; // Declaración de la referencia al cargador de usuarios del sistema

    // Constructor de la clase para realizar la inyección de dependencias por constructor de manera limpia
    /*public JwtFilter(JwtUtil jwtUtil, UserDetailsService userDetailsService) {
        //this.jwtUtil = jwtUtil; // Asigna el Bean JwtUtil inyectado
        //this.userDetailsService = userDetailsService; // Asigna el Bean UserDetailsService inyectado
    } // Cierre del constructor*/

    private final JwtUtil jwtUtil;
    private final UserDetailsService userDetailsService;

    public JwtFilter(
            JwtUtil jwtUtil,
            @Lazy UserDetailsService userDetailsService) {

        this.jwtUtil = jwtUtil;
        this.userDetailsService = userDetailsService;
    }

    @Override // Sobrescribe el método de intercepción obligatorio de OncePerRequestFilter
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException { // Firma del método con excepciones controladas por el contenedor de Servlets

        String authHeader = request.getHeader("Authorization"); // Captura el valor de la cabecera HTTP llamada "Authorization"
        String token = null; // Inicializa la variable donde se guardará el token de forma aislada
        String username = null; // Inicializa la variable donde se guardará el nombre de usuario extraído

        // Verifica si la cabecera existe y si cumple con el estándar de portador de token "Bearer "
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            token = authHeader.substring(7); // Corta los primeros 7 caracteres ("Bearer ") para extraer únicamente el string del JWT
            username = jwtUtil.extractUsername(token); // Invoca a JwtUtil para descifrar el token y capturar el username
        } // Cierre del bloque de extracción de cabecera

        // Verifica si se encontró un usuario en el token y si el contexto actual de seguridad de Spring está vacío (nadie se ha autenticado aún)
        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            UserDetails userDetails = userDetailsService.loadUserByUsername(username); // Busca al usuario en la base de datos (MongoDB)

            // Valida si el token enviado coincide con los datos del usuario de la DB y si está vigente
            if (jwtUtil.validateToken(token, userDetails.getUsername())) {
                // Crea un objeto de autenticación con el usuario, credenciales (null porque ya pasó) y sus roles asignados
                UsernamePasswordAuthenticationToken authToken =
                        new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                // Construye y añade metadatos del entorno del navegador/petición al token de autenticación de Spring
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                // Introduce oficialmente la autenticación dentro del contexto de seguridad de Spring de forma global para este hilo de ejecución
                SecurityContextHolder.getContext().setAuthentication(authToken);
            } // Cierre de la validación del token
        } // Cierre de la verificación de contexto de seguridad

        filterChain.doFilter(request, response); // Pasa el control al siguiente filtro de la cadena (o al controlador si era el último filtro)
    } // Cierre del método doFilterInternal
} // Cierre de la clase JwtFilter
