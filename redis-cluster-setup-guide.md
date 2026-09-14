# Redis集群配置指南

## 问题分析
你的Redis集群节点显示`127.0.0.1`而不是`192.168.59.128`，这是因为缺少`cluster-announce-ip`配置。

## 解决方案

### 1. 为每个节点创建正确的配置文件

**节点1 (6380端口) - redis-6380.conf:**
```conf
port 6380
bind 0.0.0.0
cluster-enabled yes
cluster-config-file nodes-6380.conf
cluster-node-timeout 5000
cluster-announce-ip 192.168.59.128
cluster-announce-port 6380
cluster-announce-bus-port 16380
appendonly yes
dir /data/redis-6380
```

**节点2 (6381端口) - redis-6381.conf:**
```conf
port 6381
bind 0.0.0.0
cluster-enabled yes
cluster-config-file nodes-6381.conf
cluster-node-timeout 5000
cluster-announce-ip 192.168.59.128
cluster-announce-port 6381
cluster-announce-bus-port 16381
appendonly yes
dir /data/redis-6381
```

**为所有6个节点创建类似的配置文件（6380-6385）**

### 2. 重启Redis集群

```bash
# 停止所有Redis节点
redis-cli -p 6380 shutdown
redis-cli -p 6381 shutdown
# ... 其他端口

# 使用新配置启动集群
redis-server /path/to/redis-6380.conf
redis-server /path/to/redis-6381.conf
# ... 其他节点

# 重新创建集群（如果数据不重要）
redis-cli --cluster create 192.168.59.128:6380 192.168.59.128:6381 \
  192.168.59.128:6382 192.168.59.128:6383 \
  192.168.59.128:6384 192.168.59.128:6385 \
  --cluster-replicas 1
```

### 3. 验证集群配置

```bash
# 检查集群节点信息
redis-cli -h 192.168.59.128 -p 6380 cluster nodes

# 应该看到类似这样的输出（显示正确的IP地址）：
# 8e38df8cac82d4b382084df37e8179cb455d19de 192.168.59.128:6380@16380 myself,master
# f9036402835e46bafa85d22e8144f7f468b8e78b 192.168.59.128:6385@16385 master
# ...
```

## 关键配置说明

### cluster-announce-ip
- **作用**：指定集群节点对外通信时使用的IP地址
- **重要性**：如果没有配置，节点会使用默认的本地地址
- **值**：应该设置为虚拟机的外部可访问IP（192.168.59.128）

### cluster-announce-port
- **作用**：指定集群节点对外通信时使用的端口
- **值**：每个节点使用自己的端口号

### cluster-announce-bus-port
- **作用**：集群总线通信端口
- **计算**：通常是端口号 + 10000

## 应用配置保持现状

你的Spring Boot应用配置已经是正确的：
- **application.yml**：配置了正确的虚拟机IP和端口
- **RedissonConfig**：添加了NatMapper处理地址映射
- **RedisConfig**：配置了集群拓扑刷新

## 验证步骤

1. 按照上述指南修改Redis集群配置
2. 重启Redis集群
3. 使用`redis-cli cluster nodes`验证节点地址
4. 重启Spring Boot应用
5. 检查应用日志，确认连接成功

## 常见问题

### Q: 修改配置后集群节点信息还是显示127.0.0.1？
A: 可能需要重新创建集群，或者确保所有节点都使用了新的配置文件。

### Q: 应用仍然连接失败？
A: 检查虚拟机防火墙是否开放了6380-6385端口。

### Q: 数据会丢失吗？
A: 如果重新创建集群，现有数据会丢失。可以先备份数据。