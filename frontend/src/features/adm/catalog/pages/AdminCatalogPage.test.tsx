import { QueryClientProvider } from '@tanstack/react-query';
import { render, screen, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { createMemoryRouter } from 'react-router';
import { RouterProvider } from 'react-router/dom';
import { clienteConsultas } from '../../../../lib/queryClient';
import { rotas } from '../../../../routes';
import { useCatalogUiStore } from '../../../../stores/catalogUiStore';
import { useToastStore } from '../../../../stores/useToastStore';
import type { ProdutoCatalogoDto, ProdutoCatalogoItemDto } from '../types/adminCatalog.types';

function renderizar(caminho: string) {
  const roteador = createMemoryRouter(rotas, { initialEntries: [caminho] });
  render(
    <QueryClientProvider client={clienteConsultas}>
      <RouterProvider router={roteador} />
    </QueryClientProvider>,
  );
  return roteador;
}

const ADMIN = {
  usuario: 'a',
  catalogoAdm: { incluir: true, buscar: true, alterar: true, excluir: true, esgotar: true, repor: true },
};

const ZORO: ProdutoCatalogoItemDto = {
  id: '1',
  sku: 'PRD-OP01-001-NM',
  nome: 'Roronoa Zoro (Near Mint)',
  categoria: 'CARTA_AVULSA',
  colecao: 'OP-01',
  colecaoNome: 'Romance Dawn',
  carta: 'OP01-001',
  acabamento: 'Near Mint',
  preco: '68.90',
  precoMinimo: '41.34',
  estoque: 4,
  visibilidade: 'ATIVO',
  aviseMeHabilitado: false,
  quantidadeAjustesPreco: 0,
  quantidadeAjustesEstoque: 1,
};

function detalhe(item: ProdutoCatalogoItemDto, extra: Partial<ProdutoCatalogoDto> = {}): ProdutoCatalogoDto {
  return {
    id: item.id,
    sku: item.sku,
    nome: item.nome,
    descricao: null,
    categoria: item.categoria,
    colecao: item.colecao,
    carta: item.carta,
    deck: null,
    acabamento: item.acabamento,
    preco: item.preco,
    precoMinimo: item.precoMinimo,
    estoque: item.estoque,
    visibilidade: item.visibilidade,
    aviseMeHabilitado: item.aviseMeHabilitado,
    quantidadeAjustesPreco: item.quantidadeAjustesPreco,
    quantidadeAjustesEstoque: item.quantidadeAjustesEstoque,
    ultimoCodigoAuditoria: null,
    ...extra,
  };
}

type Chamada = { url: string; corpo: unknown };

function simularBackend(chamadas: Chamada[], itens: ProdutoCatalogoItemDto[] = [ZORO]) {
  vi.stubGlobal(
    'fetch',
    vi.fn(async (input: RequestInfo | URL, init?: RequestInit) => {
      const url = String(input);
      if (init?.method === 'POST') {
        chamadas.push({ url, corpo: init.body ? JSON.parse(String(init.body)) : null });
      }
      if (url === '/backend/autenticacao') return Response.json(ADMIN);
      if (url.startsWith('/backend/adm/produto/pesquisa')) {
        return Response.json({ total: itens.length, pagina: 0, tamanho: 10, itens });
      }
      if (url === '/backend/adm/produto/indicadores') {
        return Response.json({ totalCadastrado: 21, valorEmEstoque: '9876.50', estoqueBaixo: 3, esgotados: 0, ocultos: 0 });
      }
      if (url === '/backend/adm/colecao/pesquisa') {
        return Response.json([
          { codigo: 'OP-01', nome: 'Romance Dawn' },
          { codigo: 'OP-02', nome: 'Paramount War' },
        ]);
      }
      if (url === '/backend/adm/produto/1/visualizacao') return Response.json(detalhe(ZORO));
      if (url === '/backend/adm/produto/1/esgotar') {
        return Response.json(
          detalhe(ZORO, { estoque: 0, visibilidade: 'ESGOTADO', aviseMeHabilitado: true, ultimoCodigoAuditoria: 'AUD-0A1B2C3D4E5F' }),
        );
      }
      if (url === '/backend/adm/produto/1/alterar-preco') {
        return Response.json({ mensagem: 'O preço não pode ser menor que o preço mínimo de segurança 41.34' }, { status: 422 });
      }
      if (url === '/backend/adm/produto/incluir') {
        return Response.json(
          detalhe({ ...ZORO, id: '99', sku: 'PRD-BOX-OP02', nome: 'Booster Box Paramount War (OP-02)', categoria: 'BOOSTER_BOX' }),
        );
      }
      return new Response(null, { status: 404 });
    }),
  );
}

describe('AdminCatalogPage (T1 · Gestão do Catálogo)', () => {
  beforeEach(() => {
    clienteConsultas.clear();
    useToastStore.getState().limpar();
    useCatalogUiStore.getState().resetarEstadoUi();
  });

  afterEach(() => {
    clienteConsultas.clear();
    vi.unstubAllGlobals();
  });

  it('bloqueia quem não é ADMINISTRADOR (RN009)', async () => {
    vi.stubGlobal(
      'fetch',
      vi.fn(async (input: RequestInfo | URL) =>
        String(input) === '/backend/autenticacao'
          ? Response.json({ usuario: 'ricardo', catalogoAdm: { incluir: false, buscar: false, alterar: false, excluir: false } })
          : new Response(null, { status: 403 }),
      ),
    );
    renderizar('/adm/catalogo');
    expect(await screen.findByRole('heading', { name: 'Acesso restrito a administradores' })).toBeInTheDocument();
  });

  it('lista produtos com indicadores e alerta de estoque baixo', async () => {
    simularBackend([]);
    renderizar('/adm/catalogo');

    expect(await screen.findByRole('heading', { name: 'Gestão do Catálogo One Piece TCG' })).toBeInTheDocument();
    expect(await screen.findByText('Roronoa Zoro (Near Mint)')).toBeInTheDocument();
    expect(screen.getByText('21')).toBeInTheDocument();
    expect(screen.getByText('Alerta de estoque baixo')).toBeInTheDocument();
    expect(screen.getByRole('link', { name: 'Catálogo' })).toHaveAttribute('aria-current', 'page');
  });

  it('esgota com motivo obrigatório e mostra a faixa com o código de auditoria (RN006)', async () => {
    const chamadas: Chamada[] = [];
    simularBackend(chamadas);
    const usuario = userEvent.setup();
    renderizar('/adm/catalogo');

    await usuario.click(await screen.findByRole('button', { name: 'Esgotar Roronoa Zoro (Near Mint)' }));
    const modal = await screen.findByRole('dialog', { name: 'Esgotar Estoque do Produto' });
    const confirmar = within(modal).getByRole('button', { name: 'Confirmar esgotamento' });
    expect(confirmar).toBeDisabled();

    await usuario.click(within(modal).getByLabelText('Defeito ou avaria'));
    await usuario.click(confirmar);

    expect(await screen.findByText(/foi marcado como esgotado/)).toBeInTheDocument();
    expect(screen.getByText('AUD-0A1B2C3D4E5F')).toBeInTheDocument();
    expect(screen.getByRole('button', { name: 'Auditar Log' })).toBeInTheDocument();
    expect(chamadas).toContainEqual({
      url: '/backend/adm/produto/1/esgotar',
      corpo: { motivo: 'DEFEITO_AVARIA', aviseMeHabilitado: true },
    });
  });

  it('impede no painel de edição preço abaixo do mínimo de segurança (RN003)', async () => {
    simularBackend([]);
    const usuario = userEvent.setup();
    renderizar('/adm/catalogo');

    await usuario.click(await screen.findByRole('button', { name: 'Editar Roronoa Zoro (Near Mint)' }));
    const painel = await screen.findByRole('dialog', { name: 'Editar Produto & Quantidade' });
    const campoPreco = await within(painel).findByLabelText('Preço de Venda Unitário (R$)');
    await usuario.clear(campoPreco);
    await usuario.type(campoPreco, '30.00');

    expect(within(painel).getByRole('alert')).toHaveTextContent('preço mínimo de segurança');
    expect(within(painel).getByRole('button', { name: 'Salvar preço' })).toBeDisabled();
  });

  it('cadastra uma booster box em duas etapas com valor total em estoque', async () => {
    const chamadas: Chamada[] = [];
    simularBackend(chamadas);
    const usuario = userEvent.setup();
    renderizar('/adm/catalogo');

    await usuario.click(await screen.findByRole('button', { name: 'Cadastrar Novo Produto' }));
    const formulario = await screen.findByRole('dialog', { name: 'Cadastrar Novo Produto' });
    await usuario.click(within(formulario).getByText('Booster Box'));
    await usuario.selectOptions(await within(formulario).findByLabelText('Coleção'), 'OP-02');
    await usuario.type(within(formulario).getByLabelText('Nome do produto'), 'Booster Box Paramount War (OP-02)');
    const estoque = within(formulario).getByLabelText('Estoque inicial');
    await usuario.clear(estoque);
    await usuario.type(estoque, '3');
    await usuario.type(within(formulario).getByLabelText('Preço (R$)'), '520.00');
    await usuario.type(within(formulario).getByLabelText('Preço mínimo (R$)'), '400.00');
    await usuario.click(within(formulario).getByRole('button', { name: 'Revisar cadastro' }));

    const confirmacao = await screen.findByRole('dialog', { name: 'Confirmar Cadastro no Catálogo' });
    expect(within(confirmacao).getByText(/1\.560,00/)).toBeInTheDocument();
    await usuario.click(within(confirmacao).getByRole('button', { name: 'Confirmar Cadastro' }));

    expect(await screen.findByText(/adicionado ao catálogo com sucesso/)).toBeInTheDocument();
    expect(chamadas).toContainEqual({
      url: '/backend/adm/produto/incluir',
      corpo: {
        nome: 'Booster Box Paramount War (OP-02)',
        categoria: 'BOOSTER_BOX',
        colecao: 'OP-02',
        estoque: 3,
        preco: '520.00',
        precoMinimo: '400.00',
        visibilidade: 'ATIVO',
      },
    });
  });
});
