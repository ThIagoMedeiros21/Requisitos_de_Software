import { useQuery } from '@tanstack/react-query';
import { Icon } from '../../../../components/ui/Icon';
import { useCatalogUiStore } from '../../../../stores/catalogUiStore';
import {
  consultaAjustesEstoque,
  consultaHistoricoPrecos,
  consultaProduto,
} from '../api/adminCatalogQueries';
import { formatarReal, ROTULO_AJUSTE, ROTULO_MOTIVO } from '../types/adminCatalog.types';

const formatarData = (iso: string) =>
  new Date(iso).toLocaleString('pt-BR', { dateStyle: 'short', timeStyle: 'short' });

/** "Auditar Log": ajustes de estoque (RN006/RN007) e histórico de preços (RN003), mais recentes primeiro. */
export function StockAuditLogModal() {
  const produtoId = useCatalogUiStore((estado) => estado.produtoAuditoriaId);
  const fechar = useCatalogUiStore((estado) => estado.fecharAuditoria);
  const habilitado = Boolean(produtoId);
  const produto = useQuery({ ...consultaProduto(produtoId ?? ''), enabled: habilitado });
  const ajustes = useQuery({ ...consultaAjustesEstoque(produtoId ?? ''), enabled: habilitado });
  const precos = useQuery({ ...consultaHistoricoPrecos(produtoId ?? ''), enabled: habilitado });

  if (!produtoId) {
    return null;
  }

  return (
    <div
      role="dialog"
      aria-modal="true"
      aria-labelledby="titulo-auditoria"
      className="fixed inset-0 z-[60] flex items-center justify-center overflow-y-auto bg-deep-navy/60 p-4 backdrop-blur-sm"
    >
      <div className="my-auto w-full max-w-3xl overflow-hidden rounded-2xl border border-ice-border bg-pure-white shadow-level-4">
        <div className="flex items-start justify-between gap-2 border-b border-ice-border px-space-lg py-space-md">
          <div>
            <h2 id="titulo-auditoria" className="font-headline-md text-headline-sm text-deep-navy">
              Log de auditoria
            </h2>
            <p className="font-body-sm text-body-sm text-text-muted">
              {produto.data ? `${produto.data.nome} · SKU ${produto.data.sku}` : 'Carregando...'}
            </p>
          </div>
          <button
            type="button"
            onClick={fechar}
            aria-label="Fechar log de auditoria"
            className="rounded-lg p-1.5 text-secondary hover:bg-surface-container"
          >
            <Icon nome="close" className="text-[20px]" />
          </button>
        </div>

        <div className="max-h-[70vh] space-y-space-md overflow-y-auto px-space-lg py-space-md">
          <section aria-labelledby="titulo-ajustes">
            <h3 id="titulo-ajustes" className="mb-2 font-label-md text-label-md font-semibold text-deep-navy">
              Ajustes de estoque
            </h3>
            <table className="w-full text-left font-body-sm text-[12px]">
              <thead className="text-secondary uppercase">
                <tr>
                  <th className="py-1.5">Código</th>
                  <th>Tipo</th>
                  <th>Quantidade</th>
                  <th>Motivo / pedido</th>
                  <th>Responsável</th>
                  <th>Data</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-ice-border text-deep-navy">
                {(ajustes.data ?? []).map((ajuste) => (
                  <tr key={ajuste.codigoAuditoria}>
                    <td className="py-1.5 font-mono">{ajuste.codigoAuditoria}</td>
                    <td>{ROTULO_AJUSTE[ajuste.tipo]}</td>
                    <td>
                      {ajuste.quantidadeAnterior} → {ajuste.quantidadeNova}
                    </td>
                    <td>
                      {ajuste.motivo
                        ? ROTULO_MOTIVO[ajuste.motivo]
                        : ajuste.pedidoReferencia
                          ? `Pedido ${ajuste.pedidoReferencia}`
                          : '—'}
                    </td>
                    <td>{ajuste.administrador ?? 'Sistema'}</td>
                    <td>{formatarData(ajuste.data)}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </section>

          <section aria-labelledby="titulo-precos">
            <h3 id="titulo-precos" className="mb-2 font-label-md text-label-md font-semibold text-deep-navy">
              Histórico de preços
            </h3>
            {(precos.data ?? []).length === 0 ? (
              <p className="font-body-sm text-body-sm text-text-muted">Nenhuma alteração de preço registrada.</p>
            ) : (
              <ul className="divide-y divide-ice-border font-body-sm text-[12px] text-deep-navy">
                {(precos.data ?? []).map((registro) => (
                  <li key={`${registro.data}-${registro.precoNovo}`} className="flex justify-between py-1.5">
                    <span>
                      {formatarReal(registro.precoAnterior)} → <strong>{formatarReal(registro.precoNovo)}</strong>
                    </span>
                    <span className="text-secondary">
                      {registro.administrador} · {formatarData(registro.data)}
                    </span>
                  </li>
                ))}
              </ul>
            )}
          </section>
        </div>
      </div>
    </div>
  );
}
