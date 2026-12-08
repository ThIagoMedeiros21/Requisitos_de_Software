import { queryOptions, useQuery } from '@tanstack/react-query';
import { redirect, type LoaderFunctionArgs } from 'react-router';
import { chamarApi, ErroHttp, mensagemErro } from '../../../lib/api';
import { chaveAutenticacao, clienteConsultas } from '../../../lib/queryClient';
import { useGuestCartStore } from '../../../stores/guestCartStore';

export interface IAgregadoAutorizacoes {
  incluir: boolean;
  buscar: boolean;
  alterar: boolean;
  excluir: boolean;
}

export interface ColecaoPessoalAutorizacoes extends IAgregadoAutorizacoes {
  alterarVisibilidade: boolean;
}

export interface PedidoAutorizacoes extends IAgregadoAutorizacoes {
  reembolsar: boolean;
}

/**
 * Espelha o JSON devolvido pela subclasse de AutenticacaoControladorAbstrato do backend: o nome do
 * usuário, as authorities (opcional) e, por agregado exposto na UI, um objeto de autorizações
 * (consulte-o com `autorizacoesDe`).
 */
export interface Usuario {
  usuario: string;
  autorizacoes?: string[];
  colecaoPessoal?: ColecaoPessoalAutorizacoes;
  produtoLoja?: IAgregadoAutorizacoes;
  disponibilidadeProduto?: IAgregadoAutorizacoes;
  carrinho?: IAgregadoAutorizacoes;
  enderecoCliente?: IAgregadoAutorizacoes;
  pedido?: PedidoAutorizacoes;
  preferenciasUsuario?: IAgregadoAutorizacoes;
  recomendacao?: IAgregadoAutorizacoes;
  wishlist?: IAgregadoAutorizacoes;
  [agregado: string]: unknown;
}

export interface CadastrarContaEntrada {
  usuario: string;
  apelido: string;
  email: string;
  senha: string;
  cidade?: string | null;
  descricao?: string | null;
}

export interface CadastroContaResposta {
  usuario: string;
  apelido: string;
  email: string;
  perfilId: string;
}

function cabecalhoBasic(usuario: string, senha: string): string {
  // btoa só aceita Latin-1; passar por UTF-8 evita falhar com acentos na senha.
  const bytes = new TextEncoder().encode(`${usuario}:${senha}`);
  return `Basic ${btoa(String.fromCharCode(...bytes))}`;
}

export function mensagemErroAutenticacao(erro: unknown): string {
  if (erro instanceof ErroHttp) {
    const corpo = erro.corpo;
    if (typeof corpo === 'object' && corpo !== null && 'mensagem' in corpo) {
      if (typeof corpo.mensagem === 'string' && corpo.mensagem.trim()) {
        return corpo.mensagem;
      }
    }
    if (erro.status === 401) {
      return 'Usuário ou senha inválidos.';
    }
  }
  return mensagemErro(erro) !== 'Não foi possível concluir a operação. Tente novamente.'
    ? mensagemErro(erro)
    : 'Não foi possível entrar. Tente novamente.';
}

/**
 * Confirma com o backend se a sessão (cookie) ainda é válida. Qualquer falha significa anônimo.
 * Sem `staleTime` finito, a sessão só é consultada uma vez por carregamento da página; depois, o
 * estado é mantido por `entrar`, `sair` e pela camada HTTP.
 */
export const consultaAutenticacao = queryOptions({
  queryKey: chaveAutenticacao,
  queryFn: async (): Promise<Usuario | null> => {
    try {
      return await chamarApi<Usuario>('/backend/autenticacao');
    } catch {
      return null;
    }
  },
  staleTime: Infinity,
});

/**
 * Autentica sem alterar o estado da aplicação. Quem precisa decidir antes de aceitar o usuário
 * (como o modal de reautenticação) usa esta função; os demais, `entrar`.
 */
export function autenticar(usuario: string, senha: string): Promise<Usuario> {
  return chamarApi<Usuario>('/backend/autenticacao', {
    headers: { Authorization: cabecalhoBasic(usuario, senha) },
  });
}

let sincronizacaoEmAndamento: Promise<void> | null = null;
let recuperacaoSessaoEmAndamento: Promise<boolean> | null = null;

/**
 * Tenta recuperar a sessão automaticamente no backend usando o cookie HttpOnly assinado
 * (`TCGHUB_RECOVERY`). Chamadas concorrentes compartilham a mesma promessa.
 */
export async function recuperarSessaoAutomaticamente(): Promise<boolean> {
  if (recuperacaoSessaoEmAndamento) {
    return recuperacaoSessaoEmAndamento;
  }

  const usuarioEsperado = usuarioAtual()?.usuario ?? null;

  recuperacaoSessaoEmAndamento = (async () => {
    try {
      const resposta = await fetch('/backend/autenticacao', {
        method: 'GET',
        credentials: 'include',
        headers: { Accept: 'application/json' },
      });
      if (!resposta.ok) {
        return false;
      }
      const recuperado = (await resposta.json()) as Usuario;
      if (!recuperado?.usuario) {
        return false;
      }
      if (usuarioEsperado && recuperado.usuario !== usuarioEsperado) {
        return false;
      }
      clienteConsultas.setQueryData(chaveAutenticacao, recuperado);
      return true;
    } catch {
      return false;
    }
  })().finally(() => {
    recuperacaoSessaoEmAndamento = null;
  });

  return recuperacaoSessaoEmAndamento;
}

