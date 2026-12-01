import { QueryClientProvider } from '@tanstack/react-query';
import { act, render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { createMemoryRouter } from 'react-router';
import { RouterProvider } from 'react-router/dom';
import { clienteConsultas } from '../../../../lib/queryClient';
import { rotas } from '../../../../routes';
import { useGuestCartStore } from '../../../../stores/guestCartStore';
import { useStoreUiStore } from '../../../../stores/storeUiStore';
import { useToastStore } from '../../../../stores/useToastStore';
import { entrar } from '../../../auth/api/authApi';
import type { ProdutoLojaDto } from '../types/store.types';

function renderizar(caminho: string) {
  const roteador = createMemoryRouter(rotas, { initialEntries: [caminho] });
  render(
    <QueryClientProvider client={clienteConsultas}>
      <RouterProvider router={roteador} />
    </QueryClientProvider>,
  );
  return roteador;
}

const PRODUTO_YAMATO: ProdutoLojaDto = {
  produtoId: 'PRD-OP01-121-NM',
  cartaId: 'OP01-121',
  colecaoId: 'OP-01',
  nome: 'Yamato (Near Mint)',
  tipoProduto: 'CARTA_AVULSA',
  condicao: 'Near Mint',
  cor: 'Verde',
  raridade: 'SEC',
  tipoCarta: 'Character',
  precoAtual: 165.0,
  pesoGramas: 15,
  ativo: true,
  quantidadeTotal: 4,
  quantidadeReservada: 0,
  quantidadeDisponivel: 4,
  card_set_id: 'OP01-121',
  card_name: 'Yamato',
  set_id: 'OP-01',
  set_name: 'Romance Dawn',
  rarity: 'SEC',
  card_color: 'Green',
  card_type: 'Character',
  card_cost: '5',
  card_power: '5000',
  sub_types: 'Land of Wano',
  counter_amount: 1000,
  attribute: 'Strike',
  market_price: 165.0,
  inventory_price: 150.0,
  card_image_id: 'OP01-121',
  card_image: null,
  mediaAvaliacao: 4.5,
  quantidadeAvaliacoes: 2,
};

describe('Carrinho de Visitante, Sincronização pós-Login, Busca Global e AdminShell isolado', () => {
  beforeEach(() => {
    clienteConsultas.clear();
    useToastStore.getState().limpar();
    useStoreUiStore.getState().resetarEstadoUi();
    useGuestCartStore.getState().limpar();
  });

  afterEach(() => {
    clienteConsultas.clear();
    vi.unstubAllGlobals();
  });

  it('permite visitante montar carrinho em /carrinho, direciona para /login?retorno=/checkout e sincroniza itens ao autenticar', async () => {
    const chamadasSync: { produtoId: string; quantidade: number }[] = [];

    vi.stubGlobal(
      'fetch',
      vi.fn(async (input: RequestInfo | URL, init?: RequestInit) => {
        const url = String(input);
        if (url === '/backend/autenticacao') {
          const headers = new Headers(init?.headers);
          if (headers.has('Authorization')) {
            return Response.json({
              usuario: 'lucas',
              carrinho: { incluir: true, buscar: true, alterar: true, excluir: true },
            });
          }
          return new Response(null, { status: 401 });
        }
        if (url === '/backend/loja/carrinho/itens/incluir' && init?.method === 'POST') {
          const corpo = JSON.parse(String(init.body)) as { produtoId: string; quantidade: number };
          chamadasSync.push(corpo);
          return Response.json({
            carrinhoId: 'CAR-1',
            usuario: 'lucas',
            quantidadeTotalItens: corpo.quantidade,
            pesoTotalGramas: 15 * corpo.quantidade,
            subtotalProdutos: 165 * corpo.quantidade,
            itens: [],
          });
        }
        return new Response(null, { status: 404 });
      }),
    );

    useGuestCartStore.getState().adicionarItem(PRODUTO_YAMATO, 2);

    const user = userEvent.setup();
    const roteador = renderizar('/carrinho');

    expect(await screen.findByRole('heading', { name: 'Meu Carrinho' })).toBeInTheDocument();
    expect(screen.getByRole('heading', { name: 'Yamato (Near Mint)' })).toBeInTheDocument();
    expect(screen.getByTestId('badge-carrinho-itens')).toHaveTextContent('2');

    await user.click(screen.getByRole('button', { name: 'Entrar para Finalizar Compra' }));
    expect(await screen.findByRole('heading', { name: 'Entrar' })).toBeInTheDocument();
    expect(roteador.state.location.pathname).toBe('/login');
    expect(roteador.state.location.search).toBe('?retorno=%2Fcheckout');

    // Simula login e verifica sincronização automática do carrinho de visitante via sessionStorage + renovação CSRF
    expect(window.sessionStorage.getItem('tcghub_guest_cart_v1')).toContain('PRD-OP01-121-NM');

    await act(async () => {
      await entrar('lucas', 'lucas');
    });
    expect(chamadasSync).toEqual([{ produtoId: 'PRD-OP01-121-NM', quantidade: 2 }]);
    expect(useGuestCartStore.getState().itens).toHaveLength(0);
    expect(window.sessionStorage.getItem('tcghub_guest_cart_v1')).toBeNull();
  });

  it('preserva itens no sessionStorage caso a sincronização falhe transitoriamente e retenta em 403 CSRF', async () => {
    let tentativasPost = 0;

    vi.stubGlobal(
      'fetch',
      vi.fn(async (input: RequestInfo | URL, init?: RequestInit) => {
        const url = String(input);
        if (url === '/backend/autenticacao') {
          return Response.json({
            usuario: 'lucas',
            carrinho: { incluir: true, buscar: true, alterar: true, excluir: true },
          });
        }
        if (url === '/backend/loja/carrinho/itens/incluir' && init?.method === 'POST') {
          tentativasPost += 1;
          if (tentativasPost === 1) {
            return new Response(null, { status: 403 });
          }
          return Response.json({
            carrinhoId: 'CAR-1',
            usuario: 'lucas',
            quantidadeTotalItens: 1,
            pesoTotalGramas: 15,
            subtotalProdutos: 165,
            itens: [],
          });
        }
        if (url === '/backend/loja/carrinho') {
          return Response.json({
            carrinhoId: 'CAR-1',
            usuario: 'lucas',
            quantidadeTotalItens: 1,
            pesoTotalGramas: 15,
            subtotalProdutos: 165,
            itens: [],
          });
        }
        return new Response(null, { status: 404 });
      }),
    );

    useGuestCartStore.getState().adicionarItem(PRODUTO_YAMATO, 1);
    expect(window.sessionStorage.getItem('tcghub_guest_cart_v1')).toContain('PRD-OP01-121-NM');

    await act(async () => {
      await entrar('lucas', 'lucas');
    });

    expect(tentativasPost).toBe(2);
    expect(useGuestCartStore.getState().itens).toHaveLength(0);
    expect(window.sessionStorage.getItem('tcghub_guest_cart_v1')).toBeNull();
  });

  it('executa busca global na HeaderNavbar redirecionando para /catalogo?termo=Yamato e isola AdminShell em /adm/aberturas', async () => {
    vi.stubGlobal(
      'fetch',
      vi.fn(async (input: RequestInfo | URL) => {
        const url = String(input);
        if (url === '/backend/autenticacao') {
          return Response.json({
            usuario: 'a',
            abertura: { incluir: true, buscar: true, alterar: true, excluir: true },
          });
        }
        if (url.startsWith('/backend/loja/catalogo/produtos')) {
          return Response.json({
            produtos: [PRODUTO_YAMATO],
            filtrosDisponiveis: {
              colecoes: ['OP-01'],
              cores: ['Verde'],
              raridades: ['SEC'],
              tipos: ['Character'],
            },
          });
        }
        if (url.startsWith('/backend/adm/abertura/pesquisa')) {
          return Response.json({ total: 0, ativas: 0, inativas: 0, itens: [] });
        }
        return new Response(null, { status: 404 });
      }),
    );

    const user = userEvent.setup();
    const roteador = renderizar('/catalogo');

    const campoBusca = await screen.findByLabelText('Buscar carta por nome ou código');
    await user.type(campoBusca, 'Yamato{Enter}');
    expect(roteador.state.location.pathname).toBe('/catalogo');
    expect(roteador.state.location.search).toBe('?termo=Yamato');

    // AdminShell isolado via botão Painel Admin
    await user.click(screen.getByRole('link', { name: /Painel Admin/i }));
    expect(await screen.findByText('Admin • Produção')).toBeInTheDocument();
    expect(screen.getByRole('link', { name: /Voltar à Loja/i })).toHaveAttribute('href', '/');
    expect(screen.queryByRole('link', { name: 'Carrinho de Compras' })).not.toBeInTheDocument();
    expect(
      screen.queryByRole('navigation', { name: 'Navegação da Comunidade' }),
    ).not.toBeInTheDocument();
  });
});
