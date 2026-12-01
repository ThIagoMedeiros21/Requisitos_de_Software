import { useQuery } from '@tanstack/react-query';
import { useEffect, useState } from 'react';
import { useForm } from 'react-hook-form';
import { Icon } from '../../../../components/ui/Icon';
import { useOpeningsUiStore } from '../../../../stores/openingsUiStore';
import {
  consultaAnimeThemesAdmin,
  useAlterarAberturaAdmin,
  useIncluirAberturaAdmin,
} from '../api/adminOpeningsQueries';
import type {
  AberturaAdminDto,
  SalvarAberturaEntrada,
  SugestaoAnimeThemesDto,
} from '../types/adminOpenings.types';

interface FormularioAbertura {
  numero: string;
  nome: string;
  artista: string;
  episodios: string;
  imagem: string;
  video: string;
  ativa: boolean;
}

function paraFormulario(abertura: AberturaAdminDto | null): FormularioAbertura {
  if (!abertura) {
    return {
      numero: '',
      nome: '',
      artista: '',
      episodios: '',
      imagem: '',
      video: '',
      ativa: true,
    };
  }
  return {
    numero: String(abertura.numero),
    nome: abertura.nome,
    artista: abertura.artista,
    episodios: abertura.episodios,
    imagem: abertura.imagem,
    video: abertura.video,
    ativa: abertura.ativa,
  };
}

