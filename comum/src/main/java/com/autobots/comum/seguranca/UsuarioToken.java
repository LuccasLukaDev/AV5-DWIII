package com.autobots.comum.seguranca;

/**
 * Dados do usuário autenticado extraídos do JWT.
 *
 * @param perfil ADMIN (vê todos os grupos) ou DIRETORIA (CIO/CEO, vê só o próprio grupo)
 * @param grupo  TOYOTA ou VOLKSWAGEN (null para ADMIN)
 */
public record UsuarioToken(String username, String perfil, String grupo) {

	public static final String PERFIL_ADMIN = "ADMIN";

	public boolean administrador() {
		return PERFIL_ADMIN.equals(perfil);
	}

	public boolean podeAcessarGrupo(String grupoEmpresa) {
		return administrador() || (grupo != null && grupo.equals(grupoEmpresa));
	}
}
