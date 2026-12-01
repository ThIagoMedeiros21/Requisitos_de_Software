import { Link } from 'react-router';
import { Icon } from '../../../../components/ui/Icon';
import type { MetodoPagamento, PedidoDetalheDto } from '../types/store.types';
import { formatarDataHoraPtBr } from '../utils/storeFormatters';

export function PaymentFailureBanner({
  pedido,
  expirado,
  aoRepetirMesmoMetodo,
  aoTrocarMetodo,
  aoCancelarPedido,
  ocupado = false,
}: {
  pedido: PedidoDetalheDto;
  expirado: boolean;
  aoRepetirMesmoMetodo: () => void;
  aoTrocarMetodo: (novoMetodo: MetodoPagamento) => void;
  aoCancelarPedido?: () => void;
  ocupado?: boolean;
}) {
  const tentativaMaisRecente = pedido.tentativas[pedido.tentativas.length - 1] ?? null;
  const recusada = tentativaMaisRecente?.status === 'RECUSADA';
  const canceladoOuExpirado = pedido.status === 'CANCELADO' || expirado;

  if (!canceladoOuExpirado && !recusada) {
    return null;
  }

  const metodoAtual = (
    pedido.metodoPagamentoAtual.toUpperCase() === 'CARTAO' ? 'CARTAO' : 'PIX'
  ) as MetodoPagamento;
  const metodoAlternativo: MetodoPagamento = metodoAtual === 'PIX' ? 'CARTAO' : 'PIX';
  const rotuloAlternativo =
    metodoAlternativo === 'PIX' ? 'Trocar para PIX (5% OFF)' : 'Trocar para Cartão de Crédito';

  if (canceladoOuExpirado) {
    return (
      <section
        role="alert"
        className="space-y-4 rounded-2xl border border-error/40 bg-error-container/40 p-space-lg"
      >
        <div className="flex flex-wrap items-start justify-between gap-3">
          <div className="space-y-1">
            <span className="inline-flex items-center gap-1 rounded-full bg-error-container px-2.5 py-0.5 font-label-sm text-[11px] font-bold text-on-error-container uppercase">
              <Icon nome="cancel" className="text-[14px]" />
              <span>PEDIDO EXPIRADO / CANCELADO</span>
            </span>
            <h2 className="font-headline-lg text-headline-lg text-deep-navy">
              Prazo de Reserva Encerrado
            </h2>
            <p className="font-body-md text-sm text-on-error-container">
              O prazo de 30 minutos expirou ({formatarDataHoraPtBr(pedido.expiraEm)}) ou o pedido foi
              cancelado. Todas as reservas de estoque foram liberadas (LIBERADA) e novas
              tentativas de pagamento estão bloqueadas.
            </p>
          </div>
          <Link
            to="/loja/catalogo"
            className="inline-flex items-center gap-1.5 rounded-xl bg-deep-navy px-4 py-2.5 font-label-md text-sm font-semibold text-pure-white no-underline hover:bg-ocean-blue"
          >
            <Icon nome="storefront" className="text-[18px]" />
            <span>Voltar ao Catálogo</span>
          </Link>
        </div>
      </section>
    );
  }

  return (
    <section
      role="alert"
      className="space-y-4 rounded-2xl border border-steel-border bg-pure-white p-space-lg shadow-level-1"
    >
      <div className="flex flex-wrap items-start justify-between gap-3 rounded-xl bg-error-container/60 p-4">
        <div className="space-y-1">
          <div className="flex flex-wrap items-center gap-2">
            <span className="rounded-full bg-error px-2.5 py-0.5 font-label-sm text-[11px] font-bold text-on-error uppercase">
              PAGAMENTO NÃO CONCLUÍDO
            </span>
            <span className="font-body-sm text-xs text-on-error-container">
              Tentativa {tentativaMaisRecente?.tentativaId} recusada em{' '}
              {formatarDataHoraPtBr(tentativaMaisRecente?.finalizadoEm ?? tentativaMaisRecente?.criadoEm)}
            </span>
          </div>
          <h2 className="font-headline-lg text-headline-lg text-deep-navy">
            Falha na Tentativa de Pagamento
          </h2>
          <p className="font-body-sm text-sm text-on-error-container">
            A falha da tentativa não cancela o pedido. Seu pedido permanece{' '}
            <strong>PENDENTE</strong> e o estoque continua reservado até{' '}
            <strong>{formatarDataHoraPtBr(pedido.expiraEm)}</strong> (sem reiniciar o prazo de 30
            minutos).
          </p>
        </div>
      </div>

      <div className="grid grid-cols-1 gap-3 md:grid-cols-2">
        <div className="rounded-xl border border-ice-border bg-surface-container-low/60 p-3.5">
          <h3 className="font-headline-sm text-xs font-bold tracking-wider text-secondary uppercase">
            Diagnóstico da Transação
          </h3>
          <ul className="mt-2 space-y-1.5 font-body-sm text-xs text-deep-navy">
            <li>• Reserva mantida até {formatarDataHoraPtBr(pedido.expiraEm)}</li>
            <li>• Sem cobrança concluída na tentativa {tentativaMaisRecente?.tentativaId}</li>
          </ul>
        </div>

        <div className="rounded-xl border border-ice-border bg-surface-container-low/60 p-3.5">
          <h3 className="font-headline-sm text-xs font-bold tracking-wider text-secondary uppercase">
            O que pode ter acontecido?
          </h3>
          <ul className="mt-2 grid grid-cols-1 gap-1 font-body-sm text-xs text-text-muted sm:grid-cols-2">
            <li>1. Bloqueio preventivo</li>
            <li>2. Saldo ou limite insuficiente</li>
            <li>3. Instabilidade de rede</li>
            <li>4. Dados divergentes / tentativa invalidada</li>
          </ul>
        </div>
      </div>

      <div className="flex flex-wrap items-center gap-2.5 pt-1">
        <button
          type="button"
          disabled={ocupado}
          onClick={aoRepetirMesmoMetodo}
          className="rounded-xl bg-deep-navy px-4 py-2.5 font-label-md text-sm font-semibold text-pure-white hover:bg-ocean-blue disabled:opacity-50"
        >
          Tentar Pagamento Novamente
        </button>

        <button
          type="button"
          disabled={ocupado}
          onClick={() => aoTrocarMetodo(metodoAlternativo)}
          className="rounded-xl bg-sky-tint px-4 py-2.5 font-label-md text-sm font-semibold text-ocean-blue hover:bg-ocean-blue hover:text-pure-white disabled:opacity-50"
        >
          {rotuloAlternativo}
        </button>

        {aoCancelarPedido && (
          <button
            type="button"
            disabled={ocupado}
            onClick={aoCancelarPedido}
            className="rounded-xl border border-error/40 bg-pure-white px-4 py-2.5 font-label-md text-sm font-semibold text-error hover:bg-error-container/30 disabled:opacity-50"
          >
            Cancelar Pedido
          </button>
        )}
      </div>
    </section>
  );
}
