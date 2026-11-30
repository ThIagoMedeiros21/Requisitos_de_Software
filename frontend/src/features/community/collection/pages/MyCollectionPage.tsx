import { useQuery, useSuspenseQuery } from '@tanstack/react-query';
import { useEffect } from 'react';
import { CommunitySubNav } from '../../../../components/layout/CommunitySubNav';
import { Icon } from '../../../../components/ui/Icon';
import { useCollectionUiStore } from '../../../../stores/collectionUiStore';
import { type ColecaoPessoalAutorizacoes, useAutenticacao } from '../../../auth/api/authApi';
import { useProfileUiStore } from '../../profile/stores/useProfileUiStore';
import {
  consultaCatalogoColecao,
  consultaMinhaColecao,
  useAlterarVisibilidadeColecao,
} from '../api/collectionQueries';
import { AddCollectionCardModal } from '../components/AddCollectionCardModal';
import { CollectionBinderGrid } from '../components/CollectionBinderGrid';
import { CollectionProgressCards } from '../components/CollectionProgressCards';

export function MyCollectionPage() {
  const definirAbaAtiva = useProfileUiStore((estado) => estado.definirAbaAtiva);
  const { autorizacoesDe } = useAutenticacao();

  const termoBuscaBinder = useCollectionUiStore((estado) => estado.termoBuscaBinder);
  const colecaoFiltro = useCollectionUiStore((estado) => estado.colecaoFiltro);
  const idiomaFiltro = useCollectionUiStore((estado) => estado.idiomaFiltro);
  const condicaoFiltro = useCollectionUiStore((estado) => estado.condicaoFiltro);
  const feedbackRecente = useCollectionUiStore((estado) => estado.feedbackRecente);

  const abrirModalAdicionar = useCollectionUiStore((estado) => estado.abrirModalAdicionar);
  const limparFeedbackRecente = useCollectionUiStore((estado) => estado.limparFeedbackRecente);

  useEffect(() => {
    definirAbaAtiva('minha-colecao');
  }, [definirAbaAtiva]);

  const { data: visaoBase } = useSuspenseQuery(consultaMinhaColecao());

  const possuiFiltroAtivo = Boolean(
    termoBuscaBinder.trim() || colecaoFiltro || idiomaFiltro || condicaoFiltro,
  );

  const consultaFiltrada = useQuery({
    ...consultaMinhaColecao({
      colecao: colecaoFiltro,
      termo: termoBuscaBinder,
      idioma: idiomaFiltro,
      condicao: condicaoFiltro,
    }),
    enabled: possuiFiltroAtivo,
    placeholderData: (anterior) => anterior ?? visaoBase,
  });

  const visao = possuiFiltroAtivo ? (consultaFiltrada.data ?? visaoBase) : visaoBase;

  const catalogoQuery = useQuery(consultaCatalogoColecao());
  const alternarVisibilidade = useAlterarVisibilidadeColecao();

  const colecoesFiltro =
    catalogoQuery.data?.colecoes ??
    visaoBase.progressos.map((p) => ({
      colecao: p.colecao,
      nomeColecao: p.nomeColecao,
      totalCatalogado: p.totalCatalogado,
    }));
  const idiomasFiltro = catalogoQuery.data?.idiomas ?? [
    { codigo: 'PORTUGUES', rotulo: 'Português', sigla: 'PT-BR' },
    { codigo: 'INGLES', rotulo: 'Inglês', sigla: 'EN' },
    { codigo: 'JAPONES', rotulo: 'Japonês', sigla: 'JP' },
  ];
  const condicoesFiltro = catalogoQuery.data?.condicoes ?? [
    { codigo: 'MINT', rotulo: 'Mint', sigla: 'MT' },
    { codigo: 'NEAR_MINT', rotulo: 'Near Mint', sigla: 'NM' },
    { codigo: 'SLIGHTLY_PLAYED', rotulo: 'Slightly Played', sigla: 'SP' },
    { codigo: 'MODERATELY_PLAYED', rotulo: 'Moderately Played', sigla: 'MP' },
    { codigo: 'PLAYED', rotulo: 'Played', sigla: 'PL' },
  ];

  const autorizacoes = autorizacoesDe<ColecaoPessoalAutorizacoes>('colecaoPessoal');
  const podeIncluir = Boolean(autorizacoes?.incluir);
  const podeAlterar = Boolean(autorizacoes?.alterar);
  const podeExcluir = Boolean(autorizacoes?.excluir);
  const podeAlterarVisibilidade = Boolean(autorizacoes?.alterarVisibilidade);
  const modoSomenteLeitura =
    autorizacoes !== undefined &&
    !podeIncluir &&
    !podeAlterar &&
    !podeExcluir &&
    !podeAlterarVisibilidade;

  const colecaoVazia = visao.itens.length === 0 && !possuiFiltroAtivo;

  return (
    <div className="mx-auto max-w-7xl space-y-space-xl px-margin py-space-lg md:px-margin-lg">
      <div className="flex flex-col justify-between gap-space-sm lg:flex-row lg:items-center">
        <div className="flex-1">
          <CommunitySubNav abaAtiva="minha-colecao" />
        </div>
        <div className="inline-flex items-center gap-2 self-end rounded-full border border-ice-border bg-pure-white px-3.5 py-1.5 font-label-sm text-xs font-semibold text-secondary shadow-xs lg:self-auto">
          <span className="h-2 w-2 rounded-full bg-cobalt-accent" />
          <span>Sincronizado via TCGHub Ledger</span>
        </div>
      </div>

      {feedbackRecente && (
        <div
          role="status"
          className="flex items-start justify-between gap-space-md rounded-xl border border-sky-tint bg-status-positive-bg p-space-md text-status-positive-text shadow-xs"
        >
          <div className="flex items-start gap-3">
            <Icon
              nome={feedbackRecente.tipo === 'sucesso' ? 'check_circle' : 'info'}
              className="mt-0.5 flex-shrink-0 text-[22px] text-ocean-blue"
            />
            <div className="space-y-0.5">
              <p className="font-headline-sm text-sm font-bold text-deep-navy">
                {feedbackRecente.titulo}
              </p>
              <p className="font-body-sm text-xs text-status-positive-text">
                {feedbackRecente.detalhe}
              </p>
            </div>
          </div>
          <button
            type="button"
            aria-label="Dispensar aviso da coleção"
            onClick={limparFeedbackRecente}
            className="rounded-lg p-1 text-ocean-blue transition-colors hover:bg-pure-white/70"
          >
            <Icon nome="close" className="text-[18px]" />
          </button>
        </div>
      )}

      {modoSomenteLeitura && (
        <div
          role="alert"
          className="flex items-center gap-3 rounded-xl border border-steel-border bg-status-warning-bg p-space-md font-body-sm text-body-sm text-status-warning-text"
        >
          <Icon nome="visibility" className="flex-shrink-0 text-[20px]" />
          <span>
            <strong>Modo somente leitura (Administrador):</strong> você pode consultar o acervo, o
            progresso e o valuation, mas alterações, exclusões e troca de visibilidade estão
            desabilitadas para este perfil.
          </span>
        </div>
      )}

      <section className="flex flex-col justify-between gap-space-md rounded-2xl border border-ice-border/60 bg-pure-white p-space-lg shadow-sm lg:flex-row lg:items-center">
        <div className="space-y-1">
          <span className="inline-flex items-center gap-1.5 font-label-sm text-xs font-bold tracking-wider text-ocean-blue uppercase">
            <Icon nome="auto_stories" className="text-[16px]" />
            <span>COLEÇÃO ATIVA • One Piece Card Game</span>
          </span>
          <h1 className="font-headline-xl text-headline-xl text-deep-navy">Minha Coleção</h1>
          <p className="font-body-sm text-body-sm text-text-muted">
            Monitore a evolução dos seus conjuntos selados, singles catalogados e valuation de
            mercado em tempo real.
          </p>
        </div>

        <div className="flex flex-wrap items-center gap-space-md">
          <div className="flex items-center gap-3 rounded-xl border border-ice-border bg-surface-container-low/60 px-3.5 py-2">
            <div>
              <span className="block font-label-sm text-label-sm font-semibold text-deep-navy">
                Resumo no Perfil Público
              </span>
              <span className="block font-body-sm text-[11px] text-text-muted">
                {visao.resumoPublico
                  ? 'Público para a comunidade'
                  : 'Privado — oculto no perfil público'}
              </span>
            </div>
            <button
              type="button"
              role="switch"
              aria-checked={visao.resumoPublico}
              aria-label="Resumo no Perfil Público"
              disabled={!podeAlterarVisibilidade || alternarVisibilidade.isPending}
              onClick={() => alternarVisibilidade.mutate(!visao.resumoPublico)}
              className={`relative inline-flex h-6 w-11 flex-shrink-0 items-center rounded-full transition-colors ${
                visao.resumoPublico ? 'bg-ocean-blue' : 'bg-steel-border'
              } disabled:cursor-not-allowed disabled:opacity-50`}
            >
              <span
                className={`inline-block h-4 w-4 transform rounded-full bg-pure-white shadow-sm transition-transform ${
                  visao.resumoPublico ? 'translate-x-6' : 'translate-x-1'
                }`}
              />
            </button>
          </div>

          {podeIncluir && (
            <button
              type="button"
              onClick={abrirModalAdicionar}
              className="inline-flex items-center gap-1.5 rounded-lg bg-ocean-blue px-4 py-2.5 font-label-md text-label-md font-semibold text-pure-white shadow-sm transition-colors hover:bg-deep-navy"
            >
              <Icon nome="add" className="text-[18px]" />
              <span>+ Adicionar Carta</span>
            </button>
          )}
        </div>
      </section>

      <CollectionProgressCards
        progressos={visao.progressos}
        valuation={visao.valuation}
        totalCartasDistintas={visao.totalCartasDistintas}
        totalExemplares={visao.totalExemplares}
      />

      {colecaoVazia ? (
        <section className="flex flex-col items-center space-y-4 rounded-2xl border-2 border-dashed border-steel-border bg-pure-white/80 p-space-xxl text-center">
          <span className="flex h-14 w-14 items-center justify-center rounded-2xl bg-sky-tint text-ocean-blue">
            <Icon nome="auto_stories" className="text-[30px]" />
          </span>
          <div className="max-w-md space-y-1">
            <h2 className="font-headline-md text-headline-md text-deep-navy">
              Seu binder digital ainda está vazio
            </h2>
            <p className="font-body-md text-body-md text-text-muted">
              Registre sua primeira carta com idioma, condição e observações para acompanhar o
              progresso das coleções e o valuation estimado.
            </p>
          </div>
          {podeIncluir && (
            <button
              type="button"
              onClick={abrirModalAdicionar}
              className="inline-flex items-center gap-1.5 rounded-lg bg-ocean-blue px-5 py-2.5 font-label-md text-label-md font-semibold text-pure-white shadow-sm transition-colors hover:bg-deep-navy"
            >
              <Icon nome="add" className="text-[18px]" />
              <span>+ Adicionar Primeira Carta</span>
            </button>
          )}
        </section>
      ) : (
        <CollectionBinderGrid
          itens={visao.itens}
          colecoes={colecoesFiltro}
          idiomas={idiomasFiltro}
          condicoes={condicoesFiltro}
          podeAlterar={podeAlterar}
          podeExcluir={podeExcluir}
        />
      )}

      {(podeIncluir || podeAlterar) && <AddCollectionCardModal itensAtuais={visaoBase.itens} />}
    </div>
  );
}
