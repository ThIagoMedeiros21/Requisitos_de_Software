package com.cesar.tgchub.tcghub.infraestrutura.adm.abertura;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.jspecify.annotations.Nullable;

import com.cesar.tgchub.tcghub.dominio.adm.abertura.AberturaCatalogoExterno;
import com.cesar.tgchub.tcghub.dominio.adm.abertura.AnimeThemesCatalogoProxy;
import com.cesar.tgchub.tcghub.dominio.adm.abertura.spi.IAnimeThemesConsulta;

public class AnimeThemesConsultaInfra implements IAnimeThemesConsulta {
	private static final URI ENDPOINT_ONE_PIECE = URI.create(
			"https://api.animethemes.moe/anime/one_piece?include=animethemes.song.artists,animethemes.animethemeentries.videos");
	private static final Duration TIMEOUT = Duration.ofSeconds(4);

	private final HttpClient httpClient;

	public AnimeThemesConsultaInfra() {
		this.httpClient = HttpClient.newBuilder().connectTimeout(TIMEOUT).build();
	}

	@Override
	public List<AberturaCatalogoExterno> listarAberturasOnePiece() {
		var fallbackPorNumero = new LinkedHashMap<Integer, AberturaCatalogoExterno>();
		for (var item : AnimeThemesCatalogoProxy.catalogoCanonicoFallback()) {
			fallbackPorNumero.put(item.getNumero(), item);
		}

		try {
			var request = HttpRequest.newBuilder(ENDPOINT_ONE_PIECE).timeout(TIMEOUT)
					.header("Accept", "application/json")
					.header("User-Agent", "TCGHub/1.0 (https://tcghub.local)").GET().build();
			var response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
			if (response.statusCode() < 200 || response.statusCode() >= 300) {
				return AnimeThemesCatalogoProxy.catalogoCanonicoFallback();
			}

			var raiz = asMap(new MiniJsonParser(response.body()).parseValue());
			var anime = asMap(raiz != null ? raiz.get("anime") : null);
			var temas = asList(anime != null ? anime.get("animethemes") : null);
			if (temas == null) {
				return AnimeThemesCatalogoProxy.catalogoCanonicoFallback();
			}

			Map<Integer, AberturaCatalogoExterno> encontrados = new LinkedHashMap<>();
			for (Object temaObj : temas) {
				var tema = asMap(temaObj);
				if (tema == null || !"OP".equalsIgnoreCase(asString(tema.get("type")))) {
					continue;
				}
				int numero = asInt(tema.get("sequence"));
				if (numero <= 0) {
					continue;
				}
				var fallback = fallbackPorNumero.get(numero);
				var song = asMap(tema.get("song"));
				var entries = asList(tema.get("animethemeentries"));

				var nome = textoOuPadrao(song != null ? asString(song.get("title")) : "",
						fallback != null ? fallback.getNome() : "Opening " + numero);
				var artista = extrairArtista(song != null ? asList(song.get("artists")) : null,
						fallback != null ? fallback.getArtista() : "One Piece");
				var episodios = extrairEpisodios(entries, fallback != null ? fallback.getEpisodios() : "1+");
				var video = extrairVideo(entries,
						fallback != null ? fallback.getVideo()
								: "https://v.animethemes.moe/OnePiece-OP" + numero + ".webm");
				var imagem = fallback != null ? fallback.getImagem()
						: "https://s4.anilist.co/file/anilistcdn/media/anime/cover/large/bx21-YCDoj1EkAxFn.jpg";

				encontrados.putIfAbsent(numero, new AberturaCatalogoExterno(numero, nome, artista, episodios, imagem,
						video, AberturaCatalogoExterno.ORIGEM_API));
			}

			if (encontrados.isEmpty()) {
				return AnimeThemesCatalogoProxy.catalogoCanonicoFallback();
			}
			for (var entry : fallbackPorNumero.entrySet()) {
				encontrados.putIfAbsent(entry.getKey(), entry.getValue());
			}
			return encontrados.values().stream()
					.sorted(Comparator.comparingInt(AberturaCatalogoExterno::getNumero)).toList();
		} catch (Exception excecao) {
			return AnimeThemesCatalogoProxy.catalogoCanonicoFallback();
		}
	}

	private static String extrairArtista(@Nullable List<@Nullable Object> artists, String padrao) {
		if (artists == null || artists.isEmpty()) {
			return padrao;
		}
		List<String> nomes = new ArrayList<>();
		for (Object artistObj : artists) {
			var artist = asMap(artistObj);
			if (artist != null) {
				var nome = asString(artist.get("name")).trim();
				if (!nome.isEmpty()) {
					nomes.add(nome);
				}
			}
		}
		return nomes.isEmpty() ? padrao : String.join(" & ", nomes);
	}

	private static String extrairEpisodios(@Nullable List<@Nullable Object> entries, String padrao) {
		if (entries == null) {
			return padrao;
		}
		for (Object entryObj : entries) {
			var entry = asMap(entryObj);
			if (entry != null) {
				var ep = asString(entry.get("episodes")).trim();
				if (!ep.isEmpty()) {
					return ep.replace("-", " a ");
				}
			}
		}
		return padrao;
	}

