# OracleChat

> **Aplicativo mobile de comunicação social com feed, chat, grupos e perfil integrado ao OracleApi.**

![Status](https://img.shields.io/badge/status-ativo-success)
![Version](https://img.shields.io/badge/version-1.0-blue)
![Android](https://img.shields.io/badge/Android-24%2B-3DDC84?logo=android&logoColor=white)
![Java](https://img.shields.io/badge/Java-11-007396?logo=openjdk&logoColor=white)
![Gradle](https://img.shields.io/badge/Gradle-8.12.3-02303A?logo=gradle&logoColor=white)
![Material Design](https://img.shields.io/badge/Material%20Design%203-Enabled-6750A4?logo=materialdesign&logoColor=white)
![License](https://img.shields.io/badge/license-Portfolio%20Only-orange)

## Visão geral

O **OracleChat** é a camada mobile do ecossistema Oracle. O app foi desenhado para entregar uma experiência moderna de rede social e mensagens, centralizando:

- autenticação e cadastro de usuários;
- feed com publicações, comentários e curtidas;
- conversas privadas e busca de contatos;
- grupos, convites e gerenciamento de membros;
- edição de perfil e navegação fluida com Material 3.

> O foco do projeto é demonstrar **experiência de produto**, **arquitetura organizada** e **integração limpa com uma API REST**.

## Funcionalidades principais

- 🔐 **Autenticação completa** com login e cadastro.
- 📰 **Feed social** para publicar, comentar e curtir conteúdo.
- 💬 **Mensageria privada** com lista de conversas e tela de chat.
- 👥 **Grupos e convites** para colaboração entre usuários.
- 👤 **Perfil editável** com nome, data de nascimento e gênero.
- 🔎 **Busca de usuários** para iniciar novas interações.
- 🎨 **UI consistente** com Material 3, onboarding e navegação inferior.

## Stack tecnológica

![Android](https://img.shields.io/badge/Android-24%2B-3DDC84?logo=android&logoColor=white)
![Java](https://img.shields.io/badge/Java-11-007396?logo=openjdk&logoColor=white)
![Gradle](https://img.shields.io/badge/Gradle-8.12.3-02303A?logo=gradle&logoColor=white)
![Material](https://img.shields.io/badge/Material%20Design%203-6750A4?logo=materialdesign&logoColor=white)
![REST](https://img.shields.io/badge/API-REST-0EA5E9)
![Backend](https://img.shields.io/badge/Backend-OracleApi-F80000?logo=oracle&logoColor=white)

## Como rodar

### Pelo Android Studio

1. Abra o projeto `OracleChat`.
2. Aguarde a sincronização do Gradle.
3. Execute em um emulador ou dispositivo físico.

### Pelo terminal

```powershell
./gradlew.bat assembleDebug
```

### Importante

O app consome a API definida em:

```java
app/src/main/java/com/lbs/oraclechat/data/remote/ApiConfig.java
```

Se estiver rodando a API localmente, a URL pode ser ajustada para algo como:

```java
public static final String BASE_URL = "http://10.0.2.2:8000/api";
```

Se preferir expor a API externamente, a mesma constante pode apontar para um túnel **ngrok**.

## Configuração de ambiente

O aplicativo não usa `.env`, mas centraliza o endpoint da API em `ApiConfig.java`.

### Exemplo de configuração

```java
public final class ApiConfig {
    public static final String BASE_URL = "https://sua-api-publica.ngrok-free.dev/api";
}
```

> **Boas práticas:** mantenha o endpoint em um único ponto de configuração para facilitar troca entre ambiente local, homologação e produção.

## Organização ideal do repositório

Estrutura recomendada para um portfólio mais profissional:

```text
OracleChat/
├─ app/
│  ├─ src/main/java/com/lbs/oraclechat/
│  │  ├─ data/
│  │  ├─ model/
│  │  ├─ navigation/
│  │  └─ ui/
│  ├─ src/main/res/
│  ├─ src/test/
│  └─ src/androidTest/
├─ db/
│  ├─ create.sql
│  └─ seed_test_data.sql
├─ docs/
│  ├─ screenshots/
│  └─ arquitetura.md
├─ .github/
│  └─ workflows/
├─ README.md
└─ .gitignore
```

## Destaques de produto

Este app foi estruturado para evidenciar:

- navegação clara entre experiências de social, chat e perfil;
- consistência visual em telas com Material Design;
- integração limpa com backend REST;
- organização de código por responsabilidade.
