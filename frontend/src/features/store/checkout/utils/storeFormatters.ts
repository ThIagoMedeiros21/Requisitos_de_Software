import type { MetodoPagamento, PedidoDetalheDto } from '../types/store.types';

export function formatarMoedaBrl(valor: number): string {
  return valor.toLocaleString('pt-BR', { style: 'currency', currency: 'BRL' });
}

export function limparCep(valor: string): string {
  return valor.replace(/\D/g, '').slice(0, 8);
}

export function formatarCep(valor: string): string {
  const digitos = limparCep(valor);
  if (digitos.length <= 5) {
    return digitos;
  }
  return `${digitos.slice(0, 5)}-${digitos.slice(5)}`;
}

export function arredondarMoeda(valor: number): number {
  return Math.round((valor + Number.EPSILON) * 100) / 100;
}

/**
 * Prévia financeira no cliente conforme RN004:
 * - PIX aplica 5% de desconto exclusivamente sobre o subtotal dos produtos (nunca sobre o frete).
 * - CARTAO não aplica desconto.
 * O backend permanece a fonte autoritativa via `POST /backend/loja/pedidos/resumo`.
 */
export function calcularPreviewCheckout(
  subtotalProdutos: number,
  valorFrete: number,
  metodoPagamento: MetodoPagamento,
): {
  subtotalProdutos: number;
  valorFrete: number;
  valorDesconto: number;
  valorTotal: number;
} {
  const subtotal = arredondarMoeda(Math.max(0, subtotalProdutos));
  const frete = arredondarMoeda(Math.max(0, valorFrete));
  const valorDesconto = metodoPagamento === 'PIX' ? arredondarMoeda(subtotal * 0.05) : 0;
  const valorTotal = arredondarMoeda(subtotal + frete - valorDesconto);
  return {
    subtotalProdutos: subtotal,
    valorFrete: frete,
    valorDesconto,
    valorTotal,
  };
}

export function formatarContagemRegressiva(
  expiraEmIso: string,
  agoraMs = Date.now(),
): {
  expirado: boolean;
  texto: string;
  segundosRestantes: number;
} {
  const expiraMs = new Date(expiraEmIso).getTime();
  if (Number.isNaN(expiraMs)) {
    return { expirado: false, texto: '30:00', segundosRestantes: 1800 };
  }
  const diffSegundos = Math.floor((expiraMs - agoraMs) / 1000);
  if (diffSegundos <= 0) {
    return { expirado: true, texto: '00:00', segundosRestantes: 0 };
  }
  const minutos = Math.floor(diffSegundos / 60);
  const segundos = diffSegundos % 60;
  const texto = `${String(minutos).padStart(2, '0')}:${String(segundos).padStart(2, '0')}`;
  return { expirado: false, texto, segundosRestantes: diffSegundos };
}

export function formatarDataHoraPtBr(iso: string | null | undefined): string {
  if (!iso) {
    return '—';
  }
  const data = new Date(iso);
  if (Number.isNaN(data.getTime())) {
    return iso;
  }
  return data.toLocaleString('pt-BR', {
    dateStyle: 'short',
    timeStyle: 'short',
  });
}

export function rotuloStatusPedido(status: string): string {
  switch (status.toUpperCase()) {
    case 'PENDENTE':
      return 'Pendente';
    case 'PAGO':
      return 'Pago';
    case 'CANCELADO':
      return 'Cancelado';
    case 'REEMBOLSADO':
      return 'Reembolsado';
    default:
      return status;
  }
}

export function rotuloStatusEnvio(status: string): string {
  switch (status.toUpperCase()) {
    case 'AGUARDANDO_PAGAMENTO':
      return 'Aguardando Pagamento';
    case 'EM_PREPARACAO':
      return 'Em Preparação';
    case 'POSTADO':
    case 'ENVIADO':
      return 'Enviado';
    case 'EM_TRANSITO':
      return 'Em Transporte';
    case 'ENTREGUE':
      return 'Entregue';
    case 'CANCELADO':
      return 'Cancelado';
    default:
      return status;
  }
}

export function rotuloTipoProduto(tipo: string): string {
  switch (tipo.toUpperCase()) {
    case 'CARTA_AVULSA':
      return 'Carta Avulsa';
    case 'BOOSTER_BOX':
      return 'Booster Box';
    case 'DECK':
      return 'Starter Deck';
    default:
      return tipo;
  }
}

export function rotuloMetodoPagamento(metodo: string): string {
  switch (metodo.toUpperCase()) {
    case 'PIX':
      return 'PIX Instantâneo';
    case 'CARTAO':
      return 'Cartão de Crédito';
    default:
      return metodo;
  }
}

export function classeBadgeStatusPedido(status: string): string {
  switch (status.toUpperCase()) {
    case 'PAGO':
      return 'bg-status-positive-bg text-status-positive-text';
    case 'PENDENTE':
      return 'bg-status-warning-bg text-status-warning-text border border-steel-border';
    case 'CANCELADO':
    case 'REEMBOLSADO':
      return 'bg-error-container text-on-error-container';
    default:
      return 'bg-surface-container text-secondary';
  }
}

/**
 * Identifica pedidos do tipo PRESENTE cujo endereço completo do destinatário deve permanecer
 * integralmente oculto (RN007 — R4 Wishlist), seja pelo mascaramento já enviado pelo backend
 * ou quando o usuário autenticado não é o destinatário nem administrador.
 */
export function ehEnderecoPresenteProtegido(
  pedido: Pick<PedidoDetalheDto, 'tipo' | 'destinatario' | 'enderecoEntrega'>,
  usuarioAtual?: string | null,
  ehAdmin = false,
): boolean {
  if (pedido.tipo.toUpperCase() !== 'PRESENTE') {
    return false;
  }
  const mascaradoServidor =
    pedido.enderecoEntrega.cep.includes('*') ||
    pedido.enderecoEntrega.numero.includes('*') ||
    pedido.enderecoEntrega.logradouro.toLowerCase().includes('endereço protegido');
  if (mascaradoServidor) {
    return true;
  }
  if (!ehAdmin && usuarioAtual && usuarioAtual !== pedido.destinatario) {
    return true;
  }
  return false;
}
