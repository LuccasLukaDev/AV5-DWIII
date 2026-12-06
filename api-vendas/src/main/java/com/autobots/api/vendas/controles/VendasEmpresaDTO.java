package com.autobots.api.vendas.controles;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import com.autobots.comum.dto.EmpresaResumoDTO;
import com.autobots.comum.dto.VendaDTO;

public record VendasEmpresaDTO(EmpresaResumoDTO empresa, LocalDate inicio, LocalDate fim, String filtroTipo,
		int quantidadeVendas, BigDecimal totalFaturado, List<VendaDTO> vendas) {
}
