package com.miaclub;

import com.miaclub.model.repository.ICampanaPromocionalRepository;
import com.miaclub.model.repository.IEventoTematicoRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Comprueba que el catálogo de ejemplo se persiste y se muestra en la portada. */
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:catalogopublico;MODE=MySQL;DB_CLOSE_DELAY=-1")
@AutoConfigureMockMvc
class CatalogoPublicoTest {

    @Autowired MockMvc mvc;
    @Autowired IEventoTematicoRepository eventos;
    @Autowired ICampanaPromocionalRepository campanas;

    @Test
    void instalaEventosYPromocionesDeDemostracionEnLaBaseDeDatos() throws Exception {
        assertThat(eventos.count()).isGreaterThanOrEqualTo(5);   // UsuarioInicial carga 5 eventos de demostración
        assertThat(campanas.count()).isGreaterThanOrEqualTo(5);   // UsuarioInicial carga 5 eventos de demostración
        mvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Noche Mia Demo")))
                .andExpect(content().string(containsString("Preventa Mia")));
    }
}
