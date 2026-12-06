/** Contratos do BFF da Gestão do Catálogo (T1 · adm/F002). Valores monetários chegam como string decimal. */

export type CategoriaProduto = 'CARTA_AVULSA' | 'BOOSTER_BOX' | 'DECK';
export type Visibilidade = 'ATIVO' | 'ESGOTADO' | 'OCULTO';
export type MotivoEsgotamento =
  | 'ESTOQUE_FISICO_ZERADO'
  | 'RESERVA_MANUTENCAO_LOTE'
  | 'DEFEITO_AVARIA';
export type TipoAjusteEstoque =
  | 'CADASTRO'
  | 'EDICAO'
  | 'VENDA'
  | 'DEVOLUCAO'
  | 'ESGOTAMENTO'
  | 'REPOSICAO';
export type OrdenacaoProduto = 'NOME' | 'SKU' | 'ESTOQUE' | 'PRECO';

export interface ProdutoCatalogoItemDto {
  id: string;
  sku: string;
  nome: string;
  categoria: CategoriaProduto;
  colecao: string;
  colecaoNome: string;
  carta: string | null;
  acabamento: string | null;
  preco: string;
  precoMinimo: string;
  estoque: number;
  visibilidade: Visibilidade;
  aviseMeHabilitado: boolean;
  quantidadeAjustesPreco: number;
  quantidadeAjustesEstoque: number;
}

export interface PesquisaProdutoDto {
  total: number;
  pagina: number;
  tamanho: number;
  itens: ProdutoCatalogoItemDto[];
}

export interface IndicadoresCatalogoDto {
  totalCadastrado: number;
  valorEmEstoque: string;
  estoqueBaixo: number;
  esgotados: number;
  ocultos: number;
}

export interface ProdutoCatalogoDto {
  id: string;
  sku: string;
  nome: string;
  descricao: string | null;
  categoria: CategoriaProduto;
  colecao: string;
  carta: string | null;
  deck: string | null;
  acabamento: string | null;
  preco: string;
  precoMinimo: string;
  estoque: number;
  visibilidade: Visibilidade;
  aviseMeHabilitado: boolean;
  quantidadeAjustesPreco: number;
  quantidadeAjustesEstoque: number;
  ultimoCodigoAuditoria: string | null;
}

export interface AjusteEstoqueDto {
  codigoAuditoria: string;
  tipo: TipoAjusteEstoque;
  quantidadeAnterior: number;
  quantidadeNova: number;
  motivo: MotivoEsgotamento | null;
  pedidoReferencia: string | null;
  administrador: string | null;
  data: string;
}

export interface HistoricoPrecoDto {
  precoAnterior: string;
  precoNovo: string;
  administrador: string;
  data: string;
}

export interface ColecaoDto {
  codigo: string;
  nome: string;
}

export interface CartaDto {
  codigo: string;
  nome: string;
  tipo: string;
  raridade: string;
  cores: string[];
  colecao: string;
  imagem: string | null;
  lider: boolean;
}

export interface DeckDto {
  id: string;
  nome: string;
  lider: string;
  totalCartas: number;
  quantidadeDon: number;
}

export interface NovoProdutoEntrada {
  nome: string;
  descricao?: string;
  categoria: CategoriaProduto;
  acabamento?: string;
  carta?: string;
  colecao?: string;
  deck?: string;
  preco: string;
  precoMinimo: string;
  estoque: number;
  visibilidade: Visibilidade;
}

export interface FiltrosCatalogo {
  termo: string;
  colecao: string;
  categoria: CategoriaProduto | '';
  visibilidade: Visibilidade | '';
  pagina: number;
  tamanho: number;
}

export const ROTULO_CATEGORIA: Record<CategoriaProduto, string> = {
  CARTA_AVULSA: 'Carta Avulsa',
  BOOSTER_BOX: 'Booster Box',
  DECK: 'Deck',
};

export const ROTULO_VISIBILIDADE: Record<Visibilidade, string> = {
  ATIVO: 'Ativo',
  ESGOTADO: 'Esgotado',
  OCULTO: 'Oculto',
};

export const ROTULO_MOTIVO: Record<MotivoEsgotamento, string> = {
  ESTOQUE_FISICO_ZERADO: 'Estoque físico zerado',
  RESERVA_MANUTENCAO_LOTE: 'Reserva para manutenção de lote',
  DEFEITO_AVARIA: 'Defeito ou avaria',
};

export const ROTULO_AJUSTE: Record<TipoAjusteEstoque, string> = {
  CADASTRO: 'Cadastro',
  EDICAO: 'Edição manual',
  VENDA: 'Venda',
  DEVOLUCAO: 'Devolução',
  ESGOTAMENTO: 'Esgotamento',
  REPOSICAO: 'Reposição',
};

/** Limite do cartão "Alerta de estoque baixo" (estoque de 1 a 4), igual ao backend. */
export const LIMITE_ESTOQUE_BAIXO = 4;

export function formatarReal(valor: string | number): string {
  const numero = typeof valor === 'number' ? valor : Number(valor);
  return numero.toLocaleString('pt-BR', { style: 'currency', currency: 'BRL' });
}
