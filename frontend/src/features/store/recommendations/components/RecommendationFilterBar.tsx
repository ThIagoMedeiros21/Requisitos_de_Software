import { Icon } from '../../../../components/ui/Icon';
import { useRecommendationsUiStore } from '../../../../stores/recommendationsUiStore';
import type {
  FaixaPrecoPreset,
  OpcoesFiltroRecurso,
  OrdenacaoRecomendacao,
  RecomendacaoItemRecurso,
} from '../types/recommendations.types';

const CORES_PADRAO = ['Vermelho', 'Verde', 'Azul', 'Roxo', 'Preto', 'Amarelo'];
const TIPOS_PADRAO = ['Leader', 'Character', 'Event', 'Stage'];
const RARIDADES_PADRAO = ['L', 'SEC', 'SR', 'R', 'UC', 'C'];
const COLECOES_PADRAO = ['OP-01', 'OP-02', 'OP-03', 'OP-05', 'OP-07'];

const ALIAS_CORES: Record<string, string> = {
  red: 'vermelho',
  vermelho: 'vermelho',
  vermelha: 'vermelho',
  green: 'verde',
  verde: 'verde',
  blue: 'azul',
  azul: 'azul',
  purple: 'roxo',
  roxo: 'roxo',
  roxa: 'roxo',
  black: 'preto',
  preto: 'preto',
  preta: 'preto',
  yellow: 'amarelo',
  amarelo: 'amarelo',
  amarela: 'amarelo',
};

function normalizarCorToken(cor: string): string {
  const limpo = cor.trim().toLowerCase();
  return ALIAS_CORES[limpo] ?? limpo;
}

function extrairTokensCor(valor: string | null | undefined): string[] {
  if (!valor) {
    return [];
  }
  return valor
    .split(/[/,;]+/)
    .map(normalizarCorToken)
    .filter(Boolean);
}

export interface ResultadoValidacaoFaixaFiltro {
  valido: boolean;
  erro: string | null;
  precoMin: number | null;
  precoMax: number | null;
  precoMinParam: string;
  precoMaxParam: string;
}

export function validarIntervaloPrecoFiltro(
  precoMinTexto: string,
  precoMaxTexto: string,
): ResultadoValidacaoFaixaFiltro {
  const minLimpo = precoMinTexto.trim().replace(',', '.');
  const maxLimpo = precoMaxTexto.trim().replace(',', '.');

  const minInformado = minLimpo !== '';
  const maxInformado = maxLimpo !== '';

  const minNum = minInformado ? Number(minLimpo) : null;
  const maxNum = maxInformado ? Number(maxLimpo) : null;

  if ((minInformado && !Number.isFinite(minNum)) || (maxInformado && !Number.isFinite(maxNum))) {
    return {
      valido: false,
      erro: 'Informe valores numéricos válidos para o filtro de preço.',
      precoMin: null,
      precoMax: null,
      precoMinParam: '',
      precoMaxParam: '',
    };
  }

  if (minNum !== null && minNum < 0) {
    return {
      valido: false,
      erro: 'O preço mínimo do filtro não pode ser negativo.',
      precoMin: null,
      precoMax: null,
      precoMinParam: '',
      precoMaxParam: '',
    };
  }

  if (maxNum !== null && maxNum < 0) {
    return {
      valido: false,
      erro: 'O preço máximo do filtro não pode ser negativo.',
      precoMin: null,
      precoMax: null,
      precoMinParam: '',
      precoMaxParam: '',
    };
  }

  if (minNum !== null && maxNum !== null && minNum > maxNum) {
    return {
      valido: false,
      erro: 'O preço mínimo não pode ser maior que o preço máximo.',
      precoMin: null,
      precoMax: null,
      precoMinParam: '',
      precoMaxParam: '',
    };
  }

  return {
    valido: true,
    erro: null,
    precoMin: minNum,
    precoMax: maxNum,
    precoMinParam: minNum !== null ? (minNum === 0 ? '0' : String(minNum)) : '',
    precoMaxParam: maxNum !== null ? (maxNum === 0 ? '0' : String(maxNum)) : '',
  };
}

