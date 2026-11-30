import { useQuery } from '@tanstack/react-query';
import { useEffect, useMemo, useState } from 'react';
import { useForm } from 'react-hook-form';
import { Icon } from '../../../../components/ui/Icon';
import { useCollectionUiStore } from '../../../../stores/collectionUiStore';
import {
  consultaCatalogoColecao,
  useAlterarItemColecao,
  useIncluirItemColecao,
} from '../api/collectionQueries';
import type { ItemColecaoPessoalDto } from '../types/collection.types';
import {
  classePontoCorCarta,
  formatarPrecoBrl,
  obterSiglaCondicao,
  obterSiglaIdioma,
} from '../utils/collectionFormatters';
import { CardFallbackIllustration } from './CardFallbackIllustration';

interface FormularioCartaColecao {
  cartaId: string;
  idioma: string;
  condicao: string;
  quantidade: string;
  observacoes: string;
}

export function AddCollectionCardModal({
  itensAtuais,
}: {
  itensAtuais: ItemColecaoPessoalDto[];
}) {
  const modalAberto = useCollectionUiStore((estado) => estado.modalAdicionarAberto);
  const itemEmEdicao = useCollectionUiStore((estado) => estado.itemEmEdicao);
  const termoBuscaModal = useCollectionUiStore((estado) => estado.termoBuscaModal);
  const colecaoFiltroModal = useCollectionUiStore((estado) => estado.colecaoFiltroModal);

  const fecharModal = useCollectionUiStore((estado) => estado.fecharModal);
  const definirTermoBuscaModal = useCollectionUiStore((estado) => estado.definirTermoBuscaModal);
  const definirColecaoFiltroModal = useCollectionUiStore(
    (estado) => estado.definirColecaoFiltroModal,
  );
  const definirFeedbackRecente = useCollectionUiStore((estado) => estado.definirFeedbackRecente);

  const [erroFormulario, definirErroFormulario] = useState<string | null>(null);
  const [imagemFalhou, definirImagemFalhou] = useState(false);

  const ehEdicao = itemEmEdicao !== null;

  const catalogoQuery = useQuery({
    ...consultaCatalogoColecao(termoBuscaModal, colecaoFiltroModal),
    enabled: modalAberto,
    placeholderData: (anterior) => anterior,
  });

  const incluirItem = useIncluirItemColecao();
  const alterarItem = useAlterarItemColecao();

  const { register, handleSubmit, reset, setValue, watch } = useForm<FormularioCartaColecao>({
    defaultValues: {
      cartaId: '',
      idioma: 'Português',
      condicao: 'Near Mint',
      quantidade: '1',
      observacoes: '',
    },
  });

  const catalogo = catalogoQuery.data;

  const cartasFiltradas = useMemo(() => {
    const lista = catalogo?.cartas ?? [];
    const termo = termoBuscaModal.trim().toLowerCase();
    return lista.filter((carta) => {
      if (colecaoFiltroModal && carta.set_id.toUpperCase() !== colecaoFiltroModal.toUpperCase()) {
        return false;
      }
      if (!termo) {
        return true;
      }
      return (
        carta.card_name.toLowerCase().includes(termo) ||
        carta.card_set_id.toLowerCase().includes(termo) ||
        carta.cartaId.toLowerCase().includes(termo) ||
        carta.set_id.toLowerCase().includes(termo) ||
        carta.set_name.toLowerCase().includes(termo) ||
        carta.card_color.toLowerCase().includes(termo) ||
        carta.rarity.toLowerCase().includes(termo) ||
        carta.card_type.toLowerCase().includes(termo)
      );
    });
  }, [catalogo?.cartas, colecaoFiltroModal, termoBuscaModal]);

  useEffect(() => {
    if (!modalAberto) {
      return;
    }
    definirErroFormulario(null);
    definirImagemFalhou(false);
    if (itemEmEdicao) {
      reset({
        cartaId: itemEmEdicao.cartaId,
        idioma: itemEmEdicao.idioma,
        condicao: itemEmEdicao.condicao,
        quantidade: String(itemEmEdicao.quantidade),
        observacoes: itemEmEdicao.observacoes ?? '',
      });
    } else {
      reset({
        cartaId: cartasFiltradas[0]?.cartaId ?? '',
        idioma: catalogo?.idiomas[0]?.rotulo ?? 'Português',
        condicao:
          catalogo?.condicoes.find((c) => c.sigla === 'NM')?.rotulo ??
          catalogo?.condicoes[0]?.rotulo ??
          'Near Mint',
        quantidade: '1',
        observacoes: '',
      });
    }
  }, [modalAberto, itemEmEdicao, reset]);

  const cartaIdAtual = watch('cartaId');
  const idiomaAtual = watch('idioma');
  const condicaoAtual = watch('condicao');
  const quantidadeAtualTexto = watch('quantidade');
  const observacoesAtual = watch('observacoes');

  useEffect(() => {
    if (!modalAberto || ehEdicao || !catalogo) {
      return;
    }
    if (cartasFiltradas.length > 0 && !cartasFiltradas.some((c) => c.cartaId === cartaIdAtual)) {
      setValue('cartaId', cartasFiltradas[0]!.cartaId);
      definirImagemFalhou(false);
    }
    if (!idiomaAtual && catalogo.idiomas[0]) {
      setValue('idioma', catalogo.idiomas[0].rotulo);
    }
    if (!condicaoAtual && catalogo.condicoes[0]) {
      const padraoCondicao =
        catalogo.condicoes.find((c) => c.sigla === 'NM') ?? catalogo.condicoes[0];
      setValue('condicao', padraoCondicao.rotulo);
    }
  }, [
    modalAberto,
    ehEdicao,
    catalogo,
    cartasFiltradas,
    cartaIdAtual,
    idiomaAtual,
    condicaoAtual,
    setValue,
  ]);

  if (!modalAberto) {
    return null;
  }

  const cartaSelecionada = ehEdicao
    ? (catalogo?.cartas.find((c) => c.cartaId === cartaIdAtual) ?? null)
    : (cartasFiltradas.find((c) => c.cartaId === cartaIdAtual) ?? cartasFiltradas[0] ?? null);

  const cartaIdConsulta = ehEdicao
    ? (cartaSelecionada?.cartaId ?? itemEmEdicao.cartaId)
    : (cartaSelecionada?.cartaId ?? '');

  const cotacaoSelecionada =
    catalogo?.cotacoes.find(
      (c) =>
        c.cartaId === cartaIdConsulta &&
        c.idioma === idiomaAtual &&
        c.condicao === condicaoAtual,
    ) ?? null;

  const itemExistenteNoBinder =
    !ehEdicao && cartaIdConsulta
      ? (itensAtuais.find(
          (item) =>
            item.cartaId === cartaIdConsulta &&
            item.idioma === idiomaAtual &&
            item.condicao === condicaoAtual,
        ) ?? null)
      : null;

  const siglaIdi = obterSiglaIdioma(idiomaAtual, catalogo?.idiomas);
  const siglaCond = obterSiglaCondicao(condicaoAtual, catalogo?.condicoes);
  const quantidadeNumerica = Number(quantidadeAtualTexto);
  const mutacaoPendente = incluirItem.isPending || alterarItem.isPending;

  function aoAutoCompletar() {
    const primeira = cartasFiltradas[0];
    if (!primeira) {
      return;
    }
    definirColecaoFiltroModal(primeira.set_id);
    setValue('cartaId', primeira.cartaId);
    definirImagemFalhou(false);
    definirErroFormulario(null);
  }

  function ajustarQuantidade(delta: number) {
    const atual = Number.isFinite(quantidadeNumerica) ? Math.trunc(quantidadeNumerica) : 1;
    const minimo = ehEdicao ? 0 : 1;
    const proximo = Math.max(minimo, atual + delta);
    setValue('quantidade', String(proximo));
    definirErroFormulario(null);
  }

  async function aoSubmeter(dados: FormularioCartaColecao) {
    const cartaAlvo = ehEdicao
      ? dados.cartaId || itemEmEdicao.cartaId
      : (cartaSelecionada?.cartaId ?? '');
    if (!cartaAlvo) {
      definirErroFormulario('Selecione uma carta do catálogo oficial.');
      return;
    }

    const quantidadeTrim = dados.quantidade.trim();
    const quantidade = Number(quantidadeTrim);
    if (!quantidadeTrim || !Number.isInteger(quantidade)) {
      definirErroFormulario(
        ehEdicao
          ? 'A quantidade deve ser um número inteiro maior ou igual a 0.'
          : 'A quantidade deve ser inteira e positiva.',
      );
      return;
    }

    if (!ehEdicao && quantidade <= 0) {
      definirErroFormulario('A quantidade deve ser inteira e positiva.');
      return;
    }

    if (ehEdicao && quantidade < 0) {
      definirErroFormulario('A quantidade não pode ser negativa.');
      return;
    }

    const observacoesNormalizadas = dados.observacoes.trim();
    if (observacoesNormalizadas.length > 500) {
      definirErroFormulario('As observações devem ter no máximo 500 caracteres.');
      return;
    }

    definirErroFormulario(null);

    const nomeCarta = cartaSelecionada?.card_name ?? itemEmEdicao?.card_name ?? cartaAlvo;
    const codigoCarta = cartaSelecionada?.card_set_id ?? itemEmEdicao?.card_set_id ?? cartaAlvo;

    try {
      if (ehEdicao) {
        await alterarItem.mutateAsync({
          cartaId: cartaAlvo,
          idioma: dados.idioma,
          condicao: dados.condicao,
          quantidade,
          observacoes: observacoesNormalizadas || null,
        });
        if (quantidade === 0) {
          definirFeedbackRecente({
            tipo: 'info',
            titulo: `${nomeCarta} (${codigoCarta}) removida da sua Coleção`,
            detalhe: 'Quantidade definida como 0 — item removido automaticamente (RN002).',
          });
        } else {
          definirFeedbackRecente({
            tipo: 'sucesso',
            titulo: `${nomeCarta} (${codigoCarta}) atualizada na sua Coleção!`,
            detalhe: `${quantidade} ${quantidade === 1 ? 'exemplar registrado' : 'exemplares registrados'} • Condição: ${siglaCond} • Idioma: ${siglaIdi}`,
            cartaId: cartaAlvo,
            idioma: dados.idioma,
            condicao: dados.condicao,
          });
        }
      } else {
        await incluirItem.mutateAsync({
          cartaId: cartaAlvo,
          idioma: dados.idioma,
          condicao: dados.condicao,
          quantidade,
          observacoes: observacoesNormalizadas || null,
        });
        const resumoCotacao = cotacaoSelecionada
          ? `Cotação de referência: ${formatarPrecoBrl(cotacaoSelecionada.valorReferencia)}`
          : 'Sem cotação de referência (Valuation Parcial)';
        definirFeedbackRecente({
          tipo: 'sucesso',
          titulo: `${nomeCarta} (${codigoCarta}) adicionada com sucesso à sua Coleção!`,
          detalhe: `${quantidade} ${quantidade === 1 ? 'exemplar adicionado' : 'exemplares adicionados'} ao Binder Digital • ${resumoCotacao} • Condição: ${siglaCond}`,
          cartaId: cartaAlvo,
          idioma: dados.idioma,
          condicao: dados.condicao,
        });
      }
      fecharModal();
    } catch {
      // Erro publicado pelo hook via #tcg-toast.
    }
  }

  return (
    <div
      role="dialog"
      aria-modal="true"
      aria-labelledby="titulo-modal-colecao"
      className="fixed inset-0 z-50 flex items-center justify-center overflow-y-auto bg-deep-navy/55 p-4 backdrop-blur-sm"
    >
      <div className="my-auto flex max-h-[92vh] w-full max-w-4xl flex-col overflow-hidden rounded-2xl border border-ice-border bg-pure-white shadow-level-4">
        <div className="flex items-start justify-between gap-space-sm border-b border-ice-border px-space-lg py-space-md">
          <div className="space-y-1">
            <div className="inline-flex items-center gap-1.5 font-label-sm text-[11px] font-bold tracking-wider text-ocean-blue uppercase">
              <Icon nome="library_add" className="text-[16px]" />
              <span>ENTRADA DE ESTOQUE • TCGHUB MESH</span>
            </div>
            <h2
              id="titulo-modal-colecao"
              className="font-headline-lg text-headline-lg text-deep-navy"
            >
              {ehEdicao ? 'Editar Carta da Coleção' : 'Adicionar Carta à Coleção'}
            </h2>
            <p className="font-body-sm text-body-sm text-text-muted">
              {ehEdicao
                ? 'Atualize a quantidade ou observações privadas do exemplar no seu binder.'
                : 'Adicione uma nova carta ao seu binder digital e acompanhe sua coleção em tempo real.'}
            </p>
          </div>
          <button
            type="button"
            aria-label="Fechar modal de carta"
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
          <div className="grid grid-cols-1 gap-space-lg p-space-lg lg:grid-cols-12">
            <div className="space-y-4 lg:col-span-7">
              {!ehEdicao && (
                <div>
                  <label
                    htmlFor="busca-carta-modal"
                    className="block font-label-md text-label-md font-semibold text-deep-navy"
                  >
                    Buscar carta
                  </label>
                  <div className="mt-1.5 flex items-center gap-2 rounded-xl border border-steel-border bg-pure-white p-1.5 focus-within:ring-2 focus-within:ring-ocean-blue">
                    <Icon nome="search" className="ml-2 text-[20px] text-secondary" />
                    <input
                      id="busca-carta-modal"
                      type="text"
                      value={termoBuscaModal}
                      onChange={(evento) => definirTermoBuscaModal(evento.target.value)}
                      placeholder="Ex: Monkey D. Luffy OP01-003"
                      className="w-full bg-transparent py-1 font-body-sm text-body-sm text-deep-navy outline-none"
                    />
                    <button
                      type="button"
                      onClick={aoAutoCompletar}
                      disabled={cartasFiltradas.length === 0}
                      className="flex-shrink-0 rounded-lg bg-surface-container-low px-3 py-1.5 font-label-sm text-xs font-semibold text-ocean-blue transition-colors hover:bg-sky-tint disabled:opacity-50"
                    >
                      Auto-completar
                    </button>
                  </div>
                </div>
              )}

              <div className="grid grid-cols-1 gap-3 sm:grid-cols-2">
                <div>
                  <label
                    htmlFor="colecao-carta-modal"
                    className="block font-label-sm text-label-sm font-semibold text-deep-navy"
                  >
                    Coleção
                  </label>
                  <select
                    id="colecao-carta-modal"
                    disabled={ehEdicao}
                    value={colecaoFiltroModal}
                    onChange={(evento) => {
                      definirColecaoFiltroModal(evento.target.value);
                      definirImagemFalhou(false);
                    }}
                    className="mt-1.5 w-full rounded-lg bg-surface-container-low px-3 py-2 font-body-sm text-body-sm text-deep-navy ring-1 ring-steel-border outline-none focus:bg-pure-white focus:ring-2 focus:ring-ocean-blue disabled:cursor-not-allowed disabled:opacity-70"
                  >
                    <option value="">Todas as coleções</option>
                    {(catalogo?.colecoes ?? []).map((col) => (
                      <option key={col.colecao} value={col.colecao}>
                        {col.nomeColecao} [{col.colecao}]
                      </option>
                    ))}
                  </select>
                </div>

                <div>
                  <label
                    htmlFor="selecao-carta-modal"
                    className="block font-label-sm text-label-sm font-semibold text-deep-navy"
                  >
                    Carta
                  </label>
                  {ehEdicao ? (
                    <input
                      id="selecao-carta-modal"
                      type="text"
                      readOnly
                      value={`${itemEmEdicao.card_name} (${itemEmEdicao.card_set_id})`}
                      className="mt-1.5 w-full rounded-lg bg-surface-container-low px-3 py-2 font-body-sm text-body-sm text-deep-navy ring-1 ring-ice-border"
                    />
                  ) : (
                    <select
                      id="selecao-carta-modal"
                      value={cartaSelecionada?.cartaId ?? ''}
                      onChange={(evento) => {
                        setValue('cartaId', evento.target.value, {
                          shouldValidate: true,
                          shouldDirty: true,
                        });
                        definirImagemFalhou(false);
                        definirErroFormulario(null);
                      }}
                      className="mt-1.5 w-full rounded-lg bg-surface-container-low px-3 py-2 font-body-sm text-body-sm text-deep-navy ring-1 ring-steel-border outline-none focus:bg-pure-white focus:ring-2 focus:ring-ocean-blue"
                    >
                      {cartasFiltradas.length === 0 ? (
                        <option value="">Nenhuma carta encontrada</option>
                      ) : (
                        cartasFiltradas.map((carta) => (
                          <option key={carta.cartaId} value={carta.cartaId}>
                            {carta.card_name} ({carta.card_set_id})
                          </option>
                        ))
                      )}
                    </select>
                  )}
                </div>
              </div>

              {cartaSelecionada && (
                <div className="grid grid-cols-2 gap-3 rounded-xl border border-ice-border bg-surface-container-low/70 p-3 sm:grid-cols-4">
                  <div>
                    <span className="block font-label-sm text-[10px] font-semibold text-secondary uppercase">
                      Número / Código
                    </span>
                    <span className="font-mono text-xs font-bold text-deep-navy">
                      {cartaSelecionada.card_set_id}
                    </span>
                  </div>
                  <div>
                    <span className="block font-label-sm text-[10px] font-semibold text-secondary uppercase">
                      Raridade
                    </span>
                    <span className="font-label-sm text-xs font-bold text-ocean-blue">
                      {cartaSelecionada.rarity}
                    </span>
                  </div>
                  <div>
                    <span className="block font-label-sm text-[10px] font-semibold text-secondary uppercase">
                      Cor
                    </span>
                    <span className="inline-flex items-center gap-1.5 font-label-sm text-xs font-semibold text-deep-navy">
                      <span
                        className={`h-2.5 w-2.5 rounded-full ${classePontoCorCarta(
                          cartaSelecionada.card_color,
                        )}`}
                      />
                      <span>{cartaSelecionada.card_color}</span>
                    </span>
                  </div>
                  <div>
                    <span className="block font-label-sm text-[10px] font-semibold text-secondary uppercase">
                      Tipo
                    </span>
                    <span className="font-label-sm text-xs font-semibold text-deep-navy">
                      {cartaSelecionada.card_type}
                    </span>
                  </div>
                </div>
              )}

              <div className="grid grid-cols-1 gap-3 sm:grid-cols-4">
                <div>
                  <label
                    htmlFor="idioma-carta-modal"
                    className="block font-label-sm text-label-sm font-semibold text-deep-navy"
                  >
                    Idioma
                  </label>
                  <select
                    id="idioma-carta-modal"
                    disabled={ehEdicao}
                    {...register('idioma')}
                    className="mt-1.5 w-full rounded-lg bg-pure-white px-2.5 py-2 font-body-sm text-body-sm text-deep-navy ring-1 ring-steel-border outline-none focus:ring-2 focus:ring-ocean-blue disabled:cursor-not-allowed disabled:bg-surface-container-low"
                  >
                    {(catalogo?.idiomas ?? [
                      { codigo: 'PORTUGUES', rotulo: 'Português', sigla: 'PT-BR' },
                      { codigo: 'INGLES', rotulo: 'Inglês', sigla: 'EN' },
                      { codigo: 'JAPONES', rotulo: 'Japonês', sigla: 'JP' },
                    ]).map((idioma) => (
                      <option key={idioma.codigo} value={idioma.rotulo}>
                        {idioma.sigla} - {idioma.rotulo}
                      </option>
                    ))}
                  </select>
                </div>

                <div>
                  <label
                    htmlFor="condicao-carta-modal"
                    className="block font-label-sm text-label-sm font-semibold text-deep-navy"
                  >
                    Condição
                  </label>
                  <select
                    id="condicao-carta-modal"
                    disabled={ehEdicao}
                    {...register('condicao')}
                    className="mt-1.5 w-full rounded-lg bg-pure-white px-2.5 py-2 font-body-sm text-body-sm text-deep-navy ring-1 ring-steel-border outline-none focus:ring-2 focus:ring-ocean-blue disabled:cursor-not-allowed disabled:bg-surface-container-low"
                  >
                    {(catalogo?.condicoes ?? [
                      { codigo: 'MINT', rotulo: 'Mint', sigla: 'MT' },
                      { codigo: 'NEAR_MINT', rotulo: 'Near Mint', sigla: 'NM' },
                      { codigo: 'SLIGHTLY_PLAYED', rotulo: 'Slightly Played', sigla: 'SP' },
                      { codigo: 'MODERATELY_PLAYED', rotulo: 'Moderately Played', sigla: 'MP' },
                      { codigo: 'PLAYED', rotulo: 'Played', sigla: 'PL' },
                    ]).map((condicao) => (
                      <option key={condicao.codigo} value={condicao.rotulo}>
                        {condicao.sigla} - {condicao.rotulo}
                      </option>
                    ))}
                  </select>
                </div>

                <div>
                  <label
                    htmlFor="quantidade-carta-modal"
                    className="block font-label-sm text-label-sm font-semibold text-deep-navy"
                  >
                    Qtd
                  </label>
                  <div className="mt-1.5 flex items-center rounded-lg bg-pure-white ring-1 ring-steel-border focus-within:ring-2 focus-within:ring-ocean-blue">
                    <button
                      type="button"
                      aria-label="Diminuir quantidade no formulário"
                      onClick={() => ajustarQuantidade(-1)}
                      className="flex h-9 w-8 items-center justify-center text-secondary hover:text-deep-navy"
                    >
                      <Icon nome="remove" className="text-[16px]" />
                    </button>
                    <input
                      id="quantidade-carta-modal"
                      type="number"
                      step={1}
                      {...register('quantidade', {
                        onChange: () => definirErroFormulario(null),
                      })}
                      className="w-full bg-transparent text-center font-tabular-stat text-sm font-bold text-deep-navy outline-none"
                    />
                    <button
                      type="button"
                      aria-label="Aumentar quantidade no formulário"
                      onClick={() => ajustarQuantidade(1)}
                      className="flex h-9 w-8 items-center justify-center text-secondary hover:text-deep-navy"
                    >
                      <Icon nome="add" className="text-[16px]" />
                    </button>
                  </div>
                </div>

                <div>
                  <span className="block font-label-sm text-label-sm font-semibold text-deep-navy">
                    Cotação Média
                  </span>
                  <div className="mt-1.5 flex h-9 items-center">
                    {cotacaoSelecionada ? (
                      <span className="inline-flex w-full items-center justify-center rounded-lg bg-status-positive-bg px-2.5 py-1.5 font-tabular-price text-sm font-bold text-status-positive-text">
                        {formatarPrecoBrl(cotacaoSelecionada.valorReferencia)}
                      </span>
                    ) : (
                      <span className="inline-flex w-full items-center justify-center gap-1 rounded-lg border border-steel-border bg-status-warning-bg px-2 py-1.5 font-label-sm text-xs font-semibold text-status-warning-text">
                        <Icon nome="warning" className="text-[14px]" />
                        <span>Sem cotação</span>
                      </span>
                    )}
                  </div>
                </div>
              </div>

              <div>
                <div className="flex items-center justify-between">
                  <label
                    htmlFor="observacoes-carta-modal"
                    className="block font-label-sm text-label-sm font-semibold text-deep-navy"
                  >
                    Observações
                  </label>
                  <span className="font-label-sm text-[11px] text-secondary">
                    {(observacoesAtual ?? '').length}/500
                  </span>
                </div>
                <textarea
                  id="observacoes-carta-modal"
                  rows={3}
                  maxLength={500}
                  placeholder="Ex: Cópia foil em estado impecável guardada no binder principal sleeve duplo..."
                  {...register('observacoes', {
                    onChange: () => definirErroFormulario(null),
                  })}
                  className="mt-1.5 w-full rounded-xl bg-pure-white px-3 py-2 font-body-sm text-body-sm text-deep-navy ring-1 ring-steel-border outline-none focus:ring-2 focus:ring-ocean-blue"
                />
              </div>

              {erroFormulario && (
                <div
                  role="alert"
                  className="flex items-center gap-2 rounded-xl bg-error-container px-3.5 py-2.5 font-body-sm text-body-sm font-semibold text-on-error-container"
                >
                  <Icon nome="error" className="text-[18px] text-error" />
                  <span>{erroFormulario}</span>
                </div>
              )}
            </div>

            <div className="space-y-3 rounded-xl bg-surface-container-low p-4 lg:col-span-5">
              <div className="flex items-center justify-between">
                <span className="font-label-sm text-xs font-bold tracking-wider text-secondary uppercase">
                  PRÉ-VISUALIZAÇÃO
                </span>
                <span className="inline-flex items-center gap-1.5 font-label-sm text-xs font-semibold text-ocean-blue">
                  <span className="h-2 w-2 rounded-full bg-cobalt-accent" />
                  <span>Ao Vivo</span>
                </span>
              </div>

              {cartaSelecionada ? (
                <div className="rounded-xl border border-ice-border bg-pure-white p-3 shadow-sm">
                  <div className="relative mb-3 aspect-[2.5/3.5] w-full overflow-hidden rounded-lg bg-surface-container-low">
                    {cartaSelecionada.card_image && !imagemFalhou ? (
                      <img
                        src={cartaSelecionada.card_image}
                        alt={cartaSelecionada.card_name}
                        onError={() => definirImagemFalhou(true)}
                        className="h-full w-full object-cover"
                      />
                    ) : (
                      <CardFallbackIllustration
                        codigo={cartaSelecionada.card_set_id}
                        nome={cartaSelecionada.card_name}
                      />
                    )}
                    <span className="absolute top-2 left-2 rounded bg-deep-navy px-2 py-0.5 font-label-sm text-[11px] font-bold tracking-wider text-pure-white uppercase">
                      {cartaSelecionada.rarity}
                    </span>
                    <span className="absolute top-2 right-2 rounded bg-pure-white/95 px-2 py-0.5 font-label-sm text-[11px] font-semibold text-ocean-blue shadow-sm">
                      {siglaCond} • {siglaIdi}
                    </span>
                  </div>

                  <div className="flex items-start justify-between gap-2">
                    <div className="min-w-0">
                      <p className="truncate font-label-sm text-[11px] font-semibold text-ocean-blue">
                        {cartaSelecionada.card_set_id} • {cartaSelecionada.set_name}
                      </p>
                      <h3 className="truncate font-headline-sm text-sm font-bold text-deep-navy">
                        {cartaSelecionada.card_name}
                      </h3>
                      <p className="truncate font-body-sm text-[11px] text-text-muted">
                        {cartaSelecionada.card_type}
                        {cartaSelecionada.attribute ? ` • ${cartaSelecionada.attribute}` : ''}
                      </p>
                    </div>
                    <div className="flex-shrink-0 text-right">
                      <span className="block font-label-sm text-[10px] font-semibold text-secondary uppercase">
                        Valor Ref.
                      </span>
                      {cotacaoSelecionada ? (
                        <span className="font-tabular-price text-sm font-bold text-deep-navy">
                          {formatarPrecoBrl(cotacaoSelecionada.valorReferencia)}
                        </span>
                      ) : (
                        <span className="font-label-sm text-xs font-semibold text-status-warning-text">
                          Sem cotação
                        </span>
                      )}
                    </div>
                  </div>
                </div>
              ) : (
                <div className="flex aspect-[2.5/3.5] items-center justify-center rounded-xl border border-dashed border-steel-border bg-pure-white p-4 text-center font-body-sm text-body-sm text-text-muted">
                  Selecione uma carta para visualizar a prévia.
                </div>
              )}

              {itemExistenteNoBinder && (
                <div
                  role="status"
                  className="flex items-start gap-2 rounded-xl border border-steel-border bg-status-warning-bg p-3 font-body-sm text-xs text-status-warning-text"
                >
                  <Icon nome="merge_type" className="mt-0.5 flex-shrink-0 text-[18px]" />
                  <span>
                    Esta combinação já existe no seu binder ({itemExistenteNoBinder.quantidade}{' '}
                    un.). Ao adicionar, as quantidades serão consolidadas automaticamente (RN003).
                  </span>
                </div>
              )}

              {ehEdicao && quantidadeNumerica === 0 && (
                <div
                  role="status"
                  className="flex items-start gap-2 rounded-xl border border-steel-border bg-status-warning-bg p-3 font-body-sm text-xs text-status-warning-text"
                >
                  <Icon nome="delete_sweep" className="mt-0.5 flex-shrink-0 text-[18px]" />
                  <span>
                    Quantidade 0 removerá este item automaticamente da sua coleção ao salvar (RN002).
                  </span>
                </div>
              )}

              <p className="flex items-center gap-1.5 font-body-sm text-xs italic text-text-muted">
                <Icon nome="info" className="text-[15px] text-ocean-blue" />
                <span>Pré-visualização da carta que será adicionada à sua coleção.</span>
              </p>
            </div>
          </div>

          <div className="flex items-center justify-end gap-space-sm border-t border-ice-border bg-surface-container-low/40 px-space-lg py-space-md">
            <button
              type="button"
              onClick={fecharModal}
              className="rounded-lg bg-surface-container px-4 py-2 font-label-md text-label-md font-semibold text-secondary transition-colors hover:bg-surface-container-high hover:text-deep-navy"
            >
              Cancelar
            </button>
            <button
              type="submit"
              disabled={mutacaoPendente || (!ehEdicao && !cartaSelecionada)}
              className="inline-flex items-center gap-1.5 rounded-lg bg-ocean-blue px-5 py-2 font-label-md text-label-md font-semibold text-pure-white shadow-sm transition-colors hover:bg-deep-navy disabled:cursor-not-allowed disabled:opacity-50"
            >
              <Icon nome={ehEdicao ? 'save' : 'add_circle'} className="text-[18px]" />
              <span>{ehEdicao ? 'Salvar Alterações' : '+ Adicionar à Coleção'}</span>
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}
