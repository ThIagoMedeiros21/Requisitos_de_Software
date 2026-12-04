package com.cesar.tgchub.tcghub.dominio.adm.dashboard;

/** RN009: ações do dashboard de vendas, todas restritas ao administrador. */
public record DashboardAutorizacoes(boolean buscar, boolean exportar) {
	public static DashboardAutorizacoes paraAdministrador(boolean ehAdministrador) {
		return new DashboardAutorizacoes(ehAdministrador, ehAdministrador);
	}
}
