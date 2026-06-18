# 🇧🇷 Acentuador pt-BR

**Biblioteca Java para adicionar acentuação automática em textos pt-BR que retornam sem acentos de APIs externas.**

Ideal para consumir dados da **Receita Federal**, **SEFAZ**, **ViaCEP** e outras APIs governamentais brasileiras que retornam textos em MAIÚSCULO e sem acentuação.

[![Java](https://img.shields.io/badge/Java-11%2B-orange?logo=openjdk)](https://openjdk.org/)
[![License](https://img.shields.io/badge/license-MIT-blue.svg)](LICENSE)
[![Maven](https://img.shields.io/badge/build-Maven-C71A36?logo=apachemaven)](pom.xml)

---

## 📋 Índice

- [O Problema](#-o-problema)
- [A Solução](#-a-solução)
- [Instalação](#-instalação)
- [Uso Rápido](#-uso-rápido)
- [API Completa](#-api-completa)
- [Arquitetura](#-arquitetura)
- [Exemplos Reais](#-exemplos-reais)
- [Testes](#-testes)
- [Contribuindo](#-contribuindo)
- [Roadmap](#-roadmap)
- [Licença](#-licença)

---

## 🔴 O Problema

APIs governamentais brasileiras (Receita Federal, SEFAZ, IBGE) frequentemente retornam dados em **MAIÚSCULO e sem acentos**:

```json
{
  "nomeEmpresarial": "LOJAS DE DEPARTAMENTOS OU MAGAZINES",
  "municipio": "CURITIBA",
  "situacaoAtual": "HABILITADO",
  "regimeTributario": "ATIVO - REGIME NORMAL / NORMAL - DIA 11 DO MES+1"
}
```

O frontend precisa exibir esses dados de forma legível:

```
❌ "NAO APLICAVEL"          →  ✅ "Não Aplicável"
❌ "PRESTACAO DE SERVICOS"  →  ✅ "Prestação de Serviços"
❌ "SITUACAO CADASTRAL"     →  ✅ "Situação Cadastral"
❌ "DIA 11 DO MES+1"        →  ✅ "Dia 11 do Mês+1"
```

---

## ✅ A Solução

O **Acentuador pt-BR** resolve isso com uma arquitetura em 3 camadas:

```
Palavra sem acento
       │
       ▼
┌──────────────────┐  hit   ┌──────────────┐
│ Dicionário Local │ ──────►│ Retorna com   │
│ (~250 palavras)  │        │ acento        │
└──────────────────┘        └──────────────┘
       │ miss
       ▼
┌──────────────────┐  hit   ┌──────────────┐
│ Cache Runtime    │ ──────►│ Retorna com   │
│ (ConcurrentMap)  │        │ acento        │
└──────────────────┘        └──────────────┘
       │ miss
       ▼
┌──────────────────┐  found ┌──────────────┐
│ dicio.com.br     │ ──────►│ Salva cache  │
│ (HTTP scraping)  │        │ + retorna    │
└──────────────────┘        └──────────────┘
       │ not found
       ▼
┌──────────────────┐
│ Retorna original │
│ (sem alteração)  │
└──────────────────┘
```

**Características:**
- ☕ **Java 11+** — sem dependências externas
- ⚡ **Dicionário local** — ~250 palavras, busca O(1) via HashMap
- 🌐 **Fallback online** — consulta o [dicio.com.br](https://www.dicio.com.br) (+400 mil palavras)
- 🔒 **Thread-safe** — cache com ConcurrentHashMap
- 📦 **Zero dependências** — usa apenas `java.net.http` nativo
- 🎯 **Preserva case** — `"MES"` → `"MÊS"`, `"Mes"` → `"Mês"`, `"mes"` → `"mês"`

---

## 📦 Instalação

### Maven (local)

Clone o repositório e instale no repositório Maven local:

```bash
git clone https://github.com/SEU_USUARIO/acentuador-ptbr.git
cd acentuador-ptbr
mvn clean install
```

Depois adicione ao `pom.xml` do seu projeto:

```xml
<dependency>
    <groupId>br.com.acentuador</groupId>
    <artifactId>acentuador-ptbr</artifactId>
    <version>1.0.0</version>
</dependency>
```

### JAR direto

Se preferir, copie o JAR gerado (`target/acentuador-ptbr-1.0.0.jar`) para o classpath do seu projeto.

---

## 🚀 Uso Rápido

### Exemplo básico — apenas dicionário local

```java
import br.com.acentuador.AcentuadorPtBr;

AcentuadorPtBr acentuador = new AcentuadorPtBr();

// Acentuar mantendo o case original
acentuador.acentuar("NAO APLICAVEL");
// → "NÃO APLICÁVEL"

acentuador.acentuar("SITUACAO CADASTRAL");
// → "SITUAÇÃO CADASTRAL"

acentuador.acentuar("PRESTACAO DE SERVICOS");
// → "PRESTAÇÃO DE SERVIÇOS"
```

### Pipeline completo — Title Case + Acentuação

```java
// formatar() = Title Case + acentuação em uma chamada
acentuador.formatar("PRESTACAO DE SERVICOS");
// → "Prestação de Serviços"

acentuador.formatar("ADMINISTRACAO DE IMOVEIS");
// → "Administração de Imóveis"

acentuador.formatar("ATIVO - REGIME TRIBUTARIO");
// → "Ativo - Regime Tributário"
```

### Com consulta online (dicio.com.br)

```java
// Passa true para consultar online palavras desconhecidas
acentuador.acentuar("OBRIGACAO ACESSORIA", true);
// → "OBRIGAÇÃO ACESSÓRIA"

acentuador.formatar("CONTRIBUINTE OPTANTE", true);
// → "Contribuinte Optante"
```

---

## 📖 API Completa

### `AcentuadorPtBr`

| Método | Descrição |
|--------|-----------|
| `acentuar(String texto)` | Acentua usando apenas o dicionário local |
| `acentuar(String texto, boolean online)` | Acentua com opção de consulta ao dicio.com.br |
| `formatar(String texto)` | Title Case + acentuação (local) |
| `formatar(String texto, boolean online)` | Title Case + acentuação (com fallback online) |
| `adicionarPalavra(String sem, String com)` | Adiciona palavra customizada ao cache |
| `preCarregar(String... palavras)` | Pré-carrega cache consultando o dicio.com.br |
| `cacheSize()` | Retorna o tamanho do cache runtime |
| `dicionarioSize()` | Retorna o tamanho do dicionário local |
| `limparCache()` | Limpa o cache runtime |

### `TextFormatter`

| Método | Descrição |
|--------|-----------|
| `toTitleCase(String texto)` | Converte para Title Case respeitando preposições pt-BR |

### `DicioClient`

| Método | Descrição |
|--------|-----------|
| `buscar(String palavra)` | Consulta o dicio.com.br e retorna `Optional<String>` |

---

## 🏗️ Arquitetura

```
src/main/java/br/com/acentuador/
├── AcentuadorPtBr.java      # Classe principal (fachada)
├── DicionarioLocal.java      # HashMap com ~250 palavras pt-BR
├── DicioClient.java          # HTTP client para dicio.com.br
└── TextFormatter.java        # Conversão para Title Case

src/test/java/br/com/acentuador/
├── AcentuadorPtBrTest.java   # Testes da classe principal
├── DicionarioLocalTest.java  # Testes de integridade do dicionário
└── TextFormatterTest.java    # Testes do Title Case
```

### Fluxo de dados

```
┌─────────────┐     ┌────────────────┐     ┌──────────────┐
│ Sua API     │────►│ AcentuadorPtBr │────►│ Frontend     │
│ (SEFAZ,RFB) │     │ .formatar()    │     │ (formatado)  │
└─────────────┘     └────────────────┘     └──────────────┘
                           │
                    ┌──────┴──────┐
                    │             │
              DicionarioLocal  DicioClient
              (instantâneo)   (~200ms/palavra)
```

---

## 💡 Exemplos Reais

### Integração com Quarkus (REST Client)

```java
@ApplicationScoped
public class EmpresaService {

    private final AcentuadorPtBr acentuador = new AcentuadorPtBr();

    public EmpresaDTO formatarResposta(EmpresaReceitaDTO raw) {
        EmpresaDTO dto = new EmpresaDTO();
        dto.setNomeEmpresarial(acentuador.formatar(raw.getNomeEmpresarial()));
        dto.setMunicipio(acentuador.formatar(raw.getMunicipio()));
        dto.setSituacaoAtual(acentuador.formatar(raw.getSituacaoAtual()));
        dto.setAtividadePrincipal(acentuador.formatar(raw.getAtividadePrincipal(), true));
        return dto;
    }
}
```

### Integração com Spring Boot

```java
@Service
public class EmpresaService {

    private final AcentuadorPtBr acentuador = new AcentuadorPtBr();

    @PostConstruct
    public void init() {
        // Pré-carrega palavras específicas do domínio
        acentuador.preCarregar("enquadramento", "contribuinte", "optante");
    }

    public String formatarCampo(String valor) {
        return acentuador.formatar(valor);
    }
}
```

### Uso standalone (sem framework)

```java
public class Main {
    public static void main(String[] args) {
        AcentuadorPtBr acentuador = new AcentuadorPtBr();

        String[] textos = {
            "NAO APLICAVEL",
            "PRESTACAO DE SERVICOS",
            "SITUACAO CADASTRAL",
            "REGIME TRIBUTARIO",
            "DIA 11 DO MES+1"
        };

        for (String texto : textos) {
            System.out.printf("%-35s → %s%n", texto, acentuador.formatar(texto));
        }
    }
}
```

**Saída:**

```
NAO APLICAVEL                       → Não Aplicável
PRESTACAO DE SERVICOS               → Prestação de Serviços
SITUACAO CADASTRAL                  → Situação Cadastral
REGIME TRIBUTARIO                   → Regime Tributário
DIA 11 DO MES+1                     → Dia 11 do Mês+1
```

---

## 🧪 Testes

### Rodar todos os testes

```bash
mvn test
```

### Rodar um teste específico

```bash
mvn test -Dtest=AcentuadorPtBrTest
mvn test -Dtest=TextFormatterTest
mvn test -Dtest=DicionarioLocalTest
```

### Cobertura dos testes

| Classe | Testes | Cobertura |
|--------|--------|-----------|
| `AcentuadorPtBr` | 15 testes | acentuação, case, cache, null-safety |
| `TextFormatter` | 7 testes | title case, preposições, edge cases |
| `DicionarioLocal` | 11 testes | integridade, tipos de acento, validação |

---

## 🤝 Contribuindo

Contribuições são bem-vindas! Veja como ajudar:

### Adicionar novas palavras ao dicionário

1. Fork o repositório
2. Edite `DicionarioLocal.java`
3. Adicione a entrada no formato: `MAPA.put("semacento", "comacento");`
4. Rode os testes: `mvn test`
5. Abra um Pull Request

### Prioridade para contribuições

- 🟢 **Fácil:** Adicionar palavras ao `DicionarioLocal.java`
- 🟡 **Médio:** Melhorar o scraping do `DicioClient.java` (novos parsers)
- 🔴 **Avançado:** Adicionar suporte a dicionário offline (arquivo local com +400k palavras)

### Diretrizes

- Siga o padrão de código existente
- Adicione testes para novas funcionalidades
- Mantenha a compatibilidade com Java 11+
- Sem dependências externas (apenas `java.net.http`)
- Chaves do dicionário sempre em **minúsculo**
- Valores do dicionário sempre com acentos corretos

---

## 🗺️ Roadmap

- [ ] Publicar no Maven Central
- [ ] Dicionário offline com arquivo local (~400k palavras)
- [ ] Suporte a nomes próprios (cidades, bairros, logradouros)
- [ ] API alternativa ao dicio.com.br (redundância)
- [ ] Cache persistente (arquivo ou banco)
- [ ] Métricas de hit/miss do dicionário
- [ ] GraalVM native image support


