package org.example.altasbajasfiee.controller;


import org.example.altasbajasfiee.dto.GrupoOfertaDTO;
import org.example.altasbajasfiee.service.OfertaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
/*
* expone la oferta de grupo como api rest
* recibe la peticion y la delega en ofertaService
* */
@RestController
@RequestMapping("/api")
public class OfertaController {

    @Autowired
    private OfertaService ofertaService;

    //metodo que devuelve la lista de grupos
    @GetMapping("/periodos/{idPeriodo}/grupos")
    public List<GrupoOfertaDTO> grupos(@PathVariable Integer idPeriodo){
        return ofertaService.obtenerOferta(idPeriodo);
    }


}
