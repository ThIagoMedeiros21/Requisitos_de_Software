import { useQuery } from '@tanstack/react-query';
import { Fragment } from 'react';
import { Link } from 'react-router';
import { Icon } from '../../../../components/ui/Icon';
import { useAviseMeUiStore } from '../../../../stores/aviseMeUiStore';
import { ReservaStatus } from '../../../aviseme/components/ReservaStatus';
import { formatarDataHora } from '../../../aviseme/types/aviseMe.types';
import { ROTULO_VISIBILIDADE } from '../../catalog/types/adminCatalog.types';
import { KpiCard } from '../../dashboard/components/KpiCard';
import {
  consultaFila,
  consultaFilas,
  consultaLote,
  consultaLotes,
  consultaPainelAviseMe,
  useAutorizacoesAviseMeAdm,
} from '../api/adminAviseMeQueries';
import {
  ICONE_CANAL,
  ROTULO_CANAL,
  ROTULO_LEITURA,
  ROTULO_ORIGEM,
} from '../types/adminAviseMe.types';

const formatarPercentual = (valor: string) => `${valor.replace('.', ',')}%`;

const CLASSE_CELULA = 'px-3 py-2.5 font-body-sm text-body-sm text-deep-navy';
const CLASSE_CABECALHO =
  'px-3 py-2 text-left font-label-sm text-label-sm font-semibold text-secondary';

