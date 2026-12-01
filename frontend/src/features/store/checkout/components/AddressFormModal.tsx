import { useEffect } from 'react';
import { useForm } from 'react-hook-form';
import { Icon } from '../../../../components/ui/Icon';
import { useStoreUiStore } from '../../../../stores/storeUiStore';
import { useAlterarEndereco, useIncluirEndereco } from '../api/storeQueries';
import type { EnderecoClienteDto } from '../types/store.types';
import { formatarCep, limparCep } from '../utils/storeFormatters';

const UFS_BRASIL = [
  'AC', 'AL', 'AP', 'AM', 'BA', 'CE', 'DF', 'ES', 'GO', 'MA', 'MT', 'MS', 'MG',
  'PA', 'PB', 'PR', 'PE', 'PI', 'RJ', 'RN', 'RS', 'RO', 'RR', 'SC', 'SP', 'SE', 'TO',
];

interface FormularioEndereco {
  destinatario: string;
  cep: string;
  logradouro: string;
  numero: string;
  complemento: string;
  bairro: string;
  cidade: string;
  uf: string;
  principal: boolean;
}

export function AddressFormModal({
  enderecos,
}: {
  enderecos: EnderecoClienteDto[];
}) {
  const modalAberto = useStoreUiStore((s) => s.modalNovoEnderecoAberto);
  const enderecoEditandoId = useStoreUiStore((s) => s.enderecoEditandoId);
  const fecharModalNovoEndereco = useStoreUiStore((s) => s.fecharModalNovoEndereco);
  const definirEnderecoSelecionadoId = useStoreUiStore((s) => s.definirEnderecoSelecionadoId);

  const incluirEndereco = useIncluirEndereco();
  const alterarEndereco = useAlterarEndereco();

  const enderecoEmEdicao = enderecoEditandoId
    ? (enderecos.find((e) => e.enderecoId === enderecoEditandoId) ?? null)
    : null;
  const ehEdicao = enderecoEmEdicao !== null;

  const {
    register,
    handleSubmit,
    reset,
    setValue,
    formState: { errors },
  } = useForm<FormularioEndereco>({
    defaultValues: {
      destinatario: '',
      cep: '',
      logradouro: '',
      numero: '',
      complemento: '',
      bairro: '',
      cidade: '',
      uf: 'SP',
      principal: true,
    },
  });

  useEffect(() => {
    if (!modalAberto) {
      return;
    }
    if (enderecoEmEdicao) {
      reset({
        destinatario: enderecoEmEdicao.destinatario,
        cep: formatarCep(enderecoEmEdicao.cep),
        logradouro: enderecoEmEdicao.logradouro,
        numero: enderecoEmEdicao.numero,
        complemento: enderecoEmEdicao.complemento ?? '',
        bairro: enderecoEmEdicao.bairro,
        cidade: enderecoEmEdicao.cidade,
        uf: enderecoEmEdicao.uf,
        principal: enderecoEmEdicao.principal,
      });
    } else {
      reset({
        destinatario: '',
        cep: '',
        logradouro: '',
        numero: '',
        complemento: '',
        bairro: '',
        cidade: '',
        uf: 'SP',
        principal: enderecos.length === 0,
      });
    }
  }, [modalAberto, enderecoEmEdicao, enderecos.length, reset]);

  if (!modalAberto) {
    return null;
  }

  const pendente = incluirEndereco.isPending || alterarEndereco.isPending;

  async function aoSubmeter(dados: FormularioEndereco) {
    const entrada = {
      destinatario: dados.destinatario.trim(),
      cep: formatarCep(dados.cep),
      logradouro: dados.logradouro.trim(),
      numero: dados.numero.trim(),
      complemento: dados.complemento.trim() || null,
      bairro: dados.bairro.trim(),
      cidade: dados.cidade.trim(),
      uf: dados.uf.trim().toUpperCase(),
      principal: dados.principal,
    };

    try {
      const salvo = ehEdicao
        ? await alterarEndereco.mutateAsync({
            enderecoId: enderecoEmEdicao.enderecoId,
            entrada,
          })
        : await incluirEndereco.mutateAsync(entrada);
      definirEnderecoSelecionadoId(salvo.enderecoId);
      fecharModalNovoEndereco();
    } catch {
      // Erro publicado pelo hook via #tcg-toast.
    }
  }

  return (
    <div
      role="dialog"
      aria-modal="true"
      aria-labelledby="titulo-modal-endereco"
      className="fixed inset-0 z-50 flex items-center justify-center overflow-y-auto bg-deep-navy/55 p-4 backdrop-blur-sm"
    >
      <div className="my-auto flex max-h-[92vh] w-full max-w-2xl flex-col overflow-hidden rounded-2xl border border-ice-border bg-pure-white shadow-level-4">
        <div className="flex items-start justify-between gap-space-sm border-b border-ice-border px-space-lg py-space-md">
          <div className="flex items-start gap-2.5">
            <Icon nome="add_location_alt" className="mt-0.5 text-[24px] text-ocean-blue" />
            <div>
              <h2
                id="titulo-modal-endereco"
                className="font-headline-lg text-headline-lg text-deep-navy"
              >
                {ehEdicao ? 'Editar Endereço' : 'Novo Endereço de Entrega'}
              </h2>
              <p className="font-body-sm text-body-sm text-text-muted">
                Cadastre um endereço para o envio seguro dos seus cards e colecionáveis.
              </p>
            </div>
          </div>
          <button
            type="button"
            aria-label="Fechar formulário de endereço"
            onClick={fecharModalNovoEndereco}
            className="rounded-lg p-1.5 text-secondary transition-colors hover:bg-surface-container-low hover:text-deep-navy"
          >
            <Icon nome="close" className="text-[20px]" />
          </button>
        </div>

        <form onSubmit={handleSubmit(aoSubmeter)} noValidate className="flex-1 overflow-y-auto">
          <div className="space-y-4 p-space-lg">
            {ehEdicao && (
              <div className="flex items-start gap-2 rounded-xl bg-status-positive-bg p-3 font-body-sm text-xs text-status-positive-text">
                <Icon nome="info" className="mt-0.5 flex-shrink-0 text-[16px]" />
                <span>
                  Alterar um endereço salvo atualiza apenas novos pedidos. Pedidos já criados
                  mantêm o endereço congelado no momento da compra (RN005).
                </span>
              </div>
            )}

            <div>
              <label
                htmlFor="end-destinatario"
                className="block font-label-sm text-xs font-semibold text-deep-navy"
              >
                Nome do Destinatário *
              </label>
              <input
                id="end-destinatario"
                type="text"
                {...register('destinatario', {
                  required: 'Informe o nome do destinatário.',
                })}
                placeholder="Ex: Ricardo Freitas"
                className="mt-1 w-full rounded-lg bg-surface-container-low px-3 py-2 font-body-sm text-sm text-deep-navy ring-1 ring-steel-border outline-none focus:bg-pure-white focus:ring-2 focus:ring-ocean-blue"
              />
              {errors.destinatario && (
                <p role="alert" className="mt-1 font-body-sm text-xs text-error">
                  {errors.destinatario.message}
                </p>
              )}
            </div>

            <div className="grid grid-cols-1 gap-3 sm:grid-cols-2">
              <div>
                <label
                  htmlFor="end-cep"
                  className="block font-label-sm text-xs font-semibold text-deep-navy"
                >
                  CEP *
                </label>
                <input
                  id="end-cep"
                  type="text"
                  maxLength={9}
                  {...register('cep', {
                    required: 'Informe o CEP.',
                    validate: (v) =>
                      limparCep(v).length === 8 || 'Informe um CEP válido com 8 dígitos.',
                    onChange: (e: React.ChangeEvent<HTMLInputElement>) => {
                      setValue('cep', formatarCep(e.target.value));
                    },
                  })}
                  placeholder="01310-100"
                  className="mt-1 w-full rounded-lg bg-surface-container-low px-3 py-2 font-tabular-stat text-sm text-deep-navy ring-1 ring-steel-border outline-none focus:bg-pure-white focus:ring-2 focus:ring-ocean-blue"
                />
                {errors.cep && (
                  <p role="alert" className="mt-1 font-body-sm text-xs text-error">
                    {errors.cep.message}
                  </p>
                )}
              </div>

              <div>
                <label
                  htmlFor="end-complemento"
                  className="block font-label-sm text-xs font-semibold text-deep-navy"
                >
                  Complemento (opcional)
                </label>
                <input
                  id="end-complemento"
                  type="text"
                  {...register('complemento')}
                  placeholder="Apto 42, Bloco B"
                  className="mt-1 w-full rounded-lg bg-surface-container-low px-3 py-2 font-body-sm text-sm text-deep-navy ring-1 ring-steel-border outline-none focus:bg-pure-white focus:ring-2 focus:ring-ocean-blue"
                />
              </div>
            </div>

            <div className="grid grid-cols-1 gap-3 sm:grid-cols-3">
              <div className="sm:col-span-2">
                <label
                  htmlFor="end-logradouro"
                  className="block font-label-sm text-xs font-semibold text-deep-navy"
                >
                  Rua / Avenida (Logradouro) *
                </label>
                <input
                  id="end-logradouro"
                  type="text"
                  {...register('logradouro', {
                    required: 'Informe o logradouro.',
                  })}
                  placeholder="Av. Paulista"
                  className="mt-1 w-full rounded-lg bg-surface-container-low px-3 py-2 font-body-sm text-sm text-deep-navy ring-1 ring-steel-border outline-none focus:bg-pure-white focus:ring-2 focus:ring-ocean-blue"
                />
                {errors.logradouro && (
                  <p role="alert" className="mt-1 font-body-sm text-xs text-error">
                    {errors.logradouro.message}
                  </p>
                )}
              </div>

              <div>
                <label
                  htmlFor="end-numero"
                  className="block font-label-sm text-xs font-semibold text-deep-navy"
                >
                  Número *
                </label>
                <input
                  id="end-numero"
                  type="text"
                  {...register('numero', {
                    required: 'Informe o número.',
                  })}
                  placeholder="1000"
                  className="mt-1 w-full rounded-lg bg-surface-container-low px-3 py-2 font-body-sm text-sm text-deep-navy ring-1 ring-steel-border outline-none focus:bg-pure-white focus:ring-2 focus:ring-ocean-blue"
                />
                {errors.numero && (
                  <p role="alert" className="mt-1 font-body-sm text-xs text-error">
                    {errors.numero.message}
                  </p>
                )}
              </div>
            </div>

            <div className="grid grid-cols-1 gap-3 sm:grid-cols-3">
              <div>
                <label
                  htmlFor="end-bairro"
                  className="block font-label-sm text-xs font-semibold text-deep-navy"
                >
                  Bairro *
                </label>
                <input
                  id="end-bairro"
                  type="text"
                  {...register('bairro', {
                    required: 'Informe o bairro.',
                  })}
                  placeholder="Bela Vista"
                  className="mt-1 w-full rounded-lg bg-surface-container-low px-3 py-2 font-body-sm text-sm text-deep-navy ring-1 ring-steel-border outline-none focus:bg-pure-white focus:ring-2 focus:ring-ocean-blue"
                />
                {errors.bairro && (
                  <p role="alert" className="mt-1 font-body-sm text-xs text-error">
                    {errors.bairro.message}
                  </p>
                )}
              </div>

              <div>
                <label
                  htmlFor="end-cidade"
                  className="block font-label-sm text-xs font-semibold text-deep-navy"
                >
                  Cidade *
                </label>
                <input
                  id="end-cidade"
                  type="text"
                  {...register('cidade', {
                    required: 'Informe a cidade.',
                  })}
                  placeholder="São Paulo"
                  className="mt-1 w-full rounded-lg bg-surface-container-low px-3 py-2 font-body-sm text-sm text-deep-navy ring-1 ring-steel-border outline-none focus:bg-pure-white focus:ring-2 focus:ring-ocean-blue"
                />
                {errors.cidade && (
                  <p role="alert" className="mt-1 font-body-sm text-xs text-error">
                    {errors.cidade.message}
                  </p>
                )}
              </div>

              <div>
                <label
                  htmlFor="end-uf"
                  className="block font-label-sm text-xs font-semibold text-deep-navy"
                >
                  Estado / UF *
                </label>
                <select
                  id="end-uf"
                  {...register('uf', {
                    required: 'Selecione a UF.',
                  })}
                  className="mt-1 w-full rounded-lg bg-surface-container-low px-3 py-2 font-body-sm text-sm text-deep-navy ring-1 ring-steel-border outline-none focus:bg-pure-white focus:ring-2 focus:ring-ocean-blue"
                >
                  {UFS_BRASIL.map((uf) => (
                    <option key={uf} value={uf}>
                      {uf}
                    </option>
                  ))}
                </select>
                {errors.uf && (
                  <p role="alert" className="mt-1 font-body-sm text-xs text-error">
                    {errors.uf.message}
                  </p>
                )}
              </div>
            </div>

            <label className="flex cursor-pointer items-center gap-2 pt-1 font-body-sm text-sm text-deep-navy">
              <input
                type="checkbox"
                {...register('principal')}
                className="h-4 w-4 rounded accent-ocean-blue"
              />
              <span>Definir como endereço padrão de entrega</span>
            </label>
          </div>

          <div className="flex items-center justify-end gap-space-sm border-t border-ice-border bg-surface-container-low/40 px-space-lg py-space-md">
            <button
              type="button"
              onClick={fecharModalNovoEndereco}
              className="rounded-lg bg-surface-container px-4 py-2 font-label-md text-sm font-semibold text-secondary hover:bg-surface-container-high hover:text-deep-navy"
            >
              Cancelar
            </button>
            <button
              type="submit"
              disabled={pendente}
              className="inline-flex items-center gap-1.5 rounded-lg bg-ocean-blue px-5 py-2 font-label-md text-sm font-semibold text-pure-white shadow-sm hover:bg-deep-navy disabled:opacity-50"
            >
              <Icon nome="check" className="text-[18px]" />
              <span>{pendente ? 'Salvando...' : 'Salvar Endereço'}</span>
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}
