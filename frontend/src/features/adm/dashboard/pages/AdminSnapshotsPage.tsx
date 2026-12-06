import { useQuery } from '@tanstack/react-query';
import { useState } from 'react';
import { Link } from 'react-router';
import { Icon } from '../../../../components/ui/Icon';
import { mensagemErro } from '../../../../lib/api';
import {
  MAXIMO_SNAPSHOTS_SELECIONADOS,
  useDashboardUiStore,
} from '../../../../stores/dashboardUiStore';
import { consultaSnapshots, useAutorizacoesDashboard } from '../api/adminDashboardQueries';
import { ROTULO_CATEGORIA } from '../../catalog/types/adminCatalog.types';
import { SnapshotComparison } from '../components/SnapshotComparison';
import {
  formatarData,
  formatarDataHora,
  formatarMetrica,
  ROTULO_GRANULARIDADE,
  ROTULO_TIPO_DASHBOARD,
  ROTULO_TIPO_EVENTO,
  rotuloMetrica,
  type SnapshotDto,
  type TipoDashboard,
} from '../types/adminDashboard.types';
import { AcessoRestritoDashboard } from './AdminDashboardPage';

const TIPOS: TipoDashboard[] = ['VENDAS_RECEITA', 'CATALOGO_ESTOQUE'];

function BotaoCopiar({ texto }: { texto: string }) {
  const [copiado, definirCopiado] = useState(false);
  return (
    <button
      type="button"
      aria-label="Copiar hash"
      title="Copiar hash"
      onClick={() => {
        void navigator.clipboard?.writeText(texto);
        definirCopiado(true);
        setTimeout(() => definirCopiado(false), 1500);
      }}
      className="rounded-md p-1 text-secondary hover:bg-surface-container"
    >
      <Icon nome={copiado ? 'check' : 'content_copy'} className="text-[14px]" />
    </button>
  );
}

/** Detalhe somente leitura do snapshot (RN007): todas as métricas e o hash completo. */
function DetalheSnapshot({ snapshot, onFechar }: { snapshot: SnapshotDto; onFechar: () => void }) {
  return (
    <section
      aria-label={`Detalhe do snapshot ${snapshot.codigo}`}
      className="space-y-3 rounded-2xl border border-ice-border/60 bg-pure-white p-4 shadow-sm"
    >
      <div className="flex items-start justify-between gap-2">
        <div>
          <h2 className="font-headline-md text-headline-sm text-deep-navy">
            {snapshot.codigo} · {ROTULO_TIPO_DASHBOARD[snapshot.tipo]}
          </h2>
          <p className="font-body-sm text-body-sm text-text-muted">
            {formatarData(snapshot.inicio)} a {formatarData(snapshot.fim)} · por{' '}
            {ROTULO_GRANULARIDADE[snapshot.granularidade].toLowerCase()} · {snapshot.tabelaDestino}{' '}
            · esquema {snapshot.versaoEsquema}
          </p>
          <p className="font-body-sm text-body-sm text-secondary">
            {[
              snapshot.colecao ? `Coleção ${snapshot.colecao}` : 'Todas as coleções',
              snapshot.tipoEvento ? ROTULO_TIPO_EVENTO[snapshot.tipoEvento] : 'Todos os eventos',
              snapshot.categoria ? ROTULO_CATEGORIA[snapshot.categoria] : 'Todas as categorias',
            ].join(' · ')}
          </p>
        </div>
        <button
          type="button"
          onClick={onFechar}
          aria-label="Fechar detalhe"
          className="rounded-lg p-1.5 text-secondary hover:bg-surface-container"
        >
          <Icon nome="close" className="text-[18px]" />
        </button>
      </div>
      <dl className="grid gap-x-6 sm:grid-cols-2">
        {snapshot.metricas.map((metrica) => (
          <div
            key={metrica.nome}
            className="flex justify-between border-b border-ice-border/60 py-1.5 font-body-sm text-body-sm"
          >
            <dt className="text-secondary">{rotuloMetrica(metrica.nome)}</dt>
            <dd className="font-semibold text-on-surface">
              {formatarMetrica(metrica.nome, metrica.valor)}
            </dd>
          </div>
        ))}
      </dl>
      <p className="flex items-center gap-1 break-all font-mono text-[12px] text-secondary">
        <span className="font-sans font-semibold">Hash SHA-256:</span> <span>{snapshot.hash}</span>
        <BotaoCopiar texto={snapshot.hash} />
      </p>
    </section>
  );
}

