import { useQuery } from '@tanstack/react-query';
import { useEffect, useMemo, useState } from 'react';
import { useForm } from 'react-hook-form';
import { Icon } from '../../../../components/ui/Icon';
import { ErroHttp, mensagemErro } from '../../../../lib/api';
import { useWishlistUiStore } from '../../../../stores/wishlistUiStore';
import { CardFallbackIllustration } from '../../../community/collection/components/CardFallbackIllustration';
import { formatarMoedaBrl } from '../../checkout/utils/storeFormatters';
import {
  consultaCatalogoCartasWishlist,
  consultaPosseWishlist,
  useAlterarItemWishlist,
  useIncluirItemWishlist,
} from '../api/wishlistQueries';
import type { ItemWishlistDto } from '../types/wishlist.types';

const CONDICOES_PADRAO = [
  'Near Mint',
  'Mint',
  'Slightly Played',
  'Moderately Played',
  'Played',
] as const;

export interface AddWishlistCardModalProps {
  aberto?: boolean;
  cartaInicial?: string | null;
  condicaoInicial?: string | null;
  itemEmEdicao?: ItemWishlistDto | null;
  itensAtuais?: ItemWishlistDto[];
  onFechar?: () => void;
  onSucesso?: () => void;
}

interface FormularioWishlist {
  cartaId: string;
  condicaoDesejada: string;
  quantidadeDesejada: string;
  precoAlvo: string;
  alertaPrecoAtivo: boolean;
  alertaEstoqueAtivo: boolean;
}

