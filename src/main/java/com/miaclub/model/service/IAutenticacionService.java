package com.miaclub.model.service;

import com.miaclub.model.dto.CambiarContrasenaDTO;
import com.miaclub.model.dto.IniciarSesionDTO;
import com.miaclub.model.entity.Usuario;

public interface IAutenticacionService {

    /** Devuelve el usuario para la sesión o lanza ReglaNegocioException si las credenciales no coinciden. */
    Usuario iniciarSesion(IniciarSesionDTO dto);

    void cambiarContrasena(CambiarContrasenaDTO dto, Long idUsuario);

    /** Restablecimiento asistido: solo el Administrador de Sistemas puede solicitarlo. */
    void restablecerContrasenaPorAdministrador(Long idUsuario, String nuevaContrasena,
                                                String confirmarContrasena, String administrador);
}
