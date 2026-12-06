import { TAMANHO_PAGINA_CATALOGO, useCatalogUiStore } from './catalogUiStore';

describe('catalogUiStore (T1 · Gestão do Catálogo)', () => {
  beforeEach(() => useCatalogUiStore.getState().resetarEstadoUi());

  it('volta para a primeira página quando um filtro muda', () => {
    const estado = useCatalogUiStore.getState();
    estado.irParaPagina(3);
    expect(useCatalogUiStore.getState().filtros.pagina).toBe(3);

    estado.definirCategoria('DECK');
    expect(useCatalogUiStore.getState().filtros).toMatchObject({ categoria: 'DECK', pagina: 0 });

    estado.irParaPagina(2);
    estado.definirTermo('zoro');
    expect(useCatalogUiStore.getState().filtros).toMatchObject({ termo: 'zoro', pagina: 0 });

    estado.limparFiltros();
    expect(useCatalogUiStore.getState().filtros).toEqual({
      termo: '',
      colecao: '',
      categoria: '',
      visibilidade: '',
      pagina: 0,
      tamanho: TAMANHO_PAGINA_CATALOGO,
    });
  });

  it('conduz o cadastro em duas etapas e descarta o rascunho ao fechar', () => {
    const estado = useCatalogUiStore.getState();
    estado.abrirCadastro();
    expect(useCatalogUiStore.getState().etapaCadastro).toBe('formulario');

    const rascunho = {
      nome: 'Booster Box Paramount War (OP-02)',
      categoria: 'BOOSTER_BOX' as const,
      colecao: 'OP-02',
      preco: '520.00',
      precoMinimo: '400.00',
      estoque: 3,
      visibilidade: 'ATIVO' as const,
    };
    estado.avancarParaConfirmacao(rascunho);
    expect(useCatalogUiStore.getState()).toMatchObject({ etapaCadastro: 'confirmacao', rascunhoCadastro: rascunho });

    estado.voltarParaFormulario();
    expect(useCatalogUiStore.getState().etapaCadastro).toBe('formulario');

    estado.fecharCadastro();
    expect(useCatalogUiStore.getState()).toMatchObject({ etapaCadastro: 'fechado', rascunhoCadastro: null });
  });

  it('abre e fecha painéis e guarda a faixa de resultado', () => {
    const estado = useCatalogUiStore.getState();
    estado.abrirEdicao('7');
    estado.abrirEsgotar('7');
    estado.mostrarResultado({ tipo: 'esgotado', mensagem: 'ok', produtoId: '7', codigoAuditoria: 'AUD-1' });
    expect(useCatalogUiStore.getState()).toMatchObject({
      produtoEmEdicaoId: '7',
      produtoParaEsgotarId: '7',
      resultado: { codigoAuditoria: 'AUD-1' },
    });
    estado.fecharEsgotar();
    estado.fecharEdicao();
    estado.limparResultado();
    expect(useCatalogUiStore.getState()).toMatchObject({
      produtoEmEdicaoId: null,
      produtoParaEsgotarId: null,
      resultado: null,
    });
  });
});
