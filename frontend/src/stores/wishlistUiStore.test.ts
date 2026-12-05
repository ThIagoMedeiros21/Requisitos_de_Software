import { beforeEach, describe, expect, it } from 'vitest';
import { useWishlistUiStore } from './wishlistUiStore';

describe('wishlistUiStore', () => {
  beforeEach(() => {
    useWishlistUiStore.getState().resetarEstadoUi();
  });

  it('inicia com estado padrão limpo', () => {
    const estado = useWishlistUiStore.getState();
    expect(estado.filtroDisponibilidade).toBe('TODOS');
    expect(estado.ordenacao).toBe('RECENTES');
    expect(estado.modalAdicionarAberto).toBe(false);
    expect(estado.itemEmEdicaoId).toBeNull();
    expect(estado.cartaPreSelecionadaId).toBeNull();
    expect(estado.condicaoPreSelecionada).toBeNull();
    expect(estado.gavetaAlertasAberta).toBe(false);
    expect(estado.modalPresenteItemId).toBeNull();
    expect(estado.filtroPublica).toBe('TODOS');
    expect(estado.bannerFeedback).toBeNull();
    expect(estado.itemRecemAdicionadoId).toBeNull();
  });

  it('gerencia filtros, ordenação, modais, gaveta de alertas e banner de feedback', () => {
    const store = useWishlistUiStore.getState();

    store.definirFiltroDisponibilidade('EM_ESTOQUE');
    store.definirOrdenacao('MENOR_PRECO');
    store.definirFiltroPublica('DISPONIVEIS');
    expect(useWishlistUiStore.getState().filtroDisponibilidade).toBe('EM_ESTOQUE');
    expect(useWishlistUiStore.getState().ordenacao).toBe('MENOR_PRECO');
    expect(useWishlistUiStore.getState().filtroPublica).toBe('DISPONIVEIS');

    store.abrirModalAdicionar('OP01-001', 'Near Mint');
    expect(useWishlistUiStore.getState().modalAdicionarAberto).toBe(true);
    expect(useWishlistUiStore.getState().itemEmEdicaoId).toBeNull();
    expect(useWishlistUiStore.getState().cartaPreSelecionadaId).toBe('OP01-001');
    expect(useWishlistUiStore.getState().condicaoPreSelecionada).toBe('Near Mint');

    store.abrirModalEdicao('IWL-123');
    expect(useWishlistUiStore.getState().modalAdicionarAberto).toBe(true);
    expect(useWishlistUiStore.getState().itemEmEdicaoId).toBe('IWL-123');
    expect(useWishlistUiStore.getState().cartaPreSelecionadaId).toBeNull();

    store.fecharModalAdicionar();
    expect(useWishlistUiStore.getState().modalAdicionarAberto).toBe(false);
    expect(useWishlistUiStore.getState().itemEmEdicaoId).toBeNull();

    store.abrirGavetaAlertas();
    expect(useWishlistUiStore.getState().gavetaAlertasAberta).toBe(true);
    store.fecharGavetaAlertas();
    expect(useWishlistUiStore.getState().gavetaAlertasAberta).toBe(false);

    store.abrirModalPresente('IWL-999');
    expect(useWishlistUiStore.getState().modalPresenteItemId).toBe('IWL-999');
    store.fecharModalPresente();
    expect(useWishlistUiStore.getState().modalPresenteItemId).toBeNull();

    store.definirBannerFeedback('Carta adicionada!', 'IWL-NEW');
    expect(useWishlistUiStore.getState().bannerFeedback).toBe('Carta adicionada!');
    expect(useWishlistUiStore.getState().itemRecemAdicionadoId).toBe('IWL-NEW');

    store.limparBannerFeedback();
    expect(useWishlistUiStore.getState().bannerFeedback).toBeNull();
    expect(useWishlistUiStore.getState().itemRecemAdicionadoId).toBeNull();

    store.abrirModalAdicionar('OP01-003');
    store.definirFiltroDisponibilidade('ESGOTADOS');
    store.resetarEstadoUi();
    expect(useWishlistUiStore.getState().modalAdicionarAberto).toBe(false);
    expect(useWishlistUiStore.getState().filtroDisponibilidade).toBe('TODOS');
  });
});
