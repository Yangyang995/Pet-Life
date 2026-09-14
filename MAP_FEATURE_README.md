# 宠物寄养地图展示功能说明

## 功能概述

本功能为宠物寄养平台提供了完整的地图展示和智能筛选系统，支持以下核心功能：

### 1. 地图展示功能
- **高德地图集成**：使用高德地图API展示寄养家庭位置
- **缩放拖动**：支持地图缩放、拖动操作
- **用户定位**：一键定位到用户当前位置
- **标记点显示**：在地图上显示寄养家庭位置标记

### 2. 智能筛选功能
- **区域筛选**：按地图可视范围筛选寄养家庭
- **寄养类型**：个人寄养/机构寄养筛选
- **宠物类型**：猫、狗、其他宠物类型筛选
- **多维度筛选**：价格区间、评分范围、接单量筛选
- **关键词搜索**：支持名称和描述关键词搜索

### 3. 智能排序功能
- **综合排序**：距离、评分、价格权重综合排序
- **距离排序**：按距离用户当前位置排序
- **评分排序**：按寄养家庭评分排序
- **价格排序**：按寄养价格排序
- **接单量排序**：按历史接单量排序

### 4. 标记点交互功能
- **点击交互**：点击标记点显示寄养家庭简要信息
- **信息弹窗**：显示评分、价格、空位等关键信息
- **聚类显示**：数量多时自动聚类显示
- **详情跳转**：支持查看寄养家庭详情页面

## 后端API接口

### 1. 地图查询寄养方列表
- **接口路径**：`POST /api/foster/provider/map/list`
- **请求参数**：ProviderMapQuery对象
- **返回结果**：List<ProviderMapVO>

### 2. 获取地图标记点聚类数据
- **接口路径**：`POST /api/foster/provider/map/clusters`
- **请求参数**：ProviderMapQuery对象
- **返回结果**：聚类数据Map<String, Object>

### 3. 根据经纬度获取附近寄养方
- **接口路径**：`GET /api/foster/provider/nearby`
- **请求参数**：lng(经度), lat(纬度), radius(半径)
- **返回结果**：List<ProviderMapVO>

## 核心类说明

### 1. ProviderMapQuery (查询参数类)
- 继承PageParam，支持分页查询
- 包含地图边界、筛选条件、排序方式等字段
- 支持多维度查询参数

### 2. ProviderMapVO (地图展示VO类)
- 包含地图标记点所需信息
- 扩展了距离计算、空位统计等字段
- 支持标记点图标动态生成

### 3. MapSortEnum (排序枚举类)
- 定义五种排序方式
- 支持枚举值和描述映射

### 4. FosterProviderServiceImpl (服务实现类)
- 实现了地图查询的核心业务逻辑
- 包含缓存处理、参数验证、错误处理
- 支持逻辑过期缓存策略

## 前端集成示例

### 1. 基础地图配置
```javascript
// 初始化高德地图
const map = new AMap.Map('map-container', {
    zoom: 12,
    center: [116.397428, 39.90923],
    viewMode: '3D'
});
```

### 2. 数据加载示例
```javascript
// 加载地图数据
async function loadMapData() {
    const query = {
        minLng: bounds.southwest.lng,
        maxLng: bounds.northeast.lng,
        minLat: bounds.southwest.lat,
        maxLat: bounds.northeast.lat,
        providerType: 'PERSONAL',
        sortBy: 'DISTANCE'
    };
    
    const response = await fetch('/api/foster/provider/map/list', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(query)
    });
    
    const result = await response.json();
    // 处理返回数据...
}
```

### 3. 标记点交互示例
```javascript
// 添加标记点点击事件
marker.on('click', function() {
    const infoWindow = new AMap.InfoWindow({
        content: `
            <div>
                <h5>${provider.name}</h5>
                <p>评分：${provider.totalScore} ⭐</p>
                <p>价格：${provider.pricePerDay} 元/天</p>
                <p>空位：${provider.vacancy} 个</p>
            </div>
        `
    });
    infoWindow.open(map, [provider.longitude, provider.latitude]);
});
```

## 部署配置

### 1. 高德地图API配置
- 申请高德地图Web服务API Key
- 在前端页面中配置API Key
- 确保域名在白名单中

### 2. Redis配置
- 配置Redis连接信息
- 设置合适的缓存过期时间
- 配置GEO地理位置存储

### 3. 前端部署
- 将前端示例代码部署到Web服务器
- 配置API接口地址
- 设置跨域访问权限

## 性能优化

### 1. 缓存策略
- 使用逻辑过期缓存减少数据库压力
- 地图查询结果缓存1小时
- 支持缓存穿透防护

### 2. 查询优化
- 数据库索引优化（经纬度、评分、价格等字段）
- 分页查询避免大数据量传输
- 聚类算法减少前端渲染压力

### 3. 前端优化
- 标记点懒加载
- 聚类显示优化
- 地图事件防抖处理

## 注意事项

1. **API密钥安全**：不要在前端代码中硬编码API密钥
2. **数据权限**：确保只显示已审核通过的寄养家庭
3. **性能监控**：监控地图API调用频率和响应时间
4. **用户体验**：提供加载状态和错误提示

## 扩展功能建议

1. **实时位置更新**：集成WebSocket实现寄养家庭位置实时更新
2. **路线规划**：添加从用户位置到寄养家庭的路线规划
3. **收藏功能**：支持用户收藏常用寄养家庭
4. **评价系统**：集成用户评价和评分系统
5. **预约功能**：支持在线预约寄养服务

## 技术支持

如有技术问题，请参考：
- 高德地图API文档
- Spring Boot官方文档
- Redis GEO命令文档
- 前端地图组件文档