	private static String extrairVideo(@Nullable List<@Nullable Object> entries, String padrao) {
		if (entries == null) {
			return padrao;
		}
		for (Object entryObj : entries) {
			var entry = asMap(entryObj);
			var videos = asList(entry != null ? entry.get("videos") : null);
			if (videos != null) {
				for (Object videoObj : videos) {
					var video = asMap(videoObj);
					if (video != null) {
						var link = asString(video.get("link")).trim();
						if (!link.isEmpty()) {
							return link;
						}
					}
				}
			}
		}
		return padrao;
	}

	private static String textoOuPadrao(String valor, String padrao) {
		var limpo = valor.trim();
		return limpo.isEmpty() ? padrao : limpo;
	}

	@SuppressWarnings("unchecked")
	private static @Nullable Map<String, @Nullable Object> asMap(@Nullable Object obj) {
		return obj instanceof Map<?, ?> m ? (Map<String, @Nullable Object>) m : null;
	}

	@SuppressWarnings("unchecked")
	private static @Nullable List<@Nullable Object> asList(@Nullable Object obj) {
		return obj instanceof List<?> l ? (List<@Nullable Object>) l : null;
	}

	private static String asString(@Nullable Object obj) {
		return obj instanceof String s ? s : "";
	}

	private static int asInt(@Nullable Object obj) {
		return obj instanceof Number n ? n.intValue() : 0;
	}

	private static final class MiniJsonParser {
		private final String json;
		private int pos;

		MiniJsonParser(String json) {
			this.json = json;
		}

		@Nullable
		Object parseValue() {
			skipWhitespace();
			if (pos >= json.length()) {
				return null;
			}
			char c = json.charAt(pos);
			return switch (c) {
			case '{' -> parseObject();
			case '[' -> parseArray();
			case '"' -> parseString();
			case 't' -> {
				pos += 4;
				yield Boolean.TRUE;
			}
			case 'f' -> {
				pos += 5;
				yield Boolean.FALSE;
			}
			case 'n' -> {
				pos += 4;
				yield null;
			}
			default -> parseNumber();
			};
		}

		private Map<String, @Nullable Object> parseObject() {
			Map<String, @Nullable Object> map = new LinkedHashMap<>();
			pos++; // '{'
			skipWhitespace();
			if (pos < json.length() && json.charAt(pos) == '}') {
				pos++;
				return map;
			}
			while (pos < json.length()) {
				skipWhitespace();
				String key = parseString();
				skipWhitespace();
				pos++; // ':'
				Object val = parseValue();
				map.put(key, val);
				skipWhitespace();
				if (pos < json.length() && json.charAt(pos) == ',') {
					pos++;
				} else {
					if (pos < json.length() && json.charAt(pos) == '}') {
						pos++;
					}
					break;
				}
			}
			return map;
		}

		private List<@Nullable Object> parseArray() {
			List<@Nullable Object> list = new ArrayList<>();
			pos++; // '['
			skipWhitespace();
			if (pos < json.length() && json.charAt(pos) == ']') {
				pos++;
				return list;
			}
			while (pos < json.length()) {
				list.add(parseValue());
				skipWhitespace();
				if (pos < json.length() && json.charAt(pos) == ',') {
					pos++;
				} else {
					if (pos < json.length() && json.charAt(pos) == ']') {
						pos++;
					}
					break;
				}
			}
			return list;
		}

		private String parseString() {
			StringBuilder sb = new StringBuilder();
			pos++; // '"'
			while (pos < json.length()) {
				char c = json.charAt(pos++);
				if (c == '"') {
					break;
				}
				if (c == '\\' && pos < json.length()) {
					char esc = json.charAt(pos++);
					switch (esc) {
					case '"', '\\', '/' -> sb.append(esc);
					case 'n' -> sb.append('\n');
					case 'r' -> sb.append('\r');
					case 't' -> sb.append('\t');
					case 'u' -> {
						if (pos + 4 <= json.length()) {
							sb.append((char) Integer.parseInt(json.substring(pos, pos + 4), 16));
							pos += 4;
						}
					}
					default -> sb.append(esc);
					}
				} else {
					sb.append(c);
				}
			}
			return sb.toString();
		}

		private Number parseNumber() {
			int start = pos;
			while (pos < json.length()) {
				char c = json.charAt(pos);
				if ((c >= '0' && c <= '9') || c == '-' || c == '+' || c == '.' || c == 'e' || c == 'E') {
					pos++;
				} else {
					break;
				}
			}
			String raw = json.substring(start, pos);
			return (raw.contains(".") || raw.contains("e") || raw.contains("E")) ? Double.valueOf(raw)
					: Long.valueOf(raw);
		}

		private void skipWhitespace() {
			while (pos < json.length() && Character.isWhitespace(json.charAt(pos))) {
				pos++;
			}
		}
	}
}
