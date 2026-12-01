import { useState } from 'react';
import { Icon } from '../../../../components/ui/Icon';
import { CardFallbackIllustration } from '../../../community/collection/components/CardFallbackIllustration';
import type { ItemCarrinhoDto } from '../types/store.types';
import { formatarMoedaBrl, rotuloTipoProduto } from '../utils/storeFormatters';

export function CartItemsList({
  itens,
  aoAlterarQuantidade,
  aoRemoverItem,
  mutacaoPendente = false,
  somenteLeitura = false,
}: {
  itens: ItemCarrinhoDto[];
  aoAlterarQuantidade?: (produtoId: string, novaQuantidade: number) => void;
  aoRemoverItem?: (produtoId: string) => void;
  mutacaoPendente?: boolean;
  somenteLeitura?: boolean;
}) {
  const [errosImagem, definirErrosImagem] = useState<Record<string, boolean>>({});
  const [erroLinha, definirErroLinha] = useState<{ produtoId: string; mensagem: string } | null>(
    null,
  );

  function tentarAlterar(item: ItemCarrinhoDto, novaQuantidade: number) {
    if (!Number.isInteger(novaQuantidade) || novaQuantidade <= 0) {
      definirErroLinha({
        produtoId: item.produtoId,
        mensagem: 'A quantidade do item deve ser positiva.',
      });
      return;
    }
    if (novaQuantidade > item.quantidadeDisponivel) {
      definirErroLinha({
        produtoId: item.produtoId,
        mensagem: `Quantidade indisponível. Estoque disponível: ${item.quantidadeDisponivel}.`,
      });
      return;
    }
    definirErroLinha(null);
    aoAlterarQuantidade?.(item.produtoId, novaQuantidade);
  }

  return (
    <ul className="m-0 list-none space-y-3 p-0">
      {itens.map((item) => {
        const falhouImg = Boolean(errosImagem[item.produtoId]);
        return (
          <li
            key={item.produtoId}
            className="rounded-xl border border-ice-border bg-pure-white p-3.5 shadow-level-1"
          >
            <div className="flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
              <div className="flex items-start gap-3">
                <div className="h-24 w-16 flex-shrink-0 overflow-hidden rounded-lg bg-surface-container-low">
                  {item.card_image && !falhouImg ? (
                    <img
                      src={item.card_image}
                      alt={item.nome}
                      onError={() =>
                        definirErrosImagem((prev) => ({ ...prev, [item.produtoId]: true }))
                      }
                      className="h-full w-full object-cover"
                    />
                  ) : (
                    <CardFallbackIllustration
                      codigo={item.cartaId ?? item.produtoId}
                      nome={item.nome}
                    />
                  )}
                </div>

                <div className="min-w-0 space-y-1">
                  <div className="flex flex-wrap items-center gap-1.5">
                    <span className="rounded bg-deep-navy px-2 py-0.5 font-label-sm text-[10px] font-bold text-pure-white uppercase">
                      {item.cartaId ?? rotuloTipoProduto(item.tipoProduto)}
                    </span>
                    {item.condicao && (
                      <span className="rounded bg-sky-tint px-2 py-0.5 font-label-sm text-[10px] font-semibold text-ocean-blue">
                        {item.condicao}
                      </span>
                    )}
                  </div>
                  <h4 className="font-headline-sm text-sm font-bold text-deep-navy">
                    {item.nome}
                  </h4>
                  <p className="font-body-sm text-xs text-text-muted">
                    Disponível: <strong className="font-tabular-stat">{item.quantidadeDisponivel}</strong>{' '}
                    un. • Peso unitário: <strong className="font-tabular-stat">{item.pesoGramas}g</strong>
                  </p>
                  <p className="font-body-sm text-xs text-secondary">
                    un: {formatarMoedaBrl(item.precoUnitario)}
                  </p>
                </div>
              </div>

              <div className="flex flex-wrap items-center justify-between gap-3 sm:justify-end">
                {!somenteLeitura ? (
                  <div className="flex items-center rounded-lg bg-surface-container-low ring-1 ring-steel-border">
                    <button
                      type="button"
                      disabled={mutacaoPendente}
                      aria-label={`Diminuir quantidade de ${item.nome}`}
                      onClick={() => tentarAlterar(item, item.quantidade - 1)}
                      className="flex h-8 w-8 items-center justify-center text-secondary hover:text-deep-navy disabled:opacity-40"
                    >
                      <Icon nome="remove" className="text-[16px]" />
                    </button>
                    <span
                      aria-label={`Quantidade de ${item.nome}`}
                      className="min-w-8 text-center font-tabular-stat text-sm font-bold text-deep-navy"
                    >
                      {item.quantidade}
                    </span>
                    <button
                      type="button"
                      disabled={mutacaoPendente}
                      aria-label={`Aumentar quantidade de ${item.nome}`}
                      onClick={() => tentarAlterar(item, item.quantidade + 1)}
                      className="flex h-8 w-8 items-center justify-center text-secondary hover:text-deep-navy disabled:opacity-40"
                    >
                      <Icon nome="add" className="text-[16px]" />
                    </button>
                  </div>
                ) : (
                  <span className="font-tabular-stat text-sm font-semibold text-deep-navy">
                    Qtd: {item.quantidade}
                  </span>
                )}

                <div className="text-right">
                  <span className="block font-tabular-price text-base font-bold text-deep-navy">
                    {formatarMoedaBrl(item.subtotalItem)}
                  </span>
                </div>

                {!somenteLeitura && (
                  <button
                    type="button"
                    disabled={mutacaoPendente}
                    aria-label={`Remover ${item.nome} do carrinho`}
                    onClick={() => {
                      definirErroLinha(null);
                      aoRemoverItem?.(item.produtoId);
                    }}
                    className="rounded-lg p-1.5 text-secondary transition-colors hover:bg-error-container/40 hover:text-error disabled:opacity-40"
                  >
                    <Icon nome="delete" className="text-[20px]" />
                  </button>
                )}
              </div>
            </div>

            {erroLinha && erroLinha.produtoId === item.produtoId && (
              <div
                role="alert"
                className="mt-2.5 flex items-center gap-1.5 rounded-lg bg-error-container px-3 py-1.5 font-body-sm text-xs font-semibold text-on-error-container"
              >
                <Icon nome="error" className="text-[16px]" />
                <span>{erroLinha.mensagem}</span>
              </div>
            )}
          </li>
        );
      })}
    </ul>
  );
}
