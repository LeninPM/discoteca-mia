package com.miaclub.security;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.security.web.authentication.AnonymousAuthenticationFilter;
import jakarta.servlet.http.HttpServletResponse;

/** Configuración central de autenticación, autorización por actor y protección CSRF. */
@Configuration
public class SecurityConfig {

    @Bean
    @ConditionalOnProperty(name = "miaclub.security.enabled", havingValue = "true", matchIfMissing = true)
    SecurityFilterChain securityFilterChain(HttpSecurity http, SessionUsuarioAuthenticationFilter sessionFilter)
            throws Exception {
        http
            .csrf(csrf -> csrf.ignoringRequestMatchers("/h2-console/**"))
            .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()))
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED))
            .logout(logout -> logout.logoutUrl("/logout").logoutSuccessUrl("/")
                .invalidateHttpSession(true).deleteCookies("JSESSIONID"))
            .addFilterBefore(sessionFilter, AnonymousAuthenticationFilter.class)
            .exceptionHandling(errors -> errors
                .authenticationEntryPoint((request, response, exception) ->
                    response.sendRedirect(request.getContextPath() + "/login"))
                .accessDeniedHandler((request, response, exception) -> response.sendError(HttpServletResponse.SC_FORBIDDEN)))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/", "/login", "/personal", "/usuarios/registro", "/usuarios/recuperar-contrasena", "/usuarios/recuperar-contrasena/**",
                    "/css/**", "/js/**", "/img/**", "/webjars/**", "/favicon.ico", "/error").permitAll()
                .requestMatchers("/reservas/estado-mesa", "/reservas/estado-mesa/**").hasAuthority("ROLE_Encargado de Reservas")
                .requestMatchers("/reservas/**").hasAnyAuthority("ROLE_Encargado de Reservas", "ROLE_Usuario")
                .requestMatchers("/acceso/**").hasAuthority("ROLE_Seguridad")
                .requestMatchers("/usuarios/gestion/**", "/auditoria/lista/**")
                    .hasAuthority("ROLE_Administrador de Sistemas")
                .requestMatchers("/usuarios/cambiar-contrasena", "/panel", "/logout").authenticated()
                // El alcance autorizado no incluye administración de eventos, campañas, almacén ni comandas.
                .anyRequest().denyAll()
            );
        return http.build();
    }

    /** Evita que el filtro de sesión se registre dos veces: se ejecuta dentro de la cadena de Spring Security. */
    @Bean
    FilterRegistrationBean<SessionUsuarioAuthenticationFilter> sessionFilterRegistration(
            SessionUsuarioAuthenticationFilter filter) {
        FilterRegistrationBean<SessionUsuarioAuthenticationFilter> registration = new FilterRegistrationBean<>(filter);
        registration.setEnabled(false);
        return registration;
    }

    /** Desactiva filtros solo en las pruebas automatizadas heredadas, que inyectan la sesión directamente. */
    @Bean
    @ConditionalOnProperty(name = "miaclub.security.enabled", havingValue = "false")
    SecurityFilterChain testSecurityFilterChain(HttpSecurity http) throws Exception {
        http.csrf(csrf -> csrf.disable())
            .logout(logout -> logout.logoutUrl("/logout").logoutSuccessUrl("/"))   // igual que la cadena real
            .authorizeHttpRequests(auth -> auth.anyRequest().permitAll());
        return http.build();
    }
}
