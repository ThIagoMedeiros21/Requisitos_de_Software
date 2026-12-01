import { useEffect } from 'react';
import {
  recuperarSessaoAutomaticamente,
  useAutenticacao,
} from '../features/auth/api/authApi';
import { registrarReautenticador, registrarRecuperadorSessao } from '../lib/api';
import { useAuthModalStore } from '../stores/useAuthModalStore';

const INTERVALO_KEEPALIVE_MS = 10 * 60 * 1000;

/**
 * Registra a recuperação automática silenciosa de sessão (401/403 CSRF + retorno de aba inativa
 * + keep-alive periódico) com fallback seguro para o modal de reautenticação.
 */
export function useSessionRecovery() {
  const { autenticado } = useAutenticacao();

  useEffect(() => {
    const desfazerRecuperador = registrarRecuperadorSessao(recuperarSessaoAutomaticamente);
    const desfazerReautenticador = registrarReautenticador(() =>
      useAuthModalStore.getState().solicitar(),
    );
    return () => {
      desfazerRecuperador();
      desfazerReautenticador();
    };
  }, []);

  useEffect(() => {
    if (!autenticado) {
      return;
    }

    const aoMudarVisibilidade = () => {
      if (document.visibilityState === 'visible') {
        void recuperarSessaoAutomaticamente();
      }
    };

    const temporizador = window.setInterval(() => {
      if (document.visibilityState === 'visible') {
        void recuperarSessaoAutomaticamente();
      }
    }, INTERVALO_KEEPALIVE_MS);

    document.addEventListener('visibilitychange', aoMudarVisibilidade);
    return () => {
      window.clearInterval(temporizador);
      document.removeEventListener('visibilitychange', aoMudarVisibilidade);
    };
  }, [autenticado]);
}
