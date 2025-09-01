package com.example.tfgemmanuelbackend.config;

import com.example.tfgemmanuelbackend.utils.AnsiColors;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.Message;
import org.springframework.messaging.simp.SimpMessageType;
import org.springframework.security.authorization.AuthorizationManager;
import org.springframework.security.config.annotation.web.socket.EnableWebSocketSecurity;
import org.springframework.security.messaging.access.intercept.MessageMatcherDelegatingAuthorizationManager;

import java.util.logging.Logger;

//@Configuration
//@EnableWebSocketSecurity //tODO: ARREGLAR SOCKETSECURITY EN UN FUTURO
public class WebSocketSecurityConfig  {
    Logger logger = Logger.getLogger(WebSocketSecurityConfig.class.getName());

   // @Bean
    public AuthorizationManager<Message<?>> messageAuthorizationManager(
            MessageMatcherDelegatingAuthorizationManager.Builder messages){
        AnsiColors.infoLog( logger, "Configurando el AuthorizationManager");

        return messages
                .simpDestMatchers("/app/**", "/topic/**").permitAll()
                .simpSubscribeDestMatchers("/app/**", "/topic/**").permitAll()
                .simpTypeMatchers(SimpMessageType.CONNECT,
                        SimpMessageType.DISCONNECT,
                        SimpMessageType.SUBSCRIBE,
                        SimpMessageType.MESSAGE,
                        SimpMessageType.UNSUBSCRIBE,
                        SimpMessageType.HEARTBEAT,
                        SimpMessageType.OTHER).permitAll()
                .anyMessage().permitAll()
                .build();

    }
}
