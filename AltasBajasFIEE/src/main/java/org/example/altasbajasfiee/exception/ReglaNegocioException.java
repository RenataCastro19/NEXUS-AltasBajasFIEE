package org.example.altasbajasfiee.exception;

//SOLO ES EL AVISO, MOTIVO DEL PROBLEMA COMO TEXTO NO DECIDE QUE HACER CON EL PROBLEMA
//aqui se gurardan las excepciones propias del proyecto
//extend RuntimeException hace que la clase herede all el comportamiendo de una excepcion
public class ReglaNegocioException extends RuntimeException{

    //constructor recibe el motivo del erro con texto
    public ReglaNegocioException(String mensaje){
        //pasa el texto al contructor e la clase padre(runtime) que lo guarda despues lee con getmessage
        super(mensaje);

    }
}
