package br.com.acentuador;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.text.Normalizer;
import java.time.Duration;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Cliente HTTP para consultar o dicio.com.br e obter a grafia
 * correta (com acentos) de palavras em português brasileiro.
 *
 * <p>Funciona via scraping do HTML da página da palavra.
 * Não requer chave de API nem dependências externas.</p>
 *
 * <p>Exemplo de uso:</p>
 * <pre>{@code
 * DicioClient client = new DicioClient();
 * Optional<String> resultado = client.buscar("municipio");
 * // resultado = Optional.of("município")
 * }</pre>
 */
public class DicioClient {

    private final HttpClient httpClient;
    private final int timeoutSeconds;

    private static final Pattern TITLE_PATTERN = Pattern.compile(
            "<h1[^>]*>([^<]+)</h1>",
            Pattern.CASE_INSENSITIVE
    );

    private static final Pattern META_PATTERN = Pattern.compile(
            "<title>\\s*([^\\-<]+?)\\s*[-–]",
            Pattern.CASE_INSENSITIVE
    );

    public DicioClient() {
        this(5);
    }

    /**
     * @param timeoutSeconds timeout em segundos para cada requisição HTTP
     */
    public DicioClient(int timeoutSeconds) {
        this.timeoutSeconds = timeoutSeconds;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(timeoutSeconds))
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();
    }

    /**
     * Consulta o dicio.com.br para obter a grafia com acentos de uma palavra.
     *
     * @param palavraSemAcento a palavra sem acentos (ex: "municipio")
     * @return a palavra com acentos, ou {@code Optional.empty()} se não encontrada
     */
    public Optional<String> buscar(String palavraSemAcento) {
        if (palavraSemAcento == null || palavraSemAcento.isBlank()) {
            return Optional.empty();
        }

        try {
            String slug = toSlug(palavraSemAcento.toLowerCase().trim());
            String url = "https://www.dicio.com.br/" + slug + "/";

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("User-Agent", "Mozilla/5.0 (compatible; AcentuadorPtBr/1.0)")
                    .header("Accept-Language", "pt-BR,pt;q=0.9")
                    .timeout(Duration.ofSeconds(timeoutSeconds))
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(
                    request, HttpResponse.BodyHandlers.ofString()
            );

            if (response.statusCode() != 200) {
                return Optional.empty();
            }

            return extrairPalavra(response.body(), palavraSemAcento);

        } catch (Exception e) {
            return Optional.empty();
        }
    }

    private Optional<String> extrairPalavra(String html, String original) {
        String originalNorm = removerAcentos(original.toLowerCase().trim());

        Matcher matcher = TITLE_PATTERN.matcher(html);
        if (matcher.find()) {
            String encontrada = matcher.group(1).trim().toLowerCase();
            if (temAcento(encontrada) && removerAcentos(encontrada).equals(originalNorm)) {
                return Optional.of(encontrada);
            }
        }

        matcher = META_PATTERN.matcher(html);
        if (matcher.find()) {
            String encontrada = matcher.group(1).trim().toLowerCase();
            if (temAcento(encontrada) && removerAcentos(encontrada).equals(originalNorm)) {
                return Optional.of(encontrada);
            }
        }

        return Optional.empty();
    }

    private static String toSlug(String texto) {
        return Normalizer.normalize(texto, Normalizer.Form.NFD)
                .replaceAll("[^\\p{ASCII}]", "")
                .replaceAll("[^a-z0-9]", "");
    }

    static String removerAcentos(String texto) {
        return Normalizer.normalize(texto, Normalizer.Form.NFD)
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
    }

    private static boolean temAcento(String texto) {
        return !removerAcentos(texto).equals(texto);
    }
}
