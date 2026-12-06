package com.autobots.comum.dto;

import java.math.BigDecimal;

/** tipo: MERCADORIA (peça) ou SERVICO. */
public record ItemVendaDTO(String tipo, Long itemId, String nome, int quantidade, BigDecimal valorUnitario,
		BigDecimal subtotal) {
}
