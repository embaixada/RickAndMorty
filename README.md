# RickAndMorty
# 🧬 RickAndMorty

Aplicativo Android nativo desenvolvido em **Kotlin**, que consome a API pública do Rick and Morty para apresentar informações sobre personagens, permitindo visualizar detalhes e gerenciar personagens favoritos.

---

## 📱 Sobre o Projeto

O projeto tem como objetivo demonstrar a aplicação de tecnologias modernas do ecossistema Android, utilizando uma arquitetura modularizada, separação de responsabilidades e boas práticas de desenvolvimento.

**Principais funcionalidades:**
- 📋 Listagem de personagens.
- 🔎 Visualização de detalhes dos personagens.
- ⭐ Gerenciamento de personagens favoritos.
- 💾 Persistência local dos favoritos.

---

## 🏗️ Arquitetura e Modularização

O projeto está organizado em dois módulos principais, com responsabilidades bem definidas:

| Módulo | Responsabilidade |
|---|---|
| `:app` | Camada de apresentação e composição da aplicação. |
| `:core` | Camadas de domínio e dados, concentrando regras de negócio e acesso aos dados. |

### 📦 :app — Presentation

Responsável exclusivamente pela camada de apresentação e integração dos componentes da aplicação.

- **UI:** telas desenvolvidas com Jetpack Compose e Material 3.
- **Architecture:** padrão MVI (Model-View-Intent), utilizando fluxo unidirecional de dados.
- **ViewModels:** gerenciamento de estado e comunicação com os casos de uso.
- **Navigation:** navegação entre as telas.
- **DI Wiring:** configuração e integração da injeção de dependência.

### ⚙️ :core — Domain & Data

Responsável pelas regras de negócio e pelo gerenciamento dos dados.

**Domain**
- Modelos de domínio independentes de frameworks.
- UseCases responsáveis pelas regras de negócio.
- Contratos (interfaces) dos repositórios.

**Data**
- Retrofit para comunicação com a API remota.
- Room DataBase para guardar os dados iniciais.
- DataStore para persistência local dos favoritos.
- Implementações dos contratos de repositório.
- Integração com Coroutines e Flow.

---

## 🚀 Tecnologias Utilizadas

| Categoria | Tecnologia | Finalidade |
|---|---|---|
| Linguagem | Kotlin | Desenvolvimento nativo Android |
| UI | Jetpack Compose | Construção das interfaces |
| UI Components | Material 3 | Componentes e identidade visual |
| Imagens | Coil | Carregamento assíncrono de imagens |
| DI | Koin Core | Injeção de dependência |
| DI | Koin Android | Integração com Android |
| DI | Koin Compose | Integração com Jetpack Compose |
| Networking | Retrofit 2 | Consumo de API REST |
| Networking | OkHttp 3 | Comunicação HTTP |
| Serialization | Kotlinx Serialization | Serialização e desserialização JSON |
| Persistência | Room DataBase e Preferences DataStore | Armazenamento local dos favoritos |
| Concorrência | Coroutines | Execução assíncrona |
| Reatividade | Flow | Emissão e observação de dados |
| Testes | JUnit / Mocking | Testes unitários |

---

## 🌐 API Utilizada

O aplicativo consome a API pública do Rick and Morty.

- **Documentação:** https://rickandmortyapi.com/documentation
- **Base URL:** https://rickandmortyapi.com/api/

A API disponibiliza informações sobre personagens, episódios e localizações do universo Rick and Morty.

---

## 🛠️ Requisitos do Ambiente

Antes de executar o projeto, certifique-se de que o ambiente de desenvolvimento atende aos seguintes requisitos:

| Requisito | Versão / Configuração |
|---|---|
| Java JDK | 11 ou superior |
| Android Compile SDK | 37 |
| Android Min SDK | 24 |
| Android mínimo | 7.0 (Nougat) |
| Android Studio | Versão compatível com o Android SDK 37 |

