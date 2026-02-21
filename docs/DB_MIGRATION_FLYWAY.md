# 数据库迁移（Flyway）落地说明

## 目标

把原先的 `docker/init-sql/*.sql` 的“手动初始化”模式升级为 **Flyway 版本化迁移**，实现：

- 任何环境启动服务即可自动建表（按版本顺序）
- 后续表结构演进（新增字段/索引/表）可追溯、可回滚（按策略）
- 避免多人协作时“我这能跑你那不能跑”的数据库漂移

## 当前实现（已接入）

- 已在 `auth-service` 接入 Flyway（`flyway-core` + `flyway-mysql`）
- 迁移脚本目录：`backend/auth-service/src/main/resources/db/migration/`
- 初始迁移：`V1__init_base.sql`（包含 `sys_user` + 最小 `brand` + 最小 `translation_record`）

## 种子数据（可选导入）

我们已将示例/种子数据拆分为单独目录：

- `backend/auth-service/src/main/resources/db/seed/`
  - `V1000__seed_data.sql`

默认 **不会** 导入种子数据。只有当 Flyway locations 包含 `classpath:db/seed` 时才会执行。

### 开发环境自动导入

项目已提供 `application-dev.yml`：

- `spring.flyway.locations=classpath:db/migration,classpath:db/seed`

启动时带上 `dev` profile 即可：

- `SPRING_PROFILES_ACTIVE=dev`

也可以直接使用脚本（在 `backend/auth-service` 目录下）：

- Windows PowerShell：
  - `.\scripts\run-auth-with-seed-dev.ps1`
- Linux / macOS：
  - `bash ./scripts/run-auth-with-seed-dev.sh`

### 生产环境一次性可选导入

如果你希望生产环境也导入一次示例数据，可以临时设置：

- `SPRING_FLYWAY_LOCATIONS=classpath:db/migration,classpath:db/seed`

跑完后再恢复为默认（只保留 `classpath:db/migration`）。

同样提供了脚本示例（建议在“临时导入一次”时使用）：

- Windows PowerShell：
  - `.\scripts\run-auth-with-seed-once.ps1`
- Linux / macOS：
  - `bash ./scripts/run-auth-with-seed-once.sh`

## 重要说明

Flyway **不会自动创建数据库**（schema）。你需要先创建库：

- 数据库名：`zhiyi_qianmian`
- 字符集：`utf8mb4`

示例（MySQL）：

```sql
CREATE DATABASE IF NOT EXISTS `zhiyi_qianmian`
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;
```

## 如何运行

### 方式 A：直接启动 `auth-service`（推荐）

当 `spring.flyway.enabled=true` 时，服务启动会自动执行迁移。

### 方式 B：仅执行迁移（后续可加 Maven 插件）

当前项目未加 Flyway Maven 插件；如你希望“只迁移不启动服务”，我们可以下一步补上。

## 配置位置

`backend/auth-service/src/main/resources/application.yml`：

- `spring.flyway.locations=classpath:db/migration`
- `spring.flyway.baseline-on-migrate=true`（兼容已有数据库场景）
- `spring.flyway.table=flyway_schema_history`

## 下一步（我们接下来要做的）

1. 把 `docker/init-sql/` 的各模块脚本逐个转为迁移文件：
   - `V2__translation_schema.sql`
   - `V3__brand_schema.sql`
   - `V4__copywriting_schema.sql`
   - `V5__compliance_schema.sql`
   - `...`
2. 解决“同一张表在多个脚本里重复定义”的问题（合并/拆分为 *create* + *alter*）
3. 规划生产策略：
   - 新环境：从 V1 全量执行
   - 老环境：baseline 后从最新版本开始追赶