export function filtrarEOrdenarPopulares(
  itens: RecomendacaoItemRecurso[],
  filtros: {
    colecaoFiltro: string;
    corFiltro: string;
    tipoFiltro: string;
    raridadeFiltro: string;
    precoMinFiltro: string;
    precoMaxFiltro: string;
    ordenacao: OrdenacaoRecomendacao;
  },
): RecomendacaoItemRecurso[] {
  const colecao = filtros.colecaoFiltro.trim().toUpperCase();
  const cor = filtros.corFiltro.trim() ? normalizarCorToken(filtros.corFiltro) : '';
  const tipo = filtros.tipoFiltro.trim().toUpperCase();
  const raridade = filtros.raridadeFiltro.trim().toUpperCase();
  const minTexto = filtros.precoMinFiltro.trim().replace(',', '.');
  const maxTexto = filtros.precoMaxFiltro.trim().replace(',', '.');
  const min = minTexto !== '' ? Number(minTexto) : null;
  const max = maxTexto !== '' ? Number(maxTexto) : null;

  const filtrados = itens.filter((item) => {
    const colItem = (item.colecaoId ?? item.set_id ?? '').trim().toUpperCase();
    if (colecao && colItem !== colecao) {
      return false;
    }
    if (cor) {
      const tokens = [...extrairTokensCor(item.cor), ...extrairTokensCor(item.card_color)];
      if (!tokens.includes(cor)) {
        return false;
      }
    }
    const tipoItem = (item.tipoCarta ?? item.card_type ?? '').trim().toUpperCase();
    if (tipo && tipoItem !== tipo) {
      return false;
    }
    const raridadeItem = (item.raridade ?? item.rarity ?? '').trim().toUpperCase();
    if (raridade && raridadeItem !== raridade) {
      return false;
    }
    if (min !== null && Number.isFinite(min) && item.precoAtual < min) {
      return false;
    }
    if (max !== null && Number.isFinite(max) && item.precoAtual > max) {
      return false;
    }
    return true;
  });

  const copia = [...filtrados];
  switch (filtros.ordenacao) {
    case 'MENOR_PRECO':
      copia.sort((a, b) => a.precoAtual - b.precoAtual);
      break;
    case 'MAIOR_PRECO':
      copia.sort((a, b) => b.precoAtual - a.precoAtual);
      break;
    case 'NOME_AZ':
      copia.sort((a, b) => (a.card_name || a.nome).localeCompare(b.card_name || b.nome, 'pt-BR'));
      break;
    case 'RELEVANCIA':
    default:
      copia.sort(
        (a, b) =>
          (a.posicaoPopular ?? Number.MAX_SAFE_INTEGER) -
          (b.posicaoPopular ?? Number.MAX_SAFE_INTEGER),
      );
      break;
  }

  return copia;
}

