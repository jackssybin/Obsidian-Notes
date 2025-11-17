# 🔥 CPU持续增长到100% 完整诊断指南

## 🎯 问题概述

**症状**：
```
- CPU占用率：50% → 100%（持续增长）
- 应用响应时间：100ms → 3000ms+
- 系统卡顿，无法响应请求
- 最终导致应用崩溃或无响应
```

**影响**：
```
- 用户体验差
- 系统无法处理请求
- 可能导致级联故障
```

---

## 📊 CPU高的6大可能原因

### 1️⃣ 线程死循环（最常见 - 40%）

**症状**：
```
- CPU占用率：100%
- 线程数量：不变
- 内存占用：稳定
- 某个线程CPU占用率特别高
```

**常见代码**：
```java
// ❌ 错误示例1：死循环
while (true) {
    // 没有任何操作，纯粹消耗CPU
}

// ❌ 错误示例2：忙轮询
while (true) {
    if (condition) {
        // 处理
    }
    // 没有sleep，不断检查
}

// ❌ 错误示例3：递归无终止
public void recursion() {
    recursion();  // 无限递归
}
```

**诊断方法**：
```bash
# 1. 查看CPU占用最高的线程
top -H -p <pid>

# 2. 找到CPU占用最高的线程ID（十进制）
# 假设是12345

# 3. 转换为16进制
printf "%x\n" 12345
# 输出：3039

# 4. 查看线程堆栈
jstack <pid> | grep "0x3039" -A 20

# 5. 查看堆栈中的代码位置
# 找到死循环的代码
```

**修复方案**：
```java
// ✅ 方案1：添加sleep
while (true) {
    if (condition) {
        // 处理
    }
    Thread.sleep(100);  // 避免忙轮询
}

// ✅ 方案2：使用阻塞队列
BlockingQueue<Task> queue = new LinkedBlockingQueue<>();
Task task = queue.take();  // 阻塞等待，不消耗CPU

// ✅ 方案3：使用条件变量
synchronized (lock) {
    while (!condition) {
        lock.wait();  // 等待，不消耗CPU
    }
}

// ✅ 方案4：修复递归
public void recursion(int depth) {
    if (depth > 100) {  // 添加终止条件
        return;
    }
    recursion(depth + 1);
}
```

---

### 2️⃣ GC停顿时间过长（20%）

**症状**：
```
- CPU占用率：100%（GC线程）
- 应用响应时间：波动很大
- GC日志显示：Full GC停顿时间 > 1000ms
- 内存占用：接近堆大小
```

**诊断方法**：
```bash
# 1. 查看GC日志
grep "GC" gc.log | tail -20

# 2. 使用jstat查看GC频率
jstat -gc -h10 <pid> 1000

# 3. 使用GCViewer分析
# 下载GCViewer
# java -jar gcviewer.jar gc.log
```

**修复方案**：
```bash
# 方案1：增大堆大小
-Xms4g -Xmx4g

# 方案2：增大新生代
-Xmn2g

# 方案3：切换到G1GC
-XX:+UseG1GC -XX:MaxGCPauseMillis=200

# 方案4：修复内存泄漏
# 使用MAT分析堆转储
```

---

### 3️⃣ 锁竞争激烈（15%）

**症状**：
```
- CPU占用率：100%
- 线程数量：很多
- 大量线程处于BLOCKED状态
- 吞吐量很低
```

**常见代码**：
```java
// ❌ 错误示例1：全局锁
synchronized void process() {
    // 所有线程竞争同一个锁
}

// ❌ 错误示例2：细粒度锁不足
synchronized (globalLock) {
    for (int i = 0; i < 1000000; i++) {
        // 长时间持有锁
    }
}
```

**诊断方法**：
```bash
# 1. 查看线程堆栈
jstack <pid> > threads.txt

# 2. 查看BLOCKED线程数量
grep "BLOCKED" threads.txt | wc -l

# 3. 查看锁信息
grep "waiting to lock" threads.txt

# 4. 使用Arthas追踪
arthas> trace com.example.Service process
```

