# XXL-Job 集成部署指南

## 概述

本文档介绍如何在 Pet-Life 项目中集成和部署 XXL-Job 分布式任务调度平台。

## 1. 项目集成完成情况

### 已完成的集成内容

✅ **依赖配置**
- 已在 pom.xml 中添加 XXL-Job 核心依赖
- 版本：2.3.1

✅ **配置文件**
- 在 application.yml 中添加 XXL-Job 配置
- 配置了调度中心地址、执行器信息等

✅ **配置类**
- 创建了 XxlJobConfig 配置类
- 配置了执行器 Bean

✅ **示例任务**
- 酒店数据同步任务 (HotelDataSyncJob)
- 房间价格日历任务 (RoomPriceCalendarJob)
- 订单清理任务 (OrderCleanupJob)
- 系统监控任务 (SystemMonitorJob)

✅ **工具类**
- 创建了 XxlJobUtil 工具类
- 提供了任务执行的通用工具方法

## 2. XXL-Job 调度中心部署

### 方式一：Docker 部署（推荐）

```bash
# 拉取官方镜像
docker pull xuxueli/xxl-job-admin:2.3.1

# 运行容器
docker run -d \
  --name xxl-job-admin \
  -p 8080:8080 \
  -e PARAMS="--spring.datasource.url=jdbc:mysql://39.105.134.176:3306/xxl_job?useUnicode=true&characterEncoding=UTF-8&autoReconnect=true&serverTimezone=Asia/Shanghai --spring.datasource.username=lhy123456 --spring.datasource.password=123456" \
  xuxueli/xxl-job-admin:2.3.1
```

### 方式二：源码部署

1. **下载源码**
```bash
git clone https://github.com/xuxueli/xxl-job.git
cd xxl-job
```

2. **初始化数据库**
```sql
-- 创建数据库
CREATE DATABASE IF NOT EXISTS `xxl_job` DEFAULT CHARACTER SET utf8mb4;

-- 执行SQL脚本（位于 /xxl-job/doc/db/tables_xxl_job.sql）
```

3. **修改配置**
```properties
# application.properties
spring.datasource.url=jdbc:mysql://39.105.134.176:3306/xxl_job
spring.datasource.username=lhy123456
spring.datasource.password=123456
```

4. **打包部署**
```bash
mvn clean package
java -jar xxl-job-admin-2.3.1.jar
```

## 3. 项目配置说明

### 调度中心配置

```yaml
xxl:
  job:
    admin:
      addresses: http://39.105.134.176:8080/xxl-job-admin  # 调度中心地址
    accessToken: default_token  # 调度中心通讯令牌
    executor:
      appname: Pet-Life  # 执行器AppName
      port: 9999  # 执行器端口
      logpath: ./logs/xxl-job  # 执行器日志路径
      logretentiondays: 30  # 日志保存天数
```

### 执行器自动注册

项目启动后，执行器会自动注册到调度中心。在调度中心管理界面可以看到：

- **执行器名称**: Pet-Life
- **执行器地址**: 自动获取的IP:9999
- **注册方式**: 自动注册

## 4. 任务配置指南

### 在调度中心添加任务

1. **登录调度中心**
   - 地址: http://39.105.134.176:8080/xxl-job-admin
   - 默认账号: admin
   - 默认密码: 123456

2. **添加执行器**
   - 执行器名称: Pet-Life
   - 注册方式: 自动注册

3. **添加任务示例**

#### 任务1: 酒店经纬度同步
- **任务描述**: 同步酒店经纬度信息
- **路由策略**: 轮询
- **Cron**: `0 0 2 * * ?` (每天凌晨2点)
- **JobHandler**: `syncHotelCoordinates`

#### 任务2: 价格日历生成
- **任务描述**: 自动生成未来7天价格日历
- **路由策略**: 轮询
- **Cron**: `0 0 1 * * ?` (每天凌晨1点)
- **JobHandler**: `generatePriceCalendar`

#### 任务3: 超时订单清理
- **任务描述**: 清理超时未支付订单
- **路由策略**: 轮询
- **Cron**: `0 */1 * * * ?` (每分钟)
- **JobHandler**: `cleanTimeoutOrders`

#### 任务4: 系统资源监控
- **任务描述**: 监控系统资源使用情况
- **路由策略**: 轮询
- **Cron**: `0 */5 * * * ?` (每5分钟)
- **JobHandler**: `systemResourceMonitor`

## 5. 任务执行日志

### 日志文件位置
```
./logs/xxl-job/
├── Pet-Life_9999.log        # 执行器日志
└── jobhandler/              # 任务执行日志
    ├── syncHotelCoordinates.log
    ├── generatePriceCalendar.log
    └── ...
```

### 日志查看方式

1. **调度中心界面**
   - 在任务管理界面查看执行日志
   - 支持实时日志查看

2. **本地文件查看**
```bash
# 查看执行器日志
tail -f ./logs/xxl-job/Pet-Life_9999.log

# 查看特定任务日志
tail -f ./logs/xxl-job/jobhandler/syncHotelCoordinates.log
```

## 6. 故障排查

### 常见问题

#### 问题1: 执行器无法注册
**症状**: 调度中心看不到执行器
**解决方案**:
1. 检查网络连通性
2. 验证调度中心地址配置
3. 检查防火墙设置

#### 问题2: 任务执行失败
**症状**: 任务状态显示失败
**解决方案**:
1. 查看任务执行日志
2. 检查任务参数配置
3. 验证业务逻辑代码

#### 问题3: 任务未触发
**症状**: 任务状态一直为"待执行"
**解决方案**:
1. 检查Cron表达式是否正确
2. 验证调度中心时间设置
3. 检查任务状态是否为"运行中"

### 监控指标

- **执行器状态**: 在线/离线
- **任务执行次数**: 成功/失败统计
- **执行时间**: 平均执行时长
- **资源使用**: 内存、CPU使用率

## 7. 最佳实践

### 任务设计原则

1. **幂等性**: 任务支持重复执行
2. **事务性**: 关键操作要有事务保证
3. **可监控**: 任务执行要有详细日志
4. **容错性**: 任务失败要有重试机制

### 性能优化

1. **批量操作**: 使用批量插入/更新
2. **异步处理**: 耗时操作使用异步
3. **分页处理**: 大数据量时分页处理
4. **连接池**: 合理配置数据库连接池

## 8. 扩展开发

### 添加新任务

1. **创建任务类**
```java
@Component
public class NewJobHandler {
    
    @XxlJob("newJobHandler")
    public void execute() {
        // 任务逻辑
    }
}
```

2. **在调度中心配置任务**

### 自定义任务参数

```java
@XxlJob("paramJobHandler")
public void paramJobHandler() {
    // 获取任务参数
    String param = XxlJobHelper.getJobParam();
    
    // 解析参数
    int value = XxlJobUtil.JobParamParser.parseInt(param, 0);
}
```

## 9. 安全考虑

### 访问控制
- 调度中心设置强密码
- 限制调度中心访问IP
- 定期更换accessToken

### 数据安全
- 敏感参数加密存储
- 任务日志脱敏处理
- 定期备份任务配置

## 10. 后续优化方向

1. **任务依赖管理**: 实现任务间的依赖关系
2. **任务分片处理**: 支持大数据量任务分片
3. **任务优先级**: 实现任务执行优先级
4. **任务告警**: 集成告警通知机制

---

**注意**: 部署前请确保数据库连接信息正确，并根据实际环境调整配置参数。