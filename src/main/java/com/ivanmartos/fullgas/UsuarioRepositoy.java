package com.ivanmartos.fullgas;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UsuarioRepositoy  extends JpaRepository <Usuario, Long>{

    Optional<Usuario> findByEmail(String email);

    boolean existsByEmail(String email);
}
