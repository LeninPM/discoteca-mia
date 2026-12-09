package com.miaclub;

import com.miaclub.model.entity.BoletoAcceso;
import com.miaclub.model.entity.CampanaPromocional;
import com.miaclub.model.entity.ListadoProducto;
import com.miaclub.model.entity.Proveedor;
import com.miaclub.model.entity.EventoTematico;
import com.miaclub.model.entity.MesaBox;
import com.miaclub.model.entity.Promotor;
import com.miaclub.model.entity.RegistroAcceso;
import com.miaclub.model.entity.RegistroInvitados;
import com.miaclub.model.repository.*;
import java.time.LocalDateTime;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.core.annotation.Order;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Datos de ejemplo SOLO para "mvnw spring-boot:test-run" (no se usan en las pruebas). Para cargarlos en MySQL,
 * ver "Datos de ejemplo en MySQL" en el README. Son idempotentes: no duplican si se corren dos veces.
 * para poder probar los módulos sin tener que crear todo a mano. Son inventados.
 */
@TestConfiguration
public class DatosDemo {

    @Bean
    @Order(10)   // después de UsuarioInicial, que crea promotor@discotecamia.test.com
    CommandLineRunner cargarDatosDemo(IEventoTematicoRepository eventos, IMesaBoxRepository mesas,
                                      ICampanaPromocionalRepository campanas, IPromotorRepository promotores,
                                      IUsuarioRepository usuarios, IRegistroInvitadosRepository invitados,
                                      IRegistroAccesoRepository accesos, IBoletoAccesoRepository boletos,
                                      IListadoProductoRepository productos, IProveedorRepository proveedores) {
        return args -> {
            // Idempotente: se puede correr sobre una base que ya tiene datos (por ejemplo MySQL) sin duplicar
            if (eventos.findAllByOrderByFechaAsc().stream().noneMatch(e -> e.getNombre().equals("Noche de Salsa"))) {
                eventos.save(evento("Noche de Salsa", "Salsa", LocalDate.now().plusDays(3)));
                eventos.save(evento("Fiesta Neón", "Electrónica", LocalDate.now().plusDays(10)));
            }
            if (mesas.count() == 0) {
                mesas.save(mesa("Box", "VIP frente al escenario", 10));
                mesas.save(mesa("Box", "VIP segundo piso", 8));
                mesas.save(mesa("Mesa", "Zona central", 6));
                mesas.save(mesa("Mesa", "Zona central", 4));
                mesas.save(mesa("Mesa", "Terraza", 4));
            }
            Long salsa = eventos.findAllByOrderByFechaAsc().stream()
                    .filter(e -> e.getNombre().equals("Noche de Salsa")).findFirst().orElseThrow().getIdEvento();
            if (campanas.findFirstByIdEventoOrderByIdCampanaDesc(salsa).isEmpty()) {
                campanas.save(campana(salsa, "Verano 2027", LocalDate.now(), LocalDate.now().plusMonths(2)));
            }
            if (promotores.findAll().stream().noneMatch(p -> "Marco Salas".equals(p.getNombres()))) {
                // Daniela Ríos es la promotora con cuenta (promotor@discotecamia.test.com, creada por UsuarioInicial)
                Promotor daniela = usuarios.findByCorreo("promotor@discotecamia.test.com")
                        .flatMap(u -> promotores.findByIdUsuario(u.getIdUsuario()))
                        .orElseGet(() -> promotor("Daniela Ríos", "@danirios"));
                daniela.setNombres("Daniela Ríos");
                daniela.setRedSocial("@danirios");
                daniela = promotores.save(daniela);
                promotores.save(promotor("Marco Salas", "@marcosalas"));
                // Daniela trajo 3 invitados a "Noche de Salsa" y 2 ya ingresaron (para probar comisiones)
                for (int i = 1; i <= 3; i++) {
                    RegistroInvitados inv = invitados.save(invitado(salsa, daniela.getIdPromotor(), "Invitado " + i, "4000000" + i));
                    if (i <= 2) {
                        accesos.save(ingreso(salsa, inv, i));
                    }
                }
            }
            if (productos.count() == 0) {
                productos.save(producto("Cerveza Pilsen 620 ml", "Cerveza", "12.00", 40, 60));   // bajo el mínimo
                productos.save(producto("Ron Cartavio Black", "Licor", "85.00", 8, 10));         // bajo el mínimo
                productos.save(producto("Vodka Absolut", "Licor", "120.00", 15, 5));
                productos.save(producto("Gaseosa Coca-Cola 1.5 L", "Bebida", "10.00", 30, 12));
                productos.save(producto("Hielo bolsa 3 kg", "Insumo", "6.00", 5, 20));            // bajo el mínimo
            }
            if (proveedores.count() == 0) {
                proveedores.save(proveedor("Distribuidora Andina S.A.C.", "20123456789"));
                proveedores.save(proveedor("Licores del Sur E.I.R.L.", "20987654321"));
            }
            if (boletos.count() == 0) {
                boletos.save(boleto("MIA-0001", salsa, "40000003", "Invitado 3", LocalDate.of(1998, 5, 10)));   // invitado de Daniela
                boletos.save(boleto("MIA-0002", salsa, "45678912", "Lucía Torres", LocalDate.of(2000, 1, 20)));
                boletos.save(boleto("MIA-0003", salsa, "71234567", "Diego Ramos", LocalDate.now().minusYears(16)));  // menor de edad
            }
        };
    }

