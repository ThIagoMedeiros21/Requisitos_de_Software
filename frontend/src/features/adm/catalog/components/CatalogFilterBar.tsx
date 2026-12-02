import { useQuery } from '@tanstack/react-query';
import { Icon } from '../../../../components/ui/Icon';
import { useCatalogUiStore } from '../../../../stores/catalogUiStore';
import { consultaColecoes } from '../api/adminCatalogQueries';
import {
  type CategoriaProduto,
  ROTULO_CATEGORIA,
  ROTULO_VISIBILIDADE,
  type Visibilidade,
} from '../types/adminCatalog.types';

const CLASSE_SELECT =
  'rounded-lg bg-surface-container-low px-3 py-2 font-body-sm text-body-sm text-deep-navy ring-1 ring-steel-border outline-none focus:bg-pure-white focus:ring-2 focus:ring-ocean-blue';

export function CatalogFilterBar() {
  const filtros = useCatalogUiStore((estado) => estado.filtros);
  const definirTermo = useCatalogUiStore((estado) => estado.definirTermo);
  const definirColecao = useCatalogUiStore((estado) => estado.definirColecao);
  const definirCategoria = useCatalogUiStore((estado) => estado.definirCategoria);
  const definirVisibilidade = useCatalogUiStore((estado) => estado.definirVisibilidade);
  const limparFiltros = useCatalogUiStore((estado) => estado.limparFiltros);
  const colecoes = useQuery(consultaColecoes());

  const temFiltro = Boolean(
    filtros.termo || filtros.colecao || filtros.categoria || filtros.visibilidade,
  );

  return (
    <section
      aria-label="Filtros do catálogo"
      className="flex flex-col gap-3 rounded-xl border border-ice-border/60 bg-pure-white p-4 shadow-sm lg:flex-row lg:items-center"
    >
      <div className="relative flex-1">
        <Icon
          nome="search"
          className="pointer-events-none absolute top-2.5 left-3 text-[18px] text-secondary"
        />
        <label htmlFor="busca-catalogo-admin" className="sr-only">
          Buscar no catálogo
        </label>
        <input
          id="busca-catalogo-admin"
          type="search"
          value={filtros.termo}
          onChange={(evento) => definirTermo(evento.target.value)}
          placeholder="Buscar por nome, SKU ou código da carta (ex: OP01-001)..."
          className="w-full rounded-lg bg-surface-container-low py-2 pr-3 pl-9 font-body-sm text-body-sm text-deep-navy ring-1 ring-steel-border outline-none focus:bg-pure-white focus:ring-2 focus:ring-ocean-blue"
        />
      </div>

      <label className="sr-only" htmlFor="filtro-colecao">
        Coleção
      </label>
      <select
        id="filtro-colecao"
        value={filtros.colecao}
        onChange={(evento) => definirColecao(evento.target.value)}
        className={CLASSE_SELECT}
      >
        <option value="">Todas as coleções</option>
        {(colecoes.data ?? []).map((colecao) => (
          <option key={colecao.codigo} value={colecao.codigo}>
            {colecao.codigo} · {colecao.nome}
          </option>
        ))}
      </select>

      <label className="sr-only" htmlFor="filtro-categoria">
        Categoria
      </label>
      <select
        id="filtro-categoria"
        value={filtros.categoria}
        onChange={(evento) => definirCategoria(evento.target.value as CategoriaProduto | '')}
        className={CLASSE_SELECT}
      >
        <option value="">Todas as categorias</option>
        {Object.entries(ROTULO_CATEGORIA).map(([valor, rotulo]) => (
          <option key={valor} value={valor}>
            {rotulo}
          </option>
        ))}
      </select>

      <label className="sr-only" htmlFor="filtro-visibilidade">
        Visibilidade
      </label>
      <select
        id="filtro-visibilidade"
        value={filtros.visibilidade}
        onChange={(evento) => definirVisibilidade(evento.target.value as Visibilidade | '')}
        className={CLASSE_SELECT}
      >
        <option value="">Toda visibilidade</option>
        {Object.entries(ROTULO_VISIBILIDADE).map(([valor, rotulo]) => (
          <option key={valor} value={valor}>
            {rotulo}
          </option>
        ))}
      </select>

      {temFiltro && (
        <button
          type="button"
          onClick={limparFiltros}
          className="inline-flex items-center gap-1 rounded-lg px-3 py-2 font-label-sm text-label-sm font-semibold text-ocean-blue hover:bg-sky-tint/50"
        >
          <Icon nome="filter_alt_off" className="text-[16px]" />
          <span>Limpar filtros</span>
        </button>
      )}
    </section>
  );
}
