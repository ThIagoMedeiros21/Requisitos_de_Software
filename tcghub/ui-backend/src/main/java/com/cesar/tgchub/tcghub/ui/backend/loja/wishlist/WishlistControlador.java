package com.cesar.tgchub.tcghub.ui.backend.loja.wishlist;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.cesar.tgchub.tcghub.aplicacao.loja.wishlist.WishlistAplicacaoServico;
import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.ColecaoPessoalServico;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.spi.ICatalogoCartaConsulta;
import com.cesar.tgchub.tcghub.dominio.comunidade.perfil.CartaIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.wishlist.ItemWishlistIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.wishlist.NotificacaoWishlistIdentificador;
import com.cesar.tgchub.tcghub.ui.backend.adm.aviseme.AviseMeWishlistIntegracao;
import com.cesar.tgchub.tcghub.ui.backend.comunidade.colecaopessoal.ColecaoPessoalControlador.AvisoPosseColecaoRecurso;
import com.cesar.tgchub.tcghub.ui.backend.loja.wishlist.WishlistRecursos.AlertaWishlistRecurso;
import com.cesar.tgchub.tcghub.ui.backend.loja.wishlist.WishlistRecursos.AlterarItemWishlistRequisicao;
import com.cesar.tgchub.tcghub.ui.backend.loja.wishlist.WishlistRecursos.IncluirItemWishlistRequisicao;
import com.cesar.tgchub.tcghub.ui.backend.loja.wishlist.WishlistRecursos.WishlistVisaoRecurso;

import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.ui.Backend;

@RestController
@RequestMapping(Backend.PREFIXO + "loja/wishlist")
public class WishlistControlador {
	private final ISegurancaServico segurancaServico;
	private final WishlistAplicacaoServico wishlistAplicacaoServico;
	private final ColecaoPessoalServico colecaoPessoalServico;
	private final ICatalogoCartaConsulta catalogoCartaConsulta;
	/** Ponte da T4 (Thiago): o alerta de reposição do item também inscreve e cancela no Avise-me. */
	private final AviseMeWishlistIntegracao aviseMeWishlist;

	public WishlistControlador(ISegurancaServico segurancaServico, WishlistAplicacaoServico wishlistAplicacaoServico,
			ColecaoPessoalServico colecaoPessoalServico, ICatalogoCartaConsulta catalogoCartaConsulta,
			AviseMeWishlistIntegracao aviseMeWishlist) {
		this.segurancaServico = Objects.requireNonNull(segurancaServico);
		this.wishlistAplicacaoServico = Objects.requireNonNull(wishlistAplicacaoServico);
		this.colecaoPessoalServico = Objects.requireNonNull(colecaoPessoalServico);
		this.catalogoCartaConsulta = Objects.requireNonNull(catalogoCartaConsulta);
		this.aviseMeWishlist = Objects.requireNonNull(aviseMeWishlist);
	}

	@GetMapping
	public WishlistVisaoRecurso consultar() {
		return WishlistRecursos.paraVisaoRecurso(wishlistAplicacaoServico.consultarVisaoProprietario(),
				catalogoCartaConsulta);
	}

	@GetMapping("posse/{cartaId}")
	public AvisoPosseColecaoRecurso consultarPosse(@PathVariable String cartaId) {
		Objects.requireNonNull(cartaId);
		var solicitante = new UsuarioIdentificador(segurancaServico.getUsuario());
		var cartaBruta = cartaId.trim();
		Validate.notBlank(cartaBruta, "O identificador da carta é obrigatório");
		var aviso = colecaoPessoalServico.consultarAvisoPosseWishlist(solicitante, new CartaIdentificador(cartaBruta));
		return new AvisoPosseColecaoRecurso(aviso.getCarta().toString(), aviso.getQuantidadePossuida(),
				aviso.isPossuiExemplares(), aviso.getMensagem().orElse(null));
	}

	@PostMapping("itens/incluir")
	public WishlistVisaoRecurso incluirItem(@RequestBody IncluirItemWishlistRequisicao requisicao) {
		Objects.requireNonNull(requisicao);
		var cartaIdBruto = Objects.requireNonNullElse(requisicao.cartaId(), "").trim();
		Validate.notBlank(cartaIdBruto, "A carta é obrigatória");
		var condicaoBruta = Objects.requireNonNullElse(requisicao.condicaoDesejada(), "").trim();
		Validate.notBlank(condicaoBruta, "A condição desejada é obrigatória");

		var visao = wishlistAplicacaoServico.incluirItem(new CartaIdentificador(cartaIdBruto), condicaoBruta,
				requisicao.quantidadeDesejada(), Optional.ofNullable(requisicao.precoAlvo()),
				requisicao.isAlertaPrecoAtivo(), requisicao.isAlertaEstoqueAtivo());
		aviseMeWishlist.itemIncluido(cartaIdBruto, condicaoBruta, requisicao.isAlertaEstoqueAtivo());
		return WishlistRecursos.paraVisaoRecurso(visao, catalogoCartaConsulta);
	}

