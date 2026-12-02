import { useQuery } from '@tanstack/react-query';
import { Icon } from '../../../../components/ui/Icon';
import { consultaCarteira } from '../api/adminOrdersQueries';
import { formatarDataHora, formatarReal } from '../types/adminOrders.types';

/** Cartão "Carteira do vendedor" da tela T-P09 (RN007). */
export function SellerWalletCard() {
  const carteira = useQuery(consultaCarteira());
  const dados = carteira.data;
  return (
    <section
      aria-label="Carteira do vendedor"
      className="rounded-2xl border border-ice-border/60 bg-pure-white p-4 shadow-sm"
    >
      <div className="flex items-start gap-3">
        <span className="flex h-10 w-10 flex-shrink-0 items-center justify-center rounded-xl bg-sky-tint text-ocean-blue">
          <Icon nome="account_balance_wallet" className="text-[22px]" />
        </span>
        <div>
          <p className="font-label-sm text-label-sm text-secondary">Carteira do vendedor</p>
          <p className="font-headline-md text-headline-md text-deep-navy" data-testid="saldo-carteira">
            {dados ? formatarReal(dados.saldo) : '—'}
          </p>
          <p className="font-body-sm text-[11px] text-text-muted">Créditos na entrega e débitos de reembolso</p>
        </div>
      </div>
      {dados && dados.lancamentos.length > 0 && (
        <ul className="mt-3 space-y-1 border-t border-ice-border pt-2">
          {dados.lancamentos.slice(0, 4).map((lancamento) => (
            <li
              key={`${lancamento.tipo}-${lancamento.pedido}`}
              className="flex items-center justify-between font-body-sm text-[12px]"
            >
              <span className="text-text-muted">
                {lancamento.pedido} · {formatarDataHora(lancamento.ocorridoEm)}
              </span>
              <strong
                className={lancamento.tipo === 'CREDITO_ENTREGA' ? 'text-status-positive-text' : 'text-status-critical-text'}
              >
                {lancamento.tipo === 'CREDITO_ENTREGA' ? '+' : ''}
                {formatarReal(lancamento.valor)}
              </strong>
            </li>
          ))}
        </ul>
      )}
    </section>
  );
}