    private ListadoProducto producto(String nombre, String categoria, String precio, int stock, int minimo) {
        ListadoProducto p = new ListadoProducto();
        p.setNombre(nombre);
        p.setCategoria(categoria);
        p.setPrecio(new BigDecimal(precio));
        p.setStockActual(stock);
        p.setStockMinimo(minimo);
        return p;
    }

    private Proveedor proveedor(String razonSocial, String ruc) {
        Proveedor p = new Proveedor();
        p.setRazonSocial(razonSocial);
        p.setRuc(ruc);
        p.setEstado("Activo");
        return p;
    }

    private BoletoAcceso boleto(String codigo, Long idEvento, String dni, String nombre, LocalDate nacimiento) {
        BoletoAcceso b = new BoletoAcceso();
        b.setCodigoQR(codigo);
        b.setIdEvento(idEvento);
        b.setTipo("General");
        b.setPrecio(new BigDecimal("30.00"));
        b.setEstado(BoletoAcceso.VIGENTE);
        b.setDniCliente(dni);
        b.setNombreCliente(nombre);
        b.setFechaNacimientoCliente(nacimiento);
        return b;
    }

    private RegistroInvitados invitado(Long idEvento, Long idPromotor, String nombre, String dni) {
        RegistroInvitados i = new RegistroInvitados();
        i.setIdEvento(idEvento);
        i.setIdPromotor(idPromotor);
        i.setNombreCompleto(nombre);
        i.setDni(dni);
        i.setFechaNacimiento(LocalDate.of(1998, 5, 10));
        i.setFechaRegistro(LocalDateTime.now());
        i.setEstado("Registrado");
        return i;
    }

    private RegistroAcceso ingreso(Long idEvento, RegistroInvitados invitado, int aforo) {
        RegistroAcceso a = new RegistroAcceso();
        a.setIdEvento(idEvento);
        a.setIdInvitado(invitado.getIdInvitado());
        a.setDni(invitado.getDni());
        a.setNombreCliente(invitado.getNombreCompleto());
        a.setFechaHoraIngreso(LocalDateTime.now());
        a.setAforoActual(aforo);
        return a;
    }

    private EventoTematico evento(String nombre, String tematica, LocalDate fecha) {
        EventoTematico e = new EventoTematico();
        e.setNombre(nombre);
        e.setTematica(tematica);
        e.setFecha(fecha);
        e.setPrecioEntrada(new BigDecimal("30.00"));
        e.setEstado("Publicado");
        return e;
    }

    private MesaBox mesa(String tipo, String ubicacion, int capacidad) {
        MesaBox m = new MesaBox();
        m.setTipo(tipo);
        m.setUbicacion(ubicacion);
        m.setCapacidad(capacidad);
        m.setEstado("Disponible");
        return m;
    }

    private CampanaPromocional campana(Long idEvento, String nombre, LocalDate inicio, LocalDate fin) {
        CampanaPromocional c = new CampanaPromocional();
        c.setIdEvento(idEvento);
        c.setDescuento(new BigDecimal("15"));
        c.setComisionPorPromotor(new BigDecimal("5.00"));
        c.setNombre(nombre);
        c.setFechaInicio(inicio);
        c.setFechaFin(fin);
        c.setEstado("Activa");
        return c;
    }

    private Promotor promotor(String nombres, String redSocial) {
        Promotor p = new Promotor();
        p.setNombres(nombres);
        p.setRedSocial(redSocial);
        p.setPorcentajeComision(new BigDecimal("10"));
        return p;
    }
}
