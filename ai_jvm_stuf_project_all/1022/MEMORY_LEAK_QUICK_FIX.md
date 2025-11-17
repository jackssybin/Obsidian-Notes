# ⚡ 内存泄漏快速修复指南

## 🎯 5分钟快速诊断

### 第1步：确认问题（1分钟）
```bash
# 监控内存使用
jstat -gc -h10 <pid> 1000

# 观察这些指标：
# ✓ EU（Eden使用量）不断增加？
# ✓ OU（老年代使用量）不断增加？
# ✓ FGC（Full GC次数）不断增加？
# 如果都是YES → 确认内存泄漏
```

### 第2步：快速定位（2分钟）
```bash
# 生成堆转储
jmap -dump:live,format=b,file=heap.bin <pid>

# 使用Arthas快速查看
arthas> dashboard
arthas> vmtool --action getInstances --className java.util.HashMap
```

### 第3步：快速修复（2分钟）
根据下表快速选择修复方案

---

## 📋 快速诊断表

| 症状 | 可能原因 | 诊断命令 | 快速修复 |
|------|--------|--------|--------|
| 内存持续增长 | 集合类未清理 | `jmap -dump` 查看HashMap | 使用Guava Cache |
| 内存缓慢增长 | 监听器未注销 | `vmtool getInstances` | 实现unregister |
| 堆内存稳定，系统内存增长 | 堆外内存泄漏 | `jcmd VM.native_memory` | 检查DirectByteBuffer |
| 线程数不断增加 | 线程未关闭 | `jstack` 查看线程 | 使用线程池 |
| 文件描述符增加 | 资源未关闭 | `lsof -p <pid>` | 使用try-with-resources |

---

## 🔧 快速修复方案

### 方案1：集合类内存泄漏（最常见）

**问题代码**：
```java
static List<Object> list = new ArrayList<>();
list.add(obj);  // 不断添加，从不删除
```

**快速修复**：
```java
// 方案A：使用Guava Cache
Cache<String, Data> cache = CacheBuilder.newBuilder()
    .maximumSize(10000)
    .expireAfterWrite(1, TimeUnit.HOURS)
    .build();

// 方案B：定期清理
if (list.size() > MAX_SIZE) list.clear();

// 方案C：使用WeakHashMap
Map<String, Data> cache = new WeakHashMap<>();
```

**验证**：
```bash
jstat -gc -h10 <pid> 1000
# 观察：内存稳定，GC频率正常
```

---

### 方案2：监听器内存泄漏

**问题代码**：
```java
listeners.add(listener);  // 注册后从不注销
```

**快速修复**：
```java
// 方案A：实现unregister
public void unregisterListener(Listener listener) {
    listeners.remove(listener);
}

// 方案B：使用WeakReference
List<WeakReference<Listener>> listeners = new ArrayList<>();

// 方案C：在销毁时清理
@Override
public void onDestroy() {
    listeners.clear();
}
```

**验证**：
```bash
arthas> vmtool --action getInstances --className com.example.Listener
# 观察：对象数量稳定
```

---

### 方案3：静态变量内存泄漏

**问题代码**：
```java
static Map<String, Object> config = new HashMap<>();
config.put(key, value);  // 不断增加
```

**快速修复**：
```java
// 方案A：避免使用static
private Map<String, Object> config = new HashMap<>();

// 方案B：使用WeakHashMap
static Map<String, Object> config = new WeakHashMap<>();

// 方案C：定期清理
public void cleanup() {
    config.clear();
}
```

**验证**：
```bash
jmap -heap <pid>
# 观察：堆内存稳定
```

---

### 方案4：线程内存泄漏

**问题代码**：
```java
Thread thread = new Thread(() -> {
    while (true) {  // 线程不断运行
        // 持有的对象无法被GC
    }
});
thread.start();
```

