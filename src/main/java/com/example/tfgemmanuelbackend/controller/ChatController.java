package com.example.tfgemmanuelbackend.controller;

import com.example.tfgemmanuelbackend.dto.MessageDto;
import com.example.tfgemmanuelbackend.entity.Chat;
import com.example.tfgemmanuelbackend.entity.Mensaje;
import com.example.tfgemmanuelbackend.entity.Oferta;
import com.example.tfgemmanuelbackend.entity.User;
import com.example.tfgemmanuelbackend.exception.ChatException;
import com.example.tfgemmanuelbackend.exception.MensajeException;
import com.example.tfgemmanuelbackend.exception.UserException;
import com.example.tfgemmanuelbackend.security.JwtUserDetails;
import com.example.tfgemmanuelbackend.service.*;
import com.example.tfgemmanuelbackend.utils.AnsiColors;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.actuate.endpoint.SecurityContext;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import java.util.logging.Logger;

@RestController
@CrossOrigin(origins = "*") //borrar esto mas adelante
@RequestMapping("/api/chat") // http://localhost:8070/api/chat
@RequiredArgsConstructor
public class ChatController {

    private final  Logger logger = Logger.getLogger(ChatController.class.getName());

    private final ChatServiceImpl chatService;
    private final MensajeServiceImpl mensajeService;
    private final OfertaServiceImpl ofertaService;
    private final UserServiceImpl userService;

    //GET MENSAJES
   @PreAuthorize("@chatServiceImpl.isUserChat(#chatID,authentication.principal.id)")
    @GetMapping("/{chatID}/mensajes")
    public ResponseEntity<List<Mensaje>> getMensajesByChat(@PathVariable String chatID){
        AnsiColors.infoLog( logger, "Obteniendo mensajes del chat: " + chatID);
        List<Mensaje> mensajes = mensajeService.findByIdChat_IdOrderByFechaAsc(chatID);
        if (mensajes.isEmpty()){
            AnsiColors.errorLog(logger," No hay mensajes en el chat");
            return ResponseEntity.notFound().build();
        }else {
            return ResponseEntity.ok(mensajes);
        }
    }

