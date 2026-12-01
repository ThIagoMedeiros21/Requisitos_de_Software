import { QueryClientProvider } from '@tanstack/react-query';
import { render, screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { createMemoryRouter } from 'react-router';
import { RouterProvider } from 'react-router/dom';
import { clienteConsultas } from '../../../../lib/queryClient';
import { rotas } from '../../../../routes';
import { useStoreUiStore } from '../../../../stores/storeUiStore';
import { useToastStore } from '../../../../stores/useToastStore';
import type { CarrinhoDto, CatalogoLojaDto } from '../types/store.types';

function renderizar(caminho: string) {
  const roteador = createMemoryRouter(rotas, { initialEntries: [caminho] });
  render(
    <QueryClientProvider client={clienteConsultas}>
      <RouterProvider router={roteador} />
    </QueryClientProvider>,
  );
  return roteador;
}

const catalogoBase: CatalogoLojaDto = {
  produtos: [
    {
      produtoId: 'PRD-OP01-003-NM',
      cartaId: 'OP01-003',
      colecaoId: 'OP-01',
      nome: 'Monkey.D.Luffy (Near Mint)',
      tipoProduto: 'CARTA_AVULSA',
      condicao: 'Near Mint',
      cor: 'Vermelho',
      raridade: 'SR',
      tipoCarta: 'Character',
      precoAtual: 45.0,
      pesoGramas: 10,
      ativo: true,
      quantidadeTotal: 5,
      quantidadeReservada: 0,
      quantidadeDisponivel: 5,
      card_set_id: 'OP01-003',
      card_name: 'Monkey.D.Luffy',
      set_id: 'OP-01',
      set_name: 'Romance Dawn',
      rarity: 'SR',
      card_color: 'Red',
      card_type: 'Character',
      card_cost: '5',
      card_power: '6000',
      sub_types: 'Straw Hat Crew',
      counter_amount: 0,
      attribute: 'Strike',
      market_price: 45.0,
      inventory_price: 40.0,
      card_image_id: 'OP01-003',
      card_image: null,
    },
    {
      produtoId: 'PRD-OP05-119-NM',
      cartaId: 'OP05-119',
      colecaoId: 'OP-05',
      nome: 'Monkey.D.Luffy Gear 5 (Near Mint)',
      tipoProduto: 'CARTA_AVULSA',
      condicao: 'Near Mint',
      cor: 'Roxo',
      raridade: 'SEC',
      tipoCarta: 'Character',
      precoAtual: 180.0,
      pesoGramas: 10,
      ativo: true,
      quantidadeTotal: 2,
      quantidadeReservada: 2,
      quantidadeDisponivel: 0,
      card_set_id: 'OP05-119',
      card_name: 'Monkey.D.Luffy',
      set_id: 'OP-05',
      set_name: 'Awakening of the New Era',
      rarity: 'SEC',
      card_color: 'Purple',
      card_type: 'Character',
      card_cost: '10',
      card_power: '12000',
      sub_types: 'Straw Hat Crew',
      counter_amount: 0,
      attribute: 'Strike',
      market_price: 180.0,
      inventory_price: 170.0,
      card_image_id: 'OP05-119',
      card_image: null,
    },
  ],
  filtrosDisponiveis: {
    colecoes: ['OP-01', 'OP-05'],
    cores: ['Vermelho', 'Roxo'],
    raridades: ['SR', 'SEC'],
    tipos: ['Character'],
  },
};

describe('StoreCatalogPage (R-P01)', () => {
  beforeEach(() => {
    clienteConsultas.clear();
    useToastStore.getState().limpar();
    useStoreUiStore.getState().resetarEstadoUi();
  });

  afterEach(() => {
    clienteConsultas.clear();
    vi.unstubAllGlobals();
  });

  it('filtra catálogo, desabilita produto esgotado e adiciona item ao carrinho sem reservar estoque', async () => {
    const urlsCatalogo: string[] = [];
    let carrinhoEstado: CarrinhoDto = {
      carrinhoId: 'CAR-1',
      usuario: 'ricardo',
      quantidadeTotalItens: 0,
      pesoTotalGramas: 0,
      subtotalProdutos: 0,
      itens: [],
    };

    vi.stubGlobal(
      'fetch',
      vi.fn(async (input: RequestInfo | URL, init?: RequestInit) => {
        const url = String(input);
        if (url === '/backend/autenticacao') {
          return Response.json({
            usuario: 'ricardo',
            produtoLoja: { incluir: false, buscar: true, alterar: false, excluir: false },
            carrinho: { incluir: true, buscar: true, alterar: true, excluir: true },
          });
        }
        if (url.startsWith('/backend/loja/catalogo/produtos')) {
          urlsCatalogo.push(url);
          const parsed = new URL(url, 'http://localhost');
          const colecao = parsed.searchParams.get('colecao');
          const cor = parsed.searchParams.get('cor');
          const raridade = parsed.searchParams.get('raridade');
          const precoMin = Number(parsed.searchParams.get('precoMin') ?? '0');
          const filtrados = catalogoBase.produtos.filter((p) => {
            if (colecao && p.colecaoId !== colecao) return false;
            if (cor && p.cor !== cor) return false;
            if (raridade && p.raridade !== raridade) return false;
            if (precoMin > 0 && p.precoAtual < precoMin) return false;
            return true;
          });
          return Response.json({
            produtos: filtrados,
            filtrosDisponiveis: catalogoBase.filtrosDisponiveis,
          });
        }
        if (url === '/backend/loja/carrinho') {
          return Response.json(carrinhoEstado);
        }
        if (url === '/backend/loja/carrinho/itens/incluir' && init?.method === 'POST') {
          const corpo = JSON.parse(String(init.body)) as { produtoId: string; quantidade: number };
          carrinhoEstado = {
            carrinhoId: 'CAR-1',
            usuario: 'ricardo',
            quantidadeTotalItens: corpo.quantidade,
            pesoTotalGramas: 10 * corpo.quantidade,
            subtotalProdutos: 45 * corpo.quantidade,
            itens: [
              {
                produtoId: corpo.produtoId,
                cartaId: 'OP01-003',
                nome: 'Monkey.D.Luffy (Near Mint)',
                tipoProduto: 'CARTA_AVULSA',
                condicao: 'Near Mint',
                precoUnitario: 45,
                quantidade: corpo.quantidade,
                subtotalItem: 45 * corpo.quantidade,
                pesoGramas: 10,
                quantidadeDisponivel: 5,
                card_image: null,
              },
            ],
          };
          return Response.json(carrinhoEstado);
        }
        return new Response(null, { status: 404 });
      }),
    );

    const user = userEvent.setup();
    renderizar('/loja/catalogo');

    expect(await screen.findByRole('heading', { name: 'Catálogo de Cartas' })).toBeInTheDocument();
    expect(screen.getByRole('link', { name: 'Monkey.D.Luffy (Near Mint)' })).toBeInTheDocument();
    expect(
      screen.getByRole('link', { name: 'Monkey.D.Luffy Gear 5 (Near Mint)' }),
    ).toBeInTheDocument();

    // Produto esgotado deve estar desabilitado
    const botoesEsgotado = screen.getAllByRole('button', { name: 'Esgotado' });
    expect(botoesEsgotado[0]).toBeDisabled();

    // Aplica filtros e ordenação
    await user.selectOptions(screen.getByLabelText('Filtrar por coleção'), 'OP-01');
    await user.click(screen.getByRole('button', { name: 'Vermelho' }));
    await user.click(screen.getByRole('button', { name: 'SR' }));
    await user.selectOptions(screen.getByLabelText(/Ordenar por:/i), 'MENOR_PRECO');

    await waitFor(() => {
      expect(
        urlsCatalogo.some(
          (u) =>
            u.includes('colecao=OP-01') &&
            u.includes('cor=Vermelho') &&
            u.includes('raridade=SR') &&
            u.includes('ordenacao=MENOR_PRECO'),
        ),
      ).toBe(true);
    });

    // Adiciona ao carrinho sem reservar estoque
    await user.click(screen.getByRole('button', { name: /\+ Adicionar/i }));
    expect(await screen.findByText(/Ver Carrinho \(1\)/i)).toBeInTheDocument();
    expect(screen.getByText('5')).toBeInTheDocument();

    // Filtro sem resultado exibe estado vazio e Limpar Filtros restaura
    await user.type(screen.getByLabelText('Preço mínimo'), '9999');
    expect(
      await screen.findByText('Nenhum produto encontrado para os filtros aplicados.'),
    ).toBeInTheDocument();
    await user.click(screen.getAllByRole('button', { name: 'Limpar Filtros' })[0]!);
    expect(
      await screen.findByRole('link', { name: 'Monkey.D.Luffy Gear 5 (Near Mint)' }),
    ).toBeInTheDocument();
  });
});
