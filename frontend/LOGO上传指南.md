# Logo 上传指南

## 📍 上传位置

### 1. 页面 Logo（Header Logo）
**目录**: `frontend/src/assets/images/logo/`

**需要上传的文件**:
- `logo-header.png` 或 `logo-header.svg` - 主 Logo（推荐 200x50px）
- `logo-circle.png` 或 `logo-circle.svg` - 圆形 Logo（推荐 100x100px）
- `logo-small.png` 或 `logo-small.svg` - 小尺寸 Logo（推荐 40x40px）

### 2. 网站图标（Favicon）
**目录**: `frontend/public/images/logo/`

**需要上传的文件**:
- `favicon.ico` - 传统浏览器图标（16x16, 32x32, 48x48）
- `favicon-16x16.png` - 16x16px PNG
- `favicon-32x32.png` - 32x32px PNG
- `apple-touch-icon.png` - iOS 图标（180x180px）
- `android-chrome-192x192.png` - Android 图标（192x192px）
- `android-chrome-512x512.png` - Android 高分辨率图标（512x512px）

## 🚀 快速开始

1. **准备 Logo 文件**
   - 确保你有不同尺寸的 Logo 文件
   - 推荐使用 SVG 格式（矢量图，可缩放）

2. **上传文件**
   - 将文件拖拽到对应的目录中
   - 或使用文件管理器复制粘贴

3. **验证**
   - 上传后，前端会自动使用新的 Logo
   - 刷新浏览器查看效果

## 📝 注意事项

- 文件名必须与说明文档中的名称完全一致
- 如果使用不同的文件名，需要修改对应的 Vue 组件代码
- SVG 格式推荐用于页面 Logo（可缩放，清晰）
- PNG 格式用于 Favicon（浏览器兼容性好）
- 确保 Logo 文件大小合理（建议小于 100KB）

## 🔧 后续配置

上传 Logo 后，如果文件名不同，需要修改以下文件：

1. **页面 Logo**: 修改各个 Vue 组件中的图片路径
   - `frontend/src/views/Home.vue`
   - `frontend/src/views/Dashboard.vue`
   - `frontend/src/views/DataDashboard.vue`
   - `frontend/src/views/Transcreation.vue`
   - 等

2. **Favicon**: 修改 `frontend/index.html` 中的 favicon 链接

上传完成后，告诉我即可，我会帮你更新代码以使用新的 Logo！
