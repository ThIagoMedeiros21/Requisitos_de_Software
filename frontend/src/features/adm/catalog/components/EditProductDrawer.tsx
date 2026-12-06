import { useQuery } from '@tanstack/react-query';
import { useEffect, useState } from 'react';
import { Icon } from '../../../../components/ui/Icon';
import { useCatalogUiStore } from '../../../../stores/catalogUiStore';
import {
  consultaProduto,
  useAlterarEstoque,
  useAlterarPreco,
  useAlternarVisibilidade,
} from '../api/adminCatalogQueries';
import {
  formatarReal,
  ROTULO_CATEGORIA,
  ROTULO_VISIBILIDADE,
} from '../types/adminCatalog.types';
import { RestockAlertPreview } from './RestockAlertPreview';

const INCREMENTOS = [1, 5, 10];

/** Tela T-P03: painel lateral "Editar Produto & Quantidade". */
export function EditProductDrawer() {
  const produtoId = useCatalogUiStore((estado) => estado.produtoEmEdicaoId);
  const fechar = useCatalogUiStore((estado) => estado.fecharEdicao);
  const abrirEsgotar = useCatalogUiStore((estado) => estado.abrirEsgotar);
  const abrirAuditoria = useCatalogUiStore((estado) => estado.abrirAuditoria);
  const consulta = useQuery({ ...consultaProduto(produtoId ?? ''), enabled: Boolean(produtoId) });
  const alterarPreco = useAlterarPreco();
  const alterarEstoque = useAlterarEstoque();
  const alternarVisibilidade = useAlternarVisibilidade();
  const produto = consulta.data;

  const [preco, definirPreco] = useState('');
  const [estoque, definirEstoque] = useState(0);

  useEffect(() => {
    if (produto) {
      definirPreco(produto.preco);
      definirEstoque(produto.estoque);
    }
  }, [produto]);

  if (!produtoId) {
    return null;
  }

  const precoAbaixoMinimo =
    produto !== undefined && preco.trim() !== '' && Number(preco.replace(',', '.')) < Number(produto.precoMinimo);
  const precoMudou = produto !== undefined && Number(preco.replace(',', '.')) !== Number(produto.preco);
  const estoqueMudou = produto !== undefined && estoque !== produto.estoque;

  return (
    <div className="fixed inset-0 z-50 flex justify-end bg-deep-navy/40" role="presentation">
      <aside
        role="dialog"
        aria-modal="true"
        aria-labelledby="titulo-editar-produto"
        className="flex h-full w-full max-w-md flex-col overflow-y-auto border-l border-ice-border bg-pure-white shadow-level-4"
      >
        <div className="flex items-start justify-between gap-2 border-b border-ice-border px-space-lg py-space-md">
          <div>
            <h2 id="titulo-editar-produto" className="font-headline-md text-headline-sm text-deep-navy">
              Editar Produto &amp; Quantidade
            </h2>
            {produto && (
              <p className="font-body-sm text-body-sm text-text-muted">
                {produto.nome} · SKU {produto.sku}
              </p>
            )}
          </div>
          <button
            type="button"
            onClick={fechar}
            aria-label="Fechar painel de edição"
            className="rounded-lg p-1.5 text-secondary hover:bg-surface-container"
          >
            <Icon nome="close" className="text-[20px]" />
          </button>
        </div>

        {!produto ? (
          <div className="space-y-3 p-space-lg" role="status" aria-label="Carregando produto">
            <div className="h-10 animate-pulse rounded-lg bg-surface-container-low" />
            <div className="h-10 animate-pulse rounded-lg bg-surface-container-low" />
          </div>
        ) : (
          <div className="flex-1 space-y-space-lg px-space-lg py-space-md">
            <dl className="grid grid-cols-2 gap-3 rounded-xl bg-surface-container-low p-3 font-body-sm text-[12px]">
              <div>
                <dt className="text-secondary">Categoria</dt>
                <dd className="font-semibold text-deep-navy">{ROTULO_CATEGORIA[produto.categoria]}</dd>
              </div>
              <div>
                <dt className="text-secondary">Coleção</dt>
                <dd className="font-semibold text-deep-navy">{produto.colecao}</dd>
              </div>
              <div>
                <dt className="text-secondary">Visibilidade</dt>
                <dd className="font-semibold text-deep-navy">{ROTULO_VISIBILIDADE[produto.visibilidade]}</dd>
              </div>
              <div>
                <dt className="text-secondary">Preço mínimo de segurança</dt>
                <dd className="font-semibold text-deep-navy">{formatarReal(produto.precoMinimo)}</dd>
              </div>
            </dl>

            <section className="space-y-2">
              <label htmlFor="preco-venda" className="block font-label-md text-label-md font-semibold text-deep-navy">
                Preço de Venda Unitário (R$)
              </label>
              <input
                id="preco-venda"
                inputMode="decimal"
                value={preco}
                onChange={(evento) => definirPreco(evento.target.value)}
                aria-invalid={precoAbaixoMinimo}
                className="w-full rounded-lg bg-surface-container-low px-3 py-2 font-tabular-stat text-tabular-stat text-deep-navy ring-1 ring-steel-border outline-none focus:bg-pure-white focus:ring-2 focus:ring-ocean-blue"
              />
              {precoAbaixoMinimo && (
                <p role="alert" className="font-body-sm text-[12px] text-error">
                  O preço não pode ser menor que o preço mínimo de segurança {formatarReal(produto.precoMinimo)} (RN003).
                </p>
              )}
              <button
                type="button"
                disabled={!precoMudou || precoAbaixoMinimo || alterarPreco.isPending}
                onClick={() => alterarPreco.mutate({ id: produto.id, preco: preco.replace(',', '.') })}
                className="rounded-xl bg-ocean-blue px-4 py-2 font-label-md text-label-md font-semibold text-pure-white hover:bg-deep-navy disabled:cursor-not-allowed disabled:opacity-50"
              >
                Salvar preço
              </button>
            </section>

            <section className="space-y-2">
              <label htmlFor="estoque-fisico" className="block font-label-md text-label-md font-semibold text-deep-navy">
                Quantidade em Estoque Físico
              </label>
              <input
                id="estoque-fisico"
                type="number"
                min={0}
                value={estoque}
                onChange={(evento) => definirEstoque(Math.max(0, Number(evento.target.value) || 0))}
                className="w-full rounded-lg bg-surface-container-low px-3 py-2 font-tabular-stat text-tabular-stat text-deep-navy ring-1 ring-steel-border outline-none focus:bg-pure-white focus:ring-2 focus:ring-ocean-blue"
              />
              <div className="flex flex-wrap gap-2">
                {INCREMENTOS.map((incremento) => (
                  <button
                    key={incremento}
                    type="button"
                    onClick={() => definirEstoque((atual) => atual + incremento)}
                    className="rounded-lg bg-sky-tint px-3 py-1.5 font-label-sm text-label-sm font-semibold text-ocean-blue hover:bg-sky-tint/70"
                  >
                    +{incremento}
                  </button>
                ))}
                <button
                  type="button"
                  disabled={produto.estoque === 0}
                  onClick={() => abrirEsgotar(produto.id)}
                  className="rounded-lg bg-status-critical-bg px-3 py-1.5 font-label-sm text-label-sm font-semibold text-status-critical-text disabled:opacity-50"
                >
                  Zerar
                </button>
              </div>
              <button
                type="button"
                disabled={!estoqueMudou || alterarEstoque.isPending}
                onClick={() => alterarEstoque.mutate({ id: produto.id, quantidade: estoque })}
                className="rounded-xl bg-ocean-blue px-4 py-2 font-label-md text-label-md font-semibold text-pure-white hover:bg-deep-navy disabled:cursor-not-allowed disabled:opacity-50"
              >
                Salvar quantidade
              </button>
              <RestockAlertPreview sku={produto.sku} acrescimo={estoque - produto.estoque} />
            </section>

            <section className="flex flex-wrap gap-2 border-t border-ice-border pt-space-md">
              <button
                type="button"
                onClick={() =>
                  alternarVisibilidade.mutate({ id: produto.id, ocultar: produto.visibilidade !== 'OCULTO' })
                }
                className="inline-flex items-center gap-1 rounded-lg border border-steel-border px-3 py-1.5 font-label-sm text-label-sm font-semibold text-deep-navy hover:bg-surface-container-low"
              >
                <Icon
                  nome={produto.visibilidade === 'OCULTO' ? 'visibility' : 'visibility_off'}
                  className="text-[16px]"
                />
                <span>{produto.visibilidade === 'OCULTO' ? 'Reexibir na vitrine' : 'Ocultar da vitrine'}</span>
              </button>
              <button
                type="button"
                onClick={() => abrirAuditoria(produto.id)}
                className="inline-flex items-center gap-1 rounded-lg border border-steel-border px-3 py-1.5 font-label-sm text-label-sm font-semibold text-deep-navy hover:bg-surface-container-low"
              >
                <Icon nome="receipt_long" className="text-[16px]" />
                <span>{produto.quantidadeAjustesEstoque} ajustes registrados</span>
              </button>
            </section>
          </div>
        )}
      </aside>
    </div>
  );
}
