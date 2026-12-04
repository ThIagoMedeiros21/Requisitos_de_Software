import { useQuery } from '@tanstack/react-query';
import { useState } from 'react';
import { Icon } from '../../../../components/ui/Icon';
import { mensagemErro } from '../../../../lib/api';
import { useDashboardUiStore } from '../../../../stores/dashboardUiStore';
import { ROTULO_CATEGORIA } from '../../catalog/types/adminCatalog.types';
import {
  BotaoPrimario,
  BotaoSecundario,
  Campo,
  ModalPedido,
} from '../../orders/components/OrderUi';
import { consultaPrevia, useExportarSnapshot } from '../api/adminDashboardQueries';
import {
  formatarData,
  formatarMetrica,
  PREFIXO_DESTINO,
  ROTULO_GRANULARIDADE,
  ROTULO_TIPO_DASHBOARD,
  ROTULO_TIPO_EVENTO,
  rotuloMetrica,
  type TipoDashboard,
} from '../types/adminDashboard.types';

const TIPOS: TipoDashboard[] = ['VENDAS_RECEITA', 'CATALOGO_ESTOQUE'];
const SUFIXO_VALIDO = /^[a-z][a-z0-9_]{0,59}$/;

/** Modal "Exportar snapshot" (T-P18, RN007). Reaproveita a casca de modal da T2. */
export function ExportSnapshotModal() {
  const filtros = useDashboardUiStore((estado) => estado.filtros);
  const granularidade = useDashboardUiStore((estado) => estado.granularidade);
  const fechar = useDashboardUiStore((estado) => estado.fecharExportar);
  const [tipo, definirTipo] = useState<TipoDashboard>('VENDAS_RECEITA');
  const [sufixo, definirSufixo] = useState('vendas_receita');
  const previa = useQuery(consultaPrevia(tipo, filtros, granularidade));
  const exportar = useExportarSnapshot();
  const sufixoValido = SUFIXO_VALIDO.test(sufixo);

  const escolherTipo = (novo: TipoDashboard) => {
    definirTipo(novo);
    definirSufixo(novo.toLowerCase());
    exportar.reset();
  };

  const resumo = [
    filtros.inicio || filtros.fim
      ? `${filtros.inicio ? formatarData(filtros.inicio) : 'início padrão'} a ${filtros.fim ? formatarData(filtros.fim) : 'hoje'}`
      : 'Últimos 30 dias',
    filtros.colecao ? `Coleção ${filtros.colecao}` : 'Todas as coleções',
    filtros.tipoEvento ? ROTULO_TIPO_EVENTO[filtros.tipoEvento] : 'Todos os eventos',
    filtros.categoria ? ROTULO_CATEGORIA[filtros.categoria] : 'Todas as categorias',
    `Por ${ROTULO_GRANULARIDADE[granularidade].toLowerCase()}`,
  ];

  return (
    <ModalPedido
      id="exportar-snapshot-titulo"
      titulo="Exportar snapshot"
      subtitulo="Grava as métricas atuais numa tabela analítica, com hash de integridade"
      icone="cloud_upload"
      rodape={
        <>
          <BotaoSecundario onClick={fechar}>Cancelar</BotaoSecundario>
          <BotaoPrimario
            desabilitado={!sufixoValido || exportar.isPending || previa.isPending}
            onClick={() =>
              exportar.mutate({
                entrada: { tipo, tabelaDestino: PREFIXO_DESTINO + sufixo },
                filtros,
                granularidade,
              })
            }
          >
            {exportar.isPending ? 'Exportando…' : 'Exportar'}
          </BotaoPrimario>
        </>
      }
    >
      {exportar.isError && (
        <div
          role="alert"
          className="flex items-start gap-2 rounded-xl border border-status-critical-text/30 bg-status-critical-bg px-3 py-2 font-label-md text-label-md font-semibold text-status-critical-text"
        >
          <Icon nome="error" className="mt-0.5 text-[18px]" />
          <span>{mensagemErro(exportar.error)}</span>
        </div>
      )}
      <fieldset className="space-y-1">
        <legend className="font-label-md text-label-md font-semibold text-deep-navy">
          Tipo de dashboard
        </legend>
        <div className="grid grid-cols-2 gap-2">
          {TIPOS.map((opcao) => (
            <label
              key={opcao}
              className={`flex cursor-pointer items-center gap-2 rounded-xl border px-3 py-2 font-body-sm text-body-sm ${
                tipo === opcao
                  ? 'border-ocean-blue bg-sky-tint/40 text-deep-navy'
                  : 'border-steel-border text-secondary'
              }`}
            >
              <input
                type="radio"
                name="tipo-dashboard"
                value={opcao}
                checked={tipo === opcao}
                onChange={() => escolherTipo(opcao)}
              />
              {ROTULO_TIPO_DASHBOARD[opcao]}
            </label>
          ))}
        </div>
      </fieldset>
      <div className="rounded-xl bg-surface-container-low px-3 py-2">
        <p className="font-label-sm text-label-sm font-semibold text-secondary">
          Filtros aplicados
        </p>
        <p className="font-body-sm text-body-sm text-on-surface">{resumo.join(' · ')}</p>
      </div>
      <Campo rotulo="Tabela de destino" obrigatorio>
        <div className="flex items-stretch overflow-hidden rounded-xl border border-steel-border focus-within:border-ocean-blue">
          <span className="flex items-center bg-surface-container px-3 font-body-sm text-body-sm text-secondary">
            {PREFIXO_DESTINO}
          </span>
          <input
            aria-label="Tabela de destino"
            value={sufixo}
            onChange={(evento) => definirSufixo(evento.target.value.toLowerCase())}
            className="w-full px-3 py-2 font-body-md text-body-sm text-deep-navy focus:outline-none"
          />
        </div>
      </Campo>
      {!sufixoValido && (
        <p className="font-body-sm text-[12px] text-error">
          Use letras minúsculas, números e "_", começando por uma letra.
        </p>
      )}
      <div>
        <p className="font-label-md text-label-md font-semibold text-deep-navy">
          Prévia das métricas
          {previa.data && (
            <span className="ml-1 font-normal text-text-muted">
              · {previa.data.totalRegistros} registros na origem
            </span>
          )}
        </p>
        {previa.isPending ? (
          <p className="font-body-sm text-body-sm text-text-muted">Calculando…</p>
        ) : previa.isError ? (
          <p className="font-body-sm text-body-sm text-error">{mensagemErro(previa.error)}</p>
        ) : (
          <dl className="mt-1 divide-y divide-ice-border/60 rounded-xl border border-ice-border">
            {previa.data.metricas.map((metrica) => (
              <div
                key={metrica.nome}
                className="flex justify-between px-3 py-1.5 font-body-sm text-body-sm"
              >
                <dt className="text-secondary">{rotuloMetrica(metrica.nome)}</dt>
                <dd className="font-semibold text-on-surface">
                  {formatarMetrica(metrica.nome, metrica.valor)}
                </dd>
              </div>
            ))}
          </dl>
        )}
      </div>
      <p className="flex items-start gap-1.5 rounded-xl bg-status-warning-bg px-3 py-2 font-body-sm text-body-sm text-status-warning-text">
        <Icon nome="lock" className="mt-0.5 text-[16px]" />O snapshot não poderá ser alterado depois
        de exportado.
      </p>
    </ModalPedido>
  );
}
