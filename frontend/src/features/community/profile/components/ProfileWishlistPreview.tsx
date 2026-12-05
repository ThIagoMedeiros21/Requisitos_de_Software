import { Link } from 'react-router';
import { Icon } from '../../../../components/ui/Icon';
import { useToastStore } from '../../../../stores/useToastStore';
import { useAutenticacao } from '../../../auth/api/authApi';
import { useMinhaWishlistOpcional } from '../../../store/wishlist/api/wishlistQueries';
import type { PerfilComunitarioVisaoDto } from '../types/profile.types';

export function ProfileWishlistPreview({ perfil }: { perfil: PerfilComunitarioVisaoDto }) {
  const publicar = useToastStore((estado) => estado.publicar);
  const { autenticado, usuario, autorizacoesDe } = useAutenticacao();

  const ehProprioPerfil =
    perfil.ehProprietario || (Boolean(usuario) && usuario === perfil.usuario);
  const podeConsultarWishlist = Boolean(autorizacoesDe('wishlist')?.buscar);

  // RN003: nunca consultar nem expor tokenPublico de terceiros a partir do username
  const { data: minhaWishlist } = useMinhaWishlistOpcional(
    ehProprioPerfil && autenticado && podeConsultarWishlist,
  );

  const compartilhada = Boolean(minhaWishlist?.publica && minhaWishlist?.tokenPublico);
  const caminhoPublico = compartilhada
    ? `/loja/wishlist/publica/${encodeURIComponent(minhaWishlist!.tokenPublico!)}`
    : null;

  function copiarLinkPublico() {
    if (!caminhoPublico) {
      return;
    }
    const origem = typeof window !== 'undefined' ? window.location.origin : '';
    const urlCompleta = `${origem}${caminhoPublico}`;
    if (navigator.clipboard?.writeText) {
      void navigator.clipboard.writeText(urlCompleta).catch(() => undefined);
    }
    publicar('sucesso', 'Link público da sua Wishlist copiado!');
  }

  return (
    <section className="flex flex-col justify-between rounded-xl border border-ice-border/60 bg-pure-white p-space-lg shadow-sm">
      <div className="space-y-space-sm">
        <div className="flex flex-wrap items-center justify-between gap-2">
          <div className="flex items-center gap-2">
            <Icon nome="bookmark" className="text-[22px] text-ocean-blue" />
            <h2 className="font-headline-md text-headline-md text-deep-navy">Wishlist</h2>
          </div>

          {ehProprioPerfil ? (
            compartilhada ? (
              <span className="rounded-full bg-status-positive-bg px-2.5 py-0.5 font-label-sm text-label-sm font-semibold text-status-positive-text">
                Pública • Token Ativo
              </span>
            ) : (
              <span className="rounded-full bg-surface-container px-2.5 py-0.5 font-label-sm text-label-sm font-semibold text-secondary">
                Privada
              </span>
            )
          ) : (
            <span className="rounded-full bg-surface-container px-2.5 py-0.5 font-label-sm text-label-sm font-semibold text-secondary">
              Acesso por Link Privado
            </span>
          )}
        </div>

        <p className="font-body-sm text-body-sm text-text-muted">
          {ehProprioPerfil
            ? compartilhada
              ? 'Sua wishlist está compartilhada por token exclusivo em modo somente leitura para quem receber o link.'
              : 'Sua wishlist é privada por padrão. Habilite o compartilhamento na tela de Wishlist para gerar um link seguro.'
            : 'Wishlists compartilhadas são privadas por padrão e acessadas apenas pelo link público secreto enviado diretamente pelo proprietário.'}
        </p>

        {perfil.preferenciasPublicas?.trim() && (
          <p className="font-body-sm text-xs text-secondary">
            Preferências públicas: {perfil.preferenciasPublicas}
          </p>
        )}
      </div>

      <div className="mt-space-md space-y-2.5">
        {ehProprioPerfil && caminhoPublico && (
          <div className="flex flex-wrap items-center justify-between gap-2 rounded-lg bg-surface-container-low p-2.5">
            <code className="truncate font-mono text-xs text-deep-navy">{caminhoPublico}</code>
            <button
              type="button"
              onClick={copiarLinkPublico}
              className="inline-flex items-center gap-1 rounded-md bg-pure-white px-2.5 py-1 font-label-sm text-label-sm font-semibold text-ocean-blue shadow-sm transition-colors hover:bg-sky-tint"
            >
              <Icon nome="content_copy" className="text-[15px]" />
              <span>Copiar</span>
            </button>
          </div>
        )}

        {ehProprioPerfil ? (
          <div className="flex flex-wrap items-center justify-between gap-2">
            {minhaWishlist && (
              <span className="font-body-sm text-xs text-text-muted">
                <strong className="font-tabular-stat text-deep-navy">
                  {minhaWishlist.totalItens}
                </strong>{' '}
                {minhaWishlist.totalItens === 1 ? 'item desejado' : 'itens desejados'}
              </span>
            )}
            <Link
              to="/loja/wishlist"
              className="inline-flex items-center gap-1.5 rounded-lg bg-sky-tint px-3 py-1.5 font-label-sm text-xs font-semibold text-ocean-blue no-underline transition-colors hover:bg-ocean-blue hover:text-pure-white"
            >
              <Icon nome="bookmark_added" className="text-[16px]" />
              <span>Gerenciar Wishlist</span>
            </Link>
          </div>
        ) : (
          <div className="flex items-center gap-2 rounded-lg bg-surface-container-low/80 px-3 py-2 font-body-sm text-xs text-text-muted">
            <Icon nome="lock" className="flex-shrink-0 text-[16px] text-secondary" />
            <span>Peça o link /loja/wishlist/publica/… ao colecionador para visualizar ou presentear.</span>
          </div>
        )}
      </div>
    </section>
  );
}
