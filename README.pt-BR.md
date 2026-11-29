# 📡 Radar RSS

<div align="center">

[![Release](https://img.shields.io/github/v/release/dznass-cmd/RadarRSS?color=orange&label=Release&style=flat-square)](https://github.com/dznass-cmd/RadarRSS/releases)
[![License](https://img.shields.io/github/license/dznass-cmd/RadarRSS?color=blue&style=flat-square)](LICENSE)
[![React](https://img.shields.io/badge/React-19-61DAFB?logo=react&logoColor=black&style=flat-square)](https://react.dev)
[![TypeScript](https://img.shields.io/badge/TypeScript-5.8-3178C6?logo=typescript&logoColor=white&style=flat-square)](https://www.typescriptlang.org)
[![Electron](https://img.shields.io/badge/Electron-Desktop-47848F?logo=electron&logoColor=white&style=flat-square)](https://www.electronjs.org)
[![macOS](https://img.shields.io/badge/macOS-DMG%20%7C%20Apple%20Silicon%20%26%20Intel-000000?logo=apple&logoColor=white&style=flat-square)](https://github.com/dznass-cmd/RadarRSS/releases)
[![Linux](https://img.shields.io/badge/Linux-AppImage%20%7C%20Deb-FCC624?logo=linux&logoColor=black&style=flat-square)](https://github.com/dznass-cmd/RadarRSS/releases)
[![Rust](https://img.shields.io/badge/Rust-Tauri%202.0-DEA584?logo=rust&logoColor=black&style=flat-square)](https://github.com/dznass-cmd/RadarRSS/releases)
[![Android](https://img.shields.io/badge/Android-APK%20Native-3DDC84?logo=android&logoColor=white&style=flat-square)](https://github.com/dznass-cmd/RadarRSS/releases)
[![Gemini](https://img.shields.io/badge/Google%20Gemini-AI%20Powered-8E75B2?logo=google&logoColor=white&style=flat-square)](https://ai.google.dev)
[![Tailwind CSS](https://img.shields.io/badge/Tailwind-CSS%20v4-38B2AC?logo=tailwind-css&logoColor=white&style=flat-square)](https://tailwindcss.com)

<br />

**Agregador de notícias dinâmico e inteligente em tempo real com curadoria por Inteligência Artificial (Google Gemini), aplicativo desktop para macOS, Windows e Linux e aplicativo nativo para Android.**

[English](README.md) • **Português (Brasil)**

<br />

[📥 Baixar Aplicativo](#-download--instalação-macos-windows-linux--android) • [💡 Dicas & Truques](#-dicas-e-truques-de-uso) • [🚀 Novidades v0.2.0](#-novidades-da-versão-v020) • [✨ Recursos](#-principais-recursos) • [🚀 Como Rodar](#-como-rodar-localmente) • [🤖 Configurar IA](#-configuração-de-ia-google-gemini) • [🔄 Atualizações](#-atualizações-automáticas)

<br /><br />

<p align="center">
  <img src="images/dashboard_preview.jpg" alt="Radar RSS Dashboard Preview" width="100%" style="border-radius: 12px; box-shadow: 0 8px 30px rgba(0,0,0,0.5);" />
</p>

</div>

---

## 📖 Sobre o Projeto

O **Radar RSS** monitora múltiplos portais de notícias em tempo real, organizando os feeds automaticamente por categorias inteligentes (como *Manchetes*, *Tecnologia*, *Economia*, *Mundo*, *Games*, entre outros).

Utilizando o poder dos modelos de **Inteligência Artificial do Google Gemini**, o Radar RSS sintetiza resumos rápidos, extrai insights essenciais, classifica sentimentos e destaca acontecimentos de última hora (*breaking news*), poupando tempo e eliminando ruídos informativos.

---

## ✨ Principais Recursos

- ⚡ **Feed em Tempo Real:** Agregação rápida de múltiplos feeds RSS (nacionais e internacionais) com atualização contínua e sem bloqueio.
- 🧩 **Agrupamento e Deduplicação Inteligente de Notícias (Story Clusters):**
  - Identifica e unifica a cobertura do mesmo fato reportado por múltiplos veículos (ex: Reuters, The Verge, TechCrunch) em uma única história organizada.
  - Motor de similaridade multi-sinal: sobreposição de tokens, n-grams, entidades nomeadas/números, proteção contra divergência de ação (evitando falsos positivos como "lança novo iPhone" vs "aumenta preço do iPhone"), decaimento temporal e URLs canônicas.
  - Badge visual de múltiplas fontes ("3 fontes"), gaveta expansível para comparar coberturas e alternador de fonte dentro do leitor.
  - Briefing executivo consolidado com Gemini sintetizando as diferentes perspectivas em um único resumo.
  - Estratégias configuráveis nas preferências (Equilibrado, Conservador, Agressivo) e janela de tempo customizável.
- 🧠 **Curadoria Inteligente com Google Gemini:**
  - Resumos automáticos em tópicos diretos e objetivos.
  - Análise contextual e detecção de urgência (*Breaking News*).
  - Tradução e sintetização instantânea de notícias internacionais.
- 🖼️ **Exibição Inteligente de Imagens (`SafeImage`):** Extração robusta de mídias incorporadas (`media:content`, `enclosure`, tags HTML), resolução de links relativos, bloqueio de pixels rastreadores e fallback visual elegante em caso de indisponibilidade.
- 🖥️ **Aplicativo Desktop macOS, Windows e Linux:** Janela nativa via Electron ou Rust/Tauri com barra de menus / bandeja do sistema, atalhos (`Cmd` no Mac, `Ctrl` nos demais) e monitoramento em segundo plano.
- 📱 **Aplicativo Nativo Android:** Experiência móvel completa via Capacitor, com suporte a gestos de toque, temas escuro/claro e síntese de voz (TTS).
- 🔄 **Atualizações Automáticas (Auto-Updater):** Atualização transparente em segundo plano através de GitHub Releases oficiais.
- 🎨 **Interface Moderna & Flexível:**
  - Tema escuro e claro com paletas de acentuação visual (âmbar, esmeralda, ciano, violeta, etc.).
  - Layouts de blocos customizáveis (grade, lista compacta, cartões destacados).
  - Modal de leitura focado (*Focus Mode*) para leitura sem distrações.

<br />

<p align="center">
  <img src="images/article_reader_preview.jpg" alt="Radar RSS Article Reader with AI" width="90%" style="border-radius: 12px; box-shadow: 0 8px 30px rgba(0,0,0,0.5);" />
</p>

---

## 📥 Download & Instalação (macOS, Windows, Linux & Android)

Você pode baixar a versão mais recente diretamente na seção de [Releases](https://github.com/dznass-cmd/RadarRSS/releases):

| Plataforma | Versão | Descrição | Link |
|---|---|---|:---:|
| 🍎 macOS | 💿 **Apple Silicon & Intel (.dmg / .zip)** | Edição Desktop macOS nativa (`.dmg` para `arm64` M1–M4 e `x64` Intel) | [Baixar DMG (.dmg)](https://github.com/dznass-cmd/RadarRSS/releases/latest) |
| 🦀 macOS | ⚡ **Edição Rust / Tauri Universal** | Bundle nativo universal macOS ultraleve (Apple Silicon + Intel) | [Baixar DMG Tauri (.dmg)](https://github.com/dznass-cmd/RadarRSS/releases/latest) |
| 🐧 Linux | 📦 **AppImage Universal** | Executável portátil universal. Funciona em qualquer distro Linux | [Baixar AppImage (.AppImage)](https://github.com/dznass-cmd/RadarRSS/releases/latest) |
| 🐧 Linux | 📦 **Pacote Debian / Ubuntu** | Pacote nativo `.deb` para Debian, Ubuntu, Linux Mint e Pop!_OS | [Baixar Deb (.deb)](https://github.com/dznass-cmd/RadarRSS/releases/latest) |
| 🦀 Linux | ⚡ **Edição Rust / Tauri** | Binário nativo ultraleve (6.8 MB, 50% menos memória RAM) | [Baixar Binário Rust (.tar.gz)](https://github.com/dznass-cmd/RadarRSS/releases/latest) |
| 🪟 Windows | 💿 **Instalador Oficial** | Recomendado. Cria atalhos e **recebe atualizações automáticas** | [Baixar Setup (.exe)](https://github.com/dznass-cmd/RadarRSS/releases/latest) |
| 🪟 Windows | 💼 **Portátil** | Executável único. Roda diretamente sem necessidade de instalação | [Baixar Portátil (.exe)](https://github.com/dznass-cmd/RadarRSS/releases/latest) |
| 📱 Android | 📦 **APK Nativo** | Aplicativo nativo para smartphones e tablets Android | [Baixar APK (.apk)](https://github.com/dznass-cmd/RadarRSS/releases/latest) |

### Detalhes para macOS (Apple Silicon arm64 & Intel x64)

- **Edição Electron (`.dmg` / `.zip`):** Baixe `radar-rss-<versao>-mac-arm64.dmg` (Macs M1/M2/M3/M4) ou `radar-rss-<versao>-mac-x64.dmg` (Macs Intel), abra a imagem `.dmg` e arraste o **Radar RSS** para `/Applications`.
- **Edição Rust / Tauri Universal:** Baixe `radar-rss-tauri-<versao>-mac-universal.dmg` (requer macOS 11+ e Node.js instalado via Homebrew `/opt/homebrew/bin/node`, `/usr/local/bin/node`, `nvm` ou instalador oficial para o servidor local de RSS).
- **Aviso do Gatekeeper (builds sem assinatura paga da Apple):** Se o macOS avisar *"Radar RSS está danificado e não pode ser aberto"* ou *"desenvolvedor não identificado"*, clique com o botão direito em **Radar RSS.app** em Aplicativos e escolha **Abrir**, ou rode uma vez no Terminal:
  ```bash
  xattr -cr "/Applications/Radar RSS.app"
  ```
- **Configuração e chave de IA:** Cole sua chave Gemini em **Configurações**, ou salve `GEMINI_API_KEY=sua_chave` em `~/Library/Application Support/Radar RSS/.env`.

Para compilar localmente em um Mac com Node.js 22 e npm (ou Xcode Command Line Tools + Rust para Tauri):

```bash
npm ci
npm run build:mac
# Opcional Electron Universal (arm64 + x64 em um único DMG):
npm run build:mac:universal
# Opcional Rust / Tauri Universal para macOS:
npx tauri build --target universal-apple-darwin
```

### Detalhes para Linux (x64)

Os pacotes para Linux estão disponíveis oficialmente no [GitHub Releases](https://github.com/dznass-cmd/RadarRSS/releases):

- **AppImage:** baixe `radar-rss-0.2.0-x86_64.AppImage`, marque como executável e abra:
  ```bash
  chmod +x radar-rss-0.2.0-x86_64.AppImage
  ./radar-rss-0.2.0-x86_64.AppImage
  ```
  Em Ubuntu 22.04, instale `libfuse2` se solicitado (Ubuntu 24.04: `libfuse2t64`). Alternativamente, execute com `--appimage-extract-and-run`.
- **Debian / Ubuntu:** instale `radar-rss-0.2.0-amd64.deb` com:
  ```bash
  sudo apt install ./radar-rss-0.2.0-amd64.deb
  ```
  Abra **Radar RSS** no menu de aplicativos do seu sistema.
- **Binário Nativo Rust / Tauri:** descompacte `radar-rss-v0.2.0-linux-x86_64.tar.gz` e execute:
  ```bash
  tar -xzf radar-rss-v0.2.0-linux-x86_64.tar.gz
  ./radar-rss
  ```

O AppImage aceita atualizações automáticas quando o arquivo está em uma pasta gravável. Para o `.deb`, a verificação de atualizações abre a página de releases para instalar o pacote novo.

A opção **Iniciar junto com o sistema** usa o autostart XDG. O Linux fecha a janela normalmente por padrão; ative a minimização para a bandeja apenas se seu ambiente oferecer suporte a ícones de bandeja (no GNOME, pode ser necessária uma extensão AppIndicator). Para IA, use as configurações do aplicativo ou crie `.env` em `${XDG_CONFIG_HOME:-~/.config}/Radar RSS/` com `GEMINI_API_KEY=sua_chave`.

Para compilar no Linux com Node.js 22 e npm:

```bash
npm ci
npm run build:linux
```

Os dois pacotes são gerados em `release/`. O suporte inicial é para processadores Intel/AMD de 64 bits.

---

## 💡 Dicas e Truques de Uso

Aproveite ao máximo todos os recursos avançados do Radar RSS com estas dicas práticas:

### 1. 📖 Leitura sem Distrações (Reader View)
* Ao clicar em qualquer notícia, abra o leitor e use a chave seletora no canto superior direito para alternar entre o **Resumo do Feed** e o **Artigo Completo**.
* O extrator inteligente (**Mozilla Readability + DOMPurify**) busca a página original, limpa automaticamente anúncios, banners, paywalls parciais, avisos de cookies e scripts de rastreamento.
* A barra azul no topo indica dinamicamente o seu progresso de leitura conforme você rola a página, exibindo também o tempo estimado de leitura (ex: `⏱️ 3 min`).

### 2. 🤖 Desbloqueie a IA Gemini Gratuitamente
* O Radar RSS funciona perfeitamente como um leitor RSS tradicional sem necessidade de chaves de API.
* Para habilitar **resumos executivos com inteligência artificial**, curadoria automática de blocos e tradução em tempo real:
  1. Acesse o [Google AI Studio](https://aistudio.google.com/) e clique em **"Create API Key"** (é gratuito e não exige cartão de crédito).
  2. No Radar RSS, abra o menu **Configurações** (ícone de engrenagem ⚙️ ou atalho `Ctrl + ,`).
  3. Cole a sua chave no campo **"Chave de API do Google Gemini"** e salve.

### 3. 📥 Migração em Massa via OPML 2.0 (Feedly, Inoreader, Google Reader)
* Já utiliza outro agregador de notícias? Você não precisa recadastrar seus feeds manualmente um por um:
  1. No seu leitor atual (Feedly, Inoreader, NetNewsWire, Pocket), exporte seu arquivo `.opml`.
  2. No Radar RSS, clique em **Gerenciar Feeds** e selecione **Importar OPML**.
  3. O parser reconstruirá automaticamente suas pastas de categorias e distribuirá as fontes nos blocos Bento correspondentes.
  4. Da mesma forma, use **Exportar OPML** a qualquer momento para manter um backup interoperável das suas assinaturas.

### 4. ⚡ Qual Versão Desktop Escolher no Linux? (Rust vs AppImage/Electron)
* **Versão Nativa em Rust (Tauri):** Ideal para quem prioriza **desempenho máximo, economia de energia e baixo uso de memória**. Consome apenas ~150 MB de RAM (50% a menos que o Electron), inicia em menos de 50ms e o executável tem apenas 6.8 MB.
* **AppImage Universal (Electron):** Ideal para quem prefere compatibilidade universal imediata em qualquer distribuição Linux com suporte a atualização automática em segundo plano.

### 5. 🐧 Como Executar o AppImage sem Usar o Terminal
* Baixou o arquivo `.AppImage` pelo navegador?
* No seu gerenciador de arquivos (Nautilus, Dolphin, Thunar), clique com o botão direito no arquivo baixado -> selecione **Propriedades** -> abra a aba **Permissões** -> marque a opção **"Permitir executar o arquivo como programa"**.
* Depois disso, basta dar um duplo clique para abrir o Radar RSS diretamente!

### 6. ⌨️ Atalhos de Teclado no Desktop
| Atalho | Ação |
|---|---|
| <kbd>F5</kbd> ou <kbd>Ctrl + R</kbd> / <kbd>⌘ + R</kbd> | Atualizar todos os feeds de notícias |
| <kbd>Ctrl + F</kbd> / <kbd>⌘ + F</kbd> | Focar instantaneamente na barra de busca |
| <kbd>Ctrl + ,</kbd> / <kbd>⌘ + ,</kbd> | Abrir modal de Configurações |
| <kbd>Ctrl + B</kbd> / <kbd>⌘ + B</kbd> | Visualizar artigos favoritados/salvos |
| <kbd>Ctrl + N</kbd> / <kbd>⌘ + N</kbd> | Criar novo bloco customizado de notícias |
| <kbd>Ctrl + D</kbd> / <kbd>⌘ + D</kbd> | Alternar entre tema Claro e Escuro |
| <kbd>Esc</kbd> | Fechar qualquer janela modal ou limpar busca |

---

## 🚀 Novidades da Versão v0.2.0

* **📖 Modo Leitura Completa:** Extrator nativo baseado em Mozilla Readability e DOMPurify com barra de progresso dinâmica e tempo estimado de leitura.
* **📥 OPML 2.0 Universal:** Importação e exportação de feeds em lote com pastas hierárquicas e deduplicação inteligente.
* **🦀 Target Desktop em Rust & Tauri 2.0:** Nova arquitetura ultraleve consumindo 51% menos memória RAM e binário compacto de apenas 6.8 MB.
* **📦 Executáveis Prontos para Uso:** Disponibilização oficial de instalador e versão portátil para Windows (`.exe`), AppImage, pacote `.deb` e binário Rust para Linux no [GitHub Releases](https://github.com/dznass-cmd/RadarRSS/releases/tag/v0.2.0).
* **🎨 Identidade Visual e Ícones Padronizados:** Resolução de conflitos de `StartupWMClass` e integração com o tema de ícones hicolor do Linux.
* **🧪 35/35 Testes Automatizados Aprovados:** 100% de cobertura nos testes de clusterização temporal, importação/exportação OPML e extração de artigos.

---

### Pré-requisitos
* [Node.js](https://nodejs.org) (versão 18 ou superior)
* `npm` ou gerenciador de pacotes equivalente
* [Android Studio](https://developer.android.com/studio) (Opcional, apenas se for compilar o APK localmente)

### Passo a passo

1. **Clone o repositório:**
   ```bash
   git clone https://github.com/dznass-cmd/RadarRSS.git
   cd RadarRSS
   ```

2. **Instale as dependências:**
   ```bash
   npm install
   ```

3. **Configure a chave do Gemini (Opcional, para recursos de IA):**
   Crie um arquivo `.env.local` na raiz:
   ```env
   GEMINI_API_KEY=sua_chave_aqui
   ```

4. **Inicie o ambiente de desenvolvimento:**
   ```bash
   npm run dev
   ```
   Acesse a interface no navegador em `http://localhost:3000`.

   Em Cloud Run, o servidor detecta o ambiente e escuta na interface exigida pelo serviço. `APP_URL` é incluída automaticamente nas origens permitidas; os endpoints de API têm limites de 120 solicitações por minuto por IP e 20 por minuto para rotas Gemini.

5. **Para rodar em janela desktop (Electron em modo dev):**
   ```bash
   npm run desktop
   ```

6. **Para compilar e sincronizar com o Android (Capacitor):**
   ```bash
   npm run build:android
   npm run open:android
   ```

   A assinatura Android foi trocada porque a chave anterior estava exposta no histórico Git. A chave nova local fica em `~/.config/RadarRSS/` e não é incluída no projeto; em outras máquinas, configure `android/signing.properties` a partir do exemplo. O próximo APK tem outra assinatura: quem já instalou uma versão anterior deve exportar o OPML, desinstalar o app antigo e instalar o novo APK. A desinstalação apaga os dados locais do app.

---

## 🤖 Configuração de IA (Google Gemini)

Os recursos de IA utilizam o SDK `@google/genai` do Google:

1. Obtenha uma chave de API gratuita no [Google AI Studio](https://aistudio.google.com/).
2. **Ambiente de Desenvolvimento:** adicione `GEMINI_API_KEY=sua_chave` no arquivo `.env.local`.
3. **Versão Desktop / Produção:** crie um arquivo `.env` no mesmo diretório do executável `Radar RSS.exe` contendo `GEMINI_API_KEY=sua_chave`.

> *Nota:* Sem a chave da API, todas as funções de leitura e agregação RSS continuam funcionando normalmente, com os resumos de IA desativados.

---

## 🛠️ Tecnologias Utilizadas

| Camada | Tecnologia |
|---|---|
| **Frontend** | [React 19](https://react.dev), [TypeScript](https://www.typescriptlang.org), [Vite](https://vitejs.dev), [Tailwind CSS 4](https://tailwindcss.com) |
| **Backend Local** | [Node.js](https://nodejs.org), [Express](https://expressjs.com), [rss-parser](https://www.npmjs.com/package/rss-parser) |
| **Inteligência Artificial** | [Google Gemini API](https://ai.google.dev) (`@google/genai`) |
| **Mobile** | [Capacitor](https://capacitorjs.com) (Android Nativo) |
| **Desktop & Empacotamento** | [Electron](https://www.electronjs.org), [electron-builder](https://www.electron.build) |
| **Auto-Update & CI/CD** | [electron-updater](https://www.electron.build/auto-update), [GitHub Actions](https://github.com/features/actions) |
| **Ícones & Animações** | [Lucide React](https://lucide.dev), [Motion](https://motion.dev) |

---

## 📦 Scripts Disponíveis

* `npm run dev` — Inicia o backend Express com Vite em modo hot-reload.
* `npm run build` — Compila a interface React e empacota o servidor de produção em `dist/`.
* `npm run desktop` — Compila e abre o app em janela nativa do Electron.
* `npm run build:linux` — Gera AppImage e pacote Debian Linux x64 em `release/`.
* `npm run test:desktop` — Valida a inicialização automática no Linux e Windows.
* `npm run publish:linux` — Compila e envia os pacotes Linux ao GitHub Releases.
* `npm run build:win` — Gera os executáveis Windows (instalador + portátil) na pasta `release/`.
* `npm run build:android` — Compila o bundle web e sincroniza com o projeto Android.
* `npm run publish:win` — Compila e publica a release no GitHub via `electron-builder`.
* `npm run lint` — Valida a tipagem estática com TypeScript (`tsc --noEmit`).

---

## 🔄 Atualizações Automáticas

O instalador desktop do **Radar RSS** conta com verificação e download em segundo plano integrado via GitHub Releases:

1. Ao abrir o aplicativo, ele consulta a API do GitHub Releases.
2. Havendo uma nova versão disponível, o download ocorre em segundo plano sem travar o uso.
3. Ao finalizar o download, uma notificação permite reiniciar e atualizar instantaneamente.

Para publicar uma nova versão, basta atualizar a versão no `package.json` e criar uma tag `vX.Y.Z` — o **GitHub Actions** compilará e publicará a release automaticamente.

---

## 📄 Licença

Este projeto é distribuído sob a licença [MIT](LICENSE).

