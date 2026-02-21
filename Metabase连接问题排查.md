# Metabase 连接 MySQL 问题排查

## 问题：Access denied for user 'root'

如果按照上述步骤仍然无法连接，可能是 MySQL 权限问题。

## 解决方案

### 1. 检查 MySQL 是否允许远程连接

连接到 MySQL，检查 root 用户的权限：

```sql
-- 查看 root 用户权限
SELECT user, host FROM mysql.user WHERE user='root';

-- 如果 host 只有 'localhost'，需要添加 '%' 或 '172.%' 允许 Docker 容器连接
CREATE USER 'root'@'172.%' IDENTIFIED BY 'rt10320A@';
GRANT ALL PRIVILEGES ON zhiyi_qianmian.* TO 'root'@'172.%';
FLUSH PRIVILEGES;
```

### 2. 或者创建专用用户（推荐）

```sql
-- 创建 Metabase 专用用户
CREATE USER 'metabase'@'%' IDENTIFIED BY 'metabase_password';
GRANT SELECT, SHOW VIEW ON zhiyi_qianmian.* TO 'metabase'@'%';
FLUSH PRIVILEGES;
```

然后在 Metabase 中使用：
- 用户名：`metabase`
- 密码：`metabase_password`

### 3. 检查 MySQL 绑定地址

确保 MySQL 监听所有接口，而不仅仅是 localhost：

编辑 MySQL 配置文件（通常在 `my.ini` 或 `my.cnf`）：
```ini
[mysqld]
bind-address = 0.0.0.0
```

然后重启 MySQL 服务。

### 4. 检查防火墙

确保端口 3307 没有被防火墙阻止。

### 5. 测试连接

使用 MySQL 客户端测试连接：

```bash
mysql -h host.docker.internal -P 3307 -u root -p
```

如果这个命令可以连接，Metabase 也应该可以连接。
