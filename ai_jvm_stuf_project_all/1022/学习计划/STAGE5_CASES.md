# 第五阶段：监控和诊断工具 - 案例分析

## 案例1：使用jstat诊断GC问题

### 问题现象
```
- 应用响应时间：100ms → 500ms+
- 用户投诉应用卡顿
- 不知道是什么原因
```

### 诊断过程

#### Step 1: 使用jps查找进程
```
jps -l -v
// 输出：
// 12345 com.example.Application -Xms2g -Xmx2g -XX:+UseG1GC
```

#### Step 2: 使用jstat监控GC
```
jstat -gc -h10 12345 1000 30
// 每秒输出一次，共30次

输出示例：
S0C    S1C    S0U    S1U    EC       EU       OC       OU       MC       MU    CCSC   CCSU   YGC     YGCT    FGC    FGCT     GCT
256.0  256.0  0.0    256.0  2048.0   1800.0   4096.0   3500.0   21248.0  20480.0 2560.0 2400.0 100     5.0     5      2.0     7.0
256.0  256.0  256.0  0.0    2048.0   100.0    4096.0   3600.0   21248.0  20480.0 2560.0 2400.0 101     5.1     5      2.0     7.1
```

#### Step 3: 分析GC日志
```
观察：
- YGC（Young GC）：100次，YGCT（Young GC总时间）：5.0秒
- FGC（Full GC）：5次，FGCT（Full GC总时间）：2.0秒
- 平均Young GC时间：50ms
- 平均Full GC时间：400ms

结论：
- Full GC频率过高（5次）
- Full GC停顿时间过长（400ms）
- 这是导致应用卡顿的原因
```

### 解决方案

#### 方案1：增加堆大小
```
调整前：
-Xms2g -Xmx2g

调整后：
-Xms4g -Xmx4g

效果：
- Full GC频率：5次 → 1次
- Full GC停顿时间：400ms → 100ms
- 应用响应时间：500ms → 150ms
```

#### 方案2：切换到G1GC
```
调整前：
-XX:+UseG1GC

调整后：
-XX:+UseG1GC -XX:MaxGCPauseMillis=200

效果：
- Full GC停顿时间：400ms → 200ms
- 应用响应时间：500ms → 250ms
```

### 优化结果

| 指标 | 优化前 | 优化后 | 改进 |
|------|-------|-------|------|
| Full GC频率 | 5次 | 1次 | 80% ↓ |
| 停顿时间 | 400ms | 100ms | 75% ↓ |
| 响应时间 | 500ms | 150ms | 70% ↓ |

---

## 案例2：使用VisualVM诊断内存泄漏

### 问题现象
```
- 堆内存使用：2GB → 8GB（24小时）
- 应用响应时间：100ms → 3000ms+
- 最终导致应用崩溃
```

### 诊断过程

#### Step 1: 启动VisualVM
```
visualvm
```

#### Step 2: 连接到应用
```
1. 在VisualVM中选择应用进程
2. 查看Monitor标签
3. 观察堆内存使用趋势
```

#### Step 3: 生成堆转储
```
1. 在VisualVM中右键选择"Heap Dump"
2. 等待堆转储完成
3. 自动打开堆转储分析
```

#### Step 4: 分析堆转储
```
1. 查看"Summary"标签
2. 查看"Classes"标签
3. 找到占用内存最多的类
4. 分析引用关系
```

#### Step 5: 定位问题
```
发现：
- HashMap占用内存最多（6GB）
- HashMap中有10000000+条记录
- 这些记录从不删除

结论：
- HashMap导致内存泄漏
- 需要实现清理机制
```

### 解决方案

#### 方案1：使用Guava Cache
```
优化前：
private static Map<String, Data> cache = new HashMap<>();

优化后：
private Cache<String, Data> cache = CacheBuilder.newBuilder()
    .maximumSize(10000)
    .expireAfterWrite(1, TimeUnit.HOURS)
    .build();

效果：
- 内存占用：8GB → 2GB
- 应用响应时间：3000ms → 100ms
```

### 优化结果

| 指标 | 优化前 | 优化后 | 改进 |
|------|-------|-------|------|
| 内存占用 | 8GB | 2GB | 75% ↓ |
| 响应时间 | 3000ms | 100ms | 97% ↓ |
| 应用稳定性 | 崩溃 | 稳定 | ✓ |

---

## 案例3：使用Arthas诊断性能问题

### 问题现象
```
- 应用吞吐量：1000req/s
- 应该能处理更多请求
- 不知道是什么原因
```

### 诊断过程

#### Step 1: 启动Arthas
```
java -jar arthas-boot.jar
// 选择要诊断的应用
```

#### Step 2: 查看仪表板
```
dashboard
// 查看应用的实时监控信息
```

#### Step 3: 监控方法执行
```
watch com.example.OrderService createOrder '{params, returnObj}' -x 3
// 监控createOrder方法的执行
// 显示参数和返回值
```

#### Step 4: 追踪方法调用
```
trace com.example.OrderService createOrder
// 追踪createOrder方法的调用链
// 显示每个方法的执行时间
```

