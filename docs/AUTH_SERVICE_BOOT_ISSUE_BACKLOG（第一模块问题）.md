### auth-service 启动问题（暂缓处理）总结

#### 1. 当前现象
- 使用 `mvn -DskipTests spring-boot:run` 启动 `auth-service` 时，应用在创建 Spring 容器阶段失败。
- 控制台与 `logs/application.log` 中多次出现相同异常：
  - `java.lang.IllegalArgumentException: Invalid value type for attribute 'factoryBeanObjectType': java.lang.String`
  - 异常栈始终停留在 `FactoryBeanRegistrySupport.getTypeForFactoryBeanFromAttributes`，未指明具体 Bean 名称。

#### 2. 已完成的尝试与改动（保持不再回滚）
- **依赖和功能降级**
  - 移除短信重置、真实微信支付调用、真实 JWT 解析，仅保留：
    - 手机号 + 密码登录 / 注册 / 修改密码
    - 图形验证码（Kaptcha）——已从 Redis 改为内存 Map 存储
  - `JwtUtil` 改为简单的“开发环境令牌”生成工具，不依赖 jjwt。
- **Redis 相关处理**
  - `auth-service/pom.xml` 删除 `spring-boot-starter-data-redis` 依赖。
  - `spring.autoconfigure.exclude` 和 `@SpringBootApplication(exclude = {RedisAutoConfiguration, RedisRepositoriesAutoConfiguration})` 双重关闭 Redis 自动配置。
  - 图形验证码 `CaptchaService` 改用本地内存 Map（带过期时间），不再使用 `StringRedisTemplate`。
  - `common/pom.xml` 删除 `spring-boot-starter-data-redis` 依赖。
  - `common` 模块中的 `RedisConfig`、`RedisUtil`、`DistributedLock` 全部改为**占位实现**，不再创建 `RedisTemplate` 或调用 Redis API。
- **配置文件整理**
  - `auth-service/src/main/resources/application.yml` 结构调整：
    - 顶层只保留一个 `logging:` 块，修复 YAML duplicate key 报错。
    - `spring.cloud.nacos`、`spring.datasource` 等配置回归到 `spring:` 下，避免缩进错误。

#### 3. 仍然存在的问题（未来排查方向）
- 在完成上述降级和清理后，`auth-service` 依然会在启动时抛出同样的 `factoryBeanObjectType` 异常。
- 日志中仍可见：
  - `Multiple Spring Data modules found, entering strict repository configuration mode.`
  - 说明还有某个 Spring Data 相关的自动配置或第三方 Starter 参与了 Bean 扫描。
- 暂未精确定位到是哪一个 Starter / Bean 定义触发该 Bug。

#### 4. 建议的后续排查步骤（未来有精力再做）
1. **最小化依赖法**  
   - 临时创建一个仅依赖 `spring-boot-starter-web + mybatis-plus + druid` 的“极简 auth-service”分支，逐个恢复依赖，观察何时重新触发该异常：
     - 先加 `common` 模块依赖；
     - 再加 `wechatpay-java`；
     - 最后再加其他 starter（如 Nacos 等）。
   - 一旦复现错误，即可明确是哪个依赖链引入了问题。
2. **使用 Spring Boot 条件报告 / Actuator**  
   - 在极简复现工程中打开 `debug` 和 `conditions` 报告，结合 `--debug` 启动查看：
     - 哪些 `AutoConfiguration` 被启用；
     - 哪个配置类/FactoryBean 与 Spring Data 的 `FactoryBeanRegistrySupport` 交互。
3. **版本对齐与升级**  
   - 参考 Spring 官方兼容矩阵，统一对齐：
     - Spring Boot 3.2.x
     - Spring Cloud 2023.x
     - Spring Cloud Alibaba 对应兼容版本  
   - 特别关注涉及 Spring Data 的 Starter（例如某些第三方支付、分布式锁或缓存 Starter）。

#### 5. 暂缓处理的决定
- 由于该问题已消耗较多时间，且与当前“用户认证 + 前后端交互”功能直接关联不大（功能已通过内存实现可继续开发），决定：
  - **将该问题记录为技术债，暂不继续排查**；
  - 后续在进行生产级部署与性能优化阶段，结合依赖升级与中间件选型再统一解决。

---

### 下一步开发建议（Phase 1 剩余模块）

- **API 网关与路由配置（gateway 服务）**
  - 目标：前端只访问网关，由网关转发到 `auth-service` / 其他服务。
  - 基础任务：
    - 启动 `gateway` 服务（可暂时关闭与 Redis 相关的配置）。
    - 在网关中配置 `/api/auth/**` 路由到 `auth-service`（8081）。
    - 为登录 / 注册接口预留统一的前缀（例如 `/api/auth/login`、`/api/auth/register`）。
  - 加分项（可以放到后面）：
    - 统一的跨域配置（CORS）。
    - 简单的请求日志 / TraceId。

