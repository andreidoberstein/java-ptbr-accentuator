package br.com.acentuador;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AcentuadorPtBrTest {

    private AcentuadorPtBr acentuador;

    @BeforeEach
    void setUp() {
        acentuador = new AcentuadorPtBr();
    }

    @Nested
    @DisplayName("acentuar() - Dicionário local")
    class AcentuarLocalTests {

        @Test
        @DisplayName("Deve acentuar palavra em minúsculo")
        void deveAcentuarMinusculo() {
            assertEquals("não", acentuador.acentuar("nao"));
        }

        @Test
        @DisplayName("Deve acentuar palavra em MAIÚSCULO")
        void deveAcentuarMaiusculo() {
            assertEquals("NÃO", acentuador.acentuar("NAO"));
        }

        @Test
        @DisplayName("Deve acentuar palavra em Title Case")
        void deveAcentuarTitleCase() {
            assertEquals("Não", acentuador.acentuar("Nao"));
        }

        @Test
        @DisplayName("Deve acentuar múltiplas palavras")
        void deveAcentuarMultiplasPalavras() {
            assertEquals("NÃO APLICÁVEL", acentuador.acentuar("NAO APLICAVEL"));
        }

        @Test
        @DisplayName("Deve acentuar palavras com -ção")
        void deveAcentuarSufixoCao() {
            assertEquals("SITUAÇÃO", acentuador.acentuar("SITUACAO"));
            assertEquals("ADMINISTRAÇÃO", acentuador.acentuar("ADMINISTRACAO"));
            assertEquals("INSCRIÇÃO", acentuador.acentuar("INSCRICAO"));
        }

        @Test
        @DisplayName("Deve acentuar palavras com -ência")
        void deveAcentuarSufixoEncia() {
            assertEquals("REFERÊNCIA", acentuador.acentuar("REFERENCIA"));
            assertEquals("COMPETÊNCIA", acentuador.acentuar("COMPETENCIA"));
        }

        @Test
        @DisplayName("Deve acentuar palavras com cedilha")
        void deveAcentuarCedilha() {
            assertEquals("PREÇO", acentuador.acentuar("PRECO"));
            assertEquals("SEGURANÇA", acentuador.acentuar("SEGURANCA"));
            assertEquals("ESPAÇO", acentuador.acentuar("ESPACO"));
        }

        @Test
        @DisplayName("Deve acentuar nomes de cidades/estados")
        void deveAcentuarCidades() {
            assertEquals("PARANÁ", acentuador.acentuar("PARANA"));
            assertEquals("MARANHÃO", acentuador.acentuar("MARANHAO"));
            assertEquals("SÃO", acentuador.acentuar("SAO"));
        }

        @Test
        @DisplayName("Deve ignorar preposições e palavras curtas")
        void deveIgnorarPreposicoes() {
            String resultado = acentuador.acentuar("de do da");
            assertEquals("de do da", resultado);
        }

        @Test
        @DisplayName("Deve retornar null para entrada null")
        void deveRetornarNullParaNull() {
            assertNull(acentuador.acentuar(null));
        }

        @Test
        @DisplayName("Deve retornar vazio para entrada vazia")
        void deveRetornarVazioParaVazio() {
            assertEquals("", acentuador.acentuar(""));
        }

        @Test
        @DisplayName("Deve manter palavras sem acento inalteradas")
        void deveManterPalavrasSemAcento() {
            assertEquals("CURITIBA", acentuador.acentuar("CURITIBA"));
        }

        @Test
        @DisplayName("Deve preservar pontuação e caracteres especiais")
        void devePreservarPontuacao() {
            String resultado = acentuador.acentuar("SITUAÇÃO - ATIVO / PADRÃO");
            assertTrue(resultado.contains("SITUAÇÃO"));
            assertTrue(resultado.contains("PADRÃO"));
        }
    }

    @Nested
    @DisplayName("formatar() - Title Case + Acentuação")
    class FormatarTests {

        @Test
        @DisplayName("Deve aplicar Title Case e acentuar")
        void deveFormatarCompleto() {
            assertEquals("Prestação de Serviços", acentuador.formatar("PRESTACAO DE SERVICOS"));
        }

        @Test
        @DisplayName("Deve tratar contexto fiscal")
        void deveFormatarContextoFiscal() {
            assertEquals("Situação Cadastral", acentuador.formatar("SITUACAO CADASTRAL"));
        }

        @Test
        @DisplayName("Deve formatar regime tributário")
        void deveFormatarRegimeTributario() {
            String resultado = acentuador.formatar("REGIME TRIBUTARIO");
            assertEquals("Regime Tributário", resultado);
        }

        @Test
        @DisplayName("Deve preservar preposições minúsculas")
        void devePreservarPreposicoes() {
            String resultado = acentuador.formatar("ADMINISTRACAO DE IMOVEIS");
            assertEquals("Administração de Imóveis", resultado);
        }

        @Test
        @DisplayName("Deve formatar com múltiplos tipos de acento")
        void deveFormatarMultiplosAcentos() {
            String resultado = acentuador.formatar("FABRICACAO DE PECAS");
            assertEquals("Fabricação de Peças", resultado);
        }
    }

    @Nested
    @DisplayName("Cache e palavras customizadas")
    class CacheTests {

        @Test
        @DisplayName("Cache deve iniciar vazio")
        void cacheDeveIniciarVazio() {
            assertEquals(0, acentuador.cacheSize());
        }

        @Test
        @DisplayName("Deve adicionar palavra customizada")
        void deveAdicionarPalavraCustomizada() {
            acentuador.adicionarPalavra("enquadramento", "enquadramento");
            assertEquals(1, acentuador.cacheSize());
        }

        @Test
        @DisplayName("Deve usar palavra customizada na acentuação")
        void deveUsarPalavraCustomizada() {
            acentuador.adicionarPalavra("obrigacao", "obrigação");
            String resultado = acentuador.acentuar("OBRIGACAO");
            assertEquals("OBRIGAÇÃO", resultado);
        }

        @Test
        @DisplayName("Deve limpar cache")
        void deveLimparCache() {
            acentuador.adicionarPalavra("teste", "téste");
            assertEquals(1, acentuador.cacheSize());
            acentuador.limparCache();
            assertEquals(0, acentuador.cacheSize());
        }
    }

    @Nested
    @DisplayName("Dicionário local")
    class DicionarioTests {

        @Test
        @DisplayName("Dicionário deve ter mais de 200 palavras")
        void dicionarioDeveTerPalavras() {
            assertTrue(acentuador.dicionarioSize() > 200);
        }
    }

    @Nested
    @DisplayName("aplicarCase()")
    class AplicarCaseTests {

        @Test
        @DisplayName("MAIÚSCULO → MAIÚSCULO com acento")
        void maiusculoParaMaiusculo() {
            assertEquals("MÊS", AcentuadorPtBr.aplicarCase("MES", "mês"));
        }

        @Test
        @DisplayName("Title → Title com acento")
        void titleParaTitle() {
            assertEquals("Mês", AcentuadorPtBr.aplicarCase("Mes", "mês"));
        }

        @Test
        @DisplayName("minúsculo → minúsculo com acento")
        void minusculoParaMinusculo() {
            assertEquals("mês", AcentuadorPtBr.aplicarCase("mes", "mês"));
        }
    }
}
