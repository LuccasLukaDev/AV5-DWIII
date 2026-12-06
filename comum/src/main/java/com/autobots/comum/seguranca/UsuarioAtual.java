package com.autobots.comum.seguranca;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.server.ResponseStatusException;

public final class UsuarioAtual {

	private UsuarioAtual() {
	}

	public static UsuarioToken obter() {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		if (auth != null && auth.getPrincipal() instanceof UsuarioToken usuario) {
			return usuario;
		}
		throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuário não autenticado");
	}
}
