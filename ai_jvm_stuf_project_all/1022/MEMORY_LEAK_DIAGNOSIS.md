# 🔍 内存持续增长且无法回收 - 完整诊断指南

## 问题描述

**症状**：
- 堆内存持续增长
- GC无法回收内存
- 应用响应时间逐渐变慢
- 最终导致OOM（OutOfMemoryError）

---

## 📊 可能的原因分析

### 1️⃣ 集合类内存泄漏（最常见）

**症状**：
```
- 内存持续增长
- Full GC频率逐渐增加
- 堆内存占用率不断上升
```

**常见代码**：
```java
// ❌ 错误示例
static List<Object> list = new ArrayList<>();

public void addObject(Object obj) {
    list.add(obj);  // 不断添加
    // 但从不删除！
}

// ❌ 错误示例
static Map<String, Data> cache = new HashMap<>();

public void put(String key, Data data) {
    cache.put(key, data);  // 缓存不断增加
    // 没有过期机制
}
```

**诊断方法**：
```bash
# 1. 监控内存使用
jstat -gc -h10 <pid> 5000

# 2. 生成堆转储
jmap -dump:live,format=b,file=heap.bin <pid>

# 3. 使用MAT分析
# 打开heap.bin，查看Dominator Tree
# 找到占用内存最多的集合对象
```

**解决方案**：
```java
// ✅ 方案1：使用Guava Cache
Cache<String, Data> cache = CacheBuilder.newBuilder()
    .maximumSize(10000)
    .expireAfterWrite(1, TimeUnit.HOURS)
    .build();

// ✅ 方案2：定期清理
public void cleanup() {
    if (list.size() > MAX_SIZE) {
        list.clear();
    }
}

// ✅ 方案3：使用WeakHashMap
Map<String, Data> cache = new WeakHashMap<>();
```

---

### 2️⃣ 监听器/回调未注销

**症状**：
```
- 内存缓慢增长
- 监听器对象数量不断增加
- 无法被GC回收
```

**常见代码**：
```java
// ❌ 错误示例
public void registerListener(Listener listener) {
    listeners.add(listener);
}

public void unregisterListener(Listener listener) {
    // 忘记实现！
}

// ❌ 错误示例
button.setOnClickListener(new OnClickListener() {
    // 没有在Activity销毁时移除
});
```

**诊断方法**：
```bash
# 使用Arthas查看对象数量
arthas> vmtool --action getInstances --className com.example.Listener
```

**解决方案**：
```java
// ✅ 方案1：实现unregister
public void unregisterListener(Listener listener) {
    listeners.remove(listener);
}

// ✅ 方案2：使用WeakReference
List<WeakReference<Listener>> listeners = new ArrayList<>();

public void registerListener(Listener listener) {
    listeners.add(new WeakReference<>(listener));
}

// ✅ 方案3：在销毁时清理
@Override
public void onDestroy() {
    listeners.clear();
    super.onDestroy();
}
```

---

### 3️⃣ 静态变量持有引用

**症状**：
```
- 内存持续增长
- 静态变量引用的对象无法被GC
- 应用重启后内存恢复
```

**常见代码**：
```java
// ❌ 错误示例
public class StaticLeak {
    static List<Object> list = new ArrayList<>();
    
    public void addObject(Object obj) {
        list.add(obj);  // 静态变量持有引用
    }
}

// ❌ 错误示例
public class Config {
    static Map<String, Object> config = new HashMap<>();
    
    public void loadConfig(String key, Object value) {
        config.put(key, value);  // 不断增加
    }
}
```

**诊断方法**：
```bash
# 使用MAT分析，查看GC Roots
# 找到static字段引用的对象
```

**解决方案**：
```java
// ✅ 方案1：避免使用static
public class Config {
    private Map<String, Object> config = new HashMap<>();
}

// ✅ 方案2：使用WeakHashMap
static Map<String, Object> config = new WeakHashMap<>();

// ✅ 方案3：定期清理
public void cleanup() {
    config.clear();
}
```

---

### 4️⃣ 线程未正确关闭

**症状**：
```
- 内存持续增长
- 线程数量不断增加
- 线程持有的对象无法被GC
```

**常见代码**：
```java
// ❌ 错误示例
public void startThread() {
    Thread thread = new Thread(() -> {
        while (true) {
            // 线程不断运行
            // 持有的对象无法被GC
        }
    });
    thread.start();
}

// ❌ 错误示例
ExecutorService executor = Executors.newFixedThreadPool(10);
// 没有正确关闭
```

**诊断方法**：
```bash
# 查看线程数量
jstack <pid> | grep "tid" | wc -l

# 查看线程堆栈
jstack <pid>
```

