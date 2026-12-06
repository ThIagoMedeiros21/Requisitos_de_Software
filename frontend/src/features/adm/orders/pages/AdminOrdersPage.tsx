import { useQuery } from '@tanstack/react-query';
import { useState } from 'react';
import { Link } from 'react-router';
import { Icon } from '../../../../components/ui/Icon';
import { useOrdersUiStore } from '../../../../stores/ordersUiStore';
import { useAutenticacao } from '../../../auth/api/authApi';
import { consultaPedidos } from '../api/adminOrdersQueries';
import { OrdersResultBanner, PrioridadeBadge, StatusBadge } from '../components/OrderUi';
import { SellerWalletCard } from '../components/SellerWalletCard';
import {
  type AbaPedidos,
  CLASSE_STATUS,
  formatarDataHora,
  formatarReal,
  type PedidoAdmAutorizacoes,
  ROTULO_PAGAMENTO,
  ROTULO_STATUS,
  STATUS_OUTROS,
  type StatusPedidoAdm,
} from '../types/adminOrders.types';

const ABAS: { aba: AbaPedidos; rotulo: string; status: StatusPedidoAdm[] }[] = [
  { aba: 'PAGO', rotulo: 'Pagos', status: ['PAGO'] },
  { aba: 'ENVIADO', rotulo: 'Enviados', status: ['ENVIADO'] },
  { aba: 'ENTREGUE', rotulo: 'Entregues', status: ['ENTREGUE'] },
  { aba: 'REEMBOLSADO', rotulo: 'Reembolsados', status: ['REEMBOLSADO'] },
  { aba: 'OUTROS', rotulo: 'Outros', status: STATUS_OUTROS },
];

export function AcessoRestritoPedidos() {
  return (
    <div className="mx-auto max-w-3xl px-margin py-space-xxl">
      <div
        role="alert"
        className="flex items-start gap-space-md rounded-2xl border border-ice-border bg-pure-white p-space-xl shadow-sm"
      >
        <span className="flex h-12 w-12 flex-shrink-0 items-center justify-center rounded-xl bg-error-container text-error">
          <Icon nome="lock" className="text-[26px]" />
        </span>
        <div className="space-y-2">
          <h1 className="font-headline-md text-headline-md text-deep-navy">Acesso restrito a administradores</h1>
          <p className="font-body-md text-body-md text-text-muted">
            Apenas usuários com autorização <strong>ADMINISTRADOR</strong> podem gerenciar pedidos, envios e
            reembolsos (RN009).
          </p>
          <Link
            to="/pedidos"
            className="inline-flex items-center gap-1 font-label-md text-label-md font-semibold text-ocean-blue no-underline hover:text-deep-navy"
          >
            <Icon nome="arrow_back" className="text-[18px]" />
            <span>Ir para os meus pedidos</span>
          </Link>
        </div>
      </div>
    </div>
  );
}

