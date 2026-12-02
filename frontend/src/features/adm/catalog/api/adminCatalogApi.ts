import { chamarApi } from '../../../../lib/api';
import type {
  AjusteEstoqueDto,
  CartaDto,
  ColecaoDto,
  DeckDto,
  FiltrosCatalogo,
  HistoricoPrecoDto,
  IndicadoresCatalogoDto,
  MotivoEsgotamento,
  NovoProdutoEntrada,
  PesquisaProdutoDto,
  ProdutoCatalogoDto,
} from '../types/adminCatalog.types';

const BASE = '/backend/adm/produto';

function rota(id: string, acao: string) {
  return `${BASE}/${encodeURIComponent(id)}/${acao}`;
}

function postar<T>(url: string, corpo: unknown = {}) {
  return chamarApi<T>(url, { method: 'POST', corpo });
}

export function pesquisarProdutos(filtros: FiltrosCatalogo) {
  const params = new URLSearchParams();
  if (filtros.termo.trim()) params.set('termo', filtros.termo.trim());
  if (filtros.colecao) params.set('colecao', filtros.colecao);
  if (filtros.categoria) params.set('categoria', filtros.categoria);
  if (filtros.visibilidade) params.set('visibilidade', filtros.visibilidade);
  params.set('pagina', String(filtros.pagina));
  params.set('tamanho', String(filtros.tamanho));
  return chamarApi<PesquisaProdutoDto>(`${BASE}/pesquisa?${params.toString()}`);
}

export const buscarIndicadores = () => chamarApi<IndicadoresCatalogoDto>(`${BASE}/indicadores`);
export const visualizarProduto = (id: string) => chamarApi<ProdutoCatalogoDto>(rota(id, 'visualizacao'));
export const listarAjustesEstoque = (id: string) =>
  chamarApi<AjusteEstoqueDto[]>(rota(id, 'ajustes-estoque'));
export const listarHistoricoPrecos = (id: string) =>
  chamarApi<HistoricoPrecoDto[]>(rota(id, 'historico-precos'));

export const incluirProduto = (entrada: NovoProdutoEntrada) =>
  postar<ProdutoCatalogoDto>(`${BASE}/incluir`, entrada);
export const alterarPreco = (id: string, preco: string) =>
  postar<ProdutoCatalogoDto>(rota(id, 'alterar-preco'), { preco });
export const alterarEstoque = (id: string, quantidade: number) =>
  postar<ProdutoCatalogoDto>(rota(id, 'alterar-estoque'), { quantidade });
export const reporEstoque = (id: string, quantidade: number) =>
  postar<ProdutoCatalogoDto>(rota(id, 'repor'), { quantidade });
export const esgotarProduto = (
  id: string,
  motivo: MotivoEsgotamento | null,
  aviseMeHabilitado: boolean,
) => postar<ProdutoCatalogoDto>(rota(id, 'esgotar'), { motivo, aviseMeHabilitado });
export const ocultarProduto = (id: string) => postar<ProdutoCatalogoDto>(rota(id, 'ocultar'));
export const reexibirProduto = (id: string) => postar<ProdutoCatalogoDto>(rota(id, 'reexibir'));
export const excluirProduto = (id: string) =>
  postar<{ resultado: 'EXCLUIDO' | 'OCULTADO' }>(rota(id, 'excluir'));

export const listarColecoes = () => chamarApi<ColecaoDto[]>('/backend/adm/colecao/pesquisa');
export const pesquisarCartas = (termo: string) =>
  chamarApi<CartaDto[]>(`/backend/adm/carta/pesquisa?termo=${encodeURIComponent(termo.trim())}`);
export const listarDecks = () => chamarApi<DeckDto[]>('/backend/adm/deck/pesquisa');
