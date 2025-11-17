# 🎓 CPU高问题 实践案例

## 案例1：线程死循环导致CPU 100%

### 问题现象

```
症状：
- CPU占用率：100%
- 应用无响应
- 线程数量：不变
```

### 问题代码

```java
public class BusyWaitingService {
    private volatile boolean running = true;

    public void start() {
        new Thread(() -> {
            while (running) {
                // ❌ 没有任何操作，纯粹消耗CPU
                // 不断检查running标志，但没有sleep
            }
        }).start();
    }
}
```

### 诊断过程

#### Step 1: 查看CPU占用最高的线程

```bash
# Linux
top -H -p <pid>

# 输出示例：
# PID    USER      PR  NI    VIRT    RES    SHR S %CPU %MEM    TIME+  COMMAND
# 12345  root      20   0 2048000 512000  10000 R 99.9  5.0   10:30.45 java
# 12346  root      20   0 2048000 512000  10000 S  0.1  5.0    0:00.05 java
```

#### Step 2: 转换线程ID为16进制

```bash
# 线程ID：12345
printf "%x\n" 12345
# 输出：3039
```

#### Step 3: 查看线程堆栈

```bash
jstack <pid> | grep "0x3039" -A 30

# 输出示例：
# "Thread-0" #10 prio=5 os_prio=0 tid=0x00007f8b8c0a1000 nid=0x3039 runnable [0x00007f8b7f7fe000]
#    java.lang.Thread.run(Thread.java:745)
#    - locked <0x00000000c0000000> (a java.lang.Object)
#    at com.example.BusyWaitingService$1.run(BusyWaitingService.java:10)
```

#### Step 4: 分析问题

```
堆栈显示：
- 线程在BusyWaitingService.java:10
- 不断执行while循环
- 没有任何阻塞操作
- 这是典型的忙轮询
```

### 修复方案

#### 方案1：添加sleep（推荐）

```java
public class BusyWaitingService {
    private volatile boolean running = true;

    public void start() {
        new Thread(() -> {
            while (running) {
                try {
                    Thread.sleep(100);  // ✅ 添加sleep
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }).start();
    }
}
```

#### 方案2：使用阻塞队列

```java
public class BlockingQueueService {
    private BlockingQueue<Task> queue = new LinkedBlockingQueue<>();

    public void start() {
        new Thread(() -> {
            while (true) {
                try {
                    Task task = queue.take();  // ✅ 阻塞等待
                    process(task);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }).start();
    }
}
```

#### 方案3：使用条件变量

```java
public class ConditionService {
    private final Object lock = new Object();
    private volatile boolean condition = false;

    public void start() {
        new Thread(() -> {
            synchronized (lock) {
                while (!condition) {
                    try {
                        lock.wait();  // ✅ 等待，不消耗CPU
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            }
        }).start();
    }
}
```

### 验证修复

```bash
# 修复前
top -H -p <pid>
# CPU占用：99.9%

# 修复后
top -H -p <pid>
# CPU占用：0.1%
```

---

## 案例2：GC停顿导致CPU 100%

### 问题现象

```
症状：
- CPU占用率：100%（GC线程）
- 应用响应时间：波动很大
- GC日志显示：Full GC停顿时间 > 1000ms
```

### 问题代码

```java
public class MemoryLeakService {
    private static Map<String, byte[]> cache = new HashMap<>();

    public void process(String key, byte[] data) {
        cache.put(key, data);  // ❌ 不断增加，从不删除
    }
}
```

### 诊断过程

#### Step 1: 查看GC日志

```bash
# 启动应用时添加GC日志参数
-XX:+PrintGCDetails -XX:+PrintGCDateStamps -Xloggc:gc.log

# 查看GC日志
tail -100 gc.log

# 输出示例：
# 2025-10-22T10:00:00.000+0800: 100.123: [Full GC (Ergonomics) [PSYoungGen: 1024000K->0K(1024000K)] [ParOldGen: 3072000K->2048000K(3072000K)] 4096000K->2048000K(4096000K), 2.5678901 secs]
```

