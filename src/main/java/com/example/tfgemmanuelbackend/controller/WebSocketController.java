package com.example.tfgemmanuelbackend.controller;

import com.example.tfgemmanuelbackend.dto.MessageDto;
import com.example.tfgemmanuelbackend.entity.Mensaje;
import com.example.tfgemmanuelbackend.exception.MensajeException;
import com.example.tfgemmanuelbackend.utils.AnsiColors;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Controller;

import java.util.logging.Logger;

@Controller
@RequiredArgsConstructor
public class WebSocketController {
    private final Logger logger = Logger.getLogger(WebSocketController.class.getName());
    private final ChatController chatController;

    @MessageMapping("/chat/{roomsID}") // el endpoint al que se conecta el cliente ejemplo: localhost:8070/app/chat/1
    @SendTo("/topic/{roomsID}") // a donde se envia el mensaje ejemplo: localhost:8070/topic/roomsID
    public Mensaje chat(@DestinationVariable String roomsID, @Payload MessageDto mensajeDto) {
        AnsiColors.successLog(logger,"Mensaje recibido en el chat: " + roomsID + " - " + mensajeDto.getMensaje());
        //TODO:VALIDAR MENSAJES
        if (mensajeDto.getMensaje().isEmpty()){
            throw MensajeException.mensajeVacio();
        }
        AnsiColors.infoLog(logger,"MensajeDto: "+mensajeDto.toString());

        //todo: poner ResponseEntity en los mensajes
        Mensaje mensaje = new Mensaje(mensajeDto);
        mensaje.getIdChat().setId(roomsID);
        mensaje.getIdReceptor().setId(mensajeDto.getIdReceptor());
        mensaje.getIdRemitente().setId(mensajeDto.getIdRemitente());
        AnsiColors.infoLog(logger,"Mensaje: "+mensaje.toString());
        return chatController.saveMessage(mensaje).getBody();

    }

}
