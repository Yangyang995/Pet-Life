# 布隆过滤器违规词过滤使用文档

## 概述

本文档介绍如何使用布隆过滤器进行高效的违规词检测和过滤。布隆过滤器是一种空间效率很高的概率型数据结构，用于判断一个元素是否在集合中。

## 核心组件

### 1. SensitiveWordBloomFilter（布隆过滤器）

**位置**: `com.petlife.life.front.config.SensitiveWordBloomFilter`

**功能**:
- 初始化布隆过滤器
- 检查文本是否包含违规词
- 添加违规词

**配置参数**:
```java
// 预期插入的违规词数量
private static final long EXPECTED_INSERTIONS = 10000L;

// 可接受的误判率（0~1，值越小内存占用越高）
private static final double FALSE_POSITIVE_RATE = 0.001;
```

### 2. SensitiveWordFilter（违规词过滤器）

**位置**: `com.petlife.life.front.util.SensitiveWordFilter`

**功能**:
- 检查文本是否包含违规词
- 查找文本中的违规词
- 过滤文本中的违规词
- 添加新的违规词

## 使用方法

### 1. 在评价系统中使用

#### 创建评价时过滤违规词

```java
@Service
@RequiredArgsConstructor
public class ProductReviewIServiceImpl {
    
    private final SensitiveWordFilter sensitiveWordFilter;
    
    @Override
    public ProductReviewVO createReview(ProductReviewDTO dto, Long userId) {
        String content = dto.getContent();
        
        // 检查评价内容是否包含违规词
        if (StrUtil.isNotBlank(content)) {
            sensitiveWordFilter.validateAndThrow(content, "评价内容");
        }
        
        // 保存评价...
    }
}
```

#### 追加评价时过滤违规词

```java
@Override
public ProductReviewVO appendReview(ProductReviewAppendDTO dto, Long userId) {
    String content = dto.getContent();
    
    // 检查追加评价内容是否包含违规词
    if (StrUtil.isNotBlank(content)) {
        sensitiveWordFilter.validateAndThrow(content, "追加评价内容");
    }
    
    // 保存追加评价...
}
```

### 2. 基本使用方法

#### 检查文本是否包含违规词

```java
@Autowired
private SensitiveWordFilter sensitiveWordFilter;

public void checkContent(String content) {
    if (sensitiveWordFilter.containsSensitiveWord(content)) {
        System.out.println("内容包含违规词");
    } else {
        System.out.println("内容正常");
    }
}
```

#### 查找文本中的违规词

```java
public void findViolations(String content) {
    List<String> sensitiveWords = sensitiveWordFilter.findSensitiveWords(content);
    if (!sensitiveWords.isEmpty()) {
        System.out.println("发现违规词：" + String.join("、", sensitiveWords));
    }
}
```

#### 过滤文本中的违规词

```java
public void filterContent(String content) {
    // 使用默认替换字符 *
    String filtered = sensitiveWordFilter.filterSensitiveWords(content);
    System.out.println("过滤后：" + filtered);
    
    // 使用自定义替换字符 #
    String filtered2 = sensitiveWordFilter.filterSensitiveWords(content, "#");
    System.out.println("过滤后：" + filtered2);
}
```

#### 验证并抛出异常

```java
public void validateContent(String content) {
    try {
        sensitiveWordFilter.validateAndThrow(content, "评论内容");
        System.out.println("内容验证通过");
    } catch (IllegalArgumentException e) {
        System.out.println("验证失败：" + e.getMessage());
    }
}
```

#### 添加新的违规词

```java
public void addSensitiveWord(String word) {
    sensitiveWordFilter.addSensitiveWord(word);
    System.out.println("已添加违规词：" + word);
}

// 批量添加
public void addSensitiveWords(List<String> words) {
    sensitiveWordFilter.addSensitiveWords(words);
    System.out.println("已批量添加" + words.size() + "个违规词");
}
```

### 3. API接口使用

#### 检查文本是否包含违规词

```bash
POST /api/sensitive-word/check
Content-Type: application/json

"这个酒店服务很好，环境也不错"
```

**响应**:
```json
{
  "code": 200,
  "message": "success",
  "data": false
}
```

#### 查找文本中的违规词

```bash
POST /api/sensitive-word/find
Content-Type: application/json

"这个酒店服务很好，暴力环境也不错"
```

**响应**:
```json
{
  "code": 200,
  "message": "success",
  "data": ["暴力"]
}
```

#### 过滤文本中的违规词

```bash
POST /api/sensitive-word/filter?replacement=*
Content-Type: application/json

"这个酒店服务很好，暴力环境也不错"
```

**响应**:
```json
{
  "code": 200,
  "message": "success",
  "data": "这个酒店服务很好，**环境也不错"
}
```

