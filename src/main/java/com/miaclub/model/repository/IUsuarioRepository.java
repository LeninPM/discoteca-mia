package com.miaclub.model.repository;

import com.miaclub.model.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface IUsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByCorreo(String correo);

    boolean existsByDniOrCorreo(String dni, String correo);

    boolean existsByDniAndIdUsuarioNot(String dni, Long idUsuario);

    boolean existsByCorreoAndIdUsuarioNot(String correo, Long idUsuario);

    List<Usuario> findAllByOrderByCorreoAsc();
}
