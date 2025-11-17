# ⚡ CPU高问题 快速参考

## 🎯 6大原因速查表

| # | 原因 | 症状 | 诊断命令 | 修复方案 |
|---|------|------|---------|---------|
| 1 | 线程死循环 | CPU 100% | `top -H -p <pid>` | 添加sleep |
| 2 | GC停顿 | CPU 100%（GC线程） | `jstat -gc <pid>` | 调整堆大小 |
| 3 | 锁竞争 | CPU 80-100% | `jstack <pid>` | 使用ConcurrentHashMap |
| 4 | 对象创建 | CPU 80-100% | `jstat -gcnew <pid>` | 使用StringBuilder |
| 5 | I/O阻塞 | CPU 50-80% | `jstack <pid>` | 使用连接池 |
| 6 | 算法复杂 | CPU 100% | `Arthas trace` | 优化算法 |

---

## 🔧 快速诊断流程

### 第1步：确认CPU高（1分钟）

```bash
# 查看系统CPU占用
top

# 查看Java进程CPU占用
top -p <pid>

# 查看线程CPU占用
top -H -p <pid>
```

### 第2步：找到CPU占用最高的线程（2分钟）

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

### 第3步：分析线程堆栈（3分钟）

```
查看堆栈中的代码位置：
- 是否在死循环？ → 添加sleep
- 是否在等待锁？ → 使用ConcurrentHashMap
- 是否在执行长时间操作？ → 优化算法
- 是否在GC？ → 调整堆大小
```

### 第4步：修复问题（5-30分钟）

```
根据诊断结果修复代码
```

### 第5步：验证修复（1分钟）

```bash
# 重新监控CPU占用
top -p <pid>

# 观察：CPU占用下降
```

---

## 💡 常用诊断命令

### 查看CPU占用

```bash
# Linux - 查看系统CPU
top

# Linux - 查看Java进程CPU
top -p <pid>

# Linux - 查看线程CPU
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

# 查看所有RUNNABLE线程
jstack <pid> | grep "RUNNABLE" -B 5
```

### 查看GC信息

```bash
# 查看GC统计
jstat -gc -h10 <pid> 1000

# 查看新生代GC
jstat -gcnew -h10 <pid> 1000

# 查看老年代GC
jstat -gcold -h10 <pid> 1000

# 查看GC原因
jstat -gccause <pid> 1000
```

### 使用Arthas诊断

```bash
# 启动Arthas
java -jar arthas-boot.jar

# 查看实时监控
arthas> dashboard

# 追踪方法执行时间
arthas> trace com.example.Service process

# 查看对象创建
arthas> vmtool --action getInstances --className java.lang.String

# 强制GC
arthas> vmtool --action forceGc
```

---

## 🚀 快速修复方案

### 问题1：线程死循环

```java
// ❌ 错误
while (true) {
    // 没有sleep
}

// ✅ 正确
while (true) {
    Thread.sleep(100);
}
```

### 问题2：GC停顿

```bash
# ❌ 错误
-Xms1g -Xmx1g

# ✅ 正确
-Xms4g -Xmx4g -XX:+UseG1GC
```

### 问题3：锁竞争

```java
// ❌ 错误
synchronized void process() { }

// ✅ 正确
ConcurrentHashMap<String, Data> map = new ConcurrentHashMap<>();
```

### 问题4：对象创建

```java
// ❌ 错误
String result = "";
for (int i = 0; i < 1000; i++) {
    result += i;
}

// ✅ 正确
StringBuilder sb = new StringBuilder();
for (int i = 0; i < 1000; i++) {
    sb.append(i);
}
```

### 问题5：I/O阻塞

```java
// ❌ 错误
Connection conn = DriverManager.getConnection(url);

// ✅ 正确
HikariDataSource dataSource = new HikariDataSource(config);
Connection conn = dataSource.getConnection();
```

### 问题6：算法复杂

```java
// ❌ 错误 - O(n²)
for (int i = 0; i < n; i++) {
    for (int j = 0; j < n; j++) {
        // 处理
    }
}

// ✅ 正确 - O(n)
for (int i = 0; i < n; i++) {
    // 处理
}
```

---

## 📊 性能指标

### CPU占用率

```
< 30%：正常
30-60%：需要关注
60-80%：需要优化
> 80%：需要立即处理
```

### 线程状态

```
RUNNABLE：运行中（正常）
WAITING：等待（可能有问题）
BLOCKED：阻塞（有问题）
TIMED_WAITING：超时等待（可能有问题）
```

### GC指标

```
Minor GC频率：< 1次/秒（正常）
Full GC频率：< 1次/小时（正常）
GC停顿时间：< 100ms（正常）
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
- [ ] 监控一段时间

---

## 🎓 学习建议

### 快速诊断（10分钟）
1. 使用top找到CPU占用最高的线程
2. 使用jstack查看线程堆栈
3. 根据堆栈判断问题原因

### 深入学习（1小时）
1. 阅读CPU_HIGH_DIAGNOSIS_GUIDE.md
2. 理解6大原因
3. 学习诊断方法

### 实践操作（2小时）
1. 阅读CPU_HIGH_PRACTICAL_CASES.md
2. 跟随案例进行诊断
3. 实际修复问题

---

## 📖 相关文档

- **CPU_HIGH_DIAGNOSIS_GUIDE.md** - 完整诊断指南
- **CPU_HIGH_PRACTICAL_CASES.md** - 实践案例
- **MEMORY_LEAK_DIAGNOSIS.md** - 内存泄漏诊断
- **HEAP_DUMP_ANALYSIS_GUIDE.md** - 堆转储分析
- **STAGE5_DETAILED_NOTES.md** - 诊断工具详解
- **STAGE6_DETAILED_NOTES.md** - 性能调优实战

---

## 🔗 常用工具

| 工具 | 用途 | 命令 |
|------|------|------|
| top | 查看CPU占用 | `top -H -p <pid>` |
| jstack | 查看线程堆栈 | `jstack <pid>` |
| jstat | 查看GC统计 | `jstat -gc <pid>` |
| Arthas | 在线诊断 | `java -jar arthas-boot.jar` |
| JProfiler | 性能分析 | 商业工具 |
| GCViewer | GC日志分析 | `java -jar gcviewer.jar` |

---

**最后更新**：2025-10-22

