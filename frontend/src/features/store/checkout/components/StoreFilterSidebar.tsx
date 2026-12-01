import { Icon } from '../../../../components/ui/Icon';
import { type TipoFiltroCatalogo, useStoreUiStore } from '../../../../stores/storeUiStore';
import type { FiltrosDisponiveisCatalogoDto } from '../types/store.types';

const OPCOES_TIPO: { valor: TipoFiltroCatalogo; rotulo: string }[] = [
  { valor: 'TODOS', rotulo: 'Todos' },
  { valor: 'CARTA_AVULSA', rotulo: 'Cartas Avulsas' },
  { valor: 'BOOSTER_BOX', rotulo: 'Booster Box' },
  { valor: 'DECK', rotulo: 'Starter Deck' },
];

export function StoreFilterSidebar({
  filtrosDisponiveis,
  contagemTotal,
}: {
  filtrosDisponiveis: FiltrosDisponiveisCatalogoDto;
  contagemTotal?: number;
}) {
  const termoBuscaCatalogo = useStoreUiStore((s) => s.termoBuscaCatalogo);
  const tipoFiltro = useStoreUiStore((s) => s.tipoFiltro);
  const colecaoFiltro = useStoreUiStore((s) => s.colecaoFiltro);
  const corFiltro = useStoreUiStore((s) => s.corFiltro);
  const raridadeFiltro = useStoreUiStore((s) => s.raridadeFiltro);
  const precoMin = useStoreUiStore((s) => s.precoMin);
  const precoMax = useStoreUiStore((s) => s.precoMax);

  const definirTermoBuscaCatalogo = useStoreUiStore((s) => s.definirTermoBuscaCatalogo);
  const definirTipoFiltro = useStoreUiStore((s) => s.definirTipoFiltro);
  const definirColecaoFiltro = useStoreUiStore((s) => s.definirColecaoFiltro);
  const definirCorFiltro = useStoreUiStore((s) => s.definirCorFiltro);
  const definirRaridadeFiltro = useStoreUiStore((s) => s.definirRaridadeFiltro);
  const definirPrecoMin = useStoreUiStore((s) => s.definirPrecoMin);
  const definirPrecoMax = useStoreUiStore((s) => s.definirPrecoMax);
  const limparFiltrosCatalogo = useStoreUiStore((s) => s.limparFiltrosCatalogo);

  const cores =
    filtrosDisponiveis.cores.length > 0
      ? filtrosDisponiveis.cores
      : ['Vermelho', 'Verde', 'Azul', 'Roxo', 'Preto', 'Amarelo'];

  const raridades =
    filtrosDisponiveis.raridades.length > 0
      ? filtrosDisponiveis.raridades
      : ['L', 'SEC', 'SR', 'R', 'UC', 'C'];

  const colecoes =
    filtrosDisponiveis.colecoes.length > 0
      ? filtrosDisponiveis.colecoes
      : ['OP-01', 'OP-02', 'OP-03', 'OP-05', 'ST-01'];

  return (
    <aside
      aria-label="Filtros do catálogo"
      className="space-y-5 rounded-xl border border-ice-border bg-pure-white p-space-md shadow-level-1"
    >
      <div className="flex items-center justify-between border-b border-ice-border pb-3">
        <div className="flex items-center gap-2">
          <Icon nome="tune" className="text-[20px] text-ocean-blue" />
          <h2 className="font-headline-sm text-headline-sm text-deep-navy">Filtros</h2>
        </div>
        <button
          type="button"
          onClick={limparFiltrosCatalogo}
          className="font-label-sm text-xs font-semibold text-ocean-blue transition-colors hover:text-deep-navy"
        >
          Limpar Filtros
        </button>
      </div>

      <div>
        <label
          htmlFor="busca-catalogo-loja"
          className="block font-label-sm text-xs font-semibold tracking-wider text-secondary uppercase"
        >
          Buscar no Catálogo
        </label>
        <div className="relative mt-1.5">
          <Icon
            nome="search"
            className="pointer-events-none absolute top-1/2 left-3 -translate-y-1/2 text-[18px] text-outline"
          />
          <input
            id="busca-catalogo-loja"
            type="text"
            value={termoBuscaCatalogo}
            onChange={(e) => definirTermoBuscaCatalogo(e.target.value)}
            placeholder="Código (ex: OP01) ou nome..."
            className="w-full rounded-lg bg-surface-container-low py-2 pr-3 pl-9 font-body-sm text-body-sm text-deep-navy ring-1 ring-steel-border transition-all outline-none focus:bg-pure-white focus:ring-2 focus:ring-ocean-blue"
          />
        </div>
      </div>

      <fieldset className="space-y-2">
        <legend className="font-label-sm text-xs font-bold tracking-wider text-secondary uppercase">
          Tipo de Produto
        </legend>
        <div className="space-y-1.5">
          {OPCOES_TIPO.map((opcao) => {
            const ativo = tipoFiltro === opcao.valor;
            return (
              <button
                key={opcao.valor}
                type="button"
                aria-pressed={ativo}
                onClick={() => definirTipoFiltro(opcao.valor)}
                className={`flex w-full items-center justify-between rounded-lg px-3 py-2 text-left font-label-sm text-xs font-semibold transition-colors ${
                  ativo
                    ? 'bg-deep-navy text-pure-white'
                    : 'bg-surface-container-low text-deep-navy hover:bg-sky-tint'
                }`}
              >
                <span>{opcao.rotulo}</span>
                {opcao.valor === 'TODOS' && contagemTotal !== undefined && (
                  <span className="font-tabular-stat text-[11px] opacity-85">{contagemTotal}</span>
                )}
              </button>
            );
          })}
        </div>
      </fieldset>

      <fieldset className="space-y-2">
        <legend className="font-label-sm text-xs font-bold tracking-wider text-secondary uppercase">
          Coleção
        </legend>
        <select
          aria-label="Filtrar por coleção"
          value={colecaoFiltro}
          onChange={(e) => definirColecaoFiltro(e.target.value)}
          className="w-full rounded-lg bg-surface-container-low px-3 py-2 font-body-sm text-body-sm text-deep-navy ring-1 ring-steel-border outline-none focus:bg-pure-white focus:ring-2 focus:ring-ocean-blue"
        >
          <option value="">Todas as coleções</option>
          {colecoes.map((col) => (
            <option key={col} value={col}>
              {col}
            </option>
          ))}
        </select>
      </fieldset>

      <fieldset className="space-y-2">
        <legend className="font-label-sm text-xs font-bold tracking-wider text-secondary uppercase">
          Cor da Carta
        </legend>
        <div className="flex flex-wrap gap-1.5">
          <button
            type="button"
            aria-pressed={corFiltro === ''}
            onClick={() => definirCorFiltro('')}
            className={`rounded-full px-3 py-1 font-label-sm text-xs font-semibold transition-colors ${
              corFiltro === ''
                ? 'bg-deep-navy text-pure-white'
                : 'bg-surface-container-low text-secondary hover:bg-sky-tint hover:text-deep-navy'
            }`}
          >
            Todas
          </button>
          {cores.map((cor) => {
            const ativo = corFiltro.toLowerCase() === cor.toLowerCase();
            return (
              <button
                key={cor}
                type="button"
                aria-pressed={ativo}
                onClick={() => definirCorFiltro(ativo ? '' : cor)}
                className={`rounded-full px-3 py-1 font-label-sm text-xs font-semibold transition-colors ${
                  ativo
                    ? 'bg-deep-navy text-pure-white'
                    : 'bg-surface-container-low text-secondary hover:bg-sky-tint hover:text-deep-navy'
                }`}
              >
                {cor}
              </button>
            );
          })}
        </div>
      </fieldset>

      <fieldset className="space-y-2">
        <legend className="font-label-sm text-xs font-bold tracking-wider text-secondary uppercase">
          Raridade
        </legend>
        <div className="flex flex-wrap gap-1.5">
          {raridades.map((raridade) => {
            const ativo = raridadeFiltro.toUpperCase() === raridade.toUpperCase();
            return (
              <button
                key={raridade}
                type="button"
                aria-pressed={ativo}
                onClick={() => definirRaridadeFiltro(ativo ? '' : raridade)}
                className={`rounded-lg border px-2.5 py-1 font-label-sm text-xs font-bold transition-colors ${
                  ativo
                    ? 'border-deep-navy bg-deep-navy text-pure-white'
                    : 'border-ice-border bg-surface-container-low text-deep-navy hover:border-ocean-blue'
                }`}
              >
                {raridade}
              </button>
            );
          })}
        </div>
      </fieldset>

      <fieldset className="space-y-2">
        <legend className="font-label-sm text-xs font-bold tracking-wider text-secondary uppercase">
          Preço (R$)
        </legend>
        <div className="grid grid-cols-2 gap-2">
          <div>
            <label htmlFor="filtro-preco-min" className="sr-only">
              Preço mínimo
            </label>
            <input
              id="filtro-preco-min"
              type="number"
              min="0"
              step="0.01"
              value={precoMin}
              onChange={(e) => definirPrecoMin(e.target.value)}
              placeholder="Mín"
              aria-label="Preço mínimo"
              className="w-full rounded-lg bg-surface-container-low px-2.5 py-1.5 font-tabular-stat text-xs text-deep-navy ring-1 ring-steel-border outline-none focus:bg-pure-white focus:ring-2 focus:ring-ocean-blue"
            />
          </div>
          <div>
            <label htmlFor="filtro-preco-max" className="sr-only">
              Preço máximo
            </label>
            <input
              id="filtro-preco-max"
              type="number"
              min="0"
              step="0.01"
              value={precoMax}
              onChange={(e) => definirPrecoMax(e.target.value)}
              placeholder="Máx"
              aria-label="Preço máximo"
              className="w-full rounded-lg bg-surface-container-low px-2.5 py-1.5 font-tabular-stat text-xs text-deep-navy ring-1 ring-steel-border outline-none focus:bg-pure-white focus:ring-2 focus:ring-ocean-blue"
            />
          </div>
        </div>
      </fieldset>
    </aside>
  );
}
