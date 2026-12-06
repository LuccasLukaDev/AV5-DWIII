package com.autobots.sistema.dto;

public record TokenRespostaDTO(String token, String tipo, long expiraEmSegundos, String perfil, String grupo) {
}
