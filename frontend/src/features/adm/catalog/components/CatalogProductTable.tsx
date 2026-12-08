import { Icon } from '../../../../components/ui/Icon';
import { useCatalogUiStore } from '../../../../stores/catalogUiStore';
import { useAlternarVisibilidade, useExcluirProduto } from '../api/adminCatalogQueries';
import {
  formatarReal,
  LIMITE_ESTOQUE_BAIXO,
  type ProdutoCatalogoItemDto,
  ROTULO_CATEGORIA,
  ROTULO_VISIBILIDADE,
  type Visibilidade,
} from '../types/adminCatalog.types';

const SELO_VISIBILIDADE: Record<Visibilidade, string> = {
  ATIVO: 'bg-status-positive-bg text-status-positive-text',
  ESGOTADO: 'bg-status-critical-bg text-status-critical-text',
  OCULTO: 'bg-surface-container text-secondary',
};

function Estoque({ quantidade }: { quantidade: number }) {
  const baixo = quantidade > 0 && quantidade <= LIMITE_ESTOQUE_BAIXO;
  return (
    <span
      className={`inline-flex items-center gap-1 font-tabular-stat text-tabular-stat ${
        quantidade === 0 ? 'text-status-critical-text' : baixo ? 'text-status-warning-text' : 'text-deep-navy'
      }`}
    >
      {baixo && <Icon nome="warning" className="text-[15px]" />}
      {quantidade} un.
    </span>
  );
}

export function CatalogProductTable({ itens }: { itens: ProdutoCatalogoItemDto[] }) {
  const abrirEdicao = useCatalogUiStore((estado) => estado.abrirEdicao);
  const abrirEsgotar = useCatalogUiStore((estado) => estado.abrirEsgotar);
  const abrirAuditoria = useCatalogUiStore((estado) => estado.abrirAuditoria);
  const alternarVisibilidade = useAlternarVisibilidade();
  const excluir = useExcluirProduto();

  return (
    <div className="overflow-x-auto">
      <table className="w-full border-collapse text-left">
        <thead>
          <tr className="bg-deep-navy font-label-sm text-[11px] tracking-wider text-pure-white uppercase">
            <th className="px-4 py-3">Produto</th>
            <th className="px-4 py-3">Categoria</th>
            <th className="px-4 py-3">Coleção</th>
            <th className="px-4 py-3">Preço</th>
            <th className="px-4 py-3">Estoque</th>
            <th className="px-4 py-3">Visibilidade</th>
            <th className="px-4 py-3 text-right">Ações</th>
          </tr>
        </thead>
        <tbody className="divide-y divide-ice-border">
          {itens.map((item) => (
            <tr key={item.id} className="transition-colors hover:bg-surface-container-low/40">
              <td className="px-4 py-3">
                <span className="block font-headline-sm text-sm text-deep-navy">{item.nome}</span>
                <span className="block font-body-sm text-[11px] text-secondary">
                  SKU {item.sku}
                  {item.carta ? ` · ${item.carta}` : ''}
                  {item.acabamento ? ` · ${item.acabamento}` : ''}
                </span>
                <button
                  type="button"
                  onClick={() => abrirAuditoria(item.id)}
                  className="font-body-sm text-[11px] text-ocean-blue hover:underline"
                >
                  {item.quantidadeAjustesEstoque + item.quantidadeAjustesPreco} ajustes registrados
                </button>
              </td>
              <td className="px-4 py-3 font-body-sm text-body-sm text-text-muted">
                {ROTULO_CATEGORIA[item.categoria]}
              </td>
              <td className="px-4 py-3 font-body-sm text-body-sm text-text-muted">
                <span className="block">{item.colecao}</span>
                <span className="block text-[11px] text-secondary">{item.colecaoNome}</span>
              </td>
              <td className="px-4 py-3 font-tabular-stat text-tabular-stat text-deep-navy">
                {formatarReal(item.preco)}
              </td>
              <td className="px-4 py-3">
                <Estoque quantidade={item.estoque} />
              </td>
              <td className="px-4 py-3">
                <span
                  className={`inline-flex items-center rounded-full px-2.5 py-0.5 font-label-sm text-[11px] font-bold ${SELO_VISIBILIDADE[item.visibilidade]}`}
                >
                  {ROTULO_VISIBILIDADE[item.visibilidade]}
                </span>
                {item.aviseMeHabilitado && item.visibilidade === 'ESGOTADO' && (
                  <span className="mt-1 block font-body-sm text-[11px] text-ocean-blue">
                    Avise-me ativo
                  </span>
                )}
              </td>
              <td className="px-4 py-3">
                <div className="flex justify-end gap-1">
                  <button
                    type="button"
                    onClick={() => abrirEdicao(item.id)}
                    aria-label={`Editar ${item.nome}`}
                    title="Editar produto e quantidade"
                    className="rounded-lg p-1.5 text-ocean-blue hover:bg-sky-tint/60"
                  >
                    <Icon nome="edit" className="text-[18px]" />
                  </button>
                  {item.estoque > 0 && (
                    <button
                      type="button"
                      onClick={() => abrirEsgotar(item.id)}
                      aria-label={`Esgotar ${item.nome}`}
                      title="Esgotar estoque"
                      className="rounded-lg p-1.5 text-status-critical-text hover:bg-status-critical-bg"
                    >
                      <Icon nome="remove_shopping_cart" className="text-[18px]" />
                    </button>
                  )}
                  <button
                    type="button"
                    onClick={() =>
                      alternarVisibilidade.mutate({
                        id: item.id,
                        ocultar: item.visibilidade !== 'OCULTO',
                      })
                    }
                    aria-label={item.visibilidade === 'OCULTO' ? `Reexibir ${item.nome}` : `Ocultar ${item.nome}`}
                    title={item.visibilidade === 'OCULTO' ? 'Reexibir na vitrine' : 'Ocultar da vitrine'}
                    className="rounded-lg p-1.5 text-secondary hover:bg-surface-container"
                  >
                    <Icon
                      nome={item.visibilidade === 'OCULTO' ? 'visibility' : 'visibility_off'}
                      className="text-[18px]"
                    />
                  </button>
                  <button
                    type="button"
                    onClick={() => {
                      if (window.confirm(`Excluir "${item.nome}" do catálogo?`)) {
                        excluir.mutate({ id: item.id, nome: item.nome });
                      }
                    }}
                    aria-label={`Excluir ${item.nome}`}
                    title="Excluir (produtos já vendidos são apenas ocultados)"
                    className="rounded-lg p-1.5 text-error hover:bg-error-container"
                  >
                    <Icon nome="delete" className="text-[18px]" />
                  </button>
                </div>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
