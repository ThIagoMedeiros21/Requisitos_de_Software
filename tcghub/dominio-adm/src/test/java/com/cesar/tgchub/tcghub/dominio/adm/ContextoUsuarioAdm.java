package com.cesar.tgchub.tcghub.dominio.adm;

/**
 * Papel do usuário no cenário em execução, compartilhado entre as classes de
 * Step Definitions do dominio-adm. Os passos "que sou um usuário administrador"
 * e "que sou um usuário sem autorização de administrador" ficam em
 * {@code AberturaStepDefinitions}; sem injeção de dependência no Cucumber, este
 * contexto leva a mesma informação às demais funcionalidades do subdomínio.
 */
public final class ContextoUsuarioAdm {
	private static volatile boolean administrador = true;

	private ContextoUsuarioAdm() {
	}

	public static void definirAdministrador(boolean valor) {
		administrador = valor;
	}

	public static boolean ehAdministrador() {
		return administrador;
	}
}
