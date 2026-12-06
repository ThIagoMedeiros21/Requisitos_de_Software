import { QueryClientProvider } from '@tanstack/react-query';
import { render, screen, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { createMemoryRouter } from 'react-router';
import { RouterProvider } from 'react-router/dom';
import { clienteConsultas } from '../../../../lib/queryClient';
import { rotas } from '../../../../routes';
import { useStoreUiStore } from '../../../../stores/storeUiStore';
import { useToastStore } from '../../../../stores/useToastStore';
import type { DetalheProdutoLojaDto } from '../types/store.types';

function renderizar(caminho: string) {
  const roteador = createMemoryRouter(rotas, { initialEntries: [caminho] });
  render(
    <QueryClientProvider client={clienteConsultas}>
      <RouterProvider router={roteador} />
    </QueryClientProvider>,
  );
  return roteador;
}

const variantesComuns = [
  { produtoId: 'PRD-OP01-003-NM', condicao: 'Near Mint', precoAtual: 45.0, quantidadeDisponivel: 3 },
  { produtoId: 'PRD-OP01-003-PL', condicao: 'Played', precoAtual: 30.0, quantidadeDisponivel: 2 },
];

const produtoNm: DetalheProdutoLojaDto = {
  produtoId: 'PRD-OP01-003-NM',
  cartaId: 'OP01-003',
  colecaoId: 'OP-01',
  nome: 'Monkey.D.Luffy (Near Mint)',
  tipoProduto: 'CARTA_AVULSA',
  condicao: 'Near Mint',
  cor: 'Vermelho',
  raridade: 'L',
  tipoCarta: 'Leader',
  precoAtual: 45.0,
  pesoGramas: 200,
  ativo: true,
  quantidadeTotal: 5,
  quantidadeReservada: 2,
  quantidadeDisponivel: 3,
  card_set_id: 'OP01-003',
  card_name: 'Monkey.D.Luffy',
  set_id: 'OP-01',
  set_name: 'Romance Dawn',
  rarity: 'L',
  card_color: 'Red',
  card_type: 'Leader',
  card_cost: '0',
  card_power: '5000',
  sub_types: 'Straw Hat Crew',
  counter_amount: 0,
  attribute: 'Strike',
  market_price: 45.0,
  inventory_price: 40.0,
  card_image_id: 'OP01-003',
  card_image: null,
  variantes: variantesComuns,
};

const produtoPl: DetalheProdutoLojaDto = {
  ...produtoNm,
  produtoId: 'PRD-OP01-003-PL',
  nome: 'Monkey.D.Luffy (Played)',
  condicao: 'Played',
  precoAtual: 30.0,
  quantidadeTotal: 2,
  quantidadeReservada: 0,
  quantidadeDisponivel: 2,
};

describe('ProductDetailPage (R-P02)', () => {
  beforeEach(() => {
    clienteConsultas.clear();
    useToastStore.getState().limpar();
    useStoreUiStore.getState().resetarEstadoUi();
  });

  afterEach(() => {
    clienteConsultas.clear();
    vi.unstubAllGlobals();
  });

  it('alterna variantes, valida quantidade contra estoque, simula frete, trata 422 e oferece atalho Adicionar à Wishlist (R4)', async () => {
    let chamadasIncluir = 0;

    vi.stubGlobal(
      'fetch',
      vi.fn(async (input: RequestInfo | URL, init?: RequestInit) => {
        const url = String(input);
        if (url === '/backend/autenticacao') {
          return Response.json({
            usuario: 'ricardo',
            produtoLoja: { incluir: false, buscar: true, alterar: false, excluir: false },
            carrinho: { incluir: true, buscar: true, alterar: true, excluir: true },
            wishlist: { incluir: true, buscar: true, alterar: true, excluir: true },
          });
        }
        if (url === '/backend/loja/catalogo/produtos/PRD-OP01-003-NM') {
          return Response.json(produtoNm);
        }
        if (url === '/backend/loja/catalogo/produtos/PRD-OP01-003-PL') {
          return Response.json(produtoPl);
        }
        if (url === '/backend/loja/carrinho') {
          return Response.json({
            carrinhoId: 'CAR-1',
            usuario: 'ricardo',
            quantidadeTotalItens: chamadasIncluir,
            pesoTotalGramas: 200 * chamadasIncluir,
            subtotalProdutos: 45 * chamadasIncluir,
            itens: [],
          });
        }
        if (url.startsWith('/backend/loja/frete/simular')) {
          const parsed = new URL(url, 'http://localhost');
          const cep = parsed.searchParams.get('cep');
          if (cep === '99999-999') {
            return Response.json(
              { mensagem: 'Não existe tarifa disponível para o CEP e peso informados' },
              { status: 422 },
            );
          }
          return Response.json({
            cep: '01310-100',
            pesoTotalGramas: 200,
            modalidade: 'PAC',
            valor: 18.0,
            prazoDias: 5,
            opcoes: [
              { modalidade: 'PAC', valor: 18.0, prazoDias: 5 },
              { modalidade: 'SEDEX', valor: 32.0, prazoDias: 2 },
            ],
          });
        }
        if (url === '/backend/loja/carrinho/itens/incluir' && init?.method === 'POST') {
          chamadasIncluir += 1;
          return Response.json({
            carrinhoId: 'CAR-1',
            usuario: 'ricardo',
            quantidadeTotalItens: 2,
            pesoTotalGramas: 400,
            subtotalProdutos: 90,
            itens: [],
          });
        }
        return new Response(null, { status: 404 });
      }),
    );

    const user = userEvent.setup();
    renderizar('/loja/produtos/PRD-OP01-003-NM');

    expect(
      await screen.findByRole('heading', { name: 'Monkey.D.Luffy (Near Mint)' }),
    ).toBeInTheDocument();
    expect(screen.getByText('3 unidades em estoque')).toBeInTheDocument();
    expect(
      within(screen.getByRole('main')).getByRole('button', { name: /Adicionar à Wishlist/i }),
    ).toBeInTheDocument();

    // Validação de quantidade acima do disponível (RN001)
    const campoQtd = screen.getByLabelText('Quantidade para compra');
    await user.clear(campoQtd);
    await user.type(campoQtd, '4');
    await user.click(screen.getByRole('button', { name: 'Adicionar ao Carrinho' }));
    expect(await screen.findByRole('alert')).toHaveTextContent(
      /excede o estoque disponível \(3\)/i,
    );
    expect(chamadasIncluir).toBe(0);

    // Adiciona 2 unidades válidas
    await user.clear(campoQtd);
    await user.type(campoQtd, '2');
    await user.click(screen.getByRole('button', { name: 'Adicionar ao Carrinho' }));
    expect(chamadasIncluir).toBe(1);

    // Simulação de frete válida e 422 (RN003)
    const inputCep = screen.getByLabelText('CEP para cálculo de frete');
    await user.type(inputCep, '01310100');
    await user.click(screen.getByRole('button', { name: 'Calcular' }));
    expect(await screen.findByText('Correios PAC')).toBeInTheDocument();
    expect(screen.getByText('Correios SEDEX')).toBeInTheDocument();

    await user.clear(inputCep);
    await user.type(inputCep, '99999999');
    await user.click(screen.getByRole('button', { name: 'Calcular' }));
    expect(await screen.findByRole('alert')).toHaveTextContent(
      'Não existe tarifa disponível para o CEP e peso informados',
    );

    // Alterna para variante Played
    await user.click(screen.getByRole('button', { name: /Played/i }));
    expect(
      await screen.findByRole('heading', { name: 'Monkey.D.Luffy (Played)' }),
    ).toBeInTheDocument();
    expect(screen.getByText('2 unidades em estoque')).toBeInTheDocument();
  });
});
