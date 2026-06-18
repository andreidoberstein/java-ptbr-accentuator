package br.com.acentuador;

import java.util.Set;

/**
 * Utilitário para converter textos em MAIÚSCULO para Title Case,
 * respeitando preposições e artigos do português brasileiro.
 *
 * <p>Exemplo:</p>
 * <pre>{@code
 * TextFormatter.toTitleCase("LOJAS DE DEPARTAMENTOS OU MAGAZINES");
 * // Retorna: "Lojas de Departamentos ou Magazines"
 * }</pre>
 */
public final class TextFormatter {

    private TextFormatter() {}

    private static final Set<String> PREPOSICOES = Set.of(
            "de", "do", "da", "dos", "das",
            "e", "ou",
            "a", "o", "os", "as",
            "em", "no", "na", "nos", "nas",
            "por", "para", "com", "sem",
            "que", "se", "um", "uma",
            "ao", "aos", "pela", "pelo"
    );

    /**
     * Converte texto em MAIÚSCULO para Title Case.
     * Preposições e artigos ficam em minúsculo (exceto se forem a primeira palavra).
     *
     * @param text texto em qualquer case
     * @return texto em Title Case
     */
    public static String toTitleCase(String text) {
        if (text == null || text.isBlank()) return text;

        String[] palavras = text.toLowerCase().trim().split("\\s+");
        StringBuilder sb = new StringBuilder();

        for (int i = 0; i < palavras.length; i++) {
            String palavra = palavras[i];
            if (i > 0) sb.append(" ");

            if (palavra.isEmpty()) continue;

            if (i == 0 || i == palavras.length - 1 || !PREPOSICOES.contains(palavra)) {
                sb.append(Character.toUpperCase(palavra.charAt(0)));
                if (palavra.length() > 1) {
                    sb.append(palavra.substring(1));
                }
            } else {
                sb.append(palavra);
            }
        }

        return sb.toString();
    }
}
