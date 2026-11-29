/**
 * Builds the native macOS application menu template so standard editing shortcuts
 * (Cmd+C/V/X/A), window controls, and app-level shortcuts behave natively on Darwin.
 */
function buildMacMenuTemplate({
  appName = 'Radar RSS',
  onRefreshFeeds,
  onFocusSearch,
  onToggleBookmarks,
  onOpenCreateBlock,
  onToggleTheme,
  onOpenSettings,
  onCheckForUpdates,
} = {}) {
  return [
    {
      label: appName,
      submenu: [
        { role: 'about', label: `Sobre ${appName}` },
        {
          label: 'Verificar Atualizações...',
          click: () => onCheckForUpdates?.(),
        },
        { type: 'separator' },
        {
          label: 'Configurações...',
          accelerator: 'CmdOrCtrl+,',
          click: () => onOpenSettings?.(),
        },
        { type: 'separator' },
        { role: 'services', label: 'Serviços' },
        { type: 'separator' },
        { role: 'hide', label: `Ocultar ${appName}` },
        { role: 'hideOthers', label: 'Ocultar Outros' },
        { role: 'unhide', label: 'Mostrar Tudo' },
        { type: 'separator' },
        { role: 'quit', label: `Sair do ${appName}` },
      ],
    },
    {
      label: 'Arquivo',
      submenu: [
        {
          label: 'Atualizar Feeds',
          accelerator: 'CmdOrCtrl+R',
          click: () => onRefreshFeeds?.(),
        },
        {
          label: 'Novo Bloco Dinâmico',
          accelerator: 'CmdOrCtrl+N',
          click: () => onOpenCreateBlock?.(),
        },
        { type: 'separator' },
        { role: 'close', label: 'Fechar Janela' },
      ],
    },
    {
      label: 'Editar',
      submenu: [
        { role: 'undo', label: 'Desfazer' },
        { role: 'redo', label: 'Refazer' },
        { type: 'separator' },
        { role: 'cut', label: 'Recortar' },
        { role: 'copy', label: 'Copiar' },
        { role: 'paste', label: 'Colar' },
        { role: 'pasteAndMatchStyle', label: 'Colar e Combinar Estilo' },
        { role: 'delete', label: 'Apagar' },
        { role: 'selectAll', label: 'Selecionar Tudo' },
        { type: 'separator' },
        {
          label: 'Buscar Notícias',
          accelerator: 'CmdOrCtrl+F',
          click: () => onFocusSearch?.(),
        },
      ],
    },
    {
      label: 'Visualizar',
      submenu: [
        {
          label: 'Favoritos / Salvos',
          accelerator: 'CmdOrCtrl+B',
          click: () => onToggleBookmarks?.(),
        },
        {
          label: 'Alternar Tema Claro/Escuro',
          accelerator: 'CmdOrCtrl+D',
          click: () => onToggleTheme?.(),
        },
        { type: 'separator' },
        { role: 'resetZoom', label: 'Tamanho Real' },
        { role: 'zoomIn', label: 'Ampliar' },
        { role: 'zoomOut', label: 'Reduzir' },
        { type: 'separator' },
        { role: 'togglefullscreen', label: 'Tela Cheia' },
      ],
    },
    {
      role: 'window',
      label: 'Janela',
      submenu: [
        { role: 'minimize', label: 'Minimizar' },
        { role: 'zoom', label: 'Zoom' },
        { type: 'separator' },
        { role: 'front', label: 'Trazer Todas para a Frente' },
      ],
    },
  ];
}

module.exports = { buildMacMenuTemplate };
