package com.miaclub.model.service;

import com.miaclub.model.dto.GestionarUsuarioDTO;
import com.miaclub.model.dto.RegistrarUsuarioDTO;
import com.miaclub.model.entity.Usuario;

import java.util.List;

public interface IUsuarioService {

    void registrarUsuario(RegistrarUsuarioDTO dto);

    /** Grilla "Usuarios" de Gestionar Usuario. */
    List<Usuario> listarUsuarios();

    GestionarUsuarioDTO buscarParaGestion(Long idUsuario);

    /** administrador: correo del usuario de la sesión, para el log. */
    void actualizarUsuario(GestionarUsuarioDTO dto, String administrador);
}
