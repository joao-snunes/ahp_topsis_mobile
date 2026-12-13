# Testes funcionais e de usabilidade

App de avaliação comparativa de produtos (AHP-TOPSIS) — PDM 2026/2, UFU. Este documento é a
entrega da T10: resultado dos testes de cada requisito e problemas de usabilidade encontrados.

- **Versão testada:** `main` no commit `188b182` (10/12/2026).
- **Ambiente:** emulador Android `Medium_Phone_API_37.0` (API 37), com internet.
- **Tamanhos de tela:** em 13/12/2026 o fluxo completo foi repetido com a tela do emulador em
  360 × 640 dp (celular pequeno) e 800 × 1280 dp (tablet), além da padrão (411 × 914 dp).
- **Como cada item foi verificado:**
  - **Emulador:** executado na tela do app;
  - **Unitário:** testes automáticos (`.\gradlew.bat testDebugUnitTest`, 41 testes, todos passando);
  - **Código:** conferido lendo o código.

## Resumo

| Grupo | Atendidos | Parciais | Não atendidos |
| --- | --- | --- | --- |
| RFs essenciais (21) | 21 | 0 | 0 |
| RFs desejáveis (3) | 2 (RF20, RF21) | 0 | 1 (RF22) |
| RNFs (16) | 15 | 1 (RNF03) | 0 |

## Requisitos funcionais

| RF | Requisito (resumo) | Prioridade | Resultado | Como | Como testar / observação |
| --- | --- | --- | --- | --- | --- |
| RF01 | Splash com nome e logo, segue para as categorias | Essencial | ✅ | Emulador | Abrir o app: logo e "Compare" aparecem por pelo menos 2 s |
| RF02 | Baixar o JSON remoto ao abrir | Essencial | ✅ | Emulador + Unitário | As categorias aparecem depois da splash |
| RF03 | Sem conexão: mensagem e "Tentar novamente" | Essencial | ✅ | Emulador | Ligar o modo avião e abrir o app: aparece a mensagem exata. Desligar e tocar em "Tentar novamente": carrega |
| RF04 | Listar Notebooks e Smartphones | Essencial | ✅ | Emulador | |
| RF05 | Produtos com foto, nome e marca | Essencial | ✅ | Emulador | A foto do IdeaPad Slim 3 aparece pequena por causa da imagem de origem |
| RF06 | Detalhe do produto com valores, unidade e fonte | Essencial | ✅ | Emulador | Tocar em "Ver detalhes" de um produto |
| RF07 | Indicar benefício/custo em Pesos, Avaliação e Resumo | Essencial | ✅ | Emulador | Etiquetas verde (BENEFÍCIO) e laranja (CUSTO) |
| RF08 | Slider por par na escala de Saaty, começando em "igual", com frase | Essencial | ✅ | Emulador | Mover o slider para um lado: a frase diz qual critério é mais importante e quantas vezes |
| RF09 | Recalcular pesos, λmax, IC e RC a cada mudança | Essencial | ✅ | Emulador + Unitário | Os pesos batem com o gabarito do professor (tolerância 0,0001) |
| RF10 | Mostrar pesos e RC; RC > 0,10 bloqueia o avanço | Essencial | ✅ | Emulador | Com respostas contraditórias, o RC fica vermelho no rodapé e "Avançar" fica bloqueado |
| RF11 | Características só para leitura | Essencial | ✅ | Emulador | |
| RF12 | Ajustar nota subjetiva a partir da referência, só nesta avaliação | Essencial | ✅ | Emulador | A nota mudou de 9 para 10 e chegou ao Resumo |
| RF13 | Nota inteira de 1 a 10 | Essencial | ✅ | Emulador + Código | O "+" para no 10; o limite 1 foi conferido no código |
| RF14 | Resumo com pesos, matriz e "Processar" | Essencial | ✅ | Emulador | A coluna do produto fica fixa e os critérios deslizam para o lado |
| RF15 | Cálculo TOPSIS completo | Essencial | ✅ | Unitário + Emulador | d+, d−, CC e posições batem com o gabarito do professor |
| RF16 | Ranking por CC com vencedor em destaque, CC, d+ e d− | Essencial | ✅ | Emulador | Cada produto mostra CC, d+ e d−. Ex.: Galaxy S25, CC 0,6180 = 0,1305 / (0,0807 + 0,1305) |
| RF17 | Detalhes: matriz ponderada, A+, A− e gráfico dos CC | Essencial | ✅ | Emulador + Código | Botão "Ver detalhes do cálculo" |
| RF18 | Nova avaliação limpa tudo | Essencial | ✅ | Emulador | Sliders voltam ao meio (RC 0) e os produtos voltam a ficar todos marcados |
| RF19 | Voltar mantém sliders e notas | Essencial | ✅ | Emulador | |
| RF20 | Escolher os produtos (mínimo 2) | Desejável | ✅ | Emulador | Tentar desmarcar com 2 marcados mostra "A comparação precisa de pelo menos 2 produtos." |
| RF21 | Apontar a comparação que mais contradiz as outras | Desejável | ✅ | Emulador + Unitário | O par fica com borda vermelha e o botão "Aplicar sugestão" deixa o RC ≤ 0,10 |
| RF22 | Análise de sensibilidade no ranking | Desejável | ❌ | — | Não implementado |
| RF23 | Empate com 4 casas decimais | Essencial | ✅ | Unitário + Código | Os dados reais não geram empate, por isso não aparece na tela |
| RF24 | Validar o JSON e esconder categorias inválidas | Essencial | ✅ | Unitário + Código | Os motivos vão para o Logcat. Não testado na tela |

