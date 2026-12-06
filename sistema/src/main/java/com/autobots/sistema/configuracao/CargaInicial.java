package com.autobots.sistema.configuracao;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.autobots.sistema.entidades.Cliente;
import com.autobots.sistema.entidades.Documento;
import com.autobots.sistema.entidades.Empresa;
import com.autobots.sistema.entidades.Endereco;
import com.autobots.sistema.entidades.Funcionario;
import com.autobots.sistema.entidades.Grupo;
import com.autobots.sistema.entidades.ItemVenda;
import com.autobots.sistema.entidades.Mercadoria;
import com.autobots.sistema.entidades.PerfilAcesso;
import com.autobots.sistema.entidades.PerfilFuncionario;
import com.autobots.sistema.entidades.Servico;
import com.autobots.sistema.entidades.Telefone;
import com.autobots.sistema.entidades.TipoItem;
import com.autobots.sistema.entidades.Usuario;
import com.autobots.sistema.entidades.Veiculo;
import com.autobots.sistema.entidades.Venda;
import com.autobots.sistema.repositorios.ClienteRepositorio;
import com.autobots.sistema.repositorios.EmpresaRepositorio;
import com.autobots.sistema.repositorios.FuncionarioRepositorio;
import com.autobots.sistema.repositorios.MercadoriaRepositorio;
import com.autobots.sistema.repositorios.ServicoRepositorio;
import com.autobots.sistema.repositorios.UsuarioRepositorio;
import com.autobots.sistema.repositorios.VeiculoRepositorio;
import com.autobots.sistema.repositorios.VendaRepositorio;

/**
 * Popula o banco H2 (em memória) com dados FICTÍCIOS de 4 lojas (2 Toyota e 2 Volkswagen) e 3 usuários
 * de teste, para que as APIs possam ser demonstradas logo após subir.
 *
 * Usuários: admin/admin123 (ADMIN) | toyota.cio/toyota123 (DIRETORIA - TOYOTA) | vw.ceo/vw123 (DIRETORIA - VOLKSWAGEN)
 */
@Component
public class CargaInicial implements CommandLineRunner {

	private static final String[] CLIENTES = { "Ana Souza", "Bruno Lima", "Carla Mendes", "Diego Ramos",
			"Elisa Prado", "Fábio Torres", "Giovana Alves", "Hugo Nascimento" };
	private static final String[] FUNCIONARIOS = { "Marcos Teixeira", "Patrícia Rocha", "Renato Pires",
			"Sabrina Duarte", "Tiago Barros", "Vanessa Cunha", "Wagner Freitas", "Yara Campos" };
	private static final String[][] MERCADORIAS = { { "Filtro de óleo", "Filtro de óleo do motor", "45.90" },
			{ "Pastilha de freio", "Jogo de pastilhas dianteiras", "189.00" },
			{ "Bateria 60Ah", "Bateria selada 60Ah", "479.90" },
			{ "Pneu aro 15", "Pneu 195/55 R15", "399.00" } };
	private static final String[][] SERVICOS = { { "Troca de óleo", "Troca de óleo e filtro", "120.00" },
			{ "Alinhamento e balanceamento", "Alinhamento 3D e balanceamento", "160.00" },
			{ "Revisão completa", "Revisão de 40 pontos", "650.00" },
			{ "Diagnóstico eletrônico", "Leitura de falhas por scanner", "210.00" } };
	private static final String[] MODELOS_TOYOTA = { "Corolla", "Hilux", "Yaris", "SW4" };
	private static final String[] MODELOS_VW = { "Gol", "Polo", "T-Cross", "Amarok" };

	private final EmpresaRepositorio empresas;
	private final ClienteRepositorio clientes;
	private final FuncionarioRepositorio funcionarios;
	private final MercadoriaRepositorio mercadorias;
	private final ServicoRepositorio servicos;
	private final VeiculoRepositorio veiculos;
	private final VendaRepositorio vendas;
	private final UsuarioRepositorio usuarios;
	private final PasswordEncoder encoder;

	private int contador = 0;

	public CargaInicial(EmpresaRepositorio empresas, ClienteRepositorio clientes, FuncionarioRepositorio funcionarios,
			MercadoriaRepositorio mercadorias, ServicoRepositorio servicos, VeiculoRepositorio veiculos,
			VendaRepositorio vendas, UsuarioRepositorio usuarios, PasswordEncoder encoder) {
		this.empresas = empresas;
		this.clientes = clientes;
		this.funcionarios = funcionarios;
		this.mercadorias = mercadorias;
		this.servicos = servicos;
		this.veiculos = veiculos;
		this.vendas = vendas;
		this.usuarios = usuarios;
		this.encoder = encoder;
	}

