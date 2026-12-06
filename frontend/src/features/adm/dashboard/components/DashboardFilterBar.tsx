import { Icon } from '../../../../components/ui/Icon';
import { ROTULO_CATEGORIA } from '../../catalog/types/adminCatalog.types';
import { useDashboardUiStore } from '../../../../stores/dashboardUiStore';
import {
  type CategoriaProduto,
  MENSAGEM_PERIODO_INVALIDO,
  type OpcoesDashboardDto,
  periodoInvalido,
  ROTULO_GRANULARIDADE,
  ROTULO_TIPO_EVENTO,
  type Granularidade,
  type TipoEventoNegocio,
} from '../types/adminDashboard.types';

const CLASSE_CAMPO =
  'w-full rounded-xl border border-steel-border bg-pure-white px-3 py-2 font-body-md text-body-sm text-deep-navy focus:border-ocean-blue focus:outline-none';
const GRANULARIDADES: Granularidade[] = ['DIA', 'SEMANA'];

/** Barra única de filtros (T-P16): período, coleção, tipo de evento, categoria e granularidade. */
export function DashboardFilterBar({ opcoes }: { opcoes?: OpcoesDashboardDto }) {
  const filtros = useDashboardUiStore((estado) => estado.filtros);
  const granularidade = useDashboardUiStore((estado) => estado.granularidade);
  const definirFiltro = useDashboardUiStore((estado) => estado.definirFiltro);
  const definirGranularidade = useDashboardUiStore((estado) => estado.definirGranularidade);
  const limparFiltros = useDashboardUiStore((estado) => estado.limparFiltros);
  const invalido = periodoInvalido(filtros);

  return (
    <section aria-label="Filtros do dashboard" className="space-y-2">
      <div className="flex flex-wrap items-end gap-3 rounded-2xl border border-ice-border/60 bg-pure-white p-4 shadow-sm">
        <label className="flex min-w-[140px] flex-1 flex-col gap-1 font-label-sm text-label-sm text-secondary">
          De
          <input
            type="date"
            aria-label="Período de"
            value={filtros.inicio}
            aria-invalid={invalido}
            onChange={(evento) => definirFiltro('inicio', evento.target.value)}
            className={CLASSE_CAMPO}
          />
        </label>
        <label className="flex min-w-[140px] flex-1 flex-col gap-1 font-label-sm text-label-sm text-secondary">
          Até
          <input
            type="date"
            aria-label="Período até"
            value={filtros.fim}
            aria-invalid={invalido}
            onChange={(evento) => definirFiltro('fim', evento.target.value)}
            className={CLASSE_CAMPO}
          />
        </label>
        <label className="flex min-w-[140px] flex-1 flex-col gap-1 font-label-sm text-label-sm text-secondary">
          Coleção
          <select
            value={filtros.colecao}
            onChange={(evento) => definirFiltro('colecao', evento.target.value)}
            className={CLASSE_CAMPO}
          >
            <option value="">Todas</option>
            {opcoes?.colecoes.map((colecao) => (
              <option key={colecao} value={colecao}>
                {colecao}
              </option>
            ))}
          </select>
        </label>
        <label className="flex min-w-[160px] flex-1 flex-col gap-1 font-label-sm text-label-sm text-secondary">
          Tipo de evento
          <select
            value={filtros.tipoEvento}
            onChange={(evento) =>
              definirFiltro('tipoEvento', evento.target.value as TipoEventoNegocio | '')
            }
            className={CLASSE_CAMPO}
          >
            <option value="">Todos</option>
            {opcoes?.tiposEvento.map((tipo) => (
              <option key={tipo} value={tipo}>
                {ROTULO_TIPO_EVENTO[tipo]}
              </option>
            ))}
          </select>
        </label>
        <label className="flex min-w-[140px] flex-1 flex-col gap-1 font-label-sm text-label-sm text-secondary">
          Categoria
          <select
            value={filtros.categoria}
            onChange={(evento) =>
              definirFiltro('categoria', evento.target.value as CategoriaProduto | '')
            }
            className={CLASSE_CAMPO}
          >
            <option value="">Todas</option>
            {opcoes?.categorias.map((categoria) => (
              <option key={categoria} value={categoria}>
                {ROTULO_CATEGORIA[categoria]}
              </option>
            ))}
          </select>
        </label>
        <div
          role="radiogroup"
          aria-label="Granularidade"
          className="flex rounded-xl bg-surface-container p-1"
        >
          {GRANULARIDADES.map((opcao) => {
            const ativa = granularidade === opcao;
            return (
              <button
                key={opcao}
                type="button"
                role="radio"
                aria-checked={ativa}
                onClick={() => definirGranularidade(opcao)}
                className={`rounded-lg px-4 py-1.5 font-label-md text-label-md font-semibold transition-colors ${
                  ativa
                    ? 'bg-pure-white text-ocean-blue shadow-sm'
                    : 'text-secondary hover:text-deep-navy'
                }`}
              >
                {ROTULO_GRANULARIDADE[opcao]}
              </button>
            );
          })}
        </div>
        <button
          type="button"
          onClick={limparFiltros}
          className="inline-flex items-center gap-1 rounded-xl px-3 py-2 font-label-md text-label-md font-semibold text-ocean-blue hover:bg-surface-container-low"
        >
          <Icon nome="filter_alt_off" className="text-[18px]" />
          Limpar filtros
        </button>
      </div>
      {invalido && (
        <p
          role="alert"
          className="flex items-center gap-1.5 font-label-md text-label-md text-error"
        >
          <Icon nome="error" className="text-[18px]" />
          {MENSAGEM_PERIODO_INVALIDO}
        </p>
      )}
    </section>
  );
}