export function AddWishlistCardModal({
  aberto,
  cartaInicial,
  condicaoInicial,
  itemEmEdicao,
  itensAtuais = [],
  onFechar,
  onSucesso,
}: AddWishlistCardModalProps) {
  const storeAberto = useWishlistUiStore((s) => s.modalAdicionarAberto);
  const storeItemEmEdicaoId = useWishlistUiStore((s) => s.itemEmEdicaoId);
  const storeCartaPreSelecionadaId = useWishlistUiStore((s) => s.cartaPreSelecionadaId);
  const storeCondicaoPreSelecionada = useWishlistUiStore((s) => s.condicaoPreSelecionada);
  const fecharStoreModal = useWishlistUiStore((s) => s.fecharModalAdicionar);
  const definirBannerFeedback = useWishlistUiStore((s) => s.definirBannerFeedback);

  const modalAberto = aberto !== undefined ? aberto : storeAberto;
  const itemEditado = useMemo(() => {
    if (itemEmEdicao !== undefined) {
      return itemEmEdicao;
    }
    if (storeItemEmEdicaoId) {
      return itensAtuais.find((item) => item.itemWishlistId === storeItemEmEdicaoId) ?? null;
    }
    return null;
  }, [itemEmEdicao, storeItemEmEdicaoId, itensAtuais]);

  const cartaPre = cartaInicial !== undefined ? cartaInicial : storeCartaPreSelecionadaId;
  const condicaoPre = condicaoInicial !== undefined ? condicaoInicial : storeCondicaoPreSelecionada;
  const ehEdicao = itemEditado !== null;

  const [termoBusca, definirTermoBusca] = useState('');
  const [colecaoFiltro, definirColecaoFiltro] = useState('');
  const [erroFormulario, definirErroFormulario] = useState<string | null>(null);
  const [imagensFalhas, definirImagensFalhas] = useState<Record<string, boolean>>({});

  const catalogoQuery = useQuery({
    ...consultaCatalogoCartasWishlist(termoBusca, colecaoFiltro),
    enabled: modalAberto && !ehEdicao,
    placeholderData: (anterior) => anterior,
  });

  const incluirItem = useIncluirItemWishlist();
  const alterarItem = useAlterarItemWishlist();

  const { register, handleSubmit, reset, setValue, watch } = useForm<FormularioWishlist>({
    defaultValues: {
      cartaId: '',
      condicaoDesejada: 'Near Mint',
      quantidadeDesejada: '1',
      precoAlvo: '',
      alertaPrecoAtivo: false,
      alertaEstoqueAtivo: true,
    },
  });

  const catalogo = catalogoQuery.data;

  const opcoesCondicao = useMemo(() => {
    const doCatalogo = catalogo?.condicoes.map((c) => c.rotulo).filter(Boolean) ?? [];
    return doCatalogo.length > 0 ? doCatalogo : [...CONDICOES_PADRAO];
  }, [catalogo?.condicoes]);

  const opcoesColecao = useMemo(() => {
    const doCatalogo = catalogo?.colecoes.map((c) => c.colecao).filter(Boolean) ?? [];
    if (doCatalogo.length > 0) {
      return doCatalogo;
    }
    const sets = new Set((catalogo?.cartas ?? []).map((c) => c.set_id).filter(Boolean));
    return Array.from(sets);
  }, [catalogo?.colecoes, catalogo?.cartas]);

  const cartasFiltradas = useMemo(() => {
    const lista = catalogo?.cartas ?? [];
    const termo = termoBusca.trim().toLowerCase();
    return lista.filter((carta) => {
      if (colecaoFiltro && carta.set_id.toUpperCase() !== colecaoFiltro.toUpperCase()) {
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
        carta.rarity.toLowerCase().includes(termo)
      );
    });
  }, [catalogo?.cartas, colecaoFiltro, termoBusca]);

  useEffect(() => {
    if (!modalAberto) {
      return;
    }
    definirErroFormulario(null);
    definirTermoBusca('');
    definirColecaoFiltro('');

    if (itemEditado) {
      reset({
        cartaId: itemEditado.cartaId,
        condicaoDesejada: itemEditado.condicaoDesejada,
        quantidadeDesejada: String(itemEditado.quantidadeDesejada),
        precoAlvo: itemEditado.precoAlvo !== null ? String(itemEditado.precoAlvo) : '',
        alertaPrecoAtivo: itemEditado.alertaPrecoAtivo,
        alertaEstoqueAtivo: itemEditado.alertaEstoqueAtivo,
      });
    } else {
      const condicaoValida =
        condicaoPre &&
        CONDICOES_PADRAO.some((c) => c.toLowerCase() === condicaoPre.trim().toLowerCase())
          ? CONDICOES_PADRAO.find((c) => c.toLowerCase() === condicaoPre.trim().toLowerCase())!
          : 'Near Mint';

      reset({
        cartaId: cartaPre ?? '',
        condicaoDesejada: condicaoValida,
        quantidadeDesejada: '1',
        precoAlvo: '',
        alertaPrecoAtivo: false,
        alertaEstoqueAtivo: true,
      });
    }
  }, [modalAberto, itemEditado, cartaPre, condicaoPre, reset]);

  const cartaIdAtual = watch('cartaId');
  const condicaoAtual = watch('condicaoDesejada');
  const quantidadeTexto = watch('quantidadeDesejada');
  const alertaPrecoAtivo = watch('alertaPrecoAtivo');

  useEffect(() => {
    if (!modalAberto || ehEdicao || !catalogo) {
      return;
    }
    if (cartaPre) {
      const encontrada = catalogo.cartas.find(
        (c) =>
          c.cartaId.toUpperCase() === cartaPre.toUpperCase() ||
          c.card_set_id.toUpperCase() === cartaPre.toUpperCase(),
      );
      if (encontrada && !cartaIdAtual) {
        setValue('cartaId', encontrada.cartaId);
        return;
      }
    }
    if (cartasFiltradas.length > 0 && !cartasFiltradas.some((c) => c.cartaId === cartaIdAtual)) {
      if (!cartaPre) {
        setValue('cartaId', cartasFiltradas[0]!.cartaId);
      }
    }
  }, [modalAberto, ehEdicao, catalogo, cartasFiltradas, cartaIdAtual, cartaPre, setValue]);

  const cartaSelecionada = useMemo(() => {
    if (ehEdicao) {
      return null;
    }
    return catalogo?.cartas.find((c) => c.cartaId === cartaIdAtual) ?? cartasFiltradas[0] ?? null;
  }, [ehEdicao, catalogo?.cartas, cartaIdAtual, cartasFiltradas]);

  const cartaIdConsulta = ehEdicao
    ? itemEditado.cartaId
    : (cartaSelecionada?.cartaId ?? cartaIdAtual);

  const posseQuery = useQuery({
    ...consultaPosseWishlist(cartaIdConsulta),
    enabled: modalAberto && Boolean(cartaIdConsulta),
    retry: false,
  });

  if (!modalAberto) {
    return null;
  }

  const mutacaoPendente = incluirItem.isPending || alterarItem.isPending;

  function fecharModal() {
    definirErroFormulario(null);
    if (onFechar) {
      onFechar();
    } else {
      fecharStoreModal();
    }
  }

  function ajustarQuantidade(delta: number) {
    const atual = Number(quantidadeTexto);
    const base = Number.isInteger(atual) && atual > 0 ? atual : 1;
    const proximo = Math.max(1, base + delta);
    setValue('quantidadeDesejada', String(proximo));
    definirErroFormulario(null);
  }

  async function aoSubmeter(dados: FormularioWishlist) {
    const cartaAlvo = ehEdicao ? itemEditado.cartaId : (cartaSelecionada?.cartaId ?? dados.cartaId);
    if (!cartaAlvo) {
      definirErroFormulario('Selecione uma carta do catálogo oficial.');
      return;
    }

    const quantidadeNum = Number(dados.quantidadeDesejada.trim());
    if (
      !dados.quantidadeDesejada.trim() ||
      !Number.isInteger(quantidadeNum) ||
      quantidadeNum <= 0
    ) {
      definirErroFormulario('A quantidade desejada deve ser maior que zero.');
      return;
    }

    let precoAlvoNum: number | null = null;
    const precoLimpo = dados.precoAlvo.trim().replace(',', '.');
    if (precoLimpo) {
      const parsed = Number(precoLimpo);
      if (!Number.isFinite(parsed) || parsed <= 0) {
        definirErroFormulario('O preço alvo deve ser maior que zero.');
        return;
      }
      precoAlvoNum = Number(parsed.toFixed(2));
    }

    definirErroFormulario(null);

    const nomeCarta = ehEdicao ? itemEditado.card_name : (cartaSelecionada?.card_name ?? cartaAlvo);
    const codigoCarta = ehEdicao
      ? itemEditado.card_set_id
      : (cartaSelecionada?.card_set_id ?? cartaAlvo);

    try {
      if (ehEdicao) {
        await alterarItem.mutateAsync({
          itemId: itemEditado.itemWishlistId,
          entrada: {
            quantidadeDesejada: quantidadeNum,
            precoAlvo: precoAlvoNum,
            alertaPrecoAtivo: dados.alertaPrecoAtivo,
            alertaEstoqueAtivo: dados.alertaEstoqueAtivo,
          },
        });
        definirBannerFeedback(
          `${nomeCarta} (${codigoCarta}) atualizado com sucesso!`,
          itemEditado.itemWishlistId,
        );
      } else {
        const visaoAtualizada = await incluirItem.mutateAsync({
          cartaId: cartaAlvo,
          condicaoDesejada: dados.condicaoDesejada,
          quantidadeDesejada: quantidadeNum,
          precoAlvo: precoAlvoNum,
          alertaPrecoAtivo: dados.alertaPrecoAtivo,
          alertaEstoqueAtivo: dados.alertaEstoqueAtivo,
        });
        const itemCriado = visaoAtualizada.itens.find(
          (i) =>
            i.cartaId.toUpperCase() === cartaAlvo.toUpperCase() &&
            i.condicaoDesejada.toLowerCase() === dados.condicaoDesejada.toLowerCase(),
        );
        const detalheAlerta =
          dados.alertaPrecoAtivo && precoAlvoNum !== null
            ? ` Alerta ativo de menor preço configurado para ${formatarMoedaBrl(precoAlvoNum)}.`
            : '';
        definirBannerFeedback(
          `${nomeCarta} (${codigoCarta}) adicionado com sucesso!${detalheAlerta}`,
          itemCriado?.itemWishlistId ?? null,
        );
      }

      onSucesso?.();
      fecharModal();
    } catch (erro) {
      if (erro instanceof ErroHttp && erro.status === 422) {
        definirErroFormulario(mensagemErro(erro));
      } else {
        definirErroFormulario(mensagemErro(erro));
      }
    }
  }

  const nomeHeaderCarta = ehEdicao
    ? itemEditado.card_name
    : (cartaSelecionada?.card_name ?? 'Selecione uma carta');
  const codigoHeaderCarta = ehEdicao
    ? itemEditado.card_set_id
    : (cartaSelecionada?.card_set_id ?? cartaIdAtual);
  const precoReferencia = ehEdicao
    ? (itemEditado.menorPrecoCompativel ?? itemEditado.market_price)
    : (cartaSelecionada?.market_price ?? null);

  return (
    <div
      className="fixed inset-0 z-50 flex items-center justify-center bg-deep-navy/55 p-4 backdrop-blur-sm"
      role="dialog"
      aria-modal="true"
      aria-labelledby="titulo-modal-wishlist"
    >
      <div className="max-h-[92vh] w-full max-w-3xl overflow-y-auto rounded-2xl border border-ice-border bg-pure-white shadow-level-4">
        <div className="flex items-start justify-between gap-4 border-b border-ice-border p-space-lg">
          <div className="flex items-start gap-3">
            <div className="flex h-10 w-10 flex-shrink-0 items-center justify-center rounded-xl bg-sky-tint text-ocean-blue">
              <Icon nome="bookmark_add" className="text-[22px]" />
            </div>
            <div>
              <h2 id="titulo-modal-wishlist" className="font-headline-md text-lg text-deep-navy">
                {ehEdicao ? 'Editar Item da Wishlist' : 'Adicionar Carta à Wishlist'}
              </h2>
              <p className="font-body-sm text-xs text-text-muted">
                Busque pelo nome da carta ou código oficial (ex: OP01-001) para monitorar e receber
                alertas
              </p>
            </div>
          </div>

          <button
            type="button"
            aria-label="Fechar modal"
            onClick={fecharModal}
            className="rounded-lg p-1.5 text-text-muted transition-colors hover:bg-surface-container-low hover:text-deep-navy"
          >
            <Icon nome="close" className="text-[20px]" />
          </button>
        </div>

        <form
          onSubmit={(evento) => {
            void handleSubmit(aoSubmeter)(evento);
          }}
          className="space-y-space-md p-space-lg"
        >
          {!ehEdicao && (
            <div className="space-y-3">
              <div className="flex flex-col gap-2 sm:flex-row sm:items-center">
                <div className="relative flex-1">
                  <Icon
                    nome="search"
                    className="pointer-events-none absolute top-1/2 left-3 -translate-y-1/2 text-[18px] text-text-muted"
                  />
                  <input
                    type="search"
                    aria-label="Buscar carta por nome ou código"
                    placeholder="Buscar por nome ou código (ex: Luffy, OP01-001)..."
                    value={termoBusca}
                    onChange={(evento) => definirTermoBusca(evento.target.value)}
                    className="w-full rounded-xl border border-steel-border bg-pure-white py-2 pr-3 pl-9 font-body-md text-sm text-deep-navy focus:border-ocean-blue focus:outline-none"
                  />
                </div>

                <div className="flex flex-wrap gap-1.5">
                  <button
                    type="button"
                    onClick={() => definirColecaoFiltro('')}
                    className={`rounded-lg px-2.5 py-1.5 font-label-sm text-xs font-semibold transition-colors ${
                      colecaoFiltro === ''
                        ? 'bg-deep-navy text-pure-white'
                        : 'border border-ice-border bg-pure-white text-text-muted hover:bg-surface-container-low'
                    }`}
                  >
                    Todas
                  </button>
                  {opcoesColecao.map((col) => (
                    <button
                      key={col}
                      type="button"
                      onClick={() => definirColecaoFiltro(col)}
                      className={`rounded-lg px-2.5 py-1.5 font-label-sm text-xs font-semibold transition-colors ${
                        colecaoFiltro === col
                          ? 'bg-deep-navy text-pure-white'
                          : 'border border-ice-border bg-pure-white text-text-muted hover:bg-surface-container-low'
                      }`}
                    >
                      {col}
                    </button>
                  ))}
                </div>
              </div>

              <div className="flex items-center justify-between">
                <span className="font-label-sm text-[11px] font-bold tracking-wider text-text-muted uppercase">
                  Selecione uma carta dos resultados
                </span>
                <span className="font-body-sm text-xs text-text-muted">
                  {cartasFiltradas.length} resultados encontrados
                </span>
              </div>

              {catalogoQuery.isLoading && !catalogo ? (
                <div className="grid grid-cols-1 gap-3 sm:grid-cols-2">
                  {Array.from({ length: 4 }).map((_, idx) => (
                    <div
                      key={idx}
                      className="h-24 animate-pulse rounded-xl bg-surface-container-low"
                    />
                  ))}
                </div>
              ) : cartasFiltradas.length === 0 ? (
                <div className="rounded-xl border border-dashed border-steel-border bg-surface-container-low p-6 text-center font-body-md text-sm text-text-muted">
                  Nenhuma carta encontrada para o termo informado.
                </div>
              ) : (
                <div className="grid max-h-60 grid-cols-1 gap-3 overflow-y-auto pr-1 sm:grid-cols-2">
                  {cartasFiltradas.map((carta) => {
                    const selecionada = carta.cartaId === cartaSelecionada?.cartaId;
                    const imgFalhou = Boolean(imagensFalhas[carta.cartaId]);
                    return (
                      <button
                        key={carta.cartaId}
                        type="button"
                        onClick={() => {
                          setValue('cartaId', carta.cartaId);
                          definirErroFormulario(null);
                        }}
                        className={`flex items-center gap-3 rounded-xl border p-2.5 text-left transition-all ${
                          selecionada
                            ? 'border-ocean-blue bg-status-positive-bg/40 ring-2 ring-ocean-blue'
                            : 'border-ice-border bg-pure-white hover:bg-surface-container-low'
                        }`}
                      >
                        <div className="relative aspect-[2.5/3.5] w-12 flex-shrink-0 overflow-hidden rounded-md bg-deep-navy">
                          {carta.card_image && !imgFalhou ? (
                            <img
                              src={carta.card_image}
                              alt={carta.card_name}
                              onError={() =>
                                definirImagensFalhas((prev) => ({
                                  ...prev,
                                  [carta.cartaId]: true,
                                }))
                              }
                              className="h-full w-full object-cover"
                            />
                          ) : (
                            <CardFallbackIllustration
                              codigo={carta.card_set_id}
                              nome={carta.card_name}
                            />
                          )}
                          <span className="absolute top-0.5 left-0.5 rounded bg-deep-navy/95 px-1 font-label-sm text-[9px] font-bold text-pure-white">
                            {carta.rarity}
                          </span>
                        </div>

                        <div className="min-w-0 flex-1">
                          <p className="truncate font-headline-sm text-sm font-semibold text-deep-navy">
                            {carta.card_name}
                          </p>
                          <p className="truncate font-body-sm text-xs text-text-muted">
                            {carta.card_set_id} • {carta.card_type} / {carta.card_color}
                          </p>
                          <p className="mt-1 font-tabular-stat text-xs font-bold text-deep-navy">
                            {formatarMoedaBrl(carta.market_price)}{' '}
                            <span className="font-normal text-text-muted">(Cotação)</span>
                          </p>
                        </div>

                        <span
                          className={`flex h-5 w-5 flex-shrink-0 items-center justify-center rounded-full border ${
                            selecionada
                              ? 'border-ocean-blue bg-ocean-blue text-pure-white'
                              : 'border-steel-border bg-pure-white'
                          }`}
                          aria-hidden="true"
                        >
                          {selecionada && <Icon nome="check" className="text-[13px]" />}
                        </span>
                      </button>
                    );
                  })}
                </div>
              )}
            </div>
          )}

          {posseQuery.data?.possuiExemplares && posseQuery.data.totalExemplares > 0 && (
            <div
              role="status"
              className="flex items-start gap-2.5 rounded-xl border border-sky-tint bg-status-positive-bg p-3 font-body-sm text-xs text-status-positive-text"
            >
              <Icon nome="inventory_2" className="mt-0.5 flex-shrink-0 text-[18px]" />
              <span>
                {posseQuery.data.mensagem ??
                  `Você já possui ${posseQuery.data.totalExemplares} exemplar(es) desta carta na sua coleção pessoal.`}
              </span>
            </div>
          )}

          <div className="space-y-4 rounded-2xl border border-ice-border bg-surface-container-low p-space-md">
            <div className="flex flex-wrap items-center justify-between gap-2">
              <div className="flex items-center gap-2">
                <Icon nome="tune" className="text-[18px] text-ocean-blue" />
                <span className="font-headline-sm text-sm font-semibold text-deep-navy">
                  Parâmetros de Monitoramento: {nomeHeaderCarta}{' '}
                  {codigoHeaderCarta ? `(${codigoHeaderCarta})` : ''}
                </span>
              </div>
              {precoReferencia !== null && (
                <span className="rounded-lg bg-sky-tint px-2.5 py-1 font-tabular-stat text-xs font-bold text-ocean-blue">
                  Cotação {formatarMoedaBrl(precoReferencia)}
                </span>
              )}
            </div>

            <div className="space-y-1.5">
              <span className="block font-label-sm text-xs font-semibold text-deep-navy">
                Estado de Conservação Desejado
              </span>
              {ehEdicao ? (
                <div className="inline-flex rounded-lg bg-deep-navy px-3 py-1.5 font-label-sm text-xs font-semibold text-pure-white">
                  {condicaoAtual}
                </div>
              ) : (
                <div className="flex flex-wrap gap-2">
                  {opcoesCondicao.map((condicao) => {
                    const ativa = condicaoAtual === condicao;
                    return (
                      <button
                        key={condicao}
                        type="button"
                        onClick={() => {
                          setValue('condicaoDesejada', condicao);
                          definirErroFormulario(null);
                        }}
                        className={`rounded-lg px-3 py-1.5 font-label-sm text-xs font-semibold transition-colors ${
                          ativa
                            ? 'bg-deep-navy text-pure-white'
                            : 'border border-ice-border bg-pure-white text-text-muted hover:bg-sky-tint'
                        }`}
                      >
                        {condicao}
                      </button>
                    );
                  })}
                </div>
              )}
            </div>

            <div className="grid grid-cols-1 gap-4 sm:grid-cols-2">
              <div className="space-y-1.5">
                <label
                  htmlFor="wishlist-quantidade-input"
                  className="block font-label-sm text-xs font-semibold text-deep-navy"
                >
                  Quantidade Desejada
                </label>
                <div className="flex items-center gap-2">
                  <button
                    type="button"
                    aria-label="Diminuir quantidade"
                    onClick={() => ajustarQuantidade(-1)}
                    className="flex h-9 w-9 items-center justify-center rounded-lg border border-steel-border bg-pure-white text-deep-navy hover:bg-surface-container"
                  >
                    −
                  </button>
                  <input
                    id="wishlist-quantidade-input"
                    type="number"
                    min={1}
                    step={1}
                    {...register('quantidadeDesejada')}
                    className="w-24 rounded-lg border border-steel-border bg-pure-white px-3 py-1.5 text-center font-tabular-stat text-sm text-deep-navy focus:border-ocean-blue focus:outline-none"
                  />
                  <button
                    type="button"
                    aria-label="Aumentar quantidade"
                    onClick={() => ajustarQuantidade(1)}
                    className="flex h-9 w-9 items-center justify-center rounded-lg border border-steel-border bg-pure-white text-deep-navy hover:bg-surface-container"
                  >
                    +
                  </button>
                </div>
              </div>

              <div className="space-y-1.5">
                <div className="flex items-center justify-between">
                  <label
                    htmlFor="wishlist-preco-alvo-input"
                    className="block font-label-sm text-xs font-semibold text-deep-navy"
                  >
                    Preço Alvo / Meta (R$)
                  </label>
                  {precoReferencia !== null && (
                    <span className="font-body-sm text-[11px] text-text-muted">
                      Preço atual: {formatarMoedaBrl(precoReferencia)}
                    </span>
                  )}
                </div>
                <input
                  id="wishlist-preco-alvo-input"
                  type="number"
                  step="0.01"
                  min="0.01"
                  placeholder="Opcional (ex: 40.00)"
                  {...register('precoAlvo', {
                    onChange: (evento) => {
                      const val = String((evento.target as HTMLInputElement).value ?? '').trim();
                      if (val && !alertaPrecoAtivo) {
                        setValue('alertaPrecoAtivo', true);
                      }
                    },
                  })}
                  className="w-full rounded-lg border border-steel-border bg-pure-white px-3 py-1.5 font-tabular-stat text-sm text-deep-navy focus:border-ocean-blue focus:outline-none"
                />
              </div>
            </div>

            <div className="grid grid-cols-1 gap-2 sm:grid-cols-2">
              <label className="flex cursor-pointer items-center gap-2 font-body-sm text-xs text-deep-navy">
                <input
                  type="checkbox"
                  {...register('alertaPrecoAtivo')}
                  className="h-4 w-4 rounded border-steel-border text-ocean-blue focus:ring-ocean-blue"
                />
                <span>Ativar alerta no app quando atingir o preço-alvo</span>
              </label>

              <label className="flex cursor-pointer items-center gap-2 font-body-sm text-xs text-deep-navy">
                <input
                  type="checkbox"
                  {...register('alertaEstoqueAtivo')}
                  className="h-4 w-4 rounded border-steel-border text-ocean-blue focus:ring-ocean-blue"
                />
                <span>Notificar reposição de estoque</span>
              </label>
            </div>
          </div>

          {erroFormulario && (
            <div
              role="alert"
              className="rounded-xl border border-error/30 bg-error-container px-4 py-2.5 font-body-sm text-xs font-medium text-on-error-container"
            >
              {erroFormulario}
            </div>
          )}

          <div className="flex flex-col-reverse justify-between gap-3 border-t border-ice-border pt-4 sm:flex-row sm:items-center">
            <span className="flex items-center gap-1.5 font-body-sm text-xs text-text-muted">
              <Icon nome="info" className="text-[15px]" />
              <span>Acompanhamento integrado com cotações e disponibilidade em tempo real.</span>
            </span>

            <div className="flex items-center justify-end gap-2">
              <button
                type="button"
                onClick={fecharModal}
                className="rounded-xl border border-ice-border bg-pure-white px-4 py-2 font-label-md text-sm font-semibold text-text-muted transition-colors hover:bg-surface-container-low hover:text-deep-navy"
              >
                Cancelar
              </button>
              <button
                type="submit"
                disabled={mutacaoPendente}
                className="inline-flex items-center gap-2 rounded-xl bg-ocean-blue px-4 py-2 font-label-md text-sm font-semibold text-pure-white transition-colors hover:bg-deep-navy disabled:opacity-50"
              >
                <Icon nome="bookmark_add" className="text-[18px]" />
                <span>
                  {mutacaoPendente
                    ? 'Salvando...'
                    : ehEdicao
                      ? 'Salvar Alterações'
                      : 'Adicionar à Wishlist'}
                </span>
              </button>
            </div>
          </div>
        </form>
      </div>
    </div>
  );
}
