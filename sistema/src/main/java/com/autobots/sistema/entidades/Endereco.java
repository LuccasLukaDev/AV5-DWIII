package com.autobots.sistema.entidades;

import javax.persistence.Embeddable;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
public class Endereco {
	private String estado;
	private String cidade;
	private String bairro;
	private String rua;
	private String numero;
	private String codigoPostal;
	private String informacoesAdicionais;
}
