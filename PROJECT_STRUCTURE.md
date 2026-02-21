# 项目结构说明

## 目录结构

```
.
├── frontend/                    # Vue3 前端项目
│   ├── src/
│   │   ├── views/              # 页面组件
│   │   │   ├── Home.vue        # 首页
│   │   │   └── Login.vue       # 登录页
│   │   ├── router/             # 路由配置
│   │   │   └── index.ts
│   │   ├── store/              # 状态管理
│   │   │   └── index.ts
│   │   ├── utils/              # 工具函数
│   │   │   └── request.ts      # Axios封装
│   │   ├── App.vue             # 根组件
│   │   └── main.ts             # 入口文件
│   ├── package.json            # 依赖配置
│   ├── vite.config.ts          # Vite配置
│   ├── tsconfig.json           # TypeScript配置
│   └── index.html              # HTML模板
│
├── backend/                     # Spring Cloud Alibaba 后端项目
│   ├── pom.xml                 # 父POM文件
│   ├── common/                 # 通用模块
│   │   └── src/main/java/com/zhiyiqianmian/common/
│   │       └── result/         # 统一响应结果
│   │           └── Result.java
│   ├── gateway/                # API网关服务
│   │   └── src/main/java/com/zhiyiqianmian/gateway/
│   │       └── GatewayApplication.java
│   ├── auth-service/           # 认证授权服务
│   │   └── src/main/java/com/zhiyiqianmian/auth/
│   │       └── AuthServiceApplication.java
│   ├── translation-service/    # 转译核心服务
│   │   └── src/main/java/com/zhiyiqianmian/translation/
│   │       └── TranslationServiceApplication.java
│   ├── brand-service/          # 品牌管理服务
│   │   └── src/main/java/com/zhiyiqianmian/brand/
│   │       └── BrandServiceApplication.java
│   └── data-service/           # 数据分析服务
│       └── src/main/java/com/zhiyiqianmian/data/
│           └── DataServiceApplication.java
│
├── ai-service/                  # AI模型服务（Python）
│   ├── app.py                  # Flask应用主文件
│   ├── requirements.txt        # Python依赖
│   ├── Dockerfile              # Docker镜像配置
│   └── README.md               # AI服务说明
│
├── docker/                      # Docker容器化配置
│   ├── docker-compose.yml      # 服务编排配置
│   ├── init-sql/               # 数据库初始化脚本
│   │   └── init.sql
│   └── README.md               # Docker使用说明
│
├── docs/                        # 项目文档
│   ├── ARCHITECTURE.md         # 架构文档
│   ├── QUICK_START.md          # 快速启动指南
│   └── TECH_STACK.md           # 技术栈说明
│
├── README.md                    # 项目说明
├── .gitignore                   # Git忽略配置
└── PROJECT_STRUCTURE.md         # 本文件
```

## 模块说明

### 前端模块 (frontend)
- **技术栈**: Vue 3 + TypeScript + Vite + Element Plus
- **端口**: 3000
- **主要功能**:
  - 用户界面展示
  - 品牌管理界面
  - 转译任务管理
  - 数据分析面板

### 后端模块 (backend)

#### 网关服务 (gateway)
- **端口**: 8080
- **功能**: API网关、路由转发、统一认证

#### 认证服务 (auth-service)
- **端口**: 8081
- **功能**: 用户认证、权限管理、JWT令牌

#### 转译服务 (translation-service)
- **端口**: 8082
- **功能**: 转译核心逻辑、调用AI服务

#### 品牌服务 (brand-service)
- **端口**: 8083
- **功能**: 品牌管理、风格配置

#### 数据服务 (data-service)
- **端口**: 8084
- **功能**: 数据分析、统计报表

### AI服务模块 (ai-service)
- **技术栈**: Python + Flask + PyTorch + Transformers
- **端口**: 5000
- **功能**: LLaMA 3模型推理、智能转译

### 基础设施 (docker)
- **Nacos**: 服务注册与配置中心 (8848)
- **MySQL**: 数据库 (3306)
- **Redis**: 缓存 (6379)

## 开发规范

### 命名规范
- **Java类**: 大驼峰 (PascalCase)
- **Java方法/变量**: 小驼峰 (camelCase)
- **常量**: 全大写下划线 (UPPER_SNAKE_CASE)
- **数据库表**: 小写下划线 (snake_case)
- **前端组件**: 大驼峰 (PascalCase)
- **前端文件**: 小驼峰 (camelCase)

### 代码组织
- **按功能模块划分**: 每个服务独立模块
- **分层架构**: Controller -> Service -> Mapper
- **统一响应**: 使用Result统一封装
- **异常处理**: 全局异常处理器

### Git提交规范
- `feat`: 新功能
- `fix`: 修复bug
- `docs`: 文档更新
- `style`: 代码格式调整
- `refactor`: 重构
- `test`: 测试相关
- `chore`: 构建/工具相关

## 下一步开发建议

1. **完善认证服务**: 实现用户注册、登录、JWT生成
2. **实现转译接口**: 调用AI服务，保存转译记录
3. **品牌管理功能**: CRUD操作，风格配置
4. **前端页面开发**: 完善各个功能页面
5. **单元测试**: 编写单元测试和集成测试
6. **API文档**: 使用Swagger生成API文档
7. **日志系统**: 统一日志格式和收集
8. **监控告警**: 集成监控系统

## 注意事项

1. **环境变量**: 敏感信息使用环境变量，不要提交到代码库
2. **数据库迁移**: 使用Flyway或Liquibase管理数据库版本
3. **配置管理**: 使用Nacos配置中心管理配置
4. **服务依赖**: 注意服务启动顺序
5. **资源限制**: AI服务需要较大内存，注意资源配置