**解决方案**：
```java
// ✅ 方案1：实现线程停止机制
volatile boolean running = true;

public void stopThread() {
    running = false;
}

// ✅ 方案2：使用线程池
ExecutorService executor = Executors.newFixedThreadPool(10);
// 使用完后关闭
executor.shutdown();
executor.awaitTermination(10, TimeUnit.SECONDS);

// ✅ 方案3：使用WeakReference
List<WeakReference<Thread>> threads = new ArrayList<>();
```

---

### 5️⃣ 堆外内存泄漏

**症状**：
```
- 堆内存稳定
- 系统内存持续增长
- 进程内存不断增加
```

**常见代码**：
```java
// ❌ 错误示例
ByteBuffer buffer = ByteBuffer.allocateDirect(1024 * 1024);
// 没有正确释放

// ❌ 错误示例
long address = unsafe.allocateMemory(1024 * 1024);
// 忘记释放
```

**诊断方法**：
```bash
# 监控系统内存
free -h

# 查看堆外内存
jcmd <pid> VM.native_memory summary

# 使用Arthas
arthas> vmtool --action forceGc
```

**解决方案**：
```java
// ✅ 方案1：使用try-with-resources
try (ByteBuffer buffer = ByteBuffer.allocateDirect(1024)) {
    // 使用buffer
} // 自动释放

// ✅ 方案2：使用对象池
DirectBufferPool pool = new DirectBufferPool();
ByteBuffer buffer = pool.acquire();
try {
    // 使用buffer
} finally {
    pool.release(buffer);
}

// ✅ 方案3：使用Cleaner
ByteBuffer buffer = ByteBuffer.allocateDirect(1024);
Cleaner.create(buffer, () -> {
    // 释放逻辑
});
```

---

### 6️⃣ 资源未正确关闭

**症状**：
```
- 内存持续增长
- 文件描述符数量增加
- 数据库连接数增加
```

**常见代码**：
```java
// ❌ 错误示例
FileInputStream fis = new FileInputStream("file.txt");
// 没有关闭

// ❌ 错误示例
Connection conn = dataSource.getConnection();
// 没有关闭
```

**解决方案**：
```java
// ✅ 方案1：使用try-with-resources
try (FileInputStream fis = new FileInputStream("file.txt")) {
    // 使用fis
} // 自动关闭

// ✅ 方案2：使用finally
FileInputStream fis = new FileInputStream("file.txt");
try {
    // 使用fis
} finally {
    fis.close();
}

// ✅ 方案3：使用连接池
HikariConfig config = new HikariConfig();
config.setMaximumPoolSize(10);
HikariDataSource dataSource = new HikariDataSource(config);
```

---

## 🔧 完整诊断步骤

### 第1步：确认问题
```bash
# 监控内存使用
jstat -gc -h10 <pid> 5000

# 观察：
# - EU（Eden使用量）不断增加
# - OU（老年代使用量）不断增加
# - FGC（Full GC次数）不断增加
```

### 第2步：生成堆转储
```bash
jmap -dump:live,format=b,file=heap.bin <pid>
```

### 第3步：分析堆转储
```bash
# 使用MAT打开heap.bin
# 1. 查看Dominator Tree
# 2. 找到占用内存最多的对象
# 3. 分析引用链
# 4. 找到泄漏对象
```

### 第4步：定位泄漏代码
```bash
# 使用Arthas追踪
arthas> trace com.example.CacheManager put
arthas> vmtool --action getInstances --className java.util.HashMap -x 3
```

### 第5步：修复问题
```bash
# 根据诊断结果修复代码
# 1. 清理集合
# 2. 注销监听器
# 3. 避免静态变量
# 4. 关闭线程
# 5. 释放资源
```

### 第6步：验证修复
```bash
# 重新监控内存使用
jstat -gc -h10 <pid> 5000

# 观察：
# - 内存稳定
# - GC频率正常
# - 应用响应时间恢复
```

---

## 🛠️ 快速诊断工具

### 使用Arthas快速诊断
```bash
# 1. 启动Arthas
java -jar arthas-boot.jar

# 2. 查看内存使用
dashboard

# 3. 查看对象数量
vmtool --action getInstances --className java.util.HashMap

# 4. 强制GC
vmtool --action forceGc

# 5. 追踪方法
trace com.example.CacheManager put
```

### 使用VisualVM诊断
```bash
# 1. 启动VisualVM
jvisualvm

# 2. 连接到Java进程
# 3. 查看内存使用趋势
# 4. 生成堆转储
# 5. 分析堆转储
```

---

## 📋 检查清单

- [ ] 检查是否有未清理的集合
- [ ] 检查是否有未注销的监听器
- [ ] 检查是否有静态变量持有引用
- [ ] 检查是否有未关闭的线程
- [ ] 检查是否有堆外内存泄漏
- [ ] 检查是否有未关闭的资源
- [ ] 使用jmap生成堆转储
- [ ] 使用MAT分析堆转储
- [ ] 修复泄漏问题
- [ ] 验证修复效果

---

**最后更新**：2025-10-22

