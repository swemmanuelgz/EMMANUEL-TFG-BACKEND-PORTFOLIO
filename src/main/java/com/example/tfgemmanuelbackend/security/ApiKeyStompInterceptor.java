package com.example.tfgemmanuelbackend.security;
import com.example.tfgemmanuelbackend.utils.AnsiColors;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.stereotype.Component;

import java.util.logging.Logger;

@Component
public class ApiKeyStompInterceptor implements ChannelInterceptor {
    private final Logger logger = Logger.getLogger(ApiKeyStompInterceptor.class.getName());

    @Value("${api.security.key}")
    private  String apiKey;

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor = StompHeaderAccessor.wrap(message);

        if (accessor.getCommand() != null && accessor.getCommand().getMessageType().name().equals("CONNECT")) {
            String authHeader = accessor.getFirstNativeHeader("Authorization");
            String xApiKey = accessor.getFirstNativeHeader("X-API-KEY");

            AnsiColors.infoLog( logger, "Comprobando la API Key");

            boolean valid = false;
            if (authHeader != null && authHeader.equals("Bearer " + apiKey)) valid = true;
            if (xApiKey != null && xApiKey.equals(apiKey)) valid = true;

            if (!valid) {
                throw new IllegalArgumentException("API Key inválida o no proporcionada");
            }
        }
        return message;
    }
}