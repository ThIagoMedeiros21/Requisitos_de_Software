import { chamarApi } from '../../../../lib/api';
import type {
  AlterarItemCarrinhoEntrada,
  CarrinhoDto,
  CatalogoLojaDto,
  ConfirmarPagamentoEntrada,
  CriarPedidoEntrada,
  DetalheProdutoLojaDto,
  EnderecoClienteDto,
  ExcluirItemCarrinhoEntrada,
  IncluirItemCarrinhoEntrada,
  IniciarTentativaEntrada,
  PedidoDetalheDto,
  PedidoResumoDto,
  RecusarPagamentoEntrada,
  ResumoCheckoutDto,
  ResumoCheckoutEntrada,
  SalvarEnderecoEntrada,
  SimulacaoFreteDto,
  SimularFreteConsulta,
  VitrinePublicaDto,
} from '../types/store.types';

const BASE = '/backend/loja';

export function consultarVitrinePublica() {
  return chamarApi<VitrinePublicaDto>(`${BASE}/vitrine`);
}

export interface FiltrosCatalogoLoja {
  termo?: string;
  colecao?: string;
  cor?: string;
  raridade?: string;
  tipo?: string;
  precoMin?: string;
  precoMax?: string;
  ordenacao?: string;
}

export interface FiltrosPedidosLoja {
  status?: string;
  termo?: string;
  ordenacao?: string;
}

export function consultarCatalogoLoja(filtros: FiltrosCatalogoLoja = {}) {
  const params = new URLSearchParams();
  if (filtros.termo?.trim()) {
    params.set('termo', filtros.termo.trim());
  }
  if (filtros.colecao?.trim()) {
    params.set('colecao', filtros.colecao.trim());
  }
  if (filtros.cor?.trim()) {
    params.set('cor', filtros.cor.trim());
  }
  if (filtros.raridade?.trim()) {
    params.set('raridade', filtros.raridade.trim());
  }
  if (filtros.tipo?.trim() && filtros.tipo.trim() !== 'TODOS') {
    params.set('tipo', filtros.tipo.trim());
  }
  if (filtros.precoMin?.trim()) {
    params.set('precoMin', filtros.precoMin.trim());
  }
  if (filtros.precoMax?.trim()) {
    params.set('precoMax', filtros.precoMax.trim());
  }
  if (filtros.ordenacao?.trim()) {
    params.set('ordenacao', filtros.ordenacao.trim());
  }
  const qs = params.toString();
  return chamarApi<CatalogoLojaDto>(`${BASE}/catalogo/produtos${qs ? `?${qs}` : ''}`);
}

export function consultarProdutoLoja(produtoId: string) {
  return chamarApi<DetalheProdutoLojaDto>(
    `${BASE}/catalogo/produtos/${encodeURIComponent(produtoId.trim())}`,
  );
}

export function obterCarrinho() {
  return chamarApi<CarrinhoDto>(`${BASE}/carrinho`);
}

export function incluirItemCarrinho(entrada: IncluirItemCarrinhoEntrada) {
  return chamarApi<CarrinhoDto>(`${BASE}/carrinho/itens/incluir`, {
    method: 'POST',
    corpo: entrada,
  });
}

export function alterarItemCarrinho(entrada: AlterarItemCarrinhoEntrada) {
  return chamarApi<CarrinhoDto>(`${BASE}/carrinho/itens/alterar`, {
    method: 'POST',
    corpo: entrada,
  });
}

export function excluirItemCarrinho(entrada: ExcluirItemCarrinhoEntrada) {
  return chamarApi<CarrinhoDto>(`${BASE}/carrinho/itens/excluir`, {
    method: 'POST',
    corpo: entrada,
  });
}

export function listarEnderecos() {
  return chamarApi<EnderecoClienteDto[]>(`${BASE}/enderecos`);
}

export function incluirEndereco(entrada: SalvarEnderecoEntrada) {
  return chamarApi<EnderecoClienteDto>(`${BASE}/enderecos/incluir`, {
    method: 'POST',
    corpo: entrada,
  });
}

