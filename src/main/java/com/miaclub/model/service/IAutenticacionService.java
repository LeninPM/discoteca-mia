package com.miaclub.model.service;

import com.miaclub.model.dto.RecuperarContrasenaDTO;
import com.miaclub.model.dto.CambiarContrasenaDTO;
import com.miaclub.model.dto.IniciarSesionDTO;
import com.miaclub.model.entity.Usuario;

public interface IAutenticacionService {

    /** Devuelve el usuario para la sesión o lanza ReglaNegocioException si las credenciales no coinciden. */
    Usuario iniciarSesion(IniciarSesionDTO dto);

    void cambiarContrasena(CambiarContrasenaDTO dto, Long idUsuario);

    /** Recuperar Contraseña, formulario "Recuperar contraseña". Devuelve el código del correo simulado. */
    String enviarCodigo(RecuperarContrasenaDTO dto);

    /** Recuperar Contraseña, formulario "Verificar código". */
    void restablecerContrasena(RecuperarContrasenaDTO dto, String correo);
}
