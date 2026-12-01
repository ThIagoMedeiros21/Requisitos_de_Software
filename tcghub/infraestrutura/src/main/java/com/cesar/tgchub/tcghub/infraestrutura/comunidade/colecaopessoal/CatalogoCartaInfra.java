package com.cesar.tgchub.tcghub.infraestrutura.comunidade.colecaopessoal;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import com.cesar.tgchub.tcghub.dominio.adm.colecao.ColecaoIdentificador;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.ColecaoCatalogoResumo;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.spi.ICatalogoCartaConsulta;
import com.cesar.tgchub.tcghub.dominio.comunidade.perfil.CartaColecaoResumo;
import com.cesar.tgchub.tcghub.dominio.comunidade.perfil.CartaIdentificador;

public class CatalogoCartaInfra implements ICatalogoCartaConsulta {
	private static final String BASE_IMG = "https://optcgapi.com/media/static/Card_Images/";

	private static final List<CartaColecaoResumo> CATALOGO = List.of(
			new CartaColecaoResumo(new CartaIdentificador("OP01-001"), "OP01-001", "Roronoa Zoro", "OP-01",
					"Romance Dawn", "L", "OP-01 · Near Mint", "Red", "Leader", "0", "5000",
					"Straw Hat Crew Supernovas", 0, "Slash", new BigDecimal("68.90"), new BigDecimal("62.00"),
					"OP01-001", Optional.of(BASE_IMG + "OP01-001.jpg")),
			new CartaColecaoResumo(new CartaIdentificador("OP01-016"), "OP01-016", "Nami", "OP-01", "Romance Dawn",
					"R", "OP-01 · Near Mint", "Red", "Character", "1", "2000", "Straw Hat Crew", 1000, "Special",
					new BigDecimal("18.50"), new BigDecimal("15.90"), "OP01-016",
					Optional.of(BASE_IMG + "OP01-016.jpg")),
			new CartaColecaoResumo(new CartaIdentificador("OP01-006"), "OP01-006", "Otama", "OP-01", "Romance Dawn",
					"UC", "OP-01 · Near Mint", "Red", "Character", "1", "0", "Land of Wano", 2000, "Special",
					new BigDecimal("9.90"), new BigDecimal("8.00"), "OP01-006",
					Optional.of(BASE_IMG + "OP01-006.jpg")),
			new CartaColecaoResumo(new CartaIdentificador("OP01-025"), "OP01-025", "Roronoa Zoro (Rush)", "OP-01",
					"Romance Dawn", "SR", "OP-01 · Near Mint", "Red", "Character", "3", "5000",
					"Straw Hat Crew Supernovas", 0, "Slash", new BigDecimal("54.00"), new BigDecimal("48.50"),
					"OP01-025", Optional.of(BASE_IMG + "OP01-025.jpg")),
			new CartaColecaoResumo(new CartaIdentificador("OP01-047"), "OP01-047", "Trafalgar Law", "OP-01",
					"Romance Dawn", "SR", "OP-01 · Near Mint", "Green", "Character", "5", "6000",
					"Supernovas Heart Pirates", 0, "Slash", new BigDecimal("42.00"), new BigDecimal("38.00"),
					"OP01-047", Optional.of(BASE_IMG + "OP01-047.jpg")),
			new CartaColecaoResumo(new CartaIdentificador("OP01-120"), "OP01-120", "Shanks", "OP-01", "Romance Dawn",
					"SEC", "OP-01 · Near Mint", "Red", "Character", "9", "10000",
					"Four Emperors Red-Haired Pirates", 0, "Slash", new BigDecimal("320.00"),
					new BigDecimal("295.00"), "OP01-120", Optional.of(BASE_IMG + "OP01-120.jpg")),
			new CartaColecaoResumo(new CartaIdentificador("OP05-119"), "OP05-119", "Monkey.D.Luffy Manga", "OP-05",
					"Awakening of the New Era", "SEC", "OP-05 · Near Mint", "Purple", "Character", "10", "12000",
					"Four Emperors Straw Hat Crew", 0, "Strike", new BigDecimal("490.00"), new BigDecimal("450.00"),
					"OP05-119_p1", Optional.of(BASE_IMG + "OP05-119_p1.jpg")),
			new CartaColecaoResumo(new CartaIdentificador("OP02-013"), "OP02-013", "Portgas.D.Ace", "OP-02",
					"Paramount War", "SR", "OP-02 · Near Mint", "Red", "Character", "7", "7000",
					"Whitebeard Pirates", 0, "Special", new BigDecimal("75.00"), new BigDecimal("69.00"),
					"OP02-013", Optional.of(BASE_IMG + "OP02-013.jpg")),
			new CartaColecaoResumo(new CartaIdentificador("OP03-123"), "OP03-123", "Charlotte Katakuri", "OP-03",
					"Pillars of Strength", "SEC", "OP-03 · Near Mint", "Yellow", "Character", "8", "8000",
					"Big Mom Pirates", 0, "Strike", new BigDecimal("110.00"), new BigDecimal("98.00"),
					"OP03-123", Optional.of(BASE_IMG + "OP03-123.jpg")),
			new CartaColecaoResumo(new CartaIdentificador("OP01-003"), "OP01-003", "Monkey.D.Luffy", "OP-01",
					"Romance Dawn", "L", "OP-01 · Near Mint", "Red", "Leader", "0", "5000",
					"Supernovas Straw Hat Crew", 0, "Strike", new BigDecimal("140.00"), new BigDecimal("125.00"),
					"OP01-003", Optional.of(BASE_IMG + "OP01-003.jpg")),
			new CartaColecaoResumo(new CartaIdentificador("OP07-038"), "OP07-038", "Boa Hancock", "OP-07",
					"500 Years in the Future", "L", "OP-07 · Near Mint", "Blue", "Leader", "0", "5000",
					"The Seven Warlords of the Sea Kuja Pirates", 0, "Special", new BigDecimal("95.00"),
					new BigDecimal("85.00"), "OP07-038", Optional.of(BASE_IMG + "OP07-038.jpg")),
			new CartaColecaoResumo(new CartaIdentificador("OP01-013"), "OP01-013", "Sanji", "OP-01", "Romance Dawn",
					"R", "OP-01 · Near Mint", "Red", "Character", "2", "3000", "Straw Hat Crew", 2000, "Strike",
					new BigDecimal("12.00"), new BigDecimal("10.20"), "OP01-013",
					Optional.of(BASE_IMG + "OP01-013.jpg")),
			new CartaColecaoResumo(new CartaIdentificador("OP01-015"), "OP01-015", "Tony Tony.Chopper", "OP-01",
					"Romance Dawn", "UC", "OP-01 · Near Mint", "Red", "Character", "3", "4000",
					"Animal / Straw Hat Crew", 1000, "Strike", new BigDecimal("4.20"), new BigDecimal("3.50"),
					"OP01-015", Optional.of(BASE_IMG + "OP01-015.jpg")),
			new CartaColecaoResumo(new CartaIdentificador("OP01-121"), "OP01-121", "Yamato", "OP-01",
					"Romance Dawn", "SEC", "OP-01 · Near Mint", "Green", "Character", "5", "5000",
					"Land of Wano", 1000, "Strike", new BigDecimal("165.00"), new BigDecimal("148.00"),
					"OP01-121", Optional.of(BASE_IMG + "OP01-121.jpg")),
			new CartaColecaoResumo(new CartaIdentificador("OP01-017"), "OP01-017", "Nico Robin", "OP-01",
					"Romance Dawn", "R", "OP-01 · Near Mint", "Red", "Character", "3", "4000",
					"Straw Hat Crew", 1000, "Strike", new BigDecimal("24.90"), new BigDecimal("21.00"),
					"OP01-017", Optional.of(BASE_IMG + "OP01-017.jpg")),
			new CartaColecaoResumo(new CartaIdentificador("OP02-120"), "OP02-120", "Uta", "OP-02",
					"Paramount War", "SEC", "OP-02 · Near Mint", "Purple", "Character", "8", "8000",
					"FILM", 0, "Special", new BigDecimal("135.00"), new BigDecimal("120.00"),
					"OP02-120", Optional.of(BASE_IMG + "OP02-120.jpg")));

