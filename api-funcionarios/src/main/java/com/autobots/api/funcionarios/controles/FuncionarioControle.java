package com.autobots.api.funcionarios.controles;

import java.util.List;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import com.autobots.comum.cliente.ClienteSistema;
import com.autobots.comum.dto.EmpresaDTO;
import com.autobots.comum.dto.FuncionarioDTO;
import com.autobots.comum.dto.PorEmpresaDTO;

/** Lista de funcionários cadastrados por empresa (loja), com informações completas (perfil, documentos...). */
@RestController
public class FuncionarioControle {

	private static final ParameterizedTypeReference<List<FuncionarioDTO>> LISTA_FUNCIONARIOS = new ParameterizedTypeReference<>() {
	};

	private final ClienteSistema sistema;

	public FuncionarioControle(ClienteSistema sistema) {
		this.sistema = sistema;
	}

	@GetMapping("/funcionarios")
	public List<PorEmpresaDTO<FuncionarioDTO>> todas() {
		return sistema.empresas().stream().map(this::montar).toList();
	}

	@GetMapping("/empresas/{empresaId}/funcionarios")
	public PorEmpresaDTO<FuncionarioDTO> porEmpresa(@PathVariable Long empresaId) {
		return montar(sistema.empresa(empresaId));
	}

	private PorEmpresaDTO<FuncionarioDTO> montar(EmpresaDTO empresa) {
		List<FuncionarioDTO> funcionarios = sistema.obter("/empresas/{id}/funcionarios", LISTA_FUNCIONARIOS,
				empresa.id());
		return PorEmpresaDTO.de(empresa, funcionarios);
	}
}
