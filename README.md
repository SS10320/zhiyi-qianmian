# 智译千面 - AI-SaaS 本土化深度转译平台

## 项目简介

"智译千面" 是一款面向跨境电商中小出海卖家的 AI-SaaS 本土化深度转译平台，定位为 **"智能本地化创意伙伴"**。

### 核心价值
- 解决机械翻译生硬、文化适配不足的问题
- 提升多平台运营效率
- 降低合规风险
- 实现商品内容的深度文化转译、多平台适配与全链路合规保障

### 三大核心功能
1. **品牌风格中枢** - 统一品牌调性管理
2. **智能文化转译引擎** - 基于LLaMA 3的深度转译
3. **数据辅助分析面板** - 多维度数据分析

## 技术架构

### 前端技术栈
- **Vue 3** - 渐进式JavaScript框架
- **Vite** - 下一代前端构建工具
- **TypeScript** - 类型安全
- **Pinia** - 状态管理
- **Vue Router** - 路由管理
- **Element Plus** - UI组件库

### 后端技术栈
- **Spring Cloud Alibaba** - 微服务架构
  - Nacos - 服务注册与配置中心
  - Sentinel - 流量控制与熔断降级
  - Gateway - API网关
  - OpenFeign - 服务调用
- **Spring Boot 3.x** - 应用框架
- **MyBatis Plus** - ORM框架
- **MySQL** - 主数据库
- **Redis** - 缓存与分布式锁

### AI技术栈
- **LLaMA 3** - 大语言模型（微调版本）
- **Transformers** - 模型加载与推理
- **PyTorch** - 深度学习框架

## 项目结构

```
.
├── frontend/              # Vue3 前端项目
├── backend/               # Spring Cloud Alibaba 后端项目
│   ├── gateway/          # API网关服务
│   ├── auth-service/     # 认证授权服务
│   ├── translation-service/  # 转译核心服务
│   ├── brand-service/    # 品牌管理服务
│   └── data-service/     # 数据分析服务
├── ai-service/           # AI模型服务（Python）
├── docker/               # Docker容器化配置
└── docs/                 # 项目文档

```

## 快速开始

### 环境要求
- Node.js >= 18.0.0
- Java >= 17
- Python >= 3.9
- Docker & Docker Compose
- MySQL >= 8.0
- Redis >= 7.0

### 启动步骤

1. **启动基础设施**
```bash
cd docker
docker-compose up -d
```

2. **启动后端服务**
```bash
cd backend
# 按顺序启动：注册中心 -> 网关 -> 业务服务
```

3. **启动前端**
```bash
cd frontend
npm install
npm run dev
```

4. **启动AI服务**
```bash
cd ai-service
pip install -r requirements.txt
python app.py
```

## 开发规范

- 代码提交遵循 [Conventional Commits](https://www.conventionalcommits.org/)
- 前端使用 ESLint + Prettier 进行代码规范
- 后端遵循阿里巴巴Java开发手册
- API文档使用 Swagger/OpenAPI 3.0

## 许可证

Copyright © 2024 智译千面
