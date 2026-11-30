import { chamarApi } from '../../../../lib/api';
import type {
  AlterarItemColecaoEntrada,
  AlterarVisibilidadeColecaoEntrada,
  AvisoPosseColecaoDto,
  CatalogoColecaoDto,
  ColecaoPessoalVisaoDto,
  ExcluirItemColecaoEntrada,
  IncluirItemColecaoEntrada,
  ResumoPublicoColecaoDto,
} from '../types/collection.types';

const BASE = '/backend/comunidade/colecao-pessoal';

export interface FiltrosPesquisaColecao {
  colecao?: string;
  termo?: string;
  idioma?: string;
  condicao?: string;
}

export function pesquisarColecaoPessoal(filtros: FiltrosPesquisaColecao = {}) {
  const params = new URLSearchParams();
  if (filtros.colecao?.trim()) {
    params.set('colecao', filtros.colecao.trim());
  }
  if (filtros.termo?.trim()) {
    params.set('termo', filtros.termo.trim());
  }
  if (filtros.idioma?.trim()) {
    params.set('idioma', filtros.idioma.trim());
  }
  if (filtros.condicao?.trim()) {
    params.set('condicao', filtros.condicao.trim());
  }
  const qs = params.toString();
  return chamarApi<ColecaoPessoalVisaoDto>(`${BASE}/pesquisa${qs ? `?${qs}` : ''}`);
}

export function consultarCatalogoColecao(termo = '', colecao = '') {
  const params = new URLSearchParams();
  if (termo.trim()) {
    params.set('termo', termo.trim());
  }
  if (colecao.trim()) {
    params.set('colecao', colecao.trim());
  }
  const qs = params.toString();
  return chamarApi<CatalogoColecaoDto>(`${BASE}/catalogo${qs ? `?${qs}` : ''}`);
}

export function consultarResumoPublicoColecao(usuarioId: string) {
  return chamarApi<ResumoPublicoColecaoDto>(
    `${BASE}/perfil/${encodeURIComponent(usuarioId.trim())}/resumo`,
  );
}

export function consultarPosseCarta(cartaId: string) {
  return chamarApi<AvisoPosseColecaoDto>(`${BASE}/posse/${encodeURIComponent(cartaId.trim())}`);
}

export function incluirItemColecao(entrada: IncluirItemColecaoEntrada) {
  return chamarApi<ColecaoPessoalVisaoDto>(`${BASE}/itens/incluir`, {
    method: 'POST',
    corpo: entrada,
  });
}

export function alterarItemColecao(entrada: AlterarItemColecaoEntrada) {
  return chamarApi<ColecaoPessoalVisaoDto>(`${BASE}/itens/alterar`, {
    method: 'POST',
    corpo: entrada,
  });
}

export function excluirItemColecao(entrada: ExcluirItemColecaoEntrada) {
  return chamarApi<ColecaoPessoalVisaoDto>(`${BASE}/itens/excluir`, {
    method: 'POST',
    corpo: entrada,
  });
}

export function alterarVisibilidadeColecao(resumoPublico: boolean) {
  const corpo: AlterarVisibilidadeColecaoEntrada = { resumoPublico };
  return chamarApi<ColecaoPessoalVisaoDto>(`${BASE}/visibilidade`, {
    method: 'POST',
    corpo,
  });
}
