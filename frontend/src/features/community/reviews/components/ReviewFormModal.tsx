import { useEffect, useState } from 'react';
import { useForm } from 'react-hook-form';
import { Icon } from '../../../../components/ui/Icon';
import { useReviewsUiStore } from '../../../../stores/reviewsUiStore';
import { useSalvarAvaliacao } from '../api/reviewsQueries';
import type { AvaliacaoItemDto, CartaAvaliacaoBaseDto } from '../types/reviews.types';
import { StarRating } from './StarRating';

interface FormularioAvaliacao {
  nota: number;
  comentario: string;
}

function formatarPreco(valor: number): string {
  return valor.toLocaleString('pt-BR', { style: 'currency', currency: 'BRL' });
}

function formatarData(iso: string): string {
  const data = new Date(iso);
  if (Number.isNaN(data.getTime())) {
    return iso;
  }
  return data.toLocaleDateString('pt-BR');
}

interface ReviewFormModalProps {
  carta: CartaAvaliacaoBaseDto;
  mediaComunidade: number;
  quantidadeValida: number;
  podeAvaliar: boolean;
  motivoInelegibilidade: string | null;
  minhaAvaliacao: AvaliacaoItemDto | null;
}

export function ReviewFormModal({
  carta,
  mediaComunidade,
  quantidadeValida,
  podeAvaliar,
  motivoInelegibilidade,
  minhaAvaliacao,
}: ReviewFormModalProps) {
  const modalAberto = useReviewsUiStore((estado) => estado.modalAvaliacaoAberto);
  const produtoModalAberto = useReviewsUiStore((estado) => estado.produtoModalAberto);
  const fecharModal = useReviewsUiStore((estado) => estado.fecharModalAvaliacao);
  const [erroNota, definirErroNota] = useState<string | null>(null);
  const [imagemFalhou, definirImagemFalhou] = useState(false);

  const salvar = useSalvarAvaliacao(carta.produtoId);
  const abertoParaEstaCarta = modalAberto && produtoModalAberto === carta.produtoId;
  const ehEdicao = Boolean(minhaAvaliacao && minhaAvaliacao.valida);

  const { register, handleSubmit, reset, setValue, watch } = useForm<FormularioAvaliacao>({
    defaultValues: {
      nota: minhaAvaliacao?.nota ?? 0,
      comentario: minhaAvaliacao?.comentario ?? '',
    },
  });

  useEffect(() => {
    if (abertoParaEstaCarta) {
      reset({
        nota: minhaAvaliacao?.nota ?? 0,
        comentario: minhaAvaliacao?.comentario ?? '',
      });
      definirErroNota(null);
    }
  }, [abertoParaEstaCarta, minhaAvaliacao, reset]);

  if (!abertoParaEstaCarta) {
    return null;
  }

  const notaAtual = watch('nota');

  function cancelar() {
    reset({
      nota: minhaAvaliacao?.nota ?? 0,
      comentario: minhaAvaliacao?.comentario ?? '',
    });
    definirErroNota(null);
    fecharModal();
  }

  async function aoSubmeter(dados: FormularioAvaliacao) {
    if (dados.nota < 1 || dados.nota > 5) {
      definirErroNota('Selecione uma nota entre 1 e 5 estrelas.');
      return;
    }
    definirErroNota(null);
    try {
      await salvar.mutateAsync({
        nota: dados.nota,
        comentario: dados.comentario.trim() || null,
      });
      fecharModal();
    } catch {
      // Erro publicado pelo hook via toast.
    }
  }

  return (
    <div
      role="dialog"
      aria-modal="true"
      aria-labelledby="titulo-modal-avaliacao"
      className="fixed inset-0 z-50 flex items-center justify-center overflow-y-auto bg-deep-navy/60 p-4 backdrop-blur-sm"
    >
      <div className="my-auto w-full max-w-xl overflow-hidden rounded-2xl border border-ice-border bg-pure-white shadow-level-4">
        <div className="flex items-start justify-between gap-2 border-b border-ice-border px-space-lg py-space-md">
          <div>
            <div className="flex items-center gap-2">
              <h2
                id="titulo-modal-avaliacao"
                className="font-headline-md text-headline-md text-deep-navy"
              >
                {ehEdicao ? 'Sua Avaliação da Carta' : 'Avaliar Carta'}
              </h2>
              {carta.card_type && (
                <span className="rounded bg-deep-navy px-2 py-0.5 font-label-sm text-[11px] font-bold text-pure-white uppercase">
                  {carta.card_type}
                </span>
              )}
            </div>
            <p className="mt-0.5 font-body-sm text-body-sm text-text-muted">
              {carta.card_set_id} • {carta.card_name} ({carta.card_color})
            </p>
          </div>
          <button
            type="button"
            aria-label="Fechar avaliação"
            onClick={cancelar}
            className="rounded-lg p-1.5 text-secondary transition-colors hover:bg-surface-container-low hover:text-deep-navy"
          >
            <Icon nome="close" className="text-[20px]" />
          </button>
        </div>

        <form onSubmit={handleSubmit(aoSubmeter)} noValidate className="space-y-space-md p-space-lg">
          {/* Bloco 1: Resumo da Carta */}
          <div className="flex items-center gap-3.5 rounded-xl border border-ice-border bg-pure-white p-3.5 shadow-xs">
            <div className="flex aspect-[2.5/3.5] w-16 flex-shrink-0 items-center justify-center overflow-hidden rounded-lg bg-deep-navy text-center font-mono text-[10px] font-bold text-pure-white">
              {carta.card_image && !imagemFalhou ? (
                <img
                  src={carta.card_image}
                  alt={carta.card_name}
                  onError={() => definirImagemFalhou(true)}
                  className="h-full w-full object-cover"
                />
              ) : (
                <span>{carta.card_set_id}</span>
              )}
            </div>
            <div className="min-w-0 flex-1 space-y-0.5">
              <p className="font-mono text-xs font-semibold text-ocean-blue">
                {carta.card_set_id} • {carta.card_color}
              </p>
              <h3 className="truncate font-headline-sm text-base text-deep-navy">
                {carta.card_name}
              </h3>
              <p className="font-body-sm text-xs text-text-muted">
                Preço Médio de Mercado:{' '}
                <strong className="font-tabular-price text-deep-navy">
                  {formatarPreco(carta.market_price)}
                </strong>
              </p>
            </div>
          </div>

          {/* Bloco 2: Resumo da Comunidade */}
          <div className="flex flex-wrap items-center justify-between gap-3 rounded-xl border border-ice-border bg-surface-container-low/60 p-3.5">
            <div className="flex items-center gap-3">
              <div className="flex flex-col items-center justify-center rounded-xl border border-ice-border bg-pure-white px-3 py-2 text-center shadow-xs">
                <span className="font-tabular-stat text-xl font-extrabold text-deep-navy">
                  {mediaComunidade.toFixed(1)}
                </span>
                <span className="font-label-sm text-[10px] text-secondary">de 5.0</span>
              </div>
              <div className="space-y-1">
                <StarRating nota={mediaComunidade} somenteLeitura tamanho="sm" />
                <p className="font-body-sm text-xs text-text-muted">
                  <strong className="text-deep-navy">{quantidadeValida}</strong>{' '}
                  {quantidadeValida === 1
                    ? 'avaliação da comunidade'
                    : 'avaliações da comunidade'}
                </p>
              </div>
            </div>

            <span className="rounded bg-deep-navy px-2.5 py-1 font-label-sm text-[11px] font-bold text-pure-white uppercase">
              {carta.rarity}
            </span>
          </div>

          {!podeAvaliar && (
            <div
              role="alert"
              className="flex items-start gap-2 rounded-xl bg-error-container p-3 font-body-sm text-body-sm text-on-error-container"
            >
              <Icon nome="block" className="text-[20px] text-error" />
              <span>
                {motivoInelegibilidade ??
                  'Apenas compradores com pedido pago e não reembolsado podem avaliar esta carta.'}
              </span>
            </div>
          )}

          {/* Bloco 3: Avaliação Centralizada + Comentário */}
          <div className="space-y-4 rounded-xl bg-surface-container-low/50 p-5">
            {ehEdicao && (
              <div className="flex flex-wrap items-center justify-between gap-2 rounded-xl bg-status-positive-bg px-3.5 py-2 font-label-sm text-label-sm text-status-positive-text">
                <div className="flex flex-wrap items-center gap-2">
                  <span className="inline-flex items-center gap-1 font-semibold">
                    <Icon nome="verified" preenchido className="text-[16px]" />
                    <span>✓ Avaliação Enviada</span>
                  </span>
                  <span className="rounded-full bg-pure-white/80 px-2 py-0.5 text-[11px] font-bold text-ocean-blue">
                    {minhaAvaliacao!.nota}.0 ★
                  </span>
                </div>
                <span className="font-body-sm text-[11px] text-status-positive-text/90">
                  Avaliado em {formatarData(minhaAvaliacao!.avaliadoEm)}
                </span>
              </div>
            )}

            <div className="flex flex-col items-center space-y-2 text-center">
              <span className="block font-label-md text-label-md font-semibold text-deep-navy">
                Sua Avaliação *
              </span>
              <StarRating
                nota={notaAtual}
                tamanho="lg"
                mostrarLegenda
                centralizado
                aoSelecionar={(novaNota) => {
                  setValue('nota', novaNota, { shouldDirty: true });
                  definirErroNota(null);
                }}
              />
              {erroNota && (
                <p role="alert" className="font-body-sm text-body-sm font-semibold text-error">
                  {erroNota}
                </p>
              )}
            </div>

            <div>
              <div className="flex items-center justify-between">
                <label
                  htmlFor="avaliacao-comentario"
                  className="block font-label-md text-label-md font-semibold text-deep-navy"
                >
                  Seu Comentário
                </label>
                <span className="font-label-sm text-xs font-medium text-secondary">
                  {ehEdicao ? 'Editável' : 'Opcional'}
                </span>
              </div>
              <textarea
                id="avaliacao-comentario"
                rows={3}
                maxLength={1000}
                placeholder="Compartilhe sua impressão sobre jogabilidade, arte ou custo-benefício..."
                {...register('comentario')}
                className="mt-1.5 w-full rounded-lg bg-pure-white px-3 py-2 font-body-md text-body-md text-deep-navy ring-1 ring-steel-border outline-none focus:ring-2 focus:ring-ocean-blue"
              />
            </div>
          </div>

          <div className="flex items-center justify-between gap-space-sm border-t border-ice-border pt-space-md">
            <button
              type="button"
              onClick={cancelar}
              className="rounded-lg bg-surface-container-low px-4 py-2.5 font-label-md text-label-md font-semibold text-secondary transition-colors hover:bg-surface-container"
            >
              Cancelar
            </button>
            <button
              type="submit"
              disabled={!podeAvaliar || salvar.isPending}
              className="rounded-lg bg-ocean-blue px-5 py-2.5 font-label-md text-label-md font-semibold text-pure-white shadow-sm transition-colors hover:bg-deep-navy disabled:cursor-not-allowed disabled:opacity-50"
            >
              {ehEdicao ? 'Atualizar Avaliação' : 'Salvar Avaliação'}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}
