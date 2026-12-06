package com.autobots.comum.dto;

import java.time.LocalDate;

public record DocumentoDTO(String tipo, String numero, LocalDate dataEmissao) {
}
