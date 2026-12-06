package com.autobots.sistema.servicos;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.autobots.comum.dto.ClienteDTO;
import com.autobots.comum.dto.EmpresaDTO;
import com.autobots.comum.dto.FuncionarioDTO;
import com.autobots.comum.dto.MercadoriaDTO;
import com.autobots.comum.dto.ServicoDTO;
import com.autobots.comum.dto.VeiculoDTO;
import com.autobots.comum.dto.VendaDTO;
import com.autobots.comum.seguranca.UsuarioToken;
import com.autobots.sistema.entidades.Empresa;
import com.autobots.sistema.entidades.Grupo;
import com.autobots.sistema.repositorios.ClienteRepositorio;
import com.autobots.sistema.repositorios.EmpresaRepositorio;
import com.autobots.sistema.repositorios.FuncionarioRepositorio;
import com.autobots.sistema.repositorios.MercadoriaRepositorio;
import com.autobots.sistema.repositorios.ServicoRepositorio;
import com.autobots.sistema.repositorios.VeiculoRepositorio;
import com.autobots.sistema.repositorios.VendaRepositorio;

/**
 * Regras de consulta com AUTORIZAÇÃO por grupo: ADMIN enxerga todas as empresas; DIRETORIA enxerga
 * apenas as empresas do próprio grupo (Toyota ou Volkswagen).
 */
@Service
@Transactional(readOnly = true)
public class ConsultaServico {

	private final EmpresaRepositorio empresas;
	private final ClienteRepositorio clientes;
	private final FuncionarioRepositorio funcionarios;
	private final MercadoriaRepositorio mercadorias;
	private final ServicoRepositorio servicos;
	private final VeiculoRepositorio veiculos;
	private final VendaRepositorio vendas;

	public ConsultaServico(EmpresaRepositorio empresas, ClienteRepositorio clientes,
			FuncionarioRepositorio funcionarios, MercadoriaRepositorio mercadorias, ServicoRepositorio servicos,
			VeiculoRepositorio veiculos, VendaRepositorio vendas) {
		this.empresas = empresas;
		this.clientes = clientes;
		this.funcionarios = funcionarios;
		this.mercadorias = mercadorias;
		this.servicos = servicos;
		this.veiculos = veiculos;
		this.vendas = vendas;
	}

	public List<EmpresaDTO> empresas(UsuarioToken usuario) {
		List<Empresa> lista;
		if (usuario.administrador()) {
			lista = empresas.findAll(Sort.by("id"));
		} else if (usuario.grupo() == null) {
			lista = List.of();
		} else {
			lista = empresas.findByGrupoOrderByIdAsc(Grupo.valueOf(usuario.grupo()));
		}
		return lista.stream().map(Mapeador::empresa).toList();
	}

	public EmpresaDTO empresa(UsuarioToken usuario, Long empresaId) {
		return Mapeador.empresa(empresaAutorizada(usuario, empresaId));
	}

	public List<ClienteDTO> clientes(UsuarioToken usuario, Long empresaId) {
		empresaAutorizada(usuario, empresaId);
		return clientes.findByEmpresaIdOrderByNomeAsc(empresaId).stream().map(Mapeador::cliente).toList();
	}

	public List<FuncionarioDTO> funcionarios(UsuarioToken usuario, Long empresaId) {
		empresaAutorizada(usuario, empresaId);
		return funcionarios.findByEmpresaIdOrderByNomeAsc(empresaId).stream().map(Mapeador::funcionario).toList();
	}

	public List<MercadoriaDTO> mercadorias(UsuarioToken usuario, Long empresaId) {
		empresaAutorizada(usuario, empresaId);
		return mercadorias.findByEmpresaIdOrderByNomeAsc(empresaId).stream().map(Mapeador::mercadoria).toList();
	}

	public List<ServicoDTO> servicos(UsuarioToken usuario, Long empresaId) {
		empresaAutorizada(usuario, empresaId);
		return servicos.findByEmpresaIdOrderByNomeAsc(empresaId).stream().map(Mapeador::servico).toList();
	}

	public List<VeiculoDTO> veiculosAtendidos(UsuarioToken usuario, Long empresaId) {
		empresaAutorizada(usuario, empresaId);
		return veiculos.findAtendidosPelaEmpresa(empresaId).stream().map(Mapeador::veiculo).toList();
	}

	public List<VendaDTO> vendas(UsuarioToken usuario, Long empresaId, LocalDate inicio, LocalDate fim) {
		empresaAutorizada(usuario, empresaId);
		if (inicio.isAfter(fim)) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A data inicial não pode ser posterior à final");
		}
		return vendas.findPorEmpresaEPeriodo(empresaId, inicio, fim).stream().map(Mapeador::venda).toList();
	}

	private Empresa empresaAutorizada(UsuarioToken usuario, Long empresaId) {
		Empresa empresa = empresas.findById(empresaId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Empresa não encontrada"));
		if (!usuario.podeAcessarGrupo(empresa.getGrupo().name())) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Sem permissão para acessar esta empresa");
		}
		return empresa;
	}
}
