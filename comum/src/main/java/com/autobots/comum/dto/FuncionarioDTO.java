package com.autobots.comum.dto;

import java.time.LocalDate;
import java.util.List;

public record FuncionarioDTO(Long id, String nome, String nomeSocial, LocalDate dataNascimento,
		LocalDate dataCadastro, String perfil, String email, EnderecoDTO endereco, List<DocumentoDTO> documentos,
		List<TelefoneDTO> telefones) {
}
