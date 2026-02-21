# 📋 data-service 编译问题总结

## 状态

**当前状态：** 已从构建中临时移除，待修复

**移除方式：** 在 `backend/pom.xml` 中注释掉 `<module>data-service</module>`

## 问题分类

### 1. Entity 类缺少 Getter 方法

#### CompetitorData 实体类
**缺失方法：**
- `getDataDate()`
- `getRanking()`
- `getScore()`
- `getTargetMarket()`
- `getDataContent()`

**影响文件：**
- `CompetitorAnalysisService.java` (多处)

**修复方法：**
- 检查 `CompetitorData` 实体类，确保有 `@Data` 注解或手动添加 getter 方法
- 或检查字段名是否正确（可能是 `dataDate` vs `date` 等）

#### EffectData 实体类
**缺失方法：**
- `getBattlefieldType()`
- `getMetricType()`
- `getMetricValue()`

**影响文件：**
- `EffectAnalysisService.java` (多处)

**修复方法：**
- 检查 `EffectData` 实体类字段和方法

#### MarketData 实体类
**缺失方法：**
- `getTargetMarket()`
- `getDataType()`
- `getDataKey()`
- `getDataValue()`
- `getTrendDirection()`

**影响文件：**
- `MarketAnalysisService.java` (多处)

**修复方法：**
- 检查 `MarketData` 实体类字段和方法

### 2. DTO 类缺少内部类

#### MarketTrendDTO
**缺失类：**
- `TrendPoint` (内部类)

**影响文件：**
- `MarketAnalysisService.java` (第 56, 58, 82, 86, 87 行)

**修复方法：**
在 `MarketTrendDTO.java` 中添加：
```java
@Data
public static class TrendPoint {
    private String date;
    private Double value;
    // 其他字段
}
```

#### EffectStatisticsDTO
**缺失类：**
- `MetricData` (内部类)
- `TrendData` (内部类)

**影响文件：**
- `EffectAnalysisService.java` (多处)

**修复方法：**
在 `EffectStatisticsDTO.java` 中添加：
```java
@Data
public static class MetricData {
    private String type;
    private Double value;
    // 其他字段
}

@Data
public static class TrendData {
    private String date;
    private Double value;
    // 其他字段
}
```

### 3. 类型不匹配错误

#### VisualizationService.java:82
**错误：**
```
不兼容的类型: 不存在类型变量T的实例, 以使java.util.List<T>与java.lang.String一致
```

**修复方法：**
- 检查第 82 行的代码
- 可能是泛型类型推断问题，需要显式指定类型

## 修复优先级

### 高优先级（阻塞编译）
1. ✅ 修复 Entity 类的 getter 方法（添加 `@Data` 或 getter）
2. ✅ 添加 DTO 内部类（TrendPoint, MetricData, TrendData）

### 中优先级
3. 修复 VisualizationService 类型不匹配

## 修复步骤

### 步骤 1：检查 Entity 类

```bash
# 检查这些文件
backend/data-service/src/main/java/com/zhiyiqianmian/data/entity/CompetitorData.java
backend/data-service/src/main/java/com/zhiyiqianmian/data/entity/EffectData.java
backend/data-service/src/main/java/com/zhiyiqianmian/data/entity/MarketData.java
```

确保：
- 有 `@Data` 注解（Lombok）
- 或手动添加所有 getter 方法
- 字段名与使用的方法名匹配

### 步骤 2：修复 DTO 内部类

```bash
# 检查这些文件
backend/data-service/src/main/java/com/zhiyiqianmian/data/dto/MarketTrendDTO.java
backend/data-service/src/main/java/com/zhiyiqianmian/data/dto/EffectStatisticsDTO.java
```

添加缺失的内部类。

### 步骤 3：修复类型错误

检查 `VisualizationService.java` 第 82 行，修复类型不匹配。

### 步骤 4：恢复构建

在 `backend/pom.xml` 中取消注释：
```xml
<module>data-service</module>
```

### 步骤 5：重新编译

```cmd
cd backend
mvn clean install -DskipTests
```

## 相关文件清单

### Entity 类
- `CompetitorData.java`
- `EffectData.java`
- `MarketData.java`

### DTO 类
- `MarketTrendDTO.java`
- `EffectStatisticsDTO.java`

### Service 类
- `CompetitorAnalysisService.java`
- `EffectAnalysisService.java`
- `MarketAnalysisService.java`
- `VisualizationService.java`

## 注意事项

- 这些错误都是编译时错误，不影响运行时
- 可能是代码生成工具（如 MyBatis Generator）未正确生成 getter 方法
- 或字段名与预期不符，需要检查数据库表结构
