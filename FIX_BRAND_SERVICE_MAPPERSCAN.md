# 🔧 修复 brand-service factoryBeanObjectType 错误

## 问题根源

根据错误日志和其他AI的建议，问题是：
- `java.lang.IllegalArgumentException: Invalid value type for attribute 'factoryBeanObjectType': java.lang.String`

这是因为 `brand-service` 使用了 **MyBatis 原生的 `@MapperScan`**，但项目使用的是 **MyBatis-Plus**。

## 修复方案

### ✅ 已修复

1. **修改 `@MapperScan` 导入**
   - ❌ 错误：`import org.mybatis.spring.annotation.MapperScan;`
   - ✅ 正确：`import com.baomidou.mybatisplus.annotation.MapperScan;`

2. **路径修复**（之前已完成）
   - Controller 路径：`/brand` → `/api/brand`
   - 添加健康检查端点：`/api/brand/health`

## 验证步骤

### 1. 重新编译并启动

```cmd
cd backend
mvn clean install -pl brand-service -DskipTests
mvn -pl brand-service spring-boot:run
```

### 2. 检查启动日志

查找以下关键信息：
- ✅ `Started BrandServiceApplication`
- ✅ `register finished` (Nacos 注册成功)
- ❌ 不应再看到 `factoryBeanObjectType` 错误

### 3. 验证服务

```cmd
# 检查端口
netstat -an | findstr ":8083"

# 测试健康检查
curl http://localhost:8083/api/brand/health

# 通过 Gateway 测试
curl http://localhost:8080/api/brand/health
```

## 其他服务检查

如果其他服务也有类似问题，同样需要修改：
- `auth-service`：检查是否也需要修改
- `translation-service`：检查是否也需要修改

## 下一步

1. ✅ 修复 `@MapperScan` 导入
2. ✅ 重新编译启动
3. ✅ 验证服务注册
4. ✅ 测试路由转发
