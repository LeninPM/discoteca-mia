package com.miaclub;

import com.miaclub.model.entity.Usuario;
import com.miaclub.model.entity.EventoTematico;
import com.miaclub.model.entity.MesaBox;
import com.miaclub.model.entity.CampanaPromocional;
import com.miaclub.model.mapper.PromotorMapper;
import com.miaclub.model.repository.ICampanaPromocionalRepository;
import com.miaclub.model.repository.IPromotorRepository;
import com.miaclub.model.repository.IUsuarioRepository;
import com.miaclub.model.repository.IEventoTematicoRepository;
import com.miaclub.model.repository.IMesaBoxRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;

/**
 * Crea cuentas de demostración del alcance acordado, solo si el correo aún no existe.
 * La clave NO se escribe en archivos: se toma de la variable de entorno ADMIN_PASSWORD;
 * si no existe, se genera una y se muestra una sola vez en la consola.
 */
@Component
@org.springframework.core.annotation.Order(1)
public class UsuarioInicial implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(UsuarioInicial.class);

    private record Cuenta(String nombres, String apellidos, String dni, String correo, String rol) { }

    private static final List<Cuenta> CUENTAS = List.of(
        new Cuenta("Administrador", "de Sistemas", "70000011", "admin@discotecamia.test.com",
                "Administrador de Sistemas"),
        new Cuenta("Encargado", "de Reservas", "70000012", "reservas@discotecamia.test.com",
                "Encargado de Reservas"),
        new Cuenta("Personal", "de Seguridad", "70000013", "seguridad@discotecamia.test.com",
                "Seguridad"),
        new Cuenta("Cliente", "de Prueba", "70000014", "cliente@discotecamia.test.com",
                Usuario.CLIENTE),
        new Cuenta("Administrador", "General", "70000015", "general@discotecamia.test.com",
                "Administrador General"),
        new Cuenta("Administrador", "de Eventos", "70000016", "eventos@discotecamia.test.com",
                "Administrador de Eventos"),
        new Cuenta("Encargado", "de Almacén", "70000017", "almacen@discotecamia.test.com",
                "Encargado de Almacén"),
        new Cuenta("Cajero", "de Barra", "70000018", "cajero@discotecamia.test.com", "Cajero"),
        new Cuenta("Bartender", "de Barra", "70000019", "bartender@discotecamia.test.com", "Bartender"),
        new Cuenta("Daniela", "Ríos", "70000020", "promotor@discotecamia.test.com", "Promotor")
    );

    private final IUsuarioRepository usuarios;
    private final IEventoTematicoRepository eventos;
    private final IMesaBoxRepository mesas;
    private final ICampanaPromocionalRepository campanas;
    private final PasswordEncoder encoder;
    private final IPromotorRepository promotores;
    private final PromotorMapper promotorMapper;
    /** Clave de las cuentas de demostración (variable de entorno ADMIN_PASSWORD). */
    private final String contrasenaDemo;

    public UsuarioInicial(IUsuarioRepository usuarios, IEventoTematicoRepository eventos,
                          IMesaBoxRepository mesas, ICampanaPromocionalRepository campanas, PasswordEncoder encoder,
                          IPromotorRepository promotores, PromotorMapper promotorMapper,
                          @Value("${ADMIN_PASSWORD:}") String contrasenaDemo) {
        this.usuarios = usuarios;
        this.eventos = eventos;
        this.mesas = mesas;
        this.campanas = campanas;
        this.encoder = encoder;
        this.promotores = promotores;
        this.promotorMapper = promotorMapper;
        this.contrasenaDemo = contrasenaDemo;
    }

    @Override
    public void run(String... args) {
        boolean generada = contrasenaDemo == null || contrasenaDemo.isBlank();
        String clave = generada ? UUID.randomUUID().toString().substring(0, 12) : contrasenaDemo;
        int creadas = crearCuentasDemo(clave);
        if (creadas > 0 && generada) {
            log.warn("Cuentas de demostración: {} creada(s) con la contraseña generada: {}  (para elegirla, defina ADMIN_PASSWORD)",
                    creadas, clave);
        }
        crearDatosInicialesDeReservas();
    }

    private int crearCuentasDemo(String clave) {
        int creadas = 0;
        for (Cuenta cuenta : CUENTAS) {
            if (usuarios.findByCorreo(cuenta.correo()).isPresent()) continue;
            Usuario usuario = new Usuario();
            usuario.setNombres(cuenta.nombres());
            usuario.setApellidos(cuenta.apellidos());
            usuario.setDni(cuenta.dni());
            usuario.setCorreo(cuenta.correo());
            usuario.setContrasena(encoder.encode(clave));
            usuario.setEstado("Activo");
            usuario.setRol(cuenta.rol());
            usuarios.save(usuario);
            if ("Promotor".equals(usuario.getRol()) && !promotores.existsByIdUsuario(usuario.getIdUsuario())) {
                promotores.save(promotorMapper.desdeUsuario(usuario));   // igual que Gestionar Usuario al dar el rol
            }
            creadas++;
        }
        return creadas;
    }

    /**
     * Catálogo demostrativo idempotente: carga próximos eventos y promociones reales de ejemplo
     * para que la portada y el flujo de reservas no aparezcan vacíos en una instalación nueva.
     */
    private void crearDatosInicialesDeReservas() {
        LocalDate hoy = LocalDate.now(ZoneId.of("America/Lima"));
        record EventoDemo(String nombre, String tematica, int dias, String campana, String descuento) {}
        List<EventoDemo> catalogo = List.of(
            new EventoDemo("Noche Mia Demo", "Música y entretenimiento", 7, "Preventa Mia", "15"),
            new EventoDemo("Noche Urbana", "Reggaetón y música urbana", 14, "Promo Grupo", "10"),
            new EventoDemo("Retro Night", "Clásicos de los 80 y 90", 21, "Noche Retro", "12"),
            new EventoDemo("Electro Experience", "Música electrónica", 28, "Early Access", "20"),
            new EventoDemo("Latin Party", "Salsa, bachata y ritmos latinos", 35, "Ritmo Latino", "10")
        );
        for (EventoDemo dato : catalogo) {
            LocalDate fechaEvento = hoy.plusDays(dato.dias());
            EventoTematico evento = eventos.findAllByOrderByFechaAsc().stream()
                    .filter(e -> dato.nombre().trim().equalsIgnoreCase(e.getNombre()))
                    .findFirst().orElseGet(() -> {
                        EventoTematico nuevo = new EventoTematico();
                        nuevo.setNombre(dato.nombre().trim());
                        nuevo.setTematica(dato.tematica());
                        nuevo.setFecha(fechaEvento);
                        nuevo.setPrecioEntrada(new BigDecimal("30.00"));
                        nuevo.setEstado("Publicado");
                        return eventos.save(nuevo);
                    });
            if (!campanas.existsByIdEventoAndNombreIgnoreCase(evento.getIdEvento(), dato.campana())) {
                CampanaPromocional campana = new CampanaPromocional();
                campana.setIdEvento(evento.getIdEvento());
                campana.setNombre(dato.campana());
                campana.setFechaInicio(hoy);
                campana.setFechaFin(evento.getFecha());
                campana.setDescuento(new BigDecimal(dato.descuento()));
                campana.setComisionPorPromotor(new BigDecimal("5.00"));
                campana.setEstado("Activa");
                campanas.save(campana);
            }
        }
        crearMesaSiFalta("Box", "Zona VIP A", 8);
        crearMesaSiFalta("Box", "Zona VIP B", 10);
        crearMesaSiFalta("Box", "Zona VIP C", 12);
        crearMesaSiFalta("Mesa", "Zona central 01", 4);
        crearMesaSiFalta("Mesa", "Zona central 02", 4);
        crearMesaSiFalta("Mesa", "Terraza 01", 6);
    }

    private void crearMesaSiFalta(String tipo, String ubicacion, int capacidad) {
        boolean existe = mesas.findAll().stream().anyMatch(m -> tipo.equals(m.getTipo())
                && ubicacion.equals(m.getUbicacion()));
        if (existe) return;
        MesaBox mesa = new MesaBox();
        mesa.setTipo(tipo);
        mesa.setUbicacion(ubicacion);
        mesa.setCapacidad(capacidad);
        mesa.setEstado("Disponible");
        mesas.save(mesa);
    }
}
