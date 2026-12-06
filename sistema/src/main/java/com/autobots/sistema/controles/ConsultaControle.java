package com.autobots.sistema.controles;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.format.annotation.DateTimeFormat.ISO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.autobots.comum.dto.ClienteDTO;
import com.autobots.comum.dto.EmpresaDTO;
import com.autobots.comum.dto.FuncionarioDTO;
import com.autobots.comum.dto.MercadoriaDTO;
import com.autobots.comum.dto.ServicoDTO;
import com.autobots.comum.dto.VeiculoDTO;
import com.autobots.comum.dto.VendaDTO;
import com.autobots.comum.seguranca.UsuarioAtual;
import com.autobots.sistema.servicos.ConsultaServico;

/** Endpoints de dados do automanager, consumidos pelos demais micro-serviços (e pelos admins). */
@RestController
@RequestMapping("/empresas")
public class ConsultaControle {

	private final ConsultaServico servico;

	public ConsultaControle(ConsultaServico servico) {
		this.servico = servico;
	}

	@GetMapping
	public List<EmpresaDTO> empresas() {
		return servico.empresas(UsuarioAtual.obter());
	}

	@GetMapping("/{empresaId}")
	public EmpresaDTO empresa(@PathVariable Long empresaId) {
		return servico.empresa(UsuarioAtual.obter(), empresaId);
	}

	@GetMapping("/{empresaId}/clientes")
	public List<ClienteDTO> clientes(@PathVariable Long empresaId) {
		return servico.clientes(UsuarioAtual.obter(), empresaId);
	}

	@GetMapping("/{empresaId}/funcionarios")
	public List<FuncionarioDTO> funcionarios(@PathVariable Long empresaId) {
		return servico.funcionarios(UsuarioAtual.obter(), empresaId);
	}

	@GetMapping("/{empresaId}/mercadorias")
	public List<MercadoriaDTO> mercadorias(@PathVariable Long empresaId) {
		return servico.mercadorias(UsuarioAtual.obter(), empresaId);
	}

	@GetMapping("/{empresaId}/servicos")
	public List<ServicoDTO> servicos(@PathVariable Long empresaId) {
		return servico.servicos(UsuarioAtual.obter(), empresaId);
	}

	@GetMapping("/{empresaId}/veiculos-atendidos")
	public List<VeiculoDTO> veiculosAtendidos(@PathVariable Long empresaId) {
		return servico.veiculosAtendidos(UsuarioAtual.obter(), empresaId);
	}

	@GetMapping("/{empresaId}/vendas")
	public List<VendaDTO> vendas(@PathVariable Long empresaId,
			@RequestParam @DateTimeFormat(iso = ISO.DATE) LocalDate inicio,
			@RequestParam @DateTimeFormat(iso = ISO.DATE) LocalDate fim) {
		return servico.vendas(UsuarioAtual.obter(), empresaId, inicio, fim);
	}
}
