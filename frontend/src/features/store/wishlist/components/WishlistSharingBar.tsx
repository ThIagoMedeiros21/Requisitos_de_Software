import { Icon } from '../../../../components/ui/Icon';
import { useToastStore } from '../../../../stores/useToastStore';

export interface WishlistSharingBarProps {
  publica: boolean;
  tokenPublico: string | null;
  totalNotificacoesNaoLidas: number;
  podeAlterar: boolean;
  carregandoAcao: boolean;
  onHabilitar: () => void;
  onDesabilitar: () => void;
  onRotacionar: () => void;
  onAbrirAlertas: () => void;
}

export function WishlistSharingBar({
  publica,
  tokenPublico,
  totalNotificacoesNaoLidas,
  podeAlterar,
  carregandoAcao,
  onHabilitar,
  onDesabilitar,
  onRotacionar,
  onAbrirAlertas,
}: WishlistSharingBarProps) {
  const publicar = useToastStore((estado) => estado.publicar);
  const caminhoPublico = tokenPublico ? `/loja/wishlist/publica/${tokenPublico}` : null;

  async function copiarLink() {
    if (!caminhoPublico) {
      return;
    }
    const urlCompleta =
      typeof window !== 'undefined' ? `${window.location.origin}${caminhoPublico}` : caminhoPublico;
    try {
      if (typeof navigator !== 'undefined' && navigator.clipboard?.writeText) {
        await navigator.clipboard.writeText(urlCompleta);
      }
      publicar('sucesso', 'Link público da wishlist copiado!');
    } catch {
      publicar('info', `Link público: ${urlCompleta}`);
    }
  }

  return (
    <div className="flex flex-wrap items-center gap-2">
      {publica && caminhoPublico ? (
        <div className="flex flex-wrap items-center gap-2 rounded-xl border border-ice-border bg-surface-container-low px-3 py-1.5">
          <span
            className="inline-block h-2 w-2 rounded-full bg-status-positive-text"
            aria-hidden="true"
          />
          <code className="max-w-[230px] truncate font-mono text-xs text-deep-navy">
            {caminhoPublico}
          </code>

          <button
            type="button"
            onClick={() => {
              void copiarLink();
            }}
            className="inline-flex items-center gap-1 rounded-lg border border-ice-border bg-pure-white px-2.5 py-1 font-label-sm text-xs font-semibold text-ocean-blue transition-colors hover:bg-sky-tint"
          >
            <Icon nome="content_copy" className="text-[14px]" />
            <span>Copiar Link</span>
          </button>

          {podeAlterar && (
            <button
              type="button"
              disabled={carregandoAcao}
              onClick={onRotacionar}
              className="inline-flex items-center gap-1 rounded-lg border border-ice-border bg-pure-white px-2.5 py-1 font-label-sm text-xs font-semibold text-deep-navy transition-colors hover:bg-surface-container disabled:opacity-50"
            >
              <Icon nome="refresh" className="text-[14px]" />
              <span>Rotacionar Token</span>
            </button>
          )}

          {podeAlterar && (
            <button
              type="button"
              role="switch"
              aria-checked={true}
              aria-label="Compartilhamento público da wishlist"
              disabled={carregandoAcao}
              onClick={onDesabilitar}
              className="inline-flex items-center gap-1.5 rounded-lg bg-ocean-blue px-2.5 py-1 font-label-sm text-xs font-semibold text-pure-white transition-colors hover:bg-deep-navy disabled:opacity-50"
            >
              <Icon nome="public" className="text-[14px]" />
              <span>Pública</span>
            </button>
          )}
        </div>
      ) : (
        <div className="flex flex-wrap items-center gap-2 rounded-xl border border-ice-border bg-surface-container-low px-3 py-1.5">
          <Icon nome="lock" className="text-[15px] text-text-muted" />
          <span className="font-label-sm text-xs text-text-muted">Privada (somente você)</span>
          {podeAlterar && (
            <button
              type="button"
              role="switch"
              aria-checked={false}
              aria-label="Compartilhamento público da wishlist"
              disabled={carregandoAcao}
              onClick={onHabilitar}
              className="inline-flex items-center gap-1.5 rounded-lg border border-steel-border bg-pure-white px-2.5 py-1 font-label-sm text-xs font-semibold text-deep-navy transition-colors hover:bg-sky-tint disabled:opacity-50"
            >
              <Icon nome="share" className="text-[14px]" />
              <span>Privada</span>
            </button>
          )}
        </div>
      )}

      <button
        type="button"
        onClick={onAbrirAlertas}
        className="inline-flex items-center gap-1.5 rounded-xl border border-ice-border bg-pure-white px-3 py-2 font-label-sm text-xs font-semibold text-deep-navy transition-colors hover:bg-surface-container-low"
      >
        <Icon nome="notifications" className="text-[16px] text-ocean-blue" />
        <span>Alertas</span>
        <span
          className={`rounded-full px-2 py-0.5 font-tabular-stat text-[11px] font-bold ${
            totalNotificacoesNaoLidas > 0
              ? 'bg-cobalt-accent text-pure-white'
              : 'bg-surface-container-low text-text-muted'
          }`}
        >
          {totalNotificacoesNaoLidas}
        </span>
      </button>
    </div>
  );
}
