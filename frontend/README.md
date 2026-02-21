## 智译千面 · 前端启动说明（Vue 3 + Vite + Element Plus）

### 1. 运行环境要求

- **Node.js**: 建议使用 **18.x 或 20.x LTS**（当前是 22 也可以，但遇到奇怪问题优先考虑换成 LTS）
- **npm**: 自带于 Node.js
- **操作系统**: Windows 10 / 11

> 建议提前为 npm 配置国内镜像，避免依赖安装过慢：

```powershell
npm config set registry https://registry.npmmirror.com
```

---

### 2. 项目目录结构（前端部分）

在仓库根目录下：

- `frontend/`：前端工程根目录
  - `package.json`：前端依赖和脚本
  - `index.html`：Vite 入口 HTML
  - `vite.config.ts`：Vite 配置
  - `src/`
    - `main.ts`：应用入口
    - `App.vue`：根组件
    - `router/`：前端路由配置
    - `views/`
      - `Home.vue`：产品启动首页（产品蓝图 + 快速入口 + 反馈）
      - `Login.vue`：登录页占位

---

### 3. 首次启动步骤

#### 3.1 进入前端目录

在 PowerShell 中（注意路径有空格，要带引号）：

```powershell
cd "D:\智译项目包\技术栈配置与环境搭建 - Technology Stack Configuration & Environment Setup\frontend"
```

#### 3.2 安装依赖

```powershell
npm install
```

如首次安装较慢，可以先执行镜像配置，再重试：

```powershell
npm config set registry https://registry.npmmirror.com
npm install
```

#### 3.3 启动开发服务器（推荐方式）

正常情况下，直接执行：

```powershell
npm run dev
```

终端中会看到类似输出：

```text
VITE v5.x.x  ready in xxx ms
  ➜  Local:   http://localhost:5173/
  ➜  Network: http://192.168.xx.xx:5173/
```

此时保持终端窗口**不要关闭**，在浏览器中访问：

- 本机开发：`http://localhost:5173/`
- 局域网其他设备（可选）：使用 `Network` 行显示的地址

#### 3.4 若 `npm run dev` 出现全局 Vite 路径异常时的备用启动方式

**已修复**：`package.json` 中的脚本已更新为使用 `npx vite`，会自动使用本地安装的 vite，避免路径问题。

如果仍然遇到问题，可以使用启动脚本：

```powershell
.\start.ps1
```

或者直接调用本地 vite：

```powershell
node .\node_modules\vite\bin\vite.js
```

---

### 4. 常用脚本命令（package.json）

`package.json` 中已配置好的脚本：

```json
{
  "scripts": {
    "dev": "npx vite",
    "build": "vue-tsc && npx vite build",
    "preview": "npx vite preview",
    "lint": "eslint . --ext .vue,.js,.jsx,.cjs,.mjs,.ts,.tsx,.cts,.mts --fix --ignore-path .gitignore",
    "format": "prettier --write src/"
  }
}
```

- **开发启动**：`npm run dev`
- **生产构建**：`npm run build`
- **本地预览打包结果**：`npm run preview`
- **代码检查 + 自动修复**：`npm run lint`
- **代码风格统一（Prettier）**：`npm run format`

---

### 5. 首页（Home.vue）说明与关键代码

首页文件：`src/views/Home.vue`，主要由三大区域组成：

- **顶部导航**：产品名称 + Slogan +「立即登录」按钮
- **左侧产品蓝图时间轴**：通过 `el-timeline` 呈现品牌风格中枢、智能转译引擎、数据分析、合规与增值服务四大模块
- **右侧功能区**：模块快速入口菜单 + 用户体验反馈卡片（打分 + 文本反馈，调用 `/auth/iter/feedback` 接口）

打开文档的核心逻辑（节选）：

```ts
const openDoc = (key: string) => {
  const map: Record<string, string> = {
    BRAND_STYLE_HUB: '/docs/BRAND_STYLE_HUB.md',
    TRANSLATION_ENGINE: '/docs/TRANSLATION_ENGINE.md',
    DATA_ANALYSIS_PANEL: '/docs/DATA_ANALYSIS_PANEL.md',
    COMPLIANCE_AND_VA: '/docs/COMPLIANCE_MODULE.md',
    // ...
  }
  const url = map[key]
  if (url) {
    window.open(url, '_blank')
  }
}
```

用户体验反馈的调用逻辑（节选）：

```ts
const submitFeedback = async () => {
  if (!feedback.value) {
    ElMessage.warning('请先填写反馈内容')
    return
  }
  await axios.post('/auth/iter/feedback', {
    userId: null,
    orgId: null,
    featureKey: 'landing.home',
    scene: 'home_overview',
    rating: rating.value || null,
    feedbackType: 'idea',
    content: feedback.value,
    metaJson: null,
  })
  ElMessage.success('感谢你的反馈，已写入迭代面板')
  feedback.value = ''
  rating.value = 0
}
```

---

### 6. 首页视觉小优化说明

为让首页更美观、系统化，在 `Home.vue` 中做了以下轻量优化：

- 为整体背景增加浅色渐变与适度留白，让中间内容区域更聚焦。
- 统一卡片阴影、圆角与最大宽度，使产品蓝图与右侧功能区视觉对齐。
- 调整标题字号与副标题颜色，让品牌名称和 Slogan 更突出。
- 为底部增加轻量 Footnote，提示这是「产品蓝图演示页」，方便后续真实产品替换。

这些改动均已体现在 `src/views/Home.vue` 的 `<style scoped>` 区域中，你可以根据审美继续微调颜色和间距。

---

### 7. 常见问题（FAQ）

- **Q: 启动时报 `Environment` 不是内部或外部命令？**  
  A: 这通常是 Node 执行脚本时的错误信息，可以忽略。现在使用 `npx vite` 已修复路径问题，直接运行 `npm run dev` 即可。

- **Q: 前端能访问到后端吗？**  
  A: 当前前端只简单调用了 `/auth/iter/feedback` 接口。实际环境中请确认网关 / 反向代理已将该路径转发到 `auth-service`，或在 `axios` 实例中配置正确的 `baseURL`。

- **Q: 想自定义启动端口怎么办？**  
  A: 可以在根目录新建或修改 `vite.config.ts` 中的 `server.port` 配置，或在手动调用时指定 `--port` 参数，例如：  
  `node node_modules/vite/bin/vite.js --host 0.0.0.0 --port 3000`

