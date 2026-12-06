package com.autobots.sistema.repositorios;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.autobots.sistema.entidades.Empresa;
import com.autobots.sistema.entidades.Grupo;

public interface EmpresaRepositorio extends JpaRepository<Empresa, Long> {
	List<Empresa> findByGrupoOrderByIdAsc(Grupo grupo);
}
