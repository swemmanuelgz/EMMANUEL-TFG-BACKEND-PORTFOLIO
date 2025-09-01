package com.example.tfgemmanuelbackend.security;

import com.example.tfgemmanuelbackend.utils.AnsiColors;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.logging.Logger;

public class ApikeyAuthFilter extends OncePerRequestFilter {
    @Value("${api.security.key}")
    private final String apiKey;
    Logger logger = Logger.getLogger(getClass().getName());

    public ApikeyAuthFilter(String apiKey) {
        this.apiKey = apiKey;
    }
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        AnsiColors.infoLog(logger, "Ejecutando el filtro de autenticación de API Key: "+request.getHeader("X-API-Key"));
        String requestApiKey = request.getHeader("X-API-Key");

        // Obtener X-API-Key header
        if(request.getHeader("X-API-Key") != null){
            requestApiKey = request.getHeader("X-API-Key");
        }

        // Verificar Authorization header
        String authHeader = request.getHeader("Authorization");

        // Si es un Bearer token, dejamos que JwtAuthFilter lo maneje
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            AnsiColors.infoLog(logger, "Detectado token con prefijo Bearer, delegando a JwtAuthFilter");
            filterChain.doFilter(request, response);
            return;
        }

        // Si no es Bearer y tiene Authorization header, usarlo como API key
        if (requestApiKey == null && authHeader != null) {
            requestApiKey = authHeader;
            AnsiColors.infoLog(logger, "Usando encabezado Authorization como API Key");
        }

        // Verificar API key
        if (apiKey.equals(requestApiKey)){
            AnsiColors.infoLog(logger, "Apikey autorizada");
            filterChain.doFilter(request, response);
        } else {
            AnsiColors.errorLog(logger, "Apikey NO autorizada: "+requestApiKey);
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        }
    }
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getServletPath();
        // Verificar si es una ruta de WebSocket/SockJS
        // La clave es asegurarse de que excluyamos TODAS las variantes de rutas WebSocket/SockJS
        boolean isSockJS = path.contains("/chat-socket");

        // Imprimir para depuración
        if (isSockJS) {
            AnsiColors.infoLog(logger,"Excluyendo ruta WebSocket del filtro: " + path);
        }

        return isSockJS;
    }
}
