import { create } from 'zustand';
import type {
  CategoriaProduto,
  FiltrosCatalogo,
  NovoProdutoEntrada,
  Visibilidade,
} from '../features/adm/catalog/types/adminCatalog.types';

/** Faixa de resultado exibida acima da tabela após uma mutação (telas T-P02, T-P05 e T-P08). */
export interface ResultadoCatalogo {
  tipo: 'sucesso' | 'esgotado' | 'aviso';
  mensagem: string;
  produtoId?: string;
  codigoAuditoria?: string;
}

export type EtapaCadastro = 'fechado' | 'formulario' | 'confirmacao';

interface EstadoCatalogUi {
  filtros: FiltrosCatalogo;
  produtoEmEdicaoId: string | null;
  produtoParaEsgotarId: string | null;
  produtoAuditoriaId: string | null;
  etapaCadastro: EtapaCadastro;
  rascunhoCadastro: NovoProdutoEntrada | null;
  resultado: ResultadoCatalogo | null;
  definirTermo: (termo: string) => void;
  definirColecao: (colecao: string) => void;
  definirCategoria: (categoria: CategoriaProduto | '') => void;
  definirVisibilidade: (visibilidade: Visibilidade | '') => void;
  irParaPagina: (pagina: number) => void;
  limparFiltros: () => void;
  abrirEdicao: (produtoId: string) => void;
  fecharEdicao: () => void;
  abrirEsgotar: (produtoId: string) => void;
  fecharEsgotar: () => void;
  abrirAuditoria: (produtoId: string) => void;
  fecharAuditoria: () => void;
  abrirCadastro: () => void;
  avancarParaConfirmacao: (rascunho: NovoProdutoEntrada) => void;
  voltarParaFormulario: () => void;
  fecharCadastro: () => void;
  mostrarResultado: (resultado: ResultadoCatalogo) => void;
  limparResultado: () => void;
  resetarEstadoUi: () => void;
}

export const TAMANHO_PAGINA_CATALOGO = 10;

const filtrosIniciais: FiltrosCatalogo = {
  termo: '',
  colecao: '',
  categoria: '',
  visibilidade: '',
  pagina: 0,
  tamanho: TAMANHO_PAGINA_CATALOGO,
};

const estadoInicial = {
  filtros: filtrosIniciais,
  produtoEmEdicaoId: null,
  produtoParaEsgotarId: null,
  produtoAuditoriaId: null,
  etapaCadastro: 'fechado' as EtapaCadastro,
  rascunhoCadastro: null,
  resultado: null,
};

export const useCatalogUiStore = create<EstadoCatalogUi>((set) => ({
  ...estadoInicial,
  // Mudar um filtro sempre volta para a primeira página.
  definirTermo: (termo) => set((s) => ({ filtros: { ...s.filtros, termo, pagina: 0 } })),
  definirColecao: (colecao) => set((s) => ({ filtros: { ...s.filtros, colecao, pagina: 0 } })),
  definirCategoria: (categoria) =>
    set((s) => ({ filtros: { ...s.filtros, categoria, pagina: 0 } })),
  definirVisibilidade: (visibilidade) =>
    set((s) => ({ filtros: { ...s.filtros, visibilidade, pagina: 0 } })),
  irParaPagina: (pagina) => set((s) => ({ filtros: { ...s.filtros, pagina: Math.max(0, pagina) } })),
  limparFiltros: () => set({ filtros: filtrosIniciais }),
  abrirEdicao: (produtoEmEdicaoId) => set({ produtoEmEdicaoId }),
  fecharEdicao: () => set({ produtoEmEdicaoId: null }),
  abrirEsgotar: (produtoParaEsgotarId) => set({ produtoParaEsgotarId }),
  fecharEsgotar: () => set({ produtoParaEsgotarId: null }),
  abrirAuditoria: (produtoAuditoriaId) => set({ produtoAuditoriaId }),
  fecharAuditoria: () => set({ produtoAuditoriaId: null }),
  abrirCadastro: () => set({ etapaCadastro: 'formulario', rascunhoCadastro: null }),
  avancarParaConfirmacao: (rascunhoCadastro) =>
    set({ etapaCadastro: 'confirmacao', rascunhoCadastro }),
  voltarParaFormulario: () => set({ etapaCadastro: 'formulario' }),
  fecharCadastro: () => set({ etapaCadastro: 'fechado', rascunhoCadastro: null }),
  mostrarResultado: (resultado) => set({ resultado }),
  limparResultado: () => set({ resultado: null }),
  resetarEstadoUi: () => set(estadoInicial),
}));
