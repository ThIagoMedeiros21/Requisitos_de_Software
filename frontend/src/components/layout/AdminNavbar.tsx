import { Link, useLocation, useNavigate } from 'react-router';
import { sair, useAutenticacao } from '../../features/auth/api/authApi';
import { Icon } from '../ui/Icon';

export function AdminNavbar() {
  const { usuario } = useAutenticacao();
  const navegar = useNavigate();
  const { pathname } = useLocation();

  const emAberturas = pathname.startsWith('/adm/aberturas');
  const emCatalogo = pathname.startsWith('/adm/catalogo');
  const emPedidos = pathname.startsWith('/adm/pedidos');
  const emDashboard = pathname.startsWith('/adm/dashboard');
  const emAviseMe = pathname.startsWith('/adm/avise-me');

  async function aoSair() {
    await sair();
    navegar('/login');
  }

  return (
    <header className="fixed top-0 z-50 w-full border-b border-ice-border bg-deep-navy text-pure-white shadow-sm">
      <div className="mx-auto flex h-16 max-w-7xl items-center justify-between gap-space-md px-margin md:px-margin-lg">
        <div className="flex items-center gap-space-lg">
          <div className="flex items-center gap-2.5">
            <Link
              to="/adm/aberturas"
              className="navbar-brand flex items-center gap-space-xs font-headline-md text-headline-md tracking-tight text-pure-white no-underline"
            >
              <Icon nome="admin_panel_settings" className="text-[26px] text-sky-tint" />
              <span>
                TCG<span className="font-extrabold text-sky-tint">Hub</span>
              </span>
            </Link>
            <span className="inline-flex items-center gap-1.5 rounded-full bg-ocean-blue/40 px-2.5 py-0.5 font-label-sm text-[11px] font-semibold text-sky-tint ring-1 ring-sky-tint/30">
              <span className="h-1.5 w-1.5 rounded-full bg-sky-tint" />
              <span>Admin • Produção</span>
            </span>
          </div>

          <nav aria-label="Navegação administrativa" className="hidden items-center gap-2 sm:flex">
            <Link
              to="/adm/aberturas"
              aria-current={emAberturas ? 'page' : undefined}
              className={`inline-flex items-center gap-1.5 rounded-lg px-3 py-1.5 font-label-md text-label-md no-underline transition-colors ${
                emAberturas
                  ? 'bg-ocean-blue font-bold text-pure-white shadow-sm'
                  : 'text-sky-tint/90 hover:bg-pure-white/10 hover:text-pure-white'
              }`}
            >
              <Icon nome="library_music" className="text-[18px]" />
              <span>Aberturas</span>
            </Link>
            <Link
              to="/adm/catalogo"
              aria-current={emCatalogo ? 'page' : undefined}
              className={`inline-flex items-center gap-1.5 rounded-lg px-3 py-1.5 font-label-md text-label-md no-underline transition-colors ${
                emCatalogo
                  ? 'bg-ocean-blue font-bold text-pure-white shadow-sm'
                  : 'text-sky-tint/90 hover:bg-pure-white/10 hover:text-pure-white'
              }`}
            >
              <Icon nome="inventory_2" className="text-[18px]" />
              <span>Catálogo</span>
            </Link>
            <Link
              to="/adm/pedidos"
              aria-current={emPedidos ? 'page' : undefined}
              className={`inline-flex items-center gap-1.5 rounded-lg px-3 py-1.5 font-label-md text-label-md no-underline transition-colors ${
                emPedidos
                  ? 'bg-ocean-blue font-bold text-pure-white shadow-sm'
                  : 'text-sky-tint/90 hover:bg-pure-white/10 hover:text-pure-white'
              }`}
            >
              <Icon nome="receipt_long" className="text-[18px]" />
              <span>Pedidos</span>
            </Link>
            <Link
              to="/adm/dashboard"
              aria-current={emDashboard ? 'page' : undefined}
              className={`inline-flex items-center gap-1.5 rounded-lg px-3 py-1.5 font-label-md text-label-md no-underline transition-colors ${
                emDashboard
                  ? 'bg-ocean-blue font-bold text-pure-white shadow-sm'
                  : 'text-sky-tint/90 hover:bg-pure-white/10 hover:text-pure-white'
              }`}
            >
              <Icon nome="monitoring" className="text-[18px]" />
              <span>Dashboard</span>
            </Link>
            <Link
              to="/adm/avise-me"
              aria-current={emAviseMe ? 'page' : undefined}
              className={`inline-flex items-center gap-1.5 rounded-lg px-3 py-1.5 font-label-md text-label-md no-underline transition-colors ${
                emAviseMe
                  ? 'bg-ocean-blue font-bold text-pure-white shadow-sm'
                  : 'text-sky-tint/90 hover:bg-pure-white/10 hover:text-pure-white'
              }`}
            >
              <Icon nome="notifications_active" className="text-[18px]" />
              <span>Avise-me</span>
            </Link>
          </nav>
        </div>

        <div className="flex items-center gap-space-sm">
          <Link
            to="/"
            className="inline-flex items-center gap-1.5 rounded-lg border border-sky-tint/30 bg-pure-white/10 px-3 py-1.5 font-label-sm text-label-sm font-semibold text-pure-white no-underline transition-colors hover:bg-pure-white/20"
          >
            <Icon nome="storefront" className="text-[16px]" />
            <span>Voltar à Loja</span>
          </Link>

          {usuario && (
            <span className="hidden items-center gap-1.5 rounded-full bg-pure-white/10 py-1 pr-3 pl-1.5 text-pure-white sm:inline-flex">
              <span className="flex h-6 w-6 items-center justify-center rounded-full bg-ocean-blue text-pure-white">
                <Icon nome="person" className="text-[15px]" />
              </span>
              <span className="font-label-sm text-xs font-semibold">{usuario}</span>
            </span>
          )}

          <button
            type="button"
            onClick={aoSair}
            className="rounded-lg bg-pure-white/15 px-3 py-1.5 font-label-sm text-label-sm font-semibold text-pure-white transition-colors hover:bg-pure-white/25"
          >
            Sair
          </button>
        </div>
      </div>
    </header>
  );
}
