package com.autobots.comum.seguranca;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class JwtServicoTest {

	private final JwtServico servico = new JwtServico(new JwtProperties());

	@Test
	void geraEValidaToken() {
		String token = servico.gerar("toyota.cio", "DIRETORIA", "TOYOTA");
		UsuarioToken usuario = servico.validar(token).orElseThrow();
		assertEquals("toyota.cio", usuario.username());
		assertEquals("DIRETORIA", usuario.perfil());
		assertEquals("TOYOTA", usuario.grupo());
		assertTrue(usuario.podeAcessarGrupo("TOYOTA"));
		assertTrue(!usuario.podeAcessarGrupo("VOLKSWAGEN"));
	}

	@Test
	void adminSemGrupoAcessaTodos() {
		UsuarioToken admin = servico.validar(servico.gerar("admin", "ADMIN", null)).orElseThrow();
		assertNull(admin.grupo());
		assertTrue(admin.podeAcessarGrupo("TOYOTA"));
		assertTrue(admin.podeAcessarGrupo("VOLKSWAGEN"));
	}

	@Test
	void rejeitaTokenAdulteradoOuLixo() {
		String token = servico.gerar("admin", "ADMIN", null);
		assertTrue(servico.validar(token + "x").isEmpty());
		assertTrue(servico.validar("nao-e-um-jwt").isEmpty());
	}

	@Test
	void rejeitaTokenAssinadoComOutraChave() {
		JwtProperties outra = new JwtProperties();
		outra.setSecret("outra-chave-secreta-com-mais-de-32-caracteres-123456");
		String token = new JwtServico(outra).gerar("admin", "ADMIN", null);
		assertTrue(servico.validar(token).isEmpty());
	}

	@Test
	void exigeSegredoDe32Caracteres() {
		JwtProperties curta = new JwtProperties();
		curta.setSecret("curto");
		assertThrows(IllegalStateException.class, () -> new JwtServico(curta));
	}
}
