package com.miaclub;

import com.miaclub.model.entity.LogAuditoria;
import com.miaclub.model.entity.Usuario;
import com.miaclub.model.repository.ILogAuditoriaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Prueba el CUS Consultar Log de Auditoría siguiendo su DAS v6. */
@SpringBootTest
@AutoConfigureMockMvc
class ConsultarLogDeAuditoriaTest {

    @Autowired MockMvc mvc;
    @Autowired ILogAuditoriaRepository logs;

    private final Usuario admin = new Usuario();
    private final String hoy = LocalDate.now(java.time.ZoneId.of("America/Lima")).toString();   // misma zona que el sistema

    @BeforeEach
    void preparar() {
        logs.deleteAll();
        logs.save(new LogAuditoria("ana@miaclub.test", "Registrar Abono", "Reserva 1"));
        logs.save(new LogAuditoria("luis@miaclub.test", "Iniciar Sesión", "Ingreso"));
        admin.setRol("Administrador de Sistemas");
    }

    @Test
    void sinRangoDeFechas() throws Exception {
        mvc.perform(post("/auditoria/lista").sessionAttr("usuario", admin).param("fechaInicio", hoy))
                .andExpect(content().string(containsString("Ingrese el rango de fechas")));
    }

    @Test
    void sinRegistrosEnElRango() throws Exception {
        mvc.perform(post("/auditoria/lista").sessionAttr("usuario", admin)
                        .param("fechaInicio", "2020-01-01").param("fechaFin", "2020-01-31"))
                .andExpect(flash().attribute("error", "No se encontraron registros de auditoría"));
    }

    @Test
    void muestraLosRegistrosDelRango() throws Exception {
        mvc.perform(post("/auditoria/lista").sessionAttr("usuario", admin).param("fechaInicio", hoy).param("fechaFin", hoy))
                .andExpect(content().string(containsString("Registrar Abono")))
                .andExpect(content().string(containsString("Iniciar Sesión")));
    }

    @Test
    void filtraPorUsuario() throws Exception {
        mvc.perform(post("/auditoria/lista").sessionAttr("usuario", admin)
                        .param("fechaInicio", hoy).param("fechaFin", hoy).param("usuario", "ana@miaclub.test"))
                .andExpect(content().string(containsString("Registrar Abono")))
                .andExpect(content().string(not(containsString("Iniciar Sesión"))));
    }
}
