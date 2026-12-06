package com.autobots.sistema.entidades;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import javax.persistence.Column;
import javax.persistence.ElementCollection;
import javax.persistence.Embedded;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Empresa = loja (concessionária / oficina / autopeças) pertencente a um grupo (Toyota ou Volkswagen). */
@Entity
@Getter
@Setter
@NoArgsConstructor
public class Empresa {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private String razaoSocial;

	@Column(nullable = false)
	private String nomeFantasia;

	@Column(nullable = false, unique = true)
	private String cnpj;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private Grupo grupo;

	private LocalDate dataCadastro;

	@Embedded
	private Endereco endereco;

	@ElementCollection
	private List<Telefone> telefones = new ArrayList<>();
}
