# API网关与服务注册发现实现文档

## 一、API网关实现

### 1.1 网关路由配置

网关服务（gateway-service）作为所有外部请求的统一入口，负责路由转发到各个微服务。

#### 路由规则

```yaml
routes:
  - id: auth-service
    uri: lb://auth-service          # 使用负载均衡
    predicates:
      - Path=/api/auth/**           # 路径匹配
    filters:
      - StripPrefix=1               # 去除前缀/api
```

#### 路由列表

| 路由ID | 目标服务 | 路径规则 | 说明 |
|--------|---------|---------|------|
| auth-service | auth-service:8081 | /api/auth/** | 认证服务 |
| translation-service | translation-service:8082 | /api/translation/** | 转译服务 |
| brand-service | brand-service:8083 | /api/brand/** | 品牌服务 |
| data-service | data-service:8084 | /api/data/** | 数据服务 |

### 1.2 认证过滤器（AuthFilter）

#### 功能
- JWT令牌验证
- 用户信息提取
- 白名单路径放行

#### 白名单路径
```java
- /api/auth/login          // 登录接口
- /api/auth/register      // 注册接口
- /api/auth/health        // 健康检查
- /actuator/**            // 监控端点
- /gateway/**             // 网关管理接口
```

#### 工作流程

```
请求进入
  ↓
检查是否在白名单
  ↓ 是 → 直接放行
  ↓ 否
提取JWT Token
  ↓
验证Token有效性
  ↓ 无效 → 返回401
  ↓ 有效
提取用户信息
  ↓
添加到请求头（X-User-Id, X-User-Name）
  ↓
转发到下游服务
```

#### 代码实现

```java
@Component
public class AuthFilter implements GlobalFilter, Ordered {
    @Autowired
    private JwtUtil jwtUtil;
    
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        // 1. 检查白名单
        // 2. 提取Token
        // 3. 验证Token
        // 4. 提取用户信息
        // 5. 添加到请求头
        // 6. 转发请求
    }
}
```

### 1.3 限流过滤器（RateLimitFilter）

#### 功能
- 基于Redis的分布式限流
- IP + 路径维度的限流控制
- 防止系统过载

#### 限流策略

```java
限流Key: rate_limit:{ip}:{path}
限流规则: 每分钟100次请求
窗口时间: 60秒
```

#### Redis Lua脚本

```lua
local key = KEYS[1]
local limit = tonumber(ARGV[1])
local window = tonumber(ARGV[2])
local current = redis.call('INCR', key)
if current == 1 then
    redis.call('EXPIRE', key, window)
end
if current > limit then
    return 0
end
return 1
```

#### 响应码
- **200**: 请求通过
- **429**: 请求过于频繁

### 1.4 日志过滤器（LoggingFilter）

#### 功能
- 记录请求路径、方法、IP
- 记录响应状态码、耗时
- 异步日志输出

#### 日志格式

```
请求开始: POST /api/translation/translate from 192.168.1.100
请求完成: POST /api/translation/translate status=200 duration=1234ms
```

### 1.5 JWT工具类（JwtUtil）

#### 功能
- Token验证
- 用户信息提取
- Token解析

#### 方法

```java
// 验证Token
boolean validateToken(String token)

// 获取用户ID
String getUserId(String token)

// 获取用户名
String getUsername(String token)
```

## 二、服务注册发现（Nacos）

### 2.1 Nacos配置

#### 服务注册配置

```yaml
spring:
  cloud:
    nacos:
      discovery:
        server-addr: localhost:8848    # Nacos服务器地址
        namespace: public              # 命名空间
        group: DEFAULT_GROUP           # 分组
```

#### 配置中心配置

```yaml
spring:
  cloud:
    nacos:
      config:
        server-addr: localhost:8848
        file-extension: yml            # 配置文件格式
        namespace: public
        group: DEFAULT_GROUP
```

### 2.2 服务注册流程

```
服务启动
  ↓
@EnableDiscoveryClient注解生效
  ↓
连接Nacos服务器
  ↓
注册服务信息
  ├─ 服务名: {spring.application.name}
  ├─ IP地址: 本机IP
  ├─ 端口: {server.port}
  └─ 健康检查: /actuator/health
  ↓
定期发送心跳
  ↓
Nacos更新服务状态
```

### 2.3 服务发现流程

```
Gateway需要调用服务
  ↓
从Nacos获取服务列表
  ↓
负载均衡选择实例
  ├─ 轮询（Round Robin）
  ├─ 随机（Random）
  └─ 权重（Weight）
  ↓
发起HTTP请求
```

### 2.4 已注册服务列表

| 服务名 | 端口 | 说明 |
|--------|------|------|
| gateway-service | 8080 | API网关 |
| auth-service | 8081 | 认证服务 |
| translation-service | 8082 | 转译服务 |
| brand-service | 8083 | 品牌服务 |
| data-service | 8084 | 数据服务 |

### 2.5 Nacos控制台

访问地址: http://localhost:8848/nacos

默认账号: `nacos/nacos`

#### 功能
- 服务列表查看
- 服务详情查看
- 配置管理
- 命名空间管理

## 三、使用示例

### 3.1 用户登录流程

```bash
# 1. 用户登录（不需要Token）
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin",
    "password": "123456"
  }'

# 响应
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "userId": 1,
    "username": "admin",
    "expiration": 86400000
  }
}
```

### 3.2 转译请求流程

```bash
# 2. 使用Token访问转译接口
curl -X POST http://localhost:8080/api/translation/translate \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..." \
  -d '{
    "sourceText": "这是一个测试",
    "sourceLang": "zh",
    "targetLang": "en"
  }'
```

### 3.3 网关管理接口

```bash
# 健康检查
curl http://localhost:8080/gateway/health

# 查看所有注册的服务
curl http://localhost:8080/gateway/services

# 查看路由配置
curl http://localhost:8080/gateway/routes
```

## 四、配置说明

### 4.1 网关配置

```yaml
server:
  port: 8080

spring:
  application:
    name: gateway-service
  cloud:
    gateway:
      routes:
        # 路由配置
      globalcors:
        # 跨域配置
```

### 4.2 JWT配置

```yaml
jwt:
  secret: zhiyiqianmian2024secretkey  # 密钥（生产环境需修改）
```

### 4.3 Redis配置

```yaml
spring:
  data:
    redis:
      host: localhost
      port: 6379
      timeout: 3000ms
```

## 五、测试验证

### 5.1 验证服务注册

1. 启动Nacos: `docker-compose up -d nacos`
2. 启动各个服务
3. 访问Nacos控制台: http://localhost:8848/nacos
4. 查看"服务管理" -> "服务列表"

### 5.2 验证网关路由

1. 启动Gateway服务
2. 访问: http://localhost:8080/gateway/routes
3. 查看路由配置是否正确

### 5.3 验证认证功能

1. 访问需要认证的接口（不带Token）
2. 应该返回401错误
3. 登录获取Token后，使用Token访问
4. 应该正常返回数据

### 5.4 验证限流功能

1. 快速发送大量请求
2. 超过限流阈值后应返回429错误
3. 等待一段时间后应恢复正常

## 六、常见问题

### 6.1 服务注册失败

**原因**:
- Nacos服务未启动
- 网络连接问题
- 配置错误

**解决**:
- 检查Nacos是否运行: `docker ps`
- 检查配置中的Nacos地址
- 查看服务启动日志

### 6.2 Token验证失败

**原因**:
- Token已过期
- Token格式错误
- 密钥不匹配

**解决**:
- 检查Token是否过期
- 确认网关和认证服务使用相同的密钥
- 查看日志获取详细错误信息

### 6.3 路由转发失败

**原因**:
- 目标服务未注册
- 服务名不匹配
- 网络问题

**解决**:
- 检查目标服务是否在Nacos中注册
- 确认路由配置中的服务名正确
- 检查服务是否正常运行

## 七、最佳实践

1. **生产环境配置**
   - 修改JWT密钥
   - 限制CORS允许的源
   - 配置更严格的限流规则

2. **安全建议**
   - 使用HTTPS
   - Token设置合理的过期时间
   - 定期轮换密钥

3. **性能优化**
   - 使用Redis集群
   - 配置连接池
   - 启用响应式编程

4. **监控告警**
   - 监控网关QPS
   - 监控限流触发次数
   - 监控服务注册状态
