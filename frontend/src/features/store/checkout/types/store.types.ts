export type TipoProdutoLoja = 'CARTA_AVULSA' | 'BOOSTER_BOX' | 'DECK';
export type ModalidadeFrete = 'PAC' | 'SEDEX';
export type MetodoPagamento = 'PIX' | 'CARTAO';
export type StatusPedido = 'PENDENTE' | 'PAGO' | 'CANCELADO' | 'REEMBOLSADO';
export type StatusTentativaPagamento = 'PENDENTE' | 'APROVADA' | 'RECUSADA' | 'INVALIDADA';
export type StatusEnvio =
  | 'AGUARDANDO_PAGAMENTO'
  | 'EM_PREPARACAO'
  | 'ENVIADO'
  | 'EM_TRANSITO'
  | 'ENTREGUE'
  | 'CANCELADO';
export type OrdenacaoCatalogo = 'RECENTES' | 'MENOR_PRECO' | 'MAIOR_PRECO' | 'NOME_AZ';
export type OrdenacaoPedidos = 'RECENTES' | 'VALOR_TOTAL';

export interface ProdutoLojaDto {
  produtoId: string;
  cartaId: string | null;
  colecaoId: string | null;
  nome: string;
  tipoProduto: TipoProdutoLoja | string;
  condicao: string | null;
  cor: string | null;
  raridade: string | null;
  tipoCarta: string | null;
  precoAtual: number;
  pesoGramas: number;
  ativo: boolean;
  quantidadeTotal: number;
  quantidadeReservada: number;
  quantidadeDisponivel: number;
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
  card_image: string | null;
  mediaAvaliacao?: number;
  quantidadeAvaliacoes?: number;
}

export interface BannerSlideVitrineDto {
  id: string;
  tipo: 'PROMOCAO' | 'ABERTURA_VIDEO' | string;
  badge: string;
  titulo: string;
  subtitulo: string;
  imagemFundo: string | null;
  imagemCarta: string | null;
  videoUrl: string | null;
  precoOriginal: number | null;
  precoPromocional: number | null;
  ctaTexto: string;
  ctaLink: string;
  aberturaNumero: number | null;
  artista: string | null;
  episodios: string | null;
}

export interface SecaoTematicaVitrineDto {
  id: string;
  titulo: string;
  subtitulo: string;
  ctaLink: string;
  produtos: ProdutoLojaDto[];
}

export interface VitrinePublicaDto {
  bannerSlides: BannerSlideVitrineDto[];
  secoesTematicas: SecaoTematicaVitrineDto[];
}

export interface FiltrosDisponiveisCatalogoDto {
  colecoes: string[];
  cores: string[];
  raridades: string[];
  tipos: string[];
}

export interface CatalogoLojaDto {
  produtos: ProdutoLojaDto[];
  filtrosDisponiveis: FiltrosDisponiveisCatalogoDto;
}

export interface VarianteProdutoDto {
  produtoId: string;
  condicao: string;
  precoAtual: number;
  quantidadeDisponivel: number;
}

export interface DetalheProdutoLojaDto extends ProdutoLojaDto {
  variantes: VarianteProdutoDto[];
}

export interface ItemCarrinhoDto {
  produtoId: string;
  cartaId: string | null;
  nome: string;
  tipoProduto: TipoProdutoLoja | string;
  condicao: string | null;
  precoUnitario: number;
  quantidade: number;
  subtotalItem: number;
  pesoGramas: number;
  quantidadeDisponivel: number;
  card_image: string | null;
}

export interface CarrinhoDto {
  carrinhoId: string;
  usuario: string;
  quantidadeTotalItens: number;
  pesoTotalGramas: number;
  subtotalProdutos: number;
  itens: ItemCarrinhoDto[];
}

export interface IncluirItemCarrinhoEntrada {
  produtoId: string;
  quantidade: number;
}

export interface AlterarItemCarrinhoEntrada {
  produtoId: string;
  quantidade: number;
}

export interface ExcluirItemCarrinhoEntrada {
  produtoId: string;
}

export interface EnderecoClienteDto {
  enderecoId: string;
  destinatario: string;
  cep: string;
  logradouro: string;
  numero: string;
  complemento: string | null;
  bairro: string;
  cidade: string;
  uf: string;
  principal: boolean;
}

export interface SalvarEnderecoEntrada {
  destinatario: string;
  cep: string;
  logradouro: string;
  numero: string;
  complemento?: string | null;
  bairro: string;
  cidade: string;
  uf: string;
  principal: boolean;
}

