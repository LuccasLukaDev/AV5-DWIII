package com.autobots.sistema.entidades;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Credencial de acesso às APIs (ex.: CIO da Toyota, CEO da Volkswagen). A senha é guardada com BCrypt. */
@Entity
@Getter
@Setter
@NoArgsConstructor
public class Usuario {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, unique = true)
	private String username;

	@Column(nullable = false)
	private String senha;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private PerfilAcesso perfil;

	/** Grupo que o usuário pode consultar. Nulo para ADMIN (enxerga todos). */
	@Enumerated(EnumType.STRING)
	private Grupo grupo;
}
