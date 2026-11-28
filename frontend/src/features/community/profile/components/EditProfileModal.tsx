import { useEffect, useRef, useState } from 'react';
import { useForm } from 'react-hook-form';
import { Avatar } from '../../../../components/ui/Avatar';
import { Icon } from '../../../../components/ui/Icon';
import { useAlterarPerfil } from '../api/profileQueries';
import { useProfileUiStore } from '../stores/useProfileUiStore';
import type {
  AlterarPerfilEntrada,
  PerfilComunitarioAlteracaoDto,
} from '../types/profile.types';

interface FormularioPerfil {
  apelido: string;
  cidade: string;
  descricao: string;
  foto: string;
  preferenciasPublicas: string;
  decksFavoritosVisiveis: boolean;
}

function paraValoresFormulario(perfil: PerfilComunitarioAlteracaoDto): FormularioPerfil {
  return {
    apelido: perfil.apelido,
    cidade: perfil.cidade ?? '',
    descricao: perfil.descricao ?? '',
    foto: perfil.foto ?? '',
    preferenciasPublicas: perfil.preferenciasPublicas ?? '',
    decksFavoritosVisiveis: perfil.decksFavoritosVisiveis,
  };
}

export function EditProfileModal({
  perfil,
  aberto,
  emPagina = false,
  aoFechar,
}: {
  perfil: PerfilComunitarioAlteracaoDto;
  aberto: boolean;
  emPagina?: boolean;
  aoFechar?: () => void;
}) {
  const fecharModalEdicao = useProfileUiStore((estado) => estado.fecharModalEdicao);
  const alterarPerfil = useAlterarPerfil(perfil.id);
  const [editandoFoto, definirEditandoFoto] = useState(false);
  const inputFotoRef = useRef<HTMLInputElement | null>(null);

  const {
    register,
    handleSubmit,
    reset,
    watch,
    setValue,
    formState: { errors },
  } = useForm<FormularioPerfil>({
    defaultValues: paraValoresFormulario(perfil),
  });

  useEffect(() => {
    if (aberto || emPagina) {
      reset(paraValoresFormulario(perfil));
      definirEditandoFoto(false);
    }
  }, [aberto, emPagina, perfil, reset]);

  if (!aberto && !emPagina) {
    return null;
  }

  const descricaoAtual = watch('descricao') ?? '';
  const fotoAtual = watch('foto') ?? '';
  const { ref: registerFotoRef, ...registerFotoProps } = register('foto');

  function focarAlterarFoto() {
    definirEditandoFoto(true);
    setTimeout(() => inputFotoRef.current?.focus(), 0);
  }

  function cancelar() {
    reset(paraValoresFormulario(perfil));
    if (aoFechar) {
      aoFechar();
    } else {
      fecharModalEdicao();
    }
  }

  async function aoSubmeter(dados: FormularioPerfil) {
    const entrada: AlterarPerfilEntrada = {
      apelido: dados.apelido.trim(),
      cidade: dados.cidade.trim() || null,
      descricao: dados.descricao.trim() || null,
      foto: dados.foto.trim() || null,
      preferenciasPublicas: dados.preferenciasPublicas.trim() || null,
      decksFavoritosVisiveis: dados.decksFavoritosVisiveis,
    };

    try {
      await alterarPerfil.mutateAsync(entrada);
      if (aoFechar) {
        aoFechar();
      } else {
        fecharModalEdicao();
      }
    } catch {
      // Erro publicado pelo hook `useAlterarPerfil` via `useToastStore`.
    }
  }

  const conteudo = (
    <div className="w-full max-w-xl overflow-hidden rounded-2xl border border-ice-border bg-pure-white shadow-level-4">
      <div className="flex items-center justify-between border-b border-ice-border px-space-lg py-space-md">
        <div className="flex items-center gap-space-xs">
          <Icon nome="edit_square" className="text-[22px] text-ocean-blue" />
          <h2 className="font-headline-md text-headline-md text-deep-navy">Editar Perfil</h2>
        </div>
        <button
          type="button"
          aria-label="Fechar edição"
          onClick={cancelar}
          className="rounded-lg p-1.5 text-secondary transition-colors hover:bg-surface-container-low hover:text-deep-navy"
        >
          <Icon nome="close" className="text-[20px]" />
        </button>
      </div>

      <form onSubmit={handleSubmit(aoSubmeter)} noValidate className="space-y-space-md p-space-lg">
        <div className="space-y-3 rounded-xl border border-ice-border bg-surface-container-low/60 p-space-md">
          <div className="flex flex-col gap-space-md sm:flex-row sm:items-center">
            <div className="relative h-16 w-16 flex-shrink-0">
              <Avatar
                apelido={perfil.apelido}
                foto={fotoAtual.trim() || null}
                className="h-16 w-16"
              />
              <button
                type="button"
                aria-label="Alterar imagem de perfil"
                onClick={focarAlterarFoto}
                className="absolute right-0 bottom-0 flex h-6 w-6 items-center justify-center rounded-full border-2 border-pure-white bg-ocean-blue text-pure-white shadow-sm transition-colors hover:bg-deep-navy"
              >
                <Icon nome="photo_camera" className="text-[13px]" />
              </button>
            </div>
            <div className="flex-1 space-y-1.5">
              <p className="font-headline-sm text-sm font-semibold text-deep-navy">Foto de Perfil</p>
              <p className="font-body-sm text-xs text-text-muted">
                PNG, JPG ou GIF recomendados até 5MB.
              </p>
              <div className="flex flex-wrap items-center gap-2 pt-0.5">
                <button
                  type="button"
                  onClick={focarAlterarFoto}
                  className="rounded-lg bg-sky-tint px-3 py-1 font-label-sm text-label-sm font-semibold text-ocean-blue transition-colors hover:bg-ocean-blue hover:text-pure-white"
                >
                  Alterar Foto
                </button>
                <button
                  type="button"
                  onClick={() => setValue('foto', '', { shouldDirty: true })}
                  className="rounded-lg border border-steel-border bg-pure-white px-3 py-1 font-label-sm text-label-sm text-secondary transition-colors hover:bg-surface-container"
                >
                  Remover
                </button>
              </div>
            </div>
          </div>

          {editandoFoto && (
            <div>
              <label
                htmlFor="perfil-foto"
                className="mb-1 block font-label-sm text-[11px] font-bold tracking-wider text-secondary uppercase"
              >
                URL da Foto de Perfil
              </label>
              <input
                id="perfil-foto"
                type="text"
                {...registerFotoProps}
                ref={(el) => {
                  registerFotoRef(el);
                  inputFotoRef.current = el;
                }}
                placeholder="Ex.: avatar-luffy.png"
                className="w-full rounded-lg bg-pure-white px-3 py-1.5 font-body-sm text-body-sm text-deep-navy ring-1 ring-steel-border outline-none focus:ring-2 focus:ring-ocean-blue"
              />
            </div>
          )}
        </div>

        <div>
          <label
            htmlFor="perfil-apelido"
            className="block font-label-sm text-label-sm font-bold tracking-wider text-secondary uppercase"
          >
            Apelido Comunitário *
          </label>
          <div className="relative mt-1 flex items-center">
            <span className="pointer-events-none absolute left-3 font-mono text-sm font-bold text-ocean-blue">
              @
            </span>
            <input
              id="perfil-apelido"
              type="text"
              {...register('apelido', {
                validate: (valor) => valor.trim().length > 0 || 'O apelido é obrigatório.',
              })}
              className="w-full rounded-lg bg-surface-container-low py-2.5 pr-3 pl-8 font-body-md text-body-md text-deep-navy ring-1 ring-steel-border outline-none focus:bg-pure-white focus:ring-2 focus:ring-ocean-blue"
            />
          </div>
          {errors.apelido ? (
            <p role="alert" className="mt-1 font-body-sm text-body-sm font-semibold text-error">
              {errors.apelido.message}
            </p>
          ) : (
            <p className="mt-1 font-body-sm text-body-sm text-text-muted">
              Seu identificador único para amigos, trocas e cotações.
            </p>
          )}
        </div>

        <div>
          <label
            htmlFor="perfil-cidade"
            className="block font-label-sm text-label-sm font-bold tracking-wider text-secondary uppercase"
          >
            CIDADE E ESTADO
          </label>
          <div className="relative mt-1 flex items-center">
            <Icon
              nome="location_on"
              className="pointer-events-none absolute left-3 text-[18px] text-secondary"
            />
            <input
              id="perfil-cidade"
              type="text"
              {...register('cidade')}
              placeholder="Ex.: São Paulo, SP"
              className="w-full rounded-lg bg-surface-container-low py-2.5 pr-3 pl-9 font-body-md text-body-md text-deep-navy ring-1 ring-steel-border outline-none focus:bg-pure-white focus:ring-2 focus:ring-ocean-blue"
            />
          </div>
        </div>

        <div>
          <div className="flex items-center justify-between">
            <label
              htmlFor="perfil-descricao"
              className="block font-label-sm text-label-sm font-bold tracking-wider text-secondary uppercase"
            >
              BIO / DESCRIÇÃO DE PERFIL
            </label>
            <span className="font-label-sm text-label-sm text-secondary">
              {descricaoAtual.length} / 200
            </span>
          </div>
          <textarea
            id="perfil-descricao"
            rows={3}
            maxLength={200}
            {...register('descricao')}
            className="mt-1 w-full rounded-lg bg-surface-container-low px-3 py-2 font-body-md text-body-md text-deep-navy ring-1 ring-steel-border outline-none focus:bg-pure-white focus:ring-2 focus:ring-ocean-blue"
          />
        </div>

        <div className="space-y-3 border-t border-ice-border pt-3">
          <h3 className="font-label-sm text-label-sm font-bold tracking-wider text-secondary uppercase">
            VISIBILIDADE E PREFERÊNCIAS
          </h3>

          <div>
            <label
              htmlFor="perfil-preferencias"
              className="block font-label-sm text-label-sm font-bold tracking-wider text-secondary uppercase"
            >
              Preferências Públicas
            </label>
            <input
              id="perfil-preferencias"
              type="text"
              {...register('preferenciasPublicas')}
              placeholder="Ex.: Trocas presenciais, torneios locais"
              className="mt-1 w-full rounded-lg bg-surface-container-low px-3 py-2.5 font-body-md text-body-md text-deep-navy ring-1 ring-steel-border outline-none focus:bg-pure-white focus:ring-2 focus:ring-ocean-blue"
            />
          </div>

          <label className="flex cursor-pointer items-start gap-3 rounded-xl border border-ice-border bg-surface-container-low/40 p-3.5">
            <input
              type="checkbox"
              {...register('decksFavoritosVisiveis')}
              className="mt-1 h-4 w-4 rounded border-steel-border text-ocean-blue"
            />
            <span>
              <span className="block font-label-md text-label-md font-semibold text-deep-navy">
                Exibir Decks Favoritos no perfil
              </span>
              <span className="block font-body-sm text-body-sm text-text-muted">
                Mostra suas listas ativas no formato oficial Bandai para outros colecionadores.
              </span>
            </span>
          </label>
        </div>

        <div className="flex justify-end gap-space-sm border-t border-ice-border pt-space-md">
          <button
            type="button"
            onClick={cancelar}
            className="rounded-lg bg-surface-container-low px-4 py-2.5 font-label-md text-label-md font-semibold text-secondary transition-colors hover:bg-surface-container hover:text-deep-navy"
          >
            Cancelar
          </button>
          <button
            type="submit"
            disabled={alterarPerfil.isPending}
            className="inline-flex items-center gap-1.5 rounded-lg bg-ocean-blue px-5 py-2.5 font-label-md text-label-md font-semibold text-pure-white shadow-sm transition-colors hover:bg-deep-navy disabled:opacity-50"
          >
            <Icon nome="check" className="text-[18px]" />
            <span>Salvar Alterações</span>
          </button>
        </div>
      </form>
    </div>
  );

  if (emPagina) {
    return <div className="mx-auto max-w-2xl py-space-md">{conteudo}</div>;
  }

  return (
    <div
      role="dialog"
      aria-modal="true"
      aria-label="Editar Perfil"
      className="fixed inset-0 z-50 flex items-center justify-center overflow-y-auto bg-deep-navy/60 p-4 backdrop-blur-sm"
    >
      {conteudo}
    </div>
  );
}
