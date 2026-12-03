package com.miaclub;

import com.miaclub.model.entity.Usuario;
import com.miaclub.model.repository.IUsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Crea el primer usuario si tblUsuario está vacía, para poder entrar antes de que exista Registrar Usuario.
 * La clave NO se escribe en archivos: se toma de la variable de entorno ADMIN_PASSWORD;
 * si no existe, se genera una y se muestra una sola vez en la consola.
 * Con miaclub.usuarios-demo=true (solo en pruebas) crea además un usuario por cada rol.
 */
@Component
@org.springframework.core.annotation.Order(1)   // antes que otros arranques que necesiten usuarios
public class UsuarioInicial implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(UsuarioInicial.class);

    /** Actores que heredan de Usuario en el modelo de CUS v6 -> correo de prueba. */
    private static final Map<String, String> ROLES_DEMO = new LinkedHashMap<>();
    static {
        ROLES_DEMO.put("Administrador General", "general");
        ROLES_DEMO.put("Administrador de Eventos", "eventos");
        ROLES_DEMO.put("Encargado de Almacén", "almacen");
        ROLES_DEMO.put("Encargado de Reservas", "reservas");
        ROLES_DEMO.put("Seguridad", "seguridad");
        ROLES_DEMO.put("Cajero", "cajero");
        ROLES_DEMO.put("Bartender", "bartender");
        ROLES_DEMO.put("Promotor", "promotor");
        ROLES_DEMO.put(Usuario.CLIENTE, "cliente");   // cliente que reserva por su cuenta
    }

    private final IUsuarioRepository usuarios;
    private final PasswordEncoder encoder;
    private final String correoAdmin;
    private final String claveAdmin;
    private final boolean demo;

    public UsuarioInicial(IUsuarioRepository usuarios, PasswordEncoder encoder,
                          @Value("${ADMIN_CORREO:admin@miaclub.test}") String correoAdmin,
                          @Value("${ADMIN_PASSWORD:}") String claveAdmin,
                          @Value("${miaclub.usuarios-demo:false}") boolean demo) {
        this.usuarios = usuarios;
        this.encoder = encoder;
        this.correoAdmin = correoAdmin;
        this.claveAdmin = claveAdmin;
        this.demo = demo;
    }

    @Override
    public void run(String... args) {
        String clave = claveAdmin.isBlank() ? UUID.randomUUID().toString().substring(0, 12) : claveAdmin;
        int creados = 0;
        if (usuarios.count() == 0) {
            crear("Administrador de Sistemas", correoAdmin, clave);
            creados++;
        }
        if (demo) {   // un usuario por rol; solo los que todavía no existen
            for (Map.Entry<String, String> rol : ROLES_DEMO.entrySet()) {
                String correo = rol.getValue() + "@miaclub.test";
                if (usuarios.findByCorreo(correo).isEmpty()) {
                    crear(rol.getKey(), correo, clave);
                    creados++;
                }
            }
        }
        if (creados > 0 && claveAdmin.isBlank()) {
            log.warn("Usuario inicial: {} usuario(s) creado(s) con la contraseña generada: {}  (para elegirla, defina ADMIN_PASSWORD)",
                    creados, clave);
        }
    }

    private void crear(String rol, String correo, String clave) {
        Usuario u = new Usuario();
        u.setNombres(rol);
        u.setApellidos("(inicial)");
        u.setCorreo(correo);
        u.setContrasena(encoder.encode(clave));
        u.setEstado("Activo");
        u.setRol(rol);
        if (Usuario.CLIENTE.equals(rol)) {   // cliente de ejemplo: sus datos llenan Registrar Reserva
            u.setNombres("Cliente de prueba");
            u.setDni("70000001");
        }
        usuarios.save(u);
    }
}
