import { keepPreviousData, queryOptions, useMutation, useQuery } from '@tanstack/react-query';
import { clienteConsultas } from '../../../../lib/queryClient';
import { useDashboardUiStore } from '../../../../stores/dashboardUiStore';
import { consultaAutenticacao } from '../../../auth/api/authApi';
import type {
  DashboardAdmAutorizacoes,
  ExportacaoEntrada,
  FiltrosDashboard,
  Granularidade,
  TipoDashboard,
} from '../types/adminDashboard.types';
import {
  compararSnapshots,
  consultarHistoricoPreco,
  consultarOpcoes,
  consultarPainel,
  consultarPrevia,
  exportarSnapshot,
  pesquisarSnapshots,
  visualizarSnapshot,
} from './adminDashboardApi';

export const chaveDashboardAdmin = ['adm', 'dashboard'] as const;

/**
 * Flags `dashboardAdm` de `/backend/autenticacao` (RN009). O agregado não tem
 * incluir/alterar/excluir, por isso não passa por `autorizacoesDe`.
 */
export function useAutorizacoesDashboard(): DashboardAdmAutorizacoes | undefined {
  const { data } = useQuery(consultaAutenticacao);
  return data?.['dashboardAdm'] as DashboardAdmAutorizacoes | undefined;
}

// Enquanto recarrega, os dados anteriores continuam na tela (sem piscar os gráficos).
export const consultaPainel = (filtros: FiltrosDashboard, granularidade: Granularidade) =>
  queryOptions({
    queryKey: [...chaveDashboardAdmin, 'painel', filtros, granularidade] as const,
    queryFn: () => consultarPainel(filtros, granularidade),
    placeholderData: keepPreviousData,
  });

export const consultaOpcoes = () =>
  queryOptions({
    queryKey: [...chaveDashboardAdmin, 'opcoes'] as const,
    queryFn: consultarOpcoes,
  });

export const consultaHistoricoPreco = (
  sku: string,
  filtros: Pick<FiltrosDashboard, 'inicio' | 'fim'>,
  granularidade: Granularidade,
) =>
  queryOptions({
    queryKey: [
      ...chaveDashboardAdmin,
      'preco',
      sku,
      filtros.inicio,
      filtros.fim,
      granularidade,
    ] as const,
    queryFn: () => consultarHistoricoPreco(sku, filtros, granularidade),
    placeholderData: keepPreviousData,
  });

export const consultaPrevia = (
  tipo: TipoDashboard,
  filtros: FiltrosDashboard,
  granularidade: Granularidade,
) =>
  queryOptions({
    queryKey: [...chaveDashboardAdmin, 'previa', tipo, filtros, granularidade] as const,
    queryFn: () => consultarPrevia(tipo, filtros, granularidade),
  });

export const consultaSnapshots = (tipo: TipoDashboard | '') =>
  queryOptions({
    queryKey: [...chaveDashboardAdmin, 'snapshots', tipo] as const,
    queryFn: () => pesquisarSnapshots(tipo),
    placeholderData: keepPreviousData,
  });

export const consultaSnapshot = (codigo: string) =>
  queryOptions({
    queryKey: [...chaveDashboardAdmin, 'snapshot', codigo] as const,
    queryFn: () => visualizarSnapshot(codigo),
  });

export const consultaComparacao = (codigos: string[]) =>
  queryOptions({
    queryKey: [...chaveDashboardAdmin, 'comparacao', ...codigos] as const,
    queryFn: () => compararSnapshots(codigos),
    retry: false,
  });

/**
 * Exportação do snapshot (RN007): fecha o modal, mostra a faixa de sucesso e
 * invalida a lista. O erro de hash duplicado fica no modal, que o exibe em faixa.
 */
export function useExportarSnapshot() {
  const mostrarResultado = useDashboardUiStore((estado) => estado.mostrarResultado);
  const fecharExportar = useDashboardUiStore((estado) => estado.fecharExportar);
  return useMutation({
    mutationFn: ({
      entrada,
      filtros,
      granularidade,
    }: {
      entrada: ExportacaoEntrada;
      filtros: FiltrosDashboard;
      granularidade: Granularidade;
    }) => exportarSnapshot(entrada, filtros, granularidade),
    onSuccess: async (snapshot) => {
      clienteConsultas.setQueryData(consultaSnapshot(snapshot.codigo).queryKey, snapshot);
      await clienteConsultas.invalidateQueries({ queryKey: [...chaveDashboardAdmin, 'snapshots'] });
      fecharExportar();
      mostrarResultado({
        tipo: 'sucesso',
        mensagem: `Snapshot ${snapshot.codigo} exportado para ${snapshot.tabelaDestino} (${snapshot.metricas.length} métricas).`,
      });
    },
  });
}
