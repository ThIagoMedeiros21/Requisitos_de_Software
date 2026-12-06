import { useQuery } from '@tanstack/react-query';
import { Link } from 'react-router';
import { Icon } from '../../../../components/ui/Icon';
import { useCatalogUiStore } from '../../../../stores/catalogUiStore';
import { useAutenticacao } from '../../../auth/api/authApi';
import { consultaIndicadores, consultaProdutos } from '../api/adminCatalogQueries';
import { CatalogFilterBar } from '../components/CatalogFilterBar';
import { CatalogProductTable } from '../components/CatalogProductTable';
import { CatalogResultBanner } from '../components/CatalogResultBanner';
import { ConfirmNewProductModal } from '../components/ConfirmNewProductModal';
import { EditProductDrawer } from '../components/EditProductDrawer';
import { NewProductDrawer } from '../components/NewProductDrawer';
import { SoldOutProductModal } from '../components/SoldOutProductModal';
import { StockAuditLogModal } from '../components/StockAuditLogModal';
import { formatarReal, LIMITE_ESTOQUE_BAIXO } from '../types/adminCatalog.types';

function CartaoIndicador({
  icone,
  rotulo,
  valor,
  detalhe,
  destaque = false,
}: {
  icone: string;
  rotulo: string;
  valor: string;
  detalhe: string;
  destaque?: boolean;
}) {
  return (
    <div
      className={`flex items-start gap-3 rounded-2xl border p-4 shadow-sm ${
        destaque ? 'border-status-warning-text/30 bg-status-warning-bg' : 'border-ice-border/60 bg-pure-white'
      }`}
    >
      <span
        className={`flex h-10 w-10 flex-shrink-0 items-center justify-center rounded-xl ${
          destaque ? 'bg-pure-white text-status-warning-text' : 'bg-sky-tint text-ocean-blue'
        }`}
      >
        <Icon nome={icone} className="text-[22px]" />
      </span>
      <div>
        <p className="font-label-sm text-label-sm text-secondary">{rotulo}</p>
        <p className="font-headline-md text-headline-md text-deep-navy">{valor}</p>
        <p className="font-body-sm text-[11px] text-text-muted">{detalhe}</p>
      </div>
    </div>
  );
}

