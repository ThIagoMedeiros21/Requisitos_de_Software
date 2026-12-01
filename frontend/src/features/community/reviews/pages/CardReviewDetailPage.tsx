import { useSuspenseQuery } from '@tanstack/react-query';
import { useEffect, useState } from 'react';
import { Link, useParams } from 'react-router';
import { CommunitySubNav } from '../../../../components/layout/CommunitySubNav';
import { Icon } from '../../../../components/ui/Icon';
import { useReviewsUiStore } from '../../../../stores/reviewsUiStore';
import { useProfileUiStore } from '../../profile/stores/useProfileUiStore';
import { consultaDetalhesAvaliacoesCarta } from '../api/reviewsQueries';
import { RatingDistributionBars } from '../components/RatingDistributionBars';
import { ReviewFormModal } from '../components/ReviewFormModal';
import { StarRating } from '../components/StarRating';

function formatarPreco(valor: number): string {
  return valor.toLocaleString('pt-BR', { style: 'currency', currency: 'BRL' });
}

function formatarData(iso: string): string {
  const data = new Date(iso);
  if (Number.isNaN(data.getTime())) {
    return iso;
  }
  return data.toLocaleDateString('pt-BR');
}

export function CardReviewDetailPage() {
  const { produtoId } = useParams();
  const { data: detalhe } = useSuspenseQuery(consultaDetalhesAvaliacoesCarta(produtoId!));

  const definirAbaAtiva = useProfileUiStore((estado) => estado.definirAbaAtiva);
  const abrirModal = useReviewsUiStore((estado) => estado.abrirModalAvaliacao);
  const painelPedidosAberto = useReviewsUiStore((estado) => estado.painelPedidosAberto);
  const alternarPainelPedidos = useReviewsUiStore((estado) => estado.alternarPainelPedidos);
  const [imagemFalhou, definirImagemFalhou] = useState(false);

  useEffect(() => {
    definirAbaAtiva('avaliacoes');
  }, [definirAbaAtiva]);

  const { carta, resumo, podeAvaliar, motivoInelegibilidade, minhaAvaliacao, comprasDoUsuario, avaliacoes } =
    detalhe;
  const temMinha = Boolean(minhaAvaliacao && minhaAvaliacao.valida);
  const exibirImagem = Boolean(carta.card_image) && !imagemFalhou;
  const urlComprarNaLoja = `/loja/catalogo?termo=${encodeURIComponent(carta.card_set_id)}`;

  return (
    <div className="mx-auto max-w-7xl space-y-space-xl px-margin py-space-lg md:px-margin-lg">
      <CommunitySubNav abaAtiva="avaliacoes" />

      <div>
        <Link
          to="/comunidade/avaliacoes"
          className="inline-flex items-center gap-1 font-label-sm text-label-sm font-semibold text-ocean-blue no-underline hover:text-deep-navy"
        >
          <Icon nome="arrow_back" className="text-[16px]" />
          <span>Voltar para Avaliações de Cartas</span>
        </Link>
      </div>

      {/* Ficha da Carta (P11 — 2 colunas fiéis à image11) */}
      <section className="grid grid-cols-1 gap-space-lg lg:grid-cols-12">
        <div className="flex items-center justify-center rounded-2xl border border-ice-border/60 bg-pure-white p-space-lg shadow-sm lg:col-span-5">
          <div className="relative aspect-[2.5/3.5] w-full max-w-xs overflow-hidden rounded-xl bg-deep-navy shadow-md">
            {exibirImagem ? (
              <img
                src={carta.card_image!}
                alt={carta.card_name}
                onError={() => definirImagemFalhou(true)}
                className="h-full w-full object-cover"
              />
            ) : (
              <div className="flex h-full w-full flex-col items-center justify-center p-6 text-center text-pure-white">
                <span className="font-mono text-base font-bold tracking-wider text-sky-tint">
                  {carta.card_set_id}
                </span>
                <span className="mt-1 font-headline-sm text-sm text-pure-white/90">
                  {carta.card_name}
                </span>
              </div>
            )}
            <span className="absolute top-3 left-3 rounded bg-deep-navy/95 px-2.5 py-0.5 font-label-sm text-xs font-bold text-pure-white uppercase shadow-sm">
              {carta.rarity}
            </span>
            <span className="absolute top-3 right-3 rounded bg-pure-white/95 px-2.5 py-0.5 font-label-sm text-xs font-semibold text-ocean-blue shadow-sm">
              {carta.set_id}
            </span>
          </div>
        </div>

        <div className="flex flex-col justify-between gap-space-md rounded-2xl border border-ice-border/60 bg-pure-white p-space-lg shadow-sm lg:col-span-7">
          <div className="space-y-4">
            <div className="flex flex-wrap items-center justify-between gap-2">
              <div className="flex flex-wrap items-center gap-2">
                <span className="rounded bg-sky-tint px-2.5 py-0.5 font-mono text-xs font-bold text-ocean-blue">
                  {carta.card_set_id}
                </span>
                <span className="font-body-sm text-body-sm text-text-muted">
                  {carta.set_name ?? carta.set_id}
                </span>
              </div>

              <span className="inline-flex items-center gap-1 rounded-full bg-surface-container-low px-3 py-1 font-tabular-stat text-sm font-bold text-deep-navy">
                <Icon nome="star" preenchido className="text-[16px] text-ocean-blue" />
                <span>{resumo.media.toFixed(1)}</span>
                <span className="font-body-sm text-xs font-normal text-text-muted">
                  ({resumo.quantidadeValida})
                </span>
              </span>
            </div>

            <h1 className="font-headline-xl text-headline-xl text-deep-navy">{carta.card_name}</h1>

            <div className="grid grid-cols-2 gap-2.5 sm:grid-cols-4">
              <div className="rounded-lg bg-surface-container-low p-3">
                <span className="block font-label-sm text-[10px] font-bold tracking-wider text-secondary uppercase">
                  TIPO
                </span>
                <span className="mt-0.5 block font-headline-sm text-sm text-deep-navy">
                  {carta.card_type ?? '—'}
                </span>
              </div>
              <div className="rounded-lg bg-surface-container-low p-3">
                <span className="block font-label-sm text-[10px] font-bold tracking-wider text-secondary uppercase">
                  COR
                </span>
                <span className="mt-0.5 block font-headline-sm text-sm text-deep-navy">
                  {carta.card_color}
                </span>
              </div>
              <div className="rounded-lg bg-surface-container-low p-3">
                <span className="block font-label-sm text-[10px] font-bold tracking-wider text-secondary uppercase">
                  PODER
                </span>
                <span className="mt-0.5 block font-headline-sm text-sm text-deep-navy">
                  {carta.card_power ?? '—'}
                </span>
              </div>
              <div className="rounded-lg bg-surface-container-low p-3">
                <span className="block font-label-sm text-[10px] font-bold tracking-wider text-secondary uppercase">
                  CUSTO
                </span>
                <span className="mt-0.5 block font-headline-sm text-sm text-deep-navy">
                  {carta.card_cost ?? '—'}
                </span>
              </div>
            </div>
          </div>

          <div className="flex flex-wrap items-center justify-between gap-3 rounded-xl border border-ice-border bg-surface-container-low/60 p-4">
            <div>
              <span className="block font-label-sm text-xs font-semibold tracking-wider text-secondary uppercase">
                Valor Unitário
              </span>
              <p className="mt-0.5 font-tabular-price text-2xl font-extrabold text-deep-navy">
                {formatarPreco(carta.market_price)}
              </p>
            </div>
            <div className="flex flex-wrap items-center gap-2">
              <span className="rounded-full bg-sky-tint px-3 py-1 font-label-sm text-xs font-semibold text-ocean-blue">
                Preço Médio de Mercado
              </span>
              <Link
                to={`/loja/catalogo?termo=${encodeURIComponent(carta.card_set_id)}`}
                className="inline-flex items-center gap-1 rounded-full bg-ocean-blue px-3 py-1 font-label-sm text-xs font-semibold text-pure-white no-underline transition-colors hover:bg-deep-navy"
              >
                <Icon nome="shopping_bag" className="text-[14px]" />
                <span>Comprar na Loja</span>
              </Link>
            </div>
          </div>
        </div>
      </section>

      {/* Avaliações da Comunidade (P12 — image12) */}
      <section className="space-y-space-lg rounded-2xl border border-ice-border/60 bg-pure-white p-space-lg shadow-sm">
        <div className="flex flex-col justify-between gap-space-md sm:flex-row sm:items-center">
          <div>
            <h2 className="font-headline-lg text-headline-lg text-deep-navy">
              Avaliações da Comunidade
            </h2>
            <p className="font-body-sm text-body-sm text-text-muted">
              Opiniões verificadas de colecionadores com compra confirmada no TCGHub
            </p>
          </div>

          <button
            type="button"
            onClick={() => abrirModal(carta.produtoId)}
            className="inline-flex items-center gap-1.5 rounded-xl bg-ocean-blue px-5 py-2.5 font-label-md text-label-md font-semibold text-pure-white shadow-sm transition-colors hover:bg-deep-navy"
          >
            <Icon nome="star" preenchido className="text-[18px]" />
            <span>{temMinha ? 'Editar Minha Avaliação' : 'Avaliar Carta'}</span>
          </button>
        </div>

        {!podeAvaliar && motivoInelegibilidade && (
          <div className="flex items-start gap-2 rounded-xl bg-status-warning-bg p-3 font-body-sm text-body-sm text-status-warning-text">
            <Icon nome="info" className="text-[18px]" />
            <span>{motivoInelegibilidade}</span>
          </div>
        )}

        <div className="grid grid-cols-1 items-center gap-space-lg md:grid-cols-12">
          <div className="flex flex-col items-center justify-center space-y-2 rounded-xl bg-surface-container-low p-5 text-center md:col-span-4">
            <span className="font-display text-5xl font-extrabold text-deep-navy">
              {resumo.media.toFixed(1)}
            </span>
            <StarRating nota={resumo.media} somenteLeitura tamanho="md" />
            <p className="font-body-sm text-body-sm text-text-muted">
              Baseado em{' '}
              <strong className="text-deep-navy">
                {resumo.quantidadeValida}{' '}
                {resumo.quantidadeValida === 1 ? 'avaliação válida' : 'avaliações válidas'}
              </strong>
            </p>
            {temMinha && (
              <div className="flex flex-wrap items-center justify-center gap-2 pt-1 font-label-sm text-xs">
                <span className="font-semibold text-deep-navy">
                  • Sua nota: {minhaAvaliacao!.nota}.0
                </span>
                <button
                  type="button"
                  onClick={() => abrirModal(carta.produtoId)}
                  className="font-semibold text-ocean-blue underline underline-offset-2 transition-colors hover:text-deep-navy"
                >
                  Editar Minha Avaliação
                </button>
              </div>
            )}
          </div>

          <div className="flex flex-col justify-center bg-pure-white md:col-span-8">
            <RatingDistributionBars
              distribuicao={resumo.distribuicao}
              totalValido={resumo.quantidadeValida}
            />
          </div>
        </div>

        {avaliacoes.length === 0 ? (
          <div className="rounded-xl border border-dashed border-steel-border bg-surface-container-low/40 p-space-xl text-center font-body-md text-body-md text-text-muted">
            Esta carta ainda não possui avaliações da comunidade.
          </div>
        ) : (
          <ul className="m-0 list-none space-y-3 p-0">
            {avaliacoes.map((item) => (
              <li
                key={item.id}
                className="space-y-2 rounded-xl border border-ice-border bg-surface-container-low/50 p-4"
              >
                <div className="flex flex-wrap items-center justify-between gap-2">
                  <div className="flex flex-wrap items-center gap-2">
                    <span className="font-headline-sm text-sm text-deep-navy">
                      @{item.apelido}
                    </span>
                    {item.compraVerificada && (
                      <span className="inline-flex items-center gap-1 rounded-full bg-status-positive-bg px-2.5 py-0.5 font-label-sm text-[11px] font-semibold text-status-positive-text">
                        <Icon nome="verified" preenchido className="text-[14px]" />
                        <span>✓ Compra Verificada</span>
                      </span>
                    )}
                  </div>
                  <span className="font-body-sm text-xs text-text-muted">
                    {formatarData(item.avaliadoEm)}
                  </span>
                </div>

                <div className="flex items-center gap-2">
                  <StarRating nota={item.nota} somenteLeitura tamanho="sm" />
                  <span className="font-tabular-stat text-xs text-ocean-blue">
                    {item.nota}.0 / 5.0
                  </span>
                </div>

                {item.comentario && (
                  <p className="font-body-md text-body-md text-on-surface">{item.comentario}</p>
                )}
              </li>
            ))}
          </ul>
        )}
      </section>

      {/* Seção Real de Pedidos Verificados da Loja (R2 → CompraVerificada) */}
      <section className="overflow-hidden rounded-2xl border border-ice-border bg-pure-white shadow-sm">
        <button
          type="button"
          onClick={alternarPainelPedidos}
          aria-expanded={painelPedidosAberto}
          className="flex w-full items-center justify-between px-space-lg py-4 text-left transition-colors hover:bg-surface-container-low/50"
        >
          <div className="flex flex-wrap items-center gap-2">
            <Icon nome="receipt_long" className="text-[20px] text-ocean-blue" />
            <span className="font-headline-sm text-headline-sm text-deep-navy">
              Meus Pedidos Verificados desta Carta
            </span>
            <span className="rounded-full bg-surface-container px-2.5 py-0.5 font-label-sm text-[11px] font-semibold text-secondary">
              {comprasDoUsuario.length} {comprasDoUsuario.length === 1 ? 'pedido' : 'pedidos'}
            </span>
          </div>
          <Icon
            nome={painelPedidosAberto ? 'expand_less' : 'expand_more'}
            className="text-[22px] text-secondary"
          />
        </button>

        {painelPedidosAberto && (
          <div className="space-y-4 border-t border-ice-border p-space-lg">
            <div className="flex flex-wrap items-center justify-between gap-2">
              <p className="font-body-sm text-body-sm text-text-muted">
                Pedidos pagos e não reembolsados na loja TCGHub habilitam automaticamente sua
                avaliação com selo <strong>Compra Verificada</strong>.
              </p>
              <Link
                to="/loja/pedidos"
                className="inline-flex items-center gap-1 rounded-lg bg-surface-container-low px-3 py-1.5 font-label-sm text-label-sm font-semibold text-ocean-blue no-underline transition-colors hover:bg-sky-tint"
              >
                <Icon nome="inventory_2" className="text-[16px]" />
                <span>Meus Pedidos</span>
              </Link>
            </div>

            {comprasDoUsuario.length === 0 ? (
              <div className="flex flex-col justify-between gap-3 rounded-xl border border-dashed border-steel-border bg-surface-container-low/50 p-4 sm:flex-row sm:items-center">
                <p className="font-body-sm text-body-sm text-text-muted">
                  Você ainda não possui compras registradas desta carta na loja. Adquira o item e
                  conclua o pagamento para liberar sua avaliação verificada.
                </p>
                <Link
                  to={urlComprarNaLoja}
                  className="inline-flex flex-shrink-0 items-center justify-center gap-1.5 rounded-lg bg-ocean-blue px-4 py-2 font-label-sm text-label-sm font-semibold text-pure-white no-underline shadow-sm transition-colors hover:bg-deep-navy"
                >
                  <Icon nome="shopping_bag" className="text-[16px]" />
                  <span>Comprar na Loja</span>
                </Link>
              </div>
            ) : (
              <>
                <ul className="m-0 list-none space-y-2 p-0">
                  {comprasDoUsuario.map((compra) => (
                    <li
                      key={compra.id}
                      className="flex flex-wrap items-center justify-between gap-3 rounded-xl border border-ice-border bg-surface-container-low/40 p-3"
                    >
                      <div className="flex flex-wrap items-center gap-2">
                        <span className="font-mono text-xs font-bold text-deep-navy">
                          {compra.pedidoId}
                        </span>
                        <span
                          className={`rounded-full px-2.5 py-0.5 font-label-sm text-[11px] font-semibold ${
                            compra.elegivel
                              ? 'bg-status-positive-bg text-status-positive-text'
                              : compra.reembolsada
                                ? 'bg-error-container text-on-error-container'
                                : 'bg-status-warning-bg text-status-warning-text'
                          }`}
                        >
                          {compra.elegivel
                            ? 'Pago • Elegível'
                            : compra.reembolsada
                              ? 'Reembolsado'
                              : 'Pagamento Pendente'}
                        </span>
                        <span className="font-body-sm text-xs text-text-muted">
                          Atualizado em {formatarData(compra.atualizadoEm)}
                        </span>
                      </div>

                      <Link
                        to={`/loja/pedidos/${encodeURIComponent(compra.pedidoId)}`}
                        className="inline-flex items-center gap-1 rounded-lg bg-pure-white px-3 py-1.5 font-label-sm text-label-sm font-semibold text-ocean-blue no-underline ring-1 ring-ice-border transition-colors hover:bg-sky-tint hover:text-deep-navy"
                      >
                        <span>Ver pedido →</span>
                      </Link>
                    </li>
                  ))}
                </ul>

                {!podeAvaliar && (
                  <div className="flex flex-col justify-between gap-3 rounded-xl bg-status-warning-bg/60 p-3.5 sm:flex-row sm:items-center">
                    <p className="font-body-sm text-body-sm text-status-warning-text">
                      Nenhuma compra elegível ativa no momento. Conclua o pagamento em{' '}
                      <strong>Meus Pedidos</strong> ou adquira uma nova unidade na loja.
                    </p>
                    <Link
                      to={urlComprarNaLoja}
                      className="inline-flex flex-shrink-0 items-center justify-center gap-1.5 rounded-lg bg-ocean-blue px-3.5 py-1.5 font-label-sm text-label-sm font-semibold text-pure-white no-underline shadow-sm transition-colors hover:bg-deep-navy"
                    >
                      <Icon nome="shopping_bag" className="text-[16px]" />
                      <span>Comprar na Loja</span>
                    </Link>
                  </div>
                )}
              </>
            )}
          </div>
        )}
      </section>

      <ReviewFormModal
        carta={carta}
        mediaComunidade={resumo.media}
        quantidadeValida={resumo.quantidadeValida}
        podeAvaliar={podeAvaliar}
        motivoInelegibilidade={motivoInelegibilidade}
        minhaAvaliacao={minhaAvaliacao}
      />
    </div>
  );
}
