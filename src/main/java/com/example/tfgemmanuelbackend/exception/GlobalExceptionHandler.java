package com.example.tfgemmanuelbackend.exception;

import com.example.tfgemmanuelbackend.utils.AnsiColors;
import org.springframework.expression.spel.SpelEvaluationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import javax.management.relation.InvalidRoleInfoException;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Logger;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private Logger logger = Logger.getLogger(getClass().getName());

    @ExceptionHandler(BaseException.class)
    public ResponseEntity<ErrorResponse> handleBaseException(BaseException ex){
        ErrorResponse response = new ErrorResponse(HttpStatus.BAD_REQUEST.value(),ex.getMessage());
        AnsiColors.errorLog(logger,ex.getMessage());
        return new ResponseEntity<>(response,HttpStatus.BAD_REQUEST);
    }
    @ExceptionHandler({AccessDeniedException.class, AuthorizationDeniedException.class})
    public ResponseEntity<Map<String, Object>> handleAccessDeniedException(Exception ex) {
        Map<String, Object> response = new HashMap<>();
        response.put("codigo", HttpStatus.FORBIDDEN.value());
        response.put("mensaje", "Acceso denegado: No tienes permiso para acceder a este recurso");
        response.put("status", HttpStatus.FORBIDDEN.value());

        AnsiColors.errorLog(logger, "Acceso denegado: " + ex.getMessage());
        return new ResponseEntity<>(response, HttpStatus.FORBIDDEN);
    }
    @ExceptionHandler(SpelEvaluationException.class)
    public ResponseEntity<Map<String, Object>> handleSpelEvaluationException(SpelEvaluationException ex) {
        Map<String, Object> response = new HashMap<>();

        // Si el error es sobre el token (id no encontrado en un String)
        if (ex.getMessage().contains("'id' cannot be found on object of type 'java.lang.String'")) {
            response.put("codigo", HttpStatus.UNAUTHORIZED.value());
            response.put("mensaje", "Token expirado o inválido");
            response.put("status", HttpStatus.UNAUTHORIZED.value());

            AnsiColors.errorLog(logger, "Token expirado o inválido: " + ex.getMessage());
            return new ResponseEntity<>(response, HttpStatus.UNAUTHORIZED);
        }

        // Para otros errores de evaluación de expresiones
        response.put("codigo", HttpStatus.BAD_REQUEST.value());
        response.put("mensaje", "Error en la evaluación de expresión: " + ex.getMessage());
        response.put("status", HttpStatus.BAD_REQUEST.value());

        AnsiColors.errorLog(logger, "Error en expresión: " + ex.getMessage());
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(Exception ex){
        ErrorResponse response = new ErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR.value(), "Error interno del servidor: "+ex.getLocalizedMessage());
        AnsiColors.errorLog(logger,ex.getMessage());
        return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationErrors(MethodArgumentNotValidException ex){
        String errorMessage = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField()+" : "+error.getDefaultMessage())
                .collect(Collectors.joining(", "));
        AnsiColors.errorLog(logger,errorMessage);
        return new ResponseEntity<>(new ErrorResponse(400,errorMessage),HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(InvalidRoleInfoException.class)
    public ResponseEntity<ErrorResponse> handleInvalidRole(InvalidRoleInfoException ex){
        ErrorResponse err = new ErrorResponse(HttpStatus.FORBIDDEN.value(), ex.getMessage());
        AnsiColors.errorLog(logger, ex.getMessage());
        return new ResponseEntity<>(err, HttpStatus.FORBIDDEN);
    }
    @ExceptionHandler(CandidaturaException.class)
    public ResponseEntity<Map<String,Object>> handleCandidaturaException(CandidaturaException ex){
        HttpStatus status;
        switch (ex.getCodigo()){
            case CandidaturaException.USUARIO_NO_ENCONTRADO :
            case CandidaturaException.OFERTA_NO_ENCONTRADA:
                status = HttpStatus.NOT_FOUND;
                break;
            case CandidaturaException.CANDIDATURA_DUPLICADA:
                status = HttpStatus.CONFLICT;
                break;
            case CandidaturaException.EMPRESARIO_NO_PUEDE_POSTULAR:
                status = HttpStatus.FORBIDDEN;
                break;
            case CandidaturaException.BD_VACIA:
                status = HttpStatus.NO_CONTENT;
                break;
            case CandidaturaException.CANDIDATURAS_NO_ENCONTRADAS:
                status = HttpStatus.NOT_FOUND;
                break;
            case CandidaturaException.CANDIDATURA_YA_ACEPTADA:
                status = HttpStatus.FORBIDDEN;
                break;
            default:
                status = HttpStatus.INTERNAL_SERVER_ERROR;
        }
        //creamos una respuetsa
        Map<String,Object> response = new HashMap<>();
        response.put("codigo",ex.getCodigo());
        response.put("mensaje",ex.getMessage());
        response.put("status",status.value());

        return new ResponseEntity<>(response,status);
    }

    @ExceptionHandler(OfertaException.class)
    public ResponseEntity<Map<String, Object>> handleOfertaException(OfertaException ex) {
        HttpStatus status;

        // Determinar el estado HTTP según el código de error
        switch (ex.getCodigo()) {
            case OfertaException.USUARIO_NO_ENCONTRADO:
            case OfertaException.OFERTA_NO_ENCONTRADA:
                status = HttpStatus.NOT_FOUND;
                break;
            case OfertaException.JSON_INVALIDO:
                status = HttpStatus.BAD_REQUEST;
                break;
            case OfertaException.ROL_INVALIDO:
                status = HttpStatus.FORBIDDEN;
                break;
            case OfertaException.TITULO_DUPLICADO:
                status = HttpStatus.CONFLICT;
                break;
            default:
                status = HttpStatus.INTERNAL_SERVER_ERROR;
        }

        // Crear respuesta
        Map<String, Object> response = new HashMap<>();
        response.put("codigo", ex.getCodigo());
        response.put("mensaje", ex.getMessage());
        response.put("status", status.value());

        return new ResponseEntity<>(response, status);
    }
    @ExceptionHandler(UserException.class)
    public ResponseEntity<Map<String,Object>> handleUserException(UserException ex){
        HttpStatus status;

        switch (ex.getCodigo()){
            case UserException.USUARIO_NO_ENCONTRADO :
                status = HttpStatus.NOT_FOUND;
                break;
            case UserException.USUARIO_YA_EXISTE:
                status = HttpStatus.CONFLICT;
                break;
            case UserException.USERDTO_BAD_FORMAT:
                status = HttpStatus.BAD_REQUEST;
                break;
            case UserException.USUARIO_PASSWORD_INCORRECTO:
                status = HttpStatus.UNAUTHORIZED;
                break;
            default:
                status = HttpStatus.INTERNAL_SERVER_ERROR;
        }

        Map<String,Object> response = new HashMap<>();
        response.put("codigo",ex.getCodigo());
        response.put("mensaje",ex.getMessage());
        response.put("status",status.value());

        return new ResponseEntity<>(response,status);
    }

    @ExceptionHandler(MensajeException.class)
    public ResponseEntity<Map<String, Object>> handleMensajeException(MensajeException ex) {
        HttpStatus status;
        switch (ex.getCodigo()) {
            case MensajeException.MENSAJE_VACIO:
            case MensajeException.CHAT_YA_CREADO:
                status = HttpStatus.BAD_REQUEST;
                break;
            case MensajeException.REMITENTE_NO_ENCONTRADO:
            case MensajeException.DESTINATARIO_NO_ENCONTRADO:
            case MensajeException.CHAT_NO_ENCONTRADO_PARA_MENSAJE:
                status = HttpStatus.NOT_FOUND;
                break;
            case MensajeException.ERROR_GUARDADO_MENSAJE:
                status = HttpStatus.INTERNAL_SERVER_ERROR;
                break;
            default:
                status = HttpStatus.INTERNAL_SERVER_ERROR;
        }
        Map<String, Object> response = new HashMap<>();
        response.put("codigo", ex.getCodigo());
        response.put("mensaje", ex.getMessage());
        response.put("status", status.value());
        return new ResponseEntity<>(response, status);
    }

    @ExceptionHandler(ChatException.class)
    public ResponseEntity<Map<String, Object>> handleChatException(ChatException ex) {
        HttpStatus status;
        switch (ex.getCodigo()) {
            case ChatException.CHAT_NO_ENCONTRADO:
                status = HttpStatus.NOT_FOUND;
                break;
            case ChatException.USUARIO_NO_EN_CHAT:
                status = HttpStatus.FORBIDDEN;
                break;
            case ChatException.PARTICIPANTES_INVALIDOS:
                status = HttpStatus.BAD_REQUEST;
                break;
            case ChatException.CHAT_YA_EXISTE:
                status = HttpStatus.CONFLICT;
                break;
            case ChatException.ERROR_CREACION_CHAT:
                status = HttpStatus.INTERNAL_SERVER_ERROR;
                break;
            default:
                status = HttpStatus.INTERNAL_SERVER_ERROR;
        }
        Map<String, Object> response = new HashMap<>();
        response.put("codigo", ex.getCodigo());
        response.put("mensaje", ex.getMessage());
        response.put("status", status.value());
        return new ResponseEntity<>(response, status);
    }

    @ExceptionHandler(CategoriaException.class)
    public ResponseEntity<Map<String, Object>> handleCategoriaException(CategoriaException ex) {
        HttpStatus status;
        switch (ex.getCodigo()) {
            case CategoriaException.CATEGORIA_NO_ENCONTRADA:
            case CategoriaException.SUBCATEGORIA_NO_ENCONTRADA:
                status = HttpStatus.NOT_FOUND;
                break;
            case CategoriaException.CATEGORIA_YA_EXISTE:
            case CategoriaException.SUBCATEGORIA_YA_EXISTE:
                status = HttpStatus.CONFLICT;
                break;
            case CategoriaException.ERROR_GUARDADO_CATEGORIA:
                status = HttpStatus.INTERNAL_SERVER_ERROR;
                break;
            default:
                status = HttpStatus.INTERNAL_SERVER_ERROR;
        }
        Map<String, Object> response = new HashMap<>();
        response.put("codigo", ex.getCodigo());
        response.put("mensaje", ex.getMessage());
        response.put("status", status.value());
        return new ResponseEntity<>(response, status);
    }
    @ExceptionHandler(FileDataException.class)
    public ResponseEntity<Map<String, Object>> handleFileDataException(FileDataException ex) {
        HttpStatus status;
        switch (ex.getCodigo()) {
            case FileDataException.ARCHIVO_NO_ENCONTRADO:
                status = HttpStatus.NOT_FOUND;
                break;
            case FileDataException.FORMATO_INVALIDO:
            case FileDataException.TAMAÑO_EXCEDIDO:
                status = HttpStatus.BAD_REQUEST;
                break;
            case FileDataException.ERROR_SUBIDA_ARCHIVO:
            case FileDataException.ERROR_ELIMINAR_ARCHIVO:
            case FileDataException.ERROR_DESCARGAR_ARCHIVO:
            case FileDataException.ARCHIVO_CORRUPTO:
                status = HttpStatus.INTERNAL_SERVER_ERROR;
                break;
            default:
                status = HttpStatus.INTERNAL_SERVER_ERROR;
        }
        Map<String, Object> response = new HashMap<>();
        response.put("codigo", ex.getCodigo());
        response.put("mensaje", ex.getMessage());
        response.put("status", status.value());
        return new ResponseEntity<>(response, status);
    }

    @ExceptionHandler(ValoracionException.class)
    public ResponseEntity<Map<String, Object>> handleValoracionException(ValoracionException ex) {
        HttpStatus status;
        switch (ex.getCodigo()) {
            case ValoracionException.VALORACION_NO_ENCONTRADA:
            case ValoracionException.USUARIO_NO_ENCONTRADO:
            case ValoracionException.ENTIDAD_NO_ENCONTRADA:
                status = HttpStatus.NOT_FOUND;
                break;
            case ValoracionException.VALORACION_YA_EXISTE:
                status = HttpStatus.CONFLICT;
                break;
            case ValoracionException.USUARIO_NO_AUTORIZADO:
                status = HttpStatus.FORBIDDEN;
                break;
            case ValoracionException.PUNTUACION_INVALIDA:
                status = HttpStatus.BAD_REQUEST;
                break;
            case ValoracionException.ERROR_GUARDADO_VALORACION:
                status = HttpStatus.INTERNAL_SERVER_ERROR;
                break;
            default:
                status = HttpStatus.INTERNAL_SERVER_ERROR;
        }
        Map<String, Object> response = new HashMap<>();
        response.put("codigo", ex.getCodigo());
        response.put("mensaje", ex.getMessage());
        response.put("status", status.value());
        return new ResponseEntity<>(response, status);
    }

    @ExceptionHandler(ConfigException.class)
    public ResponseEntity<Map<String, Object>> handleConfigException(ConfigException ex) {
        HttpStatus status;
        switch (ex.getCodigo()) {
            case ConfigException.CONFIG_NO_ENCONTRADA:
            case ConfigException.USUARIO_NO_ENCONTRADO:
                status = HttpStatus.NOT_FOUND;
                break;
            case ConfigException.TEMA_INVALIDO:
            case ConfigException.IDIOMA_INVALIDO:
                status = HttpStatus.BAD_REQUEST;
                break;
            case ConfigException.ERROR_GUARDADO_CONFIG:
                status = HttpStatus.INTERNAL_SERVER_ERROR;
                break;
            default:
                status = HttpStatus.INTERNAL_SERVER_ERROR;
        }
        Map<String, Object> response = new HashMap<>();
        response.put("codigo", ex.getCodigo());
        response.put("mensaje", ex.getMessage());
        response.put("status", status.value());
        return new ResponseEntity<>(response, status);
    }

    @ExceptionHandler(TokenException.class)
    public ResponseEntity<Map<String, Object>> handleTokenException(TokenException ex) {
        HttpStatus status;

        switch (ex.getCodigo()) {
            case TokenException.TOKEN_EXPIRADO:
            case TokenException.TOKEN_INVALIDO:
            case TokenException.TOKEN_NO_PROPORCIONADO:
            case TokenException.REFRESH_TOKEN_EXPIRADO:
            case TokenException.REFRESH_TOKEN_INVALIDO:
            case TokenException.FIRMA_TOKEN_INVALIDA:
                status = HttpStatus.UNAUTHORIZED;
                break;
            case TokenException.TOKEN_MALFORMADO:
                status = HttpStatus.BAD_REQUEST;
                break;
            case TokenException.NO_AUTORIZADO:
                status = HttpStatus.FORBIDDEN;
                break;
            default:
                status = HttpStatus.INTERNAL_SERVER_ERROR;
        }

        Map<String, Object> response = new HashMap<>();
        response.put("codigo", ex.getCodigo());
        response.put("mensaje", ex.getMessage());
        response.put("status", status.value());

        return new ResponseEntity<>(response, status);
    }
}