package com.autobots.comum.dto;

public record EmpresaResumoDTO(Long id, String nomeFantasia, String cnpj, String grupo) {

	public static EmpresaResumoDTO de(EmpresaDTO empresa) {
		return new EmpresaResumoDTO(empresa.id(), empresa.nomeFantasia(), empresa.cnpj(), empresa.grupo());
	}
}
