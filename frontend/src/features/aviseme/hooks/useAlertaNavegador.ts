import { useEffect, useState } from 'react';
import { useAviseMeUiStore } from '../../../stores/aviseMeUiStore';
import type { NotificacaoDto } from '../types/aviseMe.types';

const suportado = () => typeof window !== 'undefined' && 'Notification' in window;

/**
 * Canal push (decisão D3): o envio fica registrado no backend, e o site aberto mostra um alerta
 * do navegador para cada notificação nova não lida, se o cliente permitiu.
 */
export function useAlertaNavegador(recentes: NotificacaoDto[] | undefined) {
  const alertados = useAviseMeUiStore((estado) => estado.alertados);
  const registrarAlertados = useAviseMeUiStore((estado) => estado.registrarAlertados);
  const [permissao, definirPermissao] = useState<NotificationPermission | 'indisponivel'>(() =>
    suportado() ? Notification.permission : 'indisponivel',
  );

  useEffect(() => {
    if (!recentes) return;
    const novas = recentes.filter((n) => n.leitura === 'NAO_LIDA' && !alertados.includes(n.id));
    if (novas.length === 0) return;
    if (permissao === 'granted') {
      for (const n of novas) {
        new Notification('TCGHub · Avise-me', {
          body: `${n.produtoNome} voltou ao estoque. Sua unidade está reservada por 30 minutos.`,
          tag: `aviseme-${n.id}`,
        });
      }
    }
    registrarAlertados(novas.map((n) => n.id));
  }, [recentes, alertados, permissao, registrarAlertados]);

  async function pedirPermissao() {
    if (!suportado()) return;
    definirPermissao(await Notification.requestPermission());
  }

  return { permissao, pedirPermissao };
}
