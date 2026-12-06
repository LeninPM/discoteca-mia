package com.miaclub;

import com.miaclub.model.entity.*;
import com.miaclub.model.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;

import static com.miaclub.ReservasDatosPrueba.evento;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Prueba, siguiendo sus DAS v6, los CUS del módulo Control de Acceso y Aforo
 * (aforo máximo de 2 para poder probarlo).
 */
@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = "miaclub.aforo.maximo=2")
class ControlAccesoTest {

    @Autowired MockMvc mvc;
    @Autowired IBoletoAccesoRepository boletos;
    @Autowired IRegistroAccesoRepository accesos;
    @Autowired IRegistroInvitadosRepository invitados;
    @Autowired IEventoTematicoRepository eventos;

    EventoTematico evento;
    final Usuario seguridad = new Usuario();
    final LocalDate adulto = LocalDate.now().minusYears(30);

    @BeforeEach
    void preparar() {
        accesos.deleteAll();
        boletos.deleteAll();
        invitados.deleteAll();
        eventos.deleteAll();
        evento = eventos.save(evento("Noche de Salsa"));
        seguridad.setCorreo("seguridad@miaclub.test");
        seguridad.setRol("Seguridad");
    }

    BoletoAcceso boleto(String codigo, String dni, LocalDate nacimiento, String estado) {
        return boletoDe(evento, codigo, dni, nacimiento, estado);
    }

    BoletoAcceso boletoDe(EventoTematico ev, String codigo, String dni, LocalDate nacimiento, String estado) {
        BoletoAcceso b = new BoletoAcceso();
        b.setCodigoQR(codigo);
        b.setIdEvento(ev.getIdEvento());
        b.setTipo("General");
        b.setPrecio(new BigDecimal("30"));
        b.setDniCliente(dni);
        b.setNombreCliente("Cliente " + dni);
        b.setFechaNacimientoCliente(nacimiento);
        b.setEstado(estado);
        return boletos.save(b);
    }

    RegistroInvitados invitado(String dni, String nombre) {
        RegistroInvitados i = new RegistroInvitados();
        i.setIdEvento(evento.getIdEvento());
        i.setIdPromotor(7L);
        i.setDni(dni);
        i.setNombreCompleto(nombre);
        i.setEstado("Registrado");
        return invitados.save(i);
    }

    @Nested
    class ConsultarBoletoDeAcceso {

        @Test
        void codigoVacio() throws Exception {
            mvc.perform(post("/acceso/boleto").sessionAttr("usuario", seguridad))
                    .andExpect(content().string(containsString("Ingrese el código del boleto")));
        }

        @Test
        void boletoNoExiste() throws Exception {
            mvc.perform(post("/acceso/boleto").sessionAttr("usuario", seguridad).param("codigo", "NO-EXISTE"))
                    .andExpect(flash().attribute("error", "El boleto no existe"));
        }

        @Test
        void muestraDatosYEstado() throws Exception {
            boleto("MIA-0001", "11111111", adulto, BoletoAcceso.VIGENTE);
            mvc.perform(post("/acceso/boleto").sessionAttr("usuario", seguridad).param("codigo", "mia-0001"))
                    .andExpect(content().string(containsString("MIA-0001")))
                    .andExpect(content().string(containsString("Vigente")))
                    .andExpect(content().string(containsString("Noche de Salsa")));
        }
    }

    @Nested
    class ConsultarListaDeInvitados {

        @Test
        void camposVacios() throws Exception {
            mvc.perform(post("/acceso/invitados").sessionAttr("usuario", seguridad)
                            .param("idEvento", evento.getIdEvento().toString()))
                    .andExpect(content().string(containsString("Complete todos los campos")));
        }

        @Test
        void noEstaEnLaLista() throws Exception {
            mvc.perform(post("/acceso/invitados").sessionAttr("usuario", seguridad)
                            .param("idEvento", evento.getIdEvento().toString()).param("invitado", "99999999"))
                    .andExpect(flash().attribute("error", "El invitado no está en la lista"));
        }

        @Test
        void buscaPorDniOPorNombre() throws Exception {
            invitado("12345678", "Carlos Pérez");
            mvc.perform(post("/acceso/invitados").sessionAttr("usuario", seguridad)
                            .param("idEvento", evento.getIdEvento().toString()).param("invitado", "12345678"))
                    .andExpect(content().string(containsString("Carlos Pérez")));
            mvc.perform(post("/acceso/invitados").sessionAttr("usuario", seguridad)
                            .param("idEvento", evento.getIdEvento().toString()).param("invitado", "carlos"))
                    .andExpect(content().string(containsString("12345678")));
        }
    }

    @Nested
    class RegistrarIngresoDeAforo {

        void ingresar(String boletoODni, String atributo, String mensaje) throws Exception {
            mvc.perform(post("/acceso/ingreso").sessionAttr("usuario", seguridad).param("boletoODni", boletoODni))
                    .andExpect(flash().attribute(atributo, mensaje));
        }

