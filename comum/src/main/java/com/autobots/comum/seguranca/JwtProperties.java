package com.autobots.comum.seguranca;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Propriedades "jwt.*". Todos os micro-serviços precisam usar o MESMO segredo.
 * Em produção, defina a variável de ambiente JWT_SECRET (mínimo 32 caracteres).
 */
@ConfigurationProperties(prefix = "jwt")
public class JwtProperties {

	private String secret = "autobots-automanager-segredo-de-desenvolvimento-troque-em-producao";
	private long expiracaoMinutos = 60;

	public String getSecret() {
		return secret;
	}

	public void setSecret(String secret) {
		this.secret = secret;
	}

	public long getExpiracaoMinutos() {
		return expiracaoMinutos;
	}

	public void setExpiracaoMinutos(long expiracaoMinutos) {
		this.expiracaoMinutos = expiracaoMinutos;
	}
}
