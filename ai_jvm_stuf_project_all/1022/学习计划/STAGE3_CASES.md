# 第三阶段：堆内存详细优化 - 案例分析

## 案例1：缓存导致的内存泄漏

### 问题现象
```
- 堆内存使用：2GB → 8GB（24小时）
- 应用响应时间：100ms → 3000ms+
- Full GC频率：1次/小时 → 1次/分钟
- 最终导致应用崩溃
```

### 根本原因分析

#### 诊断过程
```
Step 1: 监控内存使用
jstat -gc -h10 <pid> 5000
// 观察内存不断增加

Step 2: 生成堆转储
jmap -dump:live,format=b,file=heap.bin <pid>

Step 3: 使用MAT分析
- 打开heap.bin
- 查看Dominator Tree
- 发现HashMap占用大量内存

Step 4: 分析代码
public class CacheManager {
    private static Map<String, Data> cache = new HashMap<>();
    
    public void put(String key, Data data) {
        cache.put(key, data);  // 不断增加
    }
}

Step 5: 确定原因
- HashMap不断增加
- 没有过期机制
- 对象无法被GC回收
```

#### 根本原因
```
缓存没有过期机制：
- HashMap不断增加
- 对象无法被GC回收
- 内存占用不断增加
```

### 解决方案

#### 方案1：使用Guava Cache
```
优化前：
private static Map<String, Data> cache = new HashMap<>();

public void put(String key, Data data) {
    cache.put(key, data);
}

优化后：
private Cache<String, Data> cache = CacheBuilder.newBuilder()
    .maximumSize(10000)
    .expireAfterWrite(1, TimeUnit.HOURS)
    .build();

public void put(String key, Data data) {
    cache.put(key, data);
}

效果：
- 缓存大小限制：10000条
- 过期时间：1小时
- 内存占用稳定：2GB
```

#### 方案2：使用LinkedHashMap实现LRU缓存
```
public class LRUCache<K, V> extends LinkedHashMap<K, V> {
    private int maxSize;
    
    public LRUCache(int maxSize) {
        super(16, 0.75f, true);
        this.maxSize = maxSize;
    }
    
    @Override
    protected boolean removeEldestEntry(Map.Entry eldest) {
        return size() > maxSize;
    }
}

使用：
Map<String, Data> cache = new LRUCache<>(10000);

效果：
- 缓存大小限制：10000条
- 自动删除最少使用的条目
- 内存占用稳定：2GB
```

#### 方案3：定期清理缓存
```
public class CacheManager {
    private Map<String, CacheEntry> cache = new HashMap<>();
    
    public void put(String key, Data data) {
        cache.put(key, new CacheEntry(data, System.currentTimeMillis()));
    }
    
    public void cleanup() {
        long now = System.currentTimeMillis();
        cache.entrySet().removeIf(entry -> 
            now - entry.getValue().timestamp > 3600000  // 1小时
        );
    }
}

// 定期执行清理
ScheduledExecutorService executor = Executors.newScheduledThreadPool(1);
executor.scheduleAtFixedRate(cacheManager::cleanup, 1, 1, TimeUnit.HOURS);

效果：
- 定期清理过期缓存
- 内存占用稳定：2GB
```

### 优化结果

| 指标 | 优化前 | 优化后 | 改进 |
|------|-------|-------|------|
| 内存占用 | 8GB | 2GB | 75% ↓ |
| 响应时间 | 3000ms | 100ms | 97% ↓ |
| Full GC频率 | 1次/分钟 | 1次/小时 | 98% ↓ |
| 应用稳定性 | 崩溃 | 稳定 | ✓ |

---

## 案例2：监听器导致的内存泄漏

### 问题现象
```
- 堆内存使用：1GB → 4GB（1周）
- 监听器数量：100 → 10000+
- 应用响应时间：100ms → 1000ms+
- 最终导致应用崩溃
```

### 根本原因分析