	@PostMapping("itens/{itemId}/alterar")
	public WishlistVisaoRecurso alterarItemPost(@PathVariable String itemId,
			@RequestBody AlterarItemWishlistRequisicao requisicao) {
		return alterarItemInterno(itemId, requisicao);
	}

	@PutMapping("itens/{itemId}")
	public WishlistVisaoRecurso alterarItemPut(@PathVariable String itemId,
			@RequestBody AlterarItemWishlistRequisicao requisicao) {
		return alterarItemInterno(itemId, requisicao);
	}

	@PostMapping("itens/{itemId}/excluir")
	public WishlistVisaoRecurso excluirItemPost(@PathVariable String itemId) {
		return excluirItemInterno(itemId);
	}

	@DeleteMapping("itens/{itemId}")
	public WishlistVisaoRecurso excluirItemDelete(@PathVariable String itemId) {
		return excluirItemInterno(itemId);
	}

	@PostMapping("compartilhamento/habilitar")
	public WishlistVisaoRecurso habilitarCompartilhamento() {
		return WishlistRecursos.paraVisaoRecurso(wishlistAplicacaoServico.habilitarCompartilhamento(),
				catalogoCartaConsulta);
	}

	@PostMapping("compartilhamento/rotacionar")
	public WishlistVisaoRecurso rotacionarToken() {
		return WishlistRecursos.paraVisaoRecurso(wishlistAplicacaoServico.rotacionarToken(), catalogoCartaConsulta);
	}

	@PostMapping("compartilhamento/desabilitar")
	public WishlistVisaoRecurso desabilitarCompartilhamento() {
		return WishlistRecursos.paraVisaoRecurso(wishlistAplicacaoServico.desabilitarCompartilhamento(),
				catalogoCartaConsulta);
	}

	@GetMapping("alertas")
	public List<AlertaWishlistRecurso> listarAlertas() {
		var visao = wishlistAplicacaoServico.consultarVisaoProprietario();
		return visao.getItens().stream()
				.flatMap(item -> {
					var nomeCarta = WishlistRecursos.resolverNomeCarta(item.getCartaId(), catalogoCartaConsulta);
					return item.getNotificacoes().stream()
							.map(n -> new AlertaWishlistRecurso(n.getNotificacaoId(), item.getItemWishlistId(),
									item.getCartaId(), nomeCarta, item.getCondicaoDesejada(), n.getTipo(),
									n.getMensagem(), n.getCriadoEm(), n.getLidaEm()));
				})
				.sorted(Comparator.comparing(AlertaWishlistRecurso::criadoEm).reversed())
				.toList();
	}

	@PostMapping("alertas/verificar")
	public WishlistVisaoRecurso verificarAlertas() {
		return WishlistRecursos.paraVisaoRecurso(wishlistAplicacaoServico.verificarAlertas(), catalogoCartaConsulta);
	}

	@PostMapping("alertas/{notificacaoId}/ler")
	public WishlistVisaoRecurso marcarNotificacaoComoLida(@PathVariable String notificacaoId) {
		Objects.requireNonNull(notificacaoId);
		var visao = wishlistAplicacaoServico
				.marcarNotificacaoComoLida(new NotificacaoWishlistIdentificador(notificacaoId.trim()));
		return WishlistRecursos.paraVisaoRecurso(visao, catalogoCartaConsulta);
	}

	private WishlistVisaoRecurso alterarItemInterno(String itemId, AlterarItemWishlistRequisicao requisicao) {
		Objects.requireNonNull(itemId);
		Objects.requireNonNull(requisicao);
		var antes = AviseMeWishlistIntegracao.item(wishlistAplicacaoServico.consultarVisaoProprietario(), itemId);
		var visao = wishlistAplicacaoServico.editarItem(new ItemWishlistIdentificador(itemId.trim()),
				requisicao.quantidadeDesejada(), Optional.ofNullable(requisicao.precoAlvo()),
				requisicao.isAlertaPrecoAtivo(), requisicao.isAlertaEstoqueAtivo());
		aviseMeWishlist.itemAlterado(antes, AviseMeWishlistIntegracao.item(visao, itemId));
		return WishlistRecursos.paraVisaoRecurso(visao, catalogoCartaConsulta);
	}

	private WishlistVisaoRecurso excluirItemInterno(String itemId) {
		Objects.requireNonNull(itemId);
		var antes = AviseMeWishlistIntegracao.item(wishlistAplicacaoServico.consultarVisaoProprietario(), itemId);
		var visao = wishlistAplicacaoServico.removerItem(new ItemWishlistIdentificador(itemId.trim()));
		aviseMeWishlist.itemExcluido(antes);
		return WishlistRecursos.paraVisaoRecurso(visao, catalogoCartaConsulta);
	}
}
