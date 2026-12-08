package com.miaclub.security;

import com.miaclub.model.entity.Usuario;
import com.miaclub.model.repository.IUsuarioRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/** Vincula la sesión de usuario existente con el contexto de Spring Security y refresca su rol/estado. */
@Component
public class SessionUsuarioAuthenticationFilter extends OncePerRequestFilter {

    private final IUsuarioRepository usuarios;

    public SessionUsuarioAuthenticationFilter(IUsuarioRepository usuarios) {
        this.usuarios = usuarios;
    }

    /**
     * Las pantallas públicas y los recursos estáticos no deben reconstruir ni invalidar
     * la sesión del usuario. Esto evita interferencias al renderizar los formularios
     * de inicio de sesión (incluido el token CSRF de Thymeleaf).
     */
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getServletPath();
        return path.equals("/login")
                || path.equals("/personal")
                || path.equals("/usuarios/registro")
                || path.startsWith("/usuarios/recuperar-contrasena")
                || path.equals("/error")
                || path.startsWith("/css/")
                || path.startsWith("/js/")
                || path.startsWith("/img/")
                || path.startsWith("/webjars/")
                || path.equals("/favicon.ico");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session != null) {
            Object valor = session.getAttribute("usuario");
            if (valor instanceof Usuario usuarioSesion && usuarioSesion.getIdUsuario() != null) {
                Usuario usuarioActual = usuarios.findById(usuarioSesion.getIdUsuario()).orElse(null);
                if (usuarioActual == null || !"Activo".equals(usuarioActual.getEstado())
                        || usuarioActual.getRol() == null || usuarioActual.getRol().isBlank()) {
                    session.invalidate();
                    SecurityContextHolder.clearContext();
                    response.sendRedirect(request.getContextPath() + "/login?expirada");
                    return;
                }
                // La sesión no almacena contraseñas ni datos de recuperación.
                Usuario seguro = new Usuario();
                seguro.setIdUsuario(usuarioActual.getIdUsuario());
                seguro.setNombres(usuarioActual.getNombres());
                seguro.setApellidos(usuarioActual.getApellidos());
                seguro.setDni(usuarioActual.getDni());
                seguro.setCorreo(usuarioActual.getCorreo());
                seguro.setEstado(usuarioActual.getEstado());
                seguro.setRol(usuarioActual.getRol());
                session.setAttribute("usuario", seguro);
                var autenticacion = new UsernamePasswordAuthenticationToken(
                    seguro, null, List.of(new SimpleGrantedAuthority("ROLE_" + seguro.getRol())));
                SecurityContextHolder.getContext().setAuthentication(autenticacion);
            }
        }
        chain.doFilter(request, response);
    }
}
