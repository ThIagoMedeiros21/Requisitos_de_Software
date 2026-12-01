import { QueryClientProvider } from '@tanstack/react-query';
import { render, screen } from '@testing-library/react';
import { createMemoryRouter } from 'react-router';
import { RouterProvider } from 'react-router/dom';
import { clienteConsultas } from '../../lib/queryClient';
import { rotas } from '../../routes';
import { useGuestCartStore } from '../../stores/guestCartStore';
import { useStoreUiStore } from '../../stores/storeUiStore';
import { useToastStore } from '../../stores/useToastStore';

function renderizar(caminho: string) {
  const roteador = createMemoryRouter(rotas, { initialEntries: [caminho] });
  render(
    <QueryClientProvider client={clienteConsultas}>
      <RouterProvider router={roteador} />
    </QueryClientProvider>,
  );
  return roteador;
}

describe('HeaderNavbar unificada e compatibilidade com F003 e R2 (Guardrail 1)', () => {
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

  it('não consulta /backend/loja/carrinho quando usuário logado não possui permissão de carrinho', async () => {
    const fetchMock = vi.fn(async (input: RequestInfo | URL) => {
      const url = String(input);
      if (url === '/backend/autenticacao') {
        return Response.json({
          usuario: 'lucas',
          avaliacaoProduto: { incluir: true, buscar: true, alterar: true, excluir: false },
        });
      }
      if (url.startsWith('/backend/loja/catalogo/produtos')) {
        return Response.json({
          produtos: [],
          filtrosDisponiveis: { colecoes: [], cores: [], raridades: [], tipos: [] },
        });
      }
      return new Response(null, { status: 404 });
    });
    vi.stubGlobal('fetch', fetchMock);

    renderizar('/comunidade/avaliacoes');

    expect(await screen.findByRole('link', { name: 'Catálogo' })).toHaveAttribute(
      'href',
      '/catalogo',
    );
    expect(screen.queryByTestId('badge-carrinho-itens')).not.toBeInTheDocument();
    expect(fetchMock).not.toHaveBeenCalledWith(
      '/backend/loja/carrinho',
      expect.anything(),
    );
  });

  it('exibe contador real do carrinho e destaca Catálogo sem destacar Comunidade no alias /loja/catalogo', async () => {
    vi.stubGlobal(
      'fetch',
      vi.fn(async (input: RequestInfo | URL) => {
        const url = String(input);
        if (url === '/backend/autenticacao') {
          return Response.json({
            usuario: 'ricardo',
            produtoLoja: { incluir: false, buscar: true, alterar: false, excluir: false },
            carrinho: { incluir: true, buscar: true, alterar: true, excluir: true },
            pedido: { incluir: true, buscar: true, alterar: true, excluir: false, reembolsar: true },
          });
        }
        if (url === '/backend/loja/carrinho') {
          return Response.json({
            carrinhoId: 'CAR-1',
            usuario: 'ricardo',
            quantidadeTotalItens: 4,
            pesoTotalGramas: 40,
            subtotalProdutos: 180,
            itens: [],
          });
        }
        if (url.startsWith('/backend/loja/catalogo/produtos')) {
          return Response.json({
            produtos: [],
            filtrosDisponiveis: { colecoes: [], cores: [], raridades: [], tipos: [] },
          });
        }
        if (url.startsWith('/backend/loja/pedidos')) {
          return Response.json([]);
        }
        return new Response(null, { status: 404 });
      }),
    );

    renderizar('/loja/catalogo');

    expect(await screen.findByTestId('badge-carrinho-itens')).toHaveTextContent('4');
    expect(screen.getByRole('link', { name: 'Carrinho de Compras' })).toHaveAttribute(
      'href',
      '/carrinho',
    );
    expect(screen.getByRole('link', { name: 'Catálogo' })).toHaveAttribute('aria-current', 'page');
    expect(screen.getByRole('link', { name: 'Comunidade' })).not.toHaveAttribute('aria-current');
  });
});
