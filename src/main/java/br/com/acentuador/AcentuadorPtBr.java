package br.com.acentuador;

import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Classe principal da biblioteca. Aplica acentuação automática em textos
 * pt-BR que retornam sem acentos de APIs externas (ex: Receita Federal, SEFAZ).
 *
 * <h3>Arquitetura em 3 camadas:</h3>
 * <ol>
 *   <li><strong>Dicionário local</strong> — ~250 palavras, busca instantânea (HashMap)</li>
 *   <li><strong>Cache runtime</strong> — armazena resultados de consultas online (ConcurrentHashMap)</li>
 *   <li><strong>Scraping dicio.com.br</strong> — fallback para palavras desconhecidas (+400 mil palavras)</li>
 * </ol>
 *
 * <h3>Exemplo de uso rápido:</h3>
 * <pre>{@code
 * AcentuadorPtBr acentuador = new AcentuadorPtBr();
 *
 * // Apenas dicionário local (sem HTTP)
 * acentuador.acentuar("NAO APLICAVEL");
 * // Retorna: "NÃO APLICÁVEL"
 *
 * // Com consulta online para palavras desconhecidas
 * acentuador.acentuar("OBRIGACAO TRIBUTARIA", true);
 * // Retorna: "OBRIGAÇÃO TRIBUTÁRIA"
 *
 * // Pipeline completo: Title Case + Acentuação
 * acentuador.formatar("PRESTACAO DE SERVICOS");
 * // Retorna: "Prestação de Serviços"
 * }</pre>
 */
public class AcentuadorPtBr {

    private final DicioClient dicioClient;
    private final ConcurrentHashMap<String, String> cache;

    private static final Set<String> IGNORAR = Set.of(
            "de", "do", "da", "dos", "das", "e", "ou", "a", "o", "os", "as",
            "em", "no", "na", "nos", "nas", "por", "para", "com", "sem",
            "que", "se", "um", "uma", "ao", "aos", "pela", "pelo"
    );

    private static final Pattern WORD_PATTERN = Pattern.compile("[\\p{L}]+|[^\\p{L}]+");

    public AcentuadorPtBr() {
        this(new DicioClient());
    }

    /**
     * @param dicioClient cliente HTTP customizado (ex: com timeout diferente)
     */
    public AcentuadorPtBr(DicioClient dicioClient) {
        this.dicioClient = dicioClient;
        this.cache = new ConcurrentHashMap<>();
    }

    /**
     * Aplica acentuação usando apenas o dicionário local (sem HTTP).
     *
     * @param texto texto a acentuar
     * @return texto com acentos aplicados nas palavras conhecidas
     */
    public String acentuar(String texto) {
        return acentuar(texto, false);
    }

    /**
     * Aplica acentuação com opção de consulta online ao dicio.com.br.
     *
     * @param texto            texto a acentuar
     * @param consultarOnline  se true, consulta o dicio.com.br para palavras desconhecidas
     * @return texto com acentos aplicados
     */
    public String acentuar(String texto, boolean consultarOnline) {
        if (texto == null || texto.isBlank()) return texto;

        StringBuilder resultado = new StringBuilder();
        Matcher matcher = WORD_PATTERN.matcher(texto);

        while (matcher.find()) {
            String token = matcher.group();
            String chave = token.toLowerCase();

            if (IGNORAR.contains(chave) || token.length() <= 2 || !token.matches("[\\p{L}]+")) {
                resultado.append(token);
                continue;
            }

            if (DicionarioLocal.contem(chave)) {
                resultado.append(aplicarCase(token, DicionarioLocal.buscar(chave)));
                continue;
            }

            if (cache.containsKey(chave)) {
                resultado.append(aplicarCase(token, cache.get(chave)));
                continue;
            }

            if (consultarOnline) {
                Optional<String> acentuado = dicioClient.buscar(chave);
                if (acentuado.isPresent()) {
                    cache.put(chave, acentuado.get());
                    resultado.append(aplicarCase(token, acentuado.get()));
                } else {
                    cache.put(chave, chave);
                    resultado.append(token);
                }
            } else {
                resultado.append(token);
            }
        }
        return resultado.toString();
    }

    /**
     * Pipeline completo: aplica Title Case + acentuação.
     * Converte "PRESTACAO DE SERVICOS" → "Prestação de Serviços".
     *
     * @param texto texto em qualquer case
     * @return texto formatado em Title Case com acentos
     */
    public String formatar(String texto) {
        return formatar(texto, false);
    }

    /**
     * Pipeline completo com opção de consulta online.
     *
     * @param texto            texto em qualquer case
     * @param consultarOnline  se true, consulta o dicio.com.br para palavras desconhecidas
     * @return texto formatado em Title Case com acentos
     */
    public String formatar(String texto, boolean consultarOnline) {
        String titleCase = TextFormatter.toTitleCase(texto);
        return acentuar(titleCase, consultarOnline);
    }

    /**
     * Pré-carrega o cache consultando o dicio.com.br para uma lista de palavras.
     * Ideal para rodar no startup da aplicação.
     *
     * @param palavras palavras sem acento para pré-carregar
     */
    public void preCarregar(String... palavras) {
        for (String palavra : palavras) {
            String chave = palavra.toLowerCase().trim();
            if (!DicionarioLocal.contem(chave) && !cache.containsKey(chave)) {
                Optional<String> acentuado = dicioClient.buscar(chave);
                cache.put(chave, acentuado.orElse(chave));
            }
        }
    }

    /**
     * Adiciona uma entrada customizada ao cache runtime.
     * Útil para palavras específicas do seu domínio.
     *
     * @param semAcento   palavra sem acento (chave)
     * @param comAcento   palavra com acento (valor)
     */
    public void adicionarPalavra(String semAcento, String comAcento) {
        cache.put(semAcento.toLowerCase().trim(), comAcento.toLowerCase().trim());
    }

    /**
     * @return número de entradas no cache runtime
     */
    public int cacheSize() {
        return cache.size();
    }

    /**
     * Limpa o cache runtime.
     */
    public void limparCache() {
        cache.clear();
    }

    /**
     * @return número de entradas no dicionário local
     */
    public int dicionarioSize() {
        return DicionarioLocal.tamanho();
    }

    static String aplicarCase(String original, String acentuado) {
        if (original.equals(original.toUpperCase())) {
            return acentuado.toUpperCase();
        }
        if (!original.isEmpty() && Character.isUpperCase(original.charAt(0))) {
            return Character.toUpperCase(acentuado.charAt(0))
                    + (acentuado.length() > 1 ? acentuado.substring(1) : "");
        }
        return acentuado;
    }
}
