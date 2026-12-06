package com.autobots.comum.dto;

public record VeiculoDTO(Long id, String placa, String marca, String modelo, Integer anoFabricacao, String tipo,
		Long clienteId, String clienteNome) {
}
