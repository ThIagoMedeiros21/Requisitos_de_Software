package com.cesar.tgchub.tcghub.ui.backend.seguranca;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.regex.Pattern;

import org.apache.commons.lang3.Validate;
import org.jspecify.annotations.Nullable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.cesar.tgchub.tcghub.dominio.Autorizacao;
import com.cesar.tgchub.tcghub.dominio.IUsuarioContaRepositorio;
import com.cesar.tgchub.tcghub.dominio.UsuarioConta;
import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.adm.abertura.AberturaServico;
import com.cesar.tgchub.tcghub.dominio.adm.aviseme.AviseMeServico;
import com.cesar.tgchub.tcghub.dominio.adm.aviseme.ReposicaoAvisoServico;
import com.cesar.tgchub.tcghub.dominio.adm.dashboard.DashboardVendasServico;
import com.cesar.tgchub.tcghub.dominio.adm.pedido.PedidoAdmServico;
import com.cesar.tgchub.tcghub.dominio.adm.produto.ProdutoServico;
import com.cesar.tgchub.tcghub.dominio.comunidade.aberturapreferida.AberturaPreferidaServico;
import com.cesar.tgchub.tcghub.dominio.comunidade.amizade.AmizadeServico;
import com.cesar.tgchub.tcghub.dominio.comunidade.avaliacaoproduto.AvaliacaoProdutoServico;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.ColecaoPessoalServico;
import com.cesar.tgchub.tcghub.dominio.comunidade.deckfavorito.DeckFavoritoServico;
import com.cesar.tgchub.tcghub.dominio.comunidade.perfil.Apelido;
import com.cesar.tgchub.tcghub.dominio.comunidade.perfil.PerfilComunitario;
import com.cesar.tgchub.tcghub.dominio.comunidade.perfil.PerfilComunitarioServico;
import com.cesar.tgchub.tcghub.dominio.comunidade.perfil.spi.IPerfilComunitarioRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.carrinho.CarrinhoServico;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.CatalogoLojaServico;
import com.cesar.tgchub.tcghub.dominio.loja.compra.CompraServico;
import com.cesar.tgchub.tcghub.dominio.loja.endereco.EnderecoClienteServico;
import com.cesar.tgchub.tcghub.dominio.loja.estoque.DisponibilidadeProdutoServico;
import com.cesar.tgchub.tcghub.dominio.loja.recomendacao.PreferenciasUsuarioServico;
import com.cesar.tgchub.tcghub.dominio.loja.recomendacao.RecomendacaoServico;
import com.cesar.tgchub.tcghub.dominio.loja.wishlist.WishlistServico;

import dev.sauloaraujo.d5.framework.dominio.AgregadoExistenteExcecao;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.ui.Backend;
import dev.sauloaraujo.d5.framework.ui.seguranca.AutenticacaoControladorAbstrato;

@RestController
@RequestMapping(Backend.PREFIXO + "autenticacao")
public class AutenticacaoControlador extends AutenticacaoControladorAbstrato {
	private static final Pattern PADRAO_USUARIO = Pattern.compile("^[a-zA-Z0-9._-]{3,50}$");
	private static final Pattern PADRAO_EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
	private static final String DESCRICAO_PADRAO = "Colecionador de One Piece TCG no TCGHub.";
	private static final String PREFERENCIAS_PADRAO = "Trocas e negociações na comunidade TCGHub";

	private final PerfilComunitarioServico perfilComunitarioServico;
	private final AmizadeServico amizadeServico;
	private final DeckFavoritoServico deckFavoritoServico;
	private final AberturaServico aberturaServico;
	private final AberturaPreferidaServico aberturaPreferidaServico;
	private final AvaliacaoProdutoServico avaliacaoProdutoServico;
	private final ColecaoPessoalServico colecaoPessoalServico;
	private final CatalogoLojaServico catalogoLojaServico;
	private final DisponibilidadeProdutoServico disponibilidadeProdutoServico;
	private final CarrinhoServico carrinhoServico;
	private final EnderecoClienteServico enderecoClienteServico;
	private final CompraServico compraServico;
	private final PreferenciasUsuarioServico preferenciasUsuarioServico;
	private final RecomendacaoServico recomendacaoServico;
	private final WishlistServico wishlistServico;
	private final ProdutoServico produtoServico;
	private final PedidoAdmServico pedidoAdmServico;
	private final DashboardVendasServico dashboardVendasServico;
	private final AviseMeServico aviseMeServico;
	private final ReposicaoAvisoServico reposicaoAvisoServico;
	private final IUsuarioContaRepositorio contaRepositorio;
	private final IPerfilComunitarioRepositorio perfilRepositorio;
	private final PasswordEncoder codificadorSenha;

