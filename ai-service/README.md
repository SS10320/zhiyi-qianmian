# AI服务 - LLaMA 3 智能转译引擎

## 简介

基于LLaMA 3大语言模型的智能文化转译服务，为"智译千面"平台提供核心AI能力。

## 功能特性

- 深度文化转译：基于LLaMA 3的上下文理解能力
- 品牌风格适配：支持自定义品牌调性
- 批量处理：支持批量文本转译
- RESTful API：标准HTTP接口

## 环境要求

- Python >= 3.9
- PyTorch >= 2.1.0
- CUDA（可选，用于GPU加速）
- 至少16GB内存（推荐32GB）

## 安装步骤

1. **创建虚拟环境**
```bash
python -m venv venv
source venv/bin/activate  # Windows: venv\Scripts\activate
```

2. **安装依赖**
```bash
pip install -r requirements.txt
```

3. **配置环境变量**
```bash
cp .env.example .env
# 编辑.env文件，设置模型路径等配置
```

4. **下载LLaMA 3模型**
```bash
# 需要从Hugging Face下载模型
# 或使用已下载的模型路径
```

## 启动服务

### 开发模式
```bash
python app.py
```

### 生产模式
```bash
gunicorn -w 4 -b 0.0.0.0:5000 app:app
```

## API接口

### 健康检查
```
GET /health
```

### 单文本转译
```
POST /api/translate
Content-Type: application/json

{
  "text": "原始文本",
  "source_lang": "zh",
  "target_lang": "en",
  "brand_style": "专业信任型",
  "context": "商品描述"
}
```

### 批量转译
```
POST /api/batch_translate
Content-Type: application/json

{
  "texts": [
    {
      "text": "文本1",
      "source_lang": "zh",
      "target_lang": "en"
    },
    {
      "text": "文本2",
      "source_lang": "zh",
      "target_lang": "ja"
    }
  ]
}
```

## 模型配置

- **模型路径**: 通过`MODEL_PATH`环境变量设置
- **最大Token数**: 通过`MAX_TOKENS`环境变量设置（默认2048）
- **温度参数**: 通过`TEMPERATURE`环境变量设置（默认0.7）

## 注意事项

1. 首次运行需要下载模型，可能需要较长时间
2. 模型文件较大，确保有足够的磁盘空间
3. GPU加速可显著提升性能
4. 生产环境建议使用Gunicorn等WSGI服务器
