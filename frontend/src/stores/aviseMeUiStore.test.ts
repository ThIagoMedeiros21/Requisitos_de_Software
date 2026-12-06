import { useAviseMeUiStore } from './aviseMeUiStore';

describe('aviseMeUiStore', () => {
  beforeEach(() => useAviseMeUiStore.getState().resetarEstadoUi());

  it('alterna a fila expandida e o lote aberto', () => {
    const estado = useAviseMeUiStore.getState();
    estado.alternarFila('PRD-BB-OP01');
    expect(useAviseMeUiStore.getState().filaAberta).toBe('PRD-BB-OP01');
    estado.alternarFila('PRD-BB-OP01');
    expect(useAviseMeUiStore.getState().filaAberta).toBeNull();
    estado.abrirLote(5);
    expect(useAviseMeUiStore.getState().loteAberto).toBe(5);
    estado.fecharLote();
    expect(useAviseMeUiStore.getState().loteAberto).toBeNull();
  });

  it('registra cada notificação alertada uma única vez', () => {
    const estado = useAviseMeUiStore.getState();
    estado.registrarAlertados([1, 2]);
    estado.registrarAlertados([2, 3]);
    expect(useAviseMeUiStore.getState().alertados).toEqual([1, 2, 3]);
  });

  it('define e limpa o período', () => {
    const estado = useAviseMeUiStore.getState();
    estado.definirPeriodo('inicio', '2026-11-01');
    expect(useAviseMeUiStore.getState().periodo).toEqual({ inicio: '2026-11-01', fim: '' });
    estado.limparPeriodo();
    expect(useAviseMeUiStore.getState().periodo).toEqual({ inicio: '', fim: '' });
  });
});
