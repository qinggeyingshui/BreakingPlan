# Career Assistant

一个基于 Vue.js 和 Electron 的职业指导应用程序，帮助用户进行职业规划和测评。

## 功能特性

- 🎯 霍兰德职业兴趣测试
- 💬 智能问答系统
- 📊 测试结果可视化
- 🖥️ 跨平台桌面应用（基于 Electron）
- 🎨 现代化 UI 设计（使用 Tailwind CSS 和 Element Plus）

## 技术栈

- **前端框架**: Vue.js 3
- **桌面应用**: Electron
- **构建工具**: Vite
- **UI 框架**: Element Plus
- **样式**: Tailwind CSS
- **状态管理**: Vuex
- **路由**: Vue Router
- **图表**: ECharts
- **开发语言**: JavaScript/TypeScript

## 快速开始

### 环境要求

- Node.js >= 16.0.0
- npm >= 8.0.0

### 安装依赖

```bash
npm install
```

### 开发模式

```bash
# 启动 Web 开发服务器
npm run dev
```

### 构建应用

```bash
# 构建 Web 版本
npm run build

# 构建 Electron 应用
npm run build-electron

# 构建便携版
npm run build-electron-simple
```

## 项目结构

```
├── src/                    # 源代码
│   ├── components/         # Vue 组件
│   ├── views/             # 页面视图
│   ├── router/            # 路由配置
│   ├── store/             # 状态管理
│   └── assets/            # 静态资源
├── electron/              # Electron 主进程代码
├── public/                # 公共资源
├── common/                # 公共类型和常量
└── dist-electron/         # Electron 构建输出
```