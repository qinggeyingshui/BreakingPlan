/// <reference types="vite/client" />
/**
 * 平台检测工具
 */

export const detectPlatform = () => {
  const userAgent = navigator.userAgent.toLowerCase()
  
  // 检测是否为 Electron 环境
  const isElectron = window.navigator.userAgent.toLowerCase().indexOf('electron') > -1
  
  // 检测是否为移动设备
  const isMobile = /android|webos|iphone|ipad|ipod|blackberry|iemobile|opera mini/i.test(navigator.userAgent)
  
  // 检测是否为 Capacitor 环境
  const isCapacitor = !!(window as any).Capacitor
  
  // 检测是否为开发环境
  const isDevelopment = import.meta.env.DEV
  
  // 检测操作系统
  const isWindows = userAgent.includes('win')
  const isMac = userAgent.includes('mac')
  const isLinux = userAgent.includes('linux')
  
  return {
    isElectron,
    isMobile,
    isCapacitor,
    isDevelopment,
    isWindows,
    isMac,
    isLinux,
    isWeb: !isElectron && !isCapacitor,
    platform: isElectron ? 'electron' : isCapacitor ? 'mobile' : 'web'
  }
}

export const getPlatformConfig = () => {
  const platform = detectPlatform()
  
  return {
    // 路由模式：Electron 和开发环境使用 Hash 模式，其他使用 History 模式
    routerMode: (platform.isElectron || platform.isDevelopment) && !platform.isMobile ? 'hash' : 'history',
    
    // 功能开关
    features: {      
      // 移动端特有功能
      mobileOptimization: platform.isMobile || platform.isCapacitor,
      
      // 开发者工具
      devTools: platform.isDevelopment,
      
      // 文件系统访问
      fileSystem: platform.isElectron,
      
      // 原生菜单
      nativeMenu: platform.isElectron,
      
      // 推送通知
      pushNotifications: platform.isCapacitor || platform.isWeb,
      
      // 离线功能
      offline: platform.isCapacitor || platform.isElectron
    }
  }
}
