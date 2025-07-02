import { app, BrowserWindow, ipcMain } from 'electron';
import { join } from 'node:path';
import { fileURLToPath } from 'node:url';
import Store from 'electron-store';

// 添加 Vite 忽略注释，解决构建警告
const __dirname = fileURLToPath(new URL('.', /* @vite-ignore */ import.meta.url));

// 修复打包后的路径问题
let APP_ROOT: string;
if (app.isPackaged) {
  // 在打包后的应用中，__dirname 指向 resources/app.asar/dist-electron 或 resources/app/dist-electron
  APP_ROOT = join(__dirname, '../..');
} else {
  APP_ROOT = join(__dirname, '../');
}

process.env.APP_ROOT = APP_ROOT;

export const MAIN_DIST = join(process.env.APP_ROOT, 'dist-electron');
export const RENDERER_DIST = join(process.env.APP_ROOT, 'dist');
export const VITE_DEV_SERVER_URL = process.env.VITE_DEV_SERVER_URL;

process.env.VITE_PUBLIC = VITE_DEV_SERVER_URL
  ? join(process.env.APP_ROOT, 'public')
  : RENDERER_DIST;

// 禁用 Windows 7 的 GPU 加速
if (process.platform === 'win32') app.disableHardwareAcceleration();

// 设置应用不在 dock 中显示 (macOS)
if (process.platform === 'darwin') app.dock?.hide();

let win: BrowserWindow | null = null;

const createWindow = () => {
  win = new BrowserWindow({
    icon: join(process.env.VITE_PUBLIC || '', 'favicon.ico'),
    webPreferences: {
      // 完全禁用 preload 以简化调试
      // preload: app.isPackaged 
      //   ? join(__dirname, 'preload.mjs')
      //   : join(__dirname, './preload.js'),
      nodeIntegration: true,
      contextIsolation: false,
      webSecurity: false, // 禁用 web 安全以便于调试
    },
    width: 1200,
    height: 800,
    minWidth: 800,
    minHeight: 600,
    // 添加 show 设置
    show: false, // 先不显示窗口，等加载完成后再显示
  });

  // 当页面加载完成后显示窗口
  win.once('ready-to-show', () => {
    win!.show();
  });

  // 监听页面加载错误
  win.webContents.on('did-fail-load', (_event, errorCode, errorDescription, validatedURL) => {
    if (!app.isPackaged) {
      console.error('Failed to load URL:', validatedURL);
      console.error('Error code:', errorCode);
      console.error('Error description:', errorDescription);
    }
  });

  if (VITE_DEV_SERVER_URL) {
    win.loadURL(VITE_DEV_SERVER_URL);
    win.webContents.openDevTools();
  } else {
    // 在打包后的应用中，确保路径正确
    let indexPath: string;
    
    if (app.isPackaged) {
      // 在打包后的应用中，文件位于 resources/app/dist/index.html
      indexPath = join(process.resourcesPath, 'app', 'dist', 'index.html');
    } else {
      indexPath = join(RENDERER_DIST, 'index.html');
    }
    
    // 在开发模式下打开开发者工具
    if (!app.isPackaged) {
      win.webContents.openDevTools();
    }
    
    win.loadFile(indexPath).catch(err => {
      console.error('Failed to load index.html:', err);
      // 如果第一个路径失败，尝试备用路径
      const fallbackPath = join(__dirname, '..', 'dist', 'index.html');
      return win!.loadFile(fallbackPath);
    });
  }
};

app.whenReady().then(() => {
  createWindow();

  app.on('activate', () => {
    if (BrowserWindow.getAllWindows().length === 0) createWindow();
  });
});

app.on('window-all-closed', () => {
  win = null;
  if (process.platform !== 'darwin') app.quit();
});

// Store IPC handlers
ipcMain.handle('store-get', async (_, key) => {
  const store = new Store();
  return store.get(key);
});

ipcMain.handle('store-set', async (_, key, value) => {
  const store = new Store();
  store.set(key, value);
});

ipcMain.handle('store-delete', async (_, key) => {
  const store = new Store();
  store.delete(key);
});
