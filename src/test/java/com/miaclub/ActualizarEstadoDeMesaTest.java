package com.miaclub;

import com.miaclub.model.entity.MesaBox;
import com.miaclub.model.repository.IMesaBoxRepository;
import com.miaclub.model.repository.IReservaBoxRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static com.miaclub.ReservasDatosPrueba.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Prueba el CUS Actualizar Estado de Mesa siguiendo su DAS v6. */
@SpringBootTest
@AutoConfigureMockMvc
class ActualizarEstadoDeMesaTest {

    @Autowired MockMvc mvc;
    @Autowired IMesaBoxRepository mesas;
    @Autowired IReservaBoxRepository reservas;

    private MesaBox mesa;

    @BeforeEach
    void preparar() {
        reservas.deleteAll();
        mesas.deleteAll();
        mesa = mesas.save(mesa(4, "Ocupada"));
    }

    private String estadoGuardado() {
        return mesas.findById(mesa.getIdMesaBox()).orElseThrow().getEstado();
    }

    @Test
    void muestraLaGrillaYElFormulario() throws Exception {
        mvc.perform(get("/reservas/estado-mesa").param("id", mesa.getIdMesaBox().toString())
                        .sessionAttr("usuario", encargado()))
                .andExpect(content().string(containsString("Nuevo estado")))
                .andExpect(content().string(containsString("Ocupada")));
    }

    @Test
    void camposVacios() throws Exception {
        mvc.perform(post("/reservas/estado-mesa").sessionAttr("usuario", encargado())
                        .param("idMesaBox", mesa.getIdMesaBox().toString()))
                .andExpect(content().string(containsString("Complete todos los campos")));
    }

    @Test
    void cambioNoPermitido() throws Exception {
        mvc.perform(post("/reservas/estado-mesa").sessionAttr("usuario", encargado())
                        .param("idMesaBox", mesa.getIdMesaBox().toString()).param("nuevoEstado", "Reservada"))
                .andExpect(flash().attribute("error", "El cambio de estado no está permitido"));
        assertThat(estadoGuardado()).isEqualTo("Ocupada");
    }

    @Test
    void cambioPermitido() throws Exception {
        mvc.perform(post("/reservas/estado-mesa").sessionAttr("usuario", encargado())
                        .param("idMesaBox", mesa.getIdMesaBox().toString()).param("nuevoEstado", "Disponible"))
                .andExpect(flash().attribute("ok", "Estado actualizado correctamente"));
        assertThat(estadoGuardado()).isEqualTo("Disponible");
    }
}
