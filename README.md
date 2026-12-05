# AHP-TOPSIS Mobile

App Android que ajuda a escolher o melhor produto de uma categoria (Notebooks ou
Smartphones). O usuário compara os critérios par a par, o **AHP** calcula os pesos e o
**TOPSIS** ranqueia os produtos.

Trabalho da disciplina Programação para Dispositivos Móveis (FACOM32503), UFU, 2026/2.

## Documentação

- [Requisitos funcionais](docs/requisitos-funcionais.md)
- [Requisitos não funcionais](docs/requisitos-nao-funcionais.md)
- [Modelagem (arquitetura, dados, navegação)](docs/modelagem.md)
- [Planejamento da Fase 2](docs/planejamento-fase-2.md)

## Como compilar e rodar

1. Instale o [Android Studio](https://developer.android.com/studio) (ele já traz o JDK e
   o Android SDK).
2. Clone o repositório e abra a pasta dele no Android Studio (**File → Open**).
3. Espere o **Gradle sync** terminar (barra de progresso na parte de baixo).
4. Crie um emulador em **Device Manager** (qualquer celular com Android 8.0 ou mais novo)
   e clique em ▶ **Run 'app'**.

Pela linha de comando, na pasta do projeto:

```bash
./gradlew assembleDebug   # compila o app
./gradlew test            # roda os testes unitários
```

## Estrutura do código

Arquitetura MVVM em 4 camadas, dentro de `app/src/main/java/br/ufu/pdm/ahptopsis/`:

| Pacote | O que tem |
| --- | --- |
| `ui/` | Telas em Jetpack Compose e o tema |
| `viewmodel/` | `DecisionViewModel`, que guarda o estado da avaliação |
| `domain/engine/` | `AhpEngine` e `TopsisEngine`, Kotlin puro e testável |
| `domain/model/` | Data classes do domínio |
| `data/` | Retrofit, DTOs do JSON e `DecisionRepository` |

Stack: Kotlin, Jetpack Compose + Material 3, Navigation Compose, ViewModel + StateFlow,
Coroutines, Retrofit + Gson. Não adicione bibliotecas fora dela sem combinar com o grupo.

## Como contribuir

- Uma branch por tarefa (`feature/<nome>`), saindo da `main` atualizada.
- Tudo entra por pull request revisado por outra pessoa do grupo.
- Antes de abrir o PR: o projeto compila, os testes passam e o app abre no emulador.
