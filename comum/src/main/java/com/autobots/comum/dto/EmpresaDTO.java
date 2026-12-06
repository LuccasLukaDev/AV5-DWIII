package com.autobots.comum.dto;

import java.time.LocalDate;
import java.util.List;

public record EmpresaDTO(Long id, String razaoSocial, String nomeFantasia, String cnpj, String grupo,
		LocalDate dataCadastro, EnderecoDTO endereco, List<TelefoneDTO> telefones) {
}
