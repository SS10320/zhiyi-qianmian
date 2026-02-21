# 🏗️ 品牌管理服务 (brand-service) 构建指南

## ✅ 已完成的配置修复

### 1. 依赖配置修复

**文件：** `backend/brand-service/pom.xml`

**修复内容：**
- ✅ 移除 Nacos Config 依赖（避免 factoryBeanObjectType 错误）
- ✅ 在 Nacos Discovery 中排除 Redis 相关传递依赖
- ✅ 移除重复的 common 依赖

### 2. 应用配置修复

**文件：** `backend/brand-service/src/main/resources/application.yml`

**修复内容：**
- ✅ 注释 Nacos Config 配置
- ✅ 添加 Redis 自动配置排除
- ✅ 修复数据库端口：`3306` → `3307`
- ✅ 修复数据库密码：`root` → `rt10320A@`

### 3. 启动类配置

**文件：** `backend/brand-service/src/main/java/com/zhiyiqianmian/brand/BrandServiceApplication.java`

**修复内容：**
- ✅ 添加 Redis 相关自动配置排除
- ✅ 保留 `@EnableDiscoveryClient` 注解

## 服务配置

### 基本信息
- **端口：** 8083
- **服务名：** brand-service
- **Nacos 地址：** localhost:8848
- **数据库：** localhost:3307/zhiyi_qianmian

### Gateway 路由
- **路径：** `/api/brand/**`
- **目标服务：** `lb://brand-service`

## 构建步骤

### 方法 1：使用构建脚本（推荐）

```cmd
BUILD_BRAND_SERVICE.cmd
```

### 方法 2：手动构建

#### 步骤 1：编译

```cmd
cd backend
mvn clean install -pl brand-service -DskipTests
```

#### 步骤 2：启动

```cmd
mvn -pl brand-service spring-boot:run
```

## 验证步骤

### 1. 检查编译

编译成功后应该看到：
```
[INFO] BUILD SUCCESS
```

### 2. 检查启动

启动成功后应该看到：
```
Started BrandServiceApplication in X.XXX seconds
```

### 3. 检查端口

```cmd
netstat -an | findstr ":8083"
```

应该看到 `LISTENING` 状态。

### 4. 检查 Nacos 注册

1. 访问：`http://localhost:8848/nacos`
2. 用户名：`nacos`，密码：`nacos`
3. 查看"服务列表"，应该看到 `brand-service`

### 5. 测试 Gateway 路由

```bash
# 通过 Gateway 访问
curl http://localhost:8080/api/brand/health

# 直接访问服务
curl http://localhost:8083/health
```

## 预期结果

### ✅ 成功标志

1. **编译成功** - 没有错误
2. **启动成功** - 看到 `Started BrandServiceApplication`
3. **没有 factoryBeanObjectType 错误** - 已排除 Redis 依赖
4. **服务注册到 Nacos** - 在 Nacos 控制台看到 `brand-service`
5. **端口监听** - 8083 端口在监听

### ❌ 如果失败

#### 情况 1：factoryBeanObjectType 错误

**解决：** 确认已排除所有 Redis 相关依赖和自动配置

#### 情况 2：数据库连接失败

**检查：**
- Docker MySQL 是否运行
- 端口是否正确（3307）
- 密码是否正确（rt10320A@）

#### 情况 3：Nacos 连接失败

**检查：**
- Nacos 是否运行
- 地址是否正确（localhost:8848）

## 下一步

构建成功后：
1. ✅ 测试服务启动
2. ✅ 验证 Nacos 注册
3. ✅ 测试 Gateway 路由
4. ✅ 测试 API 接口

## 相关文档

- `CURRENT_PROGRESS.md` - 项目整体进度
- `UPGRADE_SPRING_CLOUD_ALIBABA.md` - 版本升级说明
