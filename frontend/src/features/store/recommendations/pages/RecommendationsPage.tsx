import { useQuery } from '@tanstack/react-query';
import { Link } from 'react-router';
import { Icon } from '../../../../components/ui/Icon';
import { mensagemErro } from '../../../../lib/api';
import { clienteConsultas } from '../../../../lib/queryClient';
import { useRecommendationsUiStore } from '../../../../stores/recommendationsUiStore';
import { useAutenticacao } from '../../../auth/api/authApi';
import { useIncluirItemCarrinho } from '../../checkout/api/storeQueries';
import {
  chaveRecomendacoesLoja,
  consultaRecomendacoes,
  consultaRecomendacoesPopulares,
} from '../api/recommendationsQueries';
import { PreferencesModal } from '../components/PreferencesModal';
import { RecommendationCard } from '../components/RecommendationCard';
import {
  filtrarEOrdenarPopulares,
  RecommendationFilterBar,
  validarIntervaloPrecoFiltro,
} from '../components/RecommendationFilterBar';
import { RecommendationInsightsRow } from '../components/RecommendationInsightsRow';
import type { OpcoesFiltroRecurso, RecomendacaoItemRecurso } from '../types/recommendations.types';

const OPCOES_FILTRO_VAZIO: OpcoesFiltroRecurso = {
  colecoes: [],
  cores: [],
  raridades: [],
  tipos: [],
};

function RecommendationsSkeleton() {
  return (
    <div className="space-y-space-lg" aria-busy="true" aria-label="Carregando recomendações">
      <div className="grid grid-cols-1 gap-space-md md:grid-cols-3">
        {Array.from({ length: 3 }).map((_, idx) => (
          <div key={idx} className="h-32 animate-pulse rounded-2xl bg-surface-container-low" />
        ))}
      </div>
      <div className="h-24 animate-pulse rounded-2xl bg-surface-container-low" />
      <div className="grid grid-cols-1 gap-space-md sm:grid-cols-2 lg:grid-cols-4">
        {Array.from({ length: 4 }).map((_, idx) => (
          <div key={idx} className="h-96 animate-pulse rounded-2xl bg-surface-container-low" />
        ))}
      </div>
    </div>
  );
}