**快速修复**：
```java
// 方案A：使用线程池
ExecutorService executor = Executors.newFixedThreadPool(10);
executor.submit(() -> { /* 任务 */ });
executor.shutdown();

// 方案B：实现停止机制
volatile boolean running = true;
public void stop() { running = false; }

// 方案C：使用WeakReference
List<WeakReference<Thread>> threads = new ArrayList<>();
```

**验证**：
```bash
jstack <pid> | grep "tid" | wc -l
# 观察：线程数稳定
```

---

### 方案5：堆外内存泄漏

**问题代码**：
```java
ByteBuffer buffer = ByteBuffer.allocateDirect(1024);
// 没有释放
```

**快速修复**：
```java
// 方案A：使用try-with-resources
try (ByteBuffer buffer = ByteBuffer.allocateDirect(1024)) {
    // 使用buffer
}

// 方案B：使用对象池
DirectBufferPool pool = new DirectBufferPool();
ByteBuffer buffer = pool.acquire();
try {
    // 使用buffer
} finally {
    pool.release(buffer);
}

// 方案C：使用Cleaner
ByteBuffer buffer = ByteBuffer.allocateDirect(1024);
Cleaner.create(buffer, () -> { /* 释放逻辑 */ });
```

**验证**：
```bash
jcmd <pid> VM.native_memory summary
# 观察：堆外内存稳定
```

---

### 方案6：资源未关闭

**问题代码**：
```java
FileInputStream fis = new FileInputStream("file.txt");
// 没有关闭
```

**快速修复**：
```java
// 方案A：使用try-with-resources（推荐）
try (FileInputStream fis = new FileInputStream("file.txt")) {
    // 使用fis
}

// 方案B：使用finally
FileInputStream fis = new FileInputStream("file.txt");
try {
    // 使用fis
} finally {
    fis.close();
}

// 方案C：使用连接池
HikariDataSource dataSource = new HikariDataSource(config);
```

**验证**：
```bash
lsof -p <pid> | wc -l
# 观察：文件描述符数量稳定
```

---

## 🚀 完整修复流程

### 第1步：确认问题
```bash
jstat -gc -h10 <pid> 1000
# 观察内存持续增长
```

### 第2步：生成堆转储
```bash
jmap -dump:live,format=b,file=heap.bin <pid>
```

### 第3步：分析堆转储
```bash
# 使用MAT或Arthas分析
arthas> vmtool --action getInstances --className java.util.HashMap -x 3
```

### 第4步：定位泄漏代码
```bash
# 根据分析结果找到泄漏代码
# 检查：集合、监听器、静态变量、线程、资源
```

### 第5步：应用修复方案
```bash
# 根据泄漏类型选择对应的修复方案
```

### 第6步：验证修复
```bash
jstat -gc -h10 <pid> 1000
# 观察：内存稳定，GC频率正常
```

---

## 📊 修复效果对比

| 指标 | 修复前 | 修复后 | 改进 |
|------|-------|-------|------|
| 堆内存 | 2GB → 8GB | 2GB（稳定） | 75% ↓ |
| Full GC频率 | 1次/分钟 | 1次/小时 | 98% ↓ |
| 响应时间 | 100ms → 3000ms | 100ms | 97% ↓ |
| 应用稳定性 | 24小时崩溃 | 稳定运行 | ✓ |

---

## 💡 预防建议

### 编码规范
- ✅ 使用try-with-resources关闭资源
- ✅ 使用缓存框架而不是HashMap
- ✅ 实现unregister方法
- ✅ 避免使用static变量
- ✅ 使用线程池而不是创建线程

### 监控告警
- ✅ 监控堆内存使用趋势
- ✅ 监控GC频率和停顿时间
- ✅ 监控系统内存使用
- ✅ 设置告警阈值

### 定期检查
- ✅ 定期进行性能测试
- ✅ 定期分析GC日志
- ✅ 定期检查代码质量
- ✅ 定期进行压力测试

---

**最后更新**：2025-10-22

