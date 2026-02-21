# Transcreation Frontend

## 启动服务

### 方式 1：使用启动脚本（推荐）

```powershell
.\start.ps1
```

### 方式 2：使用 npm 命令

```powershell
npm install  # 首次运行需要安装依赖
npm run dev
```

## 访问地址

- 开发服务器：http://localhost:5173

## 故障排查

### 问题：`Cannot find module 'vite'`

**解决方案**：
1. 删除 `node_modules` 文件夹
2. 删除 `package-lock.json` 文件
3. 重新安装依赖：
   ```powershell
   npm install
   ```

### 问题：端口 5173 被占用

修改 `vite.config.ts` 中的端口号，或终止占用端口的进程。
