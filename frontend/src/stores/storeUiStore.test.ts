import { useStoreUiStore } from './storeUiStore';

describe('storeUiStore (R2)', () => {
  beforeEach(() => {
    useStoreUiStore.getState().resetarEstadoUi();
  });

  it('gerencia filtros de catálogo e reseta página ao filtrar ou limpar', () => {
    const store = useStoreUiStore.getState();
    store.definirPaginaCatalogo(3);
    expect(useStoreUiStore.getState().paginaCatalogo).toBe(3);

    store.definirTermoBuscaCatalogo('Luffy');
    store.definirTipoFiltro('CARTA_AVULSA');
    store.definirColecaoFiltro('OP-01');
    store.definirCorFiltro('Vermelho');
    store.definirRaridadeFiltro('SR');
    store.definirPrecoMin('10');
    store.definirPrecoMax('100');
    store.definirOrdenacaoCatalogo('MENOR_PRECO');

    const filtrado = useStoreUiStore.getState();
    expect(filtrado.paginaCatalogo).toBe(1);
    expect(filtrado.termoBuscaCatalogo).toBe('Luffy');
    expect(filtrado.tipoFiltro).toBe('CARTA_AVULSA');
    expect(filtrado.colecaoFiltro).toBe('OP-01');
    expect(filtrado.corFiltro).toBe('Vermelho');
    expect(filtrado.raridadeFiltro).toBe('SR');
    expect(filtrado.precoMin).toBe('10');
    expect(filtrado.precoMax).toBe('100');
    expect(filtrado.ordenacaoCatalogo).toBe('MENOR_PRECO');

    filtrado.limparFiltrosCatalogo();
    const limpo = useStoreUiStore.getState();
    expect(limpo.termoBuscaCatalogo).toBe('');
    expect(limpo.tipoFiltro).toBe('TODOS');
    expect(limpo.colecaoFiltro).toBe('');
    expect(limpo.corFiltro).toBe('');
    expect(limpo.raridadeFiltro).toBe('');
    expect(limpo.precoMin).toBe('');
    expect(limpo.precoMax).toBe('');
    expect(limpo.ordenacaoCatalogo).toBe('RECENTES');
  });

  it('controla modais de endereço, frete/pagamento e resetarEstadoUi', () => {
    const store = useStoreUiStore.getState();
    store.abrirModalSelecionarEndereco();
    expect(useStoreUiStore.getState().modalSelecionarEnderecoAberto).toBe(true);

    store.abrirModalNovoEndereco('end-2');
    expect(useStoreUiStore.getState().modalNovoEnderecoAberto).toBe(true);
    expect(useStoreUiStore.getState().enderecoEditandoId).toBe('end-2');

    store.fecharModalNovoEndereco();
    store.fecharModalSelecionarEndereco();
    expect(useStoreUiStore.getState().modalNovoEnderecoAberto).toBe(false);
    expect(useStoreUiStore.getState().enderecoEditandoId).toBeNull();
    expect(useStoreUiStore.getState().modalSelecionarEnderecoAberto).toBe(false);

    store.definirModalidadeFrete('SEDEX');
    store.definirMetodoPagamento('CARTAO');
    store.definirEnderecoSelecionadoId('end-1');
    expect(useStoreUiStore.getState().modalidadeFrete).toBe('SEDEX');
    expect(useStoreUiStore.getState().metodoPagamento).toBe('CARTAO');
    expect(useStoreUiStore.getState().enderecoSelecionadoId).toBe('end-1');

    store.resetarEstadoUi();
    expect(useStoreUiStore.getState().modalidadeFrete).toBe('PAC');
    expect(useStoreUiStore.getState().metodoPagamento).toBe('PIX');
    expect(useStoreUiStore.getState().enderecoSelecionadoId).toBeNull();
  });
});
