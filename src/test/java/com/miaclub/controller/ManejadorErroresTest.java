package com.miaclub.controller;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.servlet.DispatcherServlet;
import org.springframework.web.servlet.FlashMap;

import static org.assertj.core.api.Assertions.assertThat;

/** Lo que ve el usuario cuando dos personas guardan lo mismo a la vez (por ejemplo, doble clic al cobrar). */
class ManejadorErroresTest {

    @Test
    void cambioSimultaneoVuelveALaPantallaConUnMensaje() {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/comanda/liquidar");
        FlashMap flash = new FlashMap();
        request.setAttribute(DispatcherServlet.OUTPUT_FLASH_MAP_ATTRIBUTE, flash);

        String vista = new ManejadorErrores().cambioSimultaneo(request);

        assertThat(vista).isEqualTo("redirect:/comanda/liquidar");
        assertThat(flash.get("error")).isEqualTo(ManejadorErrores.CAMBIO_SIMULTANEO);
    }
}
