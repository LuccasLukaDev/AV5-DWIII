package com.autobots.comum.cliente;

import java.util.List;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.server.ResponseStatusException;

import com.autobots.comum.dto.EmpresaDTO;

/**
 * Chama o micro-serviço "sistema" (automanager) repassando o JWT da requisição atual, de modo que
 * a autorização (grupo do usuário) também é aplicada no serviço de dados.
 */
public class ClienteSistema {

	private final RestTemplate rest;
	private final String urlBase;

	public ClienteSistema(RestTemplate rest, String urlBase) {
		this.rest = rest;
		this.urlBase = urlBase;
	}

	public <T> T obter(String caminho, ParameterizedTypeReference<T> tipo, Object... variaveis) {
		HttpHeaders cabecalhos = new HttpHeaders();
		String token = tokenAtual();
		if (token != null) {
			cabecalhos.set(HttpHeaders.AUTHORIZATION, token);
		}
		try {
			return rest.exchange(urlBase + caminho, HttpMethod.GET, new HttpEntity<>(cabecalhos), tipo, variaveis)
					.getBody();
		} catch (HttpStatusCodeException e) {
			throw new ResponseStatusException(e.getStatusCode(), "Resposta do sistema: " + e.getStatusText());
		} catch (ResourceAccessException e) {
			throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
					"Micro-serviço 'sistema' indisponível em " + urlBase);
		}
	}

	/** Empresas (lojas) que o usuário autenticado pode enxergar. */
	public List<EmpresaDTO> empresas() {
		return obter("/empresas", new ParameterizedTypeReference<List<EmpresaDTO>>() {
		});
	}

	public EmpresaDTO empresa(Long id) {
		return obter("/empresas/{id}", new ParameterizedTypeReference<EmpresaDTO>() {
		}, id);
	}

	private static String tokenAtual() {
		if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes atributos) {
			return atributos.getRequest().getHeader(HttpHeaders.AUTHORIZATION);
		}
		return null;
	}
}
