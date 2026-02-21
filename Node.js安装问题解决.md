# Node.js 安装问题解决

## ⚠️ 你看到的情况

这不是错误，只是一个**警告**！脚本实际上已经成功执行了。

### 警告信息说明
```
DEPRECATION WARNING
Node.js 18.x is no longer actively supported!
```
意思是：Node.js 18.x 不再被积极支持，建议使用更新的版本。

## ✅ 解决方案

### 方案一：继续使用 Node.js 18（可以，但不推荐）

如果你看到最后有这行提示：
```
Repository configured successfully.
To install Node.js, run: apt install nodejs -y
```

直接运行：
```bash
apt install nodejs -y
```

然后验证安装：
```bash
node --version
npm --version
```

### 方案二：使用 Node.js 20（推荐）⭐

Node.js 20 是当前的 LTS（长期支持）版本，更稳定。

```bash
# 卸载之前添加的 Node.js 18 仓库（如果有）
# 然后安装 Node.js 20
curl -fsSL https://deb.nodesource.com/setup_20.x | bash -
apt install nodejs -y

# 验证安装
node --version  # 应该显示 v20.x.x
npm --version
```

### 方案三：使用 Node.js 22（最新）

```bash
curl -fsSL https://deb.nodesource.com/setup_22.x | bash -
apt install nodejs -y
```

## 📋 完整安装步骤（推荐 Node.js 20）

```bash
# 1. 添加 Node.js 20 仓库
curl -fsSL https://deb.nodesource.com/setup_20.x | bash -

# 2. 安装 Node.js
apt install nodejs -y

# 3. 验证安装
node --version
npm --version

# 应该看到类似：
# v20.11.0
# 10.2.4
```

## 🔍 如果遇到其他问题

### 问题1：命令执行后没有反应
```bash
# 检查网络连接
ping deb.nodesource.com

# 手动下载并运行
wget https://deb.nodesource.com/setup_20.x
bash setup_20.x
```

### 问题2：apt install 失败
```bash
# 更新软件包列表
apt update

# 再次尝试安装
apt install nodejs -y
```

### 问题3：版本不对
```bash
# 查看当前版本
node --version

# 如果需要卸载重装
apt remove nodejs -y
apt autoremove -y

# 重新安装
curl -fsSL https://deb.nodesource.com/setup_20.x | bash -
apt install nodejs -y
```

## 💡 推荐操作

**现在你可以：**

1. **继续安装 Node.js 18**（如果警告不影响你）：
   ```bash
   apt install nodejs -y
   ```

2. **或者改用 Node.js 20**（推荐）：
   ```bash
   curl -fsSL https://deb.nodesource.com/setup_20.x | bash -
   apt install nodejs -y
   ```

## ✅ 验证安装

安装完成后，运行：
```bash
node --version
npm --version
```

如果看到版本号，说明安装成功！

---

**总结：你看到的只是警告，不是错误。可以继续安装，或者改用 Node.js 20 更安全。** 🚀
