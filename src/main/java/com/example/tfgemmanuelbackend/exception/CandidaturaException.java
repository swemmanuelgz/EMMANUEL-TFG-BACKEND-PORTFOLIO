package com.example.tfgemmanuelbackend.exception;

import lombok.Getter;

@Getter
public class CandidaturaException extends RuntimeException {
    //todo : hacer excecion por si se modifica una candidatura aceptada
   private final  String codigo;
    // Códigos de error para candidaturas
    public static final String USUARIO_NO_ENCONTRADO = "CANDIDATURA-001";
    public static final String OFERTA_NO_ENCONTRADA = "CANDIDATURA-002";
    public static final String CANDIDATURA_DUPLICADA = "CANDIDATURA-003";
    public static final String EMPRESARIO_NO_PUEDE_POSTULAR = "CANDIDATURA-004";
    public static final String ERROR_GUARDADO = "CANDIDATURA-005";
    public static final String  BD_VACIA   = "CANDIDATURA-006";
    public static final String  CANDIDATURAS_NO_ENCONTRADAS = "CANDIDATURA-007";
    public static final String CANDIDATURA_YA_ACEPTADA = "CANDIDATURA-008";

    private CandidaturaException(String message,String codigo) {
        super(message);
        this.codigo = codigo;
    }

    //excepciones específicas
    public static CandidaturaException usuarioNoEncontrado(Integer userID){
       return new CandidaturaException("Usuario no encontrado con ID: "+userID, USUARIO_NO_ENCONTRADO);
    }

    public static CandidaturaException ofertaNoEncontrada(Integer ofertaID){
        return new CandidaturaException("Oferta no encontrada con ID: "+ofertaID, OFERTA_NO_ENCONTRADA);
    }

    public static  CandidaturaException candidaturaDuplicada(Integer userID,Integer ofertaID){
        return new CandidaturaException("Candidatura duplicada en Oferta: "+ofertaID+" UsuarioID: "+userID,CANDIDATURA_DUPLICADA);
    }
    public static CandidaturaException empresarioNoPuedePostular(Integer userID){
        return new CandidaturaException("El usuario con ID: "+userID+" no puede postular a esta oferta, empresas no postulan", EMPRESARIO_NO_PUEDE_POSTULAR);
    }
    public static CandidaturaException errorGuardado(String message){
        return new CandidaturaException("Error al guardar candidatura: "+message, ERROR_GUARDADO);
    }
    public static CandidaturaException bdVacia(){
        return new CandidaturaException("No hay candidaturas en la base de datos", BD_VACIA);
    }
    public static CandidaturaException candidaturasNoEncontradas(){
        return new CandidaturaException("No se han encontrado candidaturas: ", CANDIDATURAS_NO_ENCONTRADAS);
    }
    //EXCEPCION cuando la candidatura ya está aceptada no se puede revertir
    public static CandidaturaException candidaturaYaAceptada(String id){
        return new CandidaturaException("La candidatura ya ha sido aceptada con ID: "+id, CANDIDATURA_YA_ACEPTADA);
    }

}
