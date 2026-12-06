package com.autobots.comum.dto;

import java.util.List;

/** Agrupa uma lista de registros (clientes, funcionários, veículos...) pela empresa (loja) dona deles. */
public record PorEmpresaDTO<T>(EmpresaResumoDTO empresa, int total, List<T> registros) {

	public static <T> PorEmpresaDTO<T> de(EmpresaDTO empresa, List<T> registros) {
		return new PorEmpresaDTO<>(EmpresaResumoDTO.de(empresa), registros.size(), registros);
	}
}