export function AdminOpeningFormModal() {
  const aberto = useOpeningsUiStore((estado) => estado.modalAdminAberto);
  const emEdicao = useOpeningsUiStore((estado) => estado.aberturaEmEdicao);
  const fechar = useOpeningsUiStore((estado) => estado.fecharModalAdmin);

  const incluir = useIncluirAberturaAdmin();
  const alterar = useAlterarAberturaAdmin();

  const [urlPrevia, definirUrlPrevia] = useState<string | null>(null);
  const [erroPrevia, definirErroPrevia] = useState(false);

  const [termoAutocomplete, definirTermoAutocomplete] = useState('');
  const [termoDebounced, definirTermoDebounced] = useState('');
  const [dropdownAberto, definirDropdownAberto] = useState(false);
  const [verificadoAnimeThemes, definirVerificadoAnimeThemes] = useState(false);
  const [edicaoManualLiberada, definirEdicaoManualLiberada] = useState(false);

  const {
    register,
    handleSubmit,
    reset,
    watch,
    setValue,
    formState: { errors },
  } = useForm<FormularioAbertura>({
    defaultValues: paraFormulario(emEdicao),
  });

  useEffect(() => {
    if (aberto) {
      reset(paraFormulario(emEdicao));
      definirUrlPrevia(emEdicao?.imagem ?? null);
      definirErroPrevia(false);
      definirTermoAutocomplete('');
      definirTermoDebounced('');
      definirDropdownAberto(false);
      definirVerificadoAnimeThemes(false);
      definirEdicaoManualLiberada(false);
    }
  }, [aberto, emEdicao, reset]);

  useEffect(() => {
    const limpo = termoAutocomplete.trim();
    if (!limpo) {
      definirTermoDebounced('');
      return;
    }
    const timer = window.setTimeout(() => {
      definirTermoDebounced(limpo);
    }, 200);
    return () => window.clearTimeout(timer);
  }, [termoAutocomplete]);

  const sugestoesQuery = useQuery({
    ...consultaAnimeThemesAdmin(termoDebounced),
    enabled: aberto && termoDebounced.length >= 1,
    retry: false,
    throwOnError: false,
  });

  if (!aberto) {
    return null;
  }

  const imagemDigitada = watch('imagem') ?? '';
  const pendente = incluir.isPending || alterar.isPending;
  const camposBloqueados = verificadoAnimeThemes && !edicaoManualLiberada;
  const sugestoes = sugestoesQuery.data ?? [];

  function selecionarSugestao(item: SugestaoAnimeThemesDto) {
    setValue('numero', String(item.numero), { shouldValidate: true, shouldDirty: true });
    setValue('nome', item.nome, { shouldValidate: true, shouldDirty: true });
    setValue('artista', item.artista, { shouldValidate: true, shouldDirty: true });
    setValue('episodios', item.episodios, { shouldValidate: true, shouldDirty: true });
    setValue('imagem', item.imagem, { shouldValidate: true, shouldDirty: true });
    setValue('video', item.video, { shouldValidate: true, shouldDirty: true });
    definirUrlPrevia(item.imagem);
    definirErroPrevia(false);
    definirVerificadoAnimeThemes(true);
    definirEdicaoManualLiberada(false);
    definirTermoAutocomplete(`OP ${String(item.numero).padStart(2, '0')} — ${item.nome}`);
    definirDropdownAberto(false);
  }

  function testarPrevia() {
    definirErroPrevia(false);
    definirUrlPrevia(imagemDigitada.trim() || null);
  }

  async function aoSubmeter(dados: FormularioAbertura) {
    const entrada: SalvarAberturaEntrada = {
      numero: Number.parseInt(dados.numero, 10),
      nome: dados.nome.trim(),
      artista: dados.artista.trim(),
      episodios: dados.episodios.trim(),
      imagem: dados.imagem.trim(),
      video: dados.video.trim(),
      ativa: dados.ativa,
    };

    try {
      if (emEdicao) {
        await alterar.mutateAsync({ id: emEdicao.id, entrada });
      } else {
        await incluir.mutateAsync(entrada);
      }
      fechar();
    } catch {
      // Erro já publicado pelos hooks via toast.
    }
  }

  const classeCampo = `mt-1 w-full rounded-lg px-3 py-2 font-body-md text-body-md text-deep-navy ring-1 ring-steel-border outline-none focus:bg-pure-white focus:ring-2 focus:ring-ocean-blue ${
    camposBloqueados ? 'bg-surface-container/70 text-secondary' : 'bg-surface-container-low'
  }`;

  return (
    <div
      role="dialog"
      aria-modal="true"
      aria-labelledby="titulo-form-abertura-admin"
      className="fixed inset-0 z-50 flex items-center justify-center overflow-y-auto bg-deep-navy/60 p-4 backdrop-blur-sm"
    >
      <div className="my-auto w-full max-w-2xl overflow-hidden rounded-2xl border border-ice-border bg-pure-white shadow-level-4">
        <div className="flex items-start justify-between gap-2 border-b border-ice-border px-space-lg py-space-md">
          <div className="flex items-start gap-3">
            <span className="flex h-10 w-10 flex-shrink-0 items-center justify-center rounded-xl bg-sky-tint p-2 text-ocean-blue">
              <Icon nome="library_music" className="text-[22px]" />
            </span>
            <div>
              <h2
                id="titulo-form-abertura-admin"
                className="font-headline-md text-headline-md text-deep-navy"
              >
                {emEdicao ? 'Editar abertura' : 'Cadastrar abertura'}
              </h2>
              <p className="mt-0.5 font-body-sm text-body-sm text-text-muted">
                {emEdicao
                  ? 'Atualize os metadados oficiais AnimeThemes da abertura selecionada'
                  : 'Busque no catálogo oficial AnimeThemes ou preencha a base canônica de One Piece'}
              </p>
            </div>
          </div>
          <button
            type="button"
            aria-label="Fechar formulário de abertura"
            onClick={fechar}
            className="rounded-lg p-1.5 text-secondary transition-colors hover:bg-surface-container-low hover:text-deep-navy"
          >
            <Icon nome="close" className="text-[20px]" />
          </button>
        </div>

        <form onSubmit={handleSubmit(aoSubmeter)} noValidate className="space-y-space-md p-space-lg">
          {/* Bloco Autocomplete Oficial AnimeThemes (GoF Proxy no backend) */}
          <div className="space-y-2.5 rounded-xl border border-sky-tint bg-status-positive-bg/45 p-4">
            <div className="flex flex-wrap items-center justify-between gap-2">
              <div className="flex items-center gap-1.5">
                <Icon nome="travel_explore" className="text-[18px] text-ocean-blue" />
                <label
                  htmlFor="autocomplete-animethemes"
                  className="font-label-sm text-xs font-bold tracking-wider text-ocean-blue uppercase"
                >
                  Autocomplete Oficial AnimeThemes
                </label>
              </div>

              {verificadoAnimeThemes && (
                <div className="flex flex-wrap items-center gap-2">
                  <span className="inline-flex items-center gap-1 rounded-full bg-status-positive-bg px-2.5 py-0.5 font-label-sm text-[11px] font-bold text-status-positive-text">
                    <Icon nome="verified" preenchido className="text-[14px]" />
                    <span>Verificado via AnimeThemes</span>
                  </span>
                  {!edicaoManualLiberada && (
                    <button
                      type="button"
                      onClick={() => definirEdicaoManualLiberada(true)}
                      className="font-label-sm text-xs font-semibold text-ocean-blue underline underline-offset-2 hover:text-deep-navy"
                    >
                      Permitir edição manual
                    </button>
                  )}
                </div>
              )}
            </div>

            <div className="relative">
              <Icon
                nome="search"
                className="pointer-events-none absolute top-2.5 left-3 text-[18px] text-secondary"
              />
              <input
                id="autocomplete-animethemes"
                type="search"
                value={termoAutocomplete}
                onFocus={() => definirDropdownAberto(true)}
                onChange={(evento) => {
                  definirTermoAutocomplete(evento.target.value);
                  definirDropdownAberto(true);
                }}
                placeholder="Pesquise por número (ex: 20, OP26), nome (We Are, Hope) ou artista..."
                className="w-full rounded-lg bg-pure-white py-2 pr-3 pl-9 font-body-sm text-body-sm text-deep-navy ring-1 ring-steel-border outline-none focus:ring-2 focus:ring-ocean-blue"
              />

              {dropdownAberto && termoDebounced.length >= 1 && (
                <div
                  role="listbox"
                  aria-label="Sugestões oficiais AnimeThemes"
                  className="absolute right-0 left-0 z-20 mt-1.5 max-h-56 overflow-y-auto rounded-xl border border-ice-border bg-pure-white p-1.5 shadow-level-3"
                >
                  {sugestoesQuery.isLoading ? (
                    <p className="px-3 py-2 font-body-sm text-xs text-text-muted">
                      Consultando catálogo oficial AnimeThemes...
                    </p>
                  ) : sugestoes.length === 0 ? (
                    <p className="px-3 py-2 font-body-sm text-xs text-text-muted">
                      Nenhuma abertura oficial encontrada para &ldquo;{termoDebounced}&rdquo;.
                    </p>
                  ) : (
                    sugestoes.map((item) => (
                      <button
                        key={`${item.numero}-${item.nome}`}
                        type="button"
                        role="option"
                        aria-selected={false}
                        onClick={() => selecionarSugestao(item)}
                        className="flex w-full items-center justify-between gap-2 rounded-lg px-3 py-2 text-left transition-colors hover:bg-sky-tint/60"
                      >
                        <div className="min-w-0">
                          <p className="truncate font-headline-sm text-sm text-deep-navy">
                            Op. {String(item.numero).padStart(2, '0')} — {item.nome}
                          </p>
                          <p className="truncate font-body-sm text-xs text-text-muted">
                            {item.artista} • Ep. {item.episodios}
                          </p>
                        </div>
                        <div className="flex flex-shrink-0 items-center gap-1.5">
                          {item.jaCadastrada && (
                            <span className="rounded-full bg-status-warning-bg px-2 py-0.5 font-label-sm text-[10px] font-semibold text-status-warning-text">
                              Já cadastrada
                            </span>
                          )}
                          <span className="rounded bg-surface-container px-2 py-0.5 font-mono text-[10px] text-secondary">
                            OP{String(item.numero).padStart(2, '0')}
                          </span>
                        </div>
                      </button>
                    ))
                  )}
                </div>
              )}
            </div>
          </div>

          <div className="grid grid-cols-1 gap-space-md sm:grid-cols-3">
            <div>
              <label
                htmlFor="abertura-numero"
                className="block font-label-md text-label-md font-semibold text-deep-navy"
              >
                Número da Abertura *
              </label>
              <input
                id="abertura-numero"
                type="number"
                min={1}
                readOnly={camposBloqueados}
                placeholder="Ex: 26"
                {...register('numero', {
                  validate: (valor) => {
                    const n = Number.parseInt(valor, 10);
                    return (
                      (!Number.isNaN(n) && n > 0) || 'Informe um número inteiro maior que zero.'
                    );
                  },
                })}
                className={classeCampo}
              />
              {errors.numero && (
                <p role="alert" className="mt-1 font-body-sm text-body-sm font-semibold text-error">
                  {errors.numero.message}
                </p>
              )}
            </div>

            <div className="sm:col-span-2">
              <label
                htmlFor="abertura-nome"
                className="block font-label-md text-label-md font-semibold text-deep-navy"
              >
                Nome da Abertura *
              </label>
              <input
                id="abertura-nome"
                type="text"
                readOnly={camposBloqueados}
                placeholder="Ex: UUUUUS!"
                {...register('nome', {
                  validate: (valor) =>
                    valor.trim().length > 0 || 'O nome da abertura é obrigatório.',
                })}
                className={classeCampo}
              />
              {errors.nome && (
                <p role="alert" className="mt-1 font-body-sm text-body-sm font-semibold text-error">
                  {errors.nome.message}
                </p>
              )}
            </div>
          </div>

          <div className="grid grid-cols-1 gap-space-md sm:grid-cols-2">
            <div>
              <label
                htmlFor="abertura-artista"
                className="block font-label-md text-label-md font-semibold text-deep-navy"
              >
                Artista / Intérprete *
              </label>
              <input
                id="abertura-artista"
                type="text"
                readOnly={camposBloqueados}
                placeholder="Ex: Hiroshi Kitadani"
                {...register('artista', {
                  validate: (valor) => valor.trim().length > 0 || 'O artista é obrigatório.',
                })}
                className={classeCampo}
              />
              {errors.artista && (
                <p role="alert" className="mt-1 font-body-sm text-body-sm font-semibold text-error">
                  {errors.artista.message}
                </p>
              )}
            </div>

            <div>
              <label
                htmlFor="abertura-episodios"
                className="block font-label-md text-label-md font-semibold text-deep-navy"
              >
                Episódios *
              </label>
              <input
                id="abertura-episodios"
                type="text"
                readOnly={camposBloqueados}
                placeholder="Ex: 1 a 47"
                {...register('episodios', {
                  validate: (valor) =>
                    valor.trim().length > 0 || 'A faixa de episódios é obrigatória.',
                })}
                className={classeCampo}
              />
              {errors.episodios && (
                <p role="alert" className="mt-1 font-body-sm text-body-sm font-semibold text-error">
                  {errors.episodios.message}
                </p>
              )}
            </div>
          </div>

          <div>
            <label
              htmlFor="abertura-imagem"
              className="block font-label-md text-label-md font-semibold text-deep-navy"
            >
              URL da Imagem de Capa (Aspecto 16:9) *
            </label>
            <div className="mt-1 flex gap-2">
              <input
                id="abertura-imagem"
                type="text"
                readOnly={camposBloqueados}
                placeholder="https://s4.anilist.co/file/anilistcdn/media/anime/banner/..."
                {...register('imagem', {
                  validate: (valor) =>
                    valor.trim().length > 0 || 'A imagem de capa é obrigatória.',
                })}
                className={`flex-1 rounded-lg px-3 py-2 font-body-md text-body-md text-deep-navy ring-1 ring-steel-border outline-none focus:bg-pure-white focus:ring-2 focus:ring-ocean-blue ${
                  camposBloqueados
                    ? 'bg-surface-container/70 text-secondary'
                    : 'bg-surface-container-low'
                }`}
              />
              <button
                type="button"
                onClick={testarPrevia}
                className="rounded-lg bg-surface-container px-3.5 py-2 font-label-sm text-label-sm font-semibold text-ocean-blue transition-colors hover:bg-sky-tint"
              >
                Testar Prévia
              </button>
            </div>
            {errors.imagem && (
              <p role="alert" className="mt-1 font-body-sm text-body-sm font-semibold text-error">
                {errors.imagem.message}
              </p>
            )}

            <div className="mt-2 flex h-28 items-center justify-center overflow-hidden rounded-xl border border-dashed border-steel-border bg-surface-container-low">
              {urlPrevia && !erroPrevia ? (
                <img
                  src={urlPrevia}
                  alt="Prévia da capa"
                  onError={() => definirErroPrevia(true)}
                  className="h-full w-full object-cover"
                />
              ) : erroPrevia ? (
                <span className="font-body-sm text-body-sm text-error">
                  Não foi possível carregar a imagem informada.
                </span>
              ) : (
                <div className="flex flex-col items-center gap-1 text-text-muted">
                  <Icon nome="image" className="text-[24px] text-secondary" />
                  <span className="font-body-sm text-body-sm">
                    Prévia da imagem aparecerá aqui
                  </span>
                </div>
              )}
            </div>
          </div>

          <div>
            <label
              htmlFor="abertura-video"
              className="block font-label-md text-label-md font-semibold text-deep-navy"
            >
              Referência de Vídeo Público (AnimeThemes / URL) *
            </label>
            <input
              id="abertura-video"
              type="text"
              readOnly={camposBloqueados}
              placeholder="https://v.animethemes.moe/OnePiece-OP1.webm"
              {...register('video', {
                validate: (valor) => valor.trim().length > 0 || 'A URL de vídeo é obrigatória.',
              })}
              className={classeCampo}
            />
            {errors.video && (
              <p role="alert" className="mt-1 font-body-sm text-body-sm font-semibold text-error">
                {errors.video.message}
              </p>
            )}
          </div>

          <label className="flex cursor-pointer items-start gap-3 rounded-xl border border-ice-border bg-surface-container-low/40 p-3">
            <input
              type="checkbox"
              {...register('ativa')}
              className="mt-1 h-4 w-4 rounded border-steel-border text-ocean-blue"
            />
            <span>
              <span className="block font-label-md text-label-md font-semibold text-deep-navy">
                Ativa para novas escolhas
              </span>
              <span className="block font-body-sm text-body-sm text-text-muted">
                Usuários do TCGHub poderão selecionar este tema musical em seu perfil imediatamente.
              </span>
            </span>
          </label>

          <div className="flex justify-end gap-space-sm border-t border-ice-border pt-space-md">
            <button
              type="button"
              onClick={fechar}
              className="rounded-lg bg-surface-container-low px-4 py-2.5 font-label-md text-label-md font-semibold text-secondary transition-colors hover:bg-surface-container"
            >
              Cancelar
            </button>
            <button
              type="submit"
              disabled={pendente}
              className="inline-flex items-center gap-1.5 rounded-lg bg-ocean-blue px-5 py-2.5 font-label-md text-label-md font-semibold text-pure-white shadow-sm transition-colors hover:bg-deep-navy disabled:opacity-50"
            >
              <Icon nome="check" className="text-[18px]" />
              <span>{emEdicao ? 'Salvar alterações' : 'Cadastrar abertura'}</span>
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}