	public AutenticacaoControlador(ISegurancaServico segurancaServico,
			PerfilComunitarioServico perfilComunitarioServico, AmizadeServico amizadeServico,
			DeckFavoritoServico deckFavoritoServico, AberturaServico aberturaServico,
			AberturaPreferidaServico aberturaPreferidaServico, AvaliacaoProdutoServico avaliacaoProdutoServico,
			ColecaoPessoalServico colecaoPessoalServico, CatalogoLojaServico catalogoLojaServico,
			DisponibilidadeProdutoServico disponibilidadeProdutoServico, CarrinhoServico carrinhoServico,
			EnderecoClienteServico enderecoClienteServico, CompraServico compraServico,
			PreferenciasUsuarioServico preferenciasUsuarioServico, RecomendacaoServico recomendacaoServico,
			WishlistServico wishlistServico, IUsuarioContaRepositorio contaRepositorio,
			IPerfilComunitarioRepositorio perfilRepositorio, PasswordEncoder codificadorSenha,
			ProdutoServico produtoServico, PedidoAdmServico pedidoAdmServico,
			DashboardVendasServico dashboardVendasServico, AviseMeServico aviseMeServico,
			ReposicaoAvisoServico reposicaoAvisoServico) {
		super(segurancaServico);
		this.perfilComunitarioServico = Objects.requireNonNull(perfilComunitarioServico);
		this.amizadeServico = Objects.requireNonNull(amizadeServico);
		this.deckFavoritoServico = Objects.requireNonNull(deckFavoritoServico);
		this.aberturaServico = Objects.requireNonNull(aberturaServico);
		this.aberturaPreferidaServico = Objects.requireNonNull(aberturaPreferidaServico);
		this.avaliacaoProdutoServico = Objects.requireNonNull(avaliacaoProdutoServico);
		this.colecaoPessoalServico = Objects.requireNonNull(colecaoPessoalServico);
		this.catalogoLojaServico = Objects.requireNonNull(catalogoLojaServico);
		this.disponibilidadeProdutoServico = Objects.requireNonNull(disponibilidadeProdutoServico);
		this.carrinhoServico = Objects.requireNonNull(carrinhoServico);
		this.enderecoClienteServico = Objects.requireNonNull(enderecoClienteServico);
		this.compraServico = Objects.requireNonNull(compraServico);
		this.preferenciasUsuarioServico = Objects.requireNonNull(preferenciasUsuarioServico);
		this.recomendacaoServico = Objects.requireNonNull(recomendacaoServico);
		this.wishlistServico = Objects.requireNonNull(wishlistServico);
		this.contaRepositorio = Objects.requireNonNull(contaRepositorio);
		this.perfilRepositorio = Objects.requireNonNull(perfilRepositorio);
		this.codificadorSenha = Objects.requireNonNull(codificadorSenha);
		this.produtoServico = Objects.requireNonNull(produtoServico);
		this.pedidoAdmServico = Objects.requireNonNull(pedidoAdmServico);
		this.dashboardVendasServico = Objects.requireNonNull(dashboardVendasServico);
		this.aviseMeServico = Objects.requireNonNull(aviseMeServico);
		this.reposicaoAvisoServico = Objects.requireNonNull(reposicaoAvisoServico);
	}

