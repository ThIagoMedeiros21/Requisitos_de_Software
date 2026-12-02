import { Icon } from '../../../../components/ui/Icon';
import { useToastStore } from '../../../../stores/useToastStore';
import type { PedidoDetalheDto } from '../types/store.types';
import {
  formatarDataHoraPtBr,
  formatarMoedaBrl,
  rotuloStatusEnvio,
} from '../utils/storeFormatters';

const ETAPAS_ENVIO = [
  { chave: 'CONFIRMADO', rotulo: 'Pedido Confirmado', icone: 'check_circle' },
  { chave: 'EM_PREPARACAO', rotulo: 'Em Preparação', icone: 'inventory_2' },
  { chave: 'ENVIADO', rotulo: 'Enviado', icone: 'local_shipping' },
  { chave: 'EM_TRANSITO', rotulo: 'Em Transporte', icone: 'route' },
  { chave: 'ENTREGUE', rotulo: 'Entregue', icone: 'home' },
];

function indiceEtapaEnvio(pedido: PedidoDetalheDto): number {
  const statusPedido = pedido.status.toUpperCase();
  const statusEnvio = pedido.envio.status.toUpperCase();
  if (statusPedido === 'CANCELADO' || statusPedido === 'REEMBOLSADO') {
    return -1;
  }
  if (statusEnvio === 'ENTREGUE') return 4;
  if (statusEnvio === 'EM_TRANSITO') return 3;
  // O domínio da loja chama a postagem de POSTADO (StatusEnvio); ENVIADO fica por compatibilidade.
  if (statusEnvio === 'POSTADO' || statusEnvio === 'ENVIADO') return 2;
  if (statusEnvio === 'EM_PREPARACAO') return 1;
  if (statusPedido === 'PAGO') return 1;
  return -1;
}

export function OrderTimelineCard({ pedido }: { pedido: PedidoDetalheDto }) {
  const publicar = useToastStore((s) => s.publicar);
  const indiceAtual = indiceEtapaEnvio(pedido);

  async function copiarRastreio() {
    if (!pedido.envio.codigoRastreio) {
      return;
    }
    try {
      await navigator.clipboard?.writeText(pedido.envio.codigoRastreio);
      publicar('sucesso', 'Código de rastreamento copiado!');
    } catch {
      publicar('info', `Código de rastreamento: ${pedido.envio.codigoRastreio}`);
    }
  }

  return (
    <div className="space-y-space-lg">
      <section className="space-y-4 rounded-2xl border border-ice-border bg-pure-white p-space-lg shadow-level-1">
        <div className="flex flex-wrap items-center justify-between gap-3">
          <div>
            <h2 className="font-headline-md text-headline-md text-deep-navy">
              Rastreamento do Envio
            </h2>
            <p className="font-body-sm text-xs text-text-muted">
              Status atual: <strong className="text-deep-navy">{rotuloStatusEnvio(pedido.envio.status)}</strong>{' '}
              • Prazo estimado: {pedido.frete.prazoDias}{' '}
              {pedido.frete.prazoDias === 1 ? 'dia útil' : 'dias úteis'} ({pedido.frete.modalidade})
            </p>
          </div>

          {pedido.envio.codigoRastreio ? (
            <div className="flex items-center gap-2 rounded-xl bg-sky-tint px-3 py-1.5">
              <span className="font-mono text-xs font-bold text-deep-navy">
                {pedido.envio.codigoRastreio}
              </span>
              <button
                type="button"
                aria-label="Copiar código de rastreamento"
                onClick={copiarRastreio}
                className="rounded p-1 text-ocean-blue hover:bg-pure-white"
              >
                <Icon nome="content_copy" className="text-[15px]" />
              </button>
            </div>
          ) : (
            <span className="rounded-full bg-surface-container-low px-3 py-1 font-label-sm text-xs font-semibold text-secondary">
              Aguardando postagem
            </span>
          )}
        </div>

        <ol className="grid grid-cols-1 gap-2 sm:grid-cols-5">
          {ETAPAS_ENVIO.map((etapa, idx) => {
            const concluida = indiceAtual >= idx;
            return (
              <li
                key={etapa.chave}
                className={`flex items-center gap-2 rounded-xl border p-2.5 sm:flex-col sm:text-center ${
                  concluida
                    ? 'border-ocean-blue bg-status-positive-bg/50 text-deep-navy'
                    : 'border-ice-border bg-surface-container-low/50 text-text-muted'
                }`}
              >
                <Icon
                  nome={etapa.icone}
                  preenchido={concluida}
                  className={`text-[20px] ${concluida ? 'text-ocean-blue' : 'text-outline'}`}
                />
                <span className="font-label-sm text-xs font-semibold">{etapa.rotulo}</span>
              </li>
            );
          })}
        </ol>
      </section>

      {pedido.conciliacoes.length > 0 && (
        <section className="space-y-3 rounded-2xl border border-steel-border bg-status-warning-bg p-space-md">
          <div className="flex items-center gap-2 text-status-warning-text">
            <Icon nome="receipt_long" className="text-[20px]" />
            <h3 className="font-headline-sm text-sm font-bold">
              Registros de Conciliação / Estorno ({pedido.conciliacoes.length})
            </h3>
          </div>
          <ul className="m-0 list-none space-y-2 p-0">
            {pedido.conciliacoes.map((conc) => (
              <li
                key={conc.conciliacaoId}
                className="rounded-xl border border-ice-border bg-pure-white p-3 font-body-sm text-xs"
              >
                <div className="flex flex-wrap items-center justify-between gap-2">
                  <span className="font-mono font-bold text-deep-navy">
                    {conc.conciliacaoId} • {conc.status}
                  </span>
                  <span className="text-text-muted">
                    {formatarDataHoraPtBr(conc.registradoEm)}
                  </span>
                </div>
                <p className="mt-1 text-on-surface">{conc.motivo}</p>
                <p className="mt-1 font-tabular-stat text-secondary">
                  Valor recebido: {formatarMoedaBrl(conc.valorRecebido)}
                  {conc.valorEsperado !== null
                    ? ` • Valor esperado: ${formatarMoedaBrl(conc.valorEsperado)}`
                    : ''}
                </p>
              </li>
            ))}
          </ul>
        </section>
      )}

      <section className="space-y-4 rounded-2xl border border-ice-border bg-pure-white p-space-lg shadow-level-1">
        <h2 className="font-headline-md text-headline-md text-deep-navy">Histórico do Pedido</h2>
        {pedido.eventos.length === 0 ? (
          <p className="font-body-sm text-sm text-text-muted">
            Nenhum evento registrado até o momento.
          </p>
        ) : (
          <ol className="m-0 list-none space-y-3 border-l-2 border-sky-tint pl-4">
            {pedido.eventos.map((evento, idx) => (
              <li key={`${evento.tipoEvento}-${idx}`} className="relative space-y-0.5">
                <span className="absolute top-1.5 -left-[21px] h-2.5 w-2.5 rounded-full bg-ocean-blue" />
                <div className="flex flex-wrap items-center justify-between gap-2">
                  <span className="font-headline-sm text-xs font-bold text-deep-navy">
                    {evento.tipoEvento}
                  </span>
                  <span className="font-body-sm text-[11px] text-text-muted">
                    {formatarDataHoraPtBr(evento.ocorridoEm)}
                  </span>
                </div>
                <p className="font-body-sm text-xs text-on-surface">{evento.descricao}</p>
              </li>
            ))}
          </ol>
        )}
      </section>
    </div>
  );
}
