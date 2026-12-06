package com.autobots.comum.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record VendaDTO(Long id, LocalDate data, Long clienteId, String clienteNome, Long funcionarioId,
		String funcionarioNome, VeiculoDTO veiculo, List<ItemVendaDTO> itens, BigDecimal total) {
}