**修复方案**：
```java
// ✅ 方案1：使用ConcurrentHashMap
ConcurrentHashMap<String, Data> map = new ConcurrentHashMap<>();

// ✅ 方案2：使用ReadWriteLock
ReadWriteLock lock = new ReentrantReadWriteLock();
lock.readLock().lock();
try {
    // 读操作
} finally {
    lock.readLock().unlock();
}

// ✅ 方案3：使用原子类
AtomicInteger counter = new AtomicInteger();
counter.incrementAndGet();

// ✅ 方案4：减少锁的持有时间
synchronized (lock) {
    // 只在必要时持有锁
}
```

---

### 4️⃣ 频繁的对象创建和GC（10%）

**症状**：
```
- CPU占用率：80-100%
- Minor GC频率：很高（每秒多次）
- 应用响应时间：波动
- 内存占用：在新生代频繁变化
```

**常见代码**：
```java
// ❌ 错误示例1：循环中创建对象
for (int i = 0; i < 1000000; i++) {
    Object obj = new Object();  // 频繁创建
}

// ❌ 错误示例2：字符串拼接
String result = "";
for (int i = 0; i < 1000; i++) {
    result += i;  // 每次都创建新String
}

// ❌ 错误示例3：集合频繁扩容
List<Object> list = new ArrayList<>();
for (int i = 0; i < 1000000; i++) {
    list.add(new Object());  // 频繁扩容
}
```

**诊断方法**：
```bash
# 1. 查看Minor GC频率
jstat -gcnew -h10 <pid> 1000

# 2. 使用Arthas查看对象创建
arthas> vmtool --action getInstances --className java.lang.String

# 3. 使用JProfiler追踪对象创建
# 下载JProfiler
# 连接到应用，查看对象创建热点
```

**修复方案**：
```java
// ✅ 方案1：使用StringBuilder
StringBuilder sb = new StringBuilder();
for (int i = 0; i < 1000; i++) {
    sb.append(i);
}
String result = sb.toString();

// ✅ 方案2：使用对象池
ObjectPool<MyObject> pool = new ObjectPool<>();
MyObject obj = pool.get();
try {
    // 使用obj
} finally {
    pool.release(obj);
}

// ✅ 方案3：预分配集合大小
List<Object> list = new ArrayList<>(1000000);

// ✅ 方案4：使用缓存
Map<String, Result> cache = new ConcurrentHashMap<>();
```

---

### 5️⃣ 数据库查询或网络I/O阻塞（10%）

**症状**：
```
- CPU占用率：50-80%
- 线程数量：很多
- 大量线程处于WAITING状态
- 吞吐量很低
```

**常见代码**：
```java
// ❌ 错误示例1：同步查询
List<User> users = userService.queryAll();  // 阻塞等待

// ❌ 错误示例2：没有连接池
Connection conn = DriverManager.getConnection(url);

// ❌ 错误示例3：没有超时
socket.read();  // 无限等待
```

**诊断方法**：
```bash
# 1. 查看线程堆栈
jstack <pid> | grep "WAITING"

# 2. 查看数据库连接
# 登录数据库，查看连接数

# 3. 使用Arthas追踪
arthas> trace com.example.UserService queryAll
```

**修复方案**：
```java
// ✅ 方案1：使用连接池
HikariConfig config = new HikariConfig();
config.setMaximumPoolSize(20);
HikariDataSource dataSource = new HikariDataSource(config);

// ✅ 方案2：使用异步查询
CompletableFuture<List<User>> future = 
    CompletableFuture.supplyAsync(() -> userService.queryAll());

// ✅ 方案3：添加超时
socket.setSoTimeout(5000);  // 5秒超时

// ✅ 方案4：使用缓存
Cache<String, List<User>> cache = CacheBuilder.newBuilder()
    .expireAfterWrite(1, TimeUnit.HOURS)
    .build();
```

---

