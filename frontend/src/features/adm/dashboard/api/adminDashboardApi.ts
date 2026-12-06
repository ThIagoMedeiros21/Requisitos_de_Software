import { chamarApi } from '../../../../lib/api';
import type {
  ComparacaoSnapshotsDto,
  ExportacaoEntrada,
  FiltrosDashboard,
  Granularidade,
  HistoricoPrecoDto,
  OpcoesDashboardDto,
  PainelDto,
  PreviaSnapshotDto,
  SnapshotDto,
  TipoDashboard,
} from '../types/adminDashboard.types';

const BASE = '/backend/adm/dashboard';

function parametrosDoFiltro(filtros: FiltrosDashboard, granularidade: Granularidade) {
  const params = new URLSearchParams();
  if (filtros.inicio) params.set('inicio', filtros.inicio);
  if (filtros.fim) params.set('fim', filtros.fim);
  if (filtros.colecao) params.set('colecao', filtros.colecao);
  if (filtros.tipoEvento) params.set('tipoEvento', filtros.tipoEvento);
  if (filtros.categoria) params.set('categoria', filtros.categoria);
  params.set('granularidade', granularidade);
  return params;
}

export function consultarPainel(filtros: FiltrosDashboard, granularidade: Granularidade) {
  return chamarApi<PainelDto>(
    `${BASE}/painel?${parametrosDoFiltro(filtros, granularidade).toString()}`,
  );
}

export function consultarHistoricoPreco(
  sku: string,
  filtros: Pick<FiltrosDashboard, 'inicio' | 'fim'>,
  granularidade: Granularidade,
) {
  const params = new URLSearchParams();
  if (filtros.inicio) params.set('inicio', filtros.inicio);
  if (filtros.fim) params.set('fim', filtros.fim);
  params.set('granularidade', granularidade);
  return chamarApi<HistoricoPrecoDto>(
    `${BASE}/preco/${encodeURIComponent(sku)}?${params.toString()}`,
  );
}

export const consultarOpcoes = () => chamarApi<OpcoesDashboardDto>(`${BASE}/opcoes`);

export function consultarPrevia(
  tipo: TipoDashboard,
  filtros: FiltrosDashboard,
  granularidade: Granularidade,
) {
  const params = parametrosDoFiltro(filtros, granularidade);
  params.set('tipo', tipo);
  return chamarApi<PreviaSnapshotDto>(`${BASE}/snapshot/previa?${params.toString()}`);
}

export function exportarSnapshot(
  entrada: ExportacaoEntrada,
  filtros: FiltrosDashboard,
  granularidade: Granularidade,
) {
  return chamarApi<SnapshotDto>(`${BASE}/snapshot/exportar`, {
    method: 'POST',
    corpo: {
      tipo: entrada.tipo,
      tabelaDestino: entrada.tabelaDestino,
      inicio: filtros.inicio || null,
      fim: filtros.fim || null,
      colecao: filtros.colecao || null,
      tipoEvento: filtros.tipoEvento || null,
      categoria: filtros.categoria || null,
      granularidade,
    },
  });
}

export function pesquisarSnapshots(tipo: TipoDashboard | '') {
  const consulta = tipo ? `?tipo=${tipo}` : '';
  return chamarApi<SnapshotDto[]>(`${BASE}/snapshot/pesquisa${consulta}`);
}

export const visualizarSnapshot = (codigo: string) =>
  chamarApi<SnapshotDto>(`${BASE}/snapshot/${encodeURIComponent(codigo)}`);

export function compararSnapshots(codigos: string[]) {
  const params = new URLSearchParams();
  codigos.forEach((codigo) => params.append('codigos', codigo));
  return chamarApi<ComparacaoSnapshotsDto>(`${BASE}/snapshot/comparacao?${params.toString()}`);
}
