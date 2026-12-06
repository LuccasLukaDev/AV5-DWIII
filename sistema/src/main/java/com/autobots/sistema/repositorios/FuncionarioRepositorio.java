package com.autobots.sistema.repositorios;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.autobots.sistema.entidades.Funcionario;

public interface FuncionarioRepositorio extends JpaRepository<Funcionario, Long> {
	List<Funcionario> findByEmpresaIdOrderByNomeAsc(Long empresaId);
}
