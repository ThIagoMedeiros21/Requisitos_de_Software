import { Icon } from '../../../../components/ui/Icon';
import type { MetodoPagamento, ModalidadeFrete } from '../types/store.types';
import { calcularPreviewCheckout, formatarMoedaBrl } from '../utils/storeFormatters';

export function OrderSummaryCard({
  quantidadeItens,
  subtotalProdutos,
  valorFrete,
  modalidadeFrete,
  metodoPagamento,
  aoSelecionarMetodoPagamento,
  valorDescontoServidor,
  valorTotalServidor,
  textoCta,
  aoClicarCta,
  ctaDesabilitado = false,
  ctaCarregando = false,
  exibirSeletorPagamento = true,
  exibirNotaReserva = true,
}: {
  quantidadeItens: number;
  subtotalProdutos: number;
  valorFrete: number | null;
  modalidadeFrete: ModalidadeFrete;
  metodoPagamento: MetodoPagamento;
  aoSelecionarMetodoPagamento?: (metodo: MetodoPagamento) => void;
  valorDescontoServidor?: number;
  valorTotalServidor?: number;
  textoCta: string;
  aoClicarCta: () => void;
  ctaDesabilitado?: boolean;
  ctaCarregando?: boolean;
  exibirSeletorPagamento?: boolean;
  exibirNotaReserva?: boolean;
}) {
  const freteNumerico = valorFrete ?? 0;
  const preview = calcularPreviewCheckout(subtotalProdutos, freteNumerico, metodoPagamento);
  const valorDesconto = valorDescontoServidor ?? preview.valorDesconto;
  const valorTotal = valorTotalServidor ?? preview.valorTotal;

  return (
    <aside className="space-y-4 rounded-2xl border border-ice-border bg-pure-white p-space-md shadow-level-1">
      <h2 className="border-b border-ice-border pb-3 font-headline-md text-headline-md text-deep-navy">
        Resumo do Pedido
      </h2>

      <dl className="space-y-2.5 font-body-md text-sm">
        <div className="flex items-center justify-between">
          <dt className="text-text-muted">
            Subtotal ({quantidadeItens} {quantidadeItens === 1 ? 'item' : 'itens'})
          </dt>
          <dd className="font-tabular-stat font-semibold text-deep-navy">
            {formatarMoedaBrl(subtotalProdutos)}
          </dd>
        </div>

        <div className="flex items-center justify-between">
          <dt className="text-text-muted">Frete ({modalidadeFrete})</dt>
          <dd className="font-tabular-stat font-semibold text-deep-navy">
            {valorFrete === null ? 'A calcular' : formatarMoedaBrl(freteNumerico)}
          </dd>
        </div>

        <div className="flex items-center justify-between">
          <dt className="text-text-muted">Desconto PIX (5% sobre o subtotal)</dt>
          <dd
            className={`font-tabular-stat font-semibold ${
              valorDesconto > 0 ? 'text-status-positive-text' : 'text-text-muted'
            }`}
          >
            {valorDesconto > 0 ? `- ${formatarMoedaBrl(valorDesconto)}` : formatarMoedaBrl(0)}
          </dd>
        </div>

        <div className="flex items-center justify-between border-t border-ice-border pt-3">
          <dt className="font-headline-sm text-base font-bold text-deep-navy">Total Final</dt>
          <dd className="font-tabular-price text-xl font-extrabold text-deep-navy">
            {formatarMoedaBrl(valorTotal)}
          </dd>
        </div>
      </dl>

      {exibirSeletorPagamento && (
        <fieldset className="space-y-2 border-t border-ice-border pt-3">
          <legend className="font-label-sm text-xs font-bold tracking-wider text-secondary uppercase">
            Forma de Pagamento
          </legend>
          <div className="space-y-2">
            <label
              className={`flex cursor-pointer items-center justify-between rounded-xl border p-3 transition-colors ${
                metodoPagamento === 'PIX'
                  ? 'border-2 border-ocean-blue bg-status-positive-bg/40'
                  : 'border-ice-border bg-surface-container-low/50 hover:border-ocean-blue/50'
              }`}
            >
              <div className="flex items-center gap-2">
                <input
                  type="radio"
                  name="metodo-pagamento-resumo"
                  value="PIX"
                  checked={metodoPagamento === 'PIX'}
                  onChange={() => aoSelecionarMetodoPagamento?.('PIX')}
                  className="h-4 w-4 accent-ocean-blue"
                />
                <span className="font-headline-sm text-xs font-bold text-deep-navy">
                  PIX (5% OFF no subtotal)
                </span>
              </div>
              <span className="rounded-full bg-status-positive-bg px-2 py-0.5 font-label-sm text-[10px] font-bold text-status-positive-text">
                -5%
              </span>
            </label>

            <label
              className={`flex cursor-pointer items-center justify-between rounded-xl border p-3 transition-colors ${
                metodoPagamento === 'CARTAO'
                  ? 'border-2 border-ocean-blue bg-status-positive-bg/40'
                  : 'border-ice-border bg-surface-container-low/50 hover:border-ocean-blue/50'
              }`}
            >
              <div className="flex items-center gap-2">
                <input
                  type="radio"
                  name="metodo-pagamento-resumo"
                  value="CARTAO"
                  checked={metodoPagamento === 'CARTAO'}
                  onChange={() => aoSelecionarMetodoPagamento?.('CARTAO')}
                  className="h-4 w-4 accent-ocean-blue"
                />
                <span className="font-headline-sm text-xs font-bold text-deep-navy">
                  Cartão de Crédito
                </span>
              </div>
            </label>
          </div>
        </fieldset>
      )}

      {exibirNotaReserva && (
        <div className="flex items-start gap-2 rounded-xl bg-status-positive-bg p-3 font-body-sm text-xs text-status-positive-text">
          <Icon nome="schedule" className="mt-0.5 flex-shrink-0 text-[16px]" />
          <span>
            Ao finalizar o pedido, o preço dos itens é congelado e o estoque fica reservado por{' '}
            <strong>30 minutos</strong> para conclusão do pagamento.
          </span>
        </div>
      )}

      <button
        type="button"
        disabled={ctaDesabilitado || ctaCarregando}
        onClick={aoClicarCta}
        className="w-full rounded-xl bg-ocean-blue px-4 py-3 font-label-md text-sm font-bold text-pure-white shadow-sm transition-colors hover:bg-deep-navy disabled:cursor-not-allowed disabled:opacity-50"
      >
        {ctaCarregando ? 'Processando...' : textoCta}
      </button>
    </aside>
  );
}
