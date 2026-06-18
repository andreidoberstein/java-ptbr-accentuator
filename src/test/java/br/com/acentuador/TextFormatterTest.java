package br.com.acentuador;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TextFormatterTest {

    @Test
    @DisplayName("Deve converter MAIÚSCULO para Title Case")
    void deveConverterMaiusculoParaTitleCase() {
        assertEquals("Lojas Renner S A", TextFormatter.toTitleCase("LOJAS RENNER S A"));
    }

    @Test
    @DisplayName("Deve manter preposições em minúsculo")
    void deveManterPreposicoesMinusculas() {
        assertEquals("Lojas de Departamentos ou Magazines",
                TextFormatter.toTitleCase("LOJAS DE DEPARTAMENTOS OU MAGAZINES"));
    }

    @Test
    @DisplayName("Primeira palavra sempre em maiúscula mesmo sendo preposição")
    void primeiraPalavraEmMaiuscula() {
        assertEquals("De Volta para o Futuro",
                TextFormatter.toTitleCase("DE VOLTA PARA O FUTURO"));
    }

    @Test
    @DisplayName("Deve tratar null")
    void deveTratarNull() {
        assertNull(TextFormatter.toTitleCase(null));
    }

    @Test
    @DisplayName("Deve tratar string vazia")
    void deveTratarStringVazia() {
        assertEquals("", TextFormatter.toTitleCase(""));
    }

    @Test
    @DisplayName("Deve tratar palavra única")
    void deveTratarPalavraUnica() {
        assertEquals("Curitiba", TextFormatter.toTitleCase("CURITIBA"));
    }

    @Test
    @DisplayName("Deve tratar texto com múltiplos espaços")
    void deveTratarMultiplosEspacos() {
        String resultado = TextFormatter.toTitleCase("LOJAS   DE   DEPARTAMENTOS");
        assertEquals("Lojas de Departamentos", resultado);
    }
}
