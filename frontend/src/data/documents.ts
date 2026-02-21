/**
 * 产品设计文档数据
 */
export const documentData: Record<string, {
  title: string
  subtitle: string
  content: string
}> = {
  BRAND_STYLE_HUB: {
    title: '品牌风格中枢',
    subtitle: '品牌档案 & JSON Schema 设计文档',
    content: `
      <h1>品牌风格中枢设计文档</h1>
      
      <h2>概述</h2>
      <p>品牌风格中枢是智译千面系统的核心模块，用于沉淀品牌风格、品类属性与场景资产，驱动全链路统一调性。</p>
      
      <h2>核心功能</h2>
      <h3>1. 品牌档案管理</h3>
      <ul>
        <li><strong>品牌基本信息</strong>：品牌名称、Logo、Slogan、品牌故事</li>
        <li><strong>品牌调性定义</strong>：专业/亲和/时尚/科技等风格标签</li>
        <li><strong>目标受众画像</strong>：年龄、性别、地域、消费习惯等</li>
        <li><strong>品牌价值观</strong>：核心价值主张、品牌承诺</li>
      </ul>
      
      <h3>2. JSON Schema 配置</h3>
      <p>通过结构化的 JSON Schema 定义品牌风格规则：</p>
      <pre><code>{
  "brand": {
    "name": "品牌名称",
    "tone": ["专业", "亲和"],
    "targetAudience": {
      "age": "25-45",
      "region": "US"
    },
    "styleRules": {
      "vocabulary": ["允许词汇列表"],
      "forbiddenWords": ["禁用词汇列表"],
      "preferredPhrases": ["偏好短语"]
    }
  }
}</code></pre>
      
      <h3>3. 品类属性配置</h3>
      <ul>
        <li>产品类别定义</li>
        <li>行业特性配置</li>
        <li>合规要求设置</li>
        <li>竞品分析规则</li>
      </ul>
      
      <h3>4. 场景资产库</h3>
      <ul>
        <li>营销场景模板</li>
        <li>文案示例库</li>
        <li>成功案例积累</li>
        <li>A/B 测试结果</li>
      </ul>
      
      <h2>技术实现</h2>
      <h3>数据库设计</h3>
      <ul>
        <li><strong>brand_info 表</strong>：存储品牌基本信息</li>
        <li><strong>brand_style_rules 表</strong>：存储品牌风格规则（JSON 格式）</li>
        <li><strong>category_config 表</strong>：存储品类配置</li>
        <li><strong>scene_assets 表</strong>：存储场景资产</li>
      </ul>
      
      <h3>API 接口</h3>
      <ul>
        <li><code>POST /api/brand/register</code> - 品牌登记</li>
        <li><code>GET /api/brand/{id}</code> - 获取品牌信息</li>
        <li><code>PUT /api/brand/{id}/style</code> - 更新品牌风格</li>
        <li><code>GET /api/brand/{id}/schema</code> - 获取 JSON Schema</li>
      </ul>
      
      <h2>使用流程</h2>
      <ol>
        <li>用户完成品牌登记，填写品牌基本信息</li>
        <li>系统生成初始 JSON Schema</li>
        <li>用户可自定义品牌风格规则</li>
        <li>系统在转译时自动应用品牌风格规则</li>
        <li>持续优化和迭代品牌风格配置</li>
      </ol>
      
      <h2>未来规划</h2>
      <ul>
        <li>AI 自动学习品牌风格</li>
        <li>多品牌管理</li>
        <li>品牌风格版本控制</li>
        <li>品牌风格效果分析</li>
      </ul>
    `
  },
  
  TRANSLATION_ENGINE: {
    title: '智能文化转译引擎',
    subtitle: '四大战场策略 + LLaMA 3 设计文档',
    content: `
      <h1>智能文化转译引擎设计文档</h1>
      
      <h2>概述</h2>
      <p>智能文化转译引擎是智译千面的核心功能，通过四大战场策略和 LLaMA 3 大模型，实现面向中国中小卖家的 Amazon US 高级文案生成。</p>
      
      <h2>四大战场策略</h2>
      
      <h3>1. 身份感战场</h3>
      <p>强调品牌身份和独特性，建立品牌认知。</p>
      <ul>
        <li><strong>策略重点</strong>：品牌故事、独特卖点、差异化定位</li>
        <li><strong>适用场景</strong>：品牌介绍、产品定位、市场进入</li>
        <li><strong>文案风格</strong>：自信、专业、有故事性</li>
      </ul>
      
      <h3>2. 专业信任战场</h3>
      <p>建立专业形象和可信度，增强消费者信任。</p>
      <ul>
        <li><strong>策略重点</strong>：技术参数、认证资质、专业术语</li>
        <li><strong>适用场景</strong>：产品详情、技术说明、质量保证</li>
        <li><strong>文案风格</strong>：严谨、专业、数据驱动</li>
      </ul>
      
      <h3>3. 生活场景战场</h3>
      <p>连接产品与用户生活，创造使用场景。</p>
      <ul>
        <li><strong>策略重点</strong>：使用场景、生活化表达、情感共鸣</li>
        <li><strong>适用场景</strong>：产品描述、使用指南、营销文案</li>
        <li><strong>文案风格</strong>：亲切、生活化、有温度</li>
      </ul>
      
      <h3>4. 合规敏感战场</h3>
      <p>确保文案符合平台规则和法律法规。</p>
      <ul>
        <li><strong>策略重点</strong>：合规检查、敏感词过滤、规则校验</li>
        <li><strong>适用场景</strong>：所有文案生成场景</li>
        <li><strong>文案风格</strong>：规范、准确、无风险</li>
      </ul>
      
      <h2>LLaMA 3 集成</h2>
      <h3>模型配置</h3>
      <ul>
        <li><strong>基础模型</strong>：LLaMA 3 8B/70B</li>
        <li><strong>Fine-tuning</strong>：基于品牌风格和行业数据微调</li>
        <li><strong>Prompt 工程</strong>：针对四大战场优化提示词</li>
      </ul>
      
      <h3>生成流程</h3>
      <ol>
        <li>接收用户输入（产品信息、目标市场、品牌风格）</li>
        <li>选择战场策略（根据产品类型和营销目标）</li>
        <li>构建 Prompt（结合品牌风格和战场策略）</li>
        <li>调用 LLaMA 3 生成初稿</li>
        <li>合规检查和优化</li>
        <li>返回最终文案</li>
      </ol>
      
      <h2>技术架构</h2>
      <h3>后端服务</h3>
      <ul>
        <li><strong>转译服务</strong>：<code>translation-service</code> (端口 8084)</li>
        <li><strong>LLaMA 3 接口</strong>：通过 API 调用或本地部署</li>
        <li><strong>品牌风格引擎</strong>：读取品牌 JSON Schema</li>
        <li><strong>合规检查模块</strong>：实时校验文案合规性</li>
      </ul>
      
      <h3>API 接口</h3>
      <ul>
        <li><code>POST /api/translation/transcreate</code> - 生成转译文案</li>
        <li><code>POST /api/translation/batch</code> - 批量生成</li>
        <li><code>GET /api/translation/history</code> - 获取历史记录</li>
        <li><code>POST /api/translation/optimize</code> - 优化文案</li>
      </ul>
      
      <h2>使用示例</h2>
      <h3>请求示例</h3>
      <pre><code>POST /api/translation/transcreate
{
  "sourceText": "这是一款高品质的蓝牙耳机",
  "targetMarket": "US",
  "brandId": "brand_123",
  "battlefield": "professional_trust",
  "productInfo": {
    "category": "Electronics",
    "features": ["蓝牙5.0", "降噪", "长续航"]
  }
}</code></pre>
      
      <h3>响应示例</h3>
      <pre><code>{
  "translatedText": "Premium Bluetooth Headphones with Advanced Noise Cancellation",
  "variants": [
    "High-Performance Wireless Earbuds with Active Noise Cancellation",
    "Professional-Grade Bluetooth Headphones for Superior Audio Experience"
  ],
  "compliance": {
    "status": "passed",
    "warnings": []
  }
}</code></pre>
      
      <h2>未来优化</h2>
      <ul>
        <li>多语言支持（UK、DE、JP 等市场）</li>
        <li>实时协作编辑</li>
        <li>A/B 测试集成</li>
        <li>文案效果追踪</li>
      </ul>
    `
  },
  
  DATA_ANALYSIS_PANEL: {
    title: '数据分析面板',
    subtitle: '市场 / 竞品 / 效果三维数据分析',
    content: `
      <h1>数据分析面板设计文档</h1>
      
      <h2>概述</h2>
      <p>数据分析面板是智译千面的数据驱动决策中心，通过 Metabase BI 工具和 DeepSeek AI，实现从趋势、对标与转化表现中持续迭代文案策略。</p>
      
      <h2>核心功能</h2>
      
      <h3>1. 数据轮盘（Data Dashboard）</h3>
      <p>基于数据库和 AI 的数据分析与可视化平台。</p>
      <ul>
        <li><strong>原始数据展示</strong>：商品销售数据、价格趋势、排名变化</li>
        <li><strong>AI 分析结论</strong>：DeepSeek 生成的数据洞察和建议</li>
        <li><strong>关键指标卡片</strong>：总销售额、平均价格、排名趋势等</li>
        <li><strong>交互式图表</strong>：ECharts 可视化图表</li>
      </ul>
      
      <h3>2. 商品趋势分析</h3>
      <ul>
        <li><strong>数据获取</strong>：通过爬虫或 API 定期抓取商品数据</li>
        <li><strong>AI 分析</strong>：DeepSeek 分析销售趋势、价格变化、排名波动</li>
        <li><strong>异常检测</strong>：自动识别销量异常、价格波动、差评爆发</li>
        <li><strong>趋势预测</strong>：基于历史数据预测未来走势</li>
      </ul>
      
      <h3>3. Metabase 集成</h3>
      <ul>
        <li><strong>数据库连接</strong>：连接 MySQL 数据库</li>
        <li><strong>仪表盘创建</strong>：可视化展示销售数据和 AI 分析结果</li>
        <li><strong>自定义查询</strong>：支持 SQL 查询和可视化</li>
        <li><strong>数据导出</strong>：支持导出报表和数据</li>
      </ul>
      
      <h2>数据库设计</h2>
      <h3>核心表结构</h3>
      <ul>
        <li><strong>product_sales</strong>：商品销售数据表
          <ul>
            <li>product_id, product_name, date</li>
            <li>sales, quantity, price, rank</li>
            <li>rating, review_count</li>
            <li>marketplace, category, platform</li>
          </ul>
        </li>
        <li><strong>product_info</strong>：商品信息表
          <ul>
            <li>product_id, product_name, brand</li>
            <li>category, marketplace, platform</li>
            <li>description, image_url, status</li>
          </ul>
        </li>
        <li><strong>data_analysis_result</strong>：AI 分析结果表
          <ul>
            <li>query_id, query_type, analysis_dimension</li>
            <li>insights, key_findings, recommendations</li>
            <li>trend_prediction, confidence</li>
            <li>raw_data (JSON 格式)</li>
          </ul>
        </li>
      </ul>
      
      <h2>AI 分析流程</h2>
      <ol>
        <li><strong>数据采集</strong>：定期抓取商品数据（价格、销量、排名、评论）</li>
        <li><strong>数据聚合</strong>：按商品、日期、市场等维度聚合数据</li>
        <li><strong>AI 分析</strong>：调用 DeepSeek API 进行趋势分析</li>
        <li><strong>结果存储</strong>：将分析结果存入 data_analysis_result 表</li>
        <li><strong>可视化展示</strong>：在 Metabase 和前端页面展示</li>
      </ol>
      
      <h2>API 接口</h2>
      <ul>
        <li><code>POST /api/translation/data-analysis/analyze</code> - 执行数据分析</li>
        <li><code>GET /api/translation/data-analysis/visualization</code> - 获取可视化数据</li>
        <li><code>POST /api/translation/trend-analysis/run-once</code> - 手动触发趋势分析</li>
        <li><code>POST /api/translation/trend-analysis/test-single</code> - 测试单个商品分析</li>
      </ul>
      
      <h2>定时任务</h2>
      <p>系统每天凌晨 2:30 自动运行趋势分析：</p>
      <ul>
        <li>扫描所有活跃商品</li>
        <li>获取最近 30 天的销售数据</li>
        <li>调用 DeepSeek 进行趋势分析</li>
        <li>保存分析结果到数据库</li>
      </ul>
      
      <h2>前端展示</h2>
      <h3>数据轮盘页面</h3>
      <ul>
        <li>查询表单：查询类型、分析维度、时间范围</li>
        <li>AI 分析结果：核心洞察、关键发现、建议行动、趋势预测</li>
        <li>可视化图表：ECharts 折线图、柱状图等</li>
        <li>数据摘要：关键指标汇总</li>
      </ul>
      
      <h2>技术栈</h2>
      <ul>
        <li><strong>后端</strong>：Spring Boot + JdbcTemplate</li>
        <li><strong>数据库</strong>：MySQL (Docker)</li>
        <li><strong>BI 工具</strong>：Metabase (Docker)</li>
        <li><strong>AI 服务</strong>：DeepSeek API</li>
        <li><strong>前端</strong>：Vue 3 + ECharts</li>
      </ul>
      
      <h2>未来规划</h2>
      <ul>
        <li>多市场数据对比分析</li>
        <li>竞品分析功能</li>
        <li>实时数据监控和告警</li>
        <li>数据预测模型优化</li>
      </ul>
    `
  },
  
  COMPLIANCE_MODULE: {
    title: '合规校验模块',
    subtitle: '敏感词过滤、规则校验到商标冲突筛查',
    content: `
      <h1>合规校验模块设计文档</h1>
      
      <h2>概述</h2>
      <p>合规校验模块确保所有生成的文案符合平台规则、法律法规和品牌要求，从敏感词过滤到商标冲突筛查，一站式守护。</p>
      
      <h2>核心功能</h2>
      
      <h3>1. 敏感词过滤</h3>
      <ul>
        <li><strong>平台敏感词</strong>：Amazon、TikTok Shop 等平台禁用词汇</li>
        <li><strong>行业敏感词</strong>：不同行业的特殊限制词汇</li>
        <li><strong>自定义敏感词</strong>：品牌自定义的禁用词汇</li>
        <li><strong>实时检测</strong>：文案生成时实时检查</li>
      </ul>
      
      <h3>2. 规则校验</h3>
      <ul>
        <li><strong>平台规则</strong>：Amazon 产品描述规则、广告规则</li>
        <li><strong>法律法规</strong>：FTC、FDA 等监管要求</li>
        <li><strong>行业规范</strong>：不同行业的特殊规范</li>
        <li><strong>品牌规则</strong>：品牌自定义的合规要求</li>
      </ul>
      
      <h3>3. 商标冲突筛查</h3>
      <ul>
        <li><strong>商标数据库</strong>：集成 USPTO 等商标数据库</li>
        <li><strong>自动筛查</strong>：检测文案中的潜在商标冲突</li>
        <li><strong>风险评估</strong>：评估商标冲突风险等级</li>
        <li><strong>建议替换</strong>：提供替代词汇建议</li>
      </ul>
      
      <h2>技术实现</h2>
      <h3>数据库设计</h3>
      <ul>
        <li><strong>sensitive_words 表</strong>：存储敏感词库</li>
        <li><strong>compliance_rules 表</strong>：存储合规规则</li>
        <li><strong>trademark_db 表</strong>：存储商标信息</li>
        <li><strong>compliance_log 表</strong>：记录合规检查日志</li>
      </ul>
      
      <h3>API 接口</h3>
      <ul>
        <li><code>POST /api/compliance/check</code> - 合规检查</li>
        <li><code>POST /api/compliance/trademark</code> - 商标冲突筛查</li>
        <li><code>GET /api/compliance/rules</code> - 获取合规规则</li>
        <li><code>POST /api/compliance/custom-words</code> - 自定义敏感词</li>
      </ul>
      
      <h2>使用流程</h2>
      <ol>
        <li>文案生成时自动触发合规检查</li>
        <li>检测敏感词和规则违反</li>
        <li>进行商标冲突筛查</li>
        <li>生成合规报告和建议</li>
        <li>自动修正或提示用户修改</li>
      </ol>
    `
  },
  
  COPYWRITING_VERSION_SERVICE: {
    title: '文案版本服务',
    subtitle: '文案版本管理与平台变体生成',
    content: `
      <h1>文案版本服务设计文档</h1>
      
      <h2>概述</h2>
      <p>文案版本服务提供多版本文案管理、平台变体生成和版本对比功能，帮助用户管理不同场景下的文案版本。</p>
      
      <h2>核心功能</h2>
      
      <h3>1. 版本管理</h3>
      <ul>
        <li>文案版本创建和保存</li>
        <li>版本历史记录</li>
        <li>版本对比和回滚</li>
        <li>版本标签和分类</li>
      </ul>
      
      <h3>2. 平台变体生成</h3>
      <ul>
        <li>Amazon US/UK/DE/JP 变体</li>
        <li>TikTok Shop 变体</li>
        <li>Shopee 变体</li>
        <li>独立站（Shopify）变体</li>
      </ul>
      
      <h3>3. A/B 测试支持</h3>
      <ul>
        <li>多版本文案创建</li>
        <li>测试配置和管理</li>
        <li>效果数据追踪</li>
        <li>最优版本推荐</li>
      </ul>
    `
  },
  
  SAAS_SUBSCRIPTION_PLANS: {
    title: 'SaaS 套餐与计费',
    subtitle: '订阅计划与计费系统设计',
    content: `
      <h1>SaaS 套餐与计费设计文档</h1>
      
      <h2>概述</h2>
      <p>提供灵活的订阅计划和计费系统，支持按需付费和订阅模式。</p>
      
      <h2>套餐类型</h2>
      
      <h3>1. 基础版（Starter）</h3>
      <ul>
        <li>每月 100 次转译</li>
        <li>基础品牌风格配置</li>
        <li>标准合规检查</li>
        <li>社区支持</li>
      </ul>
      
      <h3>2. 专业版（Professional）</h3>
      <ul>
        <li>每月 1000 次转译</li>
        <li>高级品牌风格配置</li>
        <li>完整合规检查</li>
        <li>数据分析面板</li>
        <li>优先支持</li>
      </ul>
      
      <h3>3. 企业版（Enterprise）</h3>
      <ul>
        <li>无限转译次数</li>
        <li>自定义品牌风格</li>
        <li>高级合规和商标筛查</li>
        <li>完整数据分析</li>
        <li>专属客户经理</li>
      </ul>
      
      <h2>计费方式</h2>
      <ul>
        <li>按月订阅</li>
        <li>按年订阅（优惠）</li>
        <li>按量付费（超出套餐部分）</li>
        <li>企业定制方案</li>
      </ul>
    `
  },
  
  VALUE_ADDED_SERVICES: {
    title: '增值服务',
    subtitle: '商标筛查、行业包、洞察报告',
    content: `
      <h1>增值服务设计文档</h1>
      
      <h2>概述</h2>
      <p>提供商标筛查、行业包和洞察报告等增值服务，帮助用户更好地进行品牌运营。</p>
      
      <h2>服务类型</h2>
      
      <h3>1. 商标筛查服务</h3>
      <ul>
        <li>USPTO 商标数据库查询</li>
        <li>多市场商标冲突检测</li>
        <li>商标注册建议</li>
        <li>风险评估报告</li>
      </ul>
      
      <h3>2. 行业包服务</h3>
      <ul>
        <li>行业特定词汇库</li>
        <li>行业合规规则</li>
        <li>行业最佳实践</li>
        <li>行业案例库</li>
      </ul>
      
      <h3>3. 洞察报告</h3>
      <ul>
        <li>市场趋势分析报告</li>
        <li>竞品分析报告</li>
        <li>文案效果分析报告</li>
        <li>品牌优化建议报告</li>
      </ul>
    `
  },
  
  SECURITY_GDPR_CCPA_AES: {
    title: '安全与合规',
    subtitle: 'GDPR、CCPA、AES 加密等安全措施',
    content: `
      <h1>安全与合规设计文档</h1>
      
      <h2>概述</h2>
      <p>确保系统符合 GDPR、CCPA 等数据保护法规，采用 AES 加密等安全措施保护用户数据。</p>
      
      <h2>数据保护</h2>
      
      <h3>1. GDPR 合规</h3>
      <ul>
        <li>数据最小化原则</li>
        <li>用户数据访问权</li>
        <li>数据删除权（被遗忘权）</li>
        <li>数据可移植性</li>
        <li>隐私政策透明</li>
      </ul>
      
      <h3>2. CCPA 合规</h3>
      <ul>
        <li>消费者数据访问权</li>
        <li>数据删除权</li>
        <li>选择退出权</li>
        <li>数据销售透明度</li>
      </ul>
      
      <h2>安全措施</h2>
      <ul>
        <li><strong>AES-256 加密</strong>：敏感数据加密存储</li>
        <li><strong>HTTPS/TLS</strong>：传输加密</li>
        <li><strong>访问控制</strong>：RBAC 权限管理</li>
        <li><strong>审计日志</strong>：操作记录和审计</li>
        <li><strong>数据备份</strong>：定期备份和恢复</li>
      </ul>
    `
  },
  
  WECHATPAY_ORG_RBAC_BILLING: {
    title: '组织协同与支付',
    subtitle: '微信支付、组织管理、RBAC、计费系统',
    content: `
      <h1>组织协同与支付设计文档</h1>
      
      <h2>概述</h2>
      <p>提供组织管理、权限控制、支付集成和反馈迭代功能，支持团队协作和持续优化。</p>
      
      <h2>核心功能</h2>
      
      <h3>1. 组织管理</h3>
      <ul>
        <li>组织创建和管理</li>
        <li>成员邀请和管理</li>
        <li>组织层级结构</li>
        <li>组织设置和配置</li>
      </ul>
      
      <h3>2. RBAC 权限控制</h3>
      <ul>
        <li>角色定义：管理员、编辑、查看者</li>
        <li>权限分配</li>
        <li>资源访问控制</li>
        <li>操作审计</li>
      </ul>
      
      <h3>3. 支付集成</h3>
      <ul>
        <li>微信支付集成</li>
        <li>支付宝集成</li>
        <li>订阅管理</li>
        <li>发票管理</li>
      </ul>
      
      <h3>4. 反馈迭代</h3>
      <ul>
        <li>用户反馈收集</li>
        <li>功能需求管理</li>
        <li>迭代计划跟踪</li>
        <li>版本发布管理</li>
      </ul>
    `
  },
  
  DEFAULT: {
    title: '产品设计文档',
    subtitle: '智译千面产品设计文档',
    content: `
      <h1>产品设计文档</h1>
      <p>欢迎查看智译千面产品设计文档。请从首页选择具体的功能模块查看详细设计。</p>
    `
  }
}
