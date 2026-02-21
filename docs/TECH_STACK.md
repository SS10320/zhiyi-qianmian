# 技术栈详细说明

## 前端技术栈

### Vue 3
- **版本**: 3.4.15
- **选择理由**: 
  - Composition API提供更好的逻辑复用
  - 性能优化，更小的包体积
  - 更好的TypeScript支持
- **官方文档**: https://vuejs.org/

### Vite
- **版本**: 5.0.11
- **选择理由**:
  - 极速的开发服务器启动
  - 基于ESM的HMR
  - 优化的生产构建
- **官方文档**: https://vitejs.dev/

### TypeScript
- **版本**: 5.3.3
- **选择理由**:
  - 类型安全，减少运行时错误
  - 更好的IDE支持
  - 提升代码可维护性

### Element Plus
- **版本**: 2.5.4
- **选择理由**:
  - 丰富的组件库
  - 完善的文档
  - 活跃的社区
- **官方文档**: https://element-plus.org/

### Pinia
- **版本**: 2.1.7
- **选择理由**:
  - Vue 3官方推荐的状态管理
  - 更简洁的API
  - 更好的TypeScript支持

## 后端技术栈

### Spring Boot
- **版本**: 3.2.0
- **选择理由**:
  - 快速开发
  - 自动配置
  - 丰富的生态
- **官方文档**: https://spring.io/projects/spring-boot

### Spring Cloud Alibaba
- **版本**: 2022.0.0.0
- **组件**:
  - **Nacos**: 服务注册与配置中心
  - **Sentinel**: 流量控制与熔断降级
  - **Gateway**: API网关
  - **OpenFeign**: 服务间调用
- **选择理由**:
  - 阿里云开源，国内使用广泛
  - 完善的微服务解决方案
  - 中文文档丰富
- **官方文档**: https://github.com/alibaba/spring-cloud-alibaba

### MyBatis Plus
- **版本**: 3.5.5
- **选择理由**:
  - 简化CRUD操作
  - 代码生成器
  - 分页插件
- **官方文档**: https://baomidou.com/

### Druid
- **版本**: 1.2.20
- **选择理由**:
  - 数据库连接池
  - SQL监控
  - 性能统计
- **官方文档**: https://github.com/alibaba/druid

## AI技术栈

### LLaMA 3
- **模型**: Meta LLaMA 3
- **选择理由**:
  - 强大的语言理解能力
  - 支持多语言
  - 可微调适配特定场景
- **模型信息**: https://ai.meta.com/llama/

### Transformers
- **版本**: 4.36.0+
- **选择理由**:
  - Hugging Face官方库
  - 丰富的预训练模型
  - 易于使用
- **官方文档**: https://huggingface.co/docs/transformers

### PyTorch
- **版本**: 2.1.0+
- **选择理由**:
  - 深度学习主流框架
  - 动态计算图
  - 丰富的生态
- **官方文档**: https://pytorch.org/

### Flask
- **版本**: 3.0.0+
- **选择理由**:
  - 轻量级Web框架
  - 易于部署
  - Python生态成熟
- **官方文档**: https://flask.palletsprojects.com/

## 基础设施

### Nacos
- **版本**: 2.3.0
- **用途**:
  - 服务注册与发现
  - 配置中心
  - 动态配置管理
- **官方文档**: https://nacos.io/

### MySQL
- **版本**: 8.0
- **选择理由**:
  - 成熟稳定
  - 性能优秀
  - 生态丰富
- **官方文档**: https://dev.mysql.com/

### Redis
- **版本**: 7.0
- **选择理由**:
  - 高性能缓存
  - 支持多种数据结构
  - 分布式锁
- **官方文档**: https://redis.io/

### Docker
- **用途**: 容器化部署
- **选择理由**:
  - 环境一致性
  - 易于部署
  - 资源隔离
- **官方文档**: https://www.docker.com/

## 开发工具

### Maven
- **用途**: Java项目构建
- **版本**: 3.8+

### npm / pnpm
- **用途**: 前端包管理
- **推荐**: 使用pnpm提升安装速度

### Git
- **用途**: 版本控制
- **推荐工作流**: Git Flow

## 版本兼容性

### Spring Boot 3.x 要求
- Java 17+
- Spring Framework 6.x
- Jakarta EE 9+ (不再使用javax)

### Vue 3 要求
- Node.js 16+
- 现代浏览器支持ES6+

### Python AI服务要求
- Python 3.9+
- PyTorch 2.1+ (需要CUDA 11.8+ for GPU)

## 性能优化建议

### 前端
- 使用Vite的代码分割
- 按需加载Element Plus组件
- 图片懒加载
- 路由懒加载

### 后端
- 数据库连接池优化
- Redis缓存热点数据
- 异步处理耗时操作
- 使用Sentinel限流

### AI服务
- GPU加速推理
- 模型量化减少内存占用
- 批量处理提升吞吐
- 使用模型缓存

## 安全考虑

1. **JWT令牌**: 使用安全的密钥和过期时间
2. **HTTPS**: 生产环境必须使用HTTPS
3. **SQL注入**: 使用MyBatis参数化查询
4. **XSS防护**: 前端输入验证和转义
5. **CORS配置**: 限制允许的源
6. **敏感信息**: 使用环境变量，不提交到代码库