#### 诊断过程
```
Step 1: 使用Arthas查看对象数量
vmtool --action getInstances --className com.example.Listener

Step 2: 分析代码
public class EventManager {
    private List<Listener> listeners = new ArrayList<>();
    
    public void addListener(Listener listener) {
        listeners.add(listener);
    }
    
    // 没有实现removeListener
}

Step 3: 确定原因
- 监听器不断增加
- 没有实现removeListener
- 对象无法被GC回收
```

#### 根本原因
```
监听器没有实现移除机制：
- 监听器不断增加
- 对象无法被GC回收
- 内存占用不断增加
```

### 解决方案

#### 方案1：实现removeListener
```
优化前：
public class EventManager {
    private List<Listener> listeners = new ArrayList<>();
    
    public void addListener(Listener listener) {
        listeners.add(listener);
    }
}

优化后：
public class EventManager {
    private List<Listener> listeners = new ArrayList<>();
    
    public void addListener(Listener listener) {
        listeners.add(listener);
    }
    
    public void removeListener(Listener listener) {
        listeners.remove(listener);
    }
    
    public void fireEvent(Event event) {
        for (Listener listener : listeners) {
            listener.onEvent(event);
        }
    }
}

效果：
- 监听器可以被移除
- 对象可以被GC回收
- 内存占用稳定：1GB
```

#### 方案2：使用WeakReference
```
public class EventManager {
    private List<WeakReference<Listener>> listeners = new ArrayList<>();
    
    public void addListener(Listener listener) {
        listeners.add(new WeakReference<>(listener));
    }
    
    public void fireEvent(Event event) {
        listeners.removeIf(ref -> ref.get() == null);
        for (WeakReference<Listener> ref : listeners) {
            Listener listener = ref.get();
            if (listener != null) {
                listener.onEvent(event);
            }
        }
    }
}

效果：
- 监听器可以被GC回收
- 不需要显式移除
- 内存占用稳定：1GB
```

#### 方案3：使用事件总线框架
```
// 使用Guava EventBus
EventBus eventBus = new EventBus();

// 注册监听器
eventBus.register(listener);

// 发送事件
eventBus.post(event);

// 注销监听器
eventBus.unregister(listener);

效果：
- 自动管理监听器生命周期
- 内存占用稳定：1GB
```

### 优化结果

| 指标 | 优化前 | 优化后 | 改进 |
|------|-------|-------|------|
| 内存占用 | 4GB | 1GB | 75% ↓ |
| 监听器数量 | 10000+ | 100 | 99% ↓ |
| 响应时间 | 1000ms | 100ms | 90% ↓ |
| 应用稳定性 | 崩溃 | 稳定 | ✓ |

---

## 案例3：新生代大小不合理

### 问题现象
```
- Minor GC频率：10次/秒
- Minor GC停顿时间：100ms
- 应用响应时间：100ms → 500ms+
- CPU使用率：80%+
```

### 根本原因分析

#### 诊断过程
```
Step 1: 分析GC日志
jstat -gc -h10 <pid> 1000

Step 2: 观察GC日志
- 新生代大小：256MB
- 每次Minor GC回收：200MB+
- Minor GC频率：10次/秒

Step 3: 分析堆配置
-Xms2g -Xmx2g -Xmn256m

Step 4: 确定原因
- 新生代太小
- 对象分配速率：2GB/s
- 新生代很快填满，导致频繁GC
```

#### 根本原因
```
新生代大小不合理：
- 堆大小：2GB
- 新生代：256MB（只占12.5%）
- 对象分配速率：2GB/s
- 新生代很快填满，导致频繁GC
```

### 解决方案

#### 方案1：增加新生代大小
```
调整前：
-Xms2g -Xmx2g -Xmn256m

调整后：
-Xms2g -Xmx2g -Xmn1g

效果：
- Minor GC频率：10次/秒 → 1-2次/秒
- Minor GC停顿时间：100ms → 100ms
- 应用响应时间：500ms → 150ms
- CPU使用率：80% → 40%
```

#### 方案2：增加堆大小
```
调整前：
-Xms2g -Xmx2g -Xmn256m

调整后：
-Xms4g -Xmx4g -Xmn1g

效果：
- Minor GC频率：10次/秒 → 0.5-1次/秒
- Minor GC停顿时间：100ms → 100ms
- 应用响应时间：500ms → 100ms
- CPU使用率：80% → 20%
```

