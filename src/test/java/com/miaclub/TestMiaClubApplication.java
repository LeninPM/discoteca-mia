package com.miaclub;

import org.springframework.boot.SpringApplication;

/** Arranca el sistema con la base en memoria (H2) y datos de ejemplo, sin MySQL: mvnw spring-boot:test-run */
public class TestMiaClubApplication {

    public static void main(String[] args) {
        SpringApplication.from(MiaClubApplication::main).with(DatosDemo.class).run(args);
    }
}
