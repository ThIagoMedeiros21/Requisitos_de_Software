import { useEffect, useState } from 'react';
import { Icon } from '../../../../components/ui/Icon';
import { useStoreUiStore } from '../../../../stores/storeUiStore';
import { useDefinirEnderecoPrincipal, useExcluirEndereco } from '../api/storeQueries';
import type { EnderecoClienteDto } from '../types/store.types';

export function AddressSelectorModal({
  enderecos,
}: {
  enderecos: EnderecoClienteDto[];
}) {
  const modalAberto = useStoreUiStore((s) => s.modalSelecionarEnderecoAberto);
  const enderecoSelecionadoId = useStoreUiStore((s) => s.enderecoSelecionadoId);
  const fecharModalSelecionarEndereco = useStoreUiStore(
    (s) => s.fecharModalSelecionarEndereco,
  );
  const abrirModalNovoEndereco = useStoreUiStore((s) => s.abrirModalNovoEndereco);
  const definirEnderecoSelecionadoId = useStoreUiStore((s) => s.definirEnderecoSelecionadoId);

  const definirPrincipal = useDefinirEnderecoPrincipal();
  const excluirEndereco = useExcluirEndereco();

  const [idTemporario, definirIdTemporario] = useState<string>('');

  useEffect(() => {
    if (!modalAberto) {
      return;
    }
    const atual =
      enderecos.find((e) => e.enderecoId === enderecoSelecionadoId) ??
      enderecos.find((e) => e.principal) ??
      enderecos[0];
    definirIdTemporario(atual?.enderecoId ?? '');
  }, [modalAberto, enderecos, enderecoSelecionadoId]);

  if (!modalAberto) {
    return null;
  }

  function aoConfirmar() {
    if (idTemporario) {
      definirEnderecoSelecionadoId(idTemporario);
    }
    fecharModalSelecionarEndereco();
  }

  return (
    <div
      role="dialog"
      aria-modal="true"
      aria-labelledby="titulo-modal-selecionar-endereco"
      className="fixed inset-0 z-50 flex items-center justify-center overflow-y-auto bg-deep-navy/55 p-4 backdrop-blur-sm"
    >
      <div className="my-auto flex max-h-[90vh] w-full max-w-2xl flex-col overflow-hidden rounded-2xl border border-ice-border bg-pure-white shadow-level-4">
        <div className="flex items-start justify-between gap-space-sm border-b border-ice-border px-space-lg py-space-md">
          <div className="flex items-start gap-2.5">
            <Icon nome="location_on" className="mt-0.5 text-[24px] text-ocean-blue" />
            <div>
              <h2
                id="titulo-modal-selecionar-endereco"
                className="font-headline-lg text-headline-lg text-deep-navy"
              >
                Selecionar Endereço de Entrega
              </h2>
              <p className="font-body-sm text-body-sm text-text-muted">
                Escolha onde você deseja receber o seu pedido ou adicione um novo local de entrega.
              </p>
            </div>
          </div>
          <button
            type="button"
            aria-label="Fechar seleção de endereço"
            onClick={fecharModalSelecionarEndereco}
            className="rounded-lg p-1.5 text-secondary transition-colors hover:bg-surface-container-low hover:text-deep-navy"
          >
            <Icon nome="close" className="text-[20px]" />
          </button>
        </div>

        <div className="flex-1 space-y-3 overflow-y-auto p-space-lg">
          {enderecos.length === 0 ? (
            <div className="rounded-xl border border-dashed border-steel-border bg-surface-container-low/50 p-6 text-center font-body-md text-sm text-text-muted">
              Você ainda não possui endereços cadastrados.
            </div>
          ) : (
            <div className="space-y-2.5">
              {enderecos.map((endereco) => {
                const selecionado = idTemporario === endereco.enderecoId;
                return (
                  <div
                    key={endereco.enderecoId}
                    className={`rounded-xl border p-3.5 transition-colors ${
                      selecionado
                        ? 'border-2 border-ocean-blue bg-status-positive-bg/30'
                        : 'border-ice-border bg-pure-white hover:border-ocean-blue/50'
                    }`}
                  >
                    <div className="flex items-start justify-between gap-3">
                      <label className="flex flex-1 cursor-pointer items-start gap-3">
                        <input
                          type="radio"
                          name="endereco-entrega-modal"
                          value={endereco.enderecoId}
                          checked={selecionado}
                          onChange={() => definirIdTemporario(endereco.enderecoId)}
                          className="mt-1 h-4 w-4 accent-ocean-blue"
                        />
                        <div className="space-y-0.5">
                          <div className="flex flex-wrap items-center gap-2">
                            <span className="font-headline-sm text-sm font-bold text-deep-navy">
                              {endereco.destinatario}
                            </span>
                            {endereco.principal && (
                              <span className="rounded-full bg-sky-tint px-2 py-0.5 font-label-sm text-[10px] font-bold text-ocean-blue">
                                Padrão
                              </span>
                            )}
                          </div>
                          <p className="font-body-sm text-xs text-on-surface">
                            {endereco.logradouro}, {endereco.numero}
                            {endereco.complemento ? ` • ${endereco.complemento}` : ''}
                          </p>
                          <p className="font-body-sm text-xs text-text-muted">
                            {endereco.bairro} • {endereco.cidade} - {endereco.uf} • CEP{' '}
                            {endereco.cep}
                          </p>
                        </div>
                      </label>

                      <div className="flex flex-shrink-0 flex-wrap items-center gap-1.5">
                        <button
                          type="button"
                          onClick={() => abrirModalNovoEndereco(endereco.enderecoId)}
                          className="rounded-lg bg-surface-container-low px-2.5 py-1 font-label-sm text-xs font-semibold text-ocean-blue hover:bg-sky-tint"
                        >
                          Editar
                        </button>
                        {!endereco.principal && (
                          <button
                            type="button"
                            disabled={definirPrincipal.isPending}
                            onClick={() => definirPrincipal.mutate(endereco.enderecoId)}
                            className="rounded-lg bg-surface-container-low px-2.5 py-1 font-label-sm text-xs font-semibold text-secondary hover:bg-sky-tint hover:text-deep-navy disabled:opacity-50"
                          >
                            Tornar padrão
                          </button>
                        )}
                        <button
                          type="button"
                          disabled={excluirEndereco.isPending}
                          aria-label={`Excluir endereço ${endereco.logradouro}`}
                          onClick={() => excluirEndereco.mutate(endereco.enderecoId)}
                          className="rounded-lg p-1 text-secondary hover:bg-error-container/40 hover:text-error disabled:opacity-50"
                        >
                          <Icon nome="delete" className="text-[18px]" />
                        </button>
                      </div>
                    </div>
                  </div>
                );
              })}
            </div>
          )}

          <button
            type="button"
            onClick={() => abrirModalNovoEndereco(null)}
            className="flex w-full items-center justify-center gap-1.5 rounded-xl border-2 border-dashed border-steel-border bg-surface-container-low/50 px-4 py-3 font-label-md text-sm font-semibold text-ocean-blue transition-colors hover:border-ocean-blue hover:bg-sky-tint/40"
          >
            <Icon nome="add_location_alt" className="text-[18px]" />
            <span>+ Adicionar Novo Endereço</span>
          </button>
        </div>

        <div className="flex items-center justify-end gap-space-sm border-t border-ice-border bg-surface-container-low/40 px-space-lg py-space-md">
          <button
            type="button"
            onClick={fecharModalSelecionarEndereco}
            className="rounded-lg bg-surface-container px-4 py-2 font-label-md text-sm font-semibold text-secondary hover:bg-surface-container-high hover:text-deep-navy"
          >
            Cancelar
          </button>
          <button
            type="button"
            disabled={!idTemporario}
            onClick={aoConfirmar}
            className="rounded-lg bg-ocean-blue px-5 py-2 font-label-md text-sm font-semibold text-pure-white shadow-sm hover:bg-deep-navy disabled:cursor-not-allowed disabled:opacity-50"
          >
            Confirmar Endereço
          </button>
        </div>
      </div>
    </div>
  );
}
