package com.cesar.tgchub.tcghub.infraestrutura.adm.pedido;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.jspecify.annotations.Nullable;

import com.cesar.tgchub.tcghub.dominio.adm.carteira.CarteiraVendedor;
import com.cesar.tgchub.tcghub.dominio.adm.carteira.CodigoCarteira;

import dev.sauloaraujo.d5.framework.infraestrutura.IAgregadoJpa;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "CVD_CARTEIRA_VENDEDOR")
public class CarteiraVendedorJpa implements IAgregadoJpa<CarteiraVendedor> {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "CVD_ID", updatable = false)
	private @Nullable Long identificador;

	@Column(name = "CVD_CODIGO", nullable = false, unique = true, updatable = false, length = CodigoCarteira.TAMANHO)
	@NotNull
	private String codigo;

	@Column(name = "CVD_SALDO", nullable = false, precision = 12, scale = 2)
	@NotNull
	private BigDecimal saldo;

	@OneToMany(mappedBy = "carteira", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
	@OrderBy("indice ASC")
	private List<LancamentoCarteiraJpa> lancamentos = new ArrayList<>();

	protected CarteiraVendedorJpa() {
	}

	public CarteiraVendedorJpa(CarteiraVendedor carteira) {
		this.codigo = carteira.getCodigo().toString();
		this.saldo = carteira.getSaldo();
		atualizar(carteira);
	}

	/** Copia o saldo; os lançamentos são só de acréscimo. */
	public void atualizar(CarteiraVendedor carteira) {
		saldo = carteira.getSaldo();
		var novos = carteira.getLancamentos();
		for (int i = lancamentos.size(); i < novos.size(); i++) {
			lancamentos.add(new LancamentoCarteiraJpa(this, i, novos.get(i)));
		}
	}

	public @Nullable Long getIdentificador() {
		return identificador;
	}

	public String getCodigo() {
		return codigo;
	}

	public BigDecimal getSaldo() {
		return saldo;
	}

	public List<LancamentoCarteiraJpa> getLancamentos() {
		return lancamentos;
	}
}
