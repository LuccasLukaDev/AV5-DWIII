package com.autobots.sistema.controles;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.autobots.comum.seguranca.JwtServico;
import com.autobots.sistema.dto.LoginRequisicaoDTO;
import com.autobots.sistema.dto.TokenRespostaDTO;
import com.autobots.sistema.entidades.Usuario;
import com.autobots.sistema.repositorios.UsuarioRepositorio;

/** Autenticação: troca usuário/senha por um JWT, que deve ser enviado a TODAS as APIs. */
@RestController
public class AutenticacaoControle {

	private final UsuarioRepositorio usuarios;
	private final PasswordEncoder encoder;
	private final JwtServico jwtServico;

	public AutenticacaoControle(UsuarioRepositorio usuarios, PasswordEncoder encoder, JwtServico jwtServico) {
		this.usuarios = usuarios;
		this.encoder = encoder;
		this.jwtServico = jwtServico;
	}

	@PostMapping("/auth/login")
	public ResponseEntity<TokenRespostaDTO> login(@RequestBody LoginRequisicaoDTO requisicao) {
		if (requisicao == null || requisicao.username() == null || requisicao.senha() == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Informe username e senha");
		}
		Usuario usuario = usuarios.findByUsername(requisicao.username())
				.filter(u -> encoder.matches(requisicao.senha(), u.getSenha()))
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciais inválidas"));

		String perfil = usuario.getPerfil().name();
		String grupo = usuario.getGrupo() == null ? null : usuario.getGrupo().name();
		String token = jwtServico.gerar(usuario.getUsername(), perfil, grupo);
		return ResponseEntity.ok(new TokenRespostaDTO(token, "Bearer", jwtServico.getExpiracaoSegundos(), perfil, grupo));
	}
}