        @Test
        void campoVacio() throws Exception {
            mvc.perform(post("/acceso/ingreso").sessionAttr("usuario", seguridad))
                    .andExpect(content().string(containsString("Ingrese el boleto o DNI")));
        }

        @Test
        void boletoInvalidoOYaUtilizado() throws Exception {
            boleto("MIA-0001", "11111111", adulto, BoletoAcceso.UTILIZADO);
            ingresar("NO-EXISTE", "error", "Boleto inválido o ya utilizado");
            ingresar("MIA-0001", "error", "Boleto inválido o ya utilizado");
        }

        @Test
        void menorDeEdad() throws Exception {
            boleto("MIA-0002", "22222222", LocalDate.now().minusYears(16), BoletoAcceso.VIGENTE);
            ingresar("MIA-0002", "error", "Ingreso denegado: menor de edad");
            assertThat(accesos.count()).isZero();
        }

        @Test
        void aforoMaximo() throws Exception {
            boleto("A-1", "11111111", adulto, BoletoAcceso.VIGENTE);
            boleto("A-2", "22222222", adulto, BoletoAcceso.VIGENTE);
            boleto("A-3", "33333333", adulto, BoletoAcceso.VIGENTE);
            ingresar("A-1", "ok", "Ingreso registrado correctamente");
            ingresar("A-2", "ok", "Ingreso registrado correctamente");
            ingresar("A-3", "error", "Se alcanzó el aforo máximo");
        }

        @Test
        void registraPorDniYCuentaParaElPromotor() throws Exception {
            BoletoAcceso b = boleto("MIA-0005", "12345678", adulto, BoletoAcceso.VIGENTE);
            RegistroInvitados inv = invitado("12345678", "Carlos Pérez");
            ingresar("12345678", "ok", "Ingreso registrado correctamente");
            assertThat(boletos.findById(b.getIdBoleto()).orElseThrow().getEstado()).isEqualTo(BoletoAcceso.UTILIZADO);
            RegistroAcceso ingreso = accesos.findAll().get(0);
            assertThat(ingreso.getIdInvitado()).isEqualTo(inv.getIdInvitado());   // así cuenta en Registrar Comisiones
            assertThat(ingreso.getAforoActual()).isEqualTo(1);
            assertThat(invitados.findById(inv.getIdInvitado()).orElseThrow().getEstado()).isEqualTo("Ingresó");
            ingresar("MIA-0005", "error", "Boleto inválido o ya utilizado");   // no se puede usar dos veces
        }

        @Test
        void porDniUsaElBoletoDelEventoMasProximo() throws Exception {   // revisión de Codex: antes podía gastar el de otro evento
            EventoTematico manana = ReservasDatosPrueba.evento("Fiesta de mañana");
            manana.setFecha(LocalDate.now().plusDays(1));   // más próximo que "Noche de Salsa" (en 5 días)
            manana = eventos.save(manana);
            BoletoAcceso lejano = boleto("SALSA-1", "55555555", adulto, BoletoAcceso.VIGENTE);
            BoletoAcceso cercano = boletoDe(manana, "MANANA-1", "55555555", adulto, BoletoAcceso.VIGENTE);
            ingresar("55555555", "ok", "Ingreso registrado correctamente");
            assertThat(boletos.findById(cercano.getIdBoleto()).orElseThrow().getEstado()).isEqualTo(BoletoAcceso.UTILIZADO);
            assertThat(boletos.findById(lejano.getIdBoleto()).orElseThrow().getEstado()).isEqualTo(BoletoAcceso.VIGENTE);
        }

        @Test
        void boletoDeUnEventoPasadoNoEntra() throws Exception {
            EventoTematico ayer = ReservasDatosPrueba.evento("Fiesta de ayer");
            ayer.setFecha(LocalDate.now(java.time.ZoneId.of("America/Lima")).minusDays(1));   // misma zona que el sistema
            ayer = eventos.save(ayer);
            boletoDe(ayer, "AYER-1", "66666666", adulto, BoletoAcceso.VIGENTE);   // quedó "Vigente" por error
            ingresar("AYER-1", "error", "Boleto inválido o ya utilizado");
            ingresar("66666666", "error", "Boleto inválido o ya utilizado");
        }

        @Test
        void cadaIngresoSubeLaVersionDelEvento() throws Exception {   // así dos ingresos simultáneos chocan (aforo)
            long antes = eventos.findById(evento.getIdEvento()).orElseThrow().getVersion();
            boleto("V-1", "77777777", adulto, BoletoAcceso.VIGENTE);
            ingresar("V-1", "ok", "Ingreso registrado correctamente");
            assertThat(eventos.findById(evento.getIdEvento()).orElseThrow().getVersion()).isGreaterThan(antes);
        }
    }
}
