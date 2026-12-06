package com.autobots.comum.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record MercadoriaDTO(Long id, String nome, String descricao, BigDecimal valor, int quantidadeEstoque,
		LocalDate dataCadastro) {
}
