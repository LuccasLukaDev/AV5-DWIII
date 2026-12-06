package com.autobots.sistema.repositorios;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.autobots.sistema.entidades.Cliente;

public interface ClienteRepositorio extends JpaRepository<Cliente, Long> {
	List<Cliente> findByEmpresaIdOrderByNomeAsc(Long empresaId);
}