#### Step 2: 使用jstat查看GC频率

```bash
jstat -gc -h10 <pid> 1000

# 输出示例：
# S0C    S1C    S0U    S1U    EC       EU       OC       OU       MC       MU    CCSC   CCSU   YGC     YGCT    FGC    FGCT     GCT
# 256.0  256.0  0.0    256.0  2048.0   1800.0   4096.0   3500.0   21248.0  20480.0 2560.0 2400.0 100     5.0     50     50.0    55.0
# 256.0  256.0  256.0  0.0    2048.0   100.0    4096.0   3600.0   21248.0  20480.0 2560.0 2400.0 101     5.1     51     52.0    57.1
```

**分析**：
- FGC（Full GC次数）：50 → 51（不断增加）
- FGCT（Full GC总时间）：50.0 → 52.0（增加很快）
- OU（老年代使用量）：3500 → 3600（不断增加）

#### Step 3: 生成堆转储

```bash
jmap -dump:live,format=b,file=heap.bin <pid>
```

#### Step 4: 使用MAT分析

```
1. 打开MAT
2. 打开heap.bin
3. 查看Dominator Tree
4. 找到占用内存最多的对象
5. 发现HashMap占用8GB
```

### 修复方案

#### 方案1：使用Guava Cache

```java
public class CacheService {
    private Cache<String, byte[]> cache = CacheBuilder.newBuilder()
        .maximumSize(10000)
        .expireAfterWrite(1, TimeUnit.HOURS)
        .build();

    public void process(String key, byte[] data) {
        cache.put(key, data);  // ✅ 自动过期
    }
}
```

#### 方案2：调整JVM参数

```bash
# 增大堆大小
-Xms4g -Xmx4g

# 增大新生代
-Xmn2g

# 切换到G1GC
-XX:+UseG1GC -XX:MaxGCPauseMillis=200
```

### 验证修复

```bash
# 修复前
jstat -gc -h10 <pid> 1000
# FGC频率：1次/秒

# 修复后
jstat -gc -h10 <pid> 1000
# FGC频率：1次/小时
```

---

## 案例3：锁竞争导致CPU高

### 问题现象

```
症状：
- CPU占用率：80-100%
- 线程数量：很多
- 大量线程处于BLOCKED状态
- 吞吐量很低
```

### 问题代码

```java
public class SynchronizedService {
    private Map<String, Data> data = new HashMap<>();

    // ❌ 全局锁，所有线程竞争
    public synchronized void put(String key, Data value) {
        data.put(key, value);
    }

    public synchronized Data get(String key) {
        return data.get(key);
    }
}
```

### 诊断过程

#### Step 1: 查看线程堆栈

```bash
jstack <pid> > threads.txt

# 查看BLOCKED线程数量
grep "BLOCKED" threads.txt | wc -l
# 输出：50（很多线程被阻塞）
```

#### Step 2: 查看锁信息

```bash
grep "waiting to lock" threads.txt

# 输出示例：
# "Thread-1" #11 prio=5 os_prio=0 tid=0x00007f8b8c0a2000 nid=0x303a waiting for monitor entry [0x00007f8b7f7fd000]
#    - waiting to lock <0x00000000c0000000> (a com.example.SynchronizedService)
```

### 修复方案

#### 方案1：使用ConcurrentHashMap

```java
public class ConcurrentService {
    private ConcurrentHashMap<String, Data> data = new ConcurrentHashMap<>();

    // ✅ 无需同步，内部使用分段锁
    public void put(String key, Data value) {
        data.put(key, value);
    }

    public Data get(String key) {
        return data.get(key);
    }
}
```

#### 方案2：使用ReadWriteLock