/** Tela T-P19: "Snapshots Exportados" (T3 · adm/F004), com a comparação T-P20. */
export function AdminSnapshotsPage() {
  const ehAdmin = Boolean(useAutorizacoesDashboard()?.buscar);
  const tipo = useDashboardUiStore((estado) => estado.tipoSnapshots);
  const definirTipo = useDashboardUiStore((estado) => estado.definirTipoSnapshots);
  const selecionados = useDashboardUiStore((estado) => estado.selecionados);
  const alternarSelecao = useDashboardUiStore((estado) => estado.alternarSelecao);
  const [detalhe, definirDetalhe] = useState<string | null>(null);
  const [comparando, definirComparando] = useState<string[] | null>(null);
  const snapshots = useQuery({ ...consultaSnapshots(tipo), enabled: ehAdmin });

  if (!ehAdmin) {
    return <AcessoRestritoDashboard />;
  }

  const itens = snapshots.data ?? [];
  const escolhidos = itens.filter((s) => selecionados.includes(s.codigo));
  const mesmoTipo = escolhidos.length === 2 && escolhidos[0].tipo === escolhidos[1].tipo;
  const aberto = itens.find((s) => s.codigo === detalhe);

  return (
    <div className="mx-auto max-w-7xl space-y-space-lg px-margin py-space-lg md:px-margin-lg">
      <div className="space-y-1">
        <nav
          aria-label="Breadcrumb"
          className="flex items-center gap-1.5 font-label-sm text-label-sm text-secondary"
        >
          <Icon nome="home" className="text-[15px] text-ocean-blue" />
          <Link to="/adm/dashboard" className="text-secondary no-underline hover:text-ocean-blue">
            Dashboard
          </Link>
          <span>&gt; Snapshots</span>
        </nav>
        <h1 className="font-headline-xl text-headline-xl text-deep-navy">Snapshots Exportados</h1>
        <p className="font-body-sm text-body-sm text-text-muted">
          Registros imutáveis das métricas, com hash de integridade. Escolha até{' '}
          {MAXIMO_SNAPSHOTS_SELECIONADOS} do mesmo tipo para comparar.
        </p>
      </div>

      <div className="flex flex-wrap items-end justify-between gap-3">
        <label className="flex flex-col gap-1 font-label-sm text-label-sm text-secondary">
          Tipo
          <select
            value={tipo}
            onChange={(evento) => {
              definirTipo(evento.target.value as TipoDashboard | '');
              definirComparando(null);
            }}
            className="rounded-xl border border-steel-border bg-pure-white px-3 py-2 font-body-md text-body-sm text-deep-navy"
          >
            <option value="">Todos</option>
            {TIPOS.map((opcao) => (
              <option key={opcao} value={opcao}>
                {ROTULO_TIPO_DASHBOARD[opcao]}
              </option>
            ))}
          </select>
        </label>
        <div className="flex items-center gap-3">
          {escolhidos.length === 2 && !mesmoTipo && (
            <p className="font-body-sm text-body-sm text-status-warning-text">
              Os snapshots devem ser do mesmo tipo de dashboard.
            </p>
          )}
          <button
            type="button"
            disabled={!mesmoTipo}
            onClick={() => definirComparando(escolhidos.map((s) => s.codigo).sort())}
            className="inline-flex items-center gap-1.5 rounded-xl bg-ocean-blue px-4 py-2 font-label-md text-label-md font-semibold text-pure-white shadow-sm transition-colors hover:bg-deep-navy disabled:cursor-not-allowed disabled:opacity-50"
          >
            <Icon nome="compare_arrows" className="text-[18px]" />
            Comparar ({selecionados.length}/{MAXIMO_SNAPSHOTS_SELECIONADOS})
          </button>
        </div>
      </div>

      {comparando && (
        <SnapshotComparison codigos={comparando} onFechar={() => definirComparando(null)} />
      )}
      {aberto && <DetalheSnapshot snapshot={aberto} onFechar={() => definirDetalhe(null)} />}

      {snapshots.isError && (
        <p role="alert" className="font-label-md text-label-md text-error">
          {mensagemErro(snapshots.error)}
        </p>
      )}

      <div className="overflow-x-auto rounded-2xl border border-ice-border/60 bg-pure-white shadow-sm">
        <table className="w-full min-w-[900px] text-left font-body-sm text-body-sm">
          <thead>
            <tr className="border-b border-ice-border font-label-sm text-label-sm text-secondary">
              <th className="px-3 py-2">
                <span className="sr-only">Selecionar</span>
              </th>
              <th className="px-3 py-2 font-semibold">Código</th>
              <th className="px-3 py-2 font-semibold">Tipo</th>
              <th className="px-3 py-2 font-semibold">Período</th>
              <th className="px-3 py-2 font-semibold">Destino</th>
              <th className="px-3 py-2 text-right font-semibold">Registros</th>
              <th className="px-3 py-2 font-semibold">Exportado em</th>
              <th className="px-3 py-2 font-semibold">Por</th>
              <th className="px-3 py-2 font-semibold">Hash</th>
              <th className="px-3 py-2 font-semibold">Esquema</th>
            </tr>
          </thead>
          <tbody>
            {itens.length === 0 && (
              <tr>
                <td colSpan={10} className="px-3 py-space-lg text-center text-text-muted">
                  {snapshots.isPending ? 'Carregando…' : 'Nenhum snapshot exportado.'}
                </td>
              </tr>
            )}
            {itens.map((snapshot) => {
              const marcado = selecionados.includes(snapshot.codigo);
              const bloqueado = !marcado && selecionados.length >= MAXIMO_SNAPSHOTS_SELECIONADOS;
              return (
                <tr
                  key={snapshot.codigo}
                  className={`border-b border-ice-border/60 last:border-0 ${marcado ? 'bg-sky-tint/30' : ''}`}
                >
                  <td className="px-3 py-2">
                    <input
                      type="checkbox"
                      aria-label={`Selecionar ${snapshot.codigo}`}
                      checked={marcado}
                      disabled={bloqueado}
                      onChange={() => alternarSelecao(snapshot.codigo)}
                    />
                  </td>
                  <td className="px-3 py-2">
                    <button
                      type="button"
                      onClick={() => definirDetalhe(snapshot.codigo)}
                      className="font-semibold text-ocean-blue hover:text-deep-navy"
                    >
                      {snapshot.codigo}
                    </button>
                  </td>
                  <td className="px-3 py-2">{ROTULO_TIPO_DASHBOARD[snapshot.tipo]}</td>
                  <td className="px-3 py-2 whitespace-nowrap">
                    {formatarData(snapshot.inicio)} a {formatarData(snapshot.fim)}
                  </td>
                  <td className="px-3 py-2 font-mono text-[12px]">{snapshot.tabelaDestino}</td>
                  <td className="px-3 py-2 text-right">{snapshot.totalRegistros}</td>
                  <td className="px-3 py-2 whitespace-nowrap">
                    {formatarDataHora(snapshot.exportadoEm)}
                  </td>
                  <td className="px-3 py-2">{snapshot.exportadoPor}</td>
                  <td className="px-3 py-2">
                    <span
                      className="inline-flex items-center gap-0.5 font-mono text-[12px]"
                      title={snapshot.hash}
                    >
                      {snapshot.hash.slice(0, 10)}…
                      <BotaoCopiar texto={snapshot.hash} />
                    </span>
                  </td>
                  <td className="px-3 py-2">{snapshot.versaoEsquema}</td>
                </tr>
              );
            })}
          </tbody>
        </table>
      </div>
    </div>
  );
}