/** Tela T-P01: "Gestão do Catálogo One Piece TCG" (T1 · adm/F002). */
export function AdminCatalogPage() {
  const { autorizacoesDe } = useAutenticacao();
  const ehAdmin = Boolean(autorizacoesDe('catalogoAdm')?.incluir);
  const filtros = useCatalogUiStore((estado) => estado.filtros);
  const irParaPagina = useCatalogUiStore((estado) => estado.irParaPagina);
  const abrirCadastro = useCatalogUiStore((estado) => estado.abrirCadastro);

  const produtos = useQuery({ ...consultaProdutos(filtros), enabled: ehAdmin });
  const indicadores = useQuery({ ...consultaIndicadores(), enabled: ehAdmin });

  if (!ehAdmin) {
    return (
      <div className="mx-auto max-w-3xl px-margin py-space-xxl">
        <div
          role="alert"
          className="flex items-start gap-space-md rounded-2xl border border-ice-border bg-pure-white p-space-xl shadow-sm"
        >
          <span className="flex h-12 w-12 flex-shrink-0 items-center justify-center rounded-xl bg-error-container text-error">
            <Icon nome="lock" className="text-[26px]" />
          </span>
          <div className="space-y-2">
            <h1 className="font-headline-md text-headline-md text-deep-navy">Acesso restrito a administradores</h1>
            <p className="font-body-md text-body-md text-text-muted">
              Apenas usuários com autorização <strong>ADMINISTRADOR</strong> podem gerenciar o catálogo de
              produtos (RN009).
            </p>
            <Link
              to="/catalogo"
              className="inline-flex items-center gap-1 font-label-md text-label-md font-semibold text-ocean-blue no-underline hover:text-deep-navy"
            >
              <Icon nome="arrow_back" className="text-[18px]" />
              <span>Ir para o catálogo da loja</span>
            </Link>
          </div>
        </div>
      </div>
    );
  }

  const dados = produtos.data;
  const itens = dados?.itens ?? [];
  const totalPaginas = Math.max(1, Math.ceil((dados?.total ?? 0) / filtros.tamanho));
  const ind = indicadores.data;

  return (
    <div className="mx-auto max-w-7xl space-y-space-lg px-margin py-space-lg md:px-margin-lg">
      <div className="flex flex-col justify-between gap-space-md sm:flex-row sm:items-end">
        <div className="space-y-1">
          <nav aria-label="Breadcrumb" className="flex items-center gap-1.5 font-label-sm text-label-sm text-secondary">
            <Icon nome="home" className="text-[15px] text-ocean-blue" />
            <span>Início &gt; Loja &gt; Catálogo de produtos</span>
          </nav>
          <h1 className="font-headline-xl text-headline-xl text-deep-navy">Gestão do Catálogo One Piece TCG</h1>
          <p className="font-body-sm text-body-sm text-text-muted">
            Cartas avulsas, booster boxes e decks: preço, estoque e visibilidade na vitrine da loja
          </p>
        </div>
        <button
          type="button"
          onClick={abrirCadastro}
          className="inline-flex items-center gap-1.5 self-start rounded-xl bg-ocean-blue px-4 py-2.5 font-label-md text-label-md font-semibold text-pure-white shadow-sm transition-colors hover:bg-deep-navy sm:self-auto"
        >
          <Icon nome="add" className="text-[18px]" />
          <span>Cadastrar Novo Produto</span>
        </button>
      </div>

      <section aria-label="Indicadores do catálogo" className="grid gap-space-md sm:grid-cols-3">
        <CartaoIndicador
          icone="inventory_2"
          rotulo="Total cadastrado"
          valor={ind ? String(ind.totalCadastrado) : '—'}
          detalhe={ind ? `${ind.esgotados} esgotado(s) · ${ind.ocultos} oculto(s)` : 'Carregando...'}
        />
        <CartaoIndicador
          icone="payments"
          rotulo="Valor em estoque"
          valor={ind ? formatarReal(ind.valorEmEstoque) : '—'}
          detalhe="Soma de preço × estoque dos produtos"
        />
        <CartaoIndicador
          icone="warning"
          rotulo="Alerta de estoque baixo"
          valor={ind ? String(ind.estoqueBaixo) : '—'}
          detalhe={`Produtos visíveis com 1 a ${LIMITE_ESTOQUE_BAIXO} unidades`}
          destaque={Boolean(ind && ind.estoqueBaixo > 0)}
        />
      </section>

      <CatalogResultBanner />
      <CatalogFilterBar />

      <section className="overflow-hidden rounded-2xl border border-ice-border/60 bg-pure-white shadow-sm">
        {produtos.isLoading ? (
          <div className="space-y-2 p-6" role="status" aria-label="Carregando catálogo">
            {[0, 1, 2, 3].map((i) => (
              <div key={i} className="h-14 animate-pulse rounded-lg bg-surface-container-low" />
            ))}
          </div>
        ) : itens.length === 0 ? (
          <div className="p-space-xl text-center font-body-md text-body-md text-text-muted">
            Nenhum produto encontrado para os filtros selecionados.
          </div>
        ) : (
          <CatalogProductTable itens={itens} />
        )}
        <div className="flex items-center justify-between border-t border-ice-border px-4 py-3 font-body-sm text-body-sm text-secondary">
          <span>
            {dados?.total ?? 0} produto(s) · página {filtros.pagina + 1} de {totalPaginas}
          </span>
          <div className="flex gap-2">
            <button
              type="button"
              disabled={filtros.pagina === 0}
              onClick={() => irParaPagina(filtros.pagina - 1)}
              className="rounded-lg border border-steel-border px-3 py-1 font-label-sm text-label-sm disabled:opacity-40"
            >
              Anterior
            </button>
            <button
              type="button"
              disabled={filtros.pagina + 1 >= totalPaginas}
              onClick={() => irParaPagina(filtros.pagina + 1)}
              className="rounded-lg border border-steel-border px-3 py-1 font-label-sm text-label-sm disabled:opacity-40"
            >
              Próxima
            </button>
          </div>
        </div>
      </section>

      <EditProductDrawer />
      <SoldOutProductModal />
      <StockAuditLogModal />
      <NewProductDrawer />
      <ConfirmNewProductModal />
    </div>
  );
}
