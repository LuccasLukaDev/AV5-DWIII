package com.autobots.comum.seguranca;

import java.io.IOException;
import java.time.Duration;

import javax.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.autobots.comum.cliente.ClienteSistema;

/**
 * Autenticação (JWT) e autorização (perfis ADMIN e DIRETORIA) usadas por todos os micro-serviços.
 * A API é stateless: não existe sessão nem cookie, cada requisição precisa levar o token.
 */
@Configuration
@EnableWebSecurity
@EnableConfigurationProperties(JwtProperties.class)
public class ConfiguracaoAutomanager {

	@Bean
	public JwtServico jwtServico(JwtProperties propriedades) {
		return new JwtServico(propriedades);
	}

	@Bean
	public SecurityFilterChain filtroDeSeguranca(HttpSecurity http, JwtServico jwtServico) throws Exception {
		http.csrf().disable()
				.sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS)
				.and()
				.authorizeRequests()
				.antMatchers(HttpMethod.POST, "/auth/login").permitAll()
				.antMatchers("/error").permitAll()
				.anyRequest().hasAnyRole("ADMIN", "DIRETORIA")
				.and()
				.exceptionHandling()
				.authenticationEntryPoint((request, response, excecao) -> escrever(response, 401, "Não autenticado",
						"Informe um token JWT válido no cabeçalho Authorization: Bearer <token>"))
				.accessDeniedHandler((request, response, excecao) -> escrever(response, 403, "Acesso negado",
						"Seu perfil não tem permissão para este recurso"))
				.and()
				.addFilterBefore(new JwtFiltro(jwtServico), UsernamePasswordAuthenticationFilter.class);
		return http.build();
	}

	@Bean
	public ClienteSistema clienteSistema(RestTemplateBuilder builder,
			@Value("${sistema.url:http://localhost:8080}") String urlSistema) {
		return new ClienteSistema(builder.setConnectTimeout(Duration.ofSeconds(3))
				.setReadTimeout(Duration.ofSeconds(15)).build(), urlSistema);
	}

	private static void escrever(HttpServletResponse resposta, int status, String erro, String mensagem)
			throws IOException {
		resposta.setStatus(status);
		resposta.setContentType("application/json;charset=UTF-8");
		resposta.getWriter().write("{\"status\":" + status + ",\"erro\":\"" + erro + "\",\"mensagem\":\"" + mensagem
				+ "\"}");
	}
}
