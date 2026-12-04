import { useQuery } from '@tanstack/react-query';
import type { ReactNode } from 'react';
import { Link } from 'react-router';
import { Icon } from '../../../../components/ui/Icon';
import { mensagemErro } from '../../../../lib/api';
import { useDashboardUiStore } from '../../../../stores/dashboardUiStore';
import {
  consultaOpcoes,
  consultaPainel,
  useAutorizacoesDashboard,
} from '../api/adminDashboardQueries';
import { CategoryShareChart } from '../components/CategoryShareChart';
import { CollectionSalesChart } from '../components/CollectionSalesChart';
import { DashboardFilterBar } from '../components/DashboardFilterBar';
import { DashboardResultBanner } from '../components/DashboardResultBanner';
import { ExportSnapshotModal } from '../components/ExportSnapshotModal';
import { KpiCard } from '../components/KpiCard';
import { PriceHistoryChart } from '../components/PriceHistoryChart';
import { ProductRankingTable } from '../components/ProductRankingTable';
import { RevenueChart } from '../components/RevenueChart';
import {
  formatarData,
  formatarPercentual,
  formatarReal,
  periodoInvalido,
} from '../types/adminDashboard.types';

export function AcessoRestritoDashboard() {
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
          <h1 className="font-headline-md text-headline-md text-deep-navy">
            Acesso restrito a administradores
          </h1>
          <p className="font-body-md text-body-md text-text-muted">
            Apenas usuários com autorização <strong>ADMINISTRADOR</strong> podem consultar o
            dashboard de vendas e exportar snapshots (RN009).
          </p>
          <Link
            to="/"
            className="inline-flex items-center gap-1 font-label-md text-label-md font-semibold text-ocean-blue no-underline hover:text-deep-navy"
          >
            <Icon nome="arrow_back" className="text-[18px]" />
            <span>Voltar para a loja</span>
          </Link>
        </div>
      </div>
    </div>
  );
}

function Cartao({
  titulo,
  subtitulo,
  children,
}: {
  titulo: string;
  subtitulo?: string;
  children: ReactNode;
}) {
  return (
    <section
      aria-label={titulo}
      className="space-y-3 rounded-2xl border border-ice-border/60 bg-pure-white p-4 shadow-sm"
    >
      <div>
        <h2 className="font-headline-md text-headline-sm text-deep-navy">{titulo}</h2>
        {subtitulo && <p className="font-body-sm text-body-sm text-text-muted">{subtitulo}</p>}
      </div>
      {children}
    </section>
  );
}

