import { chamarApi } from '../../../../lib/api';
import type {
  FiltrosRecomendacaoConsulta,
  PreferenciasUsuarioRecurso,
  PreferenciasUsuarioRequisicao,
  RecomendacaoItemRecurso,
  RecomendacoesPaginaRecurso,
} from '../types/recommendations.types';

const BASE = '/backend/loja/recomendacoes';

export function consultarRecomendacoes(filtros: FiltrosRecomendacaoConsulta = {}) {
  const params = new URLSearchParams();

  if (filtros.colecao?.trim()) {
    params.set('colecao', filtros.colecao.trim());
  }
  if (filtros.cor?.trim()) {
    params.set('cor', filtros.cor.trim());
  }
  if (filtros.raridade?.trim()) {
    params.set('raridade', filtros.raridade.trim());
  }
  if (filtros.tipo?.trim()) {
    params.set('tipo', filtros.tipo.trim());
  }
  if (filtros.precoMin !== undefined && String(filtros.precoMin).trim() !== '') {
    params.set('precoMin', String(filtros.precoMin).trim().replace(',', '.'));
  }
  if (filtros.precoMax !== undefined && String(filtros.precoMax).trim() !== '') {
    params.set('precoMax', String(filtros.precoMax).trim().replace(',', '.'));
  }
  if (filtros.ordenacao && filtros.ordenacao !== 'RELEVANCIA') {
    params.set('ordenacao', filtros.ordenacao);
  }

  const qs = params.toString();
  return chamarApi<RecomendacoesPaginaRecurso>(`${BASE}${qs ? `?${qs}` : ''}`);
}

export function consultarRecomendacoesPopulares() {
  return chamarApi<RecomendacaoItemRecurso[]>(`${BASE}/populares`);
}

export function consultarPreferenciasRecomendacao() {
  return chamarApi<PreferenciasUsuarioRecurso>(`${BASE}/preferencias`);
}

export function salvarPreferenciasRecomendacao(entrada: PreferenciasUsuarioRequisicao) {
  return chamarApi<PreferenciasUsuarioRecurso>(`${BASE}/preferencias`, {
    method: 'PUT',
    corpo: entrada,
  });
}

export function removerPreferenciasRecomendacao() {
  return chamarApi<PreferenciasUsuarioRecurso>(`${BASE}/preferencias/excluir`, {
    method: 'POST',
  });
}
