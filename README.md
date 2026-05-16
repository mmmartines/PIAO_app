# PIAO - Ponto Inteligente e Acessível de Ônibus

O **PIAO** é um aplicativo Android desenvolvido para facilitar o uso do transporte público, permitindo que os usuários consultem linhas de ônibus, itinerários e visualizem rotas em tempo real através de um mapa interativo.

## 🚀 Funcionalidades

- **Mapa em Tempo Real**: Localize-se e visualize pontos de interesse e rotas de ônibus diretamente no mapa.
- **Consulta de Linhas**: Lista completa de todas as linhas de ônibus que transitam pela cidade.
- **Itinerários Detalhados**: Ao selecionar uma linha, o usuário pode ver todos os pontos de parada e o trajeto completo.
- **Favoritos**: Permite favoritar linhas de ônibus para acesso rápido (pressionando longamente sobre uma linha).
- **Visualização de Rotas**: Integração entre a lista de itinerários e o mapa para visualização espacial do trajeto.
- **Perfil do Usuário**: Gerenciamento de informações pessoais e preferências.
- **Autenticação**: Sistema de login para personalização da experiência.

## 🛠 Tecnologias Utilizadas

Este projeto foi construído utilizando as seguintes tecnologias e bibliotecas:

- **Linguagem**: [Java](https://www.java.com/)
- **Plataforma**: Android SDK (API 23+)
- **Build System**: [Gradle](https://gradle.org/)
- **Mapas e Localização**: [Google Maps Android API v2](https://developers.google.com/maps/documentation/android-sdk/intro) e Google Play Services.
- **Interface de Usuário (UI)**:
  - `Fragments` para navegação modular.
  - `RecyclerView` e `Adapters` para listagens eficientes.
  - `Navigation Drawer` para o menu lateral.
  - `CardView` e `Design Support Library` para componentes visuais modernos (Material Design).
- **Gerenciamento de Permissões**: Implementação customizada para permissões em tempo de execução (Location).

## 📂 Estrutura do Projeto

- `app/src/main/java`: Contém a lógica de negócio, atividades, fragmentos e adaptadores.
- `app/src/main/res/layout`: Arquivos XML de definição das telas.
- `app/src/main/res/values`: Recursos de texto (strings), cores e estilos.

## 📖 Como Executar

1. Clone o repositório.
2. Abra o projeto no **Android Studio**.
3. Certifique-se de ter o Google Play Services instalado no emulador ou dispositivo físico.
4. (Opcional) Configure sua própria chave da API do Google Maps no `AndroidManifest.xml` se necessário.
5. Sincronize o Gradle e execute o aplicativo.

---
*Este projeto é um "Projeto Integrador", focado em acessibilidade e inteligência no transporte público.*