## Requisitos não funcionais

| RNF | Requisito (resumo) | Resultado | Como | Observação |
| --- | --- | --- | --- | --- |
| RNF01 | Kotlin e Jetpack Compose | ✅ | Código | |
| RNF02 | Arquitetura MVVM | ✅ | Código | Pastas `ui/`, `viewmodel/`, `domain/` e `data/`; os motores não importam nada do Android |
| RNF03 | Interface simples, sem exigir conhecimento de AHP/TOPSIS | ⚠️ Parcial | Emulador | O fluxo é linear, com barra de etapas. A tela de Pesos ainda exige que as respostas sejam coerentes entre si; o RC fixo no rodapé e a sugestão do RF21 ajudam o usuário a corrigir |
| RNF04 | Cálculos rápidos, sem travar | ✅ | Emulador | Resposta instantânea ao mover os sliders |
| RNF05 | JSON remoto com Retrofit e Gson | ✅ | Código | `ApiService` com chamada `suspend` |
| RNF06 | Erro de carregamento com "Tentar novamente" | ✅ | Emulador | Igual ao RF03 |
| RNF07 | Manter os dados ao navegar | ✅ | Emulador | Igual ao RF19 |
| RNF08 | Funcionar na versão mínima e em telas diferentes | ✅ | Emulador + Código | Fluxo completo em três tamanhos de tela, sem conteúdo cortado que impeça o uso. O lint do Android não aponta nenhuma API acima do `minSdk` 26 |
| RNF09 | Código organizado por responsabilidade | ✅ | Código | |
| RNF10 | Textos em português e claros | ✅ | Emulador | Textos em `strings.xml` |
| RNF11 | Componentes visuais consistentes | ✅ | Emulador | Cards, botões, etiquetas e cores iguais em todas as telas |
| RNF12 | Números legíveis | ✅ | Emulador + Unitário | "R$ 12.999,00", "15.035 pontos", "18 horas" |
| RNF13 | Logcat registra problemas do JSON | ✅ | Código + Unitário | `Log.w` no `DecisionRepository` |
| RNF14 | Git com repositório compartilhado | ✅ | — | GitHub, com pull requests |
| RNF15 | Comentários só onde necessário | ✅ | Código | |
| RNF16 | Sem cadastro ou login | ✅ | Emulador | |

## Usabilidade

Problemas encontrados ao usar o app como um usuário comum, e o que foi feito:

| # | Problema | Situação |
| --- | --- | --- |
| 1 | O RC e os pesos ficavam no fim da tela de Pesos, fora da vista | ✅ Corrigido: barra fixa no rodapé |
| 2 | Com RC alto, o app não dizia qual comparação ajustar | ✅ Corrigido (RF21) |
| 3 | Números com ",00" sobrando e "R$" depois do valor | ✅ Corrigido (RNF12) |
| 4 | O texto "Todos participam" continuava depois de desmarcar produtos | ✅ Corrigido |
| 5 | O ranking só mostrava d+ e d− do vencedor | ✅ Corrigido (RF16) |
| 6 | A matriz do Resumo rolava para o lado sem aviso, e a coluna do produto sumia | ✅ Corrigido: coluna fixa e aviso de rolagem |
| 7 | Nenhum aviso ao tentar ficar com menos de 2 produtos | ✅ Corrigido: mensagem na tela |
| 8 | Ícone padrão do Android, nome diferente fora e dentro do app, splash rápida demais | ✅ Corrigido: ícone próprio, nome "Compare" e splash de 2 s |
| 9 | O sentido do slider de Saaty estava invertido | ✅ Corrigido (PR #12) |

## O que não foi testado

- JSON inválido (RF24) e empate de CC (RF23) na tela; os dois estão cobertos por testes de unidade.
- Limite inferior da nota subjetiva na tela.
- Execução em versões do Android anteriores à API 37; a compatibilidade com o `minSdk` 26 foi
  conferida pelo lint.
