import { useState } from 'react';
import { Link } from 'react-router';
import { Icon } from '../../../../components/ui/Icon';
import { useCollectionUiStore } from '../../../../stores/collectionUiStore';
import { useAlterarItemColecao, useExcluirItemColecao } from '../api/collectionQueries';
import type {
  ColecaoCatalogoDto,
  ItemColecaoPessoalDto,
  OpcaoEnumDto,
} from '../types/collection.types';
import {
  formatarPrecoBrl,
  obterSiglaCondicao,
  obterSiglaIdioma,
} from '../utils/collectionFormatters';
import { CardFallbackIllustration } from './CardFallbackIllustration';

interface CollectionBinderGridProps {
  itens: ItemColecaoPessoalDto[];
  colecoes: ColecaoCatalogoDto[];
  idiomas: OpcaoEnumDto[];
  condicoes: OpcaoEnumDto[];
  podeAlterar: boolean;
  podeExcluir: boolean;
}

export function CollectionBinderGrid({
  itens,
  colecoes,
  idiomas,
  condicoes,
  podeAlterar,
  podeExcluir,
}: CollectionBinderGridProps) {
  const termoBuscaBinder = useCollectionUiStore((estado) => estado.termoBuscaBinder);
  const colecaoFiltro = useCollectionUiStore((estado) => estado.colecaoFiltro);
  const idiomaFiltro = useCollectionUiStore((estado) => estado.idiomaFiltro);
  const condicaoFiltro = useCollectionUiStore((estado) => estado.condicaoFiltro);
  const feedbackRecente = useCollectionUiStore((estado) => estado.feedbackRecente);

  const definirTermoBuscaBinder = useCollectionUiStore((estado) => estado.definirTermoBuscaBinder);
  const definirColecaoFiltro = useCollectionUiStore((estado) => estado.definirColecaoFiltro);
  const definirIdiomaFiltro = useCollectionUiStore((estado) => estado.definirIdiomaFiltro);
  const definirCondicaoFiltro = useCollectionUiStore((estado) => estado.definirCondicaoFiltro);
  const limparFiltrosBinder = useCollectionUiStore((estado) => estado.limparFiltrosBinder);
  const abrirModalEdicao = useCollectionUiStore((estado) => estado.abrirModalEdicao);
  const definirFeedbackRecente = useCollectionUiStore((estado) => estado.definirFeedbackRecente);

  const alterarItem = useAlterarItemColecao();
  const excluirItem = useExcluirItemColecao();
  const [imagensComFalha, definirImagensComFalha] = useState<Record<string, boolean>>({});

  const possuiFiltroAtivo = Boolean(
    termoBuscaBinder.trim() || colecaoFiltro || idiomaFiltro || condicaoFiltro,
  );

  const termoNormalizado = termoBuscaBinder.trim().toLowerCase();
  const itensExibidos = itens.filter((item) => {
    if (colecaoFiltro && item.set_id.toUpperCase() !== colecaoFiltro.toUpperCase()) {
      return false;
    }
    if (idiomaFiltro && item.idioma !== idiomaFiltro) {
      return false;
    }
    if (condicaoFiltro && item.condicao !== condicaoFiltro) {
      return false;
    }
    if (!termoNormalizado) {
      return true;
    }
    return (
      item.card_name.toLowerCase().includes(termoNormalizado) ||
      item.card_set_id.toLowerCase().includes(termoNormalizado) ||
      item.cartaId.toLowerCase().includes(termoNormalizado) ||
      item.set_id.toLowerCase().includes(termoNormalizado) ||
      item.set_name.toLowerCase().includes(termoNormalizado) ||
      item.card_color.toLowerCase().includes(termoNormalizado) ||
      (item.observacoes?.toLowerCase().includes(termoNormalizado) ?? false)
    );
  });

  async function alterarQuantidadeInline(item: ItemColecaoPessoalDto, novaQuantidade: number) {
    try {
      await alterarItem.mutateAsync({
        cartaId: item.cartaId,
        idioma: item.idioma,
        condicao: item.condicao,
        quantidade: novaQuantidade,
        observacoes: item.observacoes,
      });
      if (novaQuantidade === 0) {
        definirFeedbackRecente({
          tipo: 'info',
          titulo: `${item.card_name} (${item.card_set_id}) removida automaticamente`,
          detalhe: 'Quantidade reduzida para 0 — item removido do seu binder digital (RN002).',
        });
      }
    } catch {
      // Erro publicado pelo hook via #tcg-toast.
    }
  }

  async function removerItemDireto(item: ItemColecaoPessoalDto) {
    try {
      await excluirItem.mutateAsync({
        cartaId: item.cartaId,
        idioma: item.idioma,
        condicao: item.condicao,
      });
      definirFeedbackRecente({
        tipo: 'info',
        titulo: `${item.card_name} (${item.card_set_id}) removida da coleção`,
        detalhe: `${item.condicao} • ${item.idioma} foi excluída do seu binder.`,
      });
    } catch {
      // Erro publicado pelo hook via #tcg-toast.
    }
  }

  const mutacaoPendente = alterarItem.isPending || excluirItem.isPending;

  return (
    <section
      aria-label="Cards Recentes no Binder"
      className="space-y-space-md rounded-2xl border border-ice-border/60 bg-pure-white p-space-lg shadow-sm"
    >
      <div className="flex flex-col justify-between gap-space-sm sm:flex-row sm:items-center">
        <div>
          <h2 className="font-headline-lg text-headline-lg text-deep-navy">
            Cards Recentes no Binder
          </h2>
          <p className="font-body-sm text-body-sm text-text-muted">
            Últimas adições ao seu catálogo pessoal de colecionador.
          </p>
        </div>

        <span className="inline-flex items-center gap-1.5 self-start rounded-full bg-surface-container-low px-3.5 py-1.5 font-label-sm text-label-sm font-semibold text-ocean-blue sm:self-auto">
          <Icon nome="style" className="text-[16px]" />
          <span>
            {itensExibidos.length}{' '}
            {itensExibidos.length === 1 ? 'Card Registrado' : 'Cards Registrados'}
          </span>
        </span>
      </div>

      <div className="grid grid-cols-1 gap-space-sm rounded-xl border border-ice-border bg-surface-container-low/50 p-3 md:grid-cols-12">
        <div className="relative md:col-span-5">
          <Icon
            nome="search"
            className="pointer-events-none absolute top-1/2 left-3 -translate-y-1/2 text-[18px] text-secondary"
          />
          <label htmlFor="filtro-busca-binder" className="sr-only">
            Filtrar binder por nome ou código
          </label>
          <input
            id="filtro-busca-binder"
            type="search"
            value={termoBuscaBinder}
            onChange={(evento) => definirTermoBuscaBinder(evento.target.value)}
            placeholder="Filtrar no binder por nome, código ou observação..."
            className="w-full rounded-lg bg-pure-white py-2 pr-3 pl-9 font-body-sm text-body-sm text-deep-navy ring-1 ring-steel-border outline-none focus:ring-2 focus:ring-ocean-blue"
          />
        </div>

        <div className="md:col-span-3">
          <label htmlFor="filtro-colecao-binder" className="sr-only">
            Filtrar por coleção
          </label>
          <select
            id="filtro-colecao-binder"
            value={colecaoFiltro}
            onChange={(evento) => definirColecaoFiltro(evento.target.value)}
            className="w-full rounded-lg bg-pure-white px-3 py-2 font-body-sm text-body-sm text-deep-navy ring-1 ring-steel-border outline-none focus:ring-2 focus:ring-ocean-blue"
          >
            <option value="">Todas as coleções</option>
            {colecoes.map((colecao) => (
              <option key={colecao.colecao} value={colecao.colecao}>
                {colecao.nomeColecao} [{colecao.colecao}]
              </option>
            ))}
          </select>
        </div>

        <div className="md:col-span-2">
          <label htmlFor="filtro-idioma-binder" className="sr-only">
            Filtrar por idioma
          </label>
          <select
            id="filtro-idioma-binder"
            value={idiomaFiltro}
            onChange={(evento) => definirIdiomaFiltro(evento.target.value)}
            className="w-full rounded-lg bg-pure-white px-3 py-2 font-body-sm text-body-sm text-deep-navy ring-1 ring-steel-border outline-none focus:ring-2 focus:ring-ocean-blue"
          >
            <option value="">Todos os idiomas</option>
            {idiomas.map((idioma) => (
              <option key={idioma.codigo} value={idioma.rotulo}>
                {idioma.rotulo} ({idioma.sigla})
              </option>
            ))}
          </select>
        </div>

        <div className="md:col-span-2">
          <label htmlFor="filtro-condicao-binder" className="sr-only">
            Filtrar por condição
          </label>
          <select
            id="filtro-condicao-binder"
            value={condicaoFiltro}
            onChange={(evento) => definirCondicaoFiltro(evento.target.value)}
            className="w-full rounded-lg bg-pure-white px-3 py-2 font-body-sm text-body-sm text-deep-navy ring-1 ring-steel-border outline-none focus:ring-2 focus:ring-ocean-blue"
          >
            <option value="">Todas as condições</option>
            {condicoes.map((condicao) => (
              <option key={condicao.codigo} value={condicao.rotulo}>
                {condicao.sigla} - {condicao.rotulo}
              </option>
            ))}
          </select>
        </div>

        {possuiFiltroAtivo && (
          <div className="flex justify-end md:col-span-12">
            <button
              type="button"
              onClick={limparFiltrosBinder}
              className="inline-flex items-center gap-1 rounded-lg px-2.5 py-1 font-label-sm text-xs font-semibold text-ocean-blue transition-colors hover:bg-sky-tint"
            >
              <Icon nome="filter_alt_off" className="text-[15px]" />
              <span>Limpar filtros</span>
            </button>
          </div>
        )}
      </div>

      {itensExibidos.length === 0 ? (
        <div className="rounded-xl border border-dashed border-steel-border bg-surface-container-low/50 p-space-xl text-center">
          <p className="font-body-md text-body-md text-text-muted">
            {possuiFiltroAtivo
              ? 'Nenhuma carta encontrada para os filtros selecionados.'
              : 'Nenhuma carta registrada no binder.'}
          </p>
          {possuiFiltroAtivo && (
            <button
              type="button"
              onClick={limparFiltrosBinder}
              className="mt-3 inline-flex items-center gap-1.5 rounded-lg bg-ocean-blue px-4 py-2 font-label-sm text-label-sm font-semibold text-pure-white transition-colors hover:bg-deep-navy"
            >
              <Icon nome="filter_alt_off" className="text-[16px]" />
              <span>Limpar filtros</span>
            </button>
          )}
        </div>
      ) : (
        <div className="grid grid-cols-1 gap-space-md sm:grid-cols-2 lg:grid-cols-4">
          {itensExibidos.map((item) => {
            const chaveItem = `${item.cartaId}-${item.idioma}-${item.condicao}`;
            const exibirImagem = Boolean(item.card_image) && !imagensComFalha[chaveItem];
            const recemAdicionado =
              feedbackRecente?.cartaId === item.cartaId &&
              feedbackRecente?.idioma === item.idioma &&
              feedbackRecente?.condicao === item.condicao;

            const siglaCond = obterSiglaCondicao(item.condicao, condicoes);
            const siglaIdi = obterSiglaIdioma(item.idioma, idiomas);

            return (
              <article
                key={chaveItem}
                data-testid={`binder-card-${chaveItem}`}
                className={`group flex flex-col justify-between rounded-xl bg-pure-white p-space-sm transition-shadow hover:shadow-md ${
                  recemAdicionado
                    ? 'border-2 border-cobalt-accent ring-2 ring-sky-tint shadow-sm'
                    : 'border border-ice-border/80 shadow-sm'
                }`}
              >
                <div>
                  <div className="relative mb-space-sm aspect-[2.5/3.5] w-full overflow-hidden rounded-lg bg-surface-container-low">
                    {exibirImagem ? (
                      <img
                        src={item.card_image!}
                        alt={item.card_name}
                        onError={() =>
                          definirImagensComFalha((atual) => ({ ...atual, [chaveItem]: true }))
                        }
                        className="h-full w-full object-cover transition-transform duration-300 group-hover:scale-105"
                      />
                    ) : (
                      <CardFallbackIllustration codigo={item.card_set_id} nome={item.card_name} />
                    )}

                    <div className="absolute top-2 left-2 flex flex-col gap-1">
                      <span className="rounded bg-deep-navy px-2 py-0.5 font-label-sm text-[11px] font-bold tracking-wider text-pure-white uppercase">
                        {item.rarity}
                      </span>
                    </div>

                    <div className="absolute top-2 right-2">
                      <span className="rounded bg-pure-white/95 px-2 py-0.5 font-label-sm text-[11px] font-semibold text-ocean-blue shadow-sm">
                        {siglaCond} • {siglaIdi}
                      </span>
                    </div>

                    {recemAdicionado && (
                      <div className="absolute bottom-2 left-2">
                        <span className="rounded bg-ocean-blue px-2 py-0.5 font-label-sm text-[10px] font-bold tracking-wider text-pure-white uppercase shadow-sm">
                          RECÉM-ADICIONADO
                        </span>
                      </div>
                    )}
                  </div>

                  <div className="space-y-1 px-1">
                    <p className="truncate font-label-sm text-[11px] font-semibold text-ocean-blue">
                      {item.card_set_id} • {item.card_color}
                    </p>
                    <h3 className="truncate font-headline-sm text-headline-sm text-deep-navy">
                      {item.card_name}
                    </h3>
                    <div className="flex items-center justify-between gap-2 text-xs text-text-muted">
                      <span className="truncate">{item.set_name}</span>
                      <Link
                        to={`/comunidade/avaliacoes/${encodeURIComponent(item.card_set_id)}`}
                        className="flex-shrink-0 font-label-sm text-[11px] font-semibold text-cobalt-accent no-underline hover:underline"
                      >
                        Avaliações
                      </Link>
                    </div>

                    {item.observacoes && (
                      <p className="line-clamp-2 rounded-lg bg-surface-container-low/70 px-2.5 py-1.5 font-body-sm text-xs text-text-muted">
                        {item.observacoes}
                      </p>
                    )}
                  </div>
                </div>

                <div className="mt-3 space-y-2.5 border-t border-ice-border/70 px-1 pt-2.5">
                  <div className="flex items-center justify-between gap-2">
                    <div>
                      {item.possuiCotacao && item.valorReferencia !== null ? (
                        <>
                          <span className="block font-tabular-price text-base font-bold text-deep-navy">
                            {formatarPrecoBrl(item.subtotal ?? item.valorReferencia * item.quantidade)}
                          </span>
                          <span className="block font-body-sm text-[11px] text-text-muted">
                            {formatarPrecoBrl(item.valorReferencia)} / un.
                          </span>
                        </>
                      ) : (
                        <span className="inline-flex items-center gap-1 rounded-full border border-steel-border bg-status-warning-bg px-2.5 py-0.5 font-label-sm text-[11px] font-semibold text-status-warning-text">
                          <Icon nome="warning" className="text-[13px]" />
                          <span>Sem cotação</span>
                        </span>
                      )}
                    </div>

                    {podeAlterar ? (
                      <div className="inline-flex items-center rounded-lg border border-ice-border bg-surface-container-low">
                        <button
                          type="button"
                          disabled={mutacaoPendente}
                          aria-label={`Diminuir quantidade de ${item.card_name} (${siglaCond} • ${siglaIdi})`}
                          onClick={() => void alterarQuantidadeInline(item, item.quantidade - 1)}
                          className="flex h-7 w-7 items-center justify-center rounded-l-lg text-deep-navy transition-colors hover:bg-sky-tint disabled:opacity-50"
                        >
                          <Icon nome="remove" className="text-[15px]" />
                        </button>
                        <span
                          aria-label={`Quantidade de ${item.card_name} (${siglaCond} • ${siglaIdi})`}
                          className="min-w-7 text-center font-tabular-stat text-xs font-bold text-deep-navy"
                        >
                          {item.quantidade}
                        </span>
                        <button
                          type="button"
                          disabled={mutacaoPendente}
                          aria-label={`Aumentar quantidade de ${item.card_name} (${siglaCond} • ${siglaIdi})`}
                          onClick={() => void alterarQuantidadeInline(item, item.quantidade + 1)}
                          className="flex h-7 w-7 items-center justify-center rounded-r-lg text-deep-navy transition-colors hover:bg-sky-tint disabled:opacity-50"
                        >
                          <Icon nome="add" className="text-[15px]" />
                        </button>
                      </div>
                    ) : (
                      <span className="rounded-lg bg-surface-container-low px-2.5 py-1 font-tabular-stat text-xs font-bold text-deep-navy">
                        {item.quantidade}x
                      </span>
                    )}
                  </div>

                  {(podeAlterar || podeExcluir) && (
                    <div className="flex items-center gap-2">
                      {podeAlterar && (
                        <button
                          type="button"
                          disabled={mutacaoPendente}
                          onClick={() =>
                            abrirModalEdicao({
                              cartaId: item.cartaId,
                              card_set_id: item.card_set_id,
                              card_name: item.card_name,
                              set_id: item.set_id,
                              set_name: item.set_name,
                              idioma: item.idioma,
                              condicao: item.condicao,
                              quantidade: item.quantidade,
                              observacoes: item.observacoes,
                            })
                          }
                          className="inline-flex flex-1 items-center justify-center gap-1 rounded-lg bg-surface-container-low px-2.5 py-1.5 font-label-sm text-xs font-semibold text-ocean-blue transition-colors hover:bg-sky-tint disabled:opacity-50"
                        >
                          <Icon nome="edit" className="text-[14px]" />
                          <span>Editar</span>
                        </button>
                      )}
                      {podeExcluir && (
                        <button
                          type="button"
                          disabled={mutacaoPendente}
                          onClick={() => void removerItemDireto(item)}
                          className="inline-flex flex-1 items-center justify-center gap-1 rounded-lg border border-ice-border bg-pure-white px-2.5 py-1.5 font-label-sm text-xs font-semibold text-error transition-colors hover:bg-error-container/30 disabled:opacity-50"
                        >
                          <Icon nome="delete" className="text-[14px]" />
                          <span>Remover</span>
                        </button>
                      )}
                    </div>
                  )}
                </div>
              </article>
            );
          })}
        </div>
      )}
    </section>
  );
}