async function renovarCookieCsrf(): Promise<void> {
  try {
    await fetch('/backend/autenticacao', {
      method: 'GET',
      credentials: 'include',
      headers: { Accept: 'application/json' },
    });
  } catch {
    // Ignora falha de rede na renovação preventiva do cookie CSRF.
  }
}

export async function sincronizarCarrinhoConvidado(): Promise<void> {
  if (sincronizacaoEmAndamento) {
    return sincronizacaoEmAndamento;
  }

  const snapshot = [...useGuestCartStore.getState().itens];
  if (snapshot.length === 0) {
    return;
  }

  sincronizacaoEmAndamento = (async () => {
    // O login com HTTP Basic troca o token CSRF e apaga o cookie antigo; uma chamada GET
    // autenticada garante a emissão do novo XSRF-TOKEN antes dos POSTs de sincronização,
    // sem acionar o modal de reautenticação.
    await renovarCookieCsrf();

    let sincronizouAlgum = false;

    for (const item of snapshot) {
      const enviarInclusao = () =>
        chamarApi('/backend/loja/carrinho/itens/incluir', {
          method: 'POST',
          corpo: { produtoId: item.produtoId, quantidade: item.quantidade },
        });

      try {
        await enviarInclusao();
        useGuestCartStore.getState().removerItem(item.produtoId);
        sincronizouAlgum = true;
      } catch (erro) {
        if (erro instanceof ErroHttp && erro.status === 403) {
          // Renova o cookie CSRF uma vez e tenta novamente antes de desistir.
          await renovarCookieCsrf();
          try {
            await enviarInclusao();
            useGuestCartStore.getState().removerItem(item.produtoId);
            sincronizouAlgum = true;
            continue;
          } catch {
            // Mantém o item preservado no sessionStorage para nova tentativa.
          }
        } else if (erro instanceof ErroHttp && (erro.status === 400 || erro.status === 409)) {
          // Estoque/regra de negócio alterada: descarta apenas o item rejeitado.
          useGuestCartStore.getState().removerItem(item.produtoId);
        }
        // Em falhas transitórias (rede/5xx/401), o item permanece preservado no sessionStorage.
      }
    }

    if (sincronizouAlgum) {
      await clienteConsultas.invalidateQueries({ queryKey: ['loja', 'carrinho'] });
      await clienteConsultas.refetchQueries({ queryKey: ['loja', 'carrinho'] });
    }
  })().finally(() => {
    sincronizacaoEmAndamento = null;
  });

  return sincronizacaoEmAndamento;
}

function limparCacheSessaoAnterior(): void {
  clienteConsultas.removeQueries({
    predicate: (consulta) => consulta.queryKey[0] !== chaveAutenticacao[0],
  });
}

export async function entrar(usuario: string, senha: string): Promise<Usuario> {
  const autenticado = await autenticar(usuario, senha);
  limparCacheSessaoAnterior();
  clienteConsultas.setQueryData(chaveAutenticacao, autenticado);
  // O login HTTP Basic apaga o cookie XSRF-TOKEN anterior; renovar imediatamente garante
  // que qualquer POST subsequente (ex.: Adicionar Amigo, Sair) já possua token CSRF válido.
  await renovarCookieCsrf();
  await sincronizarCarrinhoConvidado();
  return autenticado;
}

/**
 * Cadastra uma nova conta no banco relacional (`POST /backend/autenticacao/cadastro`), criando
 * automaticamente o perfil comunitário e autenticando a sessão imediatamente.
 */
export async function cadastrarConta(entrada: CadastrarContaEntrada): Promise<Usuario> {
  const criado = await chamarApi<CadastroContaResposta>('/backend/autenticacao/cadastro', {
    method: 'POST',
    corpo: entrada,
  });
  return entrar(criado.usuario || entrada.usuario, entrada.senha);
}

/** Encerra a sessão no backend, renovando o CSRF uma vez caso o logout retorne 403. */
export async function encerrarSessao(): Promise<void> {
  try {
    await chamarApi('/backend/sair', { method: 'POST' });
  } catch (erro) {
    if (erro instanceof ErroHttp && erro.status === 403) {
      await renovarCookieCsrf();
      await chamarApi('/backend/sair', { method: 'POST' }).catch(() => undefined);
    }
  }
}

export async function sair(): Promise<void> {
  await encerrarSessao();
  limparCacheSessaoAnterior();
  clienteConsultas.setQueryData(chaveAutenticacao, null);
}

export function usuarioAtual(): Usuario | null {
  return clienteConsultas.getQueryData<Usuario | null>(chaveAutenticacao) ?? null;
}

export function useAutenticacao() {
  const { data } = useQuery(consultaAutenticacao);
  const usuario = data ?? null;

  return {
    autenticado: usuario !== null,
    usuario: usuario?.usuario ?? null,
    autorizacoes: usuario?.autorizacoes ?? [],
    /** Autorizações do agregado (ex.: `autorizacoesDe<IAgregadoAutorizacoes>('agregado')`). */
    autorizacoesDe: <T extends IAgregadoAutorizacoes = IAgregadoAutorizacoes>(agregado: string) =>
      usuario?.[agregado] as T | undefined,
  };
}

/** Loader das rotas protegidas: sem sessão válida, vai para o login e volta depois. */
export async function exigirAutenticacao({ request }: LoaderFunctionArgs) {
  const usuario = await clienteConsultas.ensureQueryData(consultaAutenticacao);
  if (!usuario) {
    const { pathname, search } = new URL(request.url);
    throw redirect(`/login?retorno=${encodeURIComponent(pathname + search)}`);
  }
  return null;
}
