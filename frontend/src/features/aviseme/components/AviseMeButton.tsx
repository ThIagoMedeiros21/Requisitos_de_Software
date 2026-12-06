import { useQuery } from '@tanstack/react-query';
import { useState } from 'react';
import { Link, useLocation } from 'react-router';
import { Icon } from '../../../components/ui/Icon';
import { mensagemErro } from '../../../lib/api';
import { useAutenticacao } from '../../auth/api/authApi';
import {
  consultaSituacao,
  useAutorizacoesAviseMe,
  useCancelarInscricao,
  useInscrever,
  useUsarReserva,
} from '../api/aviseMeQueries';
import { formatarHora } from '../types/aviseMe.types';

interface Faixa {
  tipo: 'sucesso' | 'erro';
  mensagem: string;
}

const CLASSE_BOTAO =
  'inline-flex items-center justify-center gap-1.5 rounded-xl px-4 py-2.5 font-label-md text-sm font-semibold transition-colors disabled:cursor-not-allowed disabled:opacity-50';

/**
 * Tela T-P21: botão autocontido do Avise-me, inserido na área "Esgotado" da página do produto
 * (decisão D4). Some quando o produto não é elegível e o cliente não tem fila nem reserva.
 */
export function AviseMeButton({ sku, nome }: { sku: string; nome: string }) {
  const { autenticado } = useAutenticacao();
  const autorizacoes = useAutorizacoesAviseMe();
  const { pathname } = useLocation();
  const situacao = useQuery(consultaSituacao(sku)).data;
  const inscrever = useInscrever(sku);
  const cancelar = useCancelarInscricao(sku);
  const usarReserva = useUsarReserva();
  const [faixa, definirFaixa] = useState<Faixa | null>(null);

  if (!situacao || (autenticado && autorizacoes?.inscrever === false)) {
    return null;
  }

  const aoErrar = (erro: unknown) => definirFaixa({ tipo: 'erro', mensagem: mensagemErro(erro) });

  let conteudo;
  if (!autenticado) {
    if (!situacao.exibirBotao) return null;
    conteudo = (
      <Link
        to={`/login?retorno=${encodeURIComponent(pathname)}`}
        className={`${CLASSE_BOTAO} border border-ocean-blue/30 bg-sky-tint text-ocean-blue no-underline hover:bg-ocean-blue hover:text-pure-white`}
      >
        <Icon nome="login" className="text-[18px]" />
        <span>Entre para ser avisado</span>
      </Link>
    );
  } else if (situacao.reserva) {
    const reserva = situacao.reserva;
    conteudo = (
      <div className="flex flex-wrap items-center gap-2">
        <span className="inline-flex items-center gap-1.5 rounded-full bg-status-positive-bg px-3 py-1 font-label-sm text-xs font-bold text-status-positive-text">
          <Icon nome="timer" className="text-[16px]" />
          <span>Reservado para você até {formatarHora(reserva.expiraEm)}</span>
        </span>
        <button
          type="button"
          disabled={usarReserva.isPending}
          onClick={() => usarReserva.mutate(reserva.notificacao)}
          className={`${CLASSE_BOTAO} bg-ocean-blue text-pure-white hover:bg-deep-navy`}
        >
          <Icon nome="shopping_cart_checkout" className="text-[18px]" />
          <span>Usar minha reserva</span>
        </button>
      </div>
    );
  } else if (situacao.inscrito) {
    conteudo = (
      <div className="flex flex-wrap items-center gap-2">
        <span className="inline-flex items-center gap-1.5 rounded-full bg-sky-tint px-3 py-1 font-label-sm text-xs font-bold text-ocean-blue">
          <Icon nome="notifications_active" className="text-[16px]" />
          <span>Você está na fila · posição {situacao.posicao}</span>
        </span>
        <button
          type="button"
          disabled={cancelar.isPending}
          onClick={() =>
            cancelar.mutate(undefined, {
              onSuccess: () =>
                definirFaixa({ tipo: 'sucesso', mensagem: `Aviso de ${nome} cancelado.` }),
              onError: aoErrar,
            })
          }
          className={`${CLASSE_BOTAO} border border-steel-border text-secondary hover:bg-surface-container-low`}
        >
          <Icon nome="notifications_off" className="text-[18px]" />
          <span>Cancelar aviso</span>
        </button>
      </div>
    );
  } else if (situacao.exibirBotao) {
    conteudo = (
      <button
        type="button"
        disabled={inscrever.isPending}
        onClick={() =>
          inscrever.mutate(undefined, {
            onSuccess: ({ posicao }) =>
              definirFaixa({
                tipo: 'sucesso',
                mensagem: `Você entrou na fila do Avise-me de ${nome} (posição ${posicao}).`,
              }),
            onError: aoErrar,
          })
        }
        className={`${CLASSE_BOTAO} border border-ocean-blue/30 bg-sky-tint text-ocean-blue hover:bg-ocean-blue hover:text-pure-white`}
      >
        <Icon nome="notifications" className="text-[18px]" />
        <span>Avise-me quando chegar</span>
      </button>
    );
  } else {
    return null;
  }

  return (
    <section aria-label="Avise-me" className="space-y-2">
      {conteudo}
      {faixa && (
        <p
          role={faixa.tipo === 'erro' ? 'alert' : 'status'}
          className={`flex items-center gap-1.5 rounded-lg px-3 py-2 font-body-sm text-xs font-semibold ${
            faixa.tipo === 'erro'
              ? 'bg-error-container text-on-error-container'
              : 'bg-status-positive-bg text-status-positive-text'
          }`}
        >
          <Icon nome={faixa.tipo === 'erro' ? 'error' : 'check_circle'} className="text-[16px]" />
          <span>{faixa.mensagem}</span>
        </p>
      )}
    </section>
  );
}
