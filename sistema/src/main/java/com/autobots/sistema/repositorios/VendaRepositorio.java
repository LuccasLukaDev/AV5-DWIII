package com.autobots.sistema.repositorios;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.autobots.sistema.entidades.Venda;

public interface VendaRepositorio extends JpaRepository<Venda, Long> {

	@Query("select distinct v from Venda v left join fetch v.itens "
			+ "where v.empresa.id = :empresaId and v.data between :inicio and :fim order by v.data, v.id")
	List<Venda> findPorEmpresaEPeriodo(@Param("empresaId") Long empresaId, @Param("inicio") LocalDate inicio,
			@Param("fim") LocalDate fim);
}
