# 品牌登记数据库完善说明

## ✅ 已完成的工作

### 1. 数据库表结构
- ✅ 创建了 `brand_registration` 表（Flyway迁移脚本）
- ✅ 表结构包含所有品牌登记信息和AI分析结果
- ✅ 支持JSON字段存储平台信息和策略列表

### 2. 实体类和Mapper
- ✅ 创建了 `BrandRegistration` 实体类
- ✅ 创建了 `BrandRegistrationMapper` 接口
- ✅ 使用 MyBatis Plus 进行数据操作

### 3. 服务层完善
- ✅ `BrandAnalysisService` 中添加了数据库保存逻辑
- ✅ 自动保存品牌登记信息和AI分析结果
- ✅ 返回品牌登记ID（brandId）

### 4. 控制器完善
- ✅ `BrandAnalysisController` 支持从请求头获取用户ID
- ✅ 使用 `X-User-Id` 请求头传递用户ID
- ✅ 添加了用户ID验证

### 5. Flyway配置
- ✅ 添加了Flyway数据库迁移配置
- ✅ 支持自动创建表结构

## 数据库表结构

### brand_registration 表

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | BIGINT | 主键ID |
| user_id | BIGINT | 用户ID |
| brand_id | BIGINT | 关联的品牌ID（可选） |
| target_market | VARCHAR(50) | 目标市场 |
| platforms | JSON | 电商平台列表 |
| store_name | VARCHAR(200) | 店铺名称 |
| brand_name | VARCHAR(100) | 品牌名称 |
| main_category | VARCHAR(100) | 主营类目 |
| sku_name | VARCHAR(200) | 代表性SKU名称 |
| selling_points | JSON | 核心卖点列表 |
| materials | TEXT | 材质/参数/认证 |
| operation_goal | VARCHAR(200) | 运营目标 |
| amazon_info | JSON | Amazon平台信息 |
| tiktok_info | JSON | TikTok Shop平台信息 |
| battlefield | VARCHAR(50) | AI判断的战场类型 |
| battlefield_label | VARCHAR(100) | 战场类型中文名称 |
| confidence | DECIMAL(3,2) | AI判断置信度 |
| reasoning | TEXT | AI判定依据 |
| strategies | JSON | 系统启用的生成策略列表 |
| compliance_tips | TEXT | 合规提示 |
| status | TINYINT | 状态：0-草稿，1-已提交，2-已确认 |
| create_time | DATETIME | 创建时间 |
| update_time | DATETIME | 更新时间 |

## API接口更新

### POST `/api/translation/brand/analyze`

**请求头**:
- `X-User-Id`: 用户ID（必需）

**请求体**: `BrandAnalysisRequest`

**响应**: `BrandAnalysisResponse`
- 新增字段：`brandId` - 品牌登记记录ID

**功能**:
1. 接收品牌登记表单数据
2. 调用 DeepSeek API 进行AI分析
3. **自动保存品牌登记信息和AI分析结果到数据库**
4. 返回分析结果和品牌登记ID

## 数据流程

```
用户提交品牌登记表单
  ↓
前端调用 /api/translation/brand/analyze
  ↓
传递 X-User-Id 请求头
  ↓
BrandAnalysisService.analyzeBrand()
  ↓
1. 调用 DeepSeek API 进行AI分析
2. 解析AI响应
3. 保存品牌登记信息到数据库 (saveBrandRegistration)
  ↓
返回分析结果 + brandId
```

## 前端调用示例

```javascript
// 前端需要从登录状态中获取用户ID
const userId = store.getters.userId; // 或从localStorage/token中获取

axios.post('/api/translation/brand/analyze', brandData, {
  headers: {
    'X-User-Id': userId.toString(),
    'Content-Type': 'application/json'
  }
})
.then(response => {
  const { brandId, battlefield, confidence, ... } = response.data.data;
  // brandId 是保存的品牌登记记录ID
})
```

## 下一步操作

### 1. 确保数据库迁移运行

启动 `translation-service` 时，Flyway会自动执行迁移脚本创建表：

```powershell
cd backend
mvn -pl translation-service spring-boot:run
```

### 2. 前端更新

前端需要在调用品牌分析API时传递 `X-User-Id` 请求头：

```javascript
// 在 BrandRegistration.vue 中
const userId = useUserStore().userId; // 从用户状态中获取

const response = await axios.post('/api/translation/brand/analyze', formData, {
  headers: {
    'X-User-Id': userId.toString()
  }
});
```

### 3. 验证数据库

启动服务后，检查数据库表是否创建成功：

```sql
SHOW TABLES LIKE 'brand_registration';
DESC brand_registration;
```

## 注意事项

1. **用户ID获取**: 前端需要从登录状态中获取用户ID，并通过请求头传递
2. **数据库连接**: 确保 `translation-service` 能正常连接到数据库（端口3307）
3. **Flyway迁移**: 首次启动时会自动创建表，后续启动会检查表结构
4. **事务管理**: 品牌分析服务使用了 `@Transactional`，确保数据一致性

## 文件清单

### 数据库迁移
- `backend/translation-service/src/main/resources/db/migration/V1__create_brand_registration.sql`

### 实体类
- `backend/translation-service/src/main/java/com/zhiyiqianmian/translation/entity/BrandRegistration.java`

### Mapper
- `backend/translation-service/src/main/java/com/zhiyiqianmian/translation/mapper/BrandRegistrationMapper.java`

### 服务层
- `backend/translation-service/src/main/java/com/zhiyiqianmian/translation/service/BrandAnalysisService.java` (已更新)

### 控制器
- `backend/translation-service/src/main/java/com/zhiyiqianmian/translation/controller/BrandAnalysisController.java` (已更新)

### 配置
- `backend/translation-service/src/main/resources/application.yml` (已添加Flyway配置)
