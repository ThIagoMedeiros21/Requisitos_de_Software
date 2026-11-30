import { QueryClientProvider } from '@tanstack/react-query';
import { cleanup, render, screen, waitFor, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { createMemoryRouter } from 'react-router';
import { RouterProvider } from 'react-router/dom';
import { clienteConsultas } from '../../../../lib/queryClient';
import { rotas } from '../../../../routes';
import { useCollectionUiStore } from '../../../../stores/collectionUiStore';
import { useToastStore } from '../../../../stores/useToastStore';
import { useProfileUiStore } from '../../profile/stores/useProfileUiStore';
import type { PerfilComunitarioVisaoDto } from '../../profile/types/profile.types';
import type {
  CatalogoColecaoDto,
  ColecaoPessoalVisaoDto,
  ResumoPublicoColecaoDto,
} from '../types/collection.types';
import { CollectionProgressCards } from '../components/CollectionProgressCards';

function renderizar(caminho: string) {
  const roteador = createMemoryRouter(rotas, { initialEntries: [caminho] });
  render(
    <QueryClientProvider client={clienteConsultas}>
      <RouterProvider router={roteador} />
    </QueryClientProvider>,
  );
  return roteador;
}

function catalogoBase(): CatalogoColecaoDto {
  return {
    cartas: [
      {
        cartaId: 'OP01-003',
        card_set_id: 'OP01-003',
        card_name: 'Monkey D. Luffy',
        set_id: 'OP-01',
        set_name: 'Romance Dawn',
        rarity: 'L',
        card_color: 'Vermelho',
        card_type: 'Leader',
        card_cost: null,
        card_power: '5000',
        sub_types: 'Straw Hat Crew',
        counter_amount: null,
        attribute: 'Strike',
        market_price: 480,
        inventory_price: 450,
        card_image_id: 'OP01-003',
        card_image: null,
      },
      {
        cartaId: 'OP01-015',
        card_set_id: 'OP01-015',
        card_name: 'Tony Tony.Chopper',
        set_id: 'OP-01',
        set_name: 'Romance Dawn',
        rarity: 'UC',
        card_color: 'Vermelho',
        card_type: 'Character',
        card_cost: '1',
        card_power: '1000',
        sub_types: 'Straw Hat Crew',
        counter_amount: 1000,
        attribute: 'Strike',
        market_price: 12,
        inventory_price: 10,
        card_image_id: 'OP01-015',
        card_image: null,
      },
    ],
    colecoes: [
      { colecao: 'OP-01', nomeColecao: 'Romance Dawn', totalCatalogado: 2 },
      { colecao: 'OP-05', nomeColecao: 'Awakening of the New Era', totalCatalogado: 3 },
    ],
    idiomas: [
      { codigo: 'PORTUGUES', rotulo: 'Português', sigla: 'PT-BR' },
      { codigo: 'INGLES', rotulo: 'Inglês', sigla: 'EN' },
      { codigo: 'JAPONES', rotulo: 'Japonês', sigla: 'JP' },
    ],
    condicoes: [
      { codigo: 'MINT', rotulo: 'Mint', sigla: 'MT' },
      { codigo: 'NEAR_MINT', rotulo: 'Near Mint', sigla: 'NM' },
      { codigo: 'SLIGHTLY_PLAYED', rotulo: 'Slightly Played', sigla: 'SP' },
    ],
    cotacoes: [
      {
        cartaId: 'OP01-003',
        idioma: 'Português',
        condicao: 'Near Mint',
        valorReferencia: 480,
        atualizadoEm: '2026-11-29T10:00:00Z',
      },
    ],
  };
}

function visaoBase(parcial: Partial<ColecaoPessoalVisaoDto> = {}): ColecaoPessoalVisaoDto {
  return {
    usuario: 'ricardo',
    resumoPublico: false,
    totalCartasDistintas: 2,
    totalExemplares: 3,
    progressos: [
      {
        colecao: 'OP-01',
        nomeColecao: 'Romance Dawn',
        cartasDistintasPossuidas: 1,
        totalCatalogado: 2,
        percentual: 50.0,
        valorEstimado: 960,
        parcial: true,
        quantidadeItensSemCotacao: 1,
      },
      {
        colecao: 'OP-05',
        nomeColecao: 'Awakening of the New Era',
        cartasDistintasPossuidas: 0,
        totalCatalogado: 3,
        percentual: 0.0,
        valorEstimado: null,
        parcial: false,
        quantidadeItensSemCotacao: 0,
      },
    ],
    valuation: {
      valorEstimado: 960,
      parcial: true,
      quantidadeItensSemCotacao: 1,
      itensSemCotacao: [
        {
          cartaId: 'OP01-015',
          card_name: 'Tony Tony.Chopper',
          idioma: 'Português',
          condicao: 'Near Mint',
          quantidade: 1,
        },
      ],
    },
    itens: [
      {
        cartaId: 'OP01-003',
        idioma: 'Português',
        condicao: 'Near Mint',
        quantidade: 2,
        observacoes: 'Guardada em sleeve duplo',
        valorReferencia: 480,
        subtotal: 960,
        possuiCotacao: true,
        criadoEm: '2026-11-29T10:00:00Z',
        atualizadoEm: '2026-11-29T10:00:00Z',
        card_set_id: 'OP01-003',
        card_name: 'Monkey D. Luffy',
        set_id: 'OP-01',
        set_name: 'Romance Dawn',
        rarity: 'L',
        card_color: 'Vermelho',
        card_type: 'Leader',
        card_cost: null,
        card_power: '5000',
        sub_types: 'Straw Hat Crew',
        counter_amount: null,
        attribute: 'Strike',
        market_price: 480,
        inventory_price: 450,
        card_image_id: 'OP01-003',
        card_image: null,
      },
      {
        cartaId: 'OP01-015',
        idioma: 'Português',
        condicao: 'Near Mint',
        quantidade: 1,
        observacoes: 'Sem cotação cadastrada',
        valorReferencia: null,
        subtotal: null,
        possuiCotacao: false,
        criadoEm: '2026-11-29T10:05:00Z',
        atualizadoEm: '2026-11-29T10:05:00Z',
        card_set_id: 'OP01-015',
        card_name: 'Tony Tony.Chopper',
        set_id: 'OP-01',
        set_name: 'Romance Dawn',
        rarity: 'UC',
        card_color: 'Vermelho',
        card_type: 'Character',
        card_cost: '1',
        card_power: '1000',
        sub_types: 'Straw Hat Crew',
        counter_amount: 1000,
        attribute: 'Strike',
        market_price: 12,
        inventory_price: 10,
        card_image_id: 'OP01-015',
        card_image: null,
      },
    ],
    ...parcial,
  };
}

function perfilRicardoMock(ehProprietario = false): PerfilComunitarioVisaoDto {
  return {
    id: '2',
    usuario: 'ricardo',
    apelido: 'ZoroTC',
    cidade: 'Recife',
    descricao: 'Colecionador',
    foto: null,
    preferenciasPublicas: 'Trocas locais',
    decksFavoritosVisiveis: false,
    ehProprietario,
    statusRelacao: ehProprietario ? 'PROPRIO' : 'NENHUMA',
    amizadeId: null,
    cartasFavoritas: [],
    cartasColecaoDisponiveis: [],
  };
}

describe('MyCollectionPage e integração com ProfilePage (R1 — R-P16)', () => {
  beforeEach(() => {
    clienteConsultas.clear();
    useToastStore.getState().limpar();
    useCollectionUiStore.getState().resetarEstadoUi();
    useProfileUiStore.getState().resetarEstadoUi();
  });

  afterEach(() => {
    clienteConsultas.clear();
    vi.unstubAllGlobals();
  });

  it('exibe progresso (RN004), valuation parcial (RN005), alterna visibilidade (RN006) e remove via stepper 1 -> 0 (RN002)', async () => {
    let estado = visaoBase();

    vi.stubGlobal(
      'fetch',
      vi.fn(async (input: RequestInfo | URL, init?: RequestInit) => {
        const url = String(input);
        if (url === '/backend/autenticacao') {
          return Response.json({
            usuario: 'ricardo',
            colecaoPessoal: {
              incluir: true,
              buscar: true,
              alterar: true,
              excluir: true,
              alterarVisibilidade: true,
            },
          });
        }
        if (url.startsWith('/backend/comunidade/colecao-pessoal/pesquisa')) {
          return Response.json(estado);
        }
        if (url.startsWith('/backend/comunidade/colecao-pessoal/catalogo')) {
          return Response.json(catalogoBase());
        }
        if (
          url === '/backend/comunidade/colecao-pessoal/visibilidade' &&
          init?.method === 'POST'
        ) {
          const body = JSON.parse(String(init.body)) as { resumoPublico: boolean };
          estado = { ...estado, resumoPublico: body.resumoPublico };
          return Response.json(estado);
        }
        if (
          url === '/backend/comunidade/colecao-pessoal/itens/alterar' &&
          init?.method === 'POST'
        ) {
          const body = JSON.parse(String(init.body)) as {
            cartaId: string;
            idioma: string;
            condicao: string;
            quantidade: number;
          };
          if (body.quantidade === 0) {
            estado = {
              ...estado,
              totalCartasDistintas: 1,
              totalExemplares: 2,
              itens: estado.itens.filter((i) => i.cartaId !== body.cartaId),
              valuation: {
                valorEstimado: 960,
                parcial: false,
                quantidadeItensSemCotacao: 0,
                itensSemCotacao: [],
              },
            };
          }
          return Response.json(estado);
        }
        return new Response(null, { status: 404 });
      }),
    );

    const user = userEvent.setup();
    renderizar('/comunidade/colecao');

    expect(await screen.findByRole('heading', { name: 'Minha Coleção' })).toBeInTheDocument();
    expect(screen.getByText('Sincronizado via TCGHub Ledger')).toBeInTheDocument();
    expect(screen.getByText('50.0%')).toBeInTheDocument();
    expect(screen.getByText('1 / 2')).toBeInTheDocument();
    expect(screen.getByText(/Valuation Parcial \(1 item sem cotação\)/i)).toBeInTheDocument();
    expect(screen.getByText('Guardada em sleeve duplo')).toBeInTheDocument();
    expect(screen.getAllByText('Sem cotação').length).toBeGreaterThanOrEqual(1);

    // Toggle RN006
    const switchVisibilidade = screen.getByRole('switch', { name: 'Resumo no Perfil Público' });
    expect(switchVisibilidade).toHaveAttribute('aria-checked', 'false');
    await user.click(switchVisibilidade);
    expect(await screen.findByText('Público para a comunidade')).toBeInTheDocument();
    expect(switchVisibilidade).toHaveAttribute('aria-checked', 'true');

    // Inline stepper 1 -> 0 auto-removal (RN002)
    await user.click(
      screen.getByRole('button', {
        name: 'Diminuir quantidade de Tony Tony.Chopper (NM • PT-BR)',
      }),
    );

    expect(
      await screen.findByText('Tony Tony.Chopper (OP01-015) removida automaticamente'),
    ).toBeInTheDocument();
    expect(screen.getByText('Valuation Completo')).toBeInTheDocument();
  });

  it('permite incluir nova carta com destaque RECÉM-ADICIONADO, excluir item e exibir estado vazio', async () => {
    let estado = visaoBase({
      totalCartasDistintas: 0,
      totalExemplares: 0,
      valuation: {
        valorEstimado: 0,
        parcial: false,
        quantidadeItensSemCotacao: 0,
        itensSemCotacao: [],
      },
      itens: [],
    });

    vi.stubGlobal(
      'fetch',
      vi.fn(async (input: RequestInfo | URL, init?: RequestInit) => {
        const url = String(input);
        if (url === '/backend/autenticacao') {
          return Response.json({
            usuario: 'ricardo',
            colecaoPessoal: {
              incluir: true,
              buscar: true,
              alterar: true,
              excluir: true,
              alterarVisibilidade: true,
            },
          });
        }
        if (url.startsWith('/backend/comunidade/colecao-pessoal/pesquisa')) {
          return Response.json(estado);
        }
        if (url.startsWith('/backend/comunidade/colecao-pessoal/catalogo')) {
          return Response.json(catalogoBase());
        }
        if (
          url === '/backend/comunidade/colecao-pessoal/itens/incluir' &&
          init?.method === 'POST'
        ) {
          estado = visaoBase({
            totalCartasDistintas: 1,
            totalExemplares: 1,
            valuation: {
              valorEstimado: 480,
              parcial: false,
              quantidadeItensSemCotacao: 0,
              itensSemCotacao: [],
            },
            itens: [
              {
                ...visaoBase().itens[0]!,
                quantidade: 1,
                subtotal: 480,
              },
            ],
          });
          return Response.json(estado);
        }
        if (
          url === '/backend/comunidade/colecao-pessoal/itens/excluir' &&
          init?.method === 'POST'
        ) {
          estado = visaoBase({
            totalCartasDistintas: 0,
            totalExemplares: 0,
            valuation: {
              valorEstimado: 0,
              parcial: false,
              quantidadeItensSemCotacao: 0,
              itensSemCotacao: [],
            },
            itens: [],
          });
          return Response.json(estado);
        }
        return new Response(null, { status: 404 });
      }),
    );

    const user = userEvent.setup();
    renderizar('/comunidade/colecao-pessoal/pesquisa');

    expect(await screen.findByText('Seu binder digital ainda está vazio')).toBeInTheDocument();
    await user.click(screen.getByRole('button', { name: '+ Adicionar Primeira Carta' }));

    const dialogo = await screen.findByRole('dialog');
    await within(dialogo).findAllByText(/R\$\s*480,00/);
    await user.click(within(dialogo).getByRole('button', { name: /\+ Adicionar à Coleção/i }));

    expect(await screen.findByText('RECÉM-ADICIONADO')).toBeInTheDocument();
    expect(
      screen.getByText('Monkey D. Luffy (OP01-003) adicionada com sucesso à sua Coleção!'),
    ).toBeInTheDocument();

    // Remover item diretamente
    await user.click(screen.getByRole('button', { name: 'Remover' }));
    expect(await screen.findByText('Seu binder digital ainda está vazio')).toBeInTheDocument();
  });

  it('aplica modo somente leitura para administrador "a" e publica erro no #tcg-toast', async () => {
    vi.stubGlobal(
      'fetch',
      vi.fn(async (input: RequestInfo | URL) => {
        const url = String(input);
        if (url === '/backend/autenticacao') {
          return Response.json({
            usuario: 'a',
            autorizacoes: ['ADMINISTRADOR'],
            colecaoPessoal: {
              incluir: false,
              buscar: true,
              alterar: false,
              excluir: false,
              alterarVisibilidade: false,
            },
          });
        }
        if (url.startsWith('/backend/comunidade/colecao-pessoal/pesquisa')) {
          return Response.json(visaoBase());
        }
        if (url.startsWith('/backend/comunidade/colecao-pessoal/catalogo')) {
          return Response.json(catalogoBase());
        }
        return new Response(null, { status: 404 });
      }),
    );

    renderizar('/comunidade/colecao');

    expect(await screen.findByText(/Modo somente leitura \(Administrador\)/i)).toBeInTheDocument();
    expect(screen.queryByRole('button', { name: /\+ Adicionar Carta/i })).not.toBeInTheDocument();
    expect(screen.queryByRole('button', { name: 'Editar' })).not.toBeInTheDocument();
    expect(screen.queryByRole('button', { name: 'Remover' })).not.toBeInTheDocument();
    expect(screen.getByRole('switch', { name: 'Resumo no Perfil Público' })).toBeDisabled();
  });

  it('integra CollectionSummaryProfileCard em ProfilePage usando perfil.usuario (Guardrail 4 e RN006)', async () => {
    const urlsConsultadas: string[] = [];
    let resumoPublico: ResumoPublicoColecaoDto = {
      usuario: 'ricardo',
      visivel: false,
      resumoPublico: false,
      progressos: [],
      valuation: {
        valorEstimado: 0,
        parcial: false,
        quantidadeItensSemCotacao: 0,
      },
    };

    vi.stubGlobal(
      'fetch',
      vi.fn(async (input: RequestInfo | URL) => {
        const url = String(input);
        urlsConsultadas.push(url);
        if (url === '/backend/autenticacao') {
          return Response.json({ usuario: 'lucas' });
        }
        if (url === '/backend/comunidade/perfil-comunitario/2/visualizacao') {
          return Response.json(perfilRicardoMock(false));
        }
        if (url === '/backend/comunidade/colecao-pessoal/perfil/ricardo/resumo') {
          return Response.json(resumoPublico);
        }
        return new Response(null, { status: 404 });
      }),
    );

    // 1. Oculto quando visivel/resumoPublico = false
    renderizar('/comunidade/perfil/2');
    expect(await screen.findByRole('heading', { name: 'ZoroTC' })).toBeInTheDocument();
    expect(urlsConsultadas).toContain('/backend/comunidade/colecao-pessoal/perfil/ricardo/resumo');
    expect(urlsConsultadas).not.toContain('/backend/comunidade/colecao-pessoal/perfil/2/resumo');
    expect(screen.queryByRole('heading', { name: 'Resumo da Coleção Pessoal' })).not.toBeInTheDocument();

    // 2. Visível quando visivel && resumoPublico = true (sem itens nem observações)
    cleanup();
    clienteConsultas.clear();
    resumoPublico = {
      usuario: 'ricardo',
      visivel: true,
      resumoPublico: true,
      progressos: [
        {
          colecao: 'OP-01',
          nomeColecao: 'Romance Dawn',
          cartasDistintasPossuidas: 1,
          totalCatalogado: 2,
          percentual: 50.0,
          valorEstimado: null,
          parcial: false,
          quantidadeItensSemCotacao: 0,
        },
      ],
      valuation: {
        valorEstimado: 960,
        parcial: true,
        quantidadeItensSemCotacao: 1,
      },
    };

    renderizar('/comunidade/perfil/2');
    expect(await screen.findByRole('heading', { name: 'Resumo da Coleção Pessoal' })).toBeInTheDocument();
    expect(screen.getByText('Romance Dawn')).toBeInTheDocument();
    expect(screen.getByText('50.0%')).toBeInTheDocument();
    expect(screen.getByText(/Parcial \(1 sem cotação\)/i)).toBeInTheDocument();
    expect(screen.queryByText('Guardada em sleeve duplo')).not.toBeInTheDocument();
  });

  it('filtra binder por termo/coleção/idioma/condição e publica erro #tcg-toast em falha de mutação', async () => {
    const urlsPesquisa: string[] = [];
    vi.stubGlobal(
      'fetch',
      vi.fn(async (input: RequestInfo | URL, init?: RequestInit) => {
        const url = String(input);
        if (url === '/backend/autenticacao') {
          return Response.json({
            usuario: 'ricardo',
            colecaoPessoal: {
              incluir: true,
              buscar: true,
              alterar: true,
              excluir: true,
              alterarVisibilidade: true,
            },
          });
        }
        if (url.startsWith('/backend/comunidade/colecao-pessoal/pesquisa')) {
          urlsPesquisa.push(url);
          return Response.json(visaoBase());
        }
        if (url.startsWith('/backend/comunidade/colecao-pessoal/catalogo')) {
          return Response.json(catalogoBase());
        }
        if (
          url === '/backend/comunidade/colecao-pessoal/visibilidade' &&
          init?.method === 'POST'
        ) {
          return Response.json(
            { mensagem: 'Falha ao alterar visibilidade da coleção.' },
            { status: 422 },
          );
        }
        return new Response(null, { status: 404 });
      }),
    );

    const user = userEvent.setup();
    renderizar('/comunidade/colecao');

    expect(await screen.findByRole('heading', { name: 'Minha Coleção' })).toBeInTheDocument();

    await user.selectOptions(screen.getByLabelText('Filtrar por coleção'), 'OP-01');
    await user.selectOptions(screen.getByLabelText('Filtrar por idioma'), 'Português');
    await user.selectOptions(screen.getByLabelText('Filtrar por condição'), 'Near Mint');
    await user.type(screen.getByLabelText('Filtrar binder por nome ou código'), 'Luffy');

    expect(
      urlsPesquisa.some(
        (u) =>
          u.includes('colecao=OP-01') &&
          u.includes('idioma=Portugu') &&
          u.includes('condicao=Near+Mint') &&
          u.includes('termo=Luffy'),
      ),
    ).toBe(true);

    await user.click(screen.getByRole('switch', { name: 'Resumo no Perfil Público' }));
    expect(
      await screen.findByText('Falha ao alterar visibilidade da coleção.'),
    ).toBeInTheDocument();
  });

  it('preserva "Luffy" no filtro sob latência >= 25ms, filtra por "Vermelho" e "OP-01" e mantém RN003 no modal com filtro ativo', async () => {
    const base = visaoBase();

    vi.stubGlobal(
      'fetch',
      vi.fn(async (input: RequestInfo | URL) => {
        const url = String(input);
        if (url === '/backend/autenticacao') {
          return Response.json({
            usuario: 'ricardo',
            colecaoPessoal: {
              incluir: true,
              buscar: true,
              alterar: true,
              excluir: true,
              alterarVisibilidade: true,
            },
          });
        }
        if (url.startsWith('/backend/comunidade/colecao-pessoal/pesquisa')) {
          await new Promise((resolve) => setTimeout(resolve, 30));
          const parsed = new URL(url, 'http://localhost');
          const termo = (parsed.searchParams.get('termo') ?? '').trim().toLowerCase();
          if (!termo) {
            return Response.json(base);
          }
          const itensFiltrados = base.itens.filter(
            (item) =>
              item.card_name.toLowerCase().includes(termo) ||
              item.card_set_id.toLowerCase().includes(termo) ||
              item.set_id.toLowerCase().includes(termo) ||
              item.card_color.toLowerCase().includes(termo),
          );
          return Response.json({ ...base, itens: itensFiltrados });
        }
        if (url.startsWith('/backend/comunidade/colecao-pessoal/catalogo')) {
          return Response.json(catalogoBase());
        }
        return new Response(null, { status: 404 });
      }),
    );

    const user = userEvent.setup();
    renderizar('/comunidade/colecao');

    expect(await screen.findByRole('heading', { name: 'Minha Coleção' })).toBeInTheDocument();
    const campoBusca = screen.getByLabelText('Filtrar binder por nome ou código');

    await user.type(campoBusca, 'Luffy');
    expect(campoBusca).toHaveValue('Luffy');
    expect(useCollectionUiStore.getState().termoBuscaBinder).toBe('Luffy');
    await waitFor(() => {
      expect(
        screen.queryByTestId('binder-card-OP01-015-Português-Near Mint'),
      ).not.toBeInTheDocument();
    });
    expect(screen.getByTestId('binder-card-OP01-003-Português-Near Mint')).toBeInTheDocument();

    // Busca por cor ('Vermelho') e código da coleção ('OP-01')
    await user.clear(campoBusca);
    await user.type(campoBusca, 'Vermelho');
    expect(screen.getByTestId('binder-card-OP01-003-Português-Near Mint')).toBeInTheDocument();

    await user.clear(campoBusca);
    await user.type(campoBusca, 'OP-01');
    expect(screen.getByTestId('binder-card-OP01-003-Português-Near Mint')).toBeInTheDocument();

    // Filtro ativo ocultando OP01-003 ainda deve disparar RN003 no modal com base em visaoBase.itens
    await user.clear(campoBusca);
    await user.type(campoBusca, 'Chopper');
    await waitFor(() => {
      expect(
        screen.queryByTestId('binder-card-OP01-003-Português-Near Mint'),
      ).not.toBeInTheDocument();
    });
    expect(screen.getByTestId('binder-card-OP01-015-Português-Near Mint')).toBeInTheDocument();

    await user.click(screen.getByRole('button', { name: /\+ Adicionar Carta/i }));
    const dialogo = await screen.findByRole('dialog');
    expect(
      await within(dialogo).findByText(/Esta combinação já existe no seu binder \(2 un\.\)/i),
    ).toBeInTheDocument();
  });

  it('exibe "Sem cotação" e nunca "R$ 0,00" quando valorEstimado é 0 e parcial é true em CollectionProgressCards e CollectionSummaryProfileCard', async () => {
    const { unmount } = render(
      <CollectionProgressCards
        progressos={[
          {
            colecao: 'OP-01',
            nomeColecao: 'Romance Dawn',
            cartasDistintasPossuidas: 1,
            totalCatalogado: 2,
            percentual: 50.0,
            valorEstimado: 0,
            parcial: true,
            quantidadeItensSemCotacao: 1,
          },
        ]}
        valuation={{
          valorEstimado: 0,
          parcial: true,
          quantidadeItensSemCotacao: 1,
          itensSemCotacao: [
            {
              cartaId: 'OP01-015',
              card_name: 'Tony Tony.Chopper',
              idioma: 'Português',
              condicao: 'Near Mint',
              quantidade: 1,
            },
          ],
        }}
        totalCartasDistintas={1}
        totalExemplares={1}
      />,
    );

    expect(screen.getAllByText('Sem cotação').length).toBeGreaterThanOrEqual(2);
    expect(screen.getByText(/Valuation Parcial \(1 item sem cotação\)/i)).toBeInTheDocument();
    expect(screen.getByText('Parcial')).toBeInTheDocument();
    expect(screen.queryByText(/R\$\s*0,00/)).not.toBeInTheDocument();
    unmount();

    const resumoSomenteNaoCotados: ResumoPublicoColecaoDto = {
      usuario: 'ricardo',
      visivel: true,
      resumoPublico: true,
      progressos: [
        {
          colecao: 'OP-01',
          nomeColecao: 'Romance Dawn',
          cartasDistintasPossuidas: 1,
          totalCatalogado: 2,
          percentual: 50.0,
          valorEstimado: null,
          parcial: false,
          quantidadeItensSemCotacao: 0,
        },
      ],
      valuation: {
        valorEstimado: 0,
        parcial: true,
        quantidadeItensSemCotacao: 1,
      },
    };

    vi.stubGlobal(
      'fetch',
      vi.fn(async (input: RequestInfo | URL) => {
        const url = String(input);
        if (url === '/backend/autenticacao') {
          return Response.json({ usuario: 'lucas' });
        }
        if (url === '/backend/comunidade/perfil-comunitario/2/visualizacao') {
          return Response.json(perfilRicardoMock(false));
        }
        if (url === '/backend/comunidade/colecao-pessoal/perfil/ricardo/resumo') {
          return Response.json(resumoSomenteNaoCotados);
        }
        return new Response(null, { status: 404 });
      }),
    );

    renderizar('/comunidade/perfil/2');
    expect(await screen.findByRole('heading', { name: 'Resumo da Coleção Pessoal' })).toBeInTheDocument();
    expect(screen.getByText('Sem cotação')).toBeInTheDocument();
    expect(screen.getByText(/Parcial \(1 sem cotação\)/i)).toBeInTheDocument();
    expect(screen.queryByText(/R\$\s*0,00/)).not.toBeInTheDocument();
  });
});