    //GET chatsIds by UserId
    @GetMapping("/chatsIds/{userId}")
    public ResponseEntity<List<Chat>> getChatsIdsByUserId(@PathVariable Integer userId){
        AnsiColors.infoLog(logger, "Consiguiendo todos los chatsId del usuario "+userId);
        //comprobamos que existe ese userId
        if (userService.findById(userId).isEmpty()){
            AnsiColors.errorLog(logger,"El usuario no existe");
            return ResponseEntity.notFound().build();
        }
        //si la lista no está vácia mandamos un 200 y si está vacia un 204
        return chatService.findChatsByUserIdOrderByLastMessage(userId)
                .filter( list -> !list.isEmpty())
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.noContent().build());

    }

    //Post para enviar un mensaje
    //todo: quitar esto porque se usa websocket
    @PostMapping("/{chatID}/mensajes")
    public ResponseEntity<Mensaje> enviarMensaje(@PathVariable String chatID, @RequestBody Mensaje mensaje){
        //logger.info(AnsiColors.GREEN + "Enviando mensaje al chat: " + chatID + AnsiColors.RESET);
        AnsiColors.infoLog( logger, "Enviando mensaje al chat: " + chatID);

        Chat chat = chatService.findById(chatID)
                .orElseThrow(() -> new RuntimeException("Chat no encontrado con ID: "+chatID));

        mensaje.setIdChat(chat);
        Mensaje mensajeGuardado = mensajeService.save(mensaje);
        return ResponseEntity.ok(mensajeGuardado);
    }
    //POST PARA CREAR UN CHAT
    @PostMapping("/crear")
    @Transactional
    public ResponseEntity<Chat> crearChat(@RequestParam("ofertaId")Integer ofertaID,
                                          @RequestParam("mensaje")String mensajeJson){

        AnsiColors.infoLog( logger, "Creando chat para la oferta: " + ofertaID);
        Integer userId=null;
        ObjectMapper mapper = new ObjectMapper();
        MessageDto mensajeDto;

        try {
            mensajeDto = mapper.readValue(mensajeJson,MessageDto.class);
        }catch (Exception e){
            AnsiColors.errorLog(logger,"Error: "+e.getLocalizedMessage());
            return ResponseEntity.badRequest().build();
        }
        Oferta oferta = ofertaService.findById(ofertaID)
                .orElseThrow(() -> new RuntimeException("Oferta no encontrada con ID: "+ofertaID));
        userId = Integer.valueOf(mensajeDto.getIdRemitente());

        //verificamos que el usuario que manda el mensaje no se lo manda a si mismo
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Object principal = auth.getPrincipal();

        if (principal instanceof JwtUserDetails jwtUser) {
            if (jwtUser.getId().equals(oferta.getIdCreador().getId())) {
                AnsiColors.errorLog(logger, "El usuario no puede enviarse un mensaje a si mismo: "+jwtUser.getId()+" : "+oferta.getIdCreador().getId());
                return ResponseEntity.badRequest().build();
            }
        } else {
            AnsiColors.errorLog(logger, "Error al obtener el usuario autenticado");
            return ResponseEntity.badRequest().build();
        }
        //verificamos que no exista
        if (!chatService.existsChatByUserIdAndOfertaId(userId,ofertaID)) {
            //se crea un nuevo chat


            Chat newChat = new Chat();
            newChat.setId(UUID.randomUUID().toString()); //le ponemos un ID RANDOM con ese metodo
            newChat.setIdOferta(oferta);

            Chat chatGuardado = chatService.save(newChat);
            // ponemos el mensaje en el chat guardado
            Mensaje mensaje = new Mensaje(mensajeDto);
            mensaje.getIdChat().setId(chatGuardado.getId());
            mensaje.getIdReceptor().setId(mensajeDto.getIdReceptor());
            mensaje.getIdRemitente().setId(mensajeDto.getIdRemitente());
            //guardamos el mensaje
            saveMessage(mensaje);

            AnsiColors.successLog(logger ,"Nuevo chat creado, ID: " + chatGuardado.getId());
            //devolvemos el chatCreado
            return ResponseEntity.ok(chatGuardado);
        }
        AnsiColors.errorLog(logger,"El usuario ya tiene chat creado con la oferta");
        throw MensajeException.chatYaCreado(userId,ofertaID);

    }

    @PostMapping("/save")
    public ResponseEntity<Mensaje> saveMessage( Mensaje mensaje){
        //verificamos que no existe ese id en la base de datos y si existe
        //genramos otro UUIID en el buble
       while (mensajeService.existsMensajeByIdIgnoreCase(mensaje.getId())){
          mensaje.setId(UUID.randomUUID().toString());
          AnsiColors.errorLog( logger, "El mensaje ya existe con ID: " + mensaje.getId());
       }
        AnsiColors.successLog( logger, "Nuevo mensaje creado, ID: " + mensaje.getId());
        return ResponseEntity.ok(mensajeService.save(mensaje));
    }
    @PostMapping("/update")
    public ResponseEntity<Mensaje> updateMessage(@RequestBody MessageDto mensajeDto){
       //conseguimos el chat para poder guardarlo
//        Chat chat = chatService.findById(mensajeDto.getIdChat())
//                .orElseThrow(() -> ChatException.chatNoEncontrado(Long.valueOf(mensajeDto.getIdChat())));
//        User remitente = userService.findById(mensajeDto.getIdRemitente())
//                .orElseThrow(() -> UserException.usuarioNoEncontradoID(mensajeDto.getIdRemitente()));
//        User receptor = userService.findById(mensajeDto.getIdReceptor())
//                .orElseThrow(() -> UserException.usuarioNoEncontradoID(mensajeDto.getIdReceptor()));
//
//        Mensaje mensaje = new Mensaje(mensajeDto);
//        mensaje.setIdChat(chat);
//        mensaje.setIdRemitente(remitente);
//        mensaje.setIdReceptor(receptor);
        Mensaje mensaje = mensajeService.findById(mensajeDto.getId()) //todo: hacer excepcion para mensaje no encontrado
                        .orElseThrow(() -> MensajeException.remitenteNoEncontrado(Integer.valueOf(mensajeDto.getId())));
        //lo ponemos como leido el mensaje
        mensaje.setLeido((byte)1);
        AnsiColors.successLog( logger, "Nuevo mensaje actualizado, ID: " + mensaje.getId());
        return ResponseEntity.ok(mensajeService.save(mensaje));
    }


}