	@Override
	public void run(String... args) {
		if (empresas.count() > 0) {
			return;
		}
		criarUsuario("admin", "admin123", PerfilAcesso.ADMIN, null);
		criarUsuario("toyota.cio", "toyota123", PerfilAcesso.DIRETORIA, Grupo.TOYOTA);
		criarUsuario("vw.ceo", "vw123", PerfilAcesso.DIRETORIA, Grupo.VOLKSWAGEN);

		criarLoja("Toyota Vale do Paraíba Veículos Ltda", "Toyota Vale Centro", "11.111.111/0001-11", Grupo.TOYOTA,
				"São José dos Campos", "Centro", "Av. Dr. Nelson d'Ávila", "100", 0);
		criarLoja("Toyota Jacareí Autopeças Ltda", "Toyota Jacareí", "22.222.222/0001-22", Grupo.TOYOTA, "Jacareí",
				"Jardim Esper", "Rua Barão de Jacareí", "250", 1);
		criarLoja("Volkswagen Paulista Veículos S.A.", "VW Paulista Taubaté", "33.333.333/0001-33",
				Grupo.VOLKSWAGEN, "Taubaté", "Centro", "Av. Charles Schnneider", "900", 2);
		criarLoja("Volkswagen Litoral Peças Ltda", "VW Litoral Caraguá", "44.444.444/0001-44", Grupo.VOLKSWAGEN,
				"Caraguatatuba", "Indaiá", "Av. Rio Branco", "75", 3);
	}

	private void criarUsuario(String username, String senha, PerfilAcesso perfil, Grupo grupo) {
		Usuario u = new Usuario();
		u.setUsername(username);
		u.setSenha(encoder.encode(senha));
		u.setPerfil(perfil);
		u.setGrupo(grupo);
		usuarios.save(u);
	}

	private void criarLoja(String razao, String fantasia, String cnpj, Grupo grupo, String cidade, String bairro,
			String rua, String numero, int indice) {
		Empresa empresa = new Empresa();
		empresa.setRazaoSocial(razao);
		empresa.setNomeFantasia(fantasia);
		empresa.setCnpj(cnpj);
		empresa.setGrupo(grupo);
		empresa.setDataCadastro(LocalDate.of(2025, 1, 10).plusDays(indice));
		empresa.setEndereco(endereco(cidade, bairro, rua, numero));
		empresa.getTelefones().add(new Telefone("12", "3" + String.format("%03d", 100 + indice) + "-0000"));
		empresa = empresas.save(empresa);

		List<Cliente> listaClientes = new ArrayList<>();
		List<Funcionario> listaFuncionarios = new ArrayList<>();
		for (int k = 0; k < 2; k++) {
			listaClientes.add(clientes.save(criarCliente(empresa, CLIENTES[indice * 2 + k], cidade)));
			listaFuncionarios.add(funcionarios.save(criarFuncionario(empresa, FUNCIONARIOS[indice * 2 + k],
					k == 0 ? PerfilFuncionario.VENDEDOR : PerfilFuncionario.MECANICO, cidade)));
		}

		List<Mercadoria> listaMercadorias = new ArrayList<>();
		List<Servico> listaServicos = new ArrayList<>();
		for (int k = 0; k < 4; k++) {
			Mercadoria m = new Mercadoria();
			m.setNome(MERCADORIAS[k][0]);
			m.setDescricao(MERCADORIAS[k][1]);
			m.setValor(new BigDecimal(MERCADORIAS[k][2]));
			m.setQuantidadeEstoque(10 + k * 5);
			m.setDataCadastro(LocalDate.of(2025, 2, 1).plusDays(k));
			m.setEmpresa(empresa);
			listaMercadorias.add(mercadorias.save(m));

			Servico s = new Servico();
			s.setNome(SERVICOS[k][0]);
			s.setDescricao(SERVICOS[k][1]);
			s.setValor(new BigDecimal(SERVICOS[k][2]));
			s.setDataCadastro(LocalDate.of(2025, 2, 1).plusDays(k));
			s.setEmpresa(empresa);
			listaServicos.add(servicos.save(s));
		}

		String[] modelos = grupo == Grupo.TOYOTA ? MODELOS_TOYOTA : MODELOS_VW;
		String marca = grupo == Grupo.TOYOTA ? "Toyota" : "Volkswagen";
		List<Veiculo> listaVeiculos = new ArrayList<>();
		for (int k = 0; k < 2; k++) {
			Veiculo v = new Veiculo();
			v.setPlaca(String.format("ABC%dA%02d", indice + 1, k + 10));
			v.setMarca(marca);
			v.setModelo(modelos[(indice + k) % modelos.length]);
			v.setAnoFabricacao(2019 + k + indice);
			v.setTipo("AUTOMOVEL");
			v.setProprietario(listaClientes.get(k));
			listaVeiculos.add(veiculos.save(v));
		}

		// 3 vendas por loja em meses diferentes (permitem testar o filtro de período)
		LocalDate[] datas = { LocalDate.of(2026, 8, 12 + indice), LocalDate.of(2026, 10, 5 + indice),
				LocalDate.of(2026, 11, 20 + indice) };
		for (int k = 0; k < 3; k++) {
			Venda venda = new Venda();
			venda.setData(datas[k]);
			venda.setEmpresa(empresa);
			venda.setCliente(listaClientes.get(k % 2));
			venda.setFuncionario(listaFuncionarios.get(0));
			venda.setVeiculo(listaVeiculos.get(k % 2));
			venda.adicionarItem(itemServico(listaServicos.get(k % 4), 1));
			venda.adicionarItem(itemMercadoria(listaMercadorias.get(k % 4), 1 + k));
			vendas.save(venda);
		}
	}

