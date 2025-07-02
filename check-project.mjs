#!/usr/bin/env node

/**
 * 项目状态检查脚本
 * 验证统一项目的配置和依赖是否正确
 */

import fs from 'fs';
import path from 'path';
import { fileURLToPath } from 'url';

const __filename = fileURLToPath(import.meta.url);
const __dirname = path.dirname(__filename);

console.log('🔍 Breaking Plan 统一项目状态检查\n');

// 检查关键文件
const checkFiles = [
    'package.json',
    'vite.config.ts',
    'capacitor.config.json',
    'electron-builder.json5',
    'src/App.vue',
    'src/router/index.js',
    'src/utils/platform.ts',
    'common/constants/config.ts',
    'electron/main.ts',
    'electron/preload.ts',
    'android/app/build.gradle',
    '.vscode/tasks.json'
];

console.log('📁 检查关键文件:');
let missingFiles = [];

checkFiles.forEach(file => {
    const fullPath = path.join(__dirname, file);
    if (fs.existsSync(fullPath)) {
        console.log(`✅ ${file}`);
    } else {
        console.log(`❌ ${file} - 缺失`);
        missingFiles.push(file);
    }
});

// 检查 package.json 脚本
console.log('\n📦 检查 package.json 脚本:');
const packageJsonPath = path.join(__dirname, 'package.json');
if (fs.existsSync(packageJsonPath)) {
    const packageJson = JSON.parse(fs.readFileSync(packageJsonPath, 'utf8'));
    const requiredScripts = [
        'dev', 'build', 'dev:web', 'build:web',
        'dev:electron', 'dev:mobile', 'sync:mobile',
        'build:all'
    ];

    requiredScripts.forEach(script => {
        if (packageJson.scripts && packageJson.scripts[script]) {
            console.log(`✅ ${script}: ${packageJson.scripts[script]}`);
        } else {
            console.log(`❌ ${script} - 缺失`);
        }
    });

    // 检查关键依赖
    console.log('\n🔧 检查关键依赖:');
    const requiredDeps = [
        'vue', 'vue-router', 'vuex', 'element-plus',
        '@capacitor/core', '@capacitor/android',
        'electron', 'electron-builder', 'vite'
    ];

    const allDeps = { ...packageJson.dependencies, ...packageJson.devDependencies };
    requiredDeps.forEach(dep => {
        if (allDeps[dep]) {
            console.log(`✅ ${dep}: ${allDeps[dep]}`);
        } else {
            console.log(`❌ ${dep} - 缺失`);
        }
    });
}

// 检查目录结构
console.log('\n📂 检查目录结构:');
const requiredDirs = [
    'src', 'src/views', 'src/components', 'src/router', 'src/store', 'src/utils',
    'electron', 'android', 'common', 'public', 'dist'
];

requiredDirs.forEach(dir => {
    const fullPath = path.join(__dirname, dir);
    if (fs.existsSync(fullPath)) {
        console.log(`✅ ${dir}/`);
    } else {
        console.log(`❌ ${dir}/ - 缺失`);
    }
});

// 总结
console.log('\n📊 检查总结:');
if (missingFiles.length === 0) {
    console.log('🎉 所有关键文件都存在！');
    console.log('✨ 项目已成功合并，可以开始开发了！');
    console.log('\n🚀 快速开始:');
    console.log('  Web 开发:     npm run dev');
    console.log('  Electron 开发: npm run dev:electron');
    console.log('  移动端构建:    npm run build:mobile');
    console.log('  构建所有平台:  npm run build:all');
} else {
    console.log(`⚠️  发现 ${missingFiles.length} 个缺失文件，请检查项目配置`);
}

console.log('\n📖 更多信息请查看: UNIFIED_PROJECT_GUIDE.md');