```java
public class ReadWriteService {
    private ReadWriteLock lock = new ReentrantReadWriteLock();
    private Map<String, Data> data = new HashMap<>();

    public void put(String key, Data value) {
        lock.writeLock().lock();
        try {
            data.put(key, value);
        } finally {
            lock.writeLock().unlock();
        }
    }

    public Data get(String key) {
        lock.readLock().lock();  // ✅ 读操作可以并发
        try {
            return data.get(key);
        } finally {
            lock.readLock().unlock();
        }
    }
}
```

#### 方案3：减少锁的持有时间

```java
public class OptimizedService {
    private Map<String, Data> data = new ConcurrentHashMap<>();

    public void process(String key, Data value) {
        // ✅ 在锁外进行耗时操作
        Data processed = expensiveOperation(value);

        // ✅ 只在必要时持有锁
        data.put(key, processed);
    }
}
```

### 验证修复

```bash
# 修复前
jstack <pid> | grep "BLOCKED" | wc -l
# 输出：50

# 修复后
jstack <pid> | grep "BLOCKED" | wc -l
# 输出：0
```

---

## 案例4：频繁对象创建导致CPU高

### 问题现象

```
症状：
- CPU占用率：80-100%
- Minor GC频率：很高（每秒多次）
- 应用响应时间：波动
```

### 问题代码

```java
public class StringConcatService {
    public String process(int count) {
        String result = "";
        for (int i = 0; i < count; i++) {
            result += i;  // ❌ 每次都创建新String
        }
        return result;
    }
}
```

### 诊断过程

#### Step 1: 查看Minor GC频率

```bash
jstat -gcnew -h10 <pid> 1000

# 输出示例：
# S0C    S1C    S0U    S1U    EC       EU       YGC     YGCT
# 256.0  256.0  0.0    256.0  2048.0   1800.0   1000    5.0
# 256.0  256.0  256.0  0.0    2048.0   100.0    1001    5.1
# 256.0  256.0  0.0    256.0  2048.0   1800.0   1002    5.2
```

**分析**：
- YGC（Minor GC次数）：1000 → 1001 → 1002（每秒增加）
- 这表示频繁的对象创建和回收

### 修复方案

#### 方案1：使用StringBuilder

```java
public class StringBuilderService {
    public String process(int count) {
        StringBuilder sb = new StringBuilder();  // ✅ 只创建一个对象
        for (int i = 0; i < count; i++) {
            sb.append(i);
        }
        return sb.toString();
    }
}
```

#### 方案2：预分配集合大小

```java
public class PreAllocatedService {
    public List<Object> process(int count) {
        List<Object> list = new ArrayList<>(count);  // ✅ 预分配大小
        for (int i = 0; i < count; i++) {
            list.add(new Object());
        }
        return list;
    }
}
```

#### 方案3：使用对象池

```java
public class ObjectPoolService {
    private ObjectPool<StringBuilder> pool = new ObjectPool<>();

    public String process(int count) {
        StringBuilder sb = pool.get();  // ✅ 从池中获取
        try {
            for (int i = 0; i < count; i++) {
                sb.append(i);
            }
            return sb.toString();
        } finally {
            sb.setLength(0);
            pool.release(sb);  // ✅ 归还到池中
        }
    }
}
```

### 验证修复

```bash
# 修复前
jstat -gcnew -h10 <pid> 1000
# YGC频率：每秒1次

# 修复后
jstat -gcnew -h10 <pid> 1000
# YGC频率：每分钟1次
```

---

## 📊 修复效果对比

| 案例 | 修复前 | 修复后 | 改进 |
|------|-------|-------|------|
| 死循环 | CPU 100% | CPU 0.1% | 99.9% ↓ |
| GC停顿 | FGC 1次/秒 | FGC 1次/小时 | 99% ↓ |
| 锁竞争 | BLOCKED 50 | BLOCKED 0 | 100% ↓ |
| 对象创建 | YGC 1次/秒 | YGC 1次/分钟 | 98% ↓ |

---

**最后更新**：2025-10-22
