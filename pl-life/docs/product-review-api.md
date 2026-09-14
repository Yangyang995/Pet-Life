# 产品评价功能文档

## 概述

产品评价功能为Pet-Life旅游模块提供了完整的评价系统，支持用户对酒店和景区产品进行评价、追加评价、删除和恢复评价等功能。系统使用Redis缓存来提升查询性能。

## 数据库表结构

### t_product_review

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | BIGINT | 主键ID |
| order_id | BIGINT | 订单ID |
| product_id | BIGINT | 产品ID |
| user_id | BIGINT | 用户ID |
| parent_id | BIGINT | 父评价ID，用于追加评价，NULL表示主评价 |
| rating | TINYINT | 评分 1-5星 |
| content | VARCHAR(1000) | 评价内容 |
| images | VARCHAR(2000) | 评价图片，多个用逗号分隔 |
| merchant_reply | VARCHAR(1000) | 商家回复 |
| is_deleted | TINYINT(1) | 是否删除 0-正常 1-已删除 |
| create_time | DATETIME | 创建时间 |
| update_time | DATETIME | 更新时间 |

## 核心功能

### 1. 创建评价

**接口**: `POST /api/travel/review/create`

**请求参数**:
```json
{
  "orderId": 123456,
  "productId": 789012,
  "rating": 5,
  "content": "酒店环境很好，服务也很周到！",
  "images": "http://example.com/image1.jpg,http://example.com/image2.jpg"
}
```

**功能说明**:
- 只能评价已完成的订单
- 每个订单只能创建一次主评价
- 如果订单已评价，需要使用追加评价功能
- 评分范围为1-5星
- 支持上传多张图片，用逗号分隔

**响应示例**:
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "orderId": 123456,
    "productId": 789012,
    "userId": 1001,
    "parentId": null,
    "rating": 5,
    "content": "酒店环境很好，服务也很周到！",
    "imageList": [
      "http://example.com/image1.jpg",
      "http://example.com/image2.jpg"
    ],
    "merchantReply": null,
    "isDeleted": false,
    "createTime": "2024-01-15T10:30:00",
    "updateTime": "2024-01-15T10:30:00",
    "appendReviews": []
  }
}
```

### 2. 追加评价

**接口**: `POST /api/travel/review/append`

**请求参数**:
```json
{
  "parentId": 1,
  "content": "补充一下，早餐也很不错！",
  "images": "http://example.com/image3.jpg"
}
```

**功能说明**:
- 只能追加自己的评价
- 追加评价不包含评分
- 可以对已删除的评价进行追加
- 支持多级追加评价

**响应示例**:
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 2,
    "orderId": 123456,
    "productId": 789012,
    "userId": 1001,
    "parentId": 1,
    "rating": null,
    "content": "补充一下，早餐也很不错！",
    "imageList": [
      "http://example.com/image3.jpg"
    ],
    "merchantReply": null,
    "isDeleted": false,
    "createTime": "2024-01-16T08:20:00",
    "updateTime": "2024-01-16T08:20:00"
  }
}
```

### 3. 删除评价

**接口**: `DELETE /api/travel/review/{reviewId}`

**功能说明**:
- 只能删除自己的评价
- 使用软删除机制，数据不会真正删除
- 删除后可以恢复

**响应示例**:
```json
{
  "code": 200,
  "message": "success",
  "data": true
}
```

### 4. 恢复评价

**接口**: `POST /api/travel/review/{reviewId}/restore`

**功能说明**:
- 只能恢复自己删除的评价
- 恢复后评价重新显示

**响应示例**:
```json
{
  "code": 200,
  "message": "success",
  "data": true
}
```

### 5. 评价详情

**接口**: `GET /api/travel/review/{reviewId}`

**功能说明**:
- 查看评价详情
- 包含所有追加评价

**响应示例**:
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "orderId": 123456,
    "productId": 789012,
    "userId": 1001,
    "userNickname": "用户昵称",
    "userAvatar": "http://example.com/avatar.jpg",
    "parentId": null,
    "rating": 5,
    "content": "酒店环境很好，服务也很周到！",
    "imageList": [
      "http://example.com/image1.jpg",
      "http://example.com/image2.jpg"
    ],
    "merchantReply": null,
    "isDeleted": false,
    "createTime": "2024-01-15T10:30:00",
    "updateTime": "2024-01-15T10:30:00",
    "appendReviews": [
      {
        "id": 2,
        "orderId": 123456,
        "productId": 789012,
        "userId": 1001,
        "userNickname": "用户昵称",
        "userAvatar": "http://example.com/avatar.jpg",
        "parentId": 1,
        "rating": null,
        "content": "补充一下，早餐也很不错！",
        "imageList": [
          "http://example.com/image3.jpg"
        ],
        "merchantReply": null,
        "isDeleted": false,
        "createTime": "2024-01-16T08:20:00",
        "updateTime": "2024-01-16T08:20:00"
      }
    ]
  }
}
```

### 6. 产品评价分页

**接口**: `GET /api/travel/review/page`

**请求参数**:
```
productId: 789012 (必填)
rating: 5 (可选，按评分筛选)
includeDeleted: false (可选，是否包含已删除评价)
onlyMainReview: true (可选，是否只查询主评价)
current: 1 (页码)
pageSize: 10 (每页条数)
```

**功能说明**:
- 分页查询产品评价
- 支持按评分筛选
- 默认只查询主评价
- 使用Redis缓存提升性能

**响应示例**:
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "records": [
      {
        "id": 1,
        "orderId": 123456,
        "productId": 789012,
        "userId": 1001,
        "userNickname": "用户昵称",
        "userAvatar": "http://example.com/avatar.jpg",
        "parentId": null,
        "rating": 5,
        "content": "酒店环境很好，服务也很周到！",
        "imageList": [
          "http://example.com/image1.jpg",
          "http://example.com/image2.jpg"
        ],
        "merchantReply": null,
        "isDeleted": false,
        "createTime": "2024-01-15T10:30:00",
        "updateTime": "2024-01-15T10:30:00",
        "appendReviews": []
      }
    ],
    "total": 100,
    "size": 10,
    "current": 1,
    "pages": 10
  }
}
```