export function RecommendationFilterBar({ opcoesFiltro }: { opcoesFiltro: OpcoesFiltroRecurso }) {
  const colecaoFiltro = useRecommendationsUiStore((s) => s.colecaoFiltro);
  const corFiltro = useRecommendationsUiStore((s) => s.corFiltro);
  const tipoFiltro = useRecommendationsUiStore((s) => s.tipoFiltro);
  const raridadeFiltro = useRecommendationsUiStore((s) => s.raridadeFiltro);
  const faixaPrecoFiltro = useRecommendationsUiStore((s) => s.faixaPrecoFiltro);
  const precoMinFiltro = useRecommendationsUiStore((s) => s.precoMinFiltro);
  const precoMaxFiltro = useRecommendationsUiStore((s) => s.precoMaxFiltro);
  const ordenacao = useRecommendationsUiStore((s) => s.ordenacao);

  const definirColecaoFiltro = useRecommendationsUiStore((s) => s.definirColecaoFiltro);
  const definirCorFiltro = useRecommendationsUiStore((s) => s.definirCorFiltro);
  const definirTipoFiltro = useRecommendationsUiStore((s) => s.definirTipoFiltro);
  const definirRaridadeFiltro = useRecommendationsUiStore((s) => s.definirRaridadeFiltro);
  const definirFaixaPrecoFiltro = useRecommendationsUiStore((s) => s.definirFaixaPrecoFiltro);
  const definirPrecoMinFiltro = useRecommendationsUiStore((s) => s.definirPrecoMinFiltro);
  const definirPrecoMaxFiltro = useRecommendationsUiStore((s) => s.definirPrecoMaxFiltro);
  const definirOrdenacao = useRecommendationsUiStore((s) => s.definirOrdenacao);
  const limparFiltros = useRecommendationsUiStore((s) => s.limparFiltros);

  const colecoes = opcoesFiltro.colecoes.length > 0 ? opcoesFiltro.colecoes : COLECOES_PADRAO;
  const cores = opcoesFiltro.cores.length > 0 ? opcoesFiltro.cores : CORES_PADRAO;
  const tipos = opcoesFiltro.tipos.length > 0 ? opcoesFiltro.tipos : TIPOS_PADRAO;
  const raridades = opcoesFiltro.raridades.length > 0 ? opcoesFiltro.raridades : RARIDADES_PADRAO;

  const validacaoPreco = validarIntervaloPrecoFiltro(precoMinFiltro, precoMaxFiltro);

  const temFiltroAtivo = Boolean(
    colecaoFiltro ||
    corFiltro ||
    tipoFiltro ||
    raridadeFiltro ||
    faixaPrecoFiltro ||
    precoMinFiltro ||
    precoMaxFiltro ||
    ordenacao !== 'RELEVANCIA',
  );

  return (
    <section
      aria-label="Filtros e ordenação de recomendações"
      className="space-y-3 rounded-2xl border border-ice-border bg-pure-white p-space-md shadow-level-1"
    >
      <div className="grid grid-cols-1 gap-3 sm:grid-cols-2 lg:grid-cols-6">
        <div>
          <label
            htmlFor="rec-filtro-colecao"
            className="block font-label-sm text-[11px] font-bold tracking-wider text-secondary uppercase"
          >
            COLEÇÃO
          </label>
          <select
            id="rec-filtro-colecao"
            aria-label="Filtrar por coleção"
            value={colecaoFiltro}
            onChange={(e) => definirColecaoFiltro(e.target.value)}
            className="mt-1 w-full rounded-lg bg-surface-container-low px-3 py-2 font-body-sm text-xs font-semibold text-deep-navy ring-1 ring-steel-border outline-none focus:bg-pure-white focus:ring-2 focus:ring-ocean-blue"
          >
            <option value="">Todas</option>
            {colecoes.map((col) => (
              <option key={col} value={col}>
                {col}
              </option>
            ))}
          </select>
        </div>

        <div>
          <label
            htmlFor="rec-filtro-cor"
            className="block font-label-sm text-[11px] font-bold tracking-wider text-secondary uppercase"
          >
            COR
          </label>
          <select
            id="rec-filtro-cor"
            aria-label="Filtrar por cor"
            value={corFiltro}
            onChange={(e) => definirCorFiltro(e.target.value)}
            className="mt-1 w-full rounded-lg bg-surface-container-low px-3 py-2 font-body-sm text-xs font-semibold text-deep-navy ring-1 ring-steel-border outline-none focus:bg-pure-white focus:ring-2 focus:ring-ocean-blue"
          >
            <option value="">Todas</option>
            {cores.map((cor) => (
              <option key={cor} value={cor}>
                {cor}
              </option>
            ))}
          </select>
        </div>

        <div>
          <label
            htmlFor="rec-filtro-tipo"
            className="block font-label-sm text-[11px] font-bold tracking-wider text-secondary uppercase"
          >
            TIPO
          </label>
          <select
            id="rec-filtro-tipo"
            aria-label="Filtrar por tipo"
            value={tipoFiltro}
            onChange={(e) => definirTipoFiltro(e.target.value)}
            className="mt-1 w-full rounded-lg bg-surface-container-low px-3 py-2 font-body-sm text-xs font-semibold text-deep-navy ring-1 ring-steel-border outline-none focus:bg-pure-white focus:ring-2 focus:ring-ocean-blue"
          >
            <option value="">Todos</option>
            {tipos.map((tipo) => (
              <option key={tipo} value={tipo}>
                {tipo}
              </option>
            ))}
          </select>
        </div>

        <div>
          <label
            htmlFor="rec-filtro-raridade"
            className="block font-label-sm text-[11px] font-bold tracking-wider text-secondary uppercase"
          >
            RARIDADE
          </label>
          <select
            id="rec-filtro-raridade"
            aria-label="Filtrar por raridade"
            value={raridadeFiltro}
            onChange={(e) => definirRaridadeFiltro(e.target.value)}
            className="mt-1 w-full rounded-lg bg-surface-container-low px-3 py-2 font-body-sm text-xs font-semibold text-deep-navy ring-1 ring-steel-border outline-none focus:bg-pure-white focus:ring-2 focus:ring-ocean-blue"
          >
            <option value="">Todas</option>
            {raridades.map((raridade) => (
              <option key={raridade} value={raridade}>
                {raridade}
              </option>
            ))}
          </select>
        </div>

        <div>
          <label
            htmlFor="rec-filtro-faixa-preco"
            className="block font-label-sm text-[11px] font-bold tracking-wider text-secondary uppercase"
          >
            FAIXA DE PREÇO
          </label>
          <select
            id="rec-filtro-faixa-preco"
            aria-label="Faixa de preço"
            value={faixaPrecoFiltro}
            onChange={(e) => definirFaixaPrecoFiltro(e.target.value as FaixaPrecoPreset)}
            className="mt-1 w-full rounded-lg bg-surface-container-low px-3 py-2 font-body-sm text-xs font-semibold text-deep-navy ring-1 ring-steel-border outline-none focus:bg-pure-white focus:ring-2 focus:ring-ocean-blue"
          >
            <option value="">Qualquer valor</option>
            <option value="ATE_50">Até R$ 50,00</option>
            <option value="50_150">R$ 50,00 – R$ 150,00</option>
            <option value="150_MAIS">Acima de R$ 150,00</option>
            <option value="PERSONALIZADA">Personalizada</option>
          </select>
        </div>

        <div>
          <label
            htmlFor="rec-ordenacao"
            className="block font-label-sm text-[11px] font-bold tracking-wider text-secondary uppercase"
          >
            ORDENAR POR
          </label>
          <select
            id="rec-ordenacao"
            aria-label="Ordenar recomendações por"
            value={ordenacao}
            onChange={(e) => definirOrdenacao(e.target.value as OrdenacaoRecomendacao)}
            className="mt-1 w-full rounded-lg bg-surface-container-low px-3 py-2 font-body-sm text-xs font-semibold text-deep-navy ring-1 ring-steel-border outline-none focus:bg-pure-white focus:ring-2 focus:ring-ocean-blue"
          >
            <option value="RELEVANCIA">Maior Afinidade</option>
            <option value="MENOR_PRECO">Menor Preço</option>
            <option value="MAIOR_PRECO">Maior Preço</option>
            <option value="NOME_AZ">Nome A-Z</option>
          </select>
        </div>
      </div>

      <div className="flex flex-wrap items-center justify-between gap-3 border-t border-ice-border pt-2.5">
        <div className="flex flex-wrap items-center gap-2">
          <span className="font-label-sm text-[11px] font-semibold text-secondary uppercase">
            Intervalo (R$):
          </span>
          <input
            type="number"
            min="0"
            step="0.01"
            aria-label="Preço mínimo do filtro"
            aria-invalid={!validacaoPreco.valido}
            placeholder="Mín (R$)"
            value={precoMinFiltro}
            onChange={(e) => definirPrecoMinFiltro(e.target.value)}
            className="w-28 rounded-lg bg-surface-container-low px-2.5 py-1.5 font-tabular-stat text-xs text-deep-navy ring-1 ring-steel-border outline-none focus:bg-pure-white focus:ring-2 focus:ring-ocean-blue"
          />
          <span className="text-xs text-text-muted">até</span>
          <input
            type="number"
            min="0"
            step="0.01"
            aria-label="Preço máximo do filtro"
            aria-invalid={!validacaoPreco.valido}
            placeholder="Máx (R$)"
            value={precoMaxFiltro}
            onChange={(e) => definirPrecoMaxFiltro(e.target.value)}
            className="w-28 rounded-lg bg-surface-container-low px-2.5 py-1.5 font-tabular-stat text-xs text-deep-navy ring-1 ring-steel-border outline-none focus:bg-pure-white focus:ring-2 focus:ring-ocean-blue"
          />
        </div>

        <button
          type="button"
          onClick={limparFiltros}
          disabled={!temFiltroAtivo}
          className="inline-flex items-center gap-1 rounded-lg px-3 py-1.5 font-label-sm text-xs font-semibold text-ocean-blue transition-colors hover:bg-sky-tint hover:text-deep-navy disabled:cursor-not-allowed disabled:opacity-40"
        >
          <Icon nome="filter_alt_off" className="text-[16px]" />
          <span>Limpar filtros</span>
        </button>
      </div>

      {!validacaoPreco.valido && validacaoPreco.erro && (
        <div
          role="alert"
          className="flex flex-wrap items-center justify-between gap-2 rounded-xl bg-error-container px-3.5 py-2.5 font-body-sm text-xs font-semibold text-on-error-container"
        >
          <div className="flex items-center gap-2">
            <Icon nome="error" className="text-[18px] text-error" />
            <span>{validacaoPreco.erro}</span>
          </div>
          <button
            type="button"
            onClick={limparFiltros}
            className="rounded-lg bg-pure-white/90 px-3 py-1 font-label-sm text-xs font-semibold text-on-error-container ring-1 ring-error/25 transition-colors hover:bg-pure-white"
          >
            Limpar filtros
          </button>
        </div>
      )}
    </section>
  );
}
