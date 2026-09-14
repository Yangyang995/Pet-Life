# 多图片URL存储方案

## 概述

本文档详细说明多个图片URL在前后端交互和MySQL数据库中的存储方式，包括TypeHandler的使用、数据转换和最佳实践。

## 数据存储方案

### 1. 数据库设计

#### MySQL表结构

```sql
CREATE TABLE t_hotel (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    picture VARCHAR(500) NULL COMMENT '酒店图片',
    -- 其他字段...
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

#### 数据存储格式

**数据库存储**: 字符串类型，使用逗号分隔
```sql
-- 单个图片
picture = "http://example.com/image1.jpg"

-- 多个图片
picture = "http://example.com/image1.jpg,http://example.com/image2.jpg,http://example.com/image3.jpg"
```

### 2. Java实体类设计

#### 实体类配置

```java
@Data
@TableName("t_hotel")
public class HotelEntity {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String name;
    
    /**
     * 图片URL列表
     * 使用StringListTypeHandler处理List<String>与String的转换
     */
    @TableField(value = "picture", typeHandler = StringListTypeHandler.class)
    private List<String> picture;
    
    // 其他字段...
}
```

#### TypeHandler实现

```java
@MappedJdbcTypes(JdbcType.VARCHAR)
public class StringListTypeHandler extends BaseTypeHandler<List<String>> {
    
    private static final String SEPARATOR = ",";

    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, 
            List<String> parameter, JdbcType jdbcType) throws SQLException {
        if (parameter == null || parameter.isEmpty()) {
            ps.setString(i, null);
            return;
        }
        
        // List<String> -> String: ["url1", "url2"] -> "url1,url2"
        String value = String.join(SEPARATOR, parameter);
        ps.setString(i, value);
    }

    @Override
    public List<String> getNullableResult(ResultSet rs, String columnName) throws SQLException {
        String value = rs.getString(columnName);
        return parseStringToList(value);
    }

    private List<String> parseStringToList(String value) {
        if (StrUtil.isBlank(value)) {
            return new ArrayList<>();
        }
        
        // String -> List<String>: "url1,url2" -> ["url1", "url2"]
        String[] parts = value.split(SEPARATOR);
        return new ArrayList<>(Arrays.asList(parts));
    }
}
```

## 前后端交互方案

### 1. 前端到后端（上传图片）

#### 请求格式

```json
POST /api/hotel/add
Content-Type: application/json

{
  "name": "豪华酒店",
  "picture": [
    "http://example.com/image1.jpg",
    "http://example.com/image2.jpg",
    "http://example.com/image3.jpg"
  ]
}
```

#### 后端接收

```java
@PostMapping("/add")
public ResponseDTO<Boolean> addHotel(@RequestBody HotelAddForm form) {
    // form.getPicture() 自动为 List<String> 类型
    List<String> pictures = form.getPicture();
    
    // 保存到数据库时，TypeHandler自动转换为字符串
    hotelService.saveHotel(form);
    
    return ResponseDTO.success(true);
}
```

### 2. 后端到前端（返回数据）

#### 响应格式

```json
GET /api/hotel/1

{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "name": "豪华酒店",
    "picture": [
      "http://example.com/image1.jpg",
      "http://example.com/image2.jpg",
      "http://example.com/image3.jpg"
    ]
  }
}
```

#### 后端返回

```java
@GetMapping("/{id}")
public ResponseDTO<HotelVO> getHotel(@PathVariable Long id) {
    HotelVO hotel = hotelService.getHotelById(id);
    
    // hotel.getPicture() 自动为 List<String> 类型
    // TypeHandler自动从数据库字符串转换为List
    return ResponseDTO.success(hotel);
}
```

## 数据转换流程

### 1. 保存数据流程

```
前端发送: ["url1", "url2", "url3"]
    ↓
后端接收: List<String> picture
    ↓
TypeHandler处理: String.join(",", picture)
    ↓
数据库存储: "url1,url2,url3"
```

### 2. 查询数据流程

```
数据库存储: "url1,url2,url3"
    ↓
TypeHandler处理: value.split(",")
    ↓
后端返回: List<String> picture
    ↓
前端接收: ["url1", "url2", "url3"]
```

## 实际应用示例

### 1. 酒店图片管理

#### 实体类

```java
@Data
@TableName("t_hotel")
public class HotelEntity {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String name;
    
    @TableField(value = "picture", typeHandler = StringListTypeHandler.class)
    private List<String> picture;
    