function AcessoRestritoAviseMe() {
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
            Apenas usuários com autorização <strong>ADMINISTRADOR</strong> podem acompanhar as filas,
            os disparos e a conversão do Avise-me (RN007).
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

/** Fila de um produto, em ordem de inscrição (RN002). */
function FilaExpandida({ sku }: { sku: string }) {
  const { data: fila } = useQuery(consultaFila(sku));
  if (!fila) return <p className="px-3 py-2 text-secondary">Carregando fila...</p>;
  if (fila.length === 0) return <p className="px-3 py-2 text-secondary">Fila vazia.</p>;
  return (
    <ol aria-label={`Fila de ${sku}`} className="space-y-1 px-3 py-2">
      {fila.map((aviso) => (
        <li key={aviso.cliente} className="flex items-center gap-2 font-body-sm text-body-sm">
          <span className="flex h-6 w-6 items-center justify-center rounded-full bg-sky-tint font-label-sm text-[11px] font-bold text-ocean-blue">
            {aviso.posicao}
          </span>
          <span className="font-semibold text-deep-navy">{aviso.cliente}</span>
          <span className="text-secondary">desde {formatarDataHora(aviso.inscritoEm)}</span>
        </li>
      ))}
    </ol>
  );
}

function TabelaFilas() {
  const { data: filas } = useQuery(consultaFilas());
  const filaAberta = useAviseMeUiStore((estado) => estado.filaAberta);
  const alternarFila = useAviseMeUiStore((estado) => estado.alternarFila);

  if (!filas) return <p className="text-secondary">Carregando filas...</p>;
  if (filas.length === 0) {
    return <p className="text-secondary">Nenhum produto com clientes aguardando.</p>;
  }
  return (
    <table className="w-full">
      <thead className="bg-surface-container-low">
        <tr>
          <th className={CLASSE_CABECALHO}>Produto</th>
          <th className={CLASSE_CABECALHO}>Estoque</th>
          <th className={CLASSE_CABECALHO}>Visibilidade</th>
          <th className={CLASSE_CABECALHO}>Inscritos</th>
          <th className={CLASSE_CABECALHO}>
            <span className="sr-only">Ações</span>
          </th>
        </tr>
      </thead>
      <tbody className="divide-y divide-ice-border">
        {filas.map((fila) => (
          <Fragment key={fila.sku}>
            <tr>
              <td className={CLASSE_CELULA}>
                <p className="font-semibold">{fila.nome}</p>
                <p className="text-[11px] text-secondary">{fila.sku}</p>
              </td>
              <td className={CLASSE_CELULA}>{fila.estoque}</td>
              <td className={CLASSE_CELULA}>
                {ROTULO_VISIBILIDADE[fila.visibilidade]}
                {!fila.aviseMeHabilitado && (
                  <span className="ml-1 text-[11px] text-status-warning-text">(aviso desabilitado)</span>
                )}
              </td>
              <td className={CLASSE_CELULA}>{fila.inscritos}</td>
              <td className={CLASSE_CELULA}>
                <button
                  type="button"
                  aria-expanded={filaAberta === fila.sku}
                  onClick={() => alternarFila(fila.sku)}
                  className="inline-flex items-center gap-1 font-label-sm text-label-sm font-semibold text-ocean-blue hover:underline"
                >
                  <Icon
                    nome={filaAberta === fila.sku ? 'expand_less' : 'expand_more'}
                    className="text-[16px]"
                  />
                  {filaAberta === fila.sku ? 'Ocultar fila' : 'Ver fila'}
                </button>
              </td>
            </tr>
            {filaAberta === fila.sku && (
              <tr>
                <td colSpan={5} className="bg-surface-container-low/50">
                  <FilaExpandida sku={fila.sku} />
                </td>
              </tr>
            )}
          </Fragment>
        ))}
      </tbody>
    </table>
  );
}

/** Notificações e envios por canal de um lote (RN003 e RN006). */
function DetalheLote({ id }: { id: number }) {
  const { data } = useQuery(consultaLote(id));
  const fechar = useAviseMeUiStore((estado) => estado.fecharLote);
  if (!data) return null;
  return (
    <section
      aria-label={`Lote ${id}`}
      className="space-y-3 rounded-2xl border border-ocean-blue/30 bg-pure-white p-space-md shadow-sm"
    >
      <div className="flex items-center justify-between">
        <h3 className="font-headline-sm text-headline-sm text-deep-navy">
          Lote #{data.lote.id} · {data.lote.produtoNome}
        </h3>
        <button
          type="button"
          aria-label="Fechar detalhe do lote"
          onClick={fechar}
          className="rounded-lg p-1.5 text-secondary hover:bg-surface-container-low"
        >
          <Icon nome="close" className="text-[18px]" />
        </button>
      </div>
      {data.notificacoes.length === 0 ? (
        <p className="text-secondary">Nenhum cliente foi avisado neste lote.</p>
      ) : (
        <ul className="divide-y divide-ice-border">
          {data.notificacoes.map((n) => (
            <li key={n.id} className="space-y-1.5 py-2.5">
              <div className="flex flex-wrap items-center gap-2">
                <span className="font-semibold text-deep-navy">{n.cliente}</span>
                <span className="text-[12px] text-secondary">{ROTULO_LEITURA[n.leitura]}</span>
                <ReservaStatus status={n.reservaStatus} expiraEm={n.reservaExpiraEm} />
                {n.convertidaEm && (
                  <span className="inline-flex items-center gap-1 rounded-full bg-status-positive-bg px-2.5 py-0.5 font-label-sm text-[11px] font-semibold text-status-positive-text">
                    <Icon nome="verified" className="text-[14px]" />
                    Convertida em {formatarDataHora(n.convertidaEm)}
                  </span>
                )}
              </div>
              <ul className="flex flex-wrap gap-2" aria-label={`Envios para ${n.cliente}`}>
                {n.envios.map((envio) => (
                  <li
                    key={envio.canal}
                    title={envio.destino}
                    className="inline-flex items-center gap-1 rounded-lg bg-surface-container-low px-2 py-1 font-label-sm text-[11px] text-deep-navy"
                  >
                    <Icon nome={ICONE_CANAL[envio.canal]} className="text-[14px] text-ocean-blue" />
                    {ROTULO_CANAL[envio.canal]}
                  </li>
                ))}
              </ul>
            </li>
          ))}
        </ul>
      )}
    </section>
  );
}

function TabelaLotes() {
  const { data: lotes } = useQuery(consultaLotes());
  const loteAberto = useAviseMeUiStore((estado) => estado.loteAberto);
  const abrirLote = useAviseMeUiStore((estado) => estado.abrirLote);

  if (!lotes) return <p className="text-secondary">Carregando lotes...</p>;
  if (lotes.length === 0) return <p className="text-secondary">Nenhum disparo realizado ainda.</p>;
  return (
    <div className="space-y-space-md">
      <table className="w-full">
        <thead className="bg-surface-container-low">
          <tr>
            <th className={CLASSE_CABECALHO}>Produto</th>
            <th className={CLASSE_CABECALHO}>Origem</th>
            <th className={CLASSE_CABECALHO}>Reposta</th>
            <th className={CLASSE_CABECALHO}>Atendidos</th>
            <th className={CLASSE_CABECALHO}>Restantes</th>
            <th className={CLASSE_CABECALHO}>Data</th>
            <th className={CLASSE_CABECALHO}>
              <span className="sr-only">Ações</span>
            </th>
          </tr>
        </thead>
        <tbody className="divide-y divide-ice-border">
          {lotes.map((lote) => (
            <tr key={lote.id}>
              <td className={CLASSE_CELULA}>{lote.produtoNome}</td>
              <td className={CLASSE_CELULA}>{ROTULO_ORIGEM[lote.origem]}</td>
              <td className={CLASSE_CELULA}>{lote.quantidadeReposta}</td>
              <td className={CLASSE_CELULA}>{lote.atendidos}</td>
              <td className={CLASSE_CELULA}>{lote.restantesNaFila}</td>
              <td className={CLASSE_CELULA}>{formatarDataHora(lote.disparadoEm)}</td>
              <td className={CLASSE_CELULA}>
                <button
                  type="button"
                  onClick={() => abrirLote(lote.id)}
                  className="font-label-sm text-label-sm font-semibold text-ocean-blue hover:underline"
                >
                  Detalhes
                </button>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
      {loteAberto !== null && <DetalheLote id={loteAberto} />}
    </div>
  );
}

/** Tela T-P24: "Avise-me" do administrador (T4 · adm/F005). */
export function AdminAviseMePage() {
  const autorizacoes = useAutorizacoesAviseMeAdm();
  const ehAdmin = Boolean(autorizacoes?.buscar);
  const aba = useAviseMeUiStore((estado) => estado.aba);
  const definirAba = useAviseMeUiStore((estado) => estado.definirAba);
  const periodo = useAviseMeUiStore((estado) => estado.periodo);
  const definirPeriodo = useAviseMeUiStore((estado) => estado.definirPeriodo);
  const limparPeriodo = useAviseMeUiStore((estado) => estado.limparPeriodo);
  const periodoInvalido = Boolean(periodo.inicio && periodo.fim && periodo.fim < periodo.inicio);
  const painel = useQuery({ ...consultaPainelAviseMe(periodo), enabled: ehAdmin && !periodoInvalido });

  if (!ehAdmin) {
    return <AcessoRestritoAviseMe />;
  }

  const dados = painel.data;
  const classeAba = (ativa: boolean) =>
    `rounded-lg px-4 py-2 font-label-md text-label-md font-semibold transition-colors ${
      ativa ? 'bg-ocean-blue text-pure-white' : 'text-secondary hover:bg-surface-container-low'
    }`;

  return (
    <div className="mx-auto max-w-7xl space-y-space-lg px-margin py-space-lg md:px-margin-lg">
      <div className="space-y-1">
        <nav
          aria-label="Breadcrumb"
          className="flex items-center gap-1.5 font-label-sm text-label-sm text-secondary"
        >
          <Icon nome="home" className="text-[15px] text-ocean-blue" />
          <span>Início &gt; Administração &gt; Avise-me</span>
        </nav>
        <h1 className="font-headline-xl text-headline-xl text-deep-navy">Avise-me</h1>
        <p className="font-body-sm text-body-sm text-text-muted">
          Filas de espera, disparos de reposição e conversão em compra
        </p>
      </div>

      <section
        aria-label="Período da conversão"
        className="flex flex-wrap items-end gap-space-md rounded-2xl border border-ice-border bg-pure-white p-space-md"
      >
        <label className="space-y-1 font-label-sm text-label-sm text-secondary">
          <span className="block">Notificações de</span>
          <input
            type="date"
            aria-label="Início do período"
            value={periodo.inicio}
            onChange={(e) => definirPeriodo('inicio', e.target.value)}
            className="rounded-lg bg-surface-container-low px-3 py-1.5 text-deep-navy ring-1 ring-steel-border"
          />
        </label>
        <label className="space-y-1 font-label-sm text-label-sm text-secondary">
          <span className="block">até</span>
          <input
            type="date"
            aria-label="Fim do período"
            value={periodo.fim}
            onChange={(e) => definirPeriodo('fim', e.target.value)}
            className="rounded-lg bg-surface-container-low px-3 py-1.5 text-deep-navy ring-1 ring-steel-border"
          />
        </label>
        <button
          type="button"
          onClick={limparPeriodo}
          className="rounded-lg px-3 py-1.5 font-label-sm text-label-sm font-semibold text-ocean-blue hover:bg-surface-container-low"
        >
          Todo o período
        </button>
        {periodoInvalido && (
          <p role="alert" className="font-body-sm text-[12px] text-error">
            A data final não pode ser anterior à data inicial.
          </p>
        )}
      </section>

      <div className="grid grid-cols-2 gap-space-md md:grid-cols-5">
        <KpiCard icone="hourglass_top" rotulo="Aguardando na fila" valor={String(dados?.aguardando ?? '—')} />
        <KpiCard icone="inventory_2" rotulo="Produtos com fila" valor={String(dados?.produtosComFila ?? '—')} />
        <KpiCard icone="send" rotulo="Notificações enviadas" valor={String(dados?.enviadas ?? '—')} />
        <KpiCard icone="shopping_bag" rotulo="Convertidas em compra" valor={String(dados?.convertidas ?? '—')} />
        <KpiCard
          icone="trending_up"
          rotulo="Taxa de conversão"
          valor={dados ? formatarPercentual(dados.taxaConversao) : '—'}
          detalhe="Compra paga em até 24 h"
          destaque
        />
      </div>

      <section className="space-y-space-md rounded-2xl border border-ice-border bg-pure-white p-space-md shadow-sm">
        <div role="tablist" aria-label="Visões do Avise-me" className="flex gap-2">
          <button
            type="button"
            role="tab"
            aria-selected={aba === 'filas'}
            onClick={() => definirAba('filas')}
            className={classeAba(aba === 'filas')}
          >
            Produtos com fila
          </button>
          <button
            type="button"
            role="tab"
            aria-selected={aba === 'lotes'}
            onClick={() => definirAba('lotes')}
            className={classeAba(aba === 'lotes')}
          >
            Lotes de disparo
          </button>
        </div>
        <div className="overflow-x-auto">{aba === 'filas' ? <TabelaFilas /> : <TabelaLotes />}</div>
      </section>
    </div>
  );
}
