package com.miaclub.model.mapper;

import com.miaclub.model.entity.Promotor;
import com.miaclub.model.entity.Usuario;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
public class PromotorMapper {

    /** Promotor que se crea cuando un usuario recibe el rol "Promotor". */
    public Promotor desdeUsuario(Usuario usuario) {
        Promotor promotor = new Promotor();
        promotor.setIdUsuario(usuario.getIdUsuario());
        promotor.setNombres(usuario.getNombres());
        return promotor;
    }

    /** Opciones de la lista de casillas / cuadro combinado "Promotores": id -> nombre. */
    public Map<Long, String> aOpciones(List<Promotor> promotores) {
        Map<Long, String> opciones = new LinkedHashMap<>();
        promotores.forEach(p -> opciones.put(p.getIdPromotor(), p.getNombres()));
        return opciones;
    }
}
