import { useQuery } from '@tanstack/react-query';
import { Link } from 'react-router';
import { Icon } from '../../../../components/ui/Icon';
import { useStoreUiStore } from '../../../../stores/storeUiStore';
import { useToastStore } from '../../../../stores/useToastStore';
import { consultaPedidos } from '../api/storeQueries';
import type { OrdenacaoPedidos } from '../types/store.types';
import {
  classeBadgeStatusPedido,
  formatarDataHoraPtBr,
  formatarMoedaBrl,
  rotuloStatusEnvio,
  rotuloStatusPedido,
} from '../utils/storeFormatters';

const FILTROS_STATUS = [
  { valor: 'TODOS', rotulo: 'Todos' },
  { valor: 'PENDENTE', rotulo: 'Pendente' },
  { valor: 'PAGO', rotulo: 'Pago' },
  { valor: 'CANCELADO', rotulo: 'Cancelados' },
  { valor: 'REEMBOLSADO', rotulo: 'Reembolsados' },
];

export function MyOrdersPage() {
  const publicar = useToastStore((s) => s.publicar);
  const filtroStatusPedidos = useStoreUiStore((s) => s.filtroStatusPedidos);
  const termoBuscaPedidos = useStoreUiStore((s) => s.termoBuscaPedidos);
  const ordenacaoPedidos = useStoreUiStore((s) => s.ordenacaoPedidos);

  const definirFiltroStatusPedidos = useStoreUiStore((s) => s.definirFiltroStatusPedidos);
  const definirTermoBuscaPedidos = useStoreUiStore((s) => s.definirTermoBuscaPedidos);
  const definirOrdenacaoPedidos = useStoreUiStore((s) => s.definirOrdenacaoPedidos);

  const pedidosQuery = useQuery({
    ...consultaPedidos({
      status: filtroStatusPedidos,
      termo: termoBuscaPedidos,
      ordenacao: ordenacaoPedidos,
    }),
    placeholderData: (anterior) => anterior,
  });

  const pedidos = pedidosQuery.data ?? [];
  const totalComprado = pedidos
    .filter((p) => p.status === 'PAGO')
    .reduce((acc, p) => acc + p.valorTotal, 0);
  const pedidosAtivos = pedidos.filter(
    (p) => p.status === 'PENDENTE' || (p.status === 'PAGO' && p.statusEnvio !== 'ENTREGUE'),
  ).length;

  async function copiarRastreio(codigo: string) {
    try {
      await navigator.clipboard?.writeText(codigo);
      publicar('sucesso', `Código ${codigo} copiado!`);
    } catch {
      publicar('info', `Código de rastreamento: ${codigo}`);
    }
  }

  return (
    <div className="mx-auto max-w-7xl space-y-space-lg px-margin py-space-lg md:px-margin-lg">
      <nav aria-label="Breadcrumb" className="font-body-sm text-xs text-text-muted">
        <Link to="/" className="text-ocean-blue no-underline hover:underline">
          Início
        </Link>{' '}
        / <span className="font-semibold text-deep-navy">Meus Pedidos</span>
      </nav>

      <header className="grid grid-cols-1 gap-space-md rounded-2xl border border-ice-border bg-pure-white p-space-lg shadow-level-1 lg:grid-cols-12">
        <div className="space-y-1 lg:col-span-6">
          <h1 className="font-headline-xl text-headline-xl text-deep-navy">Meus Pedidos</h1>
          <p className="font-body-md text-sm text-text-muted">
            Acompanhe suas compras, pagamentos e rastreamento de entregas vinculados à sua conta.
          </p>
        </div>

        <div className="grid grid-cols-1 gap-3 sm:grid-cols-2 lg:col-span-6">
          <div className="rounded-xl border border-ice-border bg-surface-container-low/70 p-3.5">
            <span className="block font-label-sm text-[11px] font-bold tracking-wider text-secondary uppercase">
              Total Comprado
            </span>
            <p className="mt-1 font-tabular-price text-xl font-extrabold text-deep-navy">
              {formatarMoedaBrl(totalComprado)}
            </p>
          </div>
          <div className="rounded-xl border border-ice-border bg-surface-container-low/70 p-3.5">
            <span className="block font-label-sm text-[11px] font-bold tracking-wider text-secondary uppercase">
              Pedidos Ativos / Em Trânsito
            </span>
            <p className="mt-1 font-tabular-price text-xl font-extrabold text-ocean-blue">
              {pedidosAtivos}
            </p>
          </div>
        </div>
      </header>

      <section className="space-y-3 rounded-2xl border border-ice-border bg-pure-white p-space-md shadow-level-1">
        <div className="flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
          <div className="relative flex-1">
            <Icon
              nome="search"
              className="pointer-events-none absolute top-1/2 left-3 -translate-y-1/2 text-[18px] text-outline"
            />
            <input
              type="text"
              aria-label="Buscar por número do pedido ou nome da carta"
              value={termoBuscaPedidos}
              onChange={(e) => definirTermoBuscaPedidos(e.target.value)}
              placeholder="Buscar por número do pedido (#...) ou nome da carta..."
              className="w-full rounded-lg bg-surface-container-low py-2 pr-3 pl-9 font-body-sm text-sm text-deep-navy ring-1 ring-steel-border outline-none focus:bg-pure-white focus:ring-2 focus:ring-ocean-blue"
            />
          </div>

          <div className="flex items-center gap-2">
            <label
              htmlFor="ordenacao-meus-pedidos"
              className="font-label-sm text-xs font-semibold text-secondary"
            >
              Ordenar:
            </label>
            <select
              id="ordenacao-meus-pedidos"
              value={ordenacaoPedidos}
              onChange={(e) => definirOrdenacaoPedidos(e.target.value as OrdenacaoPedidos)}
              className="rounded-lg bg-surface-container-low px-3 py-2 font-body-sm text-xs font-semibold text-deep-navy ring-1 ring-steel-border outline-none focus:bg-pure-white focus:ring-2 focus:ring-ocean-blue"
            >
              <option value="RECENTES">Mais recentes</option>
              <option value="VALOR_TOTAL">Maior valor</option>
            </select>
          </div>
        </div>

        <div className="flex flex-wrap gap-2">
          {FILTROS_STATUS.map((filtro) => {
            const ativo = filtroStatusPedidos === filtro.valor;
            return (
              <button
                key={filtro.valor}
                type="button"
                aria-pressed={ativo}
                onClick={() => definirFiltroStatusPedidos(filtro.valor)}
                className={`rounded-full px-3.5 py-1 font-label-sm text-xs font-semibold transition-colors ${
                  ativo
                    ? 'bg-deep-navy text-pure-white'
                    : 'bg-surface-container-low text-secondary hover:bg-sky-tint hover:text-deep-navy'
                }`}
              >
                {filtro.rotulo}
              </button>
            );
          })}
        </div>
      </section>

      {pedidosQuery.isLoading ? (
        <div className="space-y-3">
          {Array.from({ length: 2 }).map((_, idx) => (
            <div key={idx} className="h-36 animate-pulse rounded-2xl bg-surface-container-low" />
          ))}
        </div>
      ) : pedidos.length === 0 ? (
        <section className="flex flex-col items-center justify-center gap-4 rounded-2xl border-2 border-dashed border-steel-border bg-surface-container-low/60 p-space-xxl text-center">
          <Icon nome="receipt_long" className="text-[42px] text-ocean-blue" />
          <p className="font-headline-md text-headline-md text-deep-navy">
            Você ainda não realizou nenhum pedido.
          </p>
          <Link
            to="/loja/catalogo"
            className="rounded-xl bg-ocean-blue px-5 py-2.5 font-label-md text-sm font-semibold text-pure-white no-underline hover:bg-deep-navy"
          >
            Explorar Catálogo
          </Link>
        </section>
      ) : (
        <ul className="m-0 list-none space-y-4 p-0">
          {pedidos.map((pedido) => (
            <li
              key={pedido.pedidoId}
              className="space-y-3 rounded-2xl border border-ice-border bg-pure-white p-space-md shadow-level-1"
            >
              <div className="flex flex-wrap items-center justify-between gap-2 border-b border-ice-border pb-3">
                <div className="flex flex-wrap items-center gap-2.5">
                  <span className="font-headline-sm text-base font-bold text-deep-navy">
                    Pedido #{pedido.pedidoId}
                  </span>
                  <span
                    className={`rounded-full px-2.5 py-0.5 font-label-sm text-[11px] font-bold ${classeBadgeStatusPedido(
                      pedido.status,
                    )}`}
                  >
                    {rotuloStatusPedido(pedido.status)}
                  </span>
                  <span className="rounded-full bg-surface-container-low px-2.5 py-0.5 font-label-sm text-[11px] font-semibold text-secondary">
                    {rotuloStatusEnvio(pedido.statusEnvio)}
                  </span>
                  {pedido.tipo.toUpperCase() === 'PRESENTE' && (
                    <span className="inline-flex items-center gap-1 rounded-full bg-sky-tint px-2.5 py-0.5 font-label-sm text-[11px] font-bold text-ocean-blue">
                      <Icon nome="redeem" className="text-[14px]" />
                      <span>Presente para @{pedido.destinatario}</span>
                    </span>
                  )}
                </div>

                <div className="flex flex-wrap items-center gap-2">
                  <span className="font-body-sm text-xs text-text-muted">
                    {formatarDataHoraPtBr(pedido.criadoEm)}
                  </span>
                  {pedido.codigoRastreio && (
                    <button
                      type="button"
                      onClick={() => copiarRastreio(pedido.codigoRastreio!)}
                      className="inline-flex items-center gap-1 rounded-full bg-sky-tint px-2.5 py-0.5 font-mono text-[11px] font-bold text-ocean-blue hover:bg-ocean-blue hover:text-pure-white"
                    >
                      <Icon nome="local_shipping" className="text-[14px]" />
                      <span>{pedido.codigoRastreio}</span>
                    </button>
                  )}
                </div>
              </div>

              <ul className="m-0 list-none space-y-1.5 p-0">
                {pedido.itens.map((item) => (
                  <li
                    key={item.produtoId}
                    className="flex flex-wrap items-center justify-between gap-2 font-body-sm text-xs"
                  >
                    <span className="text-deep-navy">
                      <strong>{item.quantidade}×</strong> {item.nomeProduto}
                      {item.cartaId ? ` (${item.cartaId})` : ''}
                    </span>
                    <span className="font-tabular-stat font-semibold text-secondary">
                      un: {formatarMoedaBrl(item.precoUnitario)}
                    </span>
                  </li>
                ))}
              </ul>

              <div className="flex flex-wrap items-center justify-between gap-3 border-t border-ice-border pt-3">
                <div className="flex flex-wrap items-center gap-4 font-body-sm text-xs text-text-muted">
                  <span>
                    Volume: <strong className="text-deep-navy">{pedido.quantidadeItens} itens</strong>
                  </span>
                  <span>
                    Frete: <strong className="text-deep-navy">{pedido.freteModalidade}</strong>
                  </span>
                  <span>
                    Valor Total:{' '}
                    <strong className="font-tabular-price text-base text-deep-navy">
                      {formatarMoedaBrl(pedido.valorTotal)}
                    </strong>
                  </span>
                </div>

                <div className="flex flex-wrap items-center gap-2">
                  {pedido.status === 'PENDENTE' && (
                    <Link
                      to={`/loja/checkout?pedidoId=${encodeURIComponent(pedido.pedidoId)}`}
                      className="rounded-xl bg-sky-tint px-3.5 py-2 font-label-sm text-xs font-bold text-ocean-blue no-underline hover:bg-ocean-blue hover:text-pure-white"
                    >
                      Concluir Pagamento
                    </Link>
                  )}
                  <Link
                    to={`/loja/pedidos/${encodeURIComponent(pedido.pedidoId)}`}
                    className="rounded-xl bg-ocean-blue px-4 py-2 font-label-sm text-xs font-bold text-pure-white no-underline hover:bg-deep-navy"
                  >
                    Acompanhar Pedido
                  </Link>
                </div>
              </div>
            </li>
          ))}
        </ul>
      )}
    </div>
  );
}
