# 公共 Logo 文件说明

## 📁 目录用途
此目录用于存放公共静态资源中的 Logo 文件，如 Favicon、Apple Touch Icon 等。

## 📋 需要上传的 Logo 文件

请将以下尺寸的 Logo 文件上传到此目录：

### 1. Favicon（网站图标）
- **文件名**: `favicon.ico`
- **尺寸**: 16x16px, 32x32px, 48x48px（ICO 格式可包含多个尺寸）
- **格式**: ICO
- **用途**: 浏览器标签页图标

### 2. Favicon PNG（现代浏览器）
- **文件名**: `favicon-16x16.png`
- **尺寸**: 16x16px
- **格式**: PNG（透明背景）
- **用途**: 现代浏览器的 Favicon

- **文件名**: `favicon-32x32.png`
- **尺寸**: 32x32px
- **格式**: PNG（透明背景）
- **用途**: 现代浏览器的 Favicon

### 3. Apple Touch Icon（iOS 设备）
- **文件名**: `apple-touch-icon.png`
- **尺寸**: 180x180px
- **格式**: PNG（不透明背景，iOS 会自动添加圆角和阴影）
- **用途**: iOS 设备添加到主屏幕时的图标

### 4. Android Chrome Icon
- **文件名**: `android-chrome-192x192.png`
- **尺寸**: 192x192px
- **格式**: PNG
- **用途**: Android Chrome 浏览器图标

- **文件名**: `android-chrome-512x512.png`
- **尺寸**: 512x512px
- **格式**: PNG
- **用途**: Android Chrome 浏览器图标（高分辨率）

### 5. Web App Manifest Icon
- **文件名**: `icon-192x192.png`
- **尺寸**: 192x192px
- **格式**: PNG
- **用途**: PWA 应用图标

- **文件名**: `icon-512x512.png`
- **尺寸**: 512x512px
- **格式**: PNG
- **用途**: PWA 应用图标（高分辨率）

## 🎨 设计建议
- Favicon 应该简洁明了，在小尺寸下也能清晰识别
- 使用品牌主色调
- 确保图标在不同背景下都清晰可见
- 建议从主 Logo 中提取核心元素作为 Favicon

## 📝 使用方式
上传文件后，需要更新 `frontend/index.html` 中的相关链接。
