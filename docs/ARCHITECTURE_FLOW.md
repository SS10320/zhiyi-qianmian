# 五层架构交互流程图

## 1. 用户登录流程

```
用户请求登录
    ↓
[接入层] Gateway (8080)
    ├─ AuthFilter: 白名单放行
    ├─ RateLimitFilter: 限流检查
    └─ LoggingFilter: 记录日志
    ↓
[核心服务层] auth-service (8081)
    ├─ AuthController: 接收请求
    ├─ AuthService: 验证用户
    └─ UserMapper: 查询数据库
    ↓
[数据层]
    ├─ MySQL: 查询用户信息
    └─ Redis: 缓存用户会话
    ↓
[基础设施层]
    ├─ Nacos: 服务注册
    └─ Logback: 记录日志
    ↓
返回JWT令牌
```

## 2. 文本转译流程

```
用户提交转译请求
    ↓
[接入层] Gateway (8080)
    ├─ AuthFilter: 验证JWT令牌
    ├─ RateLimitFilter: 限流检查
    └─ 路由转发到 translation-service
    ↓
[核心服务层] translation-service (8082)
    ├─ TranslationController: 接收请求
    ├─ TranslationService: 业务处理
    │   ├─ 创建转译记录（状态：处理中）
    │   └─ 调用AI服务
    │       ↓
    │   [AI引擎层] ai-service (5000)
    │       ├─ ModelManager: 确保模型已加载
    │       ├─ InferenceEngine: 执行推理
    │       │   ├─ 构建提示词
    │       │   ├─ LLaMA 3推理
    │       │   └─ 提取转译结果
    │       └─ 返回转译文本
    │       ↓
    ├─ 更新转译记录（状态：成功）
    └─ TranslationRecordMapper: 保存数据
    ↓
[数据层]
    ├─ MySQL: 保存转译记录
    └─ Redis: 缓存转译结果（可选）
    ↓
[基础设施层]
    ├─ 日志记录
    └─ 监控上报
    ↓
返回转译结果
```

## 3. 异步转译流程

```
用户提交异步转译任务
    ↓
[接入层] Gateway
    └─ 路由转发
    ↓
[核心服务层] translation-service
    ├─ 创建任务记录
    └─ 调用AI服务提交任务
    ↓
[AI引擎层] ai-service
    ├─ TaskQueue: 提交到任务队列
    └─ Worker线程: 异步处理
        ├─ InferenceEngine: 执行转译
        └─ 保存结果
    ↓
用户轮询查询结果
    ↓
[AI引擎层] ai-service
    └─ TaskQueue: 返回任务结果
    ↓
[核心服务层] translation-service
    └─ 更新转译记录
    ↓
返回最终结果
```

## 4. 服务注册发现流程

```
服务启动
    ↓
[基础设施层] Nacos
    ├─ 服务注册
    │   ├─ 服务名: auth-service
    │   ├─ IP: 192.168.1.100
    │   └─ 端口: 8081
    └─ 健康检查
    ↓
[接入层] Gateway
    ├─ 从Nacos获取服务列表
    └─ 负载均衡选择实例
    ↓
请求转发到具体服务实例
```

## 5. 配置中心使用流程

```
应用启动
    ↓
[基础设施层] Nacos Config
    ├─ 读取配置
    │   ├─ application.yml
    │   └─ {service-name}-dev.yml
    └─ 动态刷新配置
    ↓
配置生效
    ├─ 数据库连接
    ├─ Redis连接
    └─ AI服务地址
```

## 6. 限流保护流程

```
大量请求涌入
    ↓
[接入层] Gateway
    └─ RateLimitFilter
        ├─ 获取客户端IP
        ├─ 构建限流Key: rate_limit:{ip}:{path}
        └─ Redis Lua脚本检查
            ├─ 未超限: 放行
            └─ 超限: 返回429错误
    ↓
保护后端服务
```

## 7. 异常处理流程

```
业务异常发生
    ↓
[核心服务层] Service
    └─ 抛出异常
    ↓
[基础设施层] GlobalExceptionHandler
    ├─ 捕获异常
    ├─ 记录日志
    └─ 返回统一错误响应
    ↓
用户收到友好错误提示
```

## 8. 缓存使用流程

```
查询转译记录
    ↓
[核心服务层] TranslationService
    ├─ 构建缓存Key
    └─ RedisUtil.get(key)
        ├─ 缓存命中: 直接返回
        └─ 缓存未命中
            ├─ 查询数据库
            ├─ 写入缓存
            └─ 返回结果
```

## 9. 分布式锁使用流程

```
并发转译请求
    ↓
[核心服务层] TranslationService
    └─ DistributedLock.tryLock()
        ├─ Redis SETNX操作
        ├─ 获取锁成功: 执行转译
        └─ 获取锁失败: 等待或返回
    ↓
转译完成
    └─ DistributedLock.unlock()
        └─ Redis Lua脚本释放锁
```

## 10. 监控健康检查流程

```
定时健康检查
    ↓
[基础设施层] Actuator
    ├─ /actuator/health
    │   ├─ 数据库连接检查
    │   ├─ Redis连接检查
    │   └─ 自定义健康检查
    └─ 返回健康状态
    ↓
Nacos服务发现
    └─ 更新服务健康状态
```

## 架构交互总结

### 请求流向
```
外部请求 → 接入层 → 核心服务层 → AI引擎层/数据层 → 基础设施层
```

### 数据流向
```
用户输入 → 业务处理 → 数据持久化 → 缓存加速 → 返回结果
```

### 服务调用
```
Gateway → Service → Feign Client → AI Service → Model → Result
```

### 基础设施支撑
```
Nacos: 服务注册发现、配置管理
Redis: 缓存、限流、分布式锁
MySQL: 数据持久化
Logback: 日志记录
Actuator: 监控健康检查
```