### 7. 产品评价统计

**接口**: `GET /api/travel/review/stats/{productId}`

**功能说明**:
- 获取产品的评价统计信息
- 包含总评价数、平均评分、好评率
- 使用Redis缓存提升性能

**响应示例**:
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "totalCount": 100,
    "averageRating": 4.5,
    "positiveRate": 0.80
  }
}
```

### 8. 我的评价

**接口**: `GET /api/travel/review/my`

**请求参数**:
```
status: 0 (可选，0-正常，1-已删除，不传查全部)
current: 1 (页码)
pageSize: 10 (每页条数)
```

**功能说明**:
- 查看当前用户的所有评价
- 支持按状态筛选

**响应示例**:
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "records": [
      {
        "id": 1,
        "orderId": 123456,
        "productId": 789012,
        "userId": 1001,
        "userNickname": "用户昵称",
        "userAvatar": "http://example.com/avatar.jpg",
        "parentId": null,
        "rating": 5,
        "content": "酒店环境很好，服务也很周到！",
        "imageList": [
          "http://example.com/image1.jpg"
        ],
        "merchantReply": null,
        "isDeleted": false,
        "createTime": "2024-01-15T10:30:00",
        "updateTime": "2024-01-15T10:30:00",
        "appendReviews": []
      }
    ],
    "total": 10,
    "size": 10,
    "current": 1,
    "pages": 1
  }
}
```

## Redis缓存策略

### 缓存键设计

1. **评价列表缓存**: `product:review:{productId}:{page}:{pageSize}`
2. **评价统计缓存**: `product:review:stats:{productId}`

### 缓存过期时间

- 缓存过期时间：30分钟
- 使用随机过期时间避免缓存雪崩

### 缓存更新策略

- 创建评价后清除相关产品的评价缓存
- 追加评价后清除相关产品的评价缓存
- 删除/恢复主评价后清除相关产品的评价缓存

## 业务规则

1. **评价权限**
   - 只能评价自己的订单
   - 只能评价已完成的订单
   - 每个订单只能创建一次主评价

2. **追加评价**
   - 只能追加自己的评价
   - 可以对已删除的评价进行追加
   - 追加评价不包含评分

3. **删除/恢复**
   - 只能删除/恢复自己的评价
   - 使用软删除机制
   - 可以恢复已删除的评价

4. **评分规则**
   - 评分范围：1-5星
   - 只有主评价包含评分
   - 追加评价不包含评分

## 错误码说明

| 错误码 | 说明 |
|--------|------|
| 200 | 操作成功 |
| 400 | 请求参数错误 |
| 401 | 未登录 |
| 403 | 无权限操作 |
| 404 | 资源不存在 |
| 500 | 服务器内部错误 |

## 使用示例

### 完整评价流程

1. **用户完成订单后创建评价**
```bash
POST /api/travel/review/create
Content-Type: application/json

{
  "orderId": 123456,
  "productId": 789012,
  "rating": 5,
  "content": "酒店环境很好，服务也很周到！",
  "images": "http://example.com/image1.jpg"
}
```

2. **用户追加评价**
```bash
POST /api/travel/review/append
Content-Type: application/json

{
  "parentId": 1,
  "content": "补充一下，早餐也很不错！",
  "images": "http://example.com/image2.jpg"
}
```

3. **其他用户查看产品评价**
```bash
GET /api/travel/review/page?productId=789012&current=1&pageSize=10
```

4. **查看评价统计**
```bash
GET /api/travel/review/stats/789012
```

5. **用户删除自己的评价**
```bash
DELETE /api/travel/review/1
```

6. **用户恢复评价**
```bash
POST /api/travel/review/1/restore
```

## 技术实现

### 后端技术栈

- **框架**: Spring Boot
- **ORM**: MyBatis-Plus
- **缓存**: Redis
- **数据库**: MySQL

### 核心类说明

1. **实体类**: `ProductReviewEntity`
2. **DTO类**: `ProductReviewDTO`, `ProductReviewAppendDTO`, `ProductReviewQueryDTO`
3. **VO类**: `ProductReviewVO`, `ProductReviewStatsVO`
4. **Mapper**: `ProductReviewMapper`
5. **Service**: `ProductReviewIService`, `ProductReviewIServiceImpl`
6. **Controller**: `ProductReviewController`

### 性能优化

1. **Redis缓存**: 评价列表和统计数据使用Redis缓存
2. **索引优化**: 数据库表添加了多个索引提升查询性能
3. **分页查询**: 使用MyBatis-Plus分页插件
4. **批量查询**: 追加评价使用批量查询减少数据库访问

## 注意事项

1. **图片上传**: 图片URL需要通过文件上传服务获取
2. **敏感词过滤**: 评价内容建议添加敏感词过滤
3. **评价审核**: 建议添加评价审核机制
4. **防刷评价**: 建议添加防刷评价机制
5. **缓存一致性**: 注意维护Redis缓存与数据库的一致性

## 扩展功能建议

1. **评价点赞**: 添加评价点赞功能
2. **评价回复**: 商家可以回复用户评价
3. **评价图片**: 支持评价图片上传和管理
4. **评价标签**: 添加评价标签功能
5. **评价排序**: 支持多种排序方式（时间、评分等）
6. **评价筛选**: 支持更多筛选条件（有图、有回复等）