    // 其他字段...
}
```

#### VO类

```java
@Data
@Schema(description = "酒店视图对象")
public class HotelVO {
    
    @Schema(description = "主键ID")
    private Long id;
    
    @Schema(description = "酒店名称")
    private String name;
    
    @Schema(description = "图片URL")
    private List<String> picture;
    
    // 其他字段...
}
```

#### DTO类

```java
@Data
@Schema(description = "酒店添加表单")
public class HotelAddForm {
    
    @NotNull(message = "酒店名称不能为空")
    @Schema(description = "酒店名称")
    private String name;
    
    @Schema(description = "图片URL")
    private List<String> picture;
    
    // 其他字段...
}
```

### 2. 评价图片管理

#### 实体类

```java
@Data
@TableName("t_product_review")
public class ProductReviewEntity {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String content;
    
    @TableField(value = "images", typeHandler = StringListTypeHandler.class)
    @Schema(description = "评价图片")
    private List<String> images;
    
    // 其他字段...
}
```

#### VO类

```java
@Data
@Schema(description = "产品评价VO")
public class ProductReviewVO {
    
    @Schema(description = "评价内容")
    private String content;
    
    @Schema(description = "评价图片列表")
    private List<String> imageList;
    
    // 其他字段...
}
```

#### 转换方法

```java
private ProductReviewVO convertToVO(ProductReviewEntity entity) {
    ProductReviewVO vo = new ProductReviewVO();
    BeanUtil.copyProperties(entity, vo);
    
    // TypeHandler自动转换，但VO中字段名不同时需要手动转换
    if (StrUtil.isNotBlank(entity.getImages())) {
        List<String> imageList = StrUtil.split(entity.getImages(), ',');
        vo.setImageList(imageList);
    }
    
    return vo;
}
```

## 前端使用示例

### 1. Vue.js示例

```javascript
// 上传酒店图片
async function uploadHotelImages() {
  const formData = new FormData();
  const files = this.selectedFiles;
  
  for (let i = 0; i < files.length; i++) {
    formData.append('files', files[i]);
  }
  
  const response = await axios.post('/api/file/upload', formData);
  const imageUrls = response.data.data;
  
  // imageUrls 是数组: ["url1", "url2", "url3"]
  this.hotelForm.picture = imageUrls;
}

// 提交酒店信息
async function submitHotel() {
  const hotelData = {
    name: this.hotelForm.name,
    picture: this.hotelForm.picture  // 直接传递数组
  };
  
  await axios.post('/api/hotel/add', hotelData);
}

// 显示酒店图片
<div v-for="url in hotel.picture" :key="url">
  <img :src="url" alt="酒店图片" />
</div>
```

### 2. React示例

```javascript
// 上传图片
const handleImageUpload = async (files) => {
  const formData = new FormData();
  files.forEach(file => formData.append('files', file));
  
  const response = await fetch('/api/file/upload', {
    method: 'POST',
    body: formData
  });
  
  const result = await response.json();
  setHotelImages(result.data);  // result.data 是数组
};

// 提交表单
const handleSubmit = async () => {
  const hotelData = {
    name: hotelName,
    picture: hotelImages  // 直接传递数组
  };
  
  await fetch('/api/hotel/add', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(hotelData)
  });
};

// 显示图片
{hotel.picture && hotel.picture.map((url, index) => (
  <img key={index} src={url} alt="酒店图片" />
))}
```

## 最佳实践

### 1. 数据库字段设计

#### 推荐配置

```sql
-- 单个图片
picture VARCHAR(255) NULL COMMENT '图片URL'

-- 多个图片（建议）
picture VARCHAR(2000) NULL COMMENT '图片URL，多个用逗号分隔'

-- 大量图片（考虑使用JSON类型）
picture JSON NULL COMMENT '图片URL数组'
```

#### 字段长度建议

| 图片数量 | 建议长度 | 说明 |
|---------|-----------|------|
| 1-3张 | VARCHAR(500) | 基础场景 |
| 3-10张 | VARCHAR(2000) | 常规场景 |
| 10+张 | VARCHAR(5000) | 大量图片 |

### 2. TypeHandler配置

#### 自动配置

```java
@Configuration
public class MybatisPlusConfig {
    
    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        
        // 添加分页插件
        interceptor.addInnerInterceptor(new PaginationInnerInterceptor(DbType.MYSQL));
        
