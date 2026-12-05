import { QueryClientProvider } from '@tanstack/react-query';
import { render, screen, waitFor, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { createMemoryRouter, MemoryRouter } from 'react-router';
import { RouterProvider } from 'react-router/dom';
import { clienteConsultas } from '../../../../lib/queryClient';
import { rotas } from '../../../../routes';
import { useRecommendationsUiStore } from '../../../../stores/recommendationsUiStore';
import { useToastStore } from '../../../../stores/useToastStore';
import { PreferencesModal } from '../components/PreferencesModal';
import { RecommendationCard } from '../components/RecommendationCard';
import { filtrarEOrdenarPopulares } from '../components/RecommendationFilterBar';
import { RecommendationReasonPopover } from '../components/RecommendationReasonPopover';
import type {
  PreferenciasUsuarioRecurso,
  PreferenciasUsuarioRequisicao,
  RecomendacaoItemRecurso,
  RecomendacoesPaginaRecurso,
} from '../types/recommendations.types';

function renderizar(caminho: string) {
  const roteador = createMemoryRouter(rotas, { initialEntries: [caminho] });
  render(
    <QueryClientProvider client={clienteConsultas}>
      <RouterProvider router={roteador} />
    </QueryClientProvider>,
  );
  return roteador;
}

const itemZoro: RecomendacaoItemRecurso = {
  produtoId: 'PRD-OP01-025-NM',
  cartaId: 'OP01-025',
  colecaoId: 'OP-01',
  nome: 'Roronoa Zoro (Rush) (Near Mint)',
  condicao: 'Near Mint',
  cor: 'Vermelho',
  raridade: 'SR',
  tipoCarta: 'Character',
  precoAtual: 54.0,
  quantidadeDisponivel: 6,
  pontuacao: 0.88,
  pontuacaoHistorico: 0.9,
  pontuacaoPreferencias: 0.87,
  jaComprada: false,
  fonte: 'COMBINADO',
  motivo: 'Combina com sua coleção OP-01 e cor Vermelho',
  criteriosAtendidos: ['Coleção OP-01', 'Cor Vermelho', 'Tipo Character'],
  posicaoPopular: null,
  card_set_id: 'OP01-025',
  card_name: 'Roronoa Zoro (Rush)',
  set_id: 'OP-01',
  set_name: 'Romance Dawn',
  rarity: 'SR',
  card_color: 'Red',
  card_type: 'Character',
  card_cost: '3',
  card_power: '5000',
  sub_types: 'Straw Hat Crew',
  counter_amount: 0,
  attribute: 'Slash',
  market_price: 54.0,
  inventory_price: 48.5,
  card_image_id: 'OP01-025',
  card_image: 'https://optcgapi.com/media/static/Card_Images/OP01-025.jpg',
};

const itemLuffyComprada: RecomendacaoItemRecurso = {
  produtoId: 'PRD-OP01-003-NM',
  cartaId: 'OP01-003',
  colecaoId: 'OP-01',
  nome: 'Monkey.D.Luffy (Near Mint)',
  condicao: 'Near Mint',
  cor: 'Vermelho',
  raridade: 'L',
  tipoCarta: 'Leader',
  precoAtual: 45.0,
  quantidadeDisponivel: 3,
  pontuacao: 0.7,
  pontuacaoHistorico: 0.85,
  pontuacaoPreferencias: 0.77,
  jaComprada: true,
  fonte: 'COMBINADO',
  motivo: 'Compatível com histórico pago',
  criteriosAtendidos: ['Coleção OP-01', 'Cor Vermelho'],
  posicaoPopular: null,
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
  card_image: 'https://optcgapi.com/media/static/Card_Images/OP01-003.jpg',
};

const itemLawPopular: RecomendacaoItemRecurso = {
  produtoId: 'PRD-OP01-047-NM',
  cartaId: 'OP01-047',
  colecaoId: 'OP-01',
  nome: 'Trafalgar Law (Near Mint)',
  condicao: 'Near Mint',
  cor: 'Verde',
  raridade: 'SR',
  tipoCarta: 'Character',
  precoAtual: 42.0,
  quantidadeDisponivel: 4,
  pontuacao: null,
  pontuacaoHistorico: null,
  pontuacaoPreferencias: null,
  jaComprada: false,
  fonte: 'POPULARES',
  motivo: 'Destaque manual da loja (#1)',
  criteriosAtendidos: [],
  posicaoPopular: 1,
  card_set_id: 'OP01-047',
  card_name: 'Trafalgar Law',
  set_id: 'OP-01',
  set_name: 'Romance Dawn',
  rarity: 'SR',
  card_color: 'Green',
  card_type: 'Character',
  card_cost: '5',
  card_power: '6000',
  sub_types: 'Heart Pirates',
  counter_amount: 1000,
  attribute: 'Slash',
  market_price: 42.0,
  inventory_price: 38.0,
  card_image_id: 'OP01-047',
  card_image: 'https://optcgapi.com/media/static/Card_Images/OP01-047.jpg',
};

const paginaBase: RecomendacoesPaginaRecurso = {
  fonte: 'COMBINADO',
  pesoHistorico: 0.4,
  pesoPreferencias: 0.6,
  insights: {
    colecaoFavorita: 'OP-01',
    categoriaMaisComprada: 'Leader',
    faixaPrecoPreferida: 'R$ 20,00 – R$ 60,00',
    precoMedioHistorico: 45.0,
  },
  preferencias: {
    cadastradas: true,
    colecoes: ['OP-01'],
    cores: ['Vermelho'],
    tipos: ['Character'],
    raridades: ['SR'],
    precoMinimo: 20,
    precoMaximo: 60,
  },
  recomendacoes: [itemZoro, itemLuffyComprada],
  opcoesFiltro: {
    colecoes: ['OP-01', 'OP-05'],
    cores: ['Vermelho', 'Verde'],
    raridades: ['L', 'SR'],
    tipos: ['Leader', 'Character'],
  },
};

function autenticadoRicardo() {
  return {
    usuario: 'ricardo',
    produtoLoja: { incluir: false, buscar: true, alterar: false, excluir: false },
    carrinho: { incluir: true, buscar: true, alterar: true, excluir: true },
    pedido: { incluir: true, buscar: true, alterar: true, excluir: false, reembolsar: true },
    preferenciasUsuario: { incluir: true, buscar: true, alterar: true, excluir: true },
    recomendacao: { incluir: false, buscar: true, alterar: false, excluir: false },
  };
}

describe('RecommendationsPage (R-P10 / R3)', () => {
  beforeEach(() => {
    clienteConsultas.clear();
    useToastStore.getState().limpar();
    useRecommendationsUiStore.getState().resetarEstadoUi();
  });

  afterEach(() => {
    clienteConsultas.clear();
    vi.unstubAllGlobals();
  });

  it('renderiza R-P10 com insights, badges de match/penalização, Por quê?, estado ativo na navbar e exclusões de escopo', async () => {
    vi.stubGlobal(
      'fetch',
      vi.fn(async (input: RequestInfo | URL) => {
        const url = String(input);
        if (url === '/backend/autenticacao') {
          return Response.json(autenticadoRicardo());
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
        if (url.startsWith('/backend/loja/recomendacoes')) {
          return Response.json(paginaBase);
        }
        return new Response(null, { status: 404 });
      }),
    );

    const user = userEvent.setup();
    renderizar('/loja/recomendacoes');

    expect(
      await screen.findByRole('heading', { name: 'Minhas Recomendações' }),
    ).toBeInTheDocument();
    expect(screen.getByText('ALGORITMO PREDITIVO • HUB COLLECTOR')).toBeInTheDocument();

    // Navbar destaca Recomendações independentemente de Catálogo e Comunidade
    const navPrincipal = screen.getByRole('navigation', { name: 'Navegação principal' });
    expect(within(navPrincipal).getByRole('link', { name: 'Recomendações' })).toHaveAttribute(
      'aria-current',
      'page',
    );
    expect(within(navPrincipal).getByRole('link', { name: 'Catálogo' })).not.toHaveAttribute(
      'aria-current',
    );
    expect(within(navPrincipal).getByRole('link', { name: 'Comunidade' })).not.toHaveAttribute(
      'aria-current',
    );
    // Link real da Wishlist R4 para usuário autenticado
    expect(within(navPrincipal).getByRole('link', { name: 'Wishlist' })).toHaveAttribute(
      'href',
      '/loja/wishlist',
    );

    // 3 cards de insight
    const secaoInsights = screen.getByRole('region', {
      name: 'Resumo do perfil de recomendações',
    });
    expect(within(secaoInsights).getByText('COLEÇÃO FAVORITA')).toBeInTheDocument();
    expect(within(secaoInsights).getByText('OP-01')).toBeInTheDocument();
    expect(within(secaoInsights).getByText('CATEGORIA MAIS COMPRADA')).toBeInTheDocument();
    expect(within(secaoInsights).getByText('Leader')).toBeInTheDocument();
    expect(within(secaoInsights).getByText('FAIXA DE PREÇO PREFERIDA')).toBeInTheDocument();
    expect(within(secaoInsights).getByText('R$ 20,00 – R$ 60,00')).toBeInTheDocument();
    expect(within(secaoInsights).getByText(/Ticket médio: R\$\s*45,00/)).toBeInTheDocument();

    // Badges e link de detalhe
    expect(screen.getByText('88% Match')).toBeInTheDocument();
    expect(screen.getByText('70% Match')).toBeInTheDocument();
    expect(screen.getByText('Já adquirida (-0,10)')).toBeInTheDocument();
    expect(screen.getByRole('link', { name: 'Roronoa Zoro (Rush)' })).toHaveAttribute(
      'href',
      '/loja/produtos/PRD-OP01-025-NM',
    );

    // Abre detalhamento Por quê? da carta já comprada
    const botoesPorque = screen.getAllByRole('button', { name: /Por quê\?/i });
    await user.click(botoesPorque[1]!);

    const regiaoDetalhe = screen.getByRole('region', {
      name: /Detalhamento da recomendação de Monkey\.D\.Luffy/i,
    });
    expect(within(regiaoDetalhe).getByText('40% Histórico + 60% Preferências')).toBeInTheDocument();
    expect(within(regiaoDetalhe).getByText('85%')).toBeInTheDocument();
    expect(within(regiaoDetalhe).getByText('77%')).toBeInTheDocument();
    expect(
      within(regiaoDetalhe).getByText(
        /Coleção 30% • Cor 25% • Tipo 15% • Raridade 15% • Preço 15%/,
      ),
    ).toBeInTheDocument();
    expect(
      within(regiaoDetalhe).getByText(/Dedução aplicada: -0,10 \(-10 p\.p\.\)/),
    ).toBeInTheDocument();

    // Exclusões explícitas de R3
    expect(screen.queryByText(/Compatíveis com seu Deck/i)).not.toBeInTheDocument();
    expect(screen.queryByText(/Tenho Interesse/i)).not.toBeInTheDocument();
    expect(screen.queryByText(/BOOSTER_BOX/i)).not.toBeInTheDocument();
  });

  it('exibe fallback RN006 com pontuações nulas e carrega aba Populares com filtro local', async () => {
    const urlsPopulares: string[] = [];
    const paginaFallback: RecomendacoesPaginaRecurso = {
      fonte: 'POPULARES',
      pesoHistorico: 0,
      pesoPreferencias: 0,
      insights: {
        colecaoFavorita: null,
        categoriaMaisComprada: null,
        faixaPrecoPreferida: null,
        precoMedioHistorico: null,
      },
      preferencias: {
        cadastradas: false,
        colecoes: [],
        cores: [],
        tipos: [],
        raridades: [],
        precoMinimo: null,
        precoMaximo: null,
      },
      recomendacoes: [itemLawPopular],
      opcoesFiltro: {
        colecoes: ['OP-01'],
        cores: ['Verde', 'Vermelho'],
        raridades: ['SR', 'L'],
        tipos: ['Character', 'Leader'],
      },
    };

    const itemZoroPopular: RecomendacaoItemRecurso = {
      ...itemZoro,
      pontuacao: null,
      pontuacaoHistorico: null,
      pontuacaoPreferencias: null,
      fonte: 'POPULARES',
      motivo: 'Destaque manual da loja (#2)',
      criteriosAtendidos: [],
      posicaoPopular: 2,
    };

    vi.stubGlobal(
      'fetch',
      vi.fn(async (input: RequestInfo | URL) => {
        const url = String(input);
        if (url === '/backend/autenticacao') {
          return Response.json(autenticadoRicardo());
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
        if (url === '/backend/loja/recomendacoes/populares') {
          urlsPopulares.push(url);
          return Response.json([itemLawPopular, itemZoroPopular]);
        }
        if (url.startsWith('/backend/loja/recomendacoes')) {
          return Response.json(paginaFallback);
        }
        return new Response(null, { status: 404 });
      }),
    );

    const user = userEvent.setup();
    renderizar('/loja/recomendacoes');

    expect(
      await screen.findByText(/Você ainda não possui histórico de compras pagas nem preferências/i),
    ).toBeInTheDocument();
    expect(screen.getByText('#1 Popular')).toBeInTheDocument();
    expect(screen.getByText('Sem histórico de pedidos pagos')).toBeInTheDocument();

    // Abre Por quê? com pontuacao null sem quebrar
    await user.click(screen.getByRole('button', { name: /Por quê\?/i }));
    expect(screen.getByText('Lista Manual de Populares')).toBeInTheDocument();
    expect(screen.getByText('Lista Popular')).toBeInTheDocument();

    // Muda para a aba Populares
    await user.click(screen.getByRole('tab', { name: /Populares/i }));
    expect(await screen.findByText('#2 Popular')).toBeInTheDocument();
    expect(urlsPopulares).toContain('/backend/loja/recomendacoes/populares');

    // Filtra por cor Vermelho localmente na aba Populares
    await user.selectOptions(screen.getByLabelText('Filtrar por cor'), 'Vermelho');
    await waitFor(() => {
      expect(screen.queryByRole('link', { name: 'Trafalgar Law' })).not.toBeInTheDocument();
    });
    expect(screen.getByRole('link', { name: 'Roronoa Zoro (Rush)' })).toBeInTheDocument();
  });

  it('aplica filtros/ordenação via query params e recupera estado vazio com Limpar filtros', async () => {
    const urlsConsultadas: string[] = [];

    vi.stubGlobal(
      'fetch',
      vi.fn(async (input: RequestInfo | URL) => {
        const url = String(input);
        if (url === '/backend/autenticacao') {
          return Response.json(autenticadoRicardo());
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
        if (url.startsWith('/backend/loja/recomendacoes')) {
          urlsConsultadas.push(url);
          const parsed = new URL(url, 'http://localhost');
          if (parsed.searchParams.get('colecao') === 'OP-05') {
            return Response.json({ ...paginaBase, recomendacoes: [] });
          }
          return Response.json(paginaBase);
        }
        return new Response(null, { status: 404 });
      }),
    );

    const user = userEvent.setup();
    renderizar('/loja/recomendacoes');

    expect(await screen.findByRole('link', { name: 'Roronoa Zoro (Rush)' })).toBeInTheDocument();

    await user.selectOptions(screen.getByLabelText('Ordenar recomendações por'), 'MENOR_PRECO');
    await user.selectOptions(screen.getByLabelText('Filtrar por coleção'), 'OP-05');

    expect(
      await screen.findByText('Nenhuma recomendação encontrada para os filtros selecionados.'),
    ).toBeInTheDocument();

    expect(
      urlsConsultadas.some(
        (u) => u.includes('colecao=OP-05') && u.includes('ordenacao=MENOR_PRECO'),
      ),
    ).toBe(true);

    await user.click(screen.getAllByRole('button', { name: 'Limpar filtros' })[1]!);
    expect(await screen.findByRole('link', { name: 'Roronoa Zoro (Rush)' })).toBeInTheDocument();
  });

  it('valida RN002 no modal de preferências, trata 422 do backend e permite salvar/remover tudo', async () => {
    let preferenciasAtuais: PreferenciasUsuarioRecurso = {
      cadastradas: false,
      colecoes: [],
      cores: [],
      tipos: [],
      raridades: [],
      precoMinimo: null,
      precoMaximo: null,
    };
    let chamadasPut = 0;
    let retornar422NoProximoPut = true;
    let chamadasExcluir = 0;

    vi.stubGlobal(
      'fetch',
      vi.fn(async (input: RequestInfo | URL, init?: RequestInit) => {
        const url = String(input);
        if (url === '/backend/autenticacao') {
          return Response.json(autenticadoRicardo());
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
        if (url === '/backend/loja/recomendacoes/preferencias' && init?.method === 'PUT') {
          chamadasPut += 1;
          if (retornar422NoProximoPut) {
            retornar422NoProximoPut = false;
            return Response.json(
              { mensagem: 'Faixa de preço rejeitada pelo servidor (422).' },
              { status: 422 },
            );
          }
          const corpo = JSON.parse(String(init.body)) as PreferenciasUsuarioRequisicao;
          preferenciasAtuais = {
            cadastradas: true,
            colecoes: corpo.colecoes ?? [],
            cores: corpo.cores ?? [],
            tipos: corpo.tipos ?? [],
            raridades: corpo.raridades ?? [],
            precoMinimo: corpo.precoMinimo,
            precoMaximo: corpo.precoMaximo,
          };
          return Response.json(preferenciasAtuais);
        }
        if (url === '/backend/loja/recomendacoes/preferencias/excluir' && init?.method === 'POST') {
          chamadasExcluir += 1;
          preferenciasAtuais = {
            cadastradas: false,
            colecoes: [],
            cores: [],
            tipos: [],
            raridades: [],
            precoMinimo: null,
            precoMaximo: null,
          };
          return Response.json(preferenciasAtuais);
        }
        if (url.startsWith('/backend/loja/recomendacoes')) {
          return Response.json({
            ...paginaBase,
            preferencias: preferenciasAtuais,
          });
        }
        return new Response(null, { status: 404 });
      }),
    );

    const user = userEvent.setup();
    renderizar('/loja/recomendacoes');

    await user.click(await screen.findByRole('button', { name: 'Personalizar Recomendações' }));
    const dialog = await screen.findByRole('dialog');

    // Seleciona chips multi-valor
    await user.click(within(dialog).getByRole('button', { name: 'OP-01' }));
    await user.click(within(dialog).getByRole('button', { name: 'Vermelho' }));
    await user.click(within(dialog).getByRole('button', { name: 'Character' }));
    await user.click(within(dialog).getByRole('button', { name: 'SR' }));

    const inputMin = within(dialog).getByLabelText('Preço Mínimo (R$)');
    const inputMax = within(dialog).getByLabelText('Preço Máximo (R$)');

    // Bloqueia negativo sem chamar backend
    await user.type(inputMin, '-5');
    await user.type(inputMax, '50');
    await user.click(within(dialog).getByRole('button', { name: 'Salvar Preferências' }));
    expect(within(dialog).getByRole('alert')).toHaveTextContent(
      'O preço mínimo não pode ser negativo.',
    );
    expect(chamadasPut).toBe(0);

    // Bloqueia faixa unilateral sem chamar backend
    await user.clear(inputMin);
    await user.clear(inputMax);
    await user.type(inputMin, '10');
    await user.click(within(dialog).getByRole('button', { name: 'Salvar Preferências' }));
    expect(within(dialog).getByRole('alert')).toHaveTextContent(
      'A faixa de preço exige mínimo e máximo informados em conjunto.',
    );
    expect(chamadasPut).toBe(0);

    // Bloqueia mínimo > máximo sem chamar backend
    await user.clear(inputMin);
    await user.type(inputMin, '100');
    await user.type(inputMax, '50');
    await user.click(within(dialog).getByRole('button', { name: 'Salvar Preferências' }));
    expect(within(dialog).getByRole('alert')).toHaveTextContent(
      'O preço mínimo não pode ser maior que o preço máximo.',
    );
    expect(chamadasPut).toBe(0);

    // Submete valores válidos -> recebe 422 simulado do backend
    await user.clear(inputMin);
    await user.clear(inputMax);
    await user.type(inputMin, '10');
    await user.type(inputMax, '80');
    await user.click(within(dialog).getByRole('button', { name: 'Salvar Preferências' }));

    const mensagens422 = await screen.findAllByText(
      'Faixa de preço rejeitada pelo servidor (422).',
    );
    expect(mensagens422.length).toBeGreaterThanOrEqual(1);
    expect(within(dialog).getByRole('alert')).toHaveTextContent(
      'Faixa de preço rejeitada pelo servidor (422).',
    );
    expect(chamadasPut).toBe(1);

    // Reenvia -> sucesso e fecha modal
    await user.click(within(dialog).getByRole('button', { name: 'Salvar Preferências' }));
    await waitFor(() => {
      expect(screen.queryByRole('dialog')).not.toBeInTheDocument();
    });
    expect(chamadasPut).toBe(2);
    expect(await screen.findByText('Preferências de recomendação salvas!')).toBeInTheDocument();

    // Reabre e clica Remover Tudo
    await user.click(screen.getByRole('button', { name: 'Personalizar Recomendações' }));
    const dialogReaberto = await screen.findByRole('dialog');
    await user.click(within(dialogReaberto).getByRole('button', { name: 'Remover Tudo' }));
    await waitFor(() => {
      expect(screen.queryByRole('dialog')).not.toBeInTheDocument();
    });
    expect(chamadasExcluir).toBe(1);
    expect(await screen.findByText('Preferências de recomendação removidas.')).toBeInTheDocument();
  });

  it('revalida estoque no + Adicionar (RN005): exibe toast 422 e remove carta esgotada ao refazer consulta', async () => {
    let estoqueEsgotado = false;

    vi.stubGlobal(
      'fetch',
      vi.fn(async (input: RequestInfo | URL, init?: RequestInit) => {
        const url = String(input);
        if (url === '/backend/autenticacao') {
          return Response.json(autenticadoRicardo());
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
        if (url === '/backend/loja/carrinho/itens/incluir' && init?.method === 'POST') {
          estoqueEsgotado = true;
          return Response.json(
            { mensagem: 'Estoque disponível insuficiente para o produto' },
            { status: 422 },
          );
        }
        if (url.startsWith('/backend/loja/recomendacoes')) {
          return Response.json({
            ...paginaBase,
            recomendacoes: estoqueEsgotado ? [itemLuffyComprada] : [itemZoro, itemLuffyComprada],
          });
        }
        return new Response(null, { status: 404 });
      }),
    );

    const user = userEvent.setup();
    renderizar('/loja/recomendacoes');

    expect(await screen.findByRole('link', { name: 'Roronoa Zoro (Rush)' })).toBeInTheDocument();

    const botoesAdicionar = screen.getAllByRole('button', { name: /\+ Adicionar/i });
    await user.click(botoesAdicionar[0]!);

    expect(
      await screen.findByText('Estoque disponível insuficiente para o produto'),
    ).toBeInTheDocument();

    await waitFor(() => {
      expect(screen.queryByRole('link', { name: 'Roronoa Zoro (Rush)' })).not.toBeInTheDocument();
    });
    expect(screen.getByRole('link', { name: 'Monkey.D.Luffy' })).toBeInTheDocument();
  });

  it('redireciona visitante não autenticado para /login ao tentar acessar /loja/recomendacoes', async () => {
    const fetchMock = vi.fn(async (input: RequestInfo | URL) => {
      const url = String(input);
      if (url === '/backend/autenticacao') {
        return new Response(null, { status: 401 });
      }
      return new Response(null, { status: 404 });
    });
    vi.stubGlobal('fetch', fetchMock);

    const roteador = renderizar('/loja/recomendacoes');

    await waitFor(() => {
      expect(roteador.state.location.pathname).toBe('/login');
      expect(roteador.state.location.search).toBe('?retorno=%2Floja%2Frecomendacoes');
    });

    expect(fetchMock).not.toHaveBeenCalledWith(
      expect.stringContaining('/backend/loja/recomendacoes'),
      expect.anything(),
    );
  });

  it('expõe atalho Ver Minhas Recomendações no StoreCatalogPage apontando para /loja/recomendacoes', async () => {
    vi.stubGlobal(
      'fetch',
      vi.fn(async (input: RequestInfo | URL) => {
        const url = String(input);
        if (url === '/backend/autenticacao') {
          return Response.json(autenticadoRicardo());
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
        if (url.startsWith('/backend/loja/catalogo/produtos')) {
          return Response.json({
            produtos: [],
            filtrosDisponiveis: { colecoes: [], cores: [], raridades: [], tipos: [] },
          });
        }
        return new Response(null, { status: 404 });
      }),
    );

    renderizar('/catalogo');

    const atalho = await screen.findByRole('link', { name: /Ver Minhas Recomendações/i });
    expect(atalho).toHaveAttribute('href', '/loja/recomendacoes');
  });

  it('impede soft-lock de preço invertido ou negativo: bloqueia consulta 422, mantém controles e recupera via Limpar filtros', async () => {
    const urlsConsultadas: string[] = [];

    vi.stubGlobal(
      'fetch',
      vi.fn(async (input: RequestInfo | URL) => {
        const url = String(input);
        if (url === '/backend/autenticacao') {
          return Response.json(autenticadoRicardo());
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
        if (url.startsWith('/backend/loja/recomendacoes')) {
          urlsConsultadas.push(url);
          return Response.json(paginaBase);
        }
        return new Response(null, { status: 404 });
      }),
    );

    const user = userEvent.setup();
    renderizar('/loja/recomendacoes');

    expect(await screen.findByRole('link', { name: 'Roronoa Zoro (Rush)' })).toBeInTheDocument();

    // Seleciona preset Até R$ 50,00 (consulta unilateral válida) e depois digita 100 em Mín (R$)
    await user.selectOptions(screen.getByLabelText('Faixa de preço'), 'ATE_50');
    const inputMin = screen.getByLabelText('Preço mínimo do filtro');
    await user.type(inputMin, '100');

    const alertaInvertido = await screen.findByRole('alert');
    expect(alertaInvertido).toHaveTextContent(
      'O preço mínimo não pode ser maior que o preço máximo.',
    );
    expect(alertaInvertido).toHaveClass('bg-error-container', 'text-on-error-container');

    // Controles de recuperação permanecem montados e nenhuma query 422 com precoMin=100&precoMax=50 foi disparada
    expect(screen.getByLabelText('Preço mínimo do filtro')).toBeInTheDocument();
    expect(screen.getByRole('tab', { name: /Para Você/i })).toBeInTheDocument();
    expect(screen.getByRole('tab', { name: /Populares/i })).toBeInTheDocument();
    expect(
      within(alertaInvertido).getByRole('button', { name: 'Limpar filtros' }),
    ).toBeInTheDocument();
    expect(
      urlsConsultadas.some((u) => u.includes('precoMin=100') && u.includes('precoMax=50')),
    ).toBe(false);

    // Recupera via Limpar filtros no alerta inline
    await user.click(within(alertaInvertido).getByRole('button', { name: 'Limpar filtros' }));
    expect(screen.queryByRole('alert')).not.toBeInTheDocument();
    expect(await screen.findByRole('link', { name: 'Roronoa Zoro (Rush)' })).toBeInTheDocument();

    // Preço negativo também exibe alerta inline sem disparar consulta inválida
    await user.type(screen.getByLabelText('Preço mínimo do filtro'), '-5');
    const alertaNegativo = await screen.findByRole('alert');
    expect(alertaNegativo).toHaveTextContent('O preço mínimo do filtro não pode ser negativo.');
    expect(urlsConsultadas.some((u) => u.includes('precoMin=-5'))).toBe(false);
    expect(screen.getByRole('tab', { name: /Populares/i })).toBeInTheDocument();
  });

  it('mantém barra de filtros, abas e Limpar filtros montados se o backend retornar 422 na consulta filtrada', async () => {
    vi.stubGlobal(
      'fetch',
      vi.fn(async (input: RequestInfo | URL) => {
        const url = String(input);
        if (url === '/backend/autenticacao') {
          return Response.json(autenticadoRicardo());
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
        if (url.startsWith('/backend/loja/recomendacoes')) {
          const parsed = new URL(url, 'http://localhost');
          if (parsed.searchParams.get('colecao') === 'OP-05') {
            return Response.json(
              { mensagem: 'Filtro inválido rejeitado pelo servidor (422).' },
              { status: 422 },
            );
          }
          return Response.json(paginaBase);
        }
        return new Response(null, { status: 404 });
      }),
    );

    const user = userEvent.setup();
    renderizar('/loja/recomendacoes');

    expect(await screen.findByRole('link', { name: 'Roronoa Zoro (Rush)' })).toBeInTheDocument();

    await user.selectOptions(screen.getByLabelText('Filtrar por coleção'), 'OP-05');

    const alertaErro = await screen.findByRole('alert');
    expect(alertaErro).toHaveTextContent('Não foi possível carregar suas recomendações.');
    expect(alertaErro).toHaveTextContent('Filtro inválido rejeitado pelo servidor (422).');
    expect(within(alertaErro).getByRole('button', { name: 'Limpar filtros' })).toBeInTheDocument();
    expect(
      within(alertaErro).getByRole('button', { name: 'Tentar novamente' }),
    ).toBeInTheDocument();

    // Barra de filtros e abas permanecem acessíveis
    expect(screen.getByLabelText('Filtrar por coleção')).toBeInTheDocument();
    expect(screen.getByRole('tab', { name: /Para Você/i })).toBeInTheDocument();
    expect(screen.getByRole('tab', { name: /Populares/i })).toBeInTheDocument();

    // Recupera ao clicar em Limpar filtros no banner de erro
    await user.click(within(alertaErro).getByRole('button', { name: 'Limpar filtros' }));
    expect(await screen.findByRole('link', { name: 'Roronoa Zoro (Rush)' })).toBeInTheDocument();
    expect(screen.queryByRole('alert')).not.toBeInTheDocument();
  });

  it('normaliza decimais com vírgula em filtrarEOrdenarPopulares', () => {
    const filtradosMin = filtrarEOrdenarPopulares([itemZoro, itemLuffyComprada], {
      colecaoFiltro: '',
      corFiltro: '',
      tipoFiltro: '',
      raridadeFiltro: '',
      precoMinFiltro: '45,50',
      precoMaxFiltro: '',
      ordenacao: 'RELEVANCIA',
    });
    expect(filtradosMin.map((item) => item.cartaId)).toEqual(['OP01-025']);

    const filtradosMax = filtrarEOrdenarPopulares([itemZoro, itemLuffyComprada], {
      colecaoFiltro: '',
      corFiltro: '',
      tipoFiltro: '',
      raridadeFiltro: '',
      precoMinFiltro: '',
      precoMaxFiltro: '45,50',
      ordenacao: 'RELEVANCIA',
    });
    expect(filtradosMax.map((item) => item.cartaId)).toEqual(['OP01-003']);
  });

  it('protege RecommendationCard e RecommendationReasonPopover contra pontuação undefined ou NaN', () => {
    const itemMalformadoUndefined: RecomendacaoItemRecurso = {
      ...itemZoro,
      pontuacao: undefined as unknown as number | null,
      pontuacaoHistorico: undefined as unknown as number | null,
      pontuacaoPreferencias: Number.NaN,
      posicaoPopular: undefined as unknown as number | null,
    };

    const { rerender } = render(
      <MemoryRouter>
        <RecommendationCard
          item={itemMalformadoUndefined}
          podeIncluirCarrinho={true}
          aoAdicionar={() => {}}
        />
        <RecommendationReasonPopover item={itemMalformadoUndefined} />
      </MemoryRouter>,
    );

    expect(screen.queryByText(/NaN/i)).not.toBeInTheDocument();
    expect(screen.getByText('Popular')).toBeInTheDocument();
    expect(screen.getByText('Lista Popular')).toBeInTheDocument();

    const itemMalformadoNaN: RecomendacaoItemRecurso = {
      ...itemZoro,
      pontuacao: Number.NaN,
      posicaoPopular: Number.NaN,
    };
    rerender(
      <MemoryRouter>
        <RecommendationCard
          item={itemMalformadoNaN}
          podeIncluirCarrinho={true}
          aoAdicionar={() => {}}
        />
        <RecommendationReasonPopover item={itemMalformadoNaN} />
      </MemoryRouter>,
    );

    expect(screen.queryByText(/NaN/i)).not.toBeInTheDocument();
    expect(screen.getByText('Popular')).toBeInTheDocument();
    expect(screen.getByText('Lista Popular')).toBeInTheDocument();
  });

  it('preserva edições de chips no PreferencesModal se preferencias atualizar em segundo plano com o modal aberto', async () => {
    vi.stubGlobal(
      'fetch',
      vi.fn(async () => Response.json(paginaBase.preferencias)),
    );

    useRecommendationsUiStore.getState().abrirModalPreferencias();
    const user = userEvent.setup();

    const { rerender } = render(
      <QueryClientProvider client={clienteConsultas}>
        <PreferencesModal
          preferencias={paginaBase.preferencias}
          opcoesFiltro={paginaBase.opcoesFiltro}
        />
      </QueryClientProvider>,
    );

    const chipOp05 = screen.getByRole('button', { name: 'OP-05' });
    expect(chipOp05).toHaveAttribute('aria-pressed', 'false');
    await user.click(chipOp05);
    expect(chipOp05).toHaveAttribute('aria-pressed', 'true');

    // Simula refetch em segundo plano retornando nova referência de objeto
    rerender(
      <QueryClientProvider client={clienteConsultas}>
        <PreferencesModal
          preferencias={{ ...paginaBase.preferencias, colecoes: ['OP-01'] }}
          opcoesFiltro={paginaBase.opcoesFiltro}
        />
      </QueryClientProvider>,
    );

    expect(screen.getByRole('button', { name: 'OP-05' })).toHaveAttribute('aria-pressed', 'true');
  });
});
