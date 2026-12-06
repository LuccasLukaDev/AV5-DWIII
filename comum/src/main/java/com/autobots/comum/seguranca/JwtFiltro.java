package com.autobots.comum.seguranca;

import java.io.IOException;
import java.util.List;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

/** Lê o cabeçalho "Authorization: Bearer <token>" e autentica a requisição se o JWT for válido. */
public class JwtFiltro extends OncePerRequestFilter {

	private static final String PREFIXO = "Bearer ";

	private final JwtServico jwtServico;

	public JwtFiltro(JwtServico jwtServico) {
		this.jwtServico = jwtServico;
	}

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
			throws ServletException, IOException {
		String cabecalho = request.getHeader(HttpHeaders.AUTHORIZATION);
		if (cabecalho != null && cabecalho.startsWith(PREFIXO)) {
			jwtServico.validar(cabecalho.substring(PREFIXO.length()).trim()).ifPresent(usuario -> {
				var autenticacao = new UsernamePasswordAuthenticationToken(usuario, null,
						List.of(new SimpleGrantedAuthority("ROLE_" + usuario.perfil())));
				SecurityContextHolder.getContext().setAuthentication(autenticacao);
			});
		}
		chain.doFilter(request, response);
	}
}
