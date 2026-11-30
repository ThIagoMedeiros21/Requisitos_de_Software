export interface ProgressoColecaoDto {
  colecao: string;
  nomeColecao: string;
  cartasDistintasPossuidas: number;
  totalCatalogado: number;
  percentual: number;
  valorEstimado: number | null;
  parcial: boolean;
  quantidadeItensSemCotacao: number;
}

export interface ItemSemCotacaoDto {
  cartaId: string;
  card_name: string;
  idioma: string;
  condicao: string;
  quantidade: number;
}

export interface ValuationDto {
  valorEstimado: number;
  parcial: boolean;
  quantidadeItensSemCotacao: number;
  itensSemCotacao: ItemSemCotacaoDto[];
}

export interface ValuationPublicoDto {
  valorEstimado: number;
  parcial: boolean;
  quantidadeItensSemCotacao: number;
}

export interface ItemColecaoPessoalDto {
  cartaId: string;
  idioma: string;
  condicao: string;
  quantidade: number;
  observacoes: string | null;
  valorReferencia: number | null;
  subtotal: number | null;
  possuiCotacao: boolean;
  criadoEm: string;
  atualizadoEm: string;
  card_set_id: string;
  card_name: string;
  set_id: string;
  set_name: string;
  rarity: string;
  card_color: string;
  card_type: string;
  card_cost: string | null;
  card_power: string | null;
  sub_types: string | null;
  counter_amount: number | null;
  attribute: string | null;
  market_price: number;
  inventory_price: number;
  card_image_id: string;
  card_image: string | null;
}

export interface ColecaoPessoalVisaoDto {
  usuario: string;
  resumoPublico: boolean;
  totalCartasDistintas: number;
  totalExemplares: number;
  progressos: ProgressoColecaoDto[];
  valuation: ValuationDto;
  itens: ItemColecaoPessoalDto[];
}

export interface ResumoPublicoColecaoDto {
  usuario: string;
  visivel: boolean;
  resumoPublico: boolean;
  progressos: ProgressoColecaoDto[];
  valuation: ValuationPublicoDto;
}

export interface AvisoPosseColecaoDto {
  cartaId: string;
  totalExemplares: number;
  possuiExemplares: boolean;
  mensagem: string | null;
}

export interface CartaCatalogoColecaoDto {
  cartaId: string;
  card_set_id: string;
  card_name: string;
  set_id: string;
  set_name: string;
  rarity: string;
  card_color: string;
  card_type: string;
  card_cost: string | null;
  card_power: string | null;
  sub_types: string | null;
  counter_amount: number | null;
  attribute: string | null;
  market_price: number;
  inventory_price: number;
  card_image_id: string;
  card_image: string | null;
}

export interface ColecaoCatalogoDto {
  colecao: string;
  nomeColecao: string;
  totalCatalogado: number;
}

export interface OpcaoEnumDto {
  codigo: string;
  rotulo: string;
  sigla: string;
}

export interface CotacaoReferenciaDto {
  cartaId: string;
  idioma: string;
  condicao: string;
  valorReferencia: number;
  atualizadoEm: string;
}

export interface CatalogoColecaoDto {
  cartas: CartaCatalogoColecaoDto[];
  colecoes: ColecaoCatalogoDto[];
  idiomas: OpcaoEnumDto[];
  condicoes: OpcaoEnumDto[];
  cotacoes: CotacaoReferenciaDto[];
}

export interface IncluirItemColecaoEntrada {
  cartaId: string;
  idioma: string;
  condicao: string;
  quantidade: number;
  observacoes: string | null;
}

export interface AlterarItemColecaoEntrada {
  cartaId: string;
  idioma: string;
  condicao: string;
  quantidade: number;
  observacoes: string | null;
}

export interface ExcluirItemColecaoEntrada {
  cartaId: string;
  idioma: string;
  condicao: string;
}

export interface AlterarVisibilidadeColecaoEntrada {
  resumoPublico: boolean;
}
