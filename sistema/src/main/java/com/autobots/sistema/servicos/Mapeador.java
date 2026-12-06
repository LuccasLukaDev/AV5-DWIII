package com.autobots.sistema.servicos;

import java.math.BigDecimal;
import java.util.List;

import com.autobots.comum.dto.ClienteDTO;
import com.autobots.comum.dto.DocumentoDTO;
import com.autobots.comum.dto.EmpresaDTO;
import com.autobots.comum.dto.EnderecoDTO;
import com.autobots.comum.dto.FuncionarioDTO;
import com.autobots.comum.dto.ItemVendaDTO;
import com.autobots.comum.dto.MercadoriaDTO;
import com.autobots.comum.dto.ServicoDTO;
import com.autobots.comum.dto.TelefoneDTO;
import com.autobots.comum.dto.VeiculoDTO;
import com.autobots.comum.dto.VendaDTO;
import com.autobots.sistema.entidades.Cliente;
import com.autobots.sistema.entidades.Documento;
import com.autobots.sistema.entidades.Empresa;
import com.autobots.sistema.entidades.Endereco;
import com.autobots.sistema.entidades.Funcionario;
import com.autobots.sistema.entidades.ItemVenda;
import com.autobots.sistema.entidades.Mercadoria;
import com.autobots.sistema.entidades.Servico;
import com.autobots.sistema.entidades.Telefone;
import com.autobots.sistema.entidades.TipoItem;
import com.autobots.sistema.entidades.Veiculo;
import com.autobots.sistema.entidades.Venda;

/** Converte entidades JPA em DTOs (evita expor entidades e problemas de lazy loading na serialização). */
final class Mapeador {

	private Mapeador() {
	}

	static EnderecoDTO endereco(Endereco e) {
		if (e == null) {
			return null;
		}
		return new EnderecoDTO(e.getEstado(), e.getCidade(), e.getBairro(), e.getRua(), e.getNumero(),
				e.getCodigoPostal(), e.getInformacoesAdicionais());
	}

	static List<TelefoneDTO> telefones(List<Telefone> telefones) {
		return telefones.stream().map(t -> new TelefoneDTO(t.getDdd(), t.getNumero())).toList();
	}

	static List<DocumentoDTO> documentos(List<Documento> documentos) {
		return documentos.stream().map(d -> new DocumentoDTO(d.getTipo(), d.getNumero(), d.getDataEmissao()))
				.toList();
	}

	static EmpresaDTO empresa(Empresa e) {
		return new EmpresaDTO(e.getId(), e.getRazaoSocial(), e.getNomeFantasia(), e.getCnpj(), e.getGrupo().name(),
				e.getDataCadastro(), endereco(e.getEndereco()), telefones(e.getTelefones()));
	}

	static ClienteDTO cliente(Cliente c) {
		return new ClienteDTO(c.getId(), c.getNome(), c.getNomeSocial(), c.getDataNascimento(), c.getDataCadastro(),
				c.getEmail(), endereco(c.getEndereco()), documentos(c.getDocumentos()), telefones(c.getTelefones()));
	}

	static FuncionarioDTO funcionario(Funcionario f) {
		return new FuncionarioDTO(f.getId(), f.getNome(), f.getNomeSocial(), f.getDataNascimento(),
				f.getDataCadastro(), f.getPerfil().name(), f.getEmail(), endereco(f.getEndereco()),
				documentos(f.getDocumentos()), telefones(f.getTelefones()));
	}

	static MercadoriaDTO mercadoria(Mercadoria m) {
		return new MercadoriaDTO(m.getId(), m.getNome(), m.getDescricao(), m.getValor(), m.getQuantidadeEstoque(),
				m.getDataCadastro());
	}

	static ServicoDTO servico(Servico s) {
		return new ServicoDTO(s.getId(), s.getNome(), s.getDescricao(), s.getValor(), s.getDataCadastro());
	}

	static VeiculoDTO veiculo(Veiculo v) {
		if (v == null) {
			return null;
		}
		return new VeiculoDTO(v.getId(), v.getPlaca(), v.getMarca(), v.getModelo(), v.getAnoFabricacao(),
				v.getTipo(), v.getProprietario().getId(), v.getProprietario().getNome());
	}

	static ItemVendaDTO item(ItemVenda i) {
		boolean mercadoria = i.getTipo() == TipoItem.MERCADORIA;
		Long itemId = mercadoria ? i.getMercadoria().getId() : i.getServico().getId();
		String nome = mercadoria ? i.getMercadoria().getNome() : i.getServico().getNome();
		BigDecimal subtotal = i.getValorUnitario().multiply(BigDecimal.valueOf(i.getQuantidade()));
		return new ItemVendaDTO(i.getTipo().name(), itemId, nome, i.getQuantidade(), i.getValorUnitario(),
				subtotal);
	}

	static VendaDTO venda(Venda v) {
		List<ItemVendaDTO> itens = v.getItens().stream().map(Mapeador::item).toList();
		BigDecimal total = itens.stream().map(ItemVendaDTO::subtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
		return new VendaDTO(v.getId(), v.getData(), v.getCliente().getId(), v.getCliente().getNome(),
				v.getFuncionario().getId(), v.getFuncionario().getNome(), veiculo(v.getVeiculo()), itens, total);
	}
}