	@Override
	protected AutenticacaoRecurso recurso() {
		var perfilComunitario = perfilComunitarioServico.criarAutorizacoes(Optional.empty());
		var amizade = amizadeServico.criarAutorizacoes(Optional.empty());
		var deckFavorito = deckFavoritoServico.criarAutorizacoes(Optional.empty());
		var abertura = aberturaServico.criarAutorizacoes(Optional.empty());
		var aberturaPreferida = aberturaPreferidaServico.criarAutorizacoes(Optional.empty());
		var avaliacaoProduto = avaliacaoProdutoServico.criarAutorizacoes(Optional.empty());
		var colecaoPessoal = colecaoPessoalServico.criarAutorizacoes(Optional.empty());
		var produtoLoja = catalogoLojaServico.criarAutorizacoes(Optional.empty());
		var disponibilidadeProduto = disponibilidadeProdutoServico.criarAutorizacoes(Optional.empty());
		var carrinho = carrinhoServico.criarAutorizacoes(Optional.empty());
		var enderecoCliente = enderecoClienteServico.criarAutorizacoes(Optional.empty());
		var pedido = compraServico.criarAutorizacoes(Optional.empty());
		var preferenciasUsuario = preferenciasUsuarioServico.criarAutorizacoes(Optional.empty());
		var recomendacao = recomendacaoServico.criarAutorizacoes();
		var wishlist = wishlistServico.criarAutorizacoes(Optional.empty());
		var catalogoAdm = produtoServico.criarAutorizacoes(Optional.empty());
		var pedidoAdm = pedidoAdmServico.criarAutorizacoes(Optional.empty());
		return new AutenticacaoRecurso(segurancaServico.getUsuario(), perfilComunitario, amizade, deckFavorito,
				abertura, aberturaPreferida, avaliacaoProduto, colecaoPessoal, produtoLoja, disponibilidadeProduto,
				carrinho, enderecoCliente, pedido, preferenciasUsuario, recomendacao, wishlist, catalogoAdm,
				pedidoAdm, dashboardVendasServico.criarAutorizacoes(), aviseMeServico.criarAutorizacoes(),
				reposicaoAvisoServico.criarAutorizacoes());
	}

	@PostMapping("cadastro")
	public CadastroContaRecurso cadastrar(@RequestBody CadastroContaRequisicao requisicao) {
		Objects.requireNonNull(requisicao);

		var usuarioBruto = Objects.requireNonNullElse(requisicao.usuario(), "").trim();
		Validate.notBlank(usuarioBruto, "O nome de usuário é obrigatório");
		Validate.isTrue(PADRAO_USUARIO.matcher(usuarioBruto).matches(),
				"O usuário deve ter entre 3 e 50 caracteres (letras, números, ponto, hífen ou sublinhado)");
		var usuarioNormalizado = usuarioBruto.toLowerCase();

		var apelidoBruto = Objects.requireNonNullElse(requisicao.apelido(), "").trim();
		var apelido = new Apelido(apelidoBruto);

		var emailBruto = Objects.requireNonNullElse(requisicao.email(), "").trim().toLowerCase();
		Validate.notBlank(emailBruto, "O e-mail é obrigatório");
		Validate.isTrue(emailBruto.length() <= UsuarioConta.TAMANHO_EMAIL && PADRAO_EMAIL.matcher(emailBruto).matches(),
				"Informe um endereço de e-mail válido");

		var senhaBruta = Objects.requireNonNullElse(requisicao.senha(), "");
		Validate.isTrue(senhaBruta.trim().length() >= 4, "A senha deve ter pelo menos 4 caracteres");

		var usuarioId = new UsuarioIdentificador(usuarioNormalizado);
		if (contaRepositorio.existePorUsuarioIgnoreCase(usuarioNormalizado)
				|| perfilRepositorio.existePorUsuario(usuarioId)) {
			throw new AgregadoExistenteExcecao("O usuário %s já está cadastrado".formatted(usuarioNormalizado));
		}
		if (contaRepositorio.existePorEmailIgnoreCase(emailBruto)) {
			throw new AgregadoExistenteExcecao("O e-mail %s já está cadastrado".formatted(emailBruto));
		}
		if (perfilRepositorio.existePorApelido(apelido, Optional.empty())) {
			throw new AgregadoExistenteExcecao(PerfilComunitarioServico.APELIDO_EXISTENTE_MODELO.formatted(apelido));
		}

		var hash = Objects.requireNonNull(codificadorSenha.encode(senhaBruta));
		contaRepositorio.salvar(new UsuarioConta(usuarioId, emailBruto, hash, Autorizacao.USUARIO, Instant.now()));

		var descricao = Optional.ofNullable(requisicao.descricao()).map(String::trim).filter(v -> !v.isEmpty())
				.orElse(DESCRICAO_PADRAO);
		var perfilCriado = perfilRepositorio.incluir(new PerfilComunitario(Optional.empty(), usuarioId, apelido,
				Optional.ofNullable(requisicao.cidade()), Optional.of(descricao), Optional.empty(),
				Optional.of(PREFERENCIAS_PADRAO), true, List.of()));

		return new CadastroContaRecurso(usuarioNormalizado, apelido.toString(), emailBruto,
				perfilCriado.getIdentificador().orElseThrow().toString());
	}

	public record CadastroContaRequisicao(@Nullable String usuario, @Nullable String apelido, @Nullable String email,
			@Nullable String senha, @Nullable String cidade, @Nullable String descricao) {
	}

	public record CadastroContaRecurso(String usuario, String apelido, String email, String perfilId) {
	}
}
