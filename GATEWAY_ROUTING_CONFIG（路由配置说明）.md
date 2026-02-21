# 🌐 Gateway 路由配置说明

## ✅ 路由配置已完成

### 当前路由配置

**文件：** `backend/gateway/src/main/resources/application.yml`

#### 1. auth-service 路由 ✅
```yaml
- id: auth-service
  uri: lb://auth-service
  predicates:
    - Path=/api/auth/**
```

**说明：**
- 路径：`/api/auth/**` → 转发到 `auth-service`
- 使用负载均衡：`lb://auth-service`（通过 Nacos 服务发现）
- 示例：`http://localhost:8080/api/auth/health` → `http://auth-service:8081/health`

#### 2. translation-service 路由 ✅
```yaml
- id: translation-service
  uri: lb://translation-service
  predicates:
    - Path=/api/translation/**
```

#### 3. brand-service 路由 ✅
```yaml
- id: brand-service
  uri: lb://brand-service
  predicates:
    - Path=/api/brand/**
```

#### 4. data-service 路由 ✅
```yaml
- id: data-service
  uri: lb://data-service
  predicates:
    - Path=/api/data/**
```

## 路由工作原理

### 1. 服务发现
- Gateway 通过 Nacos Discovery 发现服务
- `lb://auth-service` 表示使用负载均衡，从 Nacos 获取 `auth-service` 的实例列表

### 2. 路径匹配
- `Path=/api/auth/**` 匹配所有以 `/api/auth/` 开头的请求
- Gateway 会**保留完整路径**转发给后端服务

### 3. 路径转发示例

**请求：** `GET http://localhost:8080/api/auth/health`

**转发过程：**
1. Gateway 接收请求：`/api/auth/health`
2. 匹配路由：`auth-service`（路径 `/api/auth/**`）
3. 从 Nacos 获取 `auth-service` 实例（例如：`localhost:8081`）
4. 转发请求：`http://localhost:8081/api/auth/health`

**注意：** 如果 auth-service 的接口是 `/health`（没有 `/api/auth` 前缀），需要配置路径重写。

## 路径重写配置（如果需要）

如果后端服务的接口路径与 Gateway 路径不一致，需要添加 `RewritePath` 过滤器：

```yaml
- id: auth-service
  uri: lb://auth-service
  predicates:
    - Path=/api/auth/**
  filters:
    - RewritePath=/api/auth/(?<segment>.*), /$\{segment}
```

**效果：**
- 请求：`/api/auth/health` → 转发为：`/health`
- 请求：`/api/auth/user/login` → 转发为：`/user/login`

## 当前配置检查

### ✅ 已配置
- [x] auth-service 路由
- [x] translation-service 路由
- [x] brand-service 路由
- [x] data-service 路由
- [x] CORS 配置
- [x] 全局过滤器配置

### ⚠️ 需要注意

1. **路径前缀一致性**
   - Gateway 路径：`/api/auth/**`
   - auth-service 实际接口路径需要确认
   - 如果不一致，需要添加 `RewritePath` 过滤器

2. **服务注册名称**
   - Gateway 配置：`lb://auth-service`
   - auth-service 注册名：`auth-service`（在 `application.yml` 中 `spring.application.name`）
   - 必须一致！

## 测试路由

### 1. 启动服务
```cmd
# 启动 Gateway
cd backend
mvn -pl gateway spring-boot:run

# 启动 auth-service（另一个终端）
mvn -pl auth-service spring-boot:run
```

### 2. 测试请求

**通过 Gateway 访问：**
```bash
curl http://localhost:8080/api/auth/health
```

**直接访问 auth-service：**
```bash
curl http://localhost:8081/health
```

### 3. 检查路由列表

访问 Gateway 的路由信息：
```bash
curl http://localhost:8080/gateway/routes
```

## 常见问题

### Q: 404 Not Found
**原因：** 
- 服务未注册到 Nacos
- 路径不匹配
- 服务未启动

**解决：**
1. 检查 Nacos 控制台，确认服务已注册
2. 检查路径配置是否正确
3. 检查服务是否启动

### Q: 502 Bad Gateway
**原因：**
- 服务实例不可用
- 服务已注册但无法连接

**解决：**
1. 检查服务是否正常运行
2. 检查服务端口是否正确
3. 检查网络连接

### Q: 路径不匹配
**原因：**
- Gateway 路径与后端服务路径不一致

**解决：**
- 添加 `RewritePath` 过滤器
- 或修改后端服务路径

## 下一步

1. ✅ 路由配置已完成
2. ⏳ 测试 Gateway 启动
3. ⏳ 测试 auth-service 启动
4. ⏳ 测试路由转发功能
