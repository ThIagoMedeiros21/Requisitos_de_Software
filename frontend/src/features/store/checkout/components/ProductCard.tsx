import { useState } from 'react';
import { Link } from 'react-router';
import { Icon } from '../../../../components/ui/Icon';
import { CardFallbackIllustration } from '../../../community/collection/components/CardFallbackIllustration';
import type { ProdutoLojaDto } from '../types/store.types';
import { formatarMoedaBrl, rotuloTipoProduto } from '../utils/storeFormatters';

export function ProductCard({
  produto,
  podeIncluirCarrinho,
  aoAdicionar,
  adicionando = false,
}: {
  produto: ProdutoLojaDto;
  podeIncluirCarrinho: boolean;
  aoAdicionar: (produto: ProdutoLojaDto) => void;
  adicionando?: boolean;
}) {
  const [imagemFalhou, definirImagemFalhou] = useState(false);
  const esgotado = produto.quantidadeDisponivel <= 0;
  const destino = `/catalogo/${encodeURIComponent(produto.produtoId)}`;
  const media = produto.mediaAvaliacao ?? 0;
  const totalAvaliacoes = produto.quantidadeAvaliacoes ?? 0;

  return (
    <article className="flex flex-col overflow-hidden rounded-xl border border-ice-border bg-pure-white p-space-sm shadow-level-1 transition-shadow hover:shadow-level-2">
      <Link
        to={destino}
        className="relative block aspect-[2.5/3.5] w-full overflow-hidden rounded-lg bg-surface-container-low no-underline"
      >
        {produto.card_image && !imagemFalhou ? (
          <img
            src={produto.card_image}
            alt={produto.nome}
            onError={() => definirImagemFalhou(true)}
            className="h-full w-full object-cover transition-transform duration-200 hover:scale-[1.02]"
          />
        ) : (
          <CardFallbackIllustration codigo={produto.card_set_id} nome={produto.nome} />
        )}

        <span className="absolute top-2 left-2 rounded bg-deep-navy/95 px-2 py-0.5 font-label-sm text-[11px] font-bold tracking-wider text-pure-white uppercase shadow-sm">
          {produto.raridade ?? produto.rarity}
        </span>

        <span
          className={`absolute top-2 right-2 rounded px-2 py-0.5 font-label-sm text-[11px] font-semibold shadow-sm ${
            esgotado
              ? 'bg-error-container text-on-error-container'
              : 'bg-pure-white/95 text-ocean-blue'
          }`}
        >
          {esgotado ? 'Esgotado' : (produto.condicao ?? rotuloTipoProduto(produto.tipoProduto))}
        </span>
      </Link>

      <div className="mt-3 flex flex-1 flex-col justify-between gap-2">
        <div>
          <p className="truncate font-label-sm text-[11px] font-semibold text-ocean-blue">
            {produto.card_set_id} • {produto.cor ?? produto.card_color}
          </p>
          <Link
            to={destino}
            className="mt-0.5 line-clamp-2 block font-headline-sm text-sm font-semibold text-deep-navy no-underline hover:text-ocean-blue"
          >
            {produto.nome}
          </Link>
          <div className="mt-1 flex items-center gap-1 font-body-sm text-xs">
            <Icon
              nome="star"
              preenchido={totalAvaliacoes > 0}
              className={`text-[15px] ${totalAvaliacoes > 0 ? 'text-ocean-blue' : 'text-steel-border'}`}
            />
            <span className="font-tabular-stat font-semibold text-deep-navy">
              {media.toFixed(1)}
            </span>
            <span className="text-text-muted">
              ({totalAvaliacoes === 0 ? 'Sem avaliações' : totalAvaliacoes})
            </span>
          </div>
          <p className="mt-1 font-body-sm text-xs text-text-muted">
            {esgotado ? (
              <span className="font-semibold text-error">Sem unidades disponíveis</span>
            ) : (
              <span>
                <strong className="font-tabular-stat text-status-positive-text">
                  {produto.quantidadeDisponivel}
                </strong>{' '}
                {produto.quantidadeDisponivel === 1 ? 'disponível' : 'disponíveis'}
              </span>
            )}
          </p>
        </div>

        <div className="flex items-center justify-between gap-2 border-t border-ice-border pt-2.5">
          <span className="font-tabular-price text-base font-bold text-deep-navy">
            {formatarMoedaBrl(produto.precoAtual)}
          </span>
          <button
            type="button"
            disabled={esgotado || !podeIncluirCarrinho || adicionando}
            onClick={() => aoAdicionar(produto)}
            className={`inline-flex items-center gap-1 rounded-lg px-3 py-1.5 font-label-sm text-xs font-semibold transition-colors ${
              esgotado
                ? 'cursor-not-allowed bg-surface-container text-outline'
                : 'bg-ocean-blue text-pure-white shadow-sm hover:bg-deep-navy disabled:cursor-not-allowed disabled:opacity-50'
            }`}
          >
            {esgotado ? (
              <span>Esgotado</span>
            ) : (
              <>
                <Icon nome="add_shopping_cart" className="text-[15px]" />
                <span>+ Adicionar</span>
              </>
            )}
          </button>
        </div>
      </div>
    </article>
  );
}
