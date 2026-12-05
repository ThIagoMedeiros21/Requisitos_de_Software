import { useState } from 'react';
import { Icon } from '../../../../components/ui/Icon';
import { CardFallbackIllustration } from '../../../community/collection/components/CardFallbackIllustration';
import { formatarMoedaBrl } from '../../checkout/utils/storeFormatters';
import type { ItemWishlistDto } from '../types/wishlist.types';

export interface WishlistCardItemProps {
  item: ItemWishlistDto;
  recemAdicionado?: boolean;
  podeAlterar: boolean;
  podeExcluir: boolean;
  podeIncluirCarrinho: boolean;
  removendo?: boolean;
  atualizandoAlerta?: boolean;
  adicionandoCarrinho?: boolean;
  onEditar: (item: ItemWishlistDto) => void;
  onExcluir: (item: ItemWishlistDto) => void;
  onAlternarAlertaEstoque: (item: ItemWishlistDto) => void;
  onAdicionarAoCarrinho: (item: ItemWishlistDto) => void;
}

export function WishlistCardItem({
  item,
  recemAdicionado = false,
  podeAlterar,
  podeExcluir,
  podeIncluirCarrinho,
  removendo = false,
  atualizandoAlerta = false,
  adicionandoCarrinho = false,
  onEditar,
  onExcluir,
  onAlternarAlertaEstoque,
  onAdicionarAoCarrinho,
}: WishlistCardItemProps) {
  const [imagemFalhou, definirImagemFalhou] = useState(false);

  const totalPresentes = item.quantidadeReservada + item.quantidadeAdquirida;
  const podeComprar = item.disponivel && Boolean(item.produtoSugeridoId);

  return (
    <article
      className={`flex flex-col justify-between gap-3 rounded-2xl border bg-pure-white p-space-md shadow-level-1 transition-shadow hover:shadow-level-2 ${
        recemAdicionado ? 'border-cobalt-accent ring-2 ring-cobalt-accent/35' : 'border-ice-border'
      }`}
    >
      <div className="space-y-3">
        <div className="flex items-start gap-3">
          <div className="relative aspect-[2.5/3.5] w-20 flex-shrink-0 overflow-hidden rounded-lg bg-deep-navy">
            {item.card_image && !imagemFalhou ? (
              <img
                src={item.card_image}
                alt={item.card_name}
                onError={() => definirImagemFalhou(true)}
                className={`h-full w-full object-cover ${
                  !item.disponivel ? 'opacity-65 grayscale-[35%]' : ''
                }`}
              />
            ) : (
              <CardFallbackIllustration codigo={item.card_set_id} nome={item.card_name} />
            )}
            <span className="absolute top-1.5 left-1.5 rounded bg-deep-navy/95 px-1.5 py-0.5 font-label-sm text-[10px] font-bold text-pure-white uppercase">
              {item.rarity}
            </span>
          </div>

          <div className="min-w-0 flex-1 space-y-1">
            <div className="flex items-start justify-between gap-2">
              <div className="min-w-0">
                {recemAdicionado && (
                  <span className="mb-1 inline-block rounded-full bg-cobalt-accent px-2 py-0.5 font-label-sm text-[10px] font-bold tracking-wide text-pure-white uppercase">
                    RECÉM-ADICIONADO
                  </span>
                )}
                <h2 className="truncate font-headline-sm text-base font-semibold text-deep-navy">
                  {item.card_name}
                </h2>
                <p className="font-body-sm text-xs text-text-muted">
                  {item.card_set_id} • {item.condicaoDesejada}
                </p>
              </div>

              <div className="flex flex-shrink-0 items-center gap-1">
                {podeAlterar && (
                  <button
                    type="button"
                    aria-label={`Editar ${item.card_name}`}
                    onClick={() => onEditar(item)}
                    className="rounded-lg p-1.5 font-label-sm text-xs font-semibold text-ocean-blue transition-colors hover:bg-surface-container-low"
                  >
                    <Icon nome="edit" className="text-[16px]" />
                  </button>
                )}
                {podeExcluir && (
                  <button
                    type="button"
                    aria-label={`Remover ${item.card_name}`}
                    disabled={removendo}
                    onClick={() => onExcluir(item)}
                    className="rounded-lg p-1.5 text-text-muted transition-colors hover:bg-error-container hover:text-error disabled:opacity-50"
                  >
                    <Icon nome="delete" className="text-[16px]" />
                  </button>
                )}
              </div>
            </div>

            {item.disponivel && item.menorPrecoCompativel !== null ? (
              <div className="space-y-0.5 pt-1">
                <p className="flex items-center gap-1 font-label-sm text-xs font-semibold text-status-positive-text">
                  <span aria-hidden="true">●</span>
                  <span>
                    Em Estoque ({item.quantidadeLojasDisponiveis}{' '}
                    {item.quantidadeLojasDisponiveis === 1 ? 'loja' : 'lojas'})
                  </span>
                </p>
                <p className="font-tabular-price text-lg font-bold text-deep-navy">
                  {formatarMoedaBrl(item.menorPrecoCompativel)}
                </p>
              </div>
            ) : (
              <div className="space-y-0.5 pt-1">
                <p className="flex items-center gap-1 font-label-sm text-xs font-semibold text-error">
                  <span aria-hidden="true">●</span>
                  <span>Esgotado / Indisponível para Compra</span>
                </p>
                <p className="font-body-sm text-xs text-text-muted">
                  <span className="font-tabular-stat text-deep-navy">
                    {formatarMoedaBrl(item.market_price)}
                  </span>{' '}
                  <span>(Preço Médio Ref.)</span>
                </p>
              </div>
            )}
          </div>
        </div>

        <div className="flex flex-wrap gap-1.5">
          <span className="rounded-lg bg-surface-container-low px-2.5 py-1 font-tabular-stat text-[11px] text-deep-navy">
            Desejado: {item.quantidadeDesejada}
          </span>
          <span className="rounded-lg bg-surface-container-low px-2.5 py-1 font-tabular-stat text-[11px] text-deep-navy">
            Restante: {item.quantidadeRestante}
          </span>
          <span className="rounded-lg bg-surface-container-low px-2.5 py-1 font-tabular-stat text-[11px] text-text-muted">
            Reservado/Adquirido: {totalPresentes}
          </span>
        </div>

        {item.quantidadePossuidaColecao > 0 && (
          <div
            role="note"
            className="flex items-start gap-2 rounded-xl border border-sky-tint bg-status-positive-bg px-3 py-2 font-body-sm text-xs text-status-positive-text"
          >
            <Icon nome="style" className="mt-0.5 flex-shrink-0 text-[15px]" />
            <span>
              {item.avisoPosseColecao ??
                `Você já possui ${item.quantidadePossuidaColecao} exemplar(es) desta carta na sua coleção pessoal.`}
            </span>
          </div>
        )}
      </div>

      <div className="space-y-2 border-t border-ice-border pt-3">
        <div className="flex items-center justify-between gap-2 rounded-lg bg-surface-container-low px-3 py-2 text-xs">
          {item.alertaPrecoAtivo && item.precoAlvo !== null ? (
            <>
              <div className="flex min-w-0 flex-wrap items-center gap-1.5 text-ocean-blue">
                <Icon nome="notifications_active" className="flex-shrink-0 text-[15px]" />
                <span className="truncate font-semibold">
                  Alerta: Ativo (Meta: {formatarMoedaBrl(item.precoAlvo)})
                </span>
                <span className="rounded bg-pure-white px-1.5 py-0.5 font-label-sm text-[10px] font-semibold text-deep-navy">
                  {item.precoCondicaoAtendida ? 'Condição Atendida' : 'Monitorando'}
                </span>
              </div>
              {podeAlterar && (
                <button
                  type="button"
                  onClick={() => onEditar(item)}
                  className="flex-shrink-0 font-label-sm text-xs font-semibold text-ocean-blue hover:underline"
                >
                  Editar
                </button>
              )}
            </>
          ) : (
            <>
              <div className="flex items-center gap-1.5 text-text-muted">
                <Icon nome="notifications_off" className="text-[15px]" />
                <span>Alerta de Preço Desativado</span>
              </div>
              {podeAlterar && (
                <button
                  type="button"
                  onClick={() => onEditar(item)}
                  className="flex-shrink-0 font-label-sm text-xs font-semibold text-ocean-blue hover:underline"
                >
                  Ativar
                </button>
              )}
            </>
          )}
        </div>

        {!item.disponivel && podeAlterar && (
          <button
            type="button"
            disabled={atualizandoAlerta}
            onClick={() => onAlternarAlertaEstoque(item)}
            className={`flex w-full items-center justify-between rounded-lg border px-3 py-2 font-label-sm text-xs font-semibold transition-colors disabled:opacity-50 ${
              item.alertaEstoqueAtivo
                ? 'border-sky-tint bg-status-positive-bg text-status-positive-text'
                : 'border-ice-border bg-surface-container-low text-deep-navy hover:bg-sky-tint'
            }`}
          >
            <span className="inline-flex items-center gap-1.5">
              <Icon
                nome={item.alertaEstoqueAtivo ? 'notifications_active' : 'notification_add'}
                className="text-[15px]"
              />
              <span>
                {item.alertaEstoqueAtivo ? 'Alerta de Reposição Ativo' : 'Avise-me quando chegar'}
              </span>
            </span>
            <span className="text-[10px] uppercase">
              {item.alertaEstoqueAtivo
                ? item.estoqueCondicaoAtendida
                  ? 'Condição Atendida'
                  : 'Monitorando'
                : 'Desativado'}
            </span>
          </button>
        )}

        {podeComprar ? (
          <button
            type="button"
            disabled={!podeIncluirCarrinho || adicionandoCarrinho}
            onClick={() => onAdicionarAoCarrinho(item)}
            className="inline-flex w-full items-center justify-center gap-2 rounded-xl bg-ocean-blue px-4 py-2.5 font-label-md text-sm font-semibold text-pure-white transition-colors hover:bg-deep-navy disabled:cursor-not-allowed disabled:opacity-50"
          >
            <Icon nome="shopping_bag" className="text-[18px]" />
            <span>{adicionandoCarrinho ? 'Adicionando...' : 'Adicionar ao Carrinho'}</span>
          </button>
        ) : (
          <button
            type="button"
            disabled
            className="inline-flex w-full cursor-not-allowed items-center justify-center gap-2 rounded-xl bg-surface-container px-4 py-2.5 font-label-md text-sm font-semibold text-outline"
          >
            <Icon nome="block" className="text-[17px]" />
            <span>Indisponível para Compra</span>
          </button>
        )}
      </div>
    </article>
  );
}
