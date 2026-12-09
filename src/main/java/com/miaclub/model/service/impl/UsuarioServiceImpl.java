package com.miaclub.model.service.impl;

import com.miaclub.model.dto.GestionarUsuarioDTO;
import com.miaclub.model.dto.RegistrarUsuarioDTO;
import com.miaclub.model.entity.Usuario;
import com.miaclub.model.evento.OperacionRealizadaEvent;
import com.miaclub.model.exception.ReglaNegocioException;
import com.miaclub.model.mapper.PromotorMapper;
import com.miaclub.model.mapper.UsuarioMapper;
import com.miaclub.model.repository.IPromotorRepository;
import com.miaclub.model.repository.IUsuarioRepository;
import com.miaclub.model.service.IUsuarioService;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UsuarioServiceImpl implements IUsuarioService {

    private final IUsuarioRepository usuarioRepository;
    private final IPromotorRepository promotorRepository;
    private final UsuarioMapper mapper;
    private final PromotorMapper promotorMapper;
    private final PasswordEncoder encoder;
    private final ApplicationEventPublisher eventos;

    public UsuarioServiceImpl(IUsuarioRepository usuarioRepository, IPromotorRepository promotorRepository,
                              UsuarioMapper mapper, PromotorMapper promotorMapper,
                              PasswordEncoder encoder, ApplicationEventPublisher eventos) {
        this.usuarioRepository = usuarioRepository;
        this.promotorRepository = promotorRepository;
        this.mapper = mapper;
        this.promotorMapper = promotorMapper;
        this.encoder = encoder;
        this.eventos = eventos;
    }

    @Override
    @Transactional
    public void registrarUsuario(RegistrarUsuarioDTO dto) {
        if (!dto.getContrasena().equals(dto.getConfirmarContrasena())) {
            throw new ReglaNegocioException("Las contraseñas no coinciden");
        }
        if (usuarioRepository.existsByDniOrCorreo(dto.getDni().trim(), dto.getCorreo().trim())) {
            throw new ReglaNegocioException("El usuario ya se encuentra registrado");
        }
        Usuario usuario = mapper.aEntidad(dto);
        usuario.setContrasena(encoder.encode(dto.getContrasena()));
        usuario.setEstado("Activo");
        // Quien se registra es un cliente (actor Usuario): puede reservar. El administrador puede darle un rol del personal
        usuario.setRol(Usuario.CLIENTE);
        usuarioRepository.save(usuario);
        eventos.publishEvent(new OperacionRealizadaEvent("Registrar Usuario", usuario.getCorreo(), "Nuevo usuario con rol " + Usuario.CLIENTE));
    }

    /** Cargo que va en el correo del personal (nombre_cargo@discotecamia.test.com). [verificar] */
    private static final java.util.Map<String, String> CARGO_CORREO = java.util.Map.of(
            "Administrador General", "general", "Administrador de Eventos", "eventos",
            "Administrador de Sistemas", "sistemas", "Encargado de Almacén", "almacen",
            "Encargado de Reservas", "reservas", "Seguridad", "seguridad",
            "Cajero", "cajero", "Bartender", "bartender", "Promotor", "promotor");

    private boolean esRolPersonal(String rol) {
        return CARGO_CORREO.containsKey(rol);
    }

    private String generarCorreoPersonal(String nombres, String rol, Long idActual) {
        String nombre = java.text.Normalizer.normalize(nombres.trim().toLowerCase(java.util.Locale.ROOT),
                java.text.Normalizer.Form.NFD).replaceAll("\\p{M}", "")
                .split("\\s+")[0].replaceAll("[^a-z0-9._-]", "");
        String cargo = CARGO_CORREO.get(rol);
        String base = (nombre.isBlank() ? "trabajador" : nombre) + "_" + cargo;
        String correo = base + "@discotecamia.test.com";
        int consecutivo = 2;
        while (usuarioRepository.findByCorreo(correo)
                .filter(existente -> !existente.getIdUsuario().equals(idActual)).isPresent()) {
            correo = base + consecutivo++ + "@discotecamia.test.com";
        }
        return correo;
    }

    @Override
    public List<Usuario> listarUsuarios() {
        return usuarioRepository.findAllByOrderByCorreoAsc();
    }

    @Override
    public GestionarUsuarioDTO buscarParaGestion(Long idUsuario) {
        return usuarioRepository.findById(idUsuario).map(mapper::aGestion)
                .orElseThrow(() -> new ReglaNegocioException("Seleccione un usuario de la grilla"));   // [verificar] mensaje
    }

    @Override
    @Transactional
    public void actualizarUsuario(GestionarUsuarioDTO dto, String administrador) {
        boolean datosValidos = dto.getDni().trim().matches("\\d{8}")
                && dto.getCorreo().trim().matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")
                && Usuario.ESTADOS.contains(dto.getEstado()) && Usuario.ROLES.contains(dto.getRol());
        if (!datosValidos) {
            throw new ReglaNegocioException("Los datos no son válidos");   // ¿Formato de DNI y correo válido? -> no
        }
        // [verificar] no está en el DAS v6; sin esto la base rechaza un DNI o correo repetido. Mensaje tomado de Registrar Usuario
        if (usuarioRepository.existsByDniAndIdUsuarioNot(dto.getDni().trim(), dto.getIdUsuario())
                || usuarioRepository.existsByCorreoAndIdUsuarioNot(dto.getCorreo().trim(), dto.getIdUsuario())) {
            throw new ReglaNegocioException("El usuario ya se encuentra registrado");
        }
        Usuario usuario = usuarioRepository.findById(dto.getIdUsuario())
                .orElseThrow(() -> new ReglaNegocioException("Seleccione un usuario de la grilla"));
        // [verificar] No está en el DAS v6: el administrador no puede quitarse el rol ni suspenderse,
        // porque se quedaría fuera y nadie más podría gestionar usuarios
        boolean esElMismo = usuario.getCorreo().equals(administrador);
        if (esElMismo && (!dto.getRol().equals(usuario.getRol()) || !"Activo".equals(dto.getEstado()))) {
            throw new ReglaNegocioException("No puede cambiar su propio rol ni suspender su propia cuenta");
        }
        String rolAnterior = usuario.getRol();
        mapper.actualizar(dto, usuario);   // Asignar privilegios del rol seleccionado y actualizar datos del usuario
        // Cada trabajador tiene cuenta individual. Al convertir un cliente en personal se genera
        // un correo único basado en nombre + cargo; no se comparten credenciales entre trabajadores.
        if (esRolPersonal(usuario.getRol()) && !usuario.getRol().equals(rolAnterior)) {
            usuario.setCorreo(generarCorreoPersonal(usuario.getNombres(), usuario.getRol(), usuario.getIdUsuario()));
        }
        // [verificar] Ningún CUS da de alta promotores: se crea su registro la primera vez que recibe el rol
        if ("Promotor".equals(usuario.getRol()) && !promotorRepository.existsByIdUsuario(usuario.getIdUsuario())) {
            promotorRepository.save(promotorMapper.desdeUsuario(usuario));
        }
        eventos.publishEvent(new OperacionRealizadaEvent("Gestionar Usuario", administrador,
                "Usuario " + usuario.getCorreo() + ": rol " + usuario.getRol() + ", " + usuario.getEstado()));
    }
}
