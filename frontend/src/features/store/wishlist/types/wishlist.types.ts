export type TipoNotificacaoWishlist = 'PRECO' | 'ESTOQUE';
export type ModalidadeFreteWishlist = 'PAC' | 'SEDEX';
export type MetodoPagamentoWishlist = 'PIX' | 'CARTAO';

export type FiltroDisponibilidadeWishlist = 'TODOS' | 'EM_ESTOQUE' | 'ESGOTADOS' | 'COM_ALERTA';
export type OrdenacaoWishlist = 'RECENTES' | 'MENOR_PRECO' | 'MAIOR_PRECO' | 'NOME_AZ';
export type FiltroPublicaWishlist = 'TODOS' | 'DISPONIVEIS' | 'ESGOTADOS';

export interface VarianteCompativelDto {
  produtoId: string;
  nome: string;
  condicao: string;
  precoAtual: number;
  quantidadeDisponivel: number;
}

export interface WishlistNotificacaoDto {
  notificacaoId: string;
  tipo: TipoNotificacaoWishlist;
  mensagem: string;
  criadoEm: string;
  lidaEm: string | null;
}

export interface AlertaWishlistDto {
  notificacaoId: string;
  itemWishlistId: string;
  cartaId: string;
  card_name: string;
  condicaoDesejada: string;
  tipo: TipoNotificacaoWishlist;
  mensagem: string;
  criadoEm: string;
  lidaEm: string | null;
}

export interface ItemWishlistDto {
  itemWishlistId: string;
  cartaId: string;
  condicaoDesejada: string;
  quantidadeDesejada: number;
  quantidadeReservada: number;
  quantidadeAdquirida: number;
  quantidadeRestante: number;
  precoAlvo: number | null;
  alertaPrecoAtivo: boolean;
  alertaEstoqueAtivo: boolean;
  precoCondicaoAtendida: boolean;
  estoqueCondicaoAtendida: boolean;
  disponivel: boolean;
  menorPrecoCompativel: number | null;
  quantidadeLojasDisponiveis: number;
  produtoSugeridoId: string | null;
  quantidadePossuidaColecao: number;
  avisoPosseColecao: string | null;
  criadoEm: string;
  atualizadoEm: string;
  variantesCompativeis: VarianteCompativelDto[];
  notificacoes: WishlistNotificacaoDto[];
  card_set_id: string;
  card_name: string;
  set_id: string;
  set_name: string;
  rarity: string;
  card_color: string;
  card_type: string;
  card_cost: string;
  card_power: string;
  sub_types: string;
  counter_amount: number;
  attribute: string;
  market_price: number;
  inventory_price: number;
  card_image_id: string;
  card_image: string;
}

export interface WishlistVisaoDto {
  wishlistId: string | null;
  usuario: string;
  publica: boolean;
  tokenPublico: string | null;
  possuiEnderecoEntrega: boolean;
  totalItens: number;
  totalAlertasAtivos: number;
  totalNotificacoesNaoLidas: number;
  itens: ItemWishlistDto[];
}

export interface ItemWishlistPublicaDto {
  itemWishlistId: string;
  cartaId: string;
  condicaoDesejada: string;
  quantidadeDesejada: number;
  quantidadeReservada: number;
  quantidadeAdquirida: number;
  quantidadeRestante: number;
  disponivel: boolean;
  podePresentear: boolean;
  menorPrecoCompativel: number | null;
  variantesCompativeis: VarianteCompativelDto[];
  card_set_id: string;
  card_name: string;
  set_id: string;
  set_name: string;
  rarity: string;
  card_color: string;
  card_type: string;
  card_cost: string;
  card_power: string;
  sub_types: string;
  counter_amount: number;
  attribute: string;
  market_price: number;
  inventory_price: number;
  card_image_id: string;
  card_image: string;
}

export interface WishlistPublicaDto {
  proprietarioUsuario: string;
  proprietarioApelido: string;
  tokenPublico: string;
  destinatarioPossuiEnderecoValido: boolean;
  totalDesejos: number;
  prontosParaPresente: number;
  aguardandoReposicao: number;
  itens: ItemWishlistPublicaDto[];
}

export interface IncluirItemWishlistEntrada {
  cartaId: string;
  condicaoDesejada: string;
  quantidadeDesejada: number;
  precoAlvo?: number | null;
  alertaPrecoAtivo?: boolean | null;
  alertaEstoqueAtivo?: boolean | null;
}

export interface AlterarItemWishlistEntrada {
  quantidadeDesejada: number;
  precoAlvo?: number | null;
  alertaPrecoAtivo?: boolean | null;
  alertaEstoqueAtivo?: boolean | null;
}

export interface CheckoutPresenteEntrada {
  itemWishlistId: string;
  produtoId: string;
  quantidade: number;
  modalidadeFrete: ModalidadeFreteWishlist;
  metodoPagamento: MetodoPagamentoWishlist;
}

export interface ResumoCheckoutPresenteDto {
  subtotalProdutos: number;
  valorFrete: number;
  valorDesconto: number;
  valorTotal: number;
  prazoEntregaDias: number;
  metodoPagamento: MetodoPagamentoWishlist | string;
  modalidadeFrete: ModalidadeFreteWishlist | string;
  destinoMascarado: string;
}

export interface AvisoPosseColecaoDto {
  cartaId: string;
  totalExemplares: number;
  possuiExemplares: boolean;
  mensagem: string | null;
}
