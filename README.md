# FitTrack — tela inicial e execução de treinos

Aplicativo Android de treinos com Jetpack Compose, Navigation 3, ViewModel, Room, coroutines e kotlinx.serialization. 
## Como abrir e testar

1. Use um Android Studio compatível com as versões originais do projeto: AGP 9.4.1, Gradle 9.6.0, Kotlin 2.4.21, compile/target SDK 37. Instale o SDK 37 pelo SDK Manager se necessário. O projeto mantém a configuração de daemon JVM 25 do original.
2. Baixe os arquivos e coloque em uma pasta
3. No android studio abra está pasta
4. Rode o projeto Shift+F10

## Fluxo das cinco telas

1. **Início**: página inicial com rotinas disponíveis, quantidade de exercícios, retomada de treino em andamento e histórico de treinos concluídos, com data, duração e quantidade de séries.
2. **Meus treinos**: lista em LazyColumn, carregamento, erro com tentativa novamente, lista vazia e sucesso.
3. **Detalhes do treino**: grupo muscular, exercícios cadastrados e botões Iniciar treino e Adicionar exercício.
4. **Cadastrar exercício**: formulário com validação, carga opcional, salvamento assíncrono e confirmação após gravação no Room.
5. **Treino em andamento**: conclua ou desfaça séries, acompanhe o progresso e finalize quando todas as séries estiverem concluídas. O histórico só é salvo após sucesso no banco. A sessão pode ser cancelada mediante confirmação.

Ao voltar da execução sem finalizar, a sessão permanece no ViewModel e pode ser retomada na tela inicial ou nos detalhes. Há apenas uma sessão ativa. O estado em andamento sobrevive à rotação, mas não ao encerramento do processo; sessões já concluídas permanecem no Room. A duração registra o intervalo total desde o início, incluindo pausas e tempo fora da tela. Não há cronômetro de descanso ou pausa automática.

A navegação usa `NavDisplay`, `NavKey`, `entryProvider` e `rememberNavBackStack`. As rotas são serializáveis para restaurar a pilha de navegação. A interface usa Compose; os XML restantes são manifesto, temas, ícones e recursos, não layouts.

## Checklist técnico

| Requisito | Evidência no código |
| --- | --- |
| Pelo menos três telas conectadas | Cinco rotas em `navigation/AppNavigation.kt`, incluindo `InicioScreen.kt` e `ExecutarTreinoScreen.kt` |
| Compose sem layouts XML | `MainActivity.kt`, `ui/`, `app/build.gradle.kts`; `res/layout` removida |
| LazyColumn | `InicioScreen.kt`, `TreinosScreen.kt`, `DetalhesTreinoScreen.kt`, `ExecutarTreinoScreen.kt` |
| ViewModel | `viewmodel/TreinoViewModel.kt`, `TreinoUiState.kt` e `ValidacaoExercicio.kt` |
| Coroutines | `viewModelScope.launch`, `withContext(Dispatchers.IO)`, funções suspend e Flow do Room |
| Estados de operação | `carregando`, `erro`, `treinos.isEmpty()`, `salvando`, `erroAoSalvar`, `salvo`, `historicoCarregando`, `historicoErro`, `finalizandoSessao`, `sessaoFinalizada`, `erroSessao` |
| Navigation 3 e única Activity | `AppNavigation.kt` e `MainActivity.kt` |
| Opcionais | `String?` para erros; `Int?` da conversão de séries e repetições; `Double?` para carga; `?.`, `?:`, verificações de nulidade |
| kotlinx.serialization | plugin e biblioteca no Gradle, `@Serializable` nos modelos e rotas, `Json.decodeFromString` no repositório |
| Credenciais fora do Git | `.gitignore` atualizado; app sem credenciais, API externa ou senha de banco; auditoria local abaixo |
| Credenciais fora dos logs | Sem chamadas de log explícitas no código do app e sem mensagens internas de exceção apresentadas ao usuário; validar Logcat no dispositivo |

Caminhos Kotlin relativos a `app/src/main/java/com/example/fittrackFinal/`.