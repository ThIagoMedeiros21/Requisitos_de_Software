import { keepPreviousData, queryOptions, useMutation } from '@tanstack/react-query';
import { mensagemErro } from '../../../../lib/api';
import { clienteConsultas } from '../../../../lib/queryClient';
import { type ResultadoCatalogo, useCatalogUiStore } from '../../../../stores/catalogUiStore';
import { useToastStore } from '../../../../stores/useToastStore';
import type {
  FiltrosCatalogo,
  MotivoEsgotamento,
  NovoProdutoEntrada,
  ProdutoCatalogoDto,
} from '../types/adminCatalog.types';
import {
  alterarEstoque,
  alterarPreco,
  buscarIndicadores,
  esgotarProduto,
  excluirProduto,
  incluirProduto,
  listarAjustesEstoque,
  listarColecoes,
  listarDecks,
  listarHistoricoPrecos,
  ocultarProduto,
  pesquisarCartas,
  pesquisarProdutos,
  reexibirProduto,
  reporEstoque,
  visualizarProduto,
} from './adminCatalogApi';

export const chaveCatalogoAdmin = ['adm', 'catalogo'] as const;

export const consultaProdutos = (filtros: FiltrosCatalogo) =>
  queryOptions({
    queryKey: [...chaveCatalogoAdmin, 'pesquisa', filtros] as const,
    queryFn: () => pesquisarProdutos(filtros),
    placeholderData: keepPreviousData,
  });

export const consultaIndicadores = () =>
  queryOptions({
    queryKey: [...chaveCatalogoAdmin, 'indicadores'] as const,
    queryFn: buscarIndicadores,
  });

export const consultaProduto = (id: string) =>
  queryOptions({
    queryKey: [...chaveCatalogoAdmin, 'produto', id] as const,
    queryFn: () => visualizarProduto(id),
  });

export const consultaAjustesEstoque = (id: string) =>
  queryOptions({
    queryKey: [...chaveCatalogoAdmin, 'produto', id, 'ajustes'] as const,
    queryFn: () => listarAjustesEstoque(id),
  });

export const consultaHistoricoPrecos = (id: string) =>
  queryOptions({
    queryKey: [...chaveCatalogoAdmin, 'produto', id, 'precos'] as const,
    queryFn: () => listarHistoricoPrecos(id),
  });

export const consultaColecoes = () =>
  queryOptions({
    queryKey: [...chaveCatalogoAdmin, 'colecoes'] as const,
    queryFn: listarColecoes,
    staleTime: 5 * 60_000,
  });

export const consultaCartas = (termo: string) =>
  queryOptions({
    queryKey: [...chaveCatalogoAdmin, 'cartas', termo.trim()] as const,
    queryFn: () => pesquisarCartas(termo),
    staleTime: 60_000,
  });

export const consultaDecks = () =>
  queryOptions({
    queryKey: [...chaveCatalogoAdmin, 'decks'] as const,
    queryFn: listarDecks,
    staleTime: 60_000,
  });

/**
 * Mutação do catálogo: invalida tabela, indicadores e o próprio produto, mostra a
 * faixa de resultado (sucesso) e publica o erro do backend (RN) num toast.
 */
function useMutacaoCatalogo<E>(
  executar: (entrada: E) => Promise<ProdutoCatalogoDto>,
  resultado: (produto: ProdutoCatalogoDto, entrada: E) => ResultadoCatalogo,
) {
  const publicar = useToastStore((estado) => estado.publicar);
  const mostrarResultado = useCatalogUiStore((estado) => estado.mostrarResultado);
  return useMutation({
    mutationFn: executar,
    onSuccess: async (produto, entrada) => {
      await clienteConsultas.invalidateQueries({ queryKey: chaveCatalogoAdmin });
      mostrarResultado(resultado(produto, entrada));
    },
    onError: (erro) => publicar('erro', mensagemErro(erro)),
  });
}

export const useIncluirProduto = () =>
  useMutacaoCatalogo(
    (entrada: NovoProdutoEntrada) => incluirProduto(entrada),
    (produto) => ({
      tipo: 'sucesso',
      mensagem: `Produto "${produto.nome}" (${produto.sku}) adicionado ao catálogo com sucesso.`,
      produtoId: produto.id,
    }),
  );

export const useAlterarPreco = () =>
  useMutacaoCatalogo(
    ({ id, preco }: { id: string; preco: string }) => alterarPreco(id, preco),
    (produto) => ({
      tipo: 'sucesso',
      mensagem: `Preço de "${produto.nome}" atualizado com sucesso.`,
      produtoId: produto.id,
    }),
  );

export const useAlterarEstoque = () =>
  useMutacaoCatalogo(
    ({ id, quantidade }: { id: string; quantidade: number }) => alterarEstoque(id, quantidade),
    (produto) => ({
      tipo: 'sucesso',
      mensagem: `Estoque de "${produto.nome}" atualizado com sucesso para ${produto.estoque} unidade(s).`,
      produtoId: produto.id,
      codigoAuditoria: produto.ultimoCodigoAuditoria ?? undefined,
    }),
  );

export const useReporEstoque = () =>
  useMutacaoCatalogo(
    ({ id, quantidade }: { id: string; quantidade: number }) => reporEstoque(id, quantidade),
    (produto) => ({
      tipo: 'sucesso',
      mensagem: `Estoque de "${produto.nome}" reposto: ${produto.estoque} unidade(s) disponíveis.`,
      produtoId: produto.id,
      codigoAuditoria: produto.ultimoCodigoAuditoria ?? undefined,
    }),
  );

export const useEsgotarProduto = () =>
  useMutacaoCatalogo(
    ({
      id,
      motivo,
      aviseMeHabilitado,
    }: {
      id: string;
      motivo: MotivoEsgotamento | null;
      aviseMeHabilitado: boolean;
    }) => esgotarProduto(id, motivo, aviseMeHabilitado),
    (produto) => ({
      tipo: 'esgotado',
      mensagem: `"${produto.nome}" foi marcado como esgotado.`,
      produtoId: produto.id,
      codigoAuditoria: produto.ultimoCodigoAuditoria ?? undefined,
    }),
  );

export const useAlternarVisibilidade = () =>
  useMutacaoCatalogo(
    ({ id, ocultar }: { id: string; ocultar: boolean }) =>
      ocultar ? ocultarProduto(id) : reexibirProduto(id),
    (produto, { ocultar }) => ({
      tipo: 'sucesso',
      mensagem: ocultar
        ? `"${produto.nome}" foi ocultado da vitrine da loja.`
        : `"${produto.nome}" voltou a ser exibido na vitrine.`,
      produtoId: produto.id,
    }),
  );

export function useExcluirProduto() {
  const publicar = useToastStore((estado) => estado.publicar);
  const mostrarResultado = useCatalogUiStore((estado) => estado.mostrarResultado);
  return useMutation({
    mutationFn: ({ id }: { id: string; nome: string }) => excluirProduto(id),
    onSuccess: async ({ resultado }, { nome }) => {
      await clienteConsultas.invalidateQueries({ queryKey: chaveCatalogoAdmin });
      mostrarResultado(
        resultado === 'EXCLUIDO'
          ? { tipo: 'sucesso', mensagem: `"${nome}" foi excluído do catálogo.` }
          : {
              tipo: 'aviso',
              mensagem: `"${nome}" já tem vendas registradas e não pode ser excluído (RN005). O produto foi ocultado da vitrine.`,
            },
      );
    },
    onError: (erro) => publicar('erro', mensagemErro(erro)),
  });
}
