import { useEffect, useState } from 'react';
import { Icon } from '../../../../components/ui/Icon';
import { useToastStore } from '../../../../stores/useToastStore';
import {
  useConfirmarPagamento,
  useIniciarTentativaPagamento,
  useRecusarPagamento,
} from '../api/storeQueries';
import type { MetodoPagamento, PedidoDetalheDto } from '../types/store.types';
import {
  calcularPreviewCheckout,
  formatarContagemRegressiva,
  formatarMoedaBrl,
} from '../utils/storeFormatters';

export function PaymentMethodPanel({
  pedido,
  aoVoltarEntrega,
}: {
  pedido: PedidoDetalheDto;
  aoVoltarEntrega?: () => void;
}) {
  const publicar = useToastStore((s) => s.publicar);
  const [agoraMs, definirAgoraMs] = useState(() => Date.now());

  const iniciarTentativa = useIniciarTentativaPagamento(pedido.pedidoId);
  const confirmarPagamento = useConfirmarPagamento(pedido.pedidoId);
  const recusarPagamento = useRecusarPagamento(pedido.pedidoId);

  useEffect(() => {
    const id = window.setInterval(() => {
      definirAgoraMs(Date.now());
    }, 1000);
    return () => window.clearInterval(id);
  }, []);

  const contagem = formatarContagemRegressiva(pedido.expiraEm, agoraMs);
  const metodoAtual = (
    pedido.metodoPagamentoAtual.toUpperCase() === 'CARTAO' ? 'CARTAO' : 'PIX'
  ) as MetodoPagamento;

  const previewPix = calcularPreviewCheckout(pedido.subtotalProdutos, pedido.valorFrete, 'PIX');
  const previewCartao = calcularPreviewCheckout(
    pedido.subtotalProdutos,
    pedido.valorFrete,
    'CARTAO',
  );

  const codigoPixCopiaCola = `00020126580014BR.GOV.BCB.PIX0136tcghub-loja-${pedido.pedidoId}5204000053039865406${pedido.valorTotal.toFixed(2)}5802BR5913TCGHUB MARKET6009SAO PAULO62070503***6304ABCD`;
  const ocupado =
    iniciarTentativa.isPending ||
    confirmarPagamento.isPending ||
    recusarPagamento.isPending;

  const bloqueadoPorStatusOuPrazo = pedido.status !== 'PENDENTE' || contagem.expirado;

  function aoTrocarMetodo(novoMetodo: MetodoPagamento) {
    if (novoMetodo === metodoAtual || bloqueadoPorStatusOuPrazo || ocupado) {
      return;
    }
    iniciarTentativa.mutate({ metodo: novoMetodo });
  }

  function aoConfirmar() {
    if (bloqueadoPorStatusOuPrazo || ocupado) {
      return;
    }
    confirmarPagamento.mutate({
      tentativaId: pedido.tentativaVigenteId ?? undefined,
      metodo: metodoAtual,
      valor: pedido.valorTotal,
      referenciaExterna: `GW-${pedido.pedidoId}-${pedido.tentativaVigenteId ?? 'VIGENTE'}`,
    });
  }

  function aoSimularRecusa() {
    if (!pedido.tentativaVigenteId || bloqueadoPorStatusOuPrazo || ocupado) {
      return;
    }
    recusarPagamento.mutate({
      tentativaId: pedido.tentativaVigenteId,
      motivo: 'Recusa simulada pelo cliente durante checkout',
    });
  }

  async function copiarCodigoPix() {
    try {
      await navigator.clipboard?.writeText(codigoPixCopiaCola);
      publicar('sucesso', 'Código PIX Copia e Cola copiado!');
    } catch {
      publicar('info', 'Copie o código PIX diretamente do campo.');
    }
  }

  return (
    <div className="space-y-4 rounded-2xl border border-ice-border bg-pure-white p-space-lg shadow-level-1">
      <div className="flex flex-wrap items-center justify-between gap-3 border-b border-ice-border pb-4">
        <div>
          <h2 className="font-headline-lg text-headline-lg text-deep-navy">Forma de Pagamento</h2>
          <p className="font-body-sm text-body-sm text-text-muted">
            Selecione o método de pagamento para concluir seu pedido dentro do prazo da reserva.
          </p>
        </div>

        <div
          aria-label="Prazo restante da reserva"
          className={`inline-flex items-center gap-1.5 rounded-xl px-3.5 py-2 font-tabular-stat text-sm font-bold ${
            contagem.expirado
              ? 'bg-error-container text-on-error-container'
              : 'bg-status-warning-bg text-status-warning-text'
          }`}
        >
          <Icon nome="timer" className="text-[18px]" />
          <span>{contagem.expirado ? 'Prazo expirado' : `Expira em ${contagem.texto}`}</span>
        </div>
      </div>

      <div className="space-y-3">
        <label
          className={`block cursor-pointer rounded-xl border p-4 transition-colors ${
            metodoAtual === 'PIX'
              ? 'border-2 border-ocean-blue bg-status-positive-bg/30'
              : 'border-ice-border bg-surface-container-low/40 hover:border-ocean-blue/50'
          }`}
        >
          <div className="flex flex-wrap items-center justify-between gap-2">
            <div className="flex items-center gap-3">
              <input
                type="radio"
                name="metodo-pagamento-checkout"
                value="PIX"
                checked={metodoAtual === 'PIX'}
                disabled={bloqueadoPorStatusOuPrazo || ocupado}
                onChange={() => aoTrocarMetodo('PIX')}
                className="h-4 w-4 accent-ocean-blue"
              />
              <div>
                <div className="flex flex-wrap items-center gap-2">
                  <span className="font-headline-sm text-sm font-bold text-deep-navy">
                    PIX Instantâneo
                  </span>
                  <span className="rounded-full bg-status-positive-bg px-2.5 py-0.5 font-label-sm text-[11px] font-bold text-status-positive-text">
                    5% OFF no subtotal
                  </span>
                  <span className="rounded-full bg-sky-tint px-2 py-0.5 font-label-sm text-[11px] font-semibold text-ocean-blue">
                    Aprovação imediata
                  </span>
                </div>
                <p className="mt-0.5 font-body-sm text-xs text-text-muted">
                  Desconto de 5% aplicado exclusivamente sobre o subtotal dos produtos (frete
                  integral).
                </p>
              </div>
            </div>
            <span className="font-tabular-price text-base font-bold text-deep-navy">
              {formatarMoedaBrl(
                metodoAtual === 'PIX' ? pedido.valorTotal : previewPix.valorTotal,
              )}
            </span>
          </div>

          {metodoAtual === 'PIX' && (
            <div className="mt-4 space-y-3 rounded-xl border border-ice-border bg-pure-white p-3.5">
              <div className="flex flex-col gap-3 sm:flex-row sm:items-center">
                <div
                  aria-label="QR Code PIX"
                  className="flex h-24 w-24 flex-shrink-0 flex-col items-center justify-center rounded-lg border border-steel-border bg-surface-container-low text-deep-navy"
                >
                  <Icon nome="qr_code_2" className="text-[48px] text-ocean-blue" />
                  <span className="font-label-sm text-[10px] font-bold">QR PIX</span>
                </div>
                <div className="flex-1 space-y-1.5">
                  <span className="block font-label-sm text-[11px] font-bold tracking-wider text-secondary uppercase">
                    Código PIX Copia e Cola
                  </span>
                  <div className="flex items-center gap-2">
                    <input
                      type="text"
                      readOnly
                      aria-label="Código PIX Copia e Cola"
                      value={codigoPixCopiaCola}
                      className="w-full rounded-lg bg-surface-container-low px-2.5 py-1.5 font-mono text-xs text-deep-navy ring-1 ring-ice-border"
                    />
                    <button
                      type="button"
                      onClick={copiarCodigoPix}
                      className="inline-flex flex-shrink-0 items-center gap-1 rounded-lg bg-sky-tint px-3 py-1.5 font-label-sm text-xs font-semibold text-ocean-blue hover:bg-ocean-blue hover:text-pure-white"
                    >
                      <Icon nome="content_copy" className="text-[14px]" />
                      <span>Copiar</span>
                    </button>
                  </div>
                </div>
              </div>
            </div>
          )}
        </label>

        <label
          className={`block cursor-pointer rounded-xl border p-4 transition-colors ${
            metodoAtual === 'CARTAO'
              ? 'border-2 border-ocean-blue bg-status-positive-bg/30'
              : 'border-ice-border bg-surface-container-low/40 hover:border-ocean-blue/50'
          }`}
        >
          <div className="flex flex-wrap items-center justify-between gap-2">
            <div className="flex items-center gap-3">
              <input
                type="radio"
                name="metodo-pagamento-checkout"
                value="CARTAO"
                checked={metodoAtual === 'CARTAO'}
                disabled={bloqueadoPorStatusOuPrazo || ocupado}
                onChange={() => aoTrocarMetodo('CARTAO')}
                className="h-4 w-4 accent-ocean-blue"
              />
              <div>
                <span className="block font-headline-sm text-sm font-bold text-deep-navy">
                  Cartão de Crédito
                </span>
                <p className="mt-0.5 font-body-sm text-xs text-text-muted">
                  Valor integral sem desconto (subtotal + frete).
                </p>
              </div>
            </div>
            <span className="font-tabular-price text-base font-bold text-deep-navy">
              {formatarMoedaBrl(
                metodoAtual === 'CARTAO' ? pedido.valorTotal : previewCartao.valorTotal,
              )}
            </span>
          </div>
        </label>
      </div>

      {pedido.tentativas.length > 0 && (
        <div className="space-y-2 rounded-xl border border-ice-border bg-surface-container-low/50 p-3">
          <span className="block font-label-sm text-[11px] font-bold tracking-wider text-secondary uppercase">
            Tentativas de Pagamento ({pedido.tentativas.length})
          </span>
          <ul className="m-0 list-none space-y-1.5 p-0">
            {pedido.tentativas.map((t) => (
              <li
                key={t.tentativaId}
                className="flex flex-wrap items-center justify-between gap-2 rounded-lg bg-pure-white px-3 py-1.5 font-body-sm text-xs"
              >
                <span className="font-mono font-semibold text-deep-navy">
                  {t.tentativaId} • {t.metodo} • {formatarMoedaBrl(t.valor)}
                </span>
                <span
                  className={`rounded-full px-2 py-0.5 font-label-sm text-[10px] font-bold ${
                    t.status === 'APROVADA'
                      ? 'bg-status-positive-bg text-status-positive-text'
                      : t.status === 'RECUSADA'
                        ? 'bg-error-container text-on-error-container'
                        : t.status === 'INVALIDADA'
                          ? 'bg-surface-container text-outline'
                          : 'bg-status-warning-bg text-status-warning-text'
                  }`}
                >
                  {t.status}
                </span>
              </li>
            ))}
          </ul>
        </div>
      )}

      <div className="flex flex-wrap items-center justify-between gap-3 border-t border-ice-border pt-4">
        <div className="flex flex-wrap items-center gap-2">
          {aoVoltarEntrega && (
            <button
              type="button"
              onClick={aoVoltarEntrega}
              className="rounded-lg bg-surface-container-low px-3.5 py-2 font-label-sm text-xs font-semibold text-secondary hover:bg-surface-container hover:text-deep-navy"
            >
              ← Voltar para Entrega
            </button>
          )}
          {pedido.tentativaVigenteId && !bloqueadoPorStatusOuPrazo && (
            <button
              type="button"
              disabled={ocupado}
              onClick={aoSimularRecusa}
              className="rounded-lg border border-error/40 bg-pure-white px-3.5 py-2 font-label-sm text-xs font-semibold text-error hover:bg-error-container/30 disabled:opacity-50"
            >
              Simular Recusa de Pagamento
            </button>
          )}
        </div>

        <button
          type="button"
          disabled={bloqueadoPorStatusOuPrazo || ocupado}
          onClick={aoConfirmar}
          className="inline-flex items-center gap-1.5 rounded-xl bg-ocean-blue px-5 py-2.5 font-label-md text-sm font-bold text-pure-white shadow-sm transition-colors hover:bg-deep-navy disabled:cursor-not-allowed disabled:opacity-50"
        >
          <Icon nome="verified" className="text-[18px]" />
          <span>
            {confirmarPagamento.isPending
              ? 'Confirmando...'
              : 'Confirmar Pagamento & Concluir Pedido'}
          </span>
        </button>
      </div>
    </div>
  );
}
