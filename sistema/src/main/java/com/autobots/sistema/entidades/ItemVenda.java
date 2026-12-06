package com.autobots.sistema.entidades;

import java.math.BigDecimal;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Linha da venda: uma mercadoria (peça) OU um serviço. */
@Entity
@Getter
@Setter
@NoArgsConstructor
public class ItemVenda {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "venda_id")
	private Venda venda;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private TipoItem tipo;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "mercadoria_id")
	private Mercadoria mercadoria;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "servico_id")
	private Servico servico;

	private int quantidade;

	@Column(nullable = false, precision = 12, scale = 2)
	private BigDecimal valorUnitario;
}
