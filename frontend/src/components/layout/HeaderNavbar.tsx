import { type FormEvent, useEffect, useRef, useState } from 'react';
import { Link, useLocation, useNavigate } from 'react-router';
import { sair, useAutenticacao } from '../../features/auth/api/authApi';
import { NotificationBell } from '../../features/aviseme/components/NotificationBell';
import { useUnifiedCart } from '../../features/store/checkout/hooks/useUnifiedCart';
import { Icon } from '../ui/Icon';

export function HeaderNavbar() {
  const { autenticado, usuario, autorizacoesDe } = useAutenticacao();
  const { quantidadeTotalItens } = useUnifiedCart();
  const navegar = useNavigate();
  const { pathname } = useLocation();
  const [gavetaAberta, definirGavetaAberta] = useState(false);
  const [termoBusca, definirTermoBusca] = useState('');
  const inputBuscaRef = useRef<HTMLInputElement | null>(null);

  const podeAdministrarAberturas = Boolean(autorizacoesDe('abertura')?.incluir);

  const emInicio = pathname === '/';
  const emCatalogo =
    pathname.startsWith('/catalogo') ||
    pathname.startsWith('/loja/catalogo') ||
    pathname.startsWith('/loja/produtos');
  const emRecomendacoes = pathname.startsWith('/loja/recomendacoes');
  const emWishlist = pathname.startsWith('/loja/wishlist') || pathname.startsWith('/wishlist');
  const emPedidos = pathname.startsWith('/pedidos') || pathname.startsWith('/loja/pedidos');
  const emComunidade = pathname.startsWith('/comunidade');
  const podeConsultarRecomendacoes = autorizacoesDe('recomendacao')?.buscar !== false;
  const podeConsultarWishlist = autorizacoesDe('wishlist')?.buscar !== false;

  useEffect(() => {
    function aoPressionarTecla(evento: KeyboardEvent) {
      if ((evento.metaKey || evento.ctrlKey) && evento.key.toLowerCase() === 'k') {
        evento.preventDefault();
        inputBuscaRef.current?.focus();
      }
    }
    window.addEventListener('keydown', aoPressionarTecla);
    return () => window.removeEventListener('keydown', aoPressionarTecla);
  }, []);

  const classeItemNav = (ativo: boolean) =>
    ativo
      ? 'relative rounded-lg bg-primary px-3 py-1.5 font-label-md text-label-md font-bold text-pure-white no-underline shadow-sm transition-colors'
      : 'rounded-lg px-3 py-1.5 font-label-md text-label-md text-on-surface-variant no-underline transition-colors hover:bg-surface-container-low hover:text-on-surface';

  function aoBuscarGlobal(evento: FormEvent<HTMLFormElement>) {
    evento.preventDefault();
    const limpo = termoBusca.trim();
    definirGavetaAberta(false);
    navegar(limpo ? `/catalogo?termo=${encodeURIComponent(limpo)}` : '/catalogo');
  }

  async function aoSair() {
    definirGavetaAberta(false);
    await sair();
    navegar('/login');
  }

  return (
    <>
      <header className="fixed top-0 z-50 w-full bg-pure-white/95 shadow-[0_1px_8px_rgba(10,37,64,0.06)] backdrop-blur-xl">
        <div className="mx-auto flex h-16 max-w-7xl items-center justify-between gap-space-md px-margin md:px-margin-lg">
          <div className="flex flex-shrink-0 items-center gap-space-lg">
            <button
              type="button"
              aria-label="Abrir Menu de Navegação"
              onClick={() => definirGavetaAberta(true)}
              className="mr-1 flex items-center justify-center rounded-lg p-2 text-on-surface-variant transition-colors hover:bg-surface-container-low hover:text-on-surface lg:hidden"
            >
              <Icon nome="menu" className="text-[24px]" />
            </button>

            <Link
              to="/"
              className="navbar-brand flex items-center gap-space-xs font-headline-md text-headline-md tracking-tight text-primary no-underline"
            >
              <Icon nome="style" className="text-[26px] text-ocean-blue" />
              <span>
                TCG<span className="font-extrabold text-ocean-blue">Hub</span>
              </span>
            </Link>

            <nav
              aria-label="Navegação principal"
              className="hidden items-center gap-space-xs lg:flex"
            >
              <Link
                to="/"
                aria-current={emInicio ? 'page' : undefined}
                className={classeItemNav(emInicio)}
              >
                Início
                {emInicio && (
                  <span className="absolute right-2 bottom-0 left-2 h-0.5 rounded-full bg-cobalt-accent" />
                )}
              </Link>
              <Link
                to="/catalogo"
                aria-current={emCatalogo ? 'page' : undefined}
                className={classeItemNav(emCatalogo)}
              >
                Catálogo
                {emCatalogo && (
                  <span className="absolute right-2 bottom-0 left-2 h-0.5 rounded-full bg-cobalt-accent" />
                )}
              </Link>
              {autenticado && podeConsultarRecomendacoes && (
                <Link
                  to="/loja/recomendacoes"
                  aria-current={emRecomendacoes ? 'page' : undefined}
                  className={classeItemNav(emRecomendacoes)}
                >
                  Recomendações
                  {emRecomendacoes && (
                    <span className="absolute right-2 bottom-0 left-2 h-0.5 rounded-full bg-cobalt-accent" />
                  )}
                </Link>
              )}
              <Link
                to="/comunidade/perfil"
                aria-current={emComunidade ? 'page' : undefined}
                className={classeItemNav(emComunidade)}
              >
                Comunidade
                {emComunidade && (
                  <span className="absolute right-2 bottom-0 left-2 h-0.5 rounded-full bg-cobalt-accent" />
                )}
              </Link>
              {autenticado && (
                <Link
                  to="/pedidos"
                  aria-current={emPedidos ? 'page' : undefined}
                  className={classeItemNav(emPedidos)}
                >
                  Meus Pedidos
                  {emPedidos && (
                    <span className="absolute right-2 bottom-0 left-2 h-0.5 rounded-full bg-cobalt-accent" />
                  )}
                </Link>
              )}
              {autenticado && podeConsultarWishlist && (
                <Link
                  to="/loja/wishlist"
                  aria-current={emWishlist ? 'page' : undefined}
                  className={classeItemNav(emWishlist)}
                >
                  Wishlist
                  {emWishlist && (
                    <span className="absolute right-2 bottom-0 left-2 h-0.5 rounded-full bg-cobalt-accent" />
                  )}
                </Link>
              )}
              {autenticado && podeAdministrarAberturas && (
                <Link
                  to="/adm/aberturas"
                  className="inline-flex items-center gap-1 rounded-lg bg-sky-tint px-3 py-1.5 font-label-md text-label-md font-semibold text-ocean-blue no-underline transition-colors hover:bg-ocean-blue hover:text-pure-white"
                >
                  <Icon nome="admin_panel_settings" className="text-[16px]" />
                  <span>Painel Admin</span>
                </Link>
              )}
            </nav>
          </div>

          <form
            onSubmit={aoBuscarGlobal}
            role="search"
            className="mx-space-sm hidden max-w-md flex-1 sm:block"
          >
            <div className="relative flex items-center">
              <Icon
                nome="search"
                className="pointer-events-none absolute left-3 text-[20px] text-outline"
              />
              <input
                ref={inputBuscaRef}
                type="search"
                value={termoBusca}
                onChange={(evento) => definirTermoBusca(evento.target.value)}
                aria-label="Buscar carta por nome ou código"
                placeholder="Buscar por código ou nome (ex: OP05-119, Yamato)..."
                className="w-full rounded-lg bg-surface-container-lowest py-2 pr-12 pl-10 font-body-sm text-body-sm text-deep-navy ring-1 ring-steel-border transition-all outline-none placeholder:text-outline focus:ring-2 focus:ring-ocean-blue"
              />
              <kbd className="pointer-events-none absolute right-3 rounded border border-steel-border bg-surface-container px-1.5 py-0.5 font-mono text-[10px] text-secondary">
                ⌘K
              </kbd>
            </div>
          </form>

          <div className="flex flex-shrink-0 items-center gap-space-sm">
            <NotificationBell />
            <Link
              to="/carrinho"
              aria-label="Carrinho de Compras"
              className="relative rounded-lg p-2 text-on-surface-variant no-underline transition-colors hover:bg-surface-container-low hover:text-on-surface"
            >
              <Icon nome="shopping_bag" className="text-[24px]" />
              {quantidadeTotalItens > 0 && (
                <span
                  data-testid="badge-carrinho-itens"
                  className="absolute top-1 right-1 flex h-4 min-w-4 items-center justify-center rounded-full bg-ocean-blue px-1 font-label-sm text-[10px] leading-tight font-bold text-pure-white"
                >
                  {quantidadeTotalItens}
                </span>
              )}
            </Link>

            {!autenticado ? (
              <div className="flex items-center gap-space-xs">
                <Link
                  to="/login"
                  className="rounded-lg px-3.5 py-1.5 font-label-md text-label-md font-semibold text-secondary no-underline transition-colors hover:bg-surface-container-low hover:text-deep-navy"
                >
                  Entrar
                </Link>
                <Link
                  to="/cadastro"
                  className="rounded-lg bg-ocean-blue px-3.5 py-1.5 font-label-md text-label-md font-semibold text-pure-white no-underline shadow-sm transition-colors hover:bg-deep-navy"
                >
                  Criar Conta
                </Link>
              </div>
            ) : (
              <>
                <Link
                  to="/comunidade/perfil"
                  title="Ver Meu Perfil"
                  className="flex items-center gap-1.5 rounded-full bg-surface-container-low py-1 pr-3 pl-1 text-deep-navy no-underline transition-colors hover:bg-sky-tint"
                >
                  <span className="flex h-7 w-7 items-center justify-center rounded-full bg-primary text-on-primary">
                    <Icon nome="person" className="text-[16px]" />
                  </span>
                  <span className="font-label-sm text-label-sm font-semibold">{usuario}</span>
                </Link>

                <button
                  type="button"
                  onClick={aoSair}
                  className="rounded-lg bg-surface-container-low px-3 py-1.5 font-label-sm text-label-sm font-semibold text-secondary transition-colors hover:bg-surface-container hover:text-deep-navy"
                >
                  Sair
                </button>
              </>
            )}
          </div>
        </div>
      </header>

      {gavetaAberta && (
        <div className="fixed inset-0 z-50 lg:hidden">
          <div
            aria-hidden="true"
            onClick={() => definirGavetaAberta(false)}
            className="fixed inset-0 bg-deep-navy/60 backdrop-blur-sm"
          />
          <aside className="fixed top-0 right-0 z-50 flex h-full w-72 max-w-[85vw] flex-col justify-between border-l border-ice-border bg-pure-white shadow-level-4">
            <div className="flex items-center justify-between border-b border-ice-border bg-surface-container-low/40 p-space-md">
              <div className="flex items-center gap-space-xs font-headline-md text-headline-md tracking-tight text-primary">
                <Icon nome="style" className="text-[24px] text-ocean-blue" />
                <span>
                  TCG<span className="font-extrabold text-ocean-blue">Hub</span>
                </span>
              </div>
              <button
                type="button"
                aria-label="Fechar Menu"
                onClick={() => definirGavetaAberta(false)}
                className="rounded-lg p-2 text-secondary transition-colors hover:bg-surface-container hover:text-deep-navy"
              >
                <Icon nome="close" className="text-[22px]" />
              </button>
            </div>

            <div className="flex-1 space-y-2 overflow-y-auto p-space-md">
              <Link
                to="/"
                onClick={() => definirGavetaAberta(false)}
                className="flex items-center gap-2 rounded-xl px-3.5 py-2.5 font-label-md text-label-md font-semibold text-deep-navy no-underline hover:bg-surface-container-low"
              >
                <Icon nome="home" className="text-[18px]" />
                Início
              </Link>
              <Link
                to="/catalogo"
                onClick={() => definirGavetaAberta(false)}
                className="flex items-center gap-2 rounded-xl px-3.5 py-2.5 font-label-md text-label-md font-semibold text-deep-navy no-underline hover:bg-surface-container-low"
              >
                <Icon nome="storefront" className="text-[18px]" />
                Catálogo
              </Link>
              <Link
                to="/carrinho"
                onClick={() => definirGavetaAberta(false)}
                className="flex items-center justify-between gap-2 rounded-xl px-3.5 py-2.5 font-label-md text-label-md font-semibold text-deep-navy no-underline hover:bg-surface-container-low"
              >
                <span className="flex items-center gap-2">
                  <Icon nome="shopping_bag" className="text-[18px]" />
                  Carrinho de Compras
                </span>
                {quantidadeTotalItens > 0 && (
                  <span className="rounded-full bg-ocean-blue px-2 py-0.5 font-label-sm text-[11px] font-bold text-pure-white">
                    {quantidadeTotalItens}
                  </span>
                )}
              </Link>

              {autenticado && (
                <>
                  {podeConsultarRecomendacoes && (
                    <Link
                      to="/loja/recomendacoes"
                      onClick={() => definirGavetaAberta(false)}
                      className="flex items-center gap-2 rounded-xl px-3.5 py-2.5 font-label-md text-label-md font-semibold text-deep-navy no-underline hover:bg-surface-container-low"
                    >
                      <Icon nome="auto_awesome" className="text-[18px]" />
                      Recomendações
                    </Link>
                  )}
                  {podeConsultarWishlist && (
                    <Link
                      to="/loja/wishlist"
                      onClick={() => definirGavetaAberta(false)}
                      className="flex items-center gap-2 rounded-xl px-3.5 py-2.5 font-label-md text-label-md font-semibold text-deep-navy no-underline hover:bg-surface-container-low"
                    >
                      <Icon nome="bookmark" className="text-[18px]" />
                      Wishlist
                    </Link>
                  )}
                  <Link
                    to="/pedidos"
                    onClick={() => definirGavetaAberta(false)}
                    className="flex items-center gap-2 rounded-xl px-3.5 py-2.5 font-label-md text-label-md font-semibold text-deep-navy no-underline hover:bg-surface-container-low"
                  >
                    <Icon nome="receipt_long" className="text-[18px]" />
                    Meus Pedidos
                  </Link>
                  <Link
                    to="/comunidade/perfil"
                    onClick={() => definirGavetaAberta(false)}
                    className="flex items-center gap-2 rounded-xl bg-primary px-3.5 py-2.5 font-label-md text-label-md font-semibold text-pure-white no-underline"
                  >
                    <Icon nome="badge" className="text-[18px]" />
                    Comunidade / Perfil
                  </Link>
                  <Link
                    to="/comunidade/colecao"
                    onClick={() => definirGavetaAberta(false)}
                    className="flex items-center gap-2 rounded-xl px-3.5 py-2.5 font-label-md text-label-md font-semibold text-deep-navy no-underline hover:bg-surface-container-low"
                  >
                    <Icon nome="auto_stories" className="text-[18px]" />
                    Minha Coleção
                  </Link>
                  <Link
                    to="/comunidade/decks-favoritos"
                    onClick={() => definirGavetaAberta(false)}
                    className="flex items-center gap-2 rounded-xl px-3.5 py-2.5 font-label-md text-label-md font-semibold text-deep-navy no-underline hover:bg-surface-container-low"
                  >
                    <Icon nome="view_carousel" className="text-[18px]" />
                    Decks Favoritos
                  </Link>
                  <Link
                    to="/comunidade/amigos"
                    onClick={() => definirGavetaAberta(false)}
                    className="flex items-center gap-2 rounded-xl px-3.5 py-2.5 font-label-md text-label-md font-semibold text-deep-navy no-underline hover:bg-surface-container-low"
                  >
                    <Icon nome="group" className="text-[18px]" />
                    Rede de Amigos
                  </Link>
                  <Link
                    to="/comunidade/aberturas"
                    onClick={() => definirGavetaAberta(false)}
                    className="flex items-center gap-2 rounded-xl px-3.5 py-2.5 font-label-md text-label-md font-semibold text-deep-navy no-underline hover:bg-surface-container-low"
                  >
                    <Icon nome="library_music" className="text-[18px]" />
                    Abertura Preferida
                  </Link>
                  {podeAdministrarAberturas && (
                    <Link
                      to="/adm/aberturas"
                      onClick={() => definirGavetaAberta(false)}
                      className="flex items-center gap-2 rounded-xl bg-sky-tint px-3.5 py-2.5 font-label-md text-label-md font-semibold text-ocean-blue no-underline hover:bg-ocean-blue hover:text-pure-white"
                    >
                      <Icon nome="admin_panel_settings" className="text-[18px]" />
                      Painel Admin
                    </Link>
                  )}
                </>
              )}
            </div>
          </aside>
        </div>
      )}
    </>
  );
}
