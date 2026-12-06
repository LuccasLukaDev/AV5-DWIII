package com.autobots.sistema.repositorios;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.autobots.sistema.entidades.Usuario;

public interface UsuarioRepositorio extends JpaRepository<Usuario, Long> {
	Optional<Usuario> findByUsername(String username);
}
