package com.autobots.sistema.repositorios;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.autobots.sistema.entidades.Mercadoria;

public interface MercadoriaRepositorio extends JpaRepository<Mercadoria, Long> {
	List<Mercadoria> findByEmpresaIdOrderByNomeAsc(Long empresaId);
}
