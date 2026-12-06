package com.autobots.comum.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ServicoDTO(Long id, String nome, String descricao, BigDecimal valor, LocalDate dataCadastro) {
}