export interface OpcaoFreteDto {
  modalidade: ModalidadeFrete | string;
  valor: number;
  prazoDias: number;
}

export interface SimulacaoFreteDto {
  cep: string;
  pesoTotalGramas: number;
  modalidade: ModalidadeFrete | string;
  valor: number;
  prazoDias: number;
  opcoes: OpcaoFreteDto[];
}

export interface SimularFreteConsulta {
  cep: string;
  modalidade?: ModalidadeFrete;
  produtoId?: string;
  quantidade?: number;
  pesoGramas?: number;
}

export interface ResumoCheckoutEntrada {
  enderecoId?: string;
  cep?: string;
  modalidadeFrete: ModalidadeFrete;
  metodoPagamento: MetodoPagamento;
}

export interface ResumoCheckoutDto {
  subtotalProdutos: number;
  valorFrete: number;
  valorDesconto: number;
  valorTotal: number;
  prazoEntregaDias: number;
  metodoPagamento: MetodoPagamento | string;
  modalidadeFrete: ModalidadeFrete | string;
}

export interface CriarPedidoEntrada {
  enderecoId: string;
  modalidadeFrete: ModalidadeFrete;
  metodoPagamento: MetodoPagamento;
}

export interface ItemPedidoDto {
  produtoId: string;
  cartaId: string | null;
  nomeProduto: string;
  quantidade: number;
  precoUnitario: number;
  subtotalItem: number;
  card_image: string | null;
}

export interface EnderecoEntregaDto {
  cep: string;
  logradouro: string;
  numero: string;
  complemento: string | null;
  bairro: string;
  cidade: string;
  uf: string;
}

export interface FretePedidoDto {
  modalidade: ModalidadeFrete | string;
  valor: number;
  prazoDias: number;
}

export interface EnvioPedidoDto {
  status: StatusEnvio | string;
  codigoRastreio: string | null;
  postadoEm: string | null;
  entregueEm: string | null;
}

export interface TentativaPagamentoDto {
  tentativaId: string;
  metodo: MetodoPagamento | string;
  valor: number;
  status: StatusTentativaPagamento | string;
  referenciaExterna: string | null;
  criadoEm: string;
  finalizadoEm: string | null;
}

export interface EventoPedidoDto {
  tipoEvento: string;
  descricao: string;
  ocorridoEm: string;
}

export interface ConciliacaoPagamentoDto {
  conciliacaoId: string;
  tentativaId: string | null;
  metodo: MetodoPagamento | string;
  valorRecebido: number;
  valorEsperado: number | null;
  motivo: string;
  status: string;
  referenciaExterna: string | null;
  registradoEm: string;
}

export interface PedidoResumoDto {
  pedidoId: string;
  comprador: string;
  destinatario: string;
  tipo: string;
  status: StatusPedido | string;
  metodoPagamentoAtual: MetodoPagamento | string;
  subtotalProdutos: number;
  valorFrete: number;
  valorDesconto: number;
  valorTotal: number;
  freteModalidade: ModalidadeFrete | string;
  fretePrazoDias: number;
  statusEnvio: StatusEnvio | string;
  codigoRastreio: string | null;
  quantidadeItens: number;
  criadoEm: string;
  expiraEm: string;
  pagoEm: string | null;
  itens: ItemPedidoDto[];
}

export interface PedidoDetalheDto {
  pedidoId: string;
  comprador: string;
  destinatario: string;
  tipo: string;
  status: StatusPedido | string;
  metodoPagamentoAtual: MetodoPagamento | string;
  tentativaVigenteId: string | null;
  subtotalProdutos: number;
  valorFrete: number;
  valorDesconto: number;
  valorTotal: number;
  criadoEm: string;
  expiraEm: string;
  pagoEm: string | null;
  enderecoEntrega: EnderecoEntregaDto;
  frete: FretePedidoDto;
  envio: EnvioPedidoDto;
  itens: ItemPedidoDto[];
  tentativas: TentativaPagamentoDto[];
  eventos: EventoPedidoDto[];
  conciliacoes: ConciliacaoPagamentoDto[];
}

export interface IniciarTentativaEntrada {
  metodo: MetodoPagamento;
}

export interface ConfirmarPagamentoEntrada {
  tentativaId?: string;
  metodo: MetodoPagamento;
  valor: number;
  referenciaExterna?: string;
}

export interface RecusarPagamentoEntrada {
  tentativaId: string;
  motivo?: string;
}
