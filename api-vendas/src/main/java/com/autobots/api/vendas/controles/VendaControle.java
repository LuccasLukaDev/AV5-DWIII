package com.autobots.api.vendas.controles;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.format.annotation.DateTimeFormat.ISO;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.autobots.comum.cliente.ClienteSistema;
import com.autobots.comum.dto.EmpresaDTO;
import com.autobots.comum.dto.EmpresaResumoDTO;
import com.autobots.comum.dto.ItemVendaDTO;
import com.autobots.comum.dto.VendaDTO;

/**
 * Serviços ou peças vendidos por empresa (loja) em um período.
 *
 * Parâmetros: inicio e fim (AAAA-MM-DD, obrigatórios) e tipo (opcional: SERVICO ou MERCADORIA).
 */
@RestController
public class VendaControle {

	private static final ParameterizedTypeReference<List<VendaDTO>> LISTA_VENDAS = new ParameterizedTypeReference<>() {
	};

	private final ClienteSistema sistema;

	public VendaControle(ClienteSistema sistema) {
		this.sistema = sistema;
	}

	@GetMapping("/vendas")
	public List<VendasEmpresaDTO> todas(@RequestParam @DateTimeFormat(iso = ISO.DATE) LocalDate inicio,
			@RequestParam @DateTimeFormat(iso = ISO.DATE) LocalDate fim,
			@RequestParam(required = false) String tipo) {
		String filtro = validar(inicio, fim, tipo);
		return sistema.empresas().stream().map(e -> montar(e, inicio, fim, filtro)).toList();
	}

	@GetMapping("/empresas/{empresaId}/vendas")
	public VendasEmpresaDTO porEmpresa(@PathVariable Long empresaId,
			@RequestParam @DateTimeFormat(iso = ISO.DATE) LocalDate inicio,
			@RequestParam @DateTimeFormat(iso = ISO.DATE) LocalDate fim,
			@RequestParam(required = false) String tipo) {
		String filtro = validar(inicio, fim, tipo);
		return montar(sistema.empresa(empresaId), inicio, fim, filtro);
	}

	private String validar(LocalDate inicio, LocalDate fim, String tipo) {
		if (inicio.isAfter(fim)) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A data inicial não pode ser posterior à final");
		}
		if (tipo == null || tipo.isBlank()) {
			return null;
		}
		String normalizado = tipo.trim().toUpperCase(Locale.ROOT);
		if (!normalizado.equals("SERVICO") && !normalizado.equals("MERCADORIA")) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "tipo deve ser SERVICO ou MERCADORIA");
		}
		return normalizado;
	}

	private VendasEmpresaDTO montar(EmpresaDTO empresa, LocalDate inicio, LocalDate fim, String filtroTipo) {
		List<VendaDTO> vendas = sistema.obter("/empresas/{id}/vendas?inicio={inicio}&fim={fim}", LISTA_VENDAS,
				empresa.id(), inicio, fim);

		if (filtroTipo != null) {
			vendas = vendas.stream().map(v -> somenteTipo(v, filtroTipo)).filter(v -> !v.itens().isEmpty()).toList();
		}
		BigDecimal total = vendas.stream().map(VendaDTO::total).reduce(BigDecimal.ZERO, BigDecimal::add);
		return new VendasEmpresaDTO(EmpresaResumoDTO.de(empresa), inicio, fim, filtroTipo, vendas.size(), total,
				vendas);
	}

	/** Mantém apenas os itens do tipo pedido e recalcula o total da venda. */
	private VendaDTO somenteTipo(VendaDTO venda, String tipo) {
		List<ItemVendaDTO> itens = venda.itens().stream().filter(i -> i.tipo().equals(tipo)).toList();
		BigDecimal total = itens.stream().map(ItemVendaDTO::subtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
		return new VendaDTO(venda.id(), venda.data(), venda.clienteId(), venda.clienteNome(), venda.funcionarioId(),
				venda.funcionarioNome(), venda.veiculo(), itens, total);
	}
}
