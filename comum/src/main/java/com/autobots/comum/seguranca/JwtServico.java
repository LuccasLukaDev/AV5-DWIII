package com.autobots.comum.seguranca;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;
import java.util.Optional;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtBuilder;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

public class JwtServico {

	private final Key chave;
	private final long expiracaoMinutos;

	public JwtServico(JwtProperties propriedades) {
		byte[] bytes = propriedades.getSecret().getBytes(StandardCharsets.UTF_8);
		if (bytes.length < 32) {
			throw new IllegalStateException("jwt.secret precisa ter pelo menos 32 caracteres (256 bits)");
		}
		this.chave = Keys.hmacShaKeyFor(bytes);
		this.expiracaoMinutos = propriedades.getExpiracaoMinutos();
	}

	public String gerar(String username, String perfil, String grupo) {
		long agora = System.currentTimeMillis();
		JwtBuilder builder = Jwts.builder()
				.setSubject(username)
				.claim("perfil", perfil)
				.setIssuedAt(new Date(agora))
				.setExpiration(new Date(agora + expiracaoMinutos * 60_000L));
		if (grupo != null) {
			builder.claim("grupo", grupo);
		}
		return builder.signWith(chave, SignatureAlgorithm.HS256).compact();
	}

	/** Retorna vazio se o token for inválido, adulterado ou estiver expirado. */
	public Optional<UsuarioToken> validar(String token) {
		try {
			Claims claims = Jwts.parserBuilder().setSigningKey(chave).build().parseClaimsJws(token).getBody();
			String perfil = claims.get("perfil", String.class);
			if (claims.getSubject() == null || perfil == null) {
				return Optional.empty();
			}
			return Optional.of(new UsuarioToken(claims.getSubject(), perfil, claims.get("grupo", String.class)));
		} catch (JwtException | IllegalArgumentException e) {
			return Optional.empty();
		}
	}

	public long getExpiracaoSegundos() {
		return expiracaoMinutos * 60;
	}
}
