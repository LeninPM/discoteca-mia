package com.miaclub.model.mapper;

import com.miaclub.model.dto.GestionarUsuarioDTO;
import com.miaclub.model.dto.RegistrarUsuarioDTO;
import com.miaclub.model.entity.Usuario;
import org.springframework.stereotype.Component;

@Component
public class UsuarioMapper {

    /** Copia del usuario para guardarla en la sesión, sin la contraseña. */
    public Usuario aSesion(Usuario usuario) {
        Usuario sesion = new Usuario();
        sesion.setIdUsuario(usuario.getIdUsuario());
        sesion.setNombres(usuario.getNombres());
        sesion.setApellidos(usuario.getApellidos());
        sesion.setDni(usuario.getDni());   // para llenar los datos del cliente en Registrar Reserva
        sesion.setCorreo(usuario.getCorreo());
        sesion.setEstado(usuario.getEstado());
        sesion.setRol(usuario.getRol());
        return sesion;
    }

    /** Registrar Usuario. La contraseña la cifra el servicio. */
    public Usuario aEntidad(RegistrarUsuarioDTO dto) {
        Usuario usuario = new Usuario();
        usuario.setNombres(dto.getNombres().trim());
        usuario.setDni(dto.getDni().trim());
        usuario.setCorreo(dto.getCorreo().trim());
        return usuario;
    }

    /** Gestionar Usuario: llena el formulario con los datos actuales. */
    public GestionarUsuarioDTO aGestion(Usuario usuario) {
        GestionarUsuarioDTO dto = new GestionarUsuarioDTO();
        dto.setIdUsuario(usuario.getIdUsuario());
        dto.setNombres(usuario.getNombres());
        dto.setDni(usuario.getDni());
        dto.setCorreo(usuario.getCorreo());
        dto.setEstado(usuario.getEstado());
        dto.setRol(usuario.getRol());
        return dto;
    }

    /** Gestionar Usuario: pasa los cambios del formulario a la entidad. */
    public void actualizar(GestionarUsuarioDTO dto, Usuario usuario) {
        usuario.setNombres(dto.getNombres().trim());
        usuario.setDni(dto.getDni().trim());
        usuario.setCorreo(dto.getCorreo().trim());
        usuario.setEstado(dto.getEstado());
        usuario.setRol(dto.getRol());
    }
}