	private Cliente criarCliente(Empresa empresa, String nome, String cidade) {
		Cliente c = new Cliente();
		c.setNome(nome);
		c.setNomeSocial(nome.split(" ")[0]);
		c.setDataNascimento(LocalDate.of(1980 + (contador % 20), 1 + (contador % 12), 1 + (contador % 27)));
		c.setDataCadastro(LocalDate.of(2025, 3, 1).plusDays(contador));
		c.setEmail(nome.toLowerCase().replace(" ", ".").replace("á", "a").replace("é", "e").replace("í", "i")
				.replace("ã", "a").replace("ó", "o") + "@exemplo.com.br");
		c.setEndereco(endereco(cidade, "Bairro " + (contador + 1), "Rua das Flores", String.valueOf(10 + contador)));
		c.getDocumentos().add(new Documento("CPF", cpf(contador), LocalDate.of(2010, 5, 20)));
		c.getDocumentos().add(new Documento("RG", "12.345.67" + (contador % 10) + "-X", LocalDate.of(2012, 8, 14)));
		c.getTelefones().add(new Telefone("12", "9" + String.format("%04d", 8000 + contador) + "-1111"));
		c.setEmpresa(empresa);
		contador++;
		return c;
	}

	private Funcionario criarFuncionario(Empresa empresa, String nome, PerfilFuncionario perfil, String cidade) {
		Funcionario f = new Funcionario();
		f.setNome(nome);
		f.setNomeSocial(nome.split(" ")[0]);
		f.setDataNascimento(LocalDate.of(1975 + (contador % 25), 1 + (contador % 12), 1 + (contador % 27)));
		f.setDataCadastro(LocalDate.of(2025, 1, 20).plusDays(contador));
		f.setPerfil(perfil);
		f.setEmail("func" + contador + "@automanager.com.br");
		f.setEndereco(endereco(cidade, "Bairro " + (contador + 1), "Rua dos Ipês", String.valueOf(200 + contador)));
		f.getDocumentos().add(new Documento("CPF", cpf(contador + 50), LocalDate.of(2009, 3, 2)));
		f.getTelefones().add(new Telefone("12", "9" + String.format("%04d", 7000 + contador) + "-2222"));
		f.setEmpresa(empresa);
		contador++;
		return f;
	}

	private ItemVenda itemServico(Servico servico, int quantidade) {
		ItemVenda i = new ItemVenda();
		i.setTipo(TipoItem.SERVICO);
		i.setServico(servico);
		i.setQuantidade(quantidade);
		i.setValorUnitario(servico.getValor());
		return i;
	}

	private ItemVenda itemMercadoria(Mercadoria mercadoria, int quantidade) {
		ItemVenda i = new ItemVenda();
		i.setTipo(TipoItem.MERCADORIA);
		i.setMercadoria(mercadoria);
		i.setQuantidade(quantidade);
		i.setValorUnitario(mercadoria.getValor());
		return i;
	}

	private Endereco endereco(String cidade, String bairro, String rua, String numero) {
		Endereco e = new Endereco();
		e.setEstado("SP");
		e.setCidade(cidade);
		e.setBairro(bairro);
		e.setRua(rua);
		e.setNumero(numero);
		e.setCodigoPostal("12200-000");
		e.setInformacoesAdicionais("Dado fictício para demonstração");
		return e;
	}

	/** CPF fictício apenas formatado (não é válido). */
	private String cpf(int n) {
		return String.format("%03d.456.789-%02d", 100 + n, n % 100);
	}
}
