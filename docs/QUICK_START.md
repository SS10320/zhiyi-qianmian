# 快速启动指南

## 前置要求

### 必需环境
- **Node.js** >= 18.0.0
- **Java** >= 17
- **Python** >= 3.9
- **Maven** >= 3.8
- **Docker** & **Docker Compose**

### 可选环境
- **Git** - 版本控制
- **IDE** - IntelliJ IDEA / VS Code

## 第一步：启动基础设施

### 1. 启动Docker服务
```bash
cd docker
docker-compose up -d
```

### 2. 验证服务状态
```bash
# 检查容器状态
docker-compose ps

# 查看Nacos日志（等待启动完成）
docker-compose logs -f nacos
```

### 3. 访问Nacos控制台
- 地址: http://localhost:8848/nacos
- 用户名/密码: `nacos/nacos`

### 4. 初始化数据库
数据库会在Docker启动时自动初始化，包含以下数据库：
- `zhiyi_qianmian` - 业务数据库
- `nacos_config` - Nacos配置数据库

## 第二步：启动后端服务

### 1. 编译项目
```bash
cd backend
mvn clean install -DskipTests
```

### 2. 启动服务（按顺序）

#### 方式一：逐个启动（推荐开发环境）

**启动网关服务**
```bash
cd gateway
mvn spring-boot:run
# 或
java -jar target/gateway-1.0.0.jar
```

**启动认证服务**
```bash
cd auth-service
mvn spring-boot:run
```

**启动转译服务**
```bash
cd translation-service
mvn spring-boot:run
```

**启动品牌服务**
```bash
cd brand-service
mvn spring-boot:run
```

**启动数据服务**
```bash
cd data-service
mvn spring-boot:run
```

#### 方式二：使用IDE启动
1. 导入Maven项目到IDE
2. 找到各服务的`*Application.java`主类
3. 依次运行（确保Nacos已启动）

### 3. 验证服务注册
访问Nacos控制台，在"服务管理 -> 服务列表"中查看已注册的服务：
- gateway-service
- auth-service
- translation-service
- brand-service
- data-service

## 第三步：启动AI服务

### 1. 安装Python依赖
```bash
cd ai-service
python -m venv venv

# Windows
venv\Scripts\activate

# Linux/Mac
source venv/bin/activate

pip install -r requirements.txt
```

### 2. 配置环境变量
```bash
# 复制环境变量模板
cp .env.example .env

# 编辑.env文件，设置模型路径
# MODEL_PATH=/path/to/llama3/model
```

### 3. 下载LLaMA 3模型（如未下载）
```bash
# 需要从Hugging Face下载模型
# 或使用已下载的模型路径
```

### 4. 启动AI服务
```bash
# 开发模式
python app.py

# 生产模式
gunicorn -w 4 -b 0.0.0.0:5000 app:app
```

### 5. 验证AI服务
```bash
curl http://localhost:5000/health
```

## 第四步：启动前端

### 1. 安装依赖
```bash
cd frontend
npm install
```

### 2. 启动开发服务器
```bash
npm run dev
```

### 3. 访问前端
- 地址: http://localhost:3000

## 服务端口汇总

| 服务 | 端口 | 说明 |
|------|------|------|
| 前端 | 3000 | Vue3开发服务器 |
| 网关 | 8080 | API网关 |
| 认证服务 | 8081 | 用户认证 |
| 转译服务 | 8082 | 转译核心 |
| 品牌服务 | 8083 | 品牌管理 |
| 数据服务 | 8084 | 数据分析 |
| AI服务 | 5000 | LLaMA 3转译 |
| Nacos | 8848 | 服务注册中心 |
| MySQL | 3306 | 数据库 |
| Redis | 6379 | 缓存 |

## 常见问题

### 1. Nacos启动失败
- 检查MySQL是否已启动
- 查看Nacos日志：`docker-compose logs nacos`
- 确认端口8848未被占用

### 2. 服务注册失败
- 确认Nacos已启动并可访问
- 检查`application.yml`中的Nacos地址配置
- 查看服务启动日志

### 3. 数据库连接失败
- 确认MySQL容器已启动：`docker-compose ps mysql`
- 检查数据库用户名密码
- 确认数据库已创建

### 4. AI服务模型加载失败
- 确认模型路径正确
- 检查模型文件是否存在
- 确认有足够的内存（推荐16GB+）

### 5. 前端无法连接后端
- 检查后端服务是否启动
- 确认网关服务（8080）可访问
- 检查`vite.config.ts`中的代理配置

## 开发建议

1. **使用IDE**: 推荐使用IntelliJ IDEA开发后端，VS Code开发前端
2. **热重载**: 前端支持HMR，后端可使用Spring Boot DevTools
3. **日志查看**: 使用IDE控制台或`tail -f logs/*.log`
4. **API测试**: 使用Postman或Swagger测试接口
5. **数据库工具**: 使用Navicat、DBeaver等工具管理数据库

## 下一步

- 查看[架构文档](./ARCHITECTURE.md)了解技术架构
- 查看[API文档](./API.md)了解接口规范（待补充）
- 开始开发业务功能
