# 第二阶段：垃圾回收机制 - 案例分析

## 📋 案例概览

本文档包含4个真实的GC调优案例，展示如何诊断和解决GC问题。

---

## 案例1：新生代GC频繁导致应用卡顿

### 问题症状

```
现象：
- 应用响应时间：100ms → 1000ms+
- 用户投诉应用卡顿
- 吞吐量：10000req/s → 5000req/s

GC日志显示：
- Minor GC频率：10次/秒
- 每次Minor GC停顿时间：50-100ms
- 总停顿时间：500-1000ms/秒
```

### 诊断过程

```
第1步：使用jstat查看GC统计
jstat -gc -h10 <pid> 1000

输出分析：
- YGC（Young GC）：10000次
- YGCT（Young GC总时间）：500秒
- 平均每次YGC：50ms

第2步：使用GCViewer分析GC日志
java -Xms1g -Xmx1g -XX:+PrintGCDetails -Xloggc:gc.log MyApp
# 使用GCViewer打开gc.log

第3步：使用VisualVM查看堆使用情况
- 新生代大小：256MB
- 新生代使用率：95%+
- 老年代使用率：30%
```

### 根本原因

```
分析：
1. 新生代太小（256MB）
2. 对象创建频繁
3. 新生代很快填满，频繁触发Minor GC
4. 每次GC停顿时间长
```

### 解决方案

```
调整参数：
原来：-Xms1g -Xmx1g -Xmn256m
修改为：-Xms1g -Xmx1g -Xmn512m

原理：
- 增加新生代大小到512MB
- 减少Minor GC频率
- 每次GC停顿时间可能增加，但总停顿时间减少

验证：
jstat -gc -h10 <pid> 1000
- YGC频率：10次/秒 → 2-3次/秒
- 每次YGC停顿时间：50-100ms → 100-150ms
- 总停顿时间：500-1000ms/秒 → 200-450ms/秒
```

### 优化结果

```
优化前：
- 应用响应时间：100ms → 1000ms+
- 吞吐量：5000req/s
- GC停顿时间：500-1000ms/秒

优化后：
- 应用响应时间：100ms → 150ms
- 吞吐量：10000req/s
- GC停顿时间：200-450ms/秒

效果：
- 响应时间改善：85%
- 吞吐量提升：100%
- GC停顿时间减少：60%
```

---

## 案例2：Full GC导致应用停顿

### 问题症状

```
现象：
- 应用响应时间：100ms → 5000ms+
- 每分钟出现1-2次严重卡顿
- 用户投诉无法使用

GC日志显示：
- Full GC频率：1-2次/分钟
- 每次Full GC停顿时间：2000-3000ms
- 老年代使用率：95%+
```

### 诊断过程

```
第1步：使用jstat查看GC统计
jstat -gc -h10 <pid> 1000

输出分析：
- FGC（Full GC）：100次
- FGCT（Full GC总时间）：200秒
- 平均每次FGC：2000ms

第2步：使用jmap生成堆转储
jmap -dump:live,format=b,file=heap.bin <pid>

第3步：使用MAT分析堆转储
- 老年代对象：8GB
- 堆大小：8GB
- 老年代使用率：100%
```

### 根本原因

```
分析：
1. 老年代满了，频繁触发Full GC
2. 可能原因：
   a. 内存泄漏
   b. 对象晋升过多
   c. 堆大小设置不合理
```

### 解决方案

```
方案1：增加堆大小
原来：-Xms4g -Xmx4g
修改为：-Xms8g -Xmx8g

方案2：优化对象晋升
原来：-XX:MaxTenuringThreshold=15
修改为：-XX:MaxTenuringThreshold=10

方案3：切换到G1GC
原来：-XX:+UseParallelGC
修改为：-XX:+UseG1GC -XX:MaxGCPauseMillis=200

验证：
jstat -gc -h10 <pid> 1000
- FGC频率：1-2次/分钟 → 1次/小时
- 每次FGC停顿时间：2000-3000ms → 200-300ms
```

### 优化结果

```
优化前：
- 应用响应时间：100ms → 5000ms+
- Full GC频率：1-2次/分钟
- GC停顿时间：2000-3000ms

优化后（使用G1GC）：
- 应用响应时间：100ms → 150ms
- Full GC频率：1次/小时
- GC停顿时间：200-300ms

效果：
- 响应时间改善：96%
- Full GC频率减少：99%
- GC停顿时间减少：90%
```