export function alterarEndereco(enderecoId: string, entrada: SalvarEnderecoEntrada) {
  return chamarApi<EnderecoClienteDto>(
    `${BASE}/enderecos/${encodeURIComponent(enderecoId.trim())}/alterar`,
    {
      method: 'POST',
      corpo: entrada,
    },
  );
}

export function excluirEndereco(enderecoId: string) {
  return chamarApi<EnderecoClienteDto[]>(
    `${BASE}/enderecos/${encodeURIComponent(enderecoId.trim())}/excluir`,
    { method: 'POST' },
  );
}

export function definirEnderecoPrincipal(enderecoId: string) {
  return chamarApi<EnderecoClienteDto>(
    `${BASE}/enderecos/${encodeURIComponent(enderecoId.trim())}/principal`,
    { method: 'POST' },
  );
}

export function simularFrete(consulta: SimularFreteConsulta) {
  const params = new URLSearchParams();
  params.set('cep', consulta.cep.trim());
  if (consulta.modalidade) {
    params.set('modalidade', consulta.modalidade);
  }
  if (consulta.produtoId?.trim()) {
    params.set('produtoId', consulta.produtoId.trim());
  }
  if (consulta.quantidade !== undefined) {
    params.set('quantidade', String(consulta.quantidade));
  }
  if (consulta.pesoGramas !== undefined) {
    params.set('pesoGramas', String(consulta.pesoGramas));
  }
  return chamarApi<SimulacaoFreteDto>(`${BASE}/frete/simular?${params.toString()}`);
}

export function calcularResumoCheckout(entrada: ResumoCheckoutEntrada) {
  return chamarApi<ResumoCheckoutDto>(`${BASE}/pedidos/resumo`, {
    method: 'POST',
    corpo: entrada,
  });
}

export function criarPedido(entrada: CriarPedidoEntrada) {
  return chamarApi<PedidoDetalheDto>(`${BASE}/pedidos/incluir`, {
    method: 'POST',
    corpo: entrada,
  });
}

export function listarPedidos(filtros: FiltrosPedidosLoja = {}) {
  const params = new URLSearchParams();
  if (filtros.status?.trim() && filtros.status.trim() !== 'TODOS') {
    params.set('status', filtros.status.trim());
  }
  if (filtros.termo?.trim()) {
    params.set('termo', filtros.termo.trim());
  }
  if (filtros.ordenacao?.trim()) {
    params.set('ordenacao', filtros.ordenacao.trim());
  }
  const qs = params.toString();
  return chamarApi<PedidoResumoDto[]>(`${BASE}/pedidos${qs ? `?${qs}` : ''}`);
}

export function consultarPedido(pedidoId: string) {
  return chamarApi<PedidoDetalheDto>(`${BASE}/pedidos/${encodeURIComponent(pedidoId.trim())}`);
}

export function iniciarTentativaPagamento(pedidoId: string, entrada: IniciarTentativaEntrada) {
  return chamarApi<PedidoDetalheDto>(
    `${BASE}/pedidos/${encodeURIComponent(pedidoId.trim())}/tentativas`,
    {
      method: 'POST',
      corpo: entrada,
    },
  );
}

export function confirmarPagamento(pedidoId: string, entrada: ConfirmarPagamentoEntrada) {
  return chamarApi<PedidoDetalheDto>(
    `${BASE}/pedidos/${encodeURIComponent(pedidoId.trim())}/confirmar-pagamento`,
    {
      method: 'POST',
      corpo: entrada,
    },
  );
}

export function recusarPagamento(pedidoId: string, entrada: RecusarPagamentoEntrada) {
  return chamarApi<PedidoDetalheDto>(
    `${BASE}/pedidos/${encodeURIComponent(pedidoId.trim())}/recusar-pagamento`,
    {
      method: 'POST',
      corpo: entrada,
    },
  );
}

export function cancelarPedido(pedidoId: string) {
  return chamarApi<PedidoDetalheDto>(
    `${BASE}/pedidos/${encodeURIComponent(pedidoId.trim())}/cancelar`,
    { method: 'POST' },
  );
}

export function reembolsarPedido(pedidoId: string) {
  return chamarApi<PedidoDetalheDto>(
    `${BASE}/pedidos/${encodeURIComponent(pedidoId.trim())}/reembolsar`,
    { method: 'POST' },
  );
}
