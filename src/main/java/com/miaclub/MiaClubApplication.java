package com.miaclub;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootApplication
public class MiaClubApplication {

    public static void main(String[] args) {
        SpringApplication.run(MiaClubApplication.class, args);
    }

    /** Cifra y compara contraseñas con BCrypt (Iniciar Sesión; luego Registrar Usuario y Cambiar Contraseña). */
    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
