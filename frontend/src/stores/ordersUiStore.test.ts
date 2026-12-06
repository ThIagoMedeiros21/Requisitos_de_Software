import { TAMANHO_PAGINA_PEDIDOS, useOrdersUiStore } from './ordersUiStore';

describe('ordersUiStore (T2 · Gestão de pedidos)', () => {
  beforeEach(() => useOrdersUiStore.getState().resetarEstadoUi());

  it('volta para a primeira página quando aba, período ou busca mudam', () => {
    const estado = useOrdersUiStore.getState();
    estado.irParaPagina(3);
    estado.definirAba('ENTREGUE');
    expect(useOrdersUiStore.getState().filtros).toMatchObject({ aba: 'ENTREGUE', pagina: 0 });

    estado.irParaPagina(2);
    estado.definirPeriodo('2026-11-01', '2026-11-30');
    expect(useOrdersUiStore.getState().filtros).toMatchObject({ inicio: '2026-11-01', fim: '2026-11-30', pagina: 0 });

    estado.irParaPagina(1);
    estado.definirTermo('nami');
    estado.definirStatusOutros('ESTORNADO');
    expect(useOrdersUiStore.getState().filtros).toMatchObject({ termo: 'nami', statusOutros: 'ESTORNADO', pagina: 0 });

    estado.limparFiltros();
    expect(useOrdersUiStore.getState().filtros).toEqual({
      aba: 'ENTREGUE',
      statusOutros: 'CRIADO',
      inicio: '',
      fim: '',
      termo: '',
      pagina: 0,
      tamanho: TAMANHO_PAGINA_PEDIDOS,
    });
  });

  it('abre e fecha um modal por vez e guarda a faixa de resultado', () => {
    const estado = useOrdersUiStore.getState();
    estado.abrirModal('despachar');
    estado.abrirModal('reembolsar');
    expect(useOrdersUiStore.getState().modal).toBe('reembolsar');
    estado.fecharModal();
    expect(useOrdersUiStore.getState().modal).toBeNull();

    estado.mostrarResultado({ tipo: 'sucesso', mensagem: 'ok' });
    expect(useOrdersUiStore.getState().resultado?.mensagem).toBe('ok');
    estado.limparResultado();
    expect(useOrdersUiStore.getState().resultado).toBeNull();
  });
});
