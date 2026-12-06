package com.autobots.api.clientes.controles;

import java.util.List;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import com.autobots.comum.cliente.ClienteSistema;
import com.autobots.comum.dto.ClienteDTO;
import com.autobots.comum.dto.EmpresaDTO;
import com.autobots.comum.dto.PorEmpresaDTO;

/** Lista de clientes cadastrados por empresa (loja), com informações completas. */
@RestController
public class ClienteControle {

	private static final ParameterizedTypeReference<List<ClienteDTO>> LISTA_CLIENTES = new ParameterizedTypeReference<>() {
	};

	private final ClienteSistema sistema;

	public ClienteControle(ClienteSistema sistema) {
		this.sistema = sistema;
	}

	/** Todas as empresas que o usuário pode ver, cada uma com seus clientes. */
	@GetMapping("/clientes")
	public List<PorEmpresaDTO<ClienteDTO>> todas() {
		return sistema.empresas().stream().map(this::montar).toList();
	}

	@GetMapping("/empresas/{empresaId}/clientes")
	public PorEmpresaDTO<ClienteDTO> porEmpresa(@PathVariable Long empresaId) {
		return montar(sistema.empresa(empresaId));
	}

	private PorEmpresaDTO<ClienteDTO> montar(EmpresaDTO empresa) {
		List<ClienteDTO> clientes = sistema.obter("/empresas/{id}/clientes", LISTA_CLIENTES, empresa.id());
		return PorEmpresaDTO.de(empresa, clientes);
	}
}
