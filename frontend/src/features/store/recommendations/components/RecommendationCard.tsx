import { useState } from 'react';
import { Link } from 'react-router';
import { Icon } from '../../../../components/ui/Icon';
import { useRecommendationsUiStore } from '../../../../stores/recommendationsUiStore';
import { CardFallbackIllustration } from '../../../community/collection/components/CardFallbackIllustration';
import { formatarMoedaBrl } from '../../checkout/utils/storeFormatters';
import type { RecomendacaoItemRecurso } from '../types/recommendations.types';
import { RecommendationReasonPopover } from './RecommendationReasonPopover';

export function RecommendationCard({
  item,
  podeIncluirCarrinho,
  adicionando = false,
  aoAdicionar,
}: {
  item: RecomendacaoItemRecurso;
  podeIncluirCarrinho: boolean;
  adicionando?: boolean;
  aoAdicionar: (item: RecomendacaoItemRecurso) => void;
}) {
  const [imagemFalhou, definirImagemFalhou] = useState(false);
  const cartaMotivoAbertaId = useRecommendationsUiStore((s) => s.cartaMotivoAbertaId);
  const alternarCartaMotivo = useRecommendationsUiStore((s) => s.alternarCartaMotivo);

  const explicacaoAberta = cartaMotivoAbertaId === item.cartaId;
  const destino = `/loja/produtos/${encodeURIComponent(item.produtoId)}`;
  const esgotado = item.quantidadeDisponivel <= 0;
  const pontuacaoValida = typeof item.pontuacao === 'number' && Number.isFinite(item.pontuacao);
  const posicaoPopularValida =
    typeof item.posicaoPopular === 'number' && Number.isFinite(item.posicaoPopular);
  const percentualMatch = pontuacaoValida
    ? `${Math.round((item.pontuacao as number) * 100)}% Match`
    : null;

  return (
    <article className="flex flex-col overflow-hidden rounded-2xl border border-ice-border bg-pure-white shadow-level-1 transition-shadow hover:shadow-level-2">
      <div className="flex flex-wrap items-center justify-between gap-1.5 border-b border-ice-border bg-surface-container-low px-3 py-2">
        <div className="flex min-w-0 flex-1 flex-wrap items-center gap-1.5">
          {percentualMatch ? (
            <span className="rounded-full bg-sky-tint px-2 py-0.5 font-tabular-stat text-[11px] font-bold text-ocean-blue">
              {percentualMatch}
            </span>
          ) : (
            <span className="rounded-full bg-sky-tint px-2 py-0.5 font-tabular-stat text-[11px] font-bold text-ocean-blue">
              {posicaoPopularValida ? `#${item.posicaoPopular} Popular` : 'Popular'}
            </span>
          )}

          {item.jaComprada && (
            <span className="rounded-full bg-status-warning-bg px-2 py-0.5 font-label-sm text-[10px] font-bold text-status-warning-text">
              Já adquirida (-0,10)
            </span>
          )}
        </div>

        <button
          type="button"
          aria-expanded={explicacaoAberta}
          onClick={() => alternarCartaMotivo(item.cartaId)}
          className="inline-flex items-center gap-0.5 rounded px-1.5 py-0.5 font-label-sm text-[11px] font-semibold text-ocean-blue transition-colors hover:bg-sky-tint hover:text-deep-navy"
        >
          <Icon nome="help_outline" className="text-[14px]" />
          <span>Por quê?</span>
        </button>
      </div>

      {explicacaoAberta && <RecommendationReasonPopover item={item} />}

      <div className="px-3 pt-2">
        <p className="line-clamp-2 font-body-sm text-[11px] text-text-muted">{item.motivo}</p>
      </div>

      <div className="p-3 pt-2">
        <Link
          to={destino}
          className="relative block aspect-[2.5/3.5] w-full overflow-hidden rounded-lg bg-surface-container-low no-underline"
        >
          {item.card_image && !imagemFalhou ? (
            <img
              src={item.card_image}
              alt={item.card_name || item.nome}
              onError={() => definirImagemFalhou(true)}
              className="h-full w-full object-cover transition-transform duration-200 hover:scale-[1.02]"
            />
          ) : (
            <CardFallbackIllustration
              codigo={item.card_set_id}
              nome={item.card_name || item.nome}
            />
          )}

          <span className="absolute top-2 left-2 rounded bg-deep-navy/95 px-2 py-0.5 font-label-sm text-[11px] font-bold tracking-wider text-pure-white uppercase shadow-sm">
            {item.raridade ?? item.rarity}
          </span>
        </Link>
      </div>

      <div className="flex flex-1 flex-col justify-between gap-2 px-3 pb-3">
        <div>
          <div className="flex items-center justify-between gap-2">
            <span className="font-mono text-[11px] font-bold text-ocean-blue">
              {item.card_set_id}
            </span>
            <span className="rounded bg-sky-tint px-2 py-0.5 font-label-sm text-[10px] font-semibold text-ocean-blue">
              {item.condicao ?? 'Near Mint'}
            </span>
          </div>

          <Link
            to={destino}
            className="mt-1 line-clamp-2 block font-headline-sm text-sm font-semibold text-deep-navy no-underline hover:text-ocean-blue"
          >
            {item.card_name || item.nome}
          </Link>

          <p className="mt-0.5 truncate font-body-sm text-xs text-text-muted">
            {item.set_name} • {item.cor ?? item.card_color}
          </p>

          <p className="mt-1 font-body-sm text-xs text-text-muted">
            <strong className="font-tabular-stat text-status-positive-text">
              {item.quantidadeDisponivel}
            </strong>{' '}
            {item.quantidadeDisponivel === 1 ? 'disponível' : 'disponíveis'}
          </p>
        </div>

        <div className="flex items-center justify-between gap-2 border-t border-ice-border pt-2.5">
          <span className="font-tabular-price text-base font-bold text-deep-navy">
            {formatarMoedaBrl(item.precoAtual)}
          </span>

          <button
            type="button"
            disabled={esgotado || !podeIncluirCarrinho || adicionando}
            onClick={() => aoAdicionar(item)}
            className="inline-flex items-center gap-1 rounded-lg bg-ocean-blue px-3 py-1.5 font-label-sm text-xs font-semibold text-pure-white shadow-sm transition-colors hover:bg-deep-navy disabled:cursor-not-allowed disabled:opacity-50"
          >
            <Icon nome="add_shopping_cart" className="text-[15px]" />
            <span>{adicionando ? 'Adicionando...' : '+ Adicionar'}</span>
          </button>
        </div>
      </div>
    </article>
  );
}
