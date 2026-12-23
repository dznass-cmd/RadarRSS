# Radar RSS para Wear OS (Samsung Galaxy Watch 7)

Aplicativo nativo Wear OS híbrido (independente + companion) para o **Radar RSS**, projetado para a tela AMOLED circular e a rolagem pela coroa/borda sensível ao toque do **Samsung Galaxy Watch 7** (Wear OS 5 / One UI 6 Watch, compatível com Wear OS 3+ / API 30+).

O projeto fica na pasta separada `wear/` para manter o aplicativo Android atual (`android/`, Capacitor) totalmente intacto.

## Recursos

- **Modo Híbrido (Standalone + Celular)**:
  - **Independente**: busca feeds RSS 2.0 / Atom direto pelo Wi-Fi ou LTE usando os mesmos 17 feeds padrão do RadarRSS (`DefaultFeeds.kt`).
  - **Sincronização com o celular**: implementa o Google Play Services Wearable Data Layer (`WearDataListenerService` + `PhoneSyncManager`) para receber feeds, notícias, configurações, favoritos e histórico de leitura do app Android (`applicationId = com.dznasscmd.radarrss`).
- **Interface AMOLED Circular** (Jetpack Compose for Wear OS):
  - **Manchetes**: destaque para notícias urgentes, bolinha de não lida, fonte + tempo relativo, miniaturas leves via Coil (`RGB_565`, `96×96`) e atalhos rápidos para Categorias, Atualizar e Ajustes.
  - **Categorias**: filtro por categoria (Brasil, Tech, IA, Mundo, Economia, Esportes, Cultura, Salvas), opção **Apenas não lidas** e atalho para **Descobrir RSS**.
  - **Descobrir e Adicionar RSS (`DiscoverFeedsScreen`)**: catálogo curado global (`FeedCatalog.kt`, 33+ feeds do Brasil, tech, IA e mundo) para adicionar/remover com um toque, ou adicione qualquer site/URL usando entrada nativa do relógio (voz, teclado ou celular) com auto-descoberta RSS/Atom/RDF (`RssDiscoveryEngine.kt`). Gerencie feeds ativos, pausados e personalizados ou restaure os padrões.
  - **Leitura rápida**: resumo limpo com imagem de capa opcional, botão **Abrir no celular** (`RemoteActivityHelper`), salvar/remover favorito e marcar como lida/não lida.
  - **Ajustes**: status de conexão com o celular, sincronização manual, chave **Mostrar imagens**, chave **Notificações** (apenas urgentes ou todas as novas, com pedido de permissão no Wear OS 4+/5), seletor com as 8 cores de destaque do RadarRSS, troca de idioma **PT-BR / EN / Sistema** e limpar histórico de lidas.
- **Notificações com Imagem e Atualização em Segundo Plano**:
  - `WatchNotificationHelper` exibe alertas `BigPictureStyle` (quando há imagem e opção ativada), sem spam na primeira abertura (seed silencioso), sem duplicatas e com limite por lote.
  - `FeedRefreshWorker` verifica os feeds a cada 30 minutos com notificações ativadas (além de alertas instantâneos quando o celular envia notícias urgentes via Bluetooth).
- **Bloco / Tile (`RadarTileService`)**:
  - Exibe as 3 últimas manchetes e o contador de não lidas ao deslizar no mostrador do relógio.
  - Tocar em qualquer manchete abre a notícia direto no leitor.
  - Inclui botão **Abrir** e botão de atualização rápida (`↻`).
- **Complicação no mostrador (`RadarComplicationService`)**:
  - Suporta `SHORT_TEXT` (contador de não lidas + ícone do radar) e `LONG_TEXT` (última manchete não lida + contador).
  - Tocar abre o Radar RSS direto no relógio.
- **Ponte de Sincronização no Celular**:
  - O app Android já inclui `WearSyncPlugin.java` (registrado em `MainActivity.java`) e `src/services/wearSyncService.ts` para enviar feeds, últimas notícias (até 40 itens compactos), favoritos, lidas e ajustes automaticamente.
- **Idiomas**: Português do Brasil (`values-pt-rBR/strings.xml`) e Inglês (`values/strings.xml`).

## Compilar e Testar

Requisitos: JDK 17+ e Android SDK 35.

```bash
cd wear
./gradlew testDebugUnitTest
./gradlew assembleDebug
```

APK de debug gerado em:
`wear/app/build/outputs/apk/debug/app-debug.apk`

Para gerar release assinado, use a mesma configuração de assinatura do `android/` (`~/.config/RadarRSS/signing.properties`, `wear/signing.properties` ou variáveis `RADARRSS_*`) para permitir a sincronização Data Layer entre celular e relógio.

## Instalar no Samsung Galaxy Watch 7 (ADB via Wi-Fi)

1. No relógio: **Configurações → Sobre o relógio → Informações do software → toque 7 vezes em Versão do software** para ativar as Opções do desenvolvedor.
2. Abra **Configurações → Opções do desenvolvedor → Depuração ADB** e ative a **Depuração sem fio**.
3. No computador, pareie e instale:
   ```bash
   adb pair <ip-do-relogio>:<porta-pareamento> <codigo>
   adb connect <ip-do-relogio>:<porta-conexao>
   adb install -r wear/app/build/outputs/apk/debug/app-debug.apk
   ```
4. No mostrador do relógio (ou pelo app Galaxy Wearable → **Cartões/Tiles**), adicione **Radar RSS Manchetes**.

## Contrato Wearable Data Layer (Integração com o celular)

Para sincronizar dados a partir do app Android do RadarRSS (`android/`), ambos os apps precisam compartilhar:
- `applicationId`: `com.dznasscmd.radarrss`
- Certificado de assinatura

Caminhos usados em `DataLayerContract.kt`:

| Caminho | Tipo | Direção | Payload JSON |
| --- | --- | --- | --- |
| `/radarrss/feeds` | DataItem (`payload_json`) | Celular → Relógio | Array de `{id, title, url, category, icon, active}` |
| `/radarrss/articles` | DataItem ou Message | Celular → Relógio | Array de `{id, title, link, snippet/contentSnippet, pubDate, timestamp, sourceId, sourceName, sourceCategory, author, imageUrl, isBreaking}` |
| `/radarrss/settings` | DataItem (`payload_json`) | Celular → Relógio | `{accentColor, breakingKeywords, language}` |
| `/radarrss/bookmarks` | DataItem (`payload_json`) | Celular → Relógio | Array de IDs favoritados |
| `/radarrss/read_ids` | DataItem (`payload_json`) | Celular → Relógio | Array de IDs lidos |
| `/radarrss/request_sync` | Message | Relógio → Celular | Bytes vazios (solicita sincronização completa) |
| `/radarrss/toggle_bookmark` | Message | Relógio → Celular | `{id, bookmarked}` |
