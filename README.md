# Career Assistant

一个基于 Vue.js 和 Capacitor 的职业助手应用，提供霍兰德职业兴趣测评和职业咨询功能。

## 功能特性

- 🎯 **霍兰德职业兴趣测评**: 科学的职业兴趣评估工具
- 📊 **可视化结果展示**: 使用 ECharts 展示测评结果
- 💬 **智能问答系统**: 职业相关问题咨询
- 📱 **跨平台支持**: 支持 Web 和 Android 平台
- 🎨 **现代化UI**: 基于 Element Plus 的美观界面

## 项目结构

```
BreakingPlan/
├── career-assistant/
│   └── frontend/          # Vue.js 前端应用
│       ├── src/
│       ├── public/
│       └── package.json
├── android/               # Android 平台代码
├── capacitor.config.json  # Capacitor 配置
└── package.json           # 根项目配置
```

## 技术栈

- **前端**: Vue.js 3, Element Plus, Vue Router, Vuex
- **图表**: ECharts
- **移动端**: Capacitor
- **构建工具**: Vite
- **UI组件**: Element Plus

## 开发环境要求

- Node.js 16+
- npm 或 yarn
- Android Studio (用于Android开发)

## 安装和运行

### 安装依赖

```bash
# 安装根目录依赖
npm install

# 安装前端依赖
cd career-assistant/frontend
npm install
cd ../..
```

### 开发模式

```bash
# 启动前端开发服务器
npm run dev
```

### 构建项目

```bash
# 构建前端并复制到 Capacitor
npm run build
```

### 预览构建结果

```bash
npm run preview
```

## Android 开发

确保已安装 Android Studio，然后：

```bash
# 添加 Android 平台（如果尚未添加）
npx cap add android

# 同步代码到 Android
npx cap sync android

# 在 Android Studio 中打开
npx cap open android
```
