import { Icon } from '../../../../components/ui/Icon';
import { formatarDataHoraPtBr, formatarMoedaBrl } from '../../checkout/utils/storeFormatters';
import {
  useAlertasWishlist,
  useMarcarAlertaWishlistLido,
  useVerificarAlertasWishlist,
} from '../api/wishlistQueries';
import type { ItemWishlistDto } from '../types/wishlist.types';

export interface WishlistAlertsDrawerProps {
  aberto: boolean;
  itens: ItemWishlistDto[];
  onFechar: () => void;
}

export function WishlistAlertsDrawer({ aberto, itens, onFechar }: WishlistAlertsDrawerProps) {
  const alertasQuery = useAlertasWishlist(aberto);
  const verificarAlertas = useVerificarAlertasWishlist();
  const marcarLida = useMarcarAlertaWishlistLido();

  if (!aberto) {
    return null;
  }

  const alertas = alertasQuery.data ?? [];
  const itensComMonitoramento = itens.filter(
    (item) => item.alertaPrecoAtivo || item.alertaEstoqueAtivo,
  );

  return (
    <div
      className="fixed inset-0 z-50 flex justify-end bg-deep-navy/45 backdrop-blur-xs"
      role="dialog"
      aria-modal="true"
      aria-labelledby="titulo-gaveta-alertas"
    >
      <div className="flex h-full w-full max-w-lg flex-col bg-pure-white shadow-level-3">
        <div className="flex items-start justify-between gap-3 border-b border-ice-border p-space-lg">
          <div className="space-y-1">
            <h2 id="titulo-gaveta-alertas" className="font-headline-md text-lg text-deep-navy">
              Central de Alertas da Wishlist
            </h2>
            <p className="font-body-sm text-xs text-text-muted">
              Notificações de preço-alvo atingido e reposição de estoque
            </p>
          </div>
          <button
            type="button"
            aria-label="Fechar central de alertas"
            onClick={onFechar}
            className="rounded-lg p-1.5 text-text-muted transition-colors hover:bg-surface-container-low hover:text-deep-navy"
          >
            <Icon nome="close" className="text-[20px]" />
          </button>
        </div>

        <div className="flex items-center justify-between gap-3 border-b border-ice-border bg-surface-container-low px-space-lg py-3">
          <span className="font-label-sm text-xs font-semibold text-deep-navy">
            {alertas.filter((a) => !a.lidaEm).length} não lida(s) • {alertas.length} no histórico
          </span>
          <button
            type="button"
            disabled={verificarAlertas.isPending}
            onClick={() => {
              void verificarAlertas.mutateAsync();
            }}
            className="inline-flex items-center gap-1.5 rounded-lg bg-ocean-blue px-3 py-1.5 font-label-sm text-xs font-semibold text-pure-white transition-colors hover:bg-deep-navy disabled:opacity-50"
          >
            <Icon nome="sync" className="text-[15px]" />
            <span>{verificarAlertas.isPending ? 'Verificando...' : 'Verificar Agora'}</span>
          </button>
        </div>

        <div className="flex-1 space-y-4 overflow-y-auto p-space-lg">
          <div className="rounded-xl border border-sky-tint bg-status-positive-bg p-3 font-body-sm text-xs text-status-positive-text">
            <strong>Histerese (RN011):</strong> cada alerta dispara uma única vez na transição{' '}
            <em>falso → verdadeiro</em> (preço igual/abaixo da meta ou retorno ao estoque), evitando
            notificações repetidas enquanto a condição permanecer atendida.
          </div>

          {itensComMonitoramento.length > 0 && (
            <section className="space-y-2">
              <h3 className="font-label-sm text-xs font-bold tracking-wider text-text-muted uppercase">
                Monitoramento por Item
              </h3>
              <div className="space-y-1.5">
                {itensComMonitoramento.map((item) => (
                  <div
                    key={item.itemWishlistId}
                    className="flex flex-wrap items-center justify-between gap-2 rounded-xl border border-ice-border bg-surface-container-low px-3 py-2 text-xs"
                  >
                    <div className="min-w-0">
                      <p className="truncate font-semibold text-deep-navy">
                        {item.card_name} ({item.condicaoDesejada})
                      </p>
                      <p className="text-text-muted">
                        {item.alertaPrecoAtivo && item.precoAlvo !== null
                          ? `Meta: ${formatarMoedaBrl(item.precoAlvo)}`
                          : 'Sem meta de preço'}
                        {item.alertaEstoqueAtivo ? ' • Reposição ativa' : ''}
                      </p>
                    </div>
                    <span
                      className={`rounded-full px-2 py-0.5 font-label-sm text-[11px] font-semibold ${
                        item.precoCondicaoAtendida || item.estoqueCondicaoAtendida
                          ? 'bg-status-positive-bg text-status-positive-text'
                          : 'bg-pure-white text-text-muted'
                      }`}
                    >
                      {item.precoCondicaoAtendida || item.estoqueCondicaoAtendida
                        ? 'Condição Atendida'
                        : 'Monitorando'}
                    </span>
                  </div>
                ))}
              </div>
            </section>
          )}

          <section className="space-y-2">
            <h3 className="font-label-sm text-xs font-bold tracking-wider text-text-muted uppercase">
              Notificações Disparadas
            </h3>

            {alertasQuery.isLoading ? (
              <div className="space-y-2" aria-busy="true">
                {Array.from({ length: 3 }).map((_, idx) => (
                  <div
                    key={idx}
                    className="h-20 animate-pulse rounded-xl bg-surface-container-low"
                  />
                ))}
              </div>
            ) : alertas.length === 0 ? (
              <div className="rounded-xl border border-dashed border-steel-border bg-surface-container-low p-6 text-center font-body-sm text-xs text-text-muted">
                Nenhum alerta disparado até o momento. Você será notificado assim que uma meta de
                preço ou reposição for atingida.
              </div>
            ) : (
              <div className="space-y-2.5">
                {alertas.map((alerta) => {
                  const naoLida = !alerta.lidaEm;
                  return (
                    <div
                      key={alerta.notificacaoId}
                      className={`space-y-2 rounded-xl border p-3 ${
                        naoLida
                          ? 'border-cobalt-accent/40 bg-status-positive-bg/40'
                          : 'border-ice-border bg-pure-white'
                      }`}
                    >
                      <div className="flex items-center justify-between gap-2">
                        <div className="flex items-center gap-1.5">
                          <span
                            className={`rounded-md px-2 py-0.5 font-label-sm text-[10px] font-bold uppercase ${
                              alerta.tipo === 'PRECO'
                                ? 'bg-status-positive-bg text-status-positive-text'
                                : 'bg-sky-tint text-deep-navy'
                            }`}
                          >
                            {alerta.tipo}
                          </span>
                          <span className="font-headline-sm text-xs font-semibold text-deep-navy">
                            {alerta.card_name} • {alerta.condicaoDesejada}
                          </span>
                        </div>
                        <span className="font-label-sm text-[11px] font-semibold text-text-muted">
                          {naoLida ? 'Não lida' : 'Lida'}
                        </span>
                      </div>

                      <p className="font-body-sm text-xs text-deep-navy">{alerta.mensagem}</p>

                      <div className="flex items-center justify-between gap-2 text-[11px] text-text-muted">
                        <span>{formatarDataHoraPtBr(alerta.criadoEm)}</span>
                        {naoLida && (
                          <button
                            type="button"
                            disabled={marcarLida.isPending}
                            onClick={() => {
                              void marcarLida.mutateAsync(alerta.notificacaoId);
                            }}
                            className="font-label-sm font-semibold text-ocean-blue hover:underline disabled:opacity-50"
                          >
                            Marcar como lida
                          </button>
                        )}
                      </div>
                    </div>
                  );
                })}
              </div>
            )}
          </section>
        </div>
      </div>
    </div>
  );
}
