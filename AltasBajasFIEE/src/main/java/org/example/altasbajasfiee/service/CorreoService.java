package org.example.altasbajasfiee.service;


import org.example.altasbajasfiee.model.Proposito;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;



@Service
public class CorreoService {

    //obj para escribir mensajes en la consola pq de momento no tenemos correo
    private static final Logger log = LoggerFactory.getLogger(CorreoService.class);

    //lee el interruptor de aplicatio.properties, para saber si tenemos o no correo
    @Value("${nexus.correo.habilitado:false}")
    private boolean habilitado;


    //metodo que envia el codigo de verificacion
    public void enviarCodigo(String correo, String codigo, Proposito proposito) {

        //texto que se usa segun el proposito
        String motivo= proposito == Proposito.REGISTRO ? "registrarte en NEXUS" : "cambiar tu contraseña de NEXUS";

        if(!habilitado){
            log.info("Código para {}: {} - para {}", correo, codigo, motivo);
            return;
        }

        throw new IllegalStateException("El envio de correo aun no esta configurado");

    }


}