### ☕ Configuração e validação do JDK

O projeto utiliza `JavaVersion.VERSION_11` nos módulos `:app` e `:core`.

Para verificar a versão do JDK utilizada pelo Gradle:

1. Abra o Android Studio.
2. Acesse **Android Studio → Settings**.
3. Navegue até **Build, Execution, Deployment → Build Tools → Gradle**.
4. Localize a opção **Gradle JDK**.
5. Verifique se está selecionado um JDK compatível com o projeto.

**Caminho:**

`Settings → Build, Execution, Deployment → Build Tools → Gradle → Gradle JDK`

> 💡 **Importante:** o Gradle JDK deve ser compatível com a versão do Gradle Wrapper utilizada pelo projeto. A configuração `JavaVersion.VERSION_11` define o nível de compatibilidade do código Java, mas não determina obrigatoriamente a JVM que executa o Gradle.

---

## ▶️ Como Executar o Projeto

### 1. Clonar o repositório

```bash
git clone https://github.com/embaixada/RickAndMorty.git
```

### 2. Acessar o diretório

```bash
cd RickAndMorty
```

### 3. Abrir no Android Studio

- Abra o Android Studio.
- Selecione **Open**.
- Escolha a pasta do projeto.
- Aguarde a sincronização do Gradle.

### 4. Executar a aplicação

Selecione o módulo `app`, escolha um emulador ou dispositivo Android e clique em **Run ▶**.

---

## 🧪 Testes Unitários

Para executar a suíte de testes unitários de todos os módulos:

```bash
./gradlew test
```

Para executar os testes unitários de um módulo específico:

**Módulo :core**

```bash
./gradlew :core:test
```

**Módulo :app**

```bash
./gradlew :app:test
```

### 🔍 Verificar o resultado dos testes

Após a execução, os relatórios HTML podem ser encontrados em:

```text
core/build/reports/tests/test/
app/build/reports/tests/test/
```

---

## 📂 Estrutura do Projeto

```text
## 📂 Estrutura de Pastas

```text
📦 RickAndMorty
├── 📱 app (com.example.rickandmorty)
│   ├── 📂 di                          # Injeção de dependência
│   ├── 📂 feature/characters/presentation
│   │   ├── 📂 contract                # States, Intents/Events e Effects
│   │   ├── 📂 screen                  # Telas em Jetpack Compose
│   │   ├── 📄 CharacterListViewModel
│   │   └── 📄 CharacterDetailViewModel
│   ├── 📂 navigation
│   │   └── 📄 AppNavHost.kt           # Rotas de navegação
│   ├── 📂 ui/theme                    # Color, Theme, Type
│   ├── 📄 App
│   └── 📄 MainActivity.kt
│
└── ⚙️ core (com.example.core)
    └── 📂 feature/character
        ├── 📂 di                      # Módulos DI da camada core
        ├── 📂 domain                  # Regras de negócio
        │   ├── 📂 model
        │   ├── 📂 repository
        │   └── 📂 usecase
        └── 📂 data                    # Fontes de dados
            ├── 📂 local
            ├── 📂 mapper
            ├── 📂 remote
            └── 📂 repository
```

> A estrutura acima representa uma organização lógica sugerida. Ajuste os diretórios conforme a estrutura efetivamente implementada no projeto.

---

## 📚 Referências

- [Rick and Morty API](https://rickandmortyapi.com/documentation)
- [Android Developers](https://developer.android.com/)
- [Jetpack Compose](https://developer.android.com/compose)
- [Kotlin](https://kotlinlang.org/)
- [Koin](https://insert-koin.io/)
- [Retrofit](https://square.github.io/retrofit/)
- [Kotlin Coroutines](https://kotlinlang.org/docs/coroutines-overview.html)
- [DataStore](https://developer.android.com/topic/libraries/architecture/datastore)

---

**Desenvolvido com Kotlin e tecnologias modernas do ecossistema Android.**
