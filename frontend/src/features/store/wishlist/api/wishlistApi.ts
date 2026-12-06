import { chamarApi } from '../../../../lib/api';
import type { CatalogoColecaoDto } from '../../../community/collection/types/collection.types';
import type {
  CarrinhoDto,
  IncluirItemCarrinhoEntrada,
  PedidoDetalheDto,
} from '../../checkout/types/store.types';
import type {
  AlertaWishlistDto,
  AlterarItemWishlistEntrada,
  AvisoPosseColecaoDto,
  CheckoutPresenteEntrada,
  IncluirItemWishlistEntrada,
  ResumoCheckoutPresenteDto,
  WishlistPublicaDto,
  WishlistVisaoDto,
} from '../types/wishlist.types';

const BASE = '/backend/loja/wishlist';

export function consultarMinhaWishlist() {
  return chamarApi<WishlistVisaoDto>(BASE);
}

export function consultarPosseWishlist(cartaId: string) {
  return chamarApi<AvisoPosseColecaoDto>(`${BASE}/posse/${encodeURIComponent(cartaId.trim())}`);
}

export function incluirItemWishlist(entrada: IncluirItemWishlistEntrada) {
  return chamarApi<WishlistVisaoDto>(`${BASE}/itens/incluir`, {
    method: 'POST',
    corpo: entrada,
  });
}

export function alterarItemWishlist(itemId: string, entrada: AlterarItemWishlistEntrada) {
  return chamarApi<WishlistVisaoDto>(`${BASE}/itens/${encodeURIComponent(itemId)}/alterar`, {
    method: 'POST',
    corpo: entrada,
  });
}

export function atualizarItemWishlistPut(itemId: string, entrada: AlterarItemWishlistEntrada) {
  return chamarApi<WishlistVisaoDto>(`${BASE}/itens/${encodeURIComponent(itemId)}`, {
    method: 'PUT',
    corpo: entrada,
  });
}

export function excluirItemWishlist(itemId: string) {
  return chamarApi<WishlistVisaoDto>(`${BASE}/itens/${encodeURIComponent(itemId)}/excluir`, {
    method: 'POST',
  });
}

export function excluirItemWishlistDelete(itemId: string) {
  return chamarApi<WishlistVisaoDto>(`${BASE}/itens/${encodeURIComponent(itemId)}`, {
    method: 'DELETE',
  });
}

export function habilitarCompartilhamentoWishlist() {
  return chamarApi<WishlistVisaoDto>(`${BASE}/compartilhamento/habilitar`, {
    method: 'POST',
  });
}

export function rotacionarTokenWishlist() {
  return chamarApi<WishlistVisaoDto>(`${BASE}/compartilhamento/rotacionar`, {
    method: 'POST',
  });
}

export function desabilitarCompartilhamentoWishlist() {
  return chamarApi<WishlistVisaoDto>(`${BASE}/compartilhamento/desabilitar`, {
    method: 'POST',
  });
}

export function listarAlertasWishlist() {
  return chamarApi<AlertaWishlistDto[]>(`${BASE}/alertas`);
}

export function verificarAlertasWishlist() {
  return chamarApi<WishlistVisaoDto>(`${BASE}/alertas/verificar`, {
    method: 'POST',
  });
}

export function marcarAlertaWishlistLido(notificacaoId: string) {
  return chamarApi<WishlistVisaoDto>(`${BASE}/alertas/${encodeURIComponent(notificacaoId)}/ler`, {
    method: 'POST',
  });
}

export function consultarWishlistPublica(token: string) {
  return chamarApi<WishlistPublicaDto>(`${BASE}/publica/${encodeURIComponent(token.trim())}`);
}

export function calcularResumoPresente(token: string, entrada: CheckoutPresenteEntrada) {
  return chamarApi<ResumoCheckoutPresenteDto>(
    `${BASE}/publica/${encodeURIComponent(token.trim())}/presentes/resumo`,
    {
      method: 'POST',
      corpo: entrada,
    },
  );
}

export function criarPedidoPresente(token: string, entrada: CheckoutPresenteEntrada) {
  return chamarApi<PedidoDetalheDto>(
    `${BASE}/publica/${encodeURIComponent(token.trim())}/presentes`,
    {
      method: 'POST',
      corpo: entrada,
    },
  );
}

export function consultarCatalogoCartasWishlist(termo = '', colecao = '') {
  const params = new URLSearchParams();
  if (termo.trim()) {
    params.set('termo', termo.trim());
  }
  if (colecao.trim()) {
    params.set('colecao', colecao.trim());
  }
  const qs = params.toString();
  return chamarApi<CatalogoColecaoDto>(
    `/backend/comunidade/colecao-pessoal/catalogo${qs ? `?${qs}` : ''}`,
  );
}

export function incluirItemCarrinhoWishlist(entrada: IncluirItemCarrinhoEntrada) {
  return chamarApi<CarrinhoDto>('/backend/loja/carrinho/itens/incluir', {
    method: 'POST',
    corpo: entrada,
  });
}
