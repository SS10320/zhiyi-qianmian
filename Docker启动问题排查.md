# Docker 启动问题排查指南

## 问题：无法连接到 Docker API

**错误信息：**
```
failed to connect to the docker API at npipe:////./pipe/dockerDesktopLinuxEngine
The system cannot find the file specified.
```

**原因：** Docker Desktop 没有运行或没有正确启动。

## 解决方案

### 步骤 1：启动 Docker Desktop

1. **查找 Docker Desktop**
   - 按 `Win + S` 搜索 "Docker Desktop"
   - 或在开始菜单中找到 Docker Desktop

2. **启动 Docker Desktop**
   - 双击 Docker Desktop 图标
   - 等待 Docker Desktop 完全启动（通常需要 30-60 秒）
   - 看到系统托盘中的 Docker 图标变为运行状态（绿色）

3. **验证 Docker Desktop 是否运行**
   - 查看系统托盘（右下角），应该有 Docker 图标
   - 图标应该是绿色的，表示正在运行
   - 如果图标是灰色的，说明还在启动中，请等待

### 步骤 2：验证 Docker 是否正常工作

打开 PowerShell，运行以下命令：

```powershell
# 检查 Docker 版本
docker --version

# 检查 Docker 是否运行
docker ps
```

如果看到容器列表（即使是空的），说明 Docker 已经正常运行。

### 步骤 3：如果 Docker Desktop 无法启动

#### 问题 A：Docker Desktop 没有安装

**解决方案：**
1. 访问 https://www.docker.com/products/docker-desktop/
2. 下载 Docker Desktop for Windows
3. 安装并重启电脑
4. 启动 Docker Desktop

#### 问题 B：Docker Desktop 启动失败

**可能的原因和解决方案：**

1. **WSL 2 未启用**
   - 打开 PowerShell（管理员权限）
   - 运行：`wsl --install`
   - 重启电脑
   - 再次启动 Docker Desktop

2. **虚拟化未启用**
   - 重启电脑，进入 BIOS/UEFI 设置
   - 启用虚拟化（Virtualization Technology / Intel VT-x / AMD-V）
   - 保存并退出
   - 启动电脑后再次尝试

3. **Hyper-V 冲突**
   - 打开"控制面板" → "程序" → "启用或关闭 Windows 功能"
   - 确保"Hyper-V"已启用
   - 重启电脑

4. **Docker Desktop 服务未启动**
   - 按 `Win + R`，输入 `services.msc`
   - 找到 "Docker Desktop Service"
   - 右键点击，选择"启动"

### 步骤 4：重新尝试启动 Metabase

Docker Desktop 启动成功后，再次运行启动脚本：

```powershell
powershell -ExecutionPolicy Bypass -File start-metabase.ps1
```

或手动运行 Docker 命令：

```powershell
docker run -d `
  -p 3000:3000 `
  -e "MB_DB_TYPE=mysql" `
  -e "MB_DB_DBNAME=zhiyi_qianmian" `
  -e "MB_DB_PORT=3307" `
  -e "MB_DB_USER=root" `
  -e "MB_DB_PASS=rt10320A@" `
  -e "MB_DB_HOST=host.docker.internal" `
  --name metabase `
  --restart unless-stopped `
  metabase/metabase:latest
```

## 快速检查清单

- [ ] Docker Desktop 已安装
- [ ] Docker Desktop 正在运行（系统托盘图标为绿色）
- [ ] WSL 2 已启用
- [ ] 虚拟化已在 BIOS 中启用
- [ ] `docker ps` 命令可以正常执行
- [ ] 没有其他程序占用端口 3000

## 常见错误和解决方案

### 错误 1：端口 3000 已被占用

**错误信息：**
```
Error response from daemon: driver failed programming external connectivity on endpoint metabase
```

**解决方案：**
```powershell
# 检查端口占用
netstat -ano | findstr :3000

# 停止占用端口的进程（替换 PID 为实际进程ID）
taskkill /PID <PID> /F

# 或使用其他端口启动 Metabase
docker run -d -p 3001:3000 ...  # 使用 3001 端口
```

### 错误 2：无法连接到 MySQL

**错误信息：**
```
Unable to connect to MySQL database
```

**解决方案：**
1. 确保 MySQL 服务正在运行
2. 检查 MySQL 端口是否为 3307
3. Windows 使用 `host.docker.internal`，Linux/Mac 可能需要使用宿主机 IP

### 错误 3：Docker Desktop 启动很慢

**解决方案：**
1. 检查系统资源（CPU、内存）是否充足
2. 关闭不必要的程序
3. 重启 Docker Desktop
4. 如果问题持续，尝试重启电脑

## 获取帮助

如果以上方法都无法解决问题：

1. **查看 Docker Desktop 日志**
   - 打开 Docker Desktop
   - 点击设置（齿轮图标）
   - 查看 "Troubleshoot" 标签页

2. **查看 Docker 日志**
   ```powershell
   docker info
   docker version
   ```

3. **重启 Docker Desktop**
   - 右键点击系统托盘中的 Docker 图标
   - 选择 "Restart Docker Desktop"

4. **完全重置 Docker Desktop**（最后手段）
   - 打开 Docker Desktop
   - 设置 → Troubleshoot → Clean / Purge data
   - 重启 Docker Desktop

## 验证安装成功的标志

当 Docker Desktop 正常运行后，你应该能够：

1. ✅ 在系统托盘看到绿色的 Docker 图标
2. ✅ 运行 `docker ps` 看到容器列表（可能为空）
3. ✅ 运行 `docker --version` 看到版本信息
4. ✅ 成功启动 Metabase 容器

---

**提示：** Docker Desktop 首次启动可能需要几分钟时间，请耐心等待。启动成功后，后续启动会快很多。