/** Tela T-P09: "Gestão de Pedidos" (T2 · adm/F003). */
export function AdminOrdersPage() {
  const { autorizacoesDe } = useAutenticacao();
  const ehAdmin = Boolean(autorizacoesDe<PedidoAdmAutorizacoes>('pedidoAdm')?.buscar);
  const filtros = useOrdersUiStore((estado) => estado.filtros);
  const definirAba = useOrdersUiStore((estado) => estado.definirAba);
  const definirStatusOutros = useOrdersUiStore((estado) => estado.definirStatusOutros);
  const definirPeriodo = useOrdersUiStore((estado) => estado.definirPeriodo);
  const definirTermo = useOrdersUiStore((estado) => estado.definirTermo);
  const irParaPagina = useOrdersUiStore((estado) => estado.irParaPagina);
  const limparFiltros = useOrdersUiStore((estado) => estado.limparFiltros);
  const [termo, definirTermoLocal] = useState(filtros.termo);

  const pedidos = useQuery({ ...consultaPedidos(filtros), enabled: ehAdmin });

  if (!ehAdmin) {
    return <AcessoRestritoPedidos />;
  }

  const dados = pedidos.data;
  const contagem = dados?.contagemPorStatus;
  const itens = dados?.itens ?? [];
  const totalPaginas = Math.max(1, Math.ceil((dados?.total ?? 0) / filtros.tamanho));
  const quantidade = (status: StatusPedidoAdm[]) => status.reduce((soma, s) => soma + (contagem?.[s] ?? 0), 0);

  return (
    <div className="mx-auto max-w-7xl space-y-space-lg px-margin py-space-lg md:px-margin-lg">
      <div className="grid gap-space-md lg:grid-cols-[1fr_340px] lg:items-start">
        <div className="space-y-1">
          <nav aria-label="Breadcrumb" className="flex items-center gap-1.5 font-label-sm text-label-sm text-secondary">
            <Icon nome="home" className="text-[15px] text-ocean-blue" />
            <span>Início &gt; Loja &gt; Pedidos</span>
          </nav>
          <h1 className="font-headline-xl text-headline-xl text-deep-navy">Gestão de Pedidos</h1>
          <p className="font-body-sm text-body-sm text-text-muted">Status, envios e reembolsos</p>
        </div>
        <SellerWalletCard />
      </div>

      <OrdersResultBanner />

      <div role="tablist" aria-label="Status dos pedidos" className="flex flex-wrap gap-2">
        {ABAS.map(({ aba, rotulo, status }) => {
          const ativa = filtros.aba === aba;
          return (
            <button
              key={aba}
              type="button"
              role="tab"
              aria-selected={ativa}
              onClick={() => definirAba(aba)}
              className={`inline-flex items-center gap-2 rounded-xl px-4 py-2 font-label-md text-label-md font-semibold transition-colors ${
                ativa ? 'bg-ocean-blue text-pure-white shadow-sm' : 'bg-pure-white text-secondary ring-1 ring-ice-border hover:bg-surface-container-low'
              }`}
            >
              <span>{rotulo}</span>
              <span
                className={`rounded-full px-2 py-0.5 text-[11px] ${ativa ? 'bg-pure-white/20' : 'bg-surface-container'}`}
              >
                {quantidade(status)}
              </span>
            </button>
          );
        })}
      </div>

      {filtros.aba === 'OUTROS' && (
        <div className="flex flex-wrap gap-2" aria-label="Status de outros pedidos">
          {STATUS_OUTROS.map((status) => (
            <button
              key={status}
              type="button"
              aria-pressed={filtros.statusOutros === status}
              onClick={() => definirStatusOutros(status)}
              className={`rounded-full px-3 py-1 font-label-sm text-[12px] font-semibold ${
                filtros.statusOutros === status ? `${CLASSE_STATUS[status]} ring-2 ring-ocean-blue/40` : 'bg-pure-white text-secondary ring-1 ring-ice-border'
              }`}
            >
              {ROTULO_STATUS[status]} ({contagem?.[status] ?? 0})
            </button>
          ))}
        </div>
      )}

      <form
        className="flex flex-col gap-3 rounded-2xl border border-ice-border/60 bg-pure-white p-4 shadow-sm md:flex-row md:items-end"
        onSubmit={(evento) => {
          evento.preventDefault();
          definirTermo(termo);
        }}
      >
        <label className="flex-1 space-y-1">
          <span className="font-label-sm text-label-sm text-secondary">Buscar</span>
          <input
            type="search"
            value={termo}
            onChange={(evento) => definirTermoLocal(evento.target.value)}
            placeholder="Número do pedido, nome ou e-mail do cliente"
            className="w-full rounded-xl border border-steel-border px-3 py-2 font-body-md text-body-sm"
          />
        </label>
        <label className="space-y-1">
          <span className="font-label-sm text-label-sm text-secondary">De</span>
          <input
            type="date"
            aria-label="Período de"
            value={filtros.inicio}
            onChange={(evento) => definirPeriodo(evento.target.value, filtros.fim)}
            className="w-full rounded-xl border border-steel-border px-3 py-2 font-body-md text-body-sm"
          />
        </label>
        <label className="space-y-1">
          <span className="font-label-sm text-label-sm text-secondary">Até</span>
          <input
            type="date"
            aria-label="Período até"
            value={filtros.fim}
            min={filtros.inicio || undefined}
            onChange={(evento) => definirPeriodo(filtros.inicio, evento.target.value)}
            className="w-full rounded-xl border border-steel-border px-3 py-2 font-body-md text-body-sm"
          />
        </label>
        <div className="flex gap-2">
          <button
            type="submit"
            className="inline-flex items-center gap-1 rounded-xl bg-ocean-blue px-4 py-2 font-label-md text-label-md font-semibold text-pure-white hover:bg-deep-navy"
          >
            <Icon nome="search" className="text-[18px]" />
            Buscar
          </button>
          <button
            type="button"
            onClick={() => {
              definirTermoLocal('');
              limparFiltros();
            }}
            className="rounded-xl px-3 py-2 font-label-md text-label-md text-secondary hover:bg-surface-container"
          >
            Limpar
          </button>
        </div>
      </form>

      <section className="overflow-hidden rounded-2xl border border-ice-border/60 bg-pure-white shadow-sm">
        {pedidos.isLoading ? (
          <div className="space-y-2 p-6" role="status" aria-label="Carregando pedidos">
            {[0, 1, 2].map((i) => (
              <div key={i} className="h-12 animate-pulse rounded-lg bg-surface-container-low" />
            ))}
          </div>
        ) : itens.length === 0 ? (
          <div className="p-space-xl text-center font-body-md text-body-md text-text-muted">
            Nenhum pedido encontrado para os filtros selecionados.
          </div>
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full text-left">
              <thead className="bg-surface-container-low font-label-sm text-label-sm text-secondary">
                <tr>
                  <th className="px-4 py-3">Pedido</th>
                  <th className="px-4 py-3">Cliente</th>
                  <th className="px-4 py-3">Criado em</th>
                  <th className="px-4 py-3">Total</th>
                  <th className="px-4 py-3">Pagamento</th>
                  <th className="px-4 py-3">Status</th>
                  <th className="px-4 py-3">Prioridade</th>
                  <th className="px-4 py-3 text-right">Ações</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-ice-border font-body-sm text-body-sm text-deep-navy">
                {itens.map((item) => (
                  <tr key={item.numero} className={item.prioridade === 'ALTA' ? 'bg-status-critical-bg/30' : undefined}>
                    <td className="px-4 py-3 font-semibold">{item.numero}</td>
                    <td className="px-4 py-3">
                      <p>{item.cliente}</p>
                      <p className="text-[12px] text-text-muted">{item.email}</p>
                    </td>
                    <td className="px-4 py-3">{formatarDataHora(item.criadoEm)}</td>
                    <td className="px-4 py-3 font-semibold">{formatarReal(item.total)}</td>
                    <td className="px-4 py-3">{ROTULO_PAGAMENTO[item.statusPagamento]}</td>
                    <td className="px-4 py-3">
                      <StatusBadge status={item.status} />
                    </td>
                    <td className="px-4 py-3">
                      <PrioridadeBadge prioridade={item.prioridade} />
                    </td>
                    <td className="px-4 py-3 text-right">
                      <Link
                        to={`/adm/pedidos/${encodeURIComponent(item.numero)}`}
                        className="inline-flex items-center gap-1 rounded-lg px-3 py-1.5 font-label-sm text-label-sm font-semibold text-ocean-blue no-underline hover:bg-sky-tint/40"
                      >
                        <Icon nome="visibility" className="text-[16px]" />
                        Detalhes
                      </Link>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
        <div className="flex items-center justify-between border-t border-ice-border px-4 py-3 font-body-sm text-body-sm text-secondary">
          <span>
            {dados?.total ?? 0} pedido(s) · página {filtros.pagina + 1} de {totalPaginas}
          </span>
          <div className="flex gap-2">
            <button
              type="button"
              disabled={filtros.pagina === 0}
              onClick={() => irParaPagina(filtros.pagina - 1)}
              className="rounded-lg border border-steel-border px-3 py-1 font-label-sm text-label-sm disabled:opacity-40"
            >
              Anterior
            </button>
            <button
              type="button"
              disabled={filtros.pagina + 1 >= totalPaginas}
              onClick={() => irParaPagina(filtros.pagina + 1)}
              className="rounded-lg border border-steel-border px-3 py-1 font-label-sm text-label-sm disabled:opacity-40"
            >
              Próxima
            </button>
          </div>
        </div>
      </section>
    </div>
  );
}
