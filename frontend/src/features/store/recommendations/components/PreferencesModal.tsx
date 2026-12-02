import { useEffect, useRef, useState } from 'react';
import { useForm } from 'react-hook-form';
import { Icon } from '../../../../components/ui/Icon';
import { mensagemErro } from '../../../../lib/api';
import { useRecommendationsUiStore } from '../../../../stores/recommendationsUiStore';
import {
  useRemoverPreferenciasRecomendacao,
  useSalvarPreferenciasRecomendacao,
} from '../api/recommendationsQueries';
import type {
  OpcoesFiltroRecurso,
  PreferenciasUsuarioRecurso,
} from '../types/recommendations.types';

const COLECOES_BASE = ['OP-01', 'OP-02', 'OP-03', 'OP-04', 'OP-05', 'OP-06', 'OP-07'];
const CORES_BASE = ['Vermelho', 'Verde', 'Azul', 'Roxo', 'Preto', 'Amarelo'];
const TIPOS_BASE = ['Leader', 'Character', 'Event', 'Stage'];
const RARIDADES_BASE = ['L', 'SEC', 'SR', 'R', 'UC', 'C'];

interface FormularioPreferencias {
  precoMinimo: string;
  precoMaximo: string;
}

function mesclarOpcoes(base: string[], dinamicas: string[], salvas: string[]): string[] {
  const mapa = new Map<string, string>();
  for (const item of [...base, ...dinamicas, ...salvas]) {
    const limpo = item.trim();
    if (limpo && !mapa.has(limpo.toLowerCase())) {
      mapa.set(limpo.toLowerCase(), limpo);
    }
  }
  return Array.from(mapa.values());
}

function alternarItem(lista: string[], valor: string): string[] {
  if (lista.some((item) => item.toLowerCase() === valor.toLowerCase())) {
    return lista.filter((item) => item.toLowerCase() !== valor.toLowerCase());
  }
  return [...lista, valor];
}

function parseNumeroOpcional(texto: string): {
  informado: boolean;
  valor: number | null;
  invalido: boolean;
} {
  const limpo = texto.trim().replace(',', '.');
  if (!limpo) {
    return { informado: false, valor: null, invalido: false };
  }
  const numero = Number(limpo);
  if (!Number.isFinite(numero)) {
    return { informado: true, valor: null, invalido: true };
  }
  return { informado: true, valor: numero, invalido: false };
}