#### 方案3：优化对象创建
```
优化前：
for (int i = 0; i < 1000000; i++) {
    String str = "prefix_" + i + "_suffix";
    // 处理str
}

优化后：
StringBuilder sb = new StringBuilder();
for (int i = 0; i < 1000000; i++) {
    sb.setLength(0);
    sb.append("prefix_").append(i).append("_suffix");
    String str = sb.toString();
    // 处理str
}

效果：
- 对象创建减少90%
- Minor GC频率：10次/秒 → 1次/秒
- 应用响应时间：500ms → 100ms
```

### 优化结果

| 指标 | 优化前 | 优化后 | 改进 |
|------|-------|-------|------|
| Minor GC频率 | 10次/秒 | 1-2次/秒 | 85% ↓ |
| 停顿时间 | 100ms | 100ms | 无变化 |
| 响应时间 | 500ms | 100ms | 80% ↓ |
| CPU使用率 | 80% | 20% | 75% ↓ |

---

## 案例4：大对象导致的问题

### 问题现象
```
- 频繁Full GC
- 老年代碎片化严重
- 应用响应时间：100ms → 2000ms+
```

### 根本原因分析

#### 诊断过程
```
Step 1: 分析GC日志
- Full GC频率：1次/分钟
- 老年代碎片率：60%+

Step 2: 生成堆转储
jmap -dump:live,format=b,file=heap.bin <pid>

Step 3: 使用MAT分析
- 发现大量大对象
- 大对象直接分配到老年代

Step 4: 分析代码
byte[] buffer = new byte[100 * 1024 * 1024];  // 100MB

Step 5: 确定原因
- 大对象直接分配到老年代
- 老年代碎片化严重
- 触发Full GC
```

#### 根本原因
```
大对象直接分配到老年代：
- 大对象不经过新生代
- 直接分配到老年代
- 老年代碎片化严重
- 触发Full GC
```

### 解决方案

#### 方案1：避免创建大对象
```
优化前：
byte[] buffer = new byte[100 * 1024 * 1024];  // 100MB

优化后：
byte[] buffer = new byte[1 * 1024 * 1024];  // 1MB
// 分多次处理

效果：
- 避免大对象分配
- 老年代碎片率：60% → 10%
- Full GC频率：1次/分钟 → 1次/小时
```

#### 方案2：使用对象池
```
public class BufferPool {
    private Queue<byte[]> pool = new LinkedList<>();
    private int bufferSize = 1024 * 1024;  // 1MB
    
    public byte[] acquire() {
        byte[] buffer = pool.poll();
        return buffer != null ? buffer : new byte[bufferSize];
    }
    
    public void release(byte[] buffer) {
        pool.offer(buffer);
    }
}

效果：
- 重用缓冲区
- 减少对象创建
- Full GC频率：1次/分钟 → 1次/小时
```

#### 方案3：调整大对象阈值
```
调整前：
-XX:PretenureSizeThreshold=0

调整后：
-XX:PretenureSizeThreshold=10m

效果：
- 大于10MB的对象直接分配到老年代
- 避免在新生代浪费空间
- 但可能增加Full GC频率
```

### 优化结果

| 指标 | 优化前 | 优化后 | 改进 |
|------|-------|-------|------|
| Full GC频率 | 1次/分钟 | 1次/小时 | 98% ↓ |
| 碎片率 | 60% | 10% | 83% ↓ |
| 响应时间 | 2000ms | 100ms | 95% ↓ |
| 吞吐量 | 1000req/s | 1000req/s | 无变化 |

---

## 学习总结

### 关键要点
1. 缓存需要有过期机制
2. 监听器需要有移除机制
3. 新生代大小影响GC频率
4. 大对象会导致老年代碎片化

### 调优建议
1. 使用缓存框架（Guava Cache）
2. 使用事件总线框架
3. 根据应用特点调整堆大小
4. 避免创建大对象

### 推荐工具
- jmap：生成堆转储
- MAT：分析堆转储
- Arthas：诊断内存问题
- jstat：实时监控内存

