package com.estoque.usuario.repository;

import com.estoque.usuario.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UsuarioRepositorio extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByNome(String nome);

    boolean existsByNome(String nome);

    boolean existsByUsuario(String usuario);

    Optional<Usuario> findByEmail(String email);

    Boolean existsByEmail(String email);

    boolean existsByLogin(String login);
}
