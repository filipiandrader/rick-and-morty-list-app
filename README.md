# Rick and Morty Explorer

App Android para explorar os personagens da [Rick and Morty API](https://rickandmortyapi.com/), feito em Kotlin com Jetpack Compose.

## Funcionalidades

- Lista paginada de personagens, com busca por nome e filtro por status
- Visualização em grade ou lista, lembrada entre aberturas do app
- Tela de detalhes
- Favoritos salvos no aparelho
- Cache local para consulta sem conexão
- Tema claro, escuro ou do sistema
- Suporte ao leitor de tela TalkBack e a textos ampliados
- Ícone e tela de abertura próprios

## Telas

Imagens geradas a partir do Compose Preview. Os quadros cinza ocupam o lugar das fotos dos personagens, porque o preview não acessa a rede.

| Lista em grade | Lista em linhas | Detalhes |
|---|---|---|
| <img src="docs/screenshots/lista-grade.png" alt="Lista de personagens em grade" width="240"> | <img src="docs/screenshots/lista-linhas.png" alt="Lista de personagens em linhas" width="240"> | <img src="docs/screenshots/detalhes.png" alt="Detalhes de um personagem" width="240"> |

| Favoritos | Tema escuro | Escolha de tema |
|---|---|---|
| <img src="docs/screenshots/favoritos.png" alt="Tela de favoritos" width="240"> | <img src="docs/screenshots/tema-escuro.png" alt="Lista no tema escuro" width="240"> | <img src="docs/screenshots/escolha-de-tema.png" alt="Opções de tema" width="240"> |

## Baixar o APK

[**rick-and-morty-explorer-debug.apk**](sample/rick-and-morty-explorer-debug.apk?raw=true) (cerca de 17 MB, Android 8.0 ou superior)

Para instalar, abra o arquivo no aparelho e permita a instalação de apps dessa origem, ou use o `adb`:

```bash
adb install sample/rick-and-morty-explorer-debug.apk
```

É um build de debug, assinado com a chave de debug e com o log das chamadas HTTP ligado. Serve para avaliar o app, não para publicação. Ele é uma cópia estática: mudanças no código exigem gerar o APK de novo.

## Como rodar

### Requisitos

- Android Studio em versão compatível com o Android Gradle Plugin 9.5.3
- Android SDK Platform 37.1
- Aparelho ou emulador com Android 8.0 (API 26) ou superior
- Internet (a API é pública e não precisa de chave)

O Gradle usa o wrapper do projeto e baixa o JDK do daemon (25) automaticamente, se necessário.

### Pelo Android Studio

1. Clone o repositório e abra a pasta no Android Studio.
2. Aguarde a sincronização do Gradle.
3. Selecione o módulo `app` e clique em **Run**.

### Pela linha de comando

No Windows, use `.\gradlew` no lugar de `./gradlew`.

```bash
./gradlew installDebug        # compila e instala no aparelho conectado
./gradlew testDebugUnitTest   # roda os testes unitários (não precisa de aparelho)
./gradlew assembleRelease     # gera o APK de release, sem assinatura
```

O build de debug registra as chamadas HTTP no Logcat, na tag `OkHttp`.

## Decisões

### Arquitetura

O código é dividido em três camadas, em pacotes de um único módulo:

```
com.far.rickandmortyexplorer
├── data          API, banco local, mappers e implementações dos repositórios
├── domain        modelos, contratos dos repositórios e use cases
├── presentation  telas, componentes, ViewModels, navegação e tema
└── di            módulos do Koin
```

- **Um módulo só:** o app é pequeno. Vários módulos trariam configuração sem ganho real de build ou de isolamento.
- **Domínio sem Android:** as regras (normalizar a busca, evitar personagens repetidos, alternar favorito) são testadas na JVM.
- **Use cases com interface:** facilitam os mocks e deixam explícito o que cada tela usa. O custo é ter muitos arquivos pequenos, alguns apenas repassando a chamada ao repositório.
- **MVI simplificado:** cada tela tem `State`, `Intent` e `Event`. Toda ação entra por `onIntent`, inclusive a carga inicial, enviada no `ON_START`. Como o `ON_START` se repete, os ViewModels ignoram a carga quando já têm o resultado.
- **Erros como valor:** os repositórios devolvem `Outcome` (sucesso ou `AppError`), e a tela não trata exceções de rede.

### Bibliotecas

| Escolha | Motivo |
|---|---|
| Jetpack Compose e Material 3 | UI declarativa, com previews, tema e semântica de acessibilidade |
| Navigation Compose | Rotas tipadas com `kotlinx.serialization` |
| Coroutines e Flow | Assincronia e observação dos favoritos e do tema |
| Koin | Configuração curta e sem geração de código. Em troca, um erro de injeção só aparece em execução |
| Retrofit, OkHttp e kotlinx.serialization | Padrão conhecido para REST, com interceptor para headers e logs |
| Room | Cache e favoritos com consultas verificadas na compilação e observação por `Flow` |
| SharedPreferences | Guarda só duas preferências (layout e tema), lidas antes da primeira tela. DataStore não compensaria aqui |
| Coil 3 | Carregamento de imagens feito para Compose |
| SplashScreen (AndroidX) | Mesma tela de abertura do Android 8 em diante |
| JUnit, MockK e coroutines-test | Testes com mocks de interfaces e controle do tempo (debounce) |

### Comportamentos

- **Paginação própria, sem Paging 3:** a regra é simples (próxima página perto do fim da lista), e os estados de carregamento, erro e nova tentativa ficam explícitos e fáceis de testar.
- **Offline:** quando não há conexão, a primeira página e os detalhes vêm do cache. Outros erros, como falha no servidor, são mostrados, para não esconder o problema atrás de dados antigos.
- **Busca:** espera 400 ms sem digitação antes de consultar. A resposta 404 da API é tratada como lista vazia.
- **Voltar ao app:** com o processo vivo, a lista não é recarregada. Se o sistema encerrar o processo, a busca e o filtro são restaurados e os dados são carregados de novo. Restaurar as páginas e a posição foi avaliado e deixado de fora para não aumentar a complexidade.
- **Layout:** a escolha entre grade e lista vale para a listagem e para os favoritos.

## Testes

São testes unitários na JVM, nomeados no formato `GIVEN ... WHEN ... THEN`:

- **data:** repositórios (incluindo o cache offline), data sources, mappers, leitura do JSON e interceptor
- **domain:** use cases e `Outcome`
- **presentation:** ViewModels de listagem, detalhes, favoritos e tema

Não há testes de interface nem dos DAOs do Room. Os dois pedem testes instrumentados (ou Robolectric), e a prioridade foi a lógica.

## Limitações e simplificações

| O quê | Motivo |
|---|---|
| Textos da interface só em português; dados da API (espécie, origem) em inglês | Não era necessário traduzir para o escopo atual, e a API só responde em inglês |
| Offline sem paginação: a primeira "página" mostra tudo o que há no cache para a busca | O cache guarda personagens, não o estado das páginas |
| Cache sem validade nem limpeza | O volume de dados da API é pequeno |
| Banco sem migrações | Está na versão 1; a primeira mudança de schema exigirá uma |
| APK de release sem assinatura | Não há publicação prevista. O release compila, mas não foi testado em execução |
| Botão de tema só na listagem | É a tela inicial, e evita repetir a ação em todas as barras |
| Tela de abertura sempre escura | Ela é exibida antes de o app ler o tema escolhido |
| Busca e filtros fixos no topo | Com fonte muito grande ou em paisagem, sobra pouco espaço para a lista |
| Verificação manual parcial | Listagem, detalhes e troca de layout foram conferidos em emulador. Tema, acessibilidade, ícone, splash e o botão de layout dos favoritos ainda não |

Durante uma rolagem rápida apareceu uma vez o erro "O servidor está com problemas" no rodapé da lista. A causa não foi investigada; uma hipótese é o limite de requisições da API. O botão "Tentar novamente" continua disponível nesse estado.

## O que faria com mais tempo

1. Testes de interface com Compose, incluindo verificações de acessibilidade, e testes dos DAOs.
2. Uma passada manual com TalkBack e fonte no tamanho máximo.
3. CI no GitHub Actions rodando testes, lint e build a cada push.
4. Investigar o erro do servidor e tentar novamente com espera progressiva.
5. Cache com validade e paginação também offline (avaliando Paging 3 com `RemoteMediator`).
6. Fazer a busca e os filtros rolarem junto com a lista.
7. Tradução para inglês, assinatura do release e verificação da otimização com R8.
8. Transições entre lista e detalhes e layout em dois painéis para tablets.

## Licença

Apache 2.0. Veja [LICENSE](LICENSE).

Os dados e as imagens dos personagens vêm da Rick and Morty API e pertencem aos respectivos donos. O ícone do app é um desenho original.
