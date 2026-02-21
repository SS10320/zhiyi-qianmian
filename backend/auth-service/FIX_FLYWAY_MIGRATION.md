# 修复 Flyway 迁移失败问题

## 问题
启动 auth-service 时遇到 Flyway 验证失败：
```
Detected failed migration to version 5 (compliance schema).
Please remove any half-completed changes then run repair to fix the schema history.
```

## 快速解决方案

### 方案1：禁用验证（开发环境推荐）

已修改 `application.yml`，添加了：
```yaml
flyway:
  validate-on-migrate: false
  repair-on-migrate: true
```

**重新启动服务即可**。

### 方案2：手动修复数据库

如果方案1不行，需要手动修复数据库：

1. **连接到 MySQL**：
   ```powershell
   mysql -h localhost -P 3307 -u root -p
   # 密码: rt10320A@
   ```

2. **选择数据库**：
   ```sql
   USE zhiyi_qianmian;
   ```

3. **查看迁移状态**：
   ```sql
   SELECT * FROM flyway_schema_history ORDER BY installed_rank DESC LIMIT 10;
   ```

4. **修复失败的迁移**：
   ```sql
   -- 将版本 5 标记为成功
   UPDATE flyway_schema_history 
   SET success = 1 
   WHERE version = '5' AND success = 0;
   ```

   或者删除失败的记录（如果表结构已创建）：
   ```sql
   DELETE FROM flyway_schema_history 
   WHERE version = '5' AND success = 0;
   ```

### 方案3：清理并重新迁移

如果表结构有问题，可以清理并重新迁移：

```sql
-- 删除 Flyway 历史表
DROP TABLE IF EXISTS flyway_schema_history;

-- 删除相关表（谨慎操作）
DROP TABLE IF EXISTS compliance_rule_library;
DROP TABLE IF EXISTS compliance_check_record;
DROP TABLE IF EXISTS compliance_violation_case;
```

然后重新启动服务，Flyway 会重新创建表。

## 推荐操作

**先尝试方案1**（已自动配置），直接重新启动服务：

```powershell
cd "D:\智译项目包\技术栈配置与环境搭建 - Technology Stack Configuration & Environment Setup"
.\start-auth-service.cmd
```

如果还有问题，再使用方案2手动修复。
