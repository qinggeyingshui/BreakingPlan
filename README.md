# Breaking Plan 🚀

**统一多平台职业规划应用**

一个基于 Vue 3 + Electron + Capacitor 的现代化职业规划和生涯指导应用

## 📖 项目简介

Breaking Plan 是一个统一的职业规划和生涯指导应用，支持 **Web**、**桌面端（Electron）** 和 **移动端（Capacitor）** 三个平台。本项目整合了原有的 PC 版和 Mobile 版功能，提供一致的用户体验和专业的职业测评服务。

## ✨ 功能特性

### 🎯 核心功能
- **霍兰德职业兴趣测试** - 专业的职业性格测试系统
- **职业生涯规划** - 基于测试结果的个性化职业发展建议
- **智能Q&A系统** - 职业规划相关的智能问答
- **测试结果分析** - 详细的测试报告和数据可视化图表

### 🖥️ 桌面端特性 (Electron)
- 🖱️ 原生桌面应用体验
- 👆 手势控制功能
- 💾 本地数据存储
- 🌍 跨平台支持 (Windows, macOS, Linux)
- ⚙️ 高级配置管理
- 🔧 离线运行能力

### 📱 移动端特性 (Capacitor)
- 📲 原生移动应用体验
- 📐 移动端优化界面设计
- 📴 离线功能支持
- 🤖 Android/iOS 双平台支持
- 🔔 推送通知功能

### 🌐 Web端特性
- ⚡ 现代化响应式设计
- 🚀 快速加载和流畅交互
- 📊 实时数据可视化

## � 快速开始

### 📋 环境要求

#### 基础环境
- **Node.js** 16+ 
- **npm** 或 **yarn**

#### 移动端开发（可选）
- **Android Studio** 
- **Java** 17+
- **Android SDK**

#### macOS开发（可选）
- **Xcode** 14+

### 📦 安装依赖

```bash
# 安装依赖
npm install

# 安装所有平台依赖（包括移动端）
npm run install:all
```

### 🔧 开发模式

```bash
# Web 开发服务器
npm run dev

# Electron 桌面端开发
npm run dev:electron

# 移动端开发（需要先构建）
npm run dev:mobile
```

### 🏗️ 构建项目

```bash
# 构建 Web 版本
npm run build:web

# 构建桌面端应用
npm run build-electron

# 构建移动端应用
npm run build-mobile

# 构建所有平台
npm run build:all
```

### 📱 移动端开发

```bash
# 同步移动端配置
npm run sync:mobile

# 打开 Android Studio
npm run open:android

# 打开 Xcode (macOS)
npm run open:ios
```

## 🛠️ 技术栈

### 前端框架
- **Vue 3** - 渐进式JavaScript框架
- **Vue Router** - 官方路由管理器
- **Vuex** - 状态管理模式
- **Element Plus** - Vue 3 组件库
- **Tailwind CSS** - 原子化CSS框架

### 构建工具
- **Vite** - 下一代前端构建工具
- **TypeScript** - JavaScript超集

### 跨平台解决方案
- **Electron** - 桌面应用开发框架
- **Capacitor** - 跨平台移动应用运行时

### 数据可视化
- **ECharts** - 企业级数据图表库

### 其他工具
- **Axios** - HTTP客户端
- **Marked** - Markdown解析器
- **Electron Store** - 数据持久化

## 📁 项目结构

```
breaking-plan/
├── 📁 src/                    # 主要源代码
│   ├── 📁 components/         # Vue组件
│   ├── 📁 views/             # 页面视图
│   ├── 📁 router/            # 路由配置
│   ├── 📁 store/             # 状态管理
│   ├── 📁 assets/            # 静态资源
│   └── 📁 utils/             # 工具函数
├── 📁 electron/              # Electron主进程代码
│   ├── main.ts               # 主进程入口
│   ├── preload.ts            # 预加载脚本
│   ├── 📁 stores/            # 配置存储
│   └── 📁 windows/           # 窗口管理
├── 📁 android/               # Android项目
├── 📁 ios/                   # iOS项目 (如果需要)
├── 📁 public/                # 公共资源
├── 📁 common/                # 共享类型和配置
├── electron-builder.json5    # Electron构建配置
├── capacitor.config.json     # Capacitor配置
└── vite.config.ts           # Vite配置
```

## 🔧 配置说明

### Electron配置
- 支持Windows、macOS、Linux三平台
- 自动代码签名已禁用（开发环境）
- 构建输出格式：NSIS安装包、便携版、文件夹

### Capacitor配置
- 支持Android和iOS
- 自动同步Web资源到原生项目
- 集成原生API访问能力

## 🚀 部署

### 桌面端发布
```bash
# 构建所有桌面端格式
npm run build-electron

# 仅构建便携版
npm run build-electron-portable
```

### 移动端发布
```bash
# 构建并准备移动端资源
npm run build-mobile

# 生成Android APK（需要Android Studio）
npm run open:android
```

### Web端发布
```bash
# 构建Web版本
npm run build:web
```


### 数据持久化
- **Electron**: 使用 `electron-store`
- **Web**: 使用 `localStorage`
- **Mobile**: 使用 Capacitor Storage API