---

## 案例3：CMS并发模式失败

### 问题症状

```
现象：
- 应用响应时间：100ms → 2000ms+
- 出现"concurrent mode failure"日志
- 老年代碎片化严重

GC日志显示：
- CMS GC频率：5次/分钟
- 并发模式失败：1-2次/分钟
- 每次失败后触发Full GC
```

### 诊断过程

```
第1步：查看GC日志
grep "concurrent mode failure" gc.log

第2步：分析老年代碎片
jmap -heap <pid>
- 老年代碎片率：60%+

第3步：使用VisualVM查看内存分布
- 老年代有大量小碎片
- 无法分配大对象
```

### 根本原因

```
分析：
1. CMS使用标记清除算法，产生碎片
2. 长期运行导致碎片过多
3. 无法分配新对象，触发Full GC
4. Full GC进行整理，但频繁发生
```

### 解决方案

```
方案1：调整CMS参数
-XX:+UseConcMarkSweepGC
-XX:CMSInitiatingOccupancyFraction=75（提前触发CMS）
-XX:+UseCMSCompactAtFullCollection（Full GC后整理）
-XX:CMSFullGCsBeforeCompaction=0（每次Full GC都整理）

方案2：切换到G1GC
-XX:+UseG1GC
-XX:MaxGCPauseMillis=200

验证：
jstat -gc -h10 <pid> 1000
- 并发模式失败：1-2次/分钟 → 0次
- Full GC频率：1-2次/分钟 → 1次/小时
```

### 优化结果

```
优化前（CMS）：
- 应用响应时间：100ms → 2000ms+
- 并发模式失败：1-2次/分钟
- GC停顿时间：1000-2000ms

优化后（G1GC）：
- 应用响应时间：100ms → 150ms
- 并发模式失败：0次
- GC停顿时间：200-300ms

效果：
- 响应时间改善：92%
- 并发模式失败消除：100%
- GC停顿时间减少：85%
```

---

## 案例4：GC器选择不当

### 问题症状

```
现象：
- 应用吞吐量：1000req/s
- CPU使用率：50%
- 应该能处理更多请求

GC日志显示：
- GC停顿时间：50-100ms
- GC频率：5次/秒
- 总停顿时间：250-500ms/秒
```

### 诊断过程

```
第1步：查看当前GC器
jinfo -flag UseParallelGC <pid>
jinfo -flag UseConcMarkSweepGC <pid>
jinfo -flag UseG1GC <pid>

输出：
- UseParallelGC：false
- UseConcMarkSweepGC：true
- UseG1GC：false

第2步：分析应用特点
- 高吞吐量需求
- 低延迟需求
- 堆大小：8GB
- 并发数：1000+

第3步：评估GC器
- CMS：关注低延迟，不适合高吞吐
- Parallel：关注高吞吐，但停顿时间长
- G1：平衡吞吐和延迟，最适合
```

### 根本原因

```
分析：
1. 使用CMS GC，关注低延迟
2. 但应用需要高吞吐量
3. CMS的并发标记开销大，影响吞吐
4. 应该使用Parallel或G1
```

### 解决方案

```
方案1：切换到Parallel GC
-XX:+UseParallelGC
-XX:MaxGCPauseMillis=200
-XX:GCTimeRatio=99

方案2：切换到G1GC（推荐）
-XX:+UseG1GC
-XX:MaxGCPauseMillis=200

验证：
jstat -gc -h10 <pid> 1000
- 吞吐量：1000req/s → 4000req/s
- GC停顿时间：50-100ms → 100-150ms
- CPU使用率：50% → 80%
```

### 优化结果

```
优化前（CMS）：
- 应用吞吐量：1000req/s
- GC停顿时间：50-100ms
- CPU使用率：50%

优化后（G1GC）：
- 应用吞吐量：4000req/s
- GC停顿时间：100-150ms
- CPU使用率：80%

效果：
- 吞吐量提升：300%
- GC停顿时间增加：50%（可接受）
- CPU利用率提升：60%
```

---

## 总结

### 关键要点

1. **新生代GC频繁**：增加新生代大小
2. **Full GC频繁**：增加堆大小或优化对象晋升
3. **CMS并发模式失败**：切换到G1GC
4. **GC器选择不当**：根据应用特点选择合适的GC器

### 调优建议

1. 先诊断，再调优
2. 一次只改一个参数
3. 观察效果，逐步优化
4. 定期监控，及时发现问题