	@Override
	public List<CartaColecaoResumo> listarCatalogoCartas() {
		return CATALOGO;
	}

	@Override
	public Optional<CartaColecaoResumo> buscarCartaPorIdentificador(CartaIdentificador carta) {
		Objects.requireNonNull(carta, "A carta é obrigatória");
		return CATALOGO.stream().filter(item -> item.getCarta().equals(carta)).findFirst();
	}

	@Override
	public int contarCartasCatalogadasPorColecao(ColecaoIdentificador colecao) {
		Objects.requireNonNull(colecao, "A coleção é obrigatória");
		var codigo = colecao.toString();
		return (int) CATALOGO.stream().filter(item -> item.getColecao().equalsIgnoreCase(codigo)).count();
	}

	@Override
	public List<ColecaoCatalogoResumo> listarColecoesCatalogadas() {
		Map<String, List<CartaColecaoResumo>> agrupadas = new LinkedHashMap<>();
		for (var carta : CATALOGO) {
			agrupadas.computeIfAbsent(carta.getColecao().toUpperCase(Locale.ROOT), ignored -> new ArrayList<>())
					.add(carta);
		}
		var resumos = new ArrayList<ColecaoCatalogoResumo>(agrupadas.size());
		for (var entrada : agrupadas.values()) {
			var primeira = entrada.getFirst();
			resumos.add(new ColecaoCatalogoResumo(new ColecaoIdentificador(primeira.getColecao()),
					primeira.getNomeColecao(), entrada.size()));
		}
		return List.copyOf(resumos);
	}
}