### 6️⃣ 算法复杂度高（5%）

**症状**：
```
- CPU占用率：100%
- 某个方法执行时间很长
- 内存占用：可能很高
```

**常见代码**：
```java
// ❌ 错误示例1：O(n²)算法
for (int i = 0; i < n; i++) {
    for (int j = 0; j < n; j++) {
        // 处理
    }
}

// ❌ 错误示例2：递归深度太大
public int fibonacci(int n) {
    if (n <= 1) return n;
    return fibonacci(n-1) + fibonacci(n-2);  // 指数复杂度
}
```

**诊断方法**：
```bash
# 1. 使用Arthas追踪
arthas> trace com.example.Service process

# 2. 使用JProfiler分析
# 查看方法执行时间

# 3. 使用JMH基准测试
# 测试算法性能
```

**修复方案**：
```java
// ✅ 方案1：优化算法
// 使用O(n)算法替代O(n²)

// ✅ 方案2：使用缓存
Map<Integer, Integer> cache = new HashMap<>();
public int fibonacci(int n) {
    if (cache.containsKey(n)) {
        return cache.get(n);
    }
    int result = fibonacci(n-1) + fibonacci(n-2);
    cache.put(n, result);
    return result;
}

// ✅ 方案3：使用动态规划
public int fibonacci(int n) {
    int[] dp = new int[n+1];
    dp[0] = 0; dp[1] = 1;
    for (int i = 2; i <= n; i++) {
        dp[i] = dp[i-1] + dp[i-2];
    }
    return dp[n];
}
```

---

## 🔧 完整诊断流程

### 第1步：确认CPU高

```bash
# 查看系统CPU占用
top

# 查看Java进程CPU占用
top -p <pid>

# 查看线程CPU占用
top -H -p <pid>
```

### 第2步：找到CPU占用最高的线程

```bash
# 1. 使用top找到线程ID（十进制）
top -H -p <pid>
# 假设是12345

# 2. 转换为16进制
printf "%x\n" 12345
# 输出：3039

# 3. 查看线程堆栈
jstack <pid> | grep "0x3039" -A 30
```

### 第3步：分析线程堆栈

```
查看堆栈中的代码位置：
- 是否在死循环？
- 是否在等待锁？
- 是否在执行长时间操作？
```

### 第4步：根据原因选择诊断工具

```
死循环？ → 查看代码，添加sleep
GC问题？ → 使用jstat和GCViewer
锁竞争？ → 使用jstack查看BLOCKED线程
对象创建？ → 使用Arthas或JProfiler
I/O阻塞？ → 查看线程堆栈
算法复杂？ → 使用Arthas追踪
```

### 第5步：修复问题

```
根据诊断结果修复代码
```

### 第6步：验证修复

```bash
# 重新监控CPU占用
top -p <pid>

# 观察：CPU占用下降
```

---

## 🚀 快速诊断命令

### 查看CPU占用最高的线程

```bash
# Linux
top -H -p <pid>

# macOS
top -pid <pid>

# Windows
tasklist /v | findstr <pid>
```

### 查看线程堆栈

```bash
# 生成线程转储
jstack <pid> > threads.txt

# 查看特定线程
jstack <pid> | grep "0x<hex_id>" -A 30

# 查看所有BLOCKED线程
jstack <pid> | grep "BLOCKED" -B 5
```

### 使用Arthas诊断

```bash
# 启动Arthas
java -jar arthas-boot.jar

# 查看实时监控
arthas> dashboard

# 追踪方法
arthas> trace com.example.Service process

# 查看对象创建
arthas> vmtool --action getInstances --className java.lang.String
```

---

## 📋 诊断检查清单

- [ ] 确认CPU占用率
- [ ] 找到CPU占用最高的线程
- [ ] 查看线程堆栈
- [ ] 分析堆栈中的代码
- [ ] 确定问题原因
- [ ] 选择修复方案
- [ ] 修改代码
- [ ] 验证修复效果

---

**最后更新**：2025-10-22

