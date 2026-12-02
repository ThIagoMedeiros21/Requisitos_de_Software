import { Icon } from '../../../../components/ui/Icon';
import { useCatalogUiStore } from '../../../../stores/catalogUiStore';
import { useIncluirProduto } from '../api/adminCatalogQueries';
import { formatarReal, ROTULO_CATEGORIA, ROTULO_VISIBILIDADE } from '../types/adminCatalog.types';

/** Tela T-P07: "Confirmar Cadastro no Catálogo" (etapa 2 de 2), com valor total = estoque × preço. */
export function ConfirmNewProductModal() {
  const etapa = useCatalogUiStore((estado) => estado.etapaCadastro);
  const rascunho = useCatalogUiStore((estado) => estado.rascunhoCadastro);
  const voltar = useCatalogUiStore((estado) => estado.voltarParaFormulario);
  const fechar = useCatalogUiStore((estado) => estado.fecharCadastro);
  const incluir = useIncluirProduto();

  if (etapa !== 'confirmacao' || !rascunho) {
    return null;
  }

  const valorTotal = rascunho.estoque * Number(rascunho.preco);
  const vinculo = rascunho.carta ?? rascunho.colecao ?? rascunho.deck ?? '—';

  async function confirmar() {
    if (!rascunho) {
      return;
    }
    try {
      await incluir.mutateAsync(rascunho);
      fechar();
    } catch {
      // Regra violada (RN001, RN002, RN004…): toast publicado; volta para corrigir.
      voltar();
    }
  }

  return (
    <div
      role="dialog"
      aria-modal="true"
      aria-labelledby="titulo-confirmar-cadastro"
      className="fixed inset-0 z-[60] flex items-center justify-center bg-deep-navy/60 p-4 backdrop-blur-sm"
    >
      <div className="w-full max-w-md overflow-hidden rounded-2xl border border-ice-border bg-pure-white shadow-level-4">
        <div className="border-b border-ice-border px-space-lg py-space-md">
          <p className="font-label-sm text-[11px] font-semibold text-ocean-blue uppercase">Etapa 2 de 2</p>
          <h2 id="titulo-confirmar-cadastro" className="font-headline-md text-headline-sm text-deep-navy">
            Confirmar Cadastro no Catálogo
          </h2>
        </div>
        <dl className="space-y-2 px-space-lg py-space-md font-body-sm text-body-sm">
          {[
            ['Produto', rascunho.nome],
            ['Categoria', ROTULO_CATEGORIA[rascunho.categoria]],
            ['Vínculo', vinculo],
            ['Estoque inicial', `${rascunho.estoque} un.`],
            ['Preço unitário', formatarReal(rascunho.preco)],
            ['Preço mínimo', formatarReal(rascunho.precoMinimo)],
            ['Visibilidade', ROTULO_VISIBILIDADE[rascunho.visibilidade]],
          ].map(([rotulo, valor]) => (
            <div key={rotulo} className="flex justify-between gap-4">
              <dt className="text-secondary">{rotulo}</dt>
              <dd className="text-right font-semibold text-deep-navy">{valor}</dd>
            </div>
          ))}
          <div className="mt-2 flex justify-between rounded-xl bg-sky-tint/50 px-3 py-2">
            <dt className="font-semibold text-ocean-blue">Valor total em estoque</dt>
            <dd className="font-tabular-stat text-tabular-stat text-deep-navy">{formatarReal(valorTotal)}</dd>
          </div>
        </dl>
        <div className="flex justify-end gap-2 border-t border-ice-border px-space-lg py-space-md">
          <button
            type="button"
            onClick={voltar}
            className="inline-flex items-center gap-1 rounded-xl px-4 py-2 font-label-md text-label-md font-semibold text-secondary hover:bg-surface-container"
          >
            <Icon nome="arrow_back" className="text-[16px]" />
            <span>Voltar</span>
          </button>
          <button
            type="button"
            onClick={confirmar}
            disabled={incluir.isPending}
            className="rounded-xl bg-ocean-blue px-4 py-2 font-label-md text-label-md font-semibold text-pure-white hover:bg-deep-navy disabled:opacity-50"
          >
            {incluir.isPending ? 'Cadastrando...' : 'Confirmar Cadastro'}
          </button>
        </div>
      </div>
    </div>
  );
}
