package br.com.acentuador;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DicionarioLocalTest {

    @Test
    @DisplayName("Deve ter mais de 200 entradas")
    void deveTerMaisDe200Entradas() {
        assertTrue(DicionarioLocal.tamanho() > 200,
                "Dicionário deve ter pelo menos 200 palavras, mas tem " + DicionarioLocal.tamanho());
    }

    @Test
    @DisplayName("Deve conter palavras com acento agudo")
    void deveConterAcentoAgudo() {
        assertTrue(DicionarioLocal.contem("municipio"));
        assertEquals("município", DicionarioLocal.buscar("municipio"));
    }

    @Test
    @DisplayName("Deve conter palavras com til")
    void deveConterTil() {
        assertTrue(DicionarioLocal.contem("nao"));
        assertEquals("não", DicionarioLocal.buscar("nao"));
    }

    @Test
    @DisplayName("Deve conter palavras com -ção")
    void deveConterSufixoCao() {
        assertTrue(DicionarioLocal.contem("situacao"));
        assertEquals("situação", DicionarioLocal.buscar("situacao"));
    }

    @Test
    @DisplayName("Deve conter palavras com -ência")
    void deveConterSufixoEncia() {
        assertTrue(DicionarioLocal.contem("referencia"));
        assertEquals("referência", DicionarioLocal.buscar("referencia"));
    }

    @Test
    @DisplayName("Deve conter palavras com cedilha")
    void deveConterCedilha() {
        assertTrue(DicionarioLocal.contem("preco"));
        assertEquals("preço", DicionarioLocal.buscar("preco"));
    }

    @Test
    @DisplayName("Deve conter nomes de cidades/estados")
    void deveConterCidades() {
        assertTrue(DicionarioLocal.contem("parana"));
        assertTrue(DicionarioLocal.contem("maranhao"));
        assertTrue(DicionarioLocal.contem("sao"));
    }

    @Test
    @DisplayName("Deve retornar false para palavra inexistente")
    void deveRetornarFalseParaInexistente() {
        assertFalse(DicionarioLocal.contem("xyzabcdef"));
    }

    @Test
    @DisplayName("Deve retornar null para busca de palavra inexistente")
    void deveRetornarNullParaInexistente() {
        assertNull(DicionarioLocal.buscar("xyzabcdef"));
    }

    @Test
    @DisplayName("Todas as chaves devem ser minúsculas")
    void todasChavesMinusculas() {
        DicionarioLocal.getMapa().keySet().forEach(chave ->
                assertEquals(chave, chave.toLowerCase(),
                        "Chave '" + chave + "' deveria estar em minúsculo")
        );
    }

    @Test
    @DisplayName("Todos os valores devem conter acento ou cedilha")
    void todosValoresComAcento() {
        DicionarioLocal.getMapa().forEach((chave, valor) -> {
            String semAcento = DicioClient.removerAcentos(valor);
            if (!chave.equals(valor)) {
                assertNotEquals(valor, semAcento,
                        "Valor '" + valor + "' (chave: " + chave + ") deveria ter acento");
            }
        });
    }
}
