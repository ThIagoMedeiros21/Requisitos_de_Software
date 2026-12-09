package com.cesar.tgchub.tcghub.infraestrutura.adm.aviseme;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

import com.cesar.tgchub.tcghub.dominio.IUsuarioContaRepositorio;
import com.cesar.tgchub.tcghub.dominio.adm.aviseme.spi.IAvisoReposicaoRepositorio;
import com.cesar.tgchub.tcghub.dominio.adm.aviseme.spi.ICaixaSaidaEmail;
import com.cesar.tgchub.tcghub.dominio.adm.aviseme.spi.ICaixaSaidaPush;
import com.cesar.tgchub.tcghub.dominio.adm.aviseme.spi.IContatoClienteConsulta;
import com.cesar.tgchub.tcghub.dominio.adm.aviseme.spi.IInteresseReposicaoConsulta;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.spi.IProdutoLojaRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.wishlist.spi.IWishlistRepositorio;
import com.cesar.tgchub.tcghub.dominio.adm.aviseme.spi.ILoteDisparoRepositorio;
import com.cesar.tgchub.tcghub.dominio.adm.aviseme.spi.INotificacaoRepositorio;
import com.cesar.tgchub.tcghub.infraestrutura.adm.catalogo.IProdutoCatalogoRepositorioJpa;

/** Implementações de infraestrutura das SPIs do Avise-me (F005). */
@Configuration
public class AviseMeInfraConfiguracao {
	@Bean
	IAvisoReposicaoRepositorio avisoReposicaoRepositorio(IAvisoReposicaoRepositorioJpa repositorioJpa,
			IProdutoCatalogoRepositorioJpa produtoRepositorioJpa, PlatformTransactionManager transactionManager) {
		return new AvisoReposicaoRepositorio(repositorioJpa, produtoRepositorioJpa, transactionManager);
	}

	@Bean
	ILoteDisparoRepositorio loteDisparoRepositorio(ILoteDisparoRepositorioJpa repositorioJpa,
			PlatformTransactionManager transactionManager) {
		return new LoteDisparoRepositorio(repositorioJpa, transactionManager);
	}

	@Bean
	INotificacaoRepositorio notificacaoRepositorio(INotificacaoRepositorioJpa repositorioJpa,
			ILoteDisparoRepositorioJpa loteRepositorioJpa, PlatformTransactionManager transactionManager) {
		return new NotificacaoRepositorio(repositorioJpa, loteRepositorioJpa, transactionManager);
	}

	@Bean
	IContatoClienteConsulta contatoClienteConsulta(IUsuarioContaRepositorio contaRepositorio) {
		return new ContatoClienteConsultaInfra(contaRepositorio);
	}

	@Bean
	IInteresseReposicaoConsulta interesseReposicaoConsulta(IWishlistRepositorio wishlistRepositorio,
			IProdutoLojaRepositorio produtoLojaRepositorio) {
		return new InteresseReposicaoWishlistInfra(wishlistRepositorio, produtoLojaRepositorio);
	}

	@Bean
	ICaixaSaidaEmail caixaSaidaEmail() {
		return new CaixaSaidaEmailInfra();
	}

	@Bean
	ICaixaSaidaPush caixaSaidaPush() {
		return new CaixaSaidaPushInfra();
	}
}
