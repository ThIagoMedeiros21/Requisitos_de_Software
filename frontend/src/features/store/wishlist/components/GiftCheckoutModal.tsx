import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router';
import { Icon } from '../../../../components/ui/Icon';
import { mensagemErro } from '../../../../lib/api';
import { formatarMoedaBrl } from '../../checkout/utils/storeFormatters';
import { useCalcularResumoPresente, useCriarPedidoPresente } from '../api/wishlistQueries';
import type {
  ItemWishlistPublicaDto,
  MetodoPagamentoWishlist,
  ModalidadeFreteWishlist,
  ResumoCheckoutPresenteDto,
} from '../types/wishlist.types';

export interface GiftCheckoutModalProps {
  aberto: boolean;
  token: string;
  proprietarioApelido: string;
  destinatarioPossuiEnderecoValido: boolean;
  item: ItemWishlistPublicaDto | null;
  onFechar: () => void;
}

export function GiftCheckoutModal({
  aberto,
  token,
  proprietarioApelido,
  destinatarioPossuiEnderecoValido,
  item,
  onFechar,
}: GiftCheckoutModalProps) {
  const navegar = useNavigate();

  const variantesDisponiveis = (item?.variantesCompativeis ?? []).filter(
    (v) => v.quantidadeDisponivel > 0,
  );
  const primeiraVarianteId = variantesDisponiveis[0]?.produtoId ?? '';

  const [produtoIdSelecionado, definirProdutoIdSelecionado] = useState(primeiraVarianteId);
  const [quantidade, definirQuantidade] = useState(1);
  const [modalidadeFrete, definirModalidadeFrete] = useState<ModalidadeFreteWishlist>('PAC');
  const [metodoPagamento, definirMetodoPagamento] = useState<MetodoPagamentoWishlist>('PIX');
  const [resumo, definirResumo] = useState<ResumoCheckoutPresenteDto | null>(null);
  const [erroResumo, definirErroResumo] = useState<string | null>(null);

  const calcularResumo = useCalcularResumoPresente(token);
  const criarPedidoPresente = useCriarPedidoPresente(token);

  useEffect(() => {
    if (!aberto || !item) {
      return;
    }
    const iniciais = item.variantesCompativeis.filter((v) => v.quantidadeDisponivel > 0);
    definirProdutoIdSelecionado(iniciais[0]?.produtoId ?? '');
    definirQuantidade(1);
    definirModalidadeFrete('PAC');
    definirMetodoPagamento('PIX');
    definirResumo(null);
    definirErroResumo(null);
  }, [aberto, item]);

  const varianteAtiva =
    variantesDisponiveis.find((v) => v.produtoId === produtoIdSelecionado) ??
    variantesDisponiveis[0] ??
    null;

  const maxQuantidade = Math.max(
    1,
    Math.min(item?.quantidadeRestante ?? 1, varianteAtiva?.quantidadeDisponivel ?? 1),
  );

  useEffect(() => {
    if (!aberto || !item || !destinatarioPossuiEnderecoValido || !varianteAtiva) {
      return;
    }
    let cancelado = false;
    definirErroResumo(null);

    void calcularResumo
      .mutateAsync({
        itemWishlistId: item.itemWishlistId,
        produtoId: varianteAtiva.produtoId,
        quantidade: Math.min(quantidade, maxQuantidade),
        modalidadeFrete,
        metodoPagamento,
      })
      .then((dados) => {
        if (!cancelado) {
          definirResumo(dados);
        }
      })
      .catch((erro) => {
        if (!cancelado) {
          definirResumo(null);
          definirErroResumo(mensagemErro(erro));
        }
      });

    return () => {
      cancelado = true;
    };
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [
    aberto,
    item?.itemWishlistId,
    destinatarioPossuiEnderecoValido,
    varianteAtiva?.produtoId,
    quantidade,
    maxQuantidade,
    modalidadeFrete,
    metodoPagamento,
  ]);

  if (!aberto || !item) {
    return null;
  }

  async function aoConfirmarPresente() {
    if (!item || !varianteAtiva || !destinatarioPossuiEnderecoValido) {
      return;
    }
    try {
      const pedido = await criarPedidoPresente.mutateAsync({
        itemWishlistId: item.itemWishlistId,
        produtoId: varianteAtiva.produtoId,
        quantidade: Math.min(quantidade, maxQuantidade),
        modalidadeFrete,
        metodoPagamento,
      });
      onFechar();
      await navegar(`/loja/checkout?pedidoId=${encodeURIComponent(pedido.pedidoId)}`);
    } catch {
      // Erro publicado pelo hook via #tcg-toast.
    }
  }

  return (
    <div
      className="fixed inset-0 z-50 flex items-center justify-center bg-deep-navy/55 p-4 backdrop-blur-sm"
      role="dialog"
      aria-modal="true"
      aria-labelledby="titulo-modal-presente"
    >
      <div className="max-h-[92vh] w-full max-w-xl overflow-y-auto rounded-2xl border border-ice-border bg-pure-white shadow-level-4">
        <div className="flex items-start justify-between gap-3 border-b border-ice-border p-space-lg">
          <div className="flex items-start gap-3">
            <div className="flex h-10 w-10 flex-shrink-0 items-center justify-center rounded-xl bg-sky-tint text-ocean-blue">
              <Icon nome="redeem" className="text-[22px]" />
            </div>
            <div>
              <h2 id="titulo-modal-presente" className="font-headline-md text-lg text-deep-navy">
                Enviar Presente para @{proprietarioApelido}
              </h2>
              <p className="font-body-sm text-xs text-text-muted">
                {item.card_name} ({item.card_set_id}) • {item.condicaoDesejada}
              </p>
            </div>
          </div>
          <button
            type="button"
            aria-label="Fechar checkout de presente"
            onClick={onFechar}
            className="rounded-lg p-1.5 text-text-muted transition-colors hover:bg-surface-container-low hover:text-deep-navy"
          >
            <Icon nome="close" className="text-[20px]" />
          </button>
        </div>

        <div className="space-y-space-md p-space-lg">
          <div
            role="note"
            className="flex items-start gap-2.5 rounded-xl border border-sky-tint bg-status-positive-bg p-3 font-body-sm text-xs text-status-positive-text"
          >
            <Icon nome="verified_user" className="mt-0.5 flex-shrink-0 text-[18px]" />
            <span>
              Envio confidencial para @{proprietarioApelido}: o endereço completo do destinatário
              permanece protegido e oculto no checkout, nos detalhes do pedido e no rastreamento.
            </span>
          </div>

          {!destinatarioPossuiEnderecoValido ? (
            <div
              role="alert"
              className="rounded-xl border border-error/30 bg-error-container p-4 font-body-sm text-xs font-medium text-on-error-container"
            >
              Não é possível iniciar compra de presente porque o destinatário ainda não possui
              endereço de entrega válido cadastrado.
            </div>
          ) : (
            <>
              <div className="space-y-1.5">
                <label
                  htmlFor="presente-variante-select"
                  className="block font-label-sm text-xs font-semibold text-deep-navy"
                >
                  Variante Compatível em Estoque
                </label>
                <select
                  id="presente-variante-select"
                  value={varianteAtiva?.produtoId ?? ''}
                  onChange={(evento) => {
                    definirProdutoIdSelecionado(evento.target.value);
                    definirQuantidade(1);
                  }}
                  className="w-full rounded-xl border border-steel-border bg-pure-white px-3 py-2 font-body-md text-sm text-deep-navy focus:border-ocean-blue focus:outline-none"
                >
                  {variantesDisponiveis.map((v) => (
                    <option key={v.produtoId} value={v.produtoId}>
                      {v.nome} ({v.condicao}) — {formatarMoedaBrl(v.precoAtual)} • Estoque:{' '}
                      {v.quantidadeDisponivel}
                    </option>
                  ))}
                </select>
              </div>

              <div className="grid grid-cols-1 gap-4 sm:grid-cols-2">
                <div className="space-y-1.5">
                  <label
                    htmlFor="presente-quantidade-input"
                    className="block font-label-sm text-xs font-semibold text-deep-navy"
                  >
                    Quantidade (máx. {maxQuantidade})
                  </label>
                  <input
                    id="presente-quantidade-input"
                    type="number"
                    min={1}
                    max={maxQuantidade}
                    value={quantidade}
                    onChange={(evento) => {
                      const val = Number(evento.target.value);
                      if (Number.isInteger(val) && val >= 1) {
                        definirQuantidade(Math.min(val, maxQuantidade));
                      }
                    }}
                    className="w-full rounded-xl border border-steel-border bg-pure-white px-3 py-2 font-tabular-stat text-sm text-deep-navy focus:border-ocean-blue focus:outline-none"
                  />
                  <p className="font-body-sm text-[11px] text-text-muted">
                    Restante na wishlist: {item.quantidadeRestante} de {item.quantidadeDesejada}
                  </p>
                </div>

                <div className="space-y-1.5">
                  <span className="block font-label-sm text-xs font-semibold text-deep-navy">
                    Modalidade de Frete
                  </span>
                  <div className="grid grid-cols-2 gap-2">
                    {(['PAC', 'SEDEX'] as const).map((mod) => (
                      <button
                        key={mod}
                        type="button"
                        onClick={() => definirModalidadeFrete(mod)}
                        className={`rounded-xl border px-3 py-2 font-label-sm text-xs font-semibold transition-colors ${
                          modalidadeFrete === mod
                            ? 'border-deep-navy bg-deep-navy text-pure-white'
                            : 'border-ice-border bg-pure-white text-deep-navy hover:bg-surface-container-low'
                        }`}
                      >
                        {mod}
                      </button>
                    ))}
                  </div>
                </div>
              </div>

              <div className="space-y-1.5">
                <span className="block font-label-sm text-xs font-semibold text-deep-navy">
                  Método de Pagamento
                </span>
                <div className="grid grid-cols-2 gap-2">
                  <button
                    type="button"
                    onClick={() => definirMetodoPagamento('PIX')}
                    className={`rounded-xl border px-3 py-2 text-left font-label-sm text-xs font-semibold transition-colors ${
                      metodoPagamento === 'PIX'
                        ? 'border-ocean-blue bg-ocean-blue text-pure-white'
                        : 'border-ice-border bg-pure-white text-deep-navy hover:bg-surface-container-low'
                    }`}
                  >
                    <span>PIX Instantâneo</span>
                    <span className="block text-[10px] font-normal opacity-90">
                      5% de desconto no subtotal
                    </span>
                  </button>
                  <button
                    type="button"
                    onClick={() => definirMetodoPagamento('CARTAO')}
                    className={`rounded-xl border px-3 py-2 text-left font-label-sm text-xs font-semibold transition-colors ${
                      metodoPagamento === 'CARTAO'
                        ? 'border-ocean-blue bg-ocean-blue text-pure-white'
                        : 'border-ice-border bg-pure-white text-deep-navy hover:bg-surface-container-low'
                    }`}
                  >
                    <span>Cartão de Crédito</span>
                    <span className="block text-[10px] font-normal opacity-90">
                      Aprovação imediata
                    </span>
                  </button>
                </div>
              </div>

              {erroResumo && (
                <div
                  role="alert"
                  className="rounded-xl border border-error/30 bg-error-container p-3 font-body-sm text-xs text-on-error-container"
                >
                  {erroResumo}
                </div>
              )}

              {resumo && (
                <div className="space-y-2 rounded-2xl border border-ice-border bg-surface-container-low p-4 text-xs">
                  <div className="flex items-center justify-between text-text-muted">
                    <span>Destino</span>
                    <span className="font-semibold text-deep-navy">{resumo.destinoMascarado}</span>
                  </div>
                  <div className="flex items-center justify-between text-text-muted">
                    <span>Subtotal</span>
                    <span className="font-tabular-stat text-deep-navy">
                      {formatarMoedaBrl(resumo.subtotalProdutos)}
                    </span>
                  </div>
                  <div className="flex items-center justify-between text-text-muted">
                    <span>
                      Frete ({resumo.modalidadeFrete} • {resumo.prazoEntregaDias} dias úteis)
                    </span>
                    <span className="font-tabular-stat text-deep-navy">
                      {formatarMoedaBrl(resumo.valorFrete)}
                    </span>
                  </div>
                  {resumo.valorDesconto > 0 && (
                    <div className="flex items-center justify-between text-status-positive-text">
                      <span>Desconto PIX (5%)</span>
                      <span className="font-tabular-stat">
                        -{formatarMoedaBrl(resumo.valorDesconto)}
                      </span>
                    </div>
                  )}
                  <div className="flex items-center justify-between border-t border-ice-border pt-2 font-headline-sm text-sm font-bold text-deep-navy">
                    <span>Total do Presente</span>
                    <span className="font-tabular-price">
                      {formatarMoedaBrl(resumo.valorTotal)}
                    </span>
                  </div>
                </div>
              )}
            </>
          )}

          <div className="flex items-center justify-end gap-2 border-t border-ice-border pt-4">
            <button
              type="button"
              onClick={onFechar}
              className="rounded-xl border border-ice-border bg-pure-white px-4 py-2 font-label-md text-sm font-semibold text-text-muted transition-colors hover:bg-surface-container-low hover:text-deep-navy"
            >
              Cancelar
            </button>
            <button
              type="button"
              disabled={
                !destinatarioPossuiEnderecoValido ||
                !varianteAtiva ||
                criarPedidoPresente.isPending ||
                calcularResumo.isPending
              }
              onClick={() => {
                void aoConfirmarPresente();
              }}
              className="inline-flex items-center gap-2 rounded-xl bg-ocean-blue px-4 py-2 font-label-md text-sm font-semibold text-pure-white transition-colors hover:bg-deep-navy disabled:cursor-not-allowed disabled:opacity-50"
            >
              <Icon nome="redeem" className="text-[18px]" />
              <span>
                {criarPedidoPresente.isPending
                  ? 'Reservando Presente...'
                  : 'Confirmar e Ir para Pagamento'}
              </span>
            </button>
          </div>
        </div>
      </div>
    </div>
  );
}
