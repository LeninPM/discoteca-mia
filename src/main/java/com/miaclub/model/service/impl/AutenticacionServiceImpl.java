package com.miaclub.model.service.impl;

import com.miaclub.model.dto.CambiarContrasenaDTO;
import com.miaclub.model.dto.IniciarSesionDTO;
import com.miaclub.model.entity.Usuario;
import com.miaclub.model.evento.OperacionRealizadaEvent;
import com.miaclub.model.exception.ReglaNegocioException;
import com.miaclub.model.mapper.UsuarioMapper;
import com.miaclub.model.repository.IUsuarioRepository;
import com.miaclub.model.service.IAutenticacionService;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
public class AutenticacionServiceImpl implements IAutenticacionService {


    private final IUsuarioRepository usuarioRepository;
    private final UsuarioMapper mapper;
    private final PasswordEncoder encoder;
    private final ApplicationEventPublisher eventos;

    public AutenticacionServiceImpl(IUsuarioRepository usuarioRepository, UsuarioMapper mapper,
                                    PasswordEncoder encoder, ApplicationEventPublisher eventos) {
        this.usuarioRepository = usuarioRepository;
        this.mapper = mapper;
        this.encoder = encoder;
        this.eventos = eventos;
    }

    @Override
    @Transactional
    public Usuario iniciarSesion(IniciarSesionDTO dto) {
        // Validar credenciales del usuario
        Usuario usuario = usuarioRepository.findByCorreo(dto.getCorreo().trim()).orElse(null);
        if (usuario == null || !encoder.matches(dto.getContrasena(), usuario.getContrasena())) {
            throw new ReglaNegocioException("Credenciales incorrectas");   // ¿Correo y contraseña coinciden? -> no
        }
        // [verificar] No está en el DAS v6: agregar la decisión "¿El usuario está activo?" y su mensaje.
        // Va después de la contraseña para no revelar qué cuentas existen o están suspendidas.
        if (!"Activo".equals(usuario.getEstado())) {
            throw new ReglaNegocioException("El usuario está suspendido");
        }
        eventos.publishEvent(new OperacionRealizadaEvent("Iniciar Sesión", usuario.getCorreo(),
                "Ingreso con el rol " + usuario.getRol()));
        return mapper.aSesion(usuario);
    }

    @Override
    @Transactional
    public void cambiarContrasena(CambiarContrasenaDTO dto, Long idUsuario) {
        Usuario usuario = usuarioRepository.findById(idUsuario).orElseThrow();
        if (!encoder.matches(dto.getContrasenaActual(), usuario.getContrasena())) {
            throw new ReglaNegocioException("La contraseña actual es incorrecta");
        }
        if (!dto.getNuevaContrasena().equals(dto.getConfirmarContrasena())) {
            throw new ReglaNegocioException("Las contraseñas nuevas no coinciden");
        }
        if (dto.getNuevaContrasena().length() < 12) {
            throw new ReglaNegocioException("La contraseña debe tener al menos 12 caracteres");
        }
        usuario.setContrasena(encoder.encode(dto.getNuevaContrasena()));   // Actualizar contraseña del usuario
        eventos.publishEvent(new OperacionRealizadaEvent("Cambiar Contraseña", usuario.getCorreo(), "Cambio de contraseña"));
    }

    @Override
    @Transactional
    public void restablecerContrasenaPorAdministrador(Long idUsuario, String nuevaContrasena,
                                                       String confirmarContrasena, String administrador) {
        Usuario usuario = usuarioRepository.findById(idUsuario)
                .orElseThrow(() -> new ReglaNegocioException("El usuario seleccionado no existe"));
        if (nuevaContrasena == null || nuevaContrasena.length() < 12) {
            throw new ReglaNegocioException("La contraseña debe tener al menos 12 caracteres");
        }
        if (!nuevaContrasena.equals(confirmarContrasena)) {
            throw new ReglaNegocioException("Las contraseñas no coinciden");
        }
        usuario.setContrasena(encoder.encode(nuevaContrasena));
        eventos.publishEvent(new OperacionRealizadaEvent("Restablecer Contraseña", administrador,
                "El administrador restableció la contraseña de " + usuario.getCorreo()));
    }
}