export function PreferencesModal({
  preferencias,
  opcoesFiltro,
  podeExcluir = true,
}: {
  preferencias: PreferenciasUsuarioRecurso;
  opcoesFiltro: OpcoesFiltroRecurso;
  podeExcluir?: boolean;
}) {
  const modalAberto = useRecommendationsUiStore((s) => s.modalPreferenciasAberto);
  const fecharModal = useRecommendationsUiStore((s) => s.fecharModalPreferencias);

  const salvarPreferencias = useSalvarPreferenciasRecomendacao();
  const removerPreferencias = useRemoverPreferenciasRecomendacao();

  const [colecoes, definirColecoes] = useState<string[]>([]);
  const [cores, definirCores] = useState<string[]>([]);
  const [tipos, definirTipos] = useState<string[]>([]);
  const [raridades, definirRaridades] = useState<string[]>([]);
  const [erroFormulario, definirErroFormulario] = useState<string | null>(null);

  const { register, handleSubmit, reset } = useForm<FormularioPreferencias>({
    defaultValues: {
      precoMinimo: '',
      precoMaximo: '',
    },
  });

  const estavaAbertoRef = useRef(false);

  useEffect(() => {
    const abriuAgora = modalAberto && !estavaAbertoRef.current;
    estavaAbertoRef.current = modalAberto;
    if (!abriuAgora) {
      return;
    }
    definirColecoes(preferencias.colecoes);
    definirCores(preferencias.cores);
    definirTipos(preferencias.tipos);
    definirRaridades(preferencias.raridades);
    definirErroFormulario(null);
    reset({
      precoMinimo: preferencias.precoMinimo !== null ? String(preferencias.precoMinimo) : '',
      precoMaximo: preferencias.precoMaximo !== null ? String(preferencias.precoMaximo) : '',
    });
  }, [modalAberto, preferencias, reset]);

  if (!modalAberto) {
    return null;
  }

  const opcoesColecoes = mesclarOpcoes(COLECOES_BASE, opcoesFiltro.colecoes, preferencias.colecoes);
  const opcoesCores = mesclarOpcoes(CORES_BASE, opcoesFiltro.cores, preferencias.cores);
  const opcoesTipos = mesclarOpcoes(TIPOS_BASE, opcoesFiltro.tipos, preferencias.tipos);
  const opcoesRaridades = mesclarOpcoes(
    RARIDADES_BASE,
    opcoesFiltro.raridades,
    preferencias.raridades,
  );

  const mutacaoPendente = salvarPreferencias.isPending || removerPreferencias.isPending;
  const semSelecao =
    colecoes.length === 0 &&
    cores.length === 0 &&
    tipos.length === 0 &&
    raridades.length === 0 &&
    !preferencias.cadastradas;

  async function aoSubmeter(dados: FormularioPreferencias) {
    const min = parseNumeroOpcional(dados.precoMinimo);
    const max = parseNumeroOpcional(dados.precoMaximo);

    if (min.invalido || max.invalido) {
      definirErroFormulario('Informe valores numéricos válidos para a faixa de preço.');
      return;
    }
    if (min.valor !== null && min.valor < 0) {
      definirErroFormulario('O preço mínimo não pode ser negativo.');
      return;
    }
    if (max.valor !== null && max.valor < 0) {
      definirErroFormulario('O preço máximo não pode ser negativo.');
      return;
    }
    if (min.informado !== max.informado) {
      definirErroFormulario('A faixa de preço exige mínimo e máximo informados em conjunto.');
      return;
    }
    if (min.valor !== null && max.valor !== null && min.valor > max.valor) {
      definirErroFormulario('O preço mínimo não pode ser maior que o preço máximo.');
      return;
    }

    definirErroFormulario(null);

    try {
      await salvarPreferencias.mutateAsync({
        colecoes,
        cores,
        tipos,
        raridades,
        precoMinimo: min.valor,
        precoMaximo: max.valor,
      });
      fecharModal();
    } catch (erro) {
      definirErroFormulario(mensagemErro(erro));
    }
  }

  async function aoRemoverTudo() {
    definirErroFormulario(null);
    try {
      await removerPreferencias.mutateAsync();
      fecharModal();
    } catch (erro) {
      definirErroFormulario(mensagemErro(erro));
    }
  }

  return (
    <div
      role="dialog"
      aria-modal="true"
      aria-labelledby="titulo-modal-preferencias"
      className="fixed inset-0 z-50 flex items-center justify-center overflow-y-auto bg-deep-navy/55 p-4 backdrop-blur-sm"
    >
      <div className="my-auto flex max-h-[92vh] w-full max-w-2xl flex-col overflow-hidden rounded-2xl border border-ice-border bg-pure-white shadow-level-4">
        <div className="flex items-start justify-between gap-space-sm border-b border-ice-border px-space-lg py-space-md">
          <div className="space-y-1">
            <div className="inline-flex items-center gap-1.5 font-label-sm text-[11px] font-bold tracking-wider text-ocean-blue uppercase">
              <Icon nome="tune" className="text-[16px]" />
              <span>ALGORITMO DE AFINIDADE • R-P10</span>
            </div>
            <h2
              id="titulo-modal-preferencias"
              className="font-headline-lg text-headline-lg text-deep-navy"
            >
              Personalizar Recomendações
            </h2>
            <p className="font-body-sm text-body-sm text-text-muted">
              Selecione múltiplos valores por critério (semântica OU). Atributos deixados em branco
              não reduzem sua pontuação de compatibilidade.
            </p>
          </div>
          <button
            type="button"
            aria-label="Fechar modal de preferências"
            onClick={fecharModal}
            className="rounded-lg p-1.5 text-secondary transition-colors hover:bg-surface-container-low hover:text-deep-navy"
          >
            <Icon nome="close" className="text-[20px]" />
          </button>
        </div>

        <form
          onSubmit={handleSubmit(aoSubmeter)}
          noValidate
          className="flex flex-1 flex-col overflow-y-auto"
        >
          <div className="space-y-5 p-space-lg">
            <fieldset className="space-y-2">
              <legend className="font-label-sm text-xs font-bold tracking-wider text-secondary uppercase">
                Coleções
              </legend>
              <div className="flex flex-wrap gap-2">
                {opcoesColecoes.map((colecao) => {
                  const ativo = colecoes.some((c) => c.toLowerCase() === colecao.toLowerCase());
                  return (
                    <button
                      key={colecao}
                      type="button"
                      aria-pressed={ativo}
                      onClick={() => definirColecoes((atual) => alternarItem(atual, colecao))}
                      className={`rounded-full px-3 py-1 font-label-sm text-xs font-semibold transition-colors ${
                        ativo
                          ? 'bg-deep-navy text-pure-white'
                          : 'bg-surface-container-low text-secondary hover:bg-sky-tint hover:text-deep-navy'
                      }`}
                    >
                      {colecao}
                    </button>
                  );
                })}
              </div>
            </fieldset>

            <fieldset className="space-y-2">
              <legend className="font-label-sm text-xs font-bold tracking-wider text-secondary uppercase">
                Cores
              </legend>
              <div className="flex flex-wrap gap-2">
                {opcoesCores.map((cor) => {
                  const ativo = cores.some((c) => c.toLowerCase() === cor.toLowerCase());
                  return (
                    <button
                      key={cor}
                      type="button"
                      aria-pressed={ativo}
                      onClick={() => definirCores((atual) => alternarItem(atual, cor))}
                      className={`rounded-full px-3 py-1 font-label-sm text-xs font-semibold transition-colors ${
                        ativo
                          ? 'bg-deep-navy text-pure-white'
                          : 'bg-surface-container-low text-secondary hover:bg-sky-tint hover:text-deep-navy'
                      }`}
                    >
                      {cor}
                    </button>
                  );
                })}
              </div>
            </fieldset>

            <fieldset className="space-y-2">
              <legend className="font-label-sm text-xs font-bold tracking-wider text-secondary uppercase">
                Tipos de Carta
              </legend>
              <div className="flex flex-wrap gap-2">
                {opcoesTipos.map((tipo) => {
                  const ativo = tipos.some((t) => t.toLowerCase() === tipo.toLowerCase());
                  return (
                    <button
                      key={tipo}
                      type="button"
                      aria-pressed={ativo}
                      onClick={() => definirTipos((atual) => alternarItem(atual, tipo))}
                      className={`rounded-full px-3 py-1 font-label-sm text-xs font-semibold transition-colors ${
                        ativo
                          ? 'bg-deep-navy text-pure-white'
                          : 'bg-surface-container-low text-secondary hover:bg-sky-tint hover:text-deep-navy'
                      }`}
                    >
                      {tipo}
                    </button>
                  );
                })}
              </div>
            </fieldset>

            <fieldset className="space-y-2">
              <legend className="font-label-sm text-xs font-bold tracking-wider text-secondary uppercase">
                Raridades
              </legend>
              <div className="flex flex-wrap gap-2">
                {opcoesRaridades.map((raridade) => {
                  const ativo = raridades.some((r) => r.toLowerCase() === raridade.toLowerCase());
                  return (
                    <button
                      key={raridade}
                      type="button"
                      aria-pressed={ativo}
                      onClick={() => definirRaridades((atual) => alternarItem(atual, raridade))}
                      className={`rounded-lg border px-3 py-1 font-label-sm text-xs font-bold transition-colors ${
                        ativo
                          ? 'border-deep-navy bg-deep-navy text-pure-white'
                          : 'border-ice-border bg-surface-container-low text-deep-navy hover:border-ocean-blue'
                      }`}
                    >
                      {raridade}
                    </button>
                  );
                })}
              </div>
            </fieldset>

            <fieldset className="space-y-2">
              <legend className="font-label-sm text-xs font-bold tracking-wider text-secondary uppercase">
                Faixa de Preço (R$)
              </legend>
              <div className="grid grid-cols-1 gap-3 sm:grid-cols-2">
                <div>
                  <label
                    htmlFor="pref-preco-minimo"
                    className="block font-label-sm text-xs font-semibold text-deep-navy"
                  >
                    Preço Mínimo (R$)
                  </label>
                  <input
                    id="pref-preco-minimo"
                    type="number"
                    step="0.01"
                    placeholder="Ex: 10.00"
                    {...register('precoMinimo', {
                      onChange: () => definirErroFormulario(null),
                    })}
                    className="mt-1 w-full rounded-lg bg-pure-white px-3 py-2 font-tabular-stat text-sm text-deep-navy ring-1 ring-steel-border outline-none focus:ring-2 focus:ring-ocean-blue"
                  />
                </div>
                <div>
                  <label
                    htmlFor="pref-preco-maximo"
                    className="block font-label-sm text-xs font-semibold text-deep-navy"
                  >
                    Preço Máximo (R$)
                  </label>
                  <input
                    id="pref-preco-maximo"
                    type="number"
                    step="0.01"
                    placeholder="Ex: 80.00"
                    {...register('precoMaximo', {
                      onChange: () => definirErroFormulario(null),
                    })}
                    className="mt-1 w-full rounded-lg bg-pure-white px-3 py-2 font-tabular-stat text-sm text-deep-navy ring-1 ring-steel-border outline-none focus:ring-2 focus:ring-ocean-blue"
                  />
                </div>
              </div>
            </fieldset>

            {erroFormulario && (
              <div
                role="alert"
                className="flex items-center gap-2 rounded-xl bg-error-container px-3.5 py-2.5 font-body-sm text-xs font-semibold text-on-error-container"
              >
                <Icon nome="error" className="text-[18px] text-error" />
                <span>{erroFormulario}</span>
              </div>
            )}
          </div>

          <div className="flex flex-wrap items-center justify-between gap-space-sm border-t border-ice-border bg-surface-container-low/40 px-space-lg py-space-md">
            {podeExcluir ? (
              <button
                type="button"
                disabled={mutacaoPendente || semSelecao}
                onClick={aoRemoverTudo}
                className="inline-flex items-center gap-1 rounded-lg px-3 py-2 font-label-md text-xs font-semibold text-error transition-colors hover:bg-error-container/40 disabled:cursor-not-allowed disabled:opacity-40"
              >
                <Icon nome="delete_sweep" className="text-[16px]" />
                <span>Remover Tudo</span>
              </button>
            ) : (
              <span />
            )}

            <div className="flex items-center gap-space-sm">
              <button
                type="button"
                onClick={fecharModal}
                className="rounded-lg bg-surface-container px-4 py-2 font-label-md text-label-md font-semibold text-secondary transition-colors hover:bg-surface-container-high hover:text-deep-navy"
              >
                Cancelar
              </button>
              <button
                type="submit"
                disabled={mutacaoPendente}
                className="inline-flex items-center gap-1.5 rounded-lg bg-ocean-blue px-5 py-2 font-label-md text-label-md font-semibold text-pure-white shadow-sm transition-colors hover:bg-deep-navy disabled:cursor-not-allowed disabled:opacity-50"
              >
                <Icon nome="save" className="text-[18px]" />
                <span>{salvarPreferencias.isPending ? 'Salvando...' : 'Salvar Preferências'}</span>
              </button>
            </div>
          </div>
        </form>
      </div>
    </div>
  );
}
