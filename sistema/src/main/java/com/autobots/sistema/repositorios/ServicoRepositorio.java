package com.autobots.sistema.repositorios;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.autobots.sistema.entidades.Servico;

public interface ServicoRepositorio extends JpaRepository<Servico, Long> {
	List<Servico> findByEmpresaIdOrderByNomeAsc(Long empresaId);
}
