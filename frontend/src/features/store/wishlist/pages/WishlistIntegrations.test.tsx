import { QueryClientProvider } from '@tanstack/react-query';
import { render, screen, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { createMemoryRouter } from 'react-router';
import { RouterProvider } from 'react-router/dom';
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';
import { clienteConsultas } from '../../../../lib/queryClient';
import { rotas } from '../../../../routes';
import { useGuestCartStore } from '../../../../stores/guestCartStore';
import { useStoreUiStore } from '../../../../stores/storeUiStore';
import { useToastStore } from '../../../../stores/useToastStore';
import { useWishlistUiStore } from '../../../../stores/wishlistUiStore';
import type { PedidoDetalheDto } from '../../checkout/types/store.types';
import type { WishlistPublicaDto, WishlistVisaoDto } from '../types/wishlist.types';

function renderizar(caminho: string) {
  const roteador = createMemoryRouter(rotas, { initialEntries: [caminho] });
  render(
    <QueryClientProvider client={clienteConsultas}>
      <RouterProvider router={roteador} />
    </QueryClientProvider>,
  );
  return roteador;
}

const wishlistRicardoPublica: WishlistVisaoDto = {
  wishlistId: 'WIS-1',
  usuario: 'ricardo',
  publica: true,
  tokenPublico: 'tok-ricardo-wishlist',
  possuiEnderecoEntrega: true,
  totalItens: 1,
  totalAlertasAtivos: 1,
  totalNotificacoesNaoLidas: 0,
  itens: [],
};

const wishlistPublicaAnonima: WishlistPublicaDto = {
  proprietarioUsuario: 'ricardo',
  proprietarioApelido: 'ZoroTC',
  tokenPublico: 'tok-ricardo-wishlist',
  destinatarioPossuiEnderecoValido: true,
  totalDesejos: 1,
  prontosParaPresente: 1,
  aguardandoReposicao: 0,
  itens: [
    {
      itemWishlistId: 'IWL-1',
      cartaId: 'OP01-016',
      condicaoDesejada: 'Near Mint',
      quantidadeDesejada: 2,
      quantidadeReservada: 0,
      quantidadeAdquirida: 0,
      quantidadeRestante: 2,
      disponivel: true,
      podePresentear: true,
      menorPrecoCompativel: 18.5,
      variantesCompativeis: [
        {
          produtoId: 'PRD-OP01-016-NM',
          nome: 'Nami (Near Mint)',
          condicao: 'Near Mint',
          precoAtual: 18.5,
          quantidadeDisponivel: 8,
        },
      ],
      card_set_id: 'OP01-016',
      card_name: 'Nami',
      set_id: 'OP-01',
      set_name: 'Romance Dawn',
      rarity: 'R',
      card_color: 'Red',
      card_type: 'Character',
      card_cost: '1',
      card_power: '2000',
      sub_types: 'Straw Hat Crew',
      counter_amount: 1000,
      attribute: 'Special',
      market_price: 18.5,
      inventory_price: 16.0,
      card_image_id: 'OP01-016',
      card_image: '',
    },
  ],
};

const pedidoPresenteMascarado: PedidoDetalheDto = {
  pedidoId: 'PED-GIFT-77',
  comprador: 'lucas',
  destinatario: 'ricardo',
  tipo: 'PRESENTE',
  status: 'PENDENTE',
  metodoPagamentoAtual: 'PIX',
  tentativaVigenteId: 'TEN-1',
  subtotalProdutos: 18.5,
  valorFrete: 18.0,
  valorDesconto: 0.93,
  valorTotal: 35.57,
  criadoEm: '2026-12-05T12:00:00Z',
  expiraEm: new Date(Date.now() + 25 * 60 * 1000).toISOString(),
  pagoEm: null,
  enderecoEntrega: {
    cep: '*****-***',
    logradouro: 'Endereço protegido do destinatário',
    numero: '***',
    complemento: null,
    bairro: 'Protegido',
    cidade: 'Protegida',
    uf: '**',
  },
  frete: { modalidade: 'PAC', valor: 18.0, prazoDias: 5 },
  envio: {
    status: 'AGUARDANDO_PAGAMENTO',
    codigoRastreio: null,
    postadoEm: null,
    entregueEm: null,
  },
  itens: [
    {
      produtoId: 'PRD-OP01-016-NM',
      cartaId: 'OP01-016',
      nomeProduto: 'Nami (Near Mint)',
      quantidade: 1,
      precoUnitario: 18.5,
      subtotalItem: 18.5,
      card_image: null,
    },
  ],
  tentativas: [],
  eventos: [],
  conciliacoes: [],
};

describe('Integrações R4 — Rotas, Navbar, Perfil RN003 e Mascaramento de Presente RN007', () => {
  beforeEach(() => {
    clienteConsultas.clear();
    useToastStore.getState().limpar();
    useStoreUiStore.getState().resetarEstadoUi();
    useGuestCartStore.getState().limpar();
    useWishlistUiStore.getState().resetarEstadoUi();
  });

  afterEach(() => {
    clienteConsultas.clear();
    vi.unstubAllGlobals();
  });

  it('oculta Wishlist na navbar para visitante anônimo e carrega rota pública /loja/wishlist/publica/:token sem exigir login', async () => {
    vi.stubGlobal(
      'fetch',
      vi.fn(async (input: RequestInfo | URL) => {
        const url = String(input);
        if (url === '/backend/autenticacao') {
          return new Response(null, { status: 401 });
        }
        if (url === '/backend/loja/wishlist/publica/tok-ricardo-wishlist') {
          return Response.json(wishlistPublicaAnonima);
        }
        return new Response(null, { status: 404 });
      }),
    );

    renderizar('/loja/wishlist/publica/tok-ricardo-wishlist');

    expect(await screen.findByRole('heading', { name: /@ZoroTC/i })).toBeInTheDocument();
    expect(screen.getAllByText('Nami').length).toBeGreaterThanOrEqual(1);

    const navPrincipal = screen.getByRole('navigation', { name: 'Navegação principal' });
    expect(within(navPrincipal).queryByRole('link', { name: 'Wishlist' })).not.toBeInTheDocument();
  });

  it('exibe link Wishlist autenticado na navbar (desktop + mobile) e destaca rota ativa em /loja/wishlist', async () => {
    vi.stubGlobal(
      'fetch',
      vi.fn(async (input: RequestInfo | URL) => {
        const url = String(input);
        if (url === '/backend/autenticacao') {
          return Response.json({
            usuario: 'ricardo',
            wishlist: { incluir: true, buscar: true, alterar: true, excluir: true },
            carrinho: { incluir: true, buscar: true, alterar: true, excluir: true },
            recomendacao: { incluir: false, buscar: true, alterar: true, excluir: false },
          });
        }
        if (url === '/backend/loja/wishlist') {
          return Response.json(wishlistRicardoPublica);
        }
        if (url === '/backend/loja/wishlist/alertas') {
          return Response.json([]);
        }
        if (url === '/backend/loja/carrinho') {
          return Response.json({
            carrinhoId: 'CAR-1',
            usuario: 'ricardo',
            quantidadeTotalItens: 0,
            pesoTotalGramas: 0,
            subtotalProdutos: 0,
            itens: [],
          });
        }
        return new Response(null, { status: 404 });
      }),
    );

    const user = userEvent.setup();
    renderizar('/loja/wishlist');

    const navPrincipal = await screen.findByRole('navigation', { name: 'Navegação principal' });
    const linkWishlistDesktop = within(navPrincipal).getByRole('link', { name: 'Wishlist' });
    expect(linkWishlistDesktop).toHaveAttribute('href', '/loja/wishlist');
    expect(linkWishlistDesktop).toHaveAttribute('aria-current', 'page');

    // Abre gaveta mobile e verifica entrada Wishlist
    await user.click(screen.getByRole('button', { name: 'Abrir Menu de Navegação' }));
    const linksWishlist = screen.getAllByRole('link', { name: 'Wishlist' });
    expect(linksWishlist.length).toBeGreaterThanOrEqual(2);
  });

  it('ProfileWishlistPreview respeita RN003: exibe link real ao proprietário e bloqueia exposição de token para visitante', async () => {
    const fetchMock = vi.fn(async (input: RequestInfo | URL) => {
      const url = String(input);
      if (url === '/backend/autenticacao') {
        return Response.json({
          usuario: 'lucas',
          perfilComunitario: { incluir: true, buscar: true, alterar: true, excluir: false },
          wishlist: { incluir: true, buscar: true, alterar: true, excluir: true },
        });
      }
      if (url === '/backend/comunidade/perfil-comunitario/ricardo/visualizacao') {
        return Response.json({
          id: 'ricardo',
          usuario: 'ricardo',
          apelido: 'ZoroTC',
          bio: 'Colecionador',
          avatarUrl: null,
          bannerUrl: null,
          preferenciasPublicas: 'Cartas OP-01',
          visibilidadeDecks: 'PUBLICO',
          ehProprietario: false,
          statusAmizade: 'AMIGOS',
          solicitacaoPendenteId: null,
          cartasFavoritas: [],
          decksFavoritos: [],
          aberturaPreferida: null,
          resumoColecao: null,
        });
      }
      if (url === '/backend/comunidade/colecao-pessoal/resumo/ricardo') {
        return Response.json({
          usuario: 'ricardo',
          totalExemplares: 0,
          cartasUnicas: 0,
          valorEstimado: 0,
          colecoesDistintas: 0,
        });
      }
      return new Response(null, { status: 404 });
    });
    vi.stubGlobal('fetch', fetchMock);

    renderizar('/comunidade/perfil/ricardo');

    expect(await screen.findByText('Acesso por Link Privado')).toBeInTheDocument();
    expect(screen.queryByText(/tok-ricardo-wishlist/)).not.toBeInTheDocument();
    expect(screen.queryByText(/tcghub\.com\/w\/ricardo/)).not.toBeInTheDocument();
    expect(fetchMock).not.toHaveBeenCalledWith('/backend/loja/wishlist', expect.anything());
  });

  it('mascara integralmente o endereço de entrega do presente (RN007) em OrderTrackingPage e na retomada de pagamento em CheckoutPage', async () => {
    vi.stubGlobal(
      'fetch',
      vi.fn(async (input: RequestInfo | URL) => {
        const url = String(input);
        if (url === '/backend/autenticacao') {
          return Response.json({
            usuario: 'lucas',
            carrinho: { incluir: true, buscar: true, alterar: true, excluir: true },
            pedido: { incluir: true, buscar: true, alterar: true, excluir: false, reembolsar: true },
            wishlist: { incluir: true, buscar: true, alterar: true, excluir: true },
          });
        }
        if (url === '/backend/loja/pedidos/PED-GIFT-77') {
          return Response.json(pedidoPresenteMascarado);
        }
        if (url === '/backend/loja/carrinho') {
          return Response.json({
            carrinhoId: 'CAR-2',
            usuario: 'lucas',
            quantidadeTotalItens: 0,
            pesoTotalGramas: 0,
            subtotalProdutos: 0,
            itens: [],
          });
        }
        if (url === '/backend/loja/enderecos') {
          return Response.json([]);
        }
        return new Response(null, { status: 404 });
      }),
    );

    const user = userEvent.setup();
    renderizar('/pedidos/PED-GIFT-77');

    expect(await screen.findByText('Presente para @ricardo')).toBeInTheDocument();
    const cardProtegido = screen.getByTestId('endereco-presente-protegido');
    expect(within(cardProtegido).getByText('Endereço protegido do destinatário')).toBeInTheDocument();
    expect(screen.queryByText(/\*\*\*\*\*-\*\*\*/)).not.toBeInTheDocument();

    // Retoma pagamento do pedido presente em /loja/checkout?pedidoId=PED-GIFT-77 (Cenário 11)
    await user.click(screen.getByRole('link', { name: 'Concluir Pagamento' }));

    const cardCheckoutProtegido = await screen.findByTestId('checkout-endereco-presente-protegido');
    expect(
      within(cardCheckoutProtegido).getByText('Endereço protegido do destinatário'),
    ).toBeInTheDocument();
    expect(screen.queryByText(/\*\*\*\*\*-\*\*\*/)).not.toBeInTheDocument();
  });

  it('ProfileWishlistPreview exibe token público real ao proprietário e FavoriteCardsSection abre AddWishlistCardModal', async () => {
    vi.stubGlobal(
      'fetch',
      vi.fn(async (input: RequestInfo | URL) => {
        const url = String(input);
        if (url === '/backend/autenticacao') {
          return Response.json({
            usuario: 'ricardo',
            perfilComunitario: { incluir: true, buscar: true, alterar: true, excluir: false },
            wishlist: { incluir: true, buscar: true, alterar: true, excluir: true },
          });
        }
        if (url === '/backend/comunidade/perfil-comunitario/visualizacao') {
          return Response.json({
            id: 'ricardo',
            usuario: 'ricardo',
            apelido: 'ZoroTC',
            bio: 'Colecionador',
            avatarUrl: null,
            bannerUrl: null,
            preferenciasPublicas: 'Cartas OP-01',
            visibilidadeDecks: 'PUBLICO',
            ehProprietario: true,
            statusAmizade: null,
            solicitacaoPendenteId: null,
            cartasFavoritas: [
              {
                cartaId: 'OP01-016',
                codigo: 'OP01-016',
                nome: 'Nami',
                raridade: 'R',
                cor: 'Red',
                edicaoCondicao: 'Near Mint',
                precoMercado: 18.5,
                imagem: null,
                card_set_id: 'OP01-016',
                card_name: 'Nami',
              },
            ],
            decksFavoritos: [],
            aberturaPreferida: null,
            resumoColecao: null,
          });
        }
        if (url === '/backend/comunidade/colecao-pessoal/resumo/ricardo') {
          return Response.json({
            usuario: 'ricardo',
            totalExemplares: 1,
            cartasUnicas: 1,
            valorEstimado: 18.5,
            colecoesDistintas: 1,
          });
        }
        if (url === '/backend/loja/wishlist') {
          return Response.json(wishlistRicardoPublica);
        }
        if (url.startsWith('/backend/comunidade/colecao-pessoal/catalogo')) {
          return Response.json({
            cartas: [],
            colecoes: [],
            condicoes: [{ valor: 'NEAR_MINT', rotulo: 'Near Mint' }],
            idiomas: [],
          });
        }
        if (url === '/backend/loja/wishlist/posse/OP01-016') {
          return Response.json({
            cartaId: 'OP01-016',
            totalExemplares: 1,
            possuiExemplares: true,
            mensagem: 'Você já possui 1 exemplar desta carta na sua coleção pessoal',
          });
        }
        return new Response(null, { status: 404 });
      }),
    );

    const user = userEvent.setup();
    renderizar('/comunidade/perfil');

    expect(await screen.findByText('Pública • Token Ativo')).toBeInTheDocument();
    expect(screen.getByText('/loja/wishlist/publica/tok-ricardo-wishlist')).toBeInTheDocument();
    expect(screen.getByRole('link', { name: /Gerenciar Wishlist/i })).toHaveAttribute(
      'href',
      '/loja/wishlist',
    );

    await user.click(screen.getByRole('button', { name: 'Salvar Nami na Wishlist' }));
    expect(await screen.findByRole('dialog')).toBeInTheDocument();
  });
});