#### Step 5: 分析性能瓶颈
```
发现：
- createOrder方法执行时间：100ms
- 其中数据库查询：80ms
- 其他操作：20ms

结论：
- 数据库查询是性能瓶颈
- 需要优化数据库查询
```

### 解决方案

#### 方案1：添加数据库缓存
```
优化前：
public Order createOrder(OrderRequest request) {
    // 查询数据库
    Product product = productService.getProduct(request.getProductId());
    // 处理订单
}

优化后：
private Cache<String, Product> cache = CacheBuilder.newBuilder()
    .maximumSize(10000)
    .expireAfterWrite(1, TimeUnit.HOURS)
    .build();

public Order createOrder(OrderRequest request) {
    // 查询缓存
    Product product = cache.get(request.getProductId(), 
        () -> productService.getProduct(request.getProductId()));
    // 处理订单
}

效果：
- createOrder方法执行时间：100ms → 20ms
- 吞吐量：1000req/s → 5000req/s
```

### 优化结果

| 指标 | 优化前 | 优化后 | 改进 |
|------|-------|-------|------|
| 方法执行时间 | 100ms | 20ms | 80% ↓ |
| 吞吐量 | 1000req/s | 5000req/s | 400% ↑ |
| 数据库查询 | 80ms | 5ms | 94% ↓ |

---

## 案例4：使用GCViewer分析GC日志

### 问题现象
```
- 应用响应时间：100ms → 500ms+
- GC日志很多，不知道如何分析
```

### 诊断过程

#### Step 1: 生成GC日志
```
java -XX:+PrintGCDetails -XX:+PrintGCDateStamps \
     -Xloggc:gc.log Application
```

#### Step 2: 启动GCViewer
```
java -jar gcviewer.jar gc.log
```

#### Step 3: 分析GC日志
```
查看GCViewer显示的信息：
- GC频率：每秒10次
- GC停顿时间：平均100ms
- 堆使用率：逐渐增加
- Full GC频率：每分钟1次

结论：
- GC频率过高
- 堆使用率逐渐增加
- 可能存在内存泄漏
```

#### Step 4: 导出报告
```
1. 在GCViewer中选择"Export"
2. 导出GC统计报告
3. 分析报告数据
```

### 解决方案

#### 方案1：增加新生代大小
```
调整前：
-Xms2g -Xmx2g -Xmn256m

调整后：
-Xms2g -Xmx2g -Xmn1g

效果：
- GC频率：每秒10次 → 每秒1次
- 响应时间：500ms → 150ms
```

### 优化结果

| 指标 | 优化前 | 优化后 | 改进 |
|------|-------|-------|------|
| GC频率 | 10次/秒 | 1次/秒 | 90% ↓ |
| 停顿时间 | 100ms | 100ms | 无变化 |
| 响应时间 | 500ms | 150ms | 70% ↓ |

---

## 案例5：使用MAT分析堆转储

### 问题现象
```
- 堆内存使用：2GB → 8GB（24小时）
- 不知道是什么对象占用内存
```

### 诊断过程

#### Step 1: 生成堆转储
```
jmap -dump:live,format=b,file=heap.bin <pid>
```

#### Step 2: 启动MAT
```
1. 启动MAT
2. 打开heap.bin
```

#### Step 3: 查看Dominator Tree
```
1. 在MAT中选择"Dominator Tree"
2. 查看占用内存最多的对象
3. 分析对象的引用关系
```

#### Step 4: 分析内存泄漏
```
发现：
- HashMap占用内存最多（6GB）
- HashMap中有10000000+条记录
- 这些记录从不删除

结论：
- HashMap导致内存泄漏
- 需要实现清理机制
```

### 解决方案

#### 方案1：使用Guava Cache
```
优化前：
private static Map<String, Data> cache = new HashMap<>();

优化后：
private Cache<String, Data> cache = CacheBuilder.newBuilder()
    .maximumSize(10000)
    .expireAfterWrite(1, TimeUnit.HOURS)
    .build();

效果：
- 内存占用：8GB → 2GB
```

### 优化结果

| 指标 | 优化前 | 优化后 | 改进 |
|------|-------|-------|------|
| 内存占用 | 8GB | 2GB | 75% ↓ |
| HashMap大小 | 10000000+ | 10000 | 99.9% ↓ |

---

## 学习总结

### 关键要点
1. jstat用于快速诊断GC问题
2. VisualVM用于实时监控和堆分析
3. Arthas用于诊断性能问题
4. GCViewer用于分析GC日志
5. MAT用于分析内存泄漏

### 诊断流程
1. 使用jstat快速诊断
2. 使用VisualVM或Arthas深入分析
3. 使用GCViewer或MAT分析日志
4. 制定优化方案
5. 验证优化效果

### 推荐工具组合
- 快速诊断：jstat + jps
- 实时监控：VisualVM + Arthas
- 日志分析：GCViewer + GCEasy
- 内存分析：MAT + VisualVM

