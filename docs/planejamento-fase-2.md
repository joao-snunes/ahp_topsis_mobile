# Planejamento — Fase 2 (Desenvolvimento + Testes)

Entrega: **11/12/2026**. Base: o que foi entregue na Fase 1 —
[requisitos funcionais](requisitos-funcionais.md),
[requisitos não funcionais](requisitos-nao-funcionais.md) e
[modelagem](modelagem.md). Nomes de classes, funções, rotas e estados seguem a
modelagem; se algo precisar mudar, combine no grupo e atualize a modelagem no mesmo PR.

Cada tarefa vira uma branch (`feature/<nome>`) e um pull request revisado por outra
pessoa. Nenhum commit leva a assinatura de co-autoria do Claude.

## Andamento

| Tarefa | Responsável | Situação |
| --- | --- | --- |
| T0 Setup do projeto + modelos | João | ✅ Concluída (PR #2) |
| T1 JSON remoto | João | ✅ Concluída (PR #3). URL: `https://raw.githubusercontent.com/joao-snunes/ahp_topsis_mobile/main/remote/catalog.json`. Fontes em [fontes-dos-dados.md](fontes-dos-dados.md) |
| T2 Camada de dados | João | ✅ PR #4 |
| T3 a T10 | ver divisão abaixo | ⏳ A fazer |

**Decisão pendente do grupo:** as fotos dos produtos (`imageUrl`) são URLs, e o Compose
não carrega imagem da internet sozinho. As telas T7 e T9 precisam de uma biblioteca de
imagem (sugestão: Coil), que está fora da stack combinada.

---

## Ordem e dependências

```mermaid
flowchart LR
    T0["T0 Setup do projeto<br/>+ domain/model"]
    T1["T1 JSON remoto<br/>(produtos reais)"]
    T2["T2 Camada de dados"]
    T3["T3 AhpEngine"]
    T4["T4 TopsisEngine"]
    T5["T5 ViewModel<br/>+ navegação"]
    T6["T6 Tema, strings<br/>e formatação"]
    T7["T7 Telas: Splash,<br/>Categorias, Produtos, Detalhe"]
    T8["T8 Telas: Pesos AHP,<br/>Avaliação, Resumo"]
    T9["T9 Telas: Ranking,<br/>Detalhes do cálculo"]
    T10["T10 Testes funcionais<br/>e roteiro da demonstração"]

    T0 --> T2 & T3 & T4 & T5 & T6
    T1 -.->|"URL real"| T2
    T2 & T3 & T4 --> T5
    T5 & T6 --> T7 & T8 & T9
    T7 & T8 & T9 --> T10
```

- **T0 bloqueia todo o código** e deve entrar primeiro (idealmente até 06/12).
- T0 e T1 já estão na `main`.
- T2, T3, T4 e T6 rodam em paralelo.
- T5 pode começar junto com T2–T4, programando contra as assinaturas da seção 5 da
  modelagem, e integra quando os motores entrarem.
- As três tarefas de telas rodam em paralelo depois do T5.

---

## Tarefas

### T0 — Setup do projeto + modelos do domínio (bloqueia tudo)

- Projeto Android Studio (Empty Activity, Compose), Kotlin, `minSdk` 26.
- Dependências **só** da stack: Compose + Material 3, Navigation Compose,
  ViewModel/lifecycle, Coroutines, Retrofit + Gson. Nada além disso.
- Pacotes vazios: `ui/`, `viewmodel/`, `domain/engine/`, `domain/model/`, `data/`.
- `domain/model/`: `CriterionType`, `Category`, `Criterion`, `Product`, `AhpResult`,
  `DecisionResult` (com `isTie`), `TopsisResult` (com `allIdentical`), exatamente como
  no diagrama 2.1 da modelagem.
- `.gitignore` padrão de Android (+ `.obsidian/`), `.gitattributes` (`* text=auto`) e
  README com como compilar e rodar.
- **Pronto quando:** o app vazio abre no emulador e o projeto compila em todas as
  máquinas do grupo.

### T1 — JSON remoto com produtos reais

- `catalog.json` no formato da seção 6.2 do CLAUDE.md / diagrama 2.2 da modelagem.
- Notebooks: Desempenho, Preço, Bateria, Peso (kg), Qualidade de construção (nota).
  Smartphones: Desempenho (Geekbench), Preço, Câmeras (nota), Bateria, Armazenamento.
- Pelo menos 5 produtos reais por categoria, cada um com `source` (link de onde vieram
  os números) e `imageUrl` que abra.
- Notas subjetivas inteiras de 1 a 10; todas as características > 0 (RN05).
- Hospedagem: arquivo no próprio repositório, lido pelo link raw do GitHub (o repositório
  é público). Passar a URL final para quem faz a T2.
- **Pronto quando:** o JSON abre no navegador pelo link raw e passa nas regras do RF24.

### T2 — Camada de dados

- DTOs (`CatalogDto`, `CategoryDto`, `CriterionDto`, `ProductDto`), `ApiService`
  (Retrofit + Gson, `getCatalog()`) e `DecisionRepository.loadCategories()`.
- Conversão DTO → modelo e validação do RF24 / RN05 / RN06 / RN08: descarta a categoria
  inválida e registra o motivo no Logcat (RNF13).
- Diferenciar os dois erros (`NETWORK` e `INVALID_DATA`, diagrama 2.3).
- Testes unitários da validação com DTOs montados à mão (sem rede).
- **Pronto quando:** os testes passam e uma chamada real devolve as categorias.

### T3 — AhpEngine

- `sliderToValue(k)`, `buildMatrix(posições, n)`, `calculate(matriz)` (seção 5 da
  modelagem). Kotlin puro, sem import do Android.
- Testes: gabarito do professor (pesos, λmax, IC, IR, RC com tolerância 0,0001), n = 2,
  matriz toda 1, matriz não recíproca (erro), matriz inconsistente (RC > 0,10).

### T4 — TopsisEngine

- `calculate(matriz, pesos, tipos)` devolvendo `TopsisResult` com os intermediários.
- Casos de borda da RN07: coluna com norma zero, produtos idênticos (`allIdentical`),
  empate com 4 casas e numeração 1º, 2º, 2º, 4º.
- Testes: gabarito do professor (d+, d−, CC e posições), coluna com características
  iguais, empate de CC.

### T5 — DecisionViewModel + navegação

- `DecisionViewModel` conforme o diagrama 2.3: `catalog: StateFlow<LoadState>`,
  `selectCategory`, `setSlider`, `setScore`, `process`, `reset`.
- `NavHost` com as 9 rotas da seção 3 da modelagem, cada tela ainda como um esqueleto
  com o nome e os botões de navegação. ViewModel único, criado no escopo da Activity.
- **Pronto quando:** dá para percorrer o fluxo inteiro com telas vazias, voltar sem
  perder o estado (RF19) e "Nova avaliação" limpa tudo (RF18).

### T6 — Tema, textos e formatação

- Cores e fontes do Figma no tema Material 3; componentes comuns (card de produto,
  botão principal, indicação de benefício/custo) para as telas reaproveitarem (RNF11).
- Todos os textos em `strings.xml`, em português (RNF10), incluindo as mensagens do
  RF03 e do RF24.
- Funções de formatação: vírgula decimal, R$ e casas decimais legíveis (RNF12).

### T7 — Telas: Splash, Categorias, Produtos, Detalhe do produto

RF01–RF06 (e RF20, se der tempo). Splash com animação e estados de carregamento/erro;
erro também na tela de Categorias.

### T8 — Telas: Pesos AHP, Avaliação, Resumo

RF07–RF14. Slider de −8 a +8 com a frase da escolha, pesos em barras, λmax/IC/RC,
alerta e botão bloqueado com RC > 0,10; características só leitura e notas 1–10;
resumo com o botão "Processar". É a tarefa mais pesada: pode ser dividida em duas.

### T9 — Telas: Ranking, Detalhes do cálculo

RF15–RF18 e RF23. Vencedor em destaque, empates, "Nova avaliação". O gráfico de CC deve
ser feito com `Canvas` do Compose ou barras com `Box`, porque biblioteca de gráficos
está fora da stack.

### T10 — Testes funcionais e roteiro da demonstração

- Roteiro de teste funcional cobrindo cada RF essencial (passou / falhou).
- Teste sem internet (RF03) e com JSON inválido (RF24).
- Roteiro da demonstração prática.

---

## Sugestão de divisão (6 pessoas)

| Pessoa | Primeiro | Depois |
| --- | --- | --- |
| João | T0 Setup + modelos ✅, T1 JSON remoto ✅ | T2 Camada de dados, depois integração e revisão de PRs |
| Pessoa 2 | T7 Telas Splash → Detalhe (o layout pode ser adiantado com dados de exemplo antes do T5) | Apoio no T8 |
| Pessoa 3 | T3 AhpEngine | T8 Telas (Pesos AHP) |
| Pessoa 4 | T4 TopsisEngine | T9 Telas Ranking e Detalhes |
| Pessoa 5 | T5 ViewModel + navegação | T8 Telas (Avaliação e Resumo) |
| Pessoa 6 | T6 Tema, textos e formatação | T10 Testes funcionais e roteiro da demonstração |