/** Tela T-P16: "Dashboard de Vendas" (T3 · adm/F004). */
export function AdminDashboardPage() {
  const autorizacoes = useAutorizacoesDashboard();
  const ehAdmin = Boolean(autorizacoes?.buscar);
  const filtros = useDashboardUiStore((estado) => estado.filtros);
  const granularidade = useDashboardUiStore((estado) => estado.granularidade);
  const modalAberto = useDashboardUiStore((estado) => estado.modalExportarAberto);
  const abrirExportar = useDashboardUiStore((estado) => estado.abrirExportar);
  const invalido = periodoInvalido(filtros);

  const opcoes = useQuery({ ...consultaOpcoes(), enabled: ehAdmin });
  const painel = useQuery({
    ...consultaPainel(filtros, granularidade),
    enabled: ehAdmin && !invalido,
  });

  if (!ehAdmin) {
    return <AcessoRestritoDashboard />;
  }

  const dados = painel.data;

  return (
    <div className="mx-auto max-w-7xl space-y-space-lg px-margin py-space-lg md:px-margin-lg">
      <div className="flex flex-wrap items-end justify-between gap-space-md">
        <div className="space-y-1">
          <nav
            aria-label="Breadcrumb"
            className="flex items-center gap-1.5 font-label-sm text-label-sm text-secondary"
          >
            <Icon nome="home" className="text-[15px] text-ocean-blue" />
            <span>Início &gt; Administração &gt; Dashboard</span>
          </nav>
          <h1 className="font-headline-xl text-headline-xl text-deep-navy">Dashboard de Vendas</h1>
          <p className="font-body-sm text-body-sm text-text-muted">
            {dados
              ? `${formatarData(dados.inicio)} a ${formatarData(dados.fim)} · comparado a ${formatarData(dados.inicioAnterior)} a ${formatarData(dados.fimAnterior)}`
              : 'Receita, pedidos e produtos do período'}
          </p>
        </div>
        <div className="flex flex-wrap gap-2">
          <Link
            to="/adm/dashboard/snapshots"
            className="inline-flex items-center gap-1.5 rounded-xl px-4 py-2 font-label-md text-label-md font-semibold text-ocean-blue no-underline ring-1 ring-ice-border hover:bg-surface-container-low"
          >
            <Icon nome="inventory_2" className="text-[18px]" />
            Snapshots exportados
          </Link>
          {autorizacoes?.exportar && (
            <button
              type="button"
              onClick={abrirExportar}
              disabled={invalido}
              className="inline-flex items-center gap-1.5 rounded-xl bg-ocean-blue px-4 py-2 font-label-md text-label-md font-semibold text-pure-white shadow-sm transition-colors hover:bg-deep-navy disabled:cursor-not-allowed disabled:opacity-50"
            >
              <Icon nome="cloud_upload" className="text-[18px]" />
              Exportar snapshot
            </button>
          )}
        </div>
      </div>

      <DashboardResultBanner />
      <DashboardFilterBar opcoes={opcoes.data} />

      {painel.isError && !invalido && (
        <p
          role="alert"
          className="rounded-xl border border-status-critical-text/30 bg-status-critical-bg px-4 py-3 font-label-md text-label-md font-semibold text-status-critical-text"
        >
          {mensagemErro(painel.error)}
        </p>
      )}

      {dados && (
        <div
          className={`space-y-space-lg transition-opacity ${painel.isPlaceholderData ? 'opacity-60' : ''}`}
        >
          <div className="grid gap-3 sm:grid-cols-2 lg:grid-cols-4">
            <KpiCard
              rotulo="Receita líquida"
              icone="payments"
              destaque
              valor={formatarReal(dados.receitaLiquida)}
              variacao={dados.variacaoReceitaLiquida}
              detalhe={`antes: ${formatarReal(dados.receitaLiquidaAnterior)}`}
            />
            <KpiCard
              rotulo="Ticket médio"
              icone="receipt_long"
              valor={formatarReal(dados.ticketMedio)}
              detalhe={`${dados.pedidosPagos} pedidos pagos · ${dados.unidadesVendidas} unidades`}
            />
            <KpiCard
              rotulo="Taxa de falha"
              icone="credit_card_off"
              valor={formatarPercentual(dados.taxaFalha.percentual)}
              detalhe={`${dados.taxaFalha.ocorrencias} de ${dados.taxaFalha.total} pedidos`}
            />
            <KpiCard
              rotulo="Taxa de reembolso"
              icone="currency_exchange"
              valor={formatarPercentual(dados.taxaReembolso.percentual)}
              detalhe={`${dados.taxaReembolso.ocorrencias} de ${dados.taxaReembolso.total} pedidos`}
            />
          </div>

          <Cartao
            titulo="Receita líquida"
            subtitulo={`Por ${granularidade === 'DIA' ? 'dia' : 'semana'}, comparada ao período anterior de mesma duração`}
          >
            <RevenueChart serie={dados.serie} granularidade={dados.granularidade} />
          </Cartao>

          <Cartao
            titulo="Ranking de produtos"
            subtitulo="Unidades vendidas e crescimento sobre o período anterior"
          >
            <ProductRankingTable ranking={dados.ranking} />
          </Cartao>

          <div className="grid gap-space-lg lg:grid-cols-2">
            <Cartao titulo="Receita por coleção">
              <CollectionSalesChart colecoes={dados.colecoes} />
            </Cartao>
            <Cartao
              titulo="Distribuição por categoria"
              subtitulo="Participação na receita líquida, somando 100%"
            >
              <CategoryShareChart categorias={dados.categorias} />
            </Cartao>
          </div>

          <Cartao titulo="Histórico de preço" subtitulo="Alterações de preço do produto no período">
            <PriceHistoryChart produtos={opcoes.data?.produtos ?? []} />
          </Cartao>
        </div>
      )}

      {!dados && painel.isPending && !invalido && (
        <p className="py-space-xl text-center font-body-md text-body-md text-text-muted">
          Carregando o dashboard…
        </p>
      )}

      {modalAberto && <ExportSnapshotModal />}
    </div>
  );
}
