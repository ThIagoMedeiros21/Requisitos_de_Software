import { useQuery } from '@tanstack/react-query';
import { useState } from 'react';
import { Icon } from '../../../../components/ui/Icon';
import { useCatalogUiStore } from '../../../../stores/catalogUiStore';
import { consultaProduto, useEsgotarProduto } from '../api/adminCatalogQueries';
import { type MotivoEsgotamento, ROTULO_MOTIVO } from '../types/adminCatalog.types';

/** Tela T-P04: modal crítico "Esgotar Estoque do Produto" (RN006: motivo obrigatório). */
export function SoldOutProductModal() {
  const produtoId = useCatalogUiStore((estado) => estado.produtoParaEsgotarId);
  const fechar = useCatalogUiStore((estado) => estado.fecharEsgotar);
  const fecharEdicao = useCatalogUiStore((estado) => estado.fecharEdicao);
  const [motivo, definirMotivo] = useState<MotivoEsgotamento | null>(null);
  const [aviseMe, definirAviseMe] = useState(true);
  const esgotar = useEsgotarProduto();
  const produto = useQuery({ ...consultaProduto(produtoId ?? ''), enabled: Boolean(produtoId) });

  if (!produtoId) {
    return null;
  }

  function encerrar() {
    definirMotivo(null);
    definirAviseMe(true);
    fechar();
  }

  async function confirmar() {
    if (!produtoId || !motivo) {
      return;
    }
    try {
      await esgotar.mutateAsync({ id: produtoId, motivo, aviseMeHabilitado: aviseMe });
      fecharEdicao();
      encerrar();
    } catch {
      // Erro de regra já publicado em toast pelo hook.
    }
  }

  return (
    <div
      role="dialog"
      aria-modal="true"
      aria-labelledby="titulo-esgotar-produto"
      className="fixed inset-0 z-[60] flex items-center justify-center bg-deep-navy/60 p-4 backdrop-blur-sm"
    >
      <div className="w-full max-w-lg overflow-hidden rounded-2xl border border-ice-border bg-pure-white shadow-level-4">
        <div className="flex items-start gap-3 border-b border-ice-border bg-status-critical-bg px-space-lg py-space-md">
          <span className="flex h-10 w-10 flex-shrink-0 items-center justify-center rounded-xl bg-pure-white text-status-critical-text">
            <Icon nome="report" className="text-[22px]" />
          </span>
          <div>
            <h2 id="titulo-esgotar-produto" className="font-headline-md text-headline-sm text-status-critical-text">
              Esgotar Estoque do Produto
            </h2>
            <p className="font-body-sm text-body-sm text-status-critical-text/90">
              {produto.data
                ? `${produto.data.nome} · ${produto.data.estoque} unidade(s) serão zeradas`
                : 'Carregando produto...'}
            </p>
          </div>
        </div>

        <fieldset className="space-y-2 px-space-lg py-space-md">
          <legend className="mb-2 font-label-md text-label-md font-semibold text-deep-navy">
            Motivo do esgotamento <span className="text-error">*</span>
          </legend>
          {(Object.keys(ROTULO_MOTIVO) as MotivoEsgotamento[]).map((chave) => (
            <label
              key={chave}
              className={`flex cursor-pointer items-center gap-3 rounded-xl border px-3 py-2.5 transition-colors ${
                motivo === chave ? 'border-ocean-blue bg-sky-tint/40' : 'border-ice-border hover:bg-surface-container-low'
              }`}
            >
              <input
                type="radio"
                name="motivo-esgotamento"
                value={chave}
                checked={motivo === chave}
                onChange={() => definirMotivo(chave)}
              />
              <span className="font-body-md text-body-sm text-deep-navy">{ROTULO_MOTIVO[chave]}</span>
            </label>
          ))}

          <label className="mt-3 flex items-start gap-3 rounded-xl bg-surface-container-low px-3 py-2.5">
            <input
              type="checkbox"
              checked={aviseMe}
              onChange={(evento) => definirAviseMe(evento.target.checked)}
              className="mt-1"
            />
            <span className="font-body-sm text-body-sm text-text-muted">
              <strong className="text-deep-navy">Habilitar "Avise-me"</strong> para que os clientes
              sejam notificados quando o produto for reposto.
            </span>
          </label>
        </fieldset>

        <div className="flex justify-end gap-2 border-t border-ice-border px-space-lg py-space-md">
          <button
            type="button"
            onClick={encerrar}
            className="rounded-xl px-4 py-2 font-label-md text-label-md font-semibold text-secondary hover:bg-surface-container"
          >
            Cancelar
          </button>
          <button
            type="button"
            onClick={confirmar}
            disabled={!motivo || esgotar.isPending}
            className="rounded-xl bg-error px-4 py-2 font-label-md text-label-md font-semibold text-pure-white shadow-sm transition-colors hover:opacity-90 disabled:cursor-not-allowed disabled:opacity-50"
          >
            {esgotar.isPending ? 'Esgotando...' : 'Confirmar esgotamento'}
          </button>
        </div>
      </div>
    </div>
  );
}
