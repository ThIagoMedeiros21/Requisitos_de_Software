import { useRecommendationsUiStore } from './recommendationsUiStore';

describe('useRecommendationsUiStore', () => {
  beforeEach(() => {
    useRecommendationsUiStore.getState().resetarEstadoUi();
  });

  it('inicializa com estado padrão limpo', () => {
    const estado = useRecommendationsUiStore.getState();
    expect(estado.abaAtiva).toBe('PARA_VOCE');
    expect(estado.modalPreferenciasAberto).toBe(false);
    expect(estado.cartaMotivoAbertaId).toBeNull();
    expect(estado.colecaoFiltro).toBe('');
    expect(estado.corFiltro).toBe('');
    expect(estado.tipoFiltro).toBe('');
    expect(estado.raridadeFiltro).toBe('');
    expect(estado.faixaPrecoFiltro).toBe('');
    expect(estado.precoMinFiltro).toBe('');
    expect(estado.precoMaxFiltro).toBe('');
    expect(estado.ordenacao).toBe('RELEVANCIA');
  });

  it('alterna abas, abre/fecha modal e alterna explicação da carta', () => {
    const store = useRecommendationsUiStore.getState();

    store.alternarCartaMotivo('OP01-025');
    expect(useRecommendationsUiStore.getState().cartaMotivoAbertaId).toBe('OP01-025');

    store.alternarCartaMotivo('OP01-025');
    expect(useRecommendationsUiStore.getState().cartaMotivoAbertaId).toBeNull();

    store.alternarCartaMotivo('OP01-003');
    store.definirAbaAtiva('POPULARES');
    expect(useRecommendationsUiStore.getState().abaAtiva).toBe('POPULARES');
    expect(useRecommendationsUiStore.getState().cartaMotivoAbertaId).toBeNull();

    store.abrirModalPreferencias();
    expect(useRecommendationsUiStore.getState().modalPreferenciasAberto).toBe(true);
    store.fecharModalPreferencias();
    expect(useRecommendationsUiStore.getState().modalPreferenciasAberto).toBe(false);
  });

  it('atualiza filtros, presets de faixa de preço e limpa filtros sem apagar aba ativa', () => {
    const store = useRecommendationsUiStore.getState();

    store.definirAbaAtiva('POPULARES');
    store.definirColecaoFiltro('OP-01');
    store.definirCorFiltro('Vermelho');
    store.definirTipoFiltro('Character');
    store.definirRaridadeFiltro('SR');
    store.definirFaixaPrecoFiltro('50_150');
    store.definirOrdenacao('MENOR_PRECO');

    let atual = useRecommendationsUiStore.getState();
    expect(atual.colecaoFiltro).toBe('OP-01');
    expect(atual.corFiltro).toBe('Vermelho');
    expect(atual.tipoFiltro).toBe('Character');
    expect(atual.raridadeFiltro).toBe('SR');
    expect(atual.faixaPrecoFiltro).toBe('50_150');
    expect(atual.precoMinFiltro).toBe('50');
    expect(atual.precoMaxFiltro).toBe('150');
    expect(atual.ordenacao).toBe('MENOR_PRECO');

    store.definirPrecoMinFiltro('25');
    atual = useRecommendationsUiStore.getState();
    expect(atual.faixaPrecoFiltro).toBe('PERSONALIZADA');
    expect(atual.precoMinFiltro).toBe('25');

    store.limparFiltros();
    atual = useRecommendationsUiStore.getState();
    expect(atual.abaAtiva).toBe('POPULARES');
    expect(atual.colecaoFiltro).toBe('');
    expect(atual.corFiltro).toBe('');
    expect(atual.tipoFiltro).toBe('');
    expect(atual.raridadeFiltro).toBe('');
    expect(atual.faixaPrecoFiltro).toBe('');
    expect(atual.precoMinFiltro).toBe('');
    expect(atual.precoMaxFiltro).toBe('');
    expect(atual.ordenacao).toBe('RELEVANCIA');

    store.resetarEstadoUi();
    expect(useRecommendationsUiStore.getState().abaAtiva).toBe('PARA_VOCE');
  });
});