        return interceptor;
    }
}
```

#### 手动配置（推荐）

```java
@Configuration
public class MybatisPlusConfig {
    
    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        interceptor.addInnerInterceptor(new PaginationInnerInterceptor(DbType.MYSQL));
        return interceptor;
    }
    
    @Bean
    public GlobalConfig globalConfig() {
        GlobalConfig globalConfig = new GlobalConfig();
        GlobalConfig.DbConfig dbConfig = new GlobalConfig.DbConfig();
        
        // 配置TypeHandler
        Map<String, Class<?>> typeHandlerMap = new HashMap<>();
        typeHandlerMap.put("java.util.List", StringListTypeHandler.class);
        dbConfig.setTypeHandlerMap(typeHandlerMap);
        
        globalConfig.setDbConfig(dbConfig);
        return globalConfig;
    }
}
```

### 3. 数据验证

#### 前端验证

```javascript
// 验证图片数量
function validateImages(images) {
  if (!images || images.length === 0) {
    return '请至少上传一张图片';
  }
  if (images.length > 10) {
    return '最多只能上传10张图片';
  }
  return null;
}

// 验证图片格式
function validateImageFormat(url) {
  const validFormats = ['.jpg', '.jpeg', '.png', '.gif', '.webp'];
  const extension = url.substring(url.lastIndexOf('.')).toLowerCase();
  return validFormats.includes(extension);
}
```

#### 后端验证

```java
public void validateImages(List<String> images) {
    if (images == null || images.isEmpty()) {
        throw new BusinessException("请至少上传一张图片");
    }
    
    if (images.size() > 10) {
        throw new BusinessException("最多只能上传10张图片");
    }
    
    for (String url : images) {
        if (!isValidImageUrl(url)) {
            throw new BusinessException("图片URL格式不正确");
        }
    }
}

private boolean isValidImageUrl(String url) {
    return url.matches("https?://.*\\.(jpg|jpeg|png|gif|webp)$");
}
```

### 4. 性能优化

#### 缓存优化

```java
@Service
public class HotelServiceImpl {
    
    @Cacheable(value = "hotel", key = "#id")
    public HotelVO getHotelById(Long id) {
        // 查询酒店信息
        HotelEntity hotel = hotelMapper.selectById(id);
        
        // TypeHandler自动转换图片列表
        return convertToVO(hotel);
    }
}
```

#### 批量查询

```java
// 批量查询酒店图片
public Map<Long, List<String>> batchGetHotelImages(List<Long> hotelIds) {
    List<HotelEntity> hotels = hotelMapper.selectBatchIds(hotelIds);
    
    return hotels.stream()
            .collect(Collectors.toMap(
                HotelEntity::getId,
                HotelEntity::getPicture
            ));
}
```

## 常见问题

### 1. 为什么使用逗号分隔而不是JSON？

**优点**:
- 存储空间更小
- 查询性能更好
- 兼容性更强

**缺点**:
- 不支持嵌套结构
- 需要自定义TypeHandler

### 2. TypeHandler什么时候执行？

**执行时机**:
- **保存时**: `setNonNullParameter()` - List<String> -> String
- **查询时**: `getNullableResult()` - String -> List<String>

**自动触发**: MyBatis-Plus会自动调用TypeHandler

### 3. 如何处理空值？

```java
// 数据库存储: NULL
// Java对象: null 或 空列表

if (pictures == null || pictures.isEmpty()) {
    // 处理空图片列表
}
```

### 4. 如何更新图片？

```java
// 方式1: 完全替换
hotel.setPicture(newUrls);  // 替换所有图片

// 方式2: 追加图片
List<String> existingPictures = hotel.getPicture();
existingPictures.addAll(newUrls);
hotel.setPicture(existingPictures);

// 方式3: 删除指定图片
List<String> existingPictures = hotel.getPicture();
existingPictures.remove(urlToRemove);
hotel.setPicture(existingPictures);
```

## 总结

多图片URL存储的最佳实践：

1. **数据库**: 使用VARCHAR类型，逗号分隔存储
2. **Java实体**: 使用List<String>类型，配置TypeHandler
3. **前端交互**: 直接使用数组格式，无需特殊处理
4. **数据转换**: TypeHandler自动处理List和String的转换
5. **验证**: 前后端都要验证图片数量和格式
6. **性能**: 使用缓存和批量查询优化性能

这种方案既保持了数据库的简洁性，又提供了良好的开发体验！