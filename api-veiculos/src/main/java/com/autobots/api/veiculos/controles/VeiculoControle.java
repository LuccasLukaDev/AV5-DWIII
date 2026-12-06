package com.autobots.api.veiculos.controles;

import java.util.List;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import com.autobots.comum.cliente.ClienteSistema;
import com.autobots.comum.dto.EmpresaDTO;
import com.autobots.comum.dto.PorEmpresaDTO;
import com.autobots.comum.dto.VeiculoDTO;

/** Lista de todos os veículos atendidos por empresa (loja), isto é, com ao menos uma venda registrada. */
@RestController
public class VeiculoControle {

	private static final ParameterizedTypeReference<List<VeiculoDTO>> LISTA_VEICULOS = new ParameterizedTypeReference<>() {
	};

	private final ClienteSistema sistema;

	public VeiculoControle(ClienteSistema sistema) {
		this.sistema = sistema;
	}

	@GetMapping("/veiculos")
	public List<PorEmpresaDTO<VeiculoDTO>> todas() {
		return sistema.empresas().stream().map(this::montar).toList();
	}

	@GetMapping("/empresas/{empresaId}/veiculos")
	public PorEmpresaDTO<VeiculoDTO> porEmpresa(@PathVariable Long empresaId) {
		return montar(sistema.empresa(empresaId));
	}

	private PorEmpresaDTO<VeiculoDTO> montar(EmpresaDTO empresa) {
		List<VeiculoDTO> veiculos = sistema.obter("/empresas/{id}/veiculos-atendidos", LISTA_VEICULOS,
				empresa.id());
		return PorEmpresaDTO.de(empresa, veiculos);
	}
}