#### 添加违规词

```bash
POST /api/sensitive-word/add
Content-Type: application/json

"新违规词"
```

**响应**:
```json
{
  "code": 200,
  "message": "success",
  "data": true
}
```

## 布隆过滤器原理

### 工作原理

1. **初始化**: 创建一个位数组和多个哈希函数
2. **添加元素**: 对元素进行多次哈希，将位数组对应位置设为1
3. **查询元素**: 对元素进行多次哈希，检查对应位置是否都为1
   - 如果都为1：可能存在（有误判可能）
   - 如果有任一为0：一定不存在

### 优点

- **空间效率高**: 比哈希表节省90%以上的空间
- **查询速度快**: 时间复杂度为O(k)，k为哈希函数数量
- **适合大数据**: 可以处理海量数据

### 缺点

- **存在误判**: 可能将不存在的元素误判为存在
- **不支持删除**: 无法删除已添加的元素
- **需要预估大小**: 需要预先估计元素数量

### 误判率计算

误判率与以下因素相关：
- 预期插入元素数量
- 位数组大小
- 哈希函数数量

**推荐配置**:
```java
// 小规模应用（<1万违规词）
EXPECTED_INSERTIONS = 10000L
FALSE_POSITIVE_RATE = 0.001  // 0.1%误判率

// 中等规模应用（1-10万违规词）
EXPECTED_INSERTIONS = 100000L
FALSE_POSITIVE_RATE = 0.001  // 0.1%误判率

// 大规模应用（>10万违规词）
EXPECTED_INSERTIONS = 1000000L
FALSE_POSITIVE_RATE = 0.01  // 1%误判率
```

## 最佳实践

### 1. 违规词管理

```java
@Component
public class SensitiveWordManager {
    
    private final SensitiveWordFilter filter;
    
    @PostConstruct
    public void init() {
        // 从数据库加载违规词
        List<String> words = loadFromDatabase();
        filter.addSensitiveWords(words);
    }
    
    // 定时更新违规词
    @Scheduled(cron = "0 0 2 * * ?")
    public void updateSensitiveWords() {
        List<String> words = loadFromDatabase();
        filter.addSensitiveWords(words);
    }
}
```

### 2. 分级过滤

```java
public class MultiLevelFilter {
    
    // 第一级：布隆过滤器快速过滤
    private final SensitiveWordFilter bloomFilter;
    
    // 第二级：精确匹配（用于布隆过滤器命中的情况）
    private final Set<String> exactWords;
    
    public boolean containsSensitiveWord(String text) {
        if (!bloomFilter.containsSensitiveWord(text)) {
            return false;
        }
        
        // 布隆过滤器命中，进行精确验证
        List<String> words = bloomFilter.findSensitiveWords(text);
        return words.stream().anyMatch(exactWords::contains);
    }
}
```

### 3. 性能优化

```java
// 批量检查
public List<String> batchCheck(List<String> contents) {
    return contents.parallelStream()
            .filter(this::containsSensitiveWord)
            .collect(Collectors.toList());
}

// 异步检查
public CompletableFuture<Boolean> asyncCheck(String content) {
    return CompletableFuture.supplyAsync(
        () -> containsSensitiveWord(content),
        threadPoolExecutor
    );
}
```

## 注意事项

1. **误判处理**: 布隆过滤器存在误判，对于关键场景建议结合其他验证手段
2. **内存占用**: 违规词数量越多，内存占用越大
3. **初始化时机**: 确保在应用启动时完成初始化
4. **动态更新**: 违规词应该支持动态更新，定期刷新
5. **性能监控**: 监控过滤器的命中率和误判率

## 扩展功能

### 1. 支持正则表达式

```java
public class RegexSensitiveFilter {
    private final List<Pattern> patterns;
    
    public boolean containsSensitiveWord(String text) {
        return patterns.stream()
                .anyMatch(pattern -> pattern.matcher(text).find());
    }
}
```

### 2. 支持同义词

```java
public class SynonymSensitiveFilter {
    private final Map<String, List<String>> synonyms;
    
    public List<String> expandWords(String word) {
        return synonyms.getOrDefault(word, Collections.singletonList(word));
    }
}
```

### 3. 支持上下文

```java
public class ContextSensitiveFilter {
    public boolean containsSensitiveWord(String text, String context) {
        // 根据上下文判断是否真的违规
        return checkWithContext(text, context);
    }
}
```

## 总结

布隆过滤器是一种高效的违规词检测方案，特别适合：
- 违规词数量较大的场景
- 对误判有一定容忍度的场景
- 需要快速响应的场景

在实际应用中，建议：
1. 使用布隆过滤器作为第一道防线
2. 对命中的情况进行精确验证
3. 定期更新违规词库
4. 监控过滤效果和性能