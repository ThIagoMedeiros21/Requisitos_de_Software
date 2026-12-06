import { create } from 'zustand';

/** Abas da tela do administrador (T-P24). */
export type AbaAviseMeAdm = 'filas' | 'lotes';

export interface PeriodoAviseMe {
  inicio: string;
  fim: string;
}

interface EstadoAviseMeUi {
  aba: AbaAviseMeAdm;
  periodo: PeriodoAviseMe;
  filaAberta: string | null;
  loteAberto: number | null;
  /** IDs de notificações que já viraram alerta do navegador (canal push, decisão D3). */
  alertados: number[];
  definirAba: (aba: AbaAviseMeAdm) => void;
  definirPeriodo: (campo: keyof PeriodoAviseMe, valor: string) => void;
  limparPeriodo: () => void;
  alternarFila: (sku: string) => void;
  abrirLote: (id: number) => void;
  fecharLote: () => void;
  registrarAlertados: (ids: number[]) => void;
  resetarEstadoUi: () => void;
}

const periodoInicial: PeriodoAviseMe = { inicio: '', fim: '' };

const estadoInicial = {
  aba: 'filas' as AbaAviseMeAdm,
  periodo: periodoInicial,
  filaAberta: null,
  loteAberto: null,
  alertados: [] as number[],
};

export const useAviseMeUiStore = create<EstadoAviseMeUi>((set) => ({
  ...estadoInicial,
  definirAba: (aba) => set({ aba }),
  definirPeriodo: (campo, valor) => set((s) => ({ periodo: { ...s.periodo, [campo]: valor } })),
  limparPeriodo: () => set({ periodo: periodoInicial }),
  alternarFila: (sku) => set((s) => ({ filaAberta: s.filaAberta === sku ? null : sku })),
  abrirLote: (loteAberto) => set({ loteAberto }),
  fecharLote: () => set({ loteAberto: null }),
  registrarAlertados: (ids) =>
    set((s) => ({ alertados: [...s.alertados, ...ids.filter((id) => !s.alertados.includes(id))] })),
  resetarEstadoUi: () => set(estadoInicial),
}));
