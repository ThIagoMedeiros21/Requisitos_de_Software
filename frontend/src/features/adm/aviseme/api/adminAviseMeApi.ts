import { chamarApi } from '../../../../lib/api';
import type { PeriodoAviseMe } from '../../../../stores/aviseMeUiStore';
import type {
  AvisoFilaDto,
  FilaProdutoDto,
  LoteDetalheDto,
  LoteDisparoDto,
  PainelAviseMeDto,
  PreviaReposicaoDto,
} from '../types/adminAviseMe.types';

const BASE = '/backend/adm/aviseme';

export function consultarPainel(periodo: PeriodoAviseMe) {
  const params = new URLSearchParams();
  if (periodo.inicio) params.set('inicio', periodo.inicio);
  if (periodo.fim) params.set('fim', periodo.fim);
  const consulta = params.toString();
  return chamarApi<PainelAviseMeDto>(`${BASE}/painel${consulta ? `?${consulta}` : ''}`);
}

export const listarFilas = () => chamarApi<FilaProdutoDto[]>(`${BASE}/filas`);

export const consultarFila = (sku: string) =>
  chamarApi<AvisoFilaDto[]>(`${BASE}/filas/${encodeURIComponent(sku)}`);

export const listarLotes = () => chamarApi<LoteDisparoDto[]>(`${BASE}/lotes`);

export const consultarLote = (id: number) => chamarApi<LoteDetalheDto>(`${BASE}/lotes/${id}`);

export const consultarPrevia = (sku: string, quantidade: number) =>
  chamarApi<PreviaReposicaoDto>(
    `${BASE}/previa/${encodeURIComponent(sku)}?quantidade=${quantidade}`,
  );
