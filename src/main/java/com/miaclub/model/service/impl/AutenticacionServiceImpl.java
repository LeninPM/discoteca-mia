package com.miaclub.model.service.impl;

import com.miaclub.model.dto.CambiarContrasenaDTO;
import com.miaclub.model.dto.IniciarSesionDTO;
import com.miaclub.model.dto.RecuperarContrasenaDTO;
import com.miaclub.model.entity.Usuario;
import com.miaclub.model.evento.OperacionRealizadaEvent;
import com.miaclub.model.exception.ReglaNegocioException;
import com.miaclub.model.mapper.UsuarioMapper;
import com.miaclub.model.repository.IUsuarioRepository;
import com.miaclub.model.service.IAutenticacionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;

@Service
public class AutenticacionServiceImpl implements IAutenticacionService {

    private static final Logger log = LoggerFactory.getLogger(AutenticacionServiceImpl.class);
    private static final int MINUTOS_CODIGO = 15;   // [verificar] vigencia del código
    private static final int MAX_INTENTOS_CODIGO = 5;   // [verificar] intentos fallidos antes de anular el código

    private final IUsuarioRepository usuarioRepository;
    private final UsuarioMapper mapper;
    private final PasswordEncoder encoder;
    private final ApplicationEventPublisher eventos;
    private final SecureRandom aleatorio = new SecureRandom();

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
    public void enviarCodigo(RecuperarContrasenaDTO dto) {
        Usuario usuario = usuarioRepository.findByCorreo(dto.getCorreo().trim())
                .orElseThrow(() -> new ReglaNegocioException("El correo no está registrado"));
        String codigo = String.format("%06d", aleatorio.nextInt(1_000_000));
        usuario.setCodigoRecuperacion(encoder.encode(codigo));
        usuario.setCodigoVence(LocalDateTime.now().plusMinutes(MINUTOS_CODIGO));
        usuario.setIntentosCodigo(0);
        // Enviar código de verificación al correo. [verificar] Envío SIMULADO: se muestra en la consola.
        // Para enviarlo de verdad hace falta spring-boot-starter-mail y una cuenta de correo (clave en variable de entorno).
        log.warn("[correo simulado] Código de verificación para {}: {}", usuario.getCorreo(), codigo);
        eventos.publishEvent(new OperacionRealizadaEvent("Recuperar Contraseña", usuario.getCorreo(),
                "Envío de código de verificación"));
    }

    /** noRollbackFor: el intento fallido debe quedar guardado aunque se muestre el mensaje de error. */
    @Override
    @Transactional(noRollbackFor = ReglaNegocioException.class)
    public void restablecerContrasena(RecuperarContrasenaDTO dto, String correo) {
        Usuario usuario = usuarioRepository.findByCorreo(correo).orElse(null);
        // ¿Código correcto y vigente? Deja de estar vigente si vence o tras MAX_INTENTOS fallos (evita probar el millón de códigos)
        boolean vigente = usuario != null && usuario.getCodigoRecuperacion() != null
                && usuario.getCodigoVence().isAfter(LocalDateTime.now())
                && intentos(usuario) < MAX_INTENTOS_CODIGO;
        if (!vigente || !encoder.matches(dto.getCodigo().trim(), usuario.getCodigoRecuperacion())) {
            if (vigente) {
                usuario.setIntentosCodigo(intentos(usuario) + 1);
                if (intentos(usuario) >= MAX_INTENTOS_CODIGO) {
                    usuario.setCodigoRecuperacion(null);   // el código ya no sirve: hay que pedir otro
                    usuario.setCodigoVence(null);
                }
            }
            throw new ReglaNegocioException("El código es incorrecto");
        }
        if (!dto.getNuevaContrasena().equals(dto.getConfirmarContrasena())) {
            throw new ReglaNegocioException("Las contraseñas no coinciden");
        }
        usuario.setContrasena(encoder.encode(dto.getNuevaContrasena()));   // Actualizar contraseña del usuario
        usuario.setCodigoRecuperacion(null);
        usuario.setCodigoVence(null);
        usuario.setIntentosCodigo(0);
        eventos.publishEvent(new OperacionRealizadaEvent("Recuperar Contraseña", usuario.getCorreo(), "Contraseña restablecida"));
    }

    private int intentos(Usuario usuario) {
        return usuario.getIntentosCodigo() == null ? 0 : usuario.getIntentosCodigo();
    }
}
