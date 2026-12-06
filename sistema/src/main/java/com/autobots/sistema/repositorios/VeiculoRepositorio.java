package com.autobots.sistema.repositorios;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.autobots.sistema.entidades.Veiculo;

public interface VeiculoRepositorio extends JpaRepository<Veiculo, Long> {

	/** Veículos que tiveram ao menos uma venda (serviço ou peça) registrada na empresa. */
	@Query("select ve from Veiculo ve where ve.id in "
			+ "(select v.veiculo.id from Venda v where v.empresa.id = :empresaId) order by ve.placa")
	List<Veiculo> findAtendidosPelaEmpresa(@Param("empresaId") Long empresaId);
}
