package com.autobots.api.catalogo.controles;

import java.util.List;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import com.autobots.comum.cliente.ClienteSistema;
import com.autobots.comum.dto.EmpresaDTO;
import com.autobots.comum.dto.EmpresaResumoDTO;
import com.autobots.comum.dto.MercadoriaDTO;
import com.autobots.comum.dto.ServicoDTO;

/**
 * Serviços e mercadorias (peças) disponíveis para venda por empresa (loja). Este micro-serviço compõe a
 * resposta consultando DUAS fontes do sistema (mercadorias e serviços).
 */
@RestController
public class CatalogoControle {

	private static final ParameterizedTypeReference<List<MercadoriaDTO>> LISTA_MERCADORIAS = new ParameterizedTypeReference<>() {
	};
	private static final ParameterizedTypeReference<List<ServicoDTO>> LISTA_SERVICOS = new ParameterizedTypeReference<>() {
	};

	private final ClienteSistema sistema;

	public CatalogoControle(ClienteSistema sistema) {
		this.sistema = sistema;
	}

	@GetMapping("/catalogo")
	public List<CatalogoEmpresaDTO> todas() {
		return sistema.empresas().stream().map(this::montar).toList();
	}

	@GetMapping("/empresas/{empresaId}/catalogo")
	public CatalogoEmpresaDTO porEmpresa(@PathVariable Long empresaId) {
		return montar(sistema.empresa(empresaId));
	}

	private CatalogoEmpresaDTO montar(EmpresaDTO empresa) {
		List<MercadoriaDTO> mercadorias = sistema.obter("/empresas/{id}/mercadorias", LISTA_MERCADORIAS,
				empresa.id());
		List<ServicoDTO> servicos = sistema.obter("/empresas/{id}/servicos", LISTA_SERVICOS, empresa.id());
		return new CatalogoEmpresaDTO(EmpresaResumoDTO.de(empresa), mercadorias, servicos);
	}
}
