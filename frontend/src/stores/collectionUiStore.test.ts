import { useCollectionUiStore } from './collectionUiStore';

describe('useCollectionUiStore', () => {
  beforeEach(() => {
    useCollectionUiStore.getState().resetarEstadoUi();
  });

  it('mantém os campos de filtro do binder, busca do modal e feedbackRecente (Guardrail 3)', () => {
    const store = useCollectionUiStore.getState();

    store.definirTermoBuscaBinder('Luffy');
    store.definirColecaoFiltro('OP-01');
    store.definirIdiomaFiltro('Português');
    store.definirCondicaoFiltro('Near Mint');
    store.definirTermoBuscaModal('OP01-003');
    store.definirColecaoFiltroModal('OP-01');
    store.definirFeedbackRecente({
      tipo: 'sucesso',
      titulo: 'Monkey D. Luffy (OP01-003) adicionada!',
      detalhe: '1 exemplar adicionado',
      cartaId: 'OP01-003',
      idioma: 'Português',
      condicao: 'Near Mint',
    });

    const atualizado = useCollectionUiStore.getState();
    expect(atualizado.termoBuscaBinder).toBe('Luffy');
    expect(atualizado.colecaoFiltro).toBe('OP-01');
    expect(atualizado.idiomaFiltro).toBe('Português');
    expect(atualizado.condicaoFiltro).toBe('Near Mint');
    expect(atualizado.termoBuscaModal).toBe('OP01-003');
    expect(atualizado.colecaoFiltroModal).toBe('OP-01');
    expect(atualizado.feedbackRecente?.cartaId).toBe('OP01-003');

    atualizado.limparFiltrosBinder();
    expect(useCollectionUiStore.getState().termoBuscaBinder).toBe('');
    expect(useCollectionUiStore.getState().colecaoFiltro).toBe('');
    expect(useCollectionUiStore.getState().idiomaFiltro).toBe('');
    expect(useCollectionUiStore.getState().condicaoFiltro).toBe('');

    useCollectionUiStore.getState().limparFeedbackRecente();
    expect(useCollectionUiStore.getState().feedbackRecente).toBeNull();
  });

  it('controla abertura e fechamento do modal nos modos inclusão e edição e resetarEstadoUi', () => {
    useCollectionUiStore.getState().abrirModalAdicionar();
    expect(useCollectionUiStore.getState().modalAdicionarAberto).toBe(true);
    expect(useCollectionUiStore.getState().itemEmEdicao).toBeNull();

    useCollectionUiStore.getState().abrirModalEdicao({
      cartaId: 'OP01-015',
      card_set_id: 'OP01-015',
      card_name: 'Tony Tony.Chopper',
      set_id: 'OP-01',
      set_name: 'Romance Dawn',
      idioma: 'Inglês',
      condicao: 'Near Mint',
      quantidade: 2,
      observacoes: 'Guardada em sleeve',
    });

    const emEdicao = useCollectionUiStore.getState();
    expect(emEdicao.modalAdicionarAberto).toBe(true);
    expect(emEdicao.itemEmEdicao?.cartaId).toBe('OP01-015');
    expect(emEdicao.colecaoFiltroModal).toBe('OP-01');

    emEdicao.fecharModal();
    expect(useCollectionUiStore.getState().modalAdicionarAberto).toBe(false);
    expect(useCollectionUiStore.getState().itemEmEdicao).toBeNull();

    useCollectionUiStore.getState().definirTermoBuscaBinder('Zoro');
    useCollectionUiStore.getState().resetarEstadoUi();
    expect(useCollectionUiStore.getState().termoBuscaBinder).toBe('');
    expect(useCollectionUiStore.getState().modalAdicionarAberto).toBe(false);
  });
});