export function RecommendationsPage() {
  const { autorizacoesDe } = useAutenticacao();

  const abaAtiva = useRecommendationsUiStore((s) => s.abaAtiva);
  const colecaoFiltro = useRecommendationsUiStore((s) => s.colecaoFiltro);
  const corFiltro = useRecommendationsUiStore((s) => s.corFiltro);
  const tipoFiltro = useRecommendationsUiStore((s) => s.tipoFiltro);
  const raridadeFiltro = useRecommendationsUiStore((s) => s.raridadeFiltro);
  const precoMinFiltro = useRecommendationsUiStore((s) => s.precoMinFiltro);
  const precoMaxFiltro = useRecommendationsUiStore((s) => s.precoMaxFiltro);
  const ordenacao = useRecommendationsUiStore((s) => s.ordenacao);

  const definirAbaAtiva = useRecommendationsUiStore((s) => s.definirAbaAtiva);
  const abrirModalPreferencias = useRecommendationsUiStore((s) => s.abrirModalPreferencias);
  const limparFiltros = useRecommendationsUiStore((s) => s.limparFiltros);

  const podePersonalizar = autorizacoesDe('preferenciasUsuario')?.alterar !== false;
  const podeExcluirPreferencias = autorizacoesDe('preferenciasUsuario')?.excluir !== false;
  const podeIncluirCarrinho = autorizacoesDe('carrinho')?.incluir !== false;

  const validacaoPreco = validarIntervaloPrecoFiltro(precoMinFiltro, precoMaxFiltro);

  const recomendacoesQuery = useQuery({
    ...consultaRecomendacoes({
      colecao: colecaoFiltro,
      cor: corFiltro,
      tipo: tipoFiltro,
      raridade: raridadeFiltro,
      precoMin: validacaoPreco.valido ? validacaoPreco.precoMinParam : '',
      precoMax: validacaoPreco.valido ? validacaoPreco.precoMaxParam : '',
      ordenacao,
    }),
    enabled: validacaoPreco.valido,
    placeholderData: (anterior) => anterior,
  });

  const popularesQuery = useQuery({
    ...consultaRecomendacoesPopulares(),
    enabled: abaAtiva === 'POPULARES',
  });

  const incluirItem = useIncluirItemCarrinho();

  const temFiltroAtivo = Boolean(
    colecaoFiltro ||
    corFiltro ||
    tipoFiltro ||
    raridadeFiltro ||
    precoMinFiltro ||
    precoMaxFiltro ||
    ordenacao !== 'RELEVANCIA',
  );

  async function aoAdicionar(item: RecomendacaoItemRecurso) {
    try {
      await incluirItem.mutateAsync({ produtoId: item.produtoId, quantidade: 1 });
    } catch {
      // Erro publicado pelo hook via #tcg-toast.
    } finally {
      await clienteConsultas.invalidateQueries({ queryKey: chaveRecomendacoesLoja });
    }
  }

  const pagina = recomendacoesQuery.data;
  const itensParaVoce = (pagina?.recomendacoes ?? []).filter((item) => Boolean(item.cartaId));
  const itensPopularesBrutos = (popularesQuery.data ?? []).filter((item) => Boolean(item.cartaId));
  const itensPopulares = filtrarEOrdenarPopulares(itensPopularesBrutos, {
    colecaoFiltro,
    corFiltro,
    tipoFiltro,
    raridadeFiltro,
    precoMinFiltro,
    precoMaxFiltro,
    ordenacao,
  });

  const itensExibidos = abaAtiva === 'PARA_VOCE' ? itensParaVoce : itensPopulares;
  const carregandoAbaAtual =
    abaAtiva === 'PARA_VOCE'
      ? validacaoPreco.valido && recomendacoesQuery.isLoading && !pagina
      : popularesQuery.isLoading && !popularesQuery.data;

  const erroAbaAtual =
    abaAtiva === 'PARA_VOCE'
      ? validacaoPreco.valido && recomendacoesQuery.isError && !pagina
        ? recomendacoesQuery.error
        : null
      : popularesQuery.isError && !popularesQuery.data
        ? popularesQuery.error
        : null;

  return (
    <div className="mx-auto max-w-7xl space-y-space-lg px-margin py-space-lg md:px-margin-lg">
      <nav aria-label="Breadcrumb" className="font-body-sm text-xs text-text-muted">
        <Link to="/" className="text-ocean-blue no-underline hover:underline">
          Início
        </Link>{' '}
        /{' '}
        <Link to="/catalogo" className="text-ocean-blue no-underline hover:underline">
          Catálogo
        </Link>{' '}
        / <span className="font-semibold text-deep-navy">Minhas Recomendações</span>
      </nav>

      <header className="flex flex-col justify-between gap-space-md rounded-2xl border border-ice-border bg-pure-white p-space-lg shadow-level-1 sm:flex-row sm:items-center">
        <div className="space-y-1.5">
          <p className="inline-flex items-center gap-1.5 font-label-sm text-xs font-bold tracking-wider text-ocean-blue uppercase">
            <Icon nome="auto_awesome" className="text-[16px]" />
            <span>ALGORITMO PREDITIVO • HUB COLLECTOR</span>
          </p>
          <h1 className="font-headline-xl text-headline-xl text-deep-navy">Minhas Recomendações</h1>
          <p className="font-body-md text-sm text-text-muted">
            Descubra cartas selecionadas com base no seu histórico de compras e nas suas
            preferências.
          </p>
        </div>

        {podePersonalizar && (
          <button
            type="button"
            onClick={abrirModalPreferencias}
            className="inline-flex flex-shrink-0 items-center justify-center gap-2 rounded-xl bg-deep-navy px-4 py-2.5 font-label-md text-sm font-semibold text-pure-white shadow-sm transition-colors hover:bg-ocean-blue"
          >
            <Icon nome="tune" className="text-[18px]" />
            <span>Personalizar Recomendações</span>
          </button>
        )}
      </header>

      {carregandoAbaAtual ? (
        <RecommendationsSkeleton />
      ) : (
        <>
          {pagina && (
            <RecommendationInsightsRow
              insights={pagina.insights}
              fonte={pagina.fonte}
              preferencias={pagina.preferencias}
            />
          )}

          <div className="flex flex-wrap items-center justify-between gap-3">
            <div role="tablist" aria-label="Abas de recomendações" className="flex flex-wrap gap-2">
              <button
                type="button"
                role="tab"
                aria-selected={abaAtiva === 'PARA_VOCE'}
                onClick={() => definirAbaAtiva('PARA_VOCE')}
                className={`inline-flex items-center gap-2 rounded-xl px-4 py-2 font-label-md text-sm font-semibold transition-colors ${
                  abaAtiva === 'PARA_VOCE'
                    ? 'bg-deep-navy text-pure-white shadow-sm'
                    : 'border border-ice-border bg-pure-white text-text-muted hover:bg-surface-container-low hover:text-deep-navy'
                }`}
              >
                <Icon nome="recommend" className="text-[18px]" />
                <span>Para Você ({itensParaVoce.length})</span>
              </button>

              <button
                type="button"
                role="tab"
                aria-selected={abaAtiva === 'POPULARES'}
                onClick={() => definirAbaAtiva('POPULARES')}
                className={`inline-flex items-center gap-2 rounded-xl px-4 py-2 font-label-md text-sm font-semibold transition-colors ${
                  abaAtiva === 'POPULARES'
                    ? 'bg-deep-navy text-pure-white shadow-sm'
                    : 'border border-ice-border bg-pure-white text-text-muted hover:bg-surface-container-low hover:text-deep-navy'
                }`}
              >
                <Icon nome="trending_up" className="text-[18px]" />
                <span>
                  {popularesQuery.data ? `Populares (${itensPopulares.length})` : 'Populares'}
                </span>
              </button>
            </div>
          </div>

          {abaAtiva === 'PARA_VOCE' && pagina?.fonte === 'POPULARES' && (
            <div
              role="status"
              className="flex flex-col justify-between gap-3 rounded-xl border border-sky-tint bg-status-positive-bg px-4 py-3 text-status-positive-text sm:flex-row sm:items-center"
            >
              <div className="flex items-start gap-2.5">
                <Icon nome="info" className="mt-0.5 flex-shrink-0 text-[20px]" />
                <p className="font-body-sm text-xs leading-relaxed sm:text-sm">
                  Você ainda não possui histórico de compras pagas nem preferências cadastradas.
                  Exibindo cartas populares disponíveis — personalize suas preferências para
                  recomendações sob medida.
                </p>
              </div>
              {podePersonalizar && (
                <button
                  type="button"
                  onClick={abrirModalPreferencias}
                  className="flex-shrink-0 rounded-lg bg-ocean-blue px-3 py-1.5 font-label-sm text-xs font-semibold text-pure-white transition-colors hover:bg-deep-navy"
                >
                  Personalizar Recomendações
                </button>
              )}
            </div>
          )}

          <RecommendationFilterBar opcoesFiltro={pagina?.opcoesFiltro ?? OPCOES_FILTRO_VAZIO} />

          {erroAbaAtual ? (
            <div
              role="alert"
              className="flex flex-col items-start gap-3 rounded-2xl border border-error/25 bg-error-container p-space-lg text-on-error-container shadow-level-1"
            >
              <p className="font-headline-sm text-base font-semibold text-error">
                Não foi possível carregar suas recomendações.
              </p>
              <p className="font-body-sm text-sm text-on-error-container">
                {mensagemErro(erroAbaAtual)}
              </p>
              <div className="flex flex-wrap items-center gap-2">
                <button
                  type="button"
                  onClick={limparFiltros}
                  className="rounded-xl bg-pure-white px-4 py-2 font-label-md text-sm font-semibold text-deep-navy ring-1 ring-error/25 hover:bg-surface-container-low"
                >
                  Limpar filtros
                </button>
                <button
                  type="button"
                  onClick={() =>
                    abaAtiva === 'PARA_VOCE'
                      ? void recomendacoesQuery.refetch()
                      : void popularesQuery.refetch()
                  }
                  className="rounded-xl bg-ocean-blue px-4 py-2 font-label-md text-sm font-semibold text-pure-white hover:bg-deep-navy"
                >
                  Tentar novamente
                </button>
              </div>
            </div>
          ) : (
            validacaoPreco.valido &&
            (abaAtiva === 'POPULARES' || Boolean(pagina)) &&
            (itensExibidos.length === 0 ? (
              temFiltroAtivo ? (
                <div className="flex flex-col items-center justify-center gap-3 rounded-2xl border-2 border-dashed border-steel-border bg-surface-container-low/70 p-space-xxl text-center">
                  <Icon nome="search_off" className="text-[40px] text-secondary" />
                  <p className="font-headline-sm text-base text-deep-navy">
                    Nenhuma recomendação encontrada para os filtros selecionados.
                  </p>
                  <button
                    type="button"
                    onClick={limparFiltros}
                    className="rounded-xl bg-ocean-blue px-4 py-2 font-label-md text-sm font-semibold text-pure-white hover:bg-deep-navy"
                  >
                    Limpar filtros
                  </button>
                </div>
              ) : (
                <div className="flex flex-col items-center justify-center gap-3 rounded-2xl border-2 border-dashed border-steel-border bg-surface-container-low/70 p-space-xxl text-center">
                  <Icon nome="style" className="text-[40px] text-ocean-blue" />
                  <p className="font-headline-sm text-base text-deep-navy">
                    Nenhuma carta recomendada disponível em estoque no momento.
                  </p>
                  <p className="max-w-md font-body-sm text-sm text-text-muted">
                    Ajuste suas preferências de coleção, cor, tipo ou faixa de preço, ou explore o
                    catálogo completo da loja.
                  </p>
                  <div className="flex flex-wrap items-center justify-center gap-2">
                    {podePersonalizar && (
                      <button
                        type="button"
                        onClick={abrirModalPreferencias}
                        className="rounded-xl bg-deep-navy px-4 py-2 font-label-md text-sm font-semibold text-pure-white hover:bg-ocean-blue"
                      >
                        Personalizar Recomendações
                      </button>
                    )}
                    <Link
                      to="/catalogo"
                      className="rounded-xl bg-surface-container px-4 py-2 font-label-md text-sm font-semibold text-deep-navy no-underline hover:bg-sky-tint"
                    >
                      Explorar Catálogo
                    </Link>
                  </div>
                </div>
              )
            ) : (
              <div className="grid grid-cols-1 gap-space-md sm:grid-cols-2 lg:grid-cols-4">
                {itensExibidos.map((item) => (
                  <RecommendationCard
                    key={item.produtoId}
                    item={item}
                    podeIncluirCarrinho={podeIncluirCarrinho}
                    adicionando={
                      incluirItem.isPending && incluirItem.variables?.produtoId === item.produtoId
                    }
                    aoAdicionar={aoAdicionar}
                  />
                ))}
              </div>
            ))
          )}

          {pagina && (
            <PreferencesModal
              preferencias={pagina.preferencias}
              opcoesFiltro={pagina.opcoesFiltro}
              podeExcluir={podeExcluirPreferencias}
            />
          )}
        </>
      )}
    </div>
  );
}
