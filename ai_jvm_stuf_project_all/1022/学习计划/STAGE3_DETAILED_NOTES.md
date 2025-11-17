# 第三阶段：堆内存详细优化 - 详细学习笔记

## 📚 学习笔记概览

本文档是第三阶段（2-3周）的详细学习笔记，包含：
- 堆内存结构深度解析
- 内存泄漏诊断和修复
- 堆内存调优方法
- 学习检查清单

---

## 3.1 堆内存结构 - 深度解析

### 堆的分代结构

#### 新生代（Young Generation）
```
结构：
┌─────────────────────────────────────┐
│ Eden │ Survivor0 │ Survivor1 │ 空闲 │
│ 80%  │   10%     │   10%     │     │
└─────────────────────────────────────┘

特点：
- 对象大多数在这里创建
- 大多数对象在这里被回收
- 使用复制算法
- Minor GC频繁

对象流向：
1. 新对象在Eden创建
2. Minor GC后存活对象进入Survivor
3. 多次Minor GC后晋升到老年代
```

#### 老年代（Old Generation）
```
特点：
- 存放长生命周期对象
- GC频率低
- 使用标记整理算法
- Full GC停顿时间长

对象来源：
1. 从新生代晋升的对象
2. 大对象直接分配
3. 动态年龄判定的对象
```

#### 永久代/元空间
```
JDK7及以前：永久代
- 存储在堆中
- 大小固定
- 容易溢出

JDK8及以后：元空间
- 存储在本地内存
- 大小动态扩展
- 不容易溢出

存储内容：
- 类信息
- 常量池
- 静态变量
- 方法代码
```

### 内存分配策略

#### 对象分配流程
```
1. 检查是否可以在TLAB中分配
   ↓
2. 如果TLAB空间不足，分配新TLAB
   ↓
3. 在Eden中分配
   ↓
4. 如果Eden空间不足，触发Minor GC
   ↓
5. 如果对象太大，直接分配到老年代
```

#### TLAB（Thread Local Allocation Buffer）
```
概念：
- 每个线程有一个私有的分配缓冲区
- 避免线程竞争
- 提高分配效率

优势：
- 无需同步
- 分配速度快
- 减少竞争

参数：
-XX:+UseTLAB
-XX:TLABSize=<size>
-XX:TLABWasteTargetPercent=<percent>
```

#### 大对象直接分配
```
概念：
- 超过阈值的对象直接分配到老年代
- 避免在新生代浪费空间

参数：
-XX:PretenureSizeThreshold=<size>

示例：
-XX:PretenureSizeThreshold=1m
// 大于1MB的对象直接分配到老年代
```

### 常见误区

❌ **误区1**：堆越大越好
✅ **正确**：堆太大会导致GC停顿时间长

❌ **误区2**：新生代越大越好
✅ **正确**：新生代太大会导致Minor GC停顿时间长

❌ **误区3**：所有对象都应该在新生代回收
✅ **正确**：长生命周期对象应该在老年代

### 学习检查清单

- [ ] 理解新生代、老年代、元空间的区别
- [ ] 理解对象分配流程
- [ ] 理解TLAB的作用
- [ ] 理解大对象直接分配
- [ ] 能够分析堆内存使用情况
- [ ] 能够调整堆内存参数

---

## 3.2 内存泄漏 - 诊断和修复

### 内存泄漏的定义

```
内存泄漏：
- 对象不再使用
- 但仍然被引用
- 无法被GC回收
- 导致内存占用不断增加
```

### 内存泄漏的类型

#### 1. 集合类内存泄漏
```
问题：
static List<Object> list = new ArrayList<>();

public void addObject(Object obj) {
    list.add(obj);  // 对象不断增加
    // 但从不删除
}

结果：
- list不断增长
- 对象无法被GC回收
- 内存占用不断增加

解决方案：
1. 定期清理集合
2. 使用WeakHashMap
3. 使用缓存框架（Guava Cache）
```

#### 2. 监听器/回调内存泄漏
```
问题：
public void registerListener(Listener listener) {
    listeners.add(listener);
}

public void unregisterListener(Listener listener) {
    // 忘记实现
}

结果：
- 监听器不断增加
- 无法被GC回收

解决方案：
1. 实现unregister方法
2. 使用WeakReference
3. 使用事件总线框架
```

#### 3. 静态变量内存泄漏
```
问题：
public class StaticLeak {
    static List<Object> list = new ArrayList<>();
    
    public void addObject(Object obj) {
        list.add(obj);
    }
}

结果：
- 静态变量生命周期与应用相同
- 对象无法被GC回收

解决方案：
1. 避免使用静态集合
2. 定期清理静态变量
3. 使用WeakReference
```

#### 4. 线程内存泄漏
```
问题：
public void startThread() {
    Thread thread = new Thread(() -> {
        while (true) {
            // 线程不断运行
            // 持有对象引用
        }
    });
    thread.start();
}

结果：
- 线程不断运行
- 持有的对象无法被GC回收

解决方案：
1. 实现线程停止机制
2. 使用线程池
3. 使用WeakReference
```

### 内存泄漏的诊断

#### 工具：jmap
```
生成堆转储：
jmap -dump:live,format=b,file=heap.bin <pid>

分析堆转储：
jhat heap.bin
// 访问 http://localhost:7000
```

#### 工具：MAT（Memory Analyzer Tool）
```
1. 生成堆转储
2. 使用MAT打开
3. 查看Dominator Tree
4. 找到占用内存最多的对象
5. 分析引用链
```

#### 工具：Arthas
```
查看内存使用：
dashboard

查看对象数量：
vmtool --action forceGc
vmtool --action getInstances --className java.util.ArrayList

分析引用：
vmtool --action getInstances --className java.util.ArrayList -x 3
```

### 内存泄漏的修复

#### 修复步骤
```
1. 确认内存泄漏
   - 监控内存使用
   - 确认内存不断增加

2. 定位泄漏位置
   - 生成堆转储
   - 分析引用链
   - 找到泄漏对象

3. 分析泄漏原因
   - 集合类？
   - 监听器？
   - 静态变量？
   - 线程？

4. 修复泄漏
   - 清理集合
   - 实现unregister
   - 避免静态变量
   - 停止线程

5. 验证修复
   - 监控内存使用
   - 确认内存稳定
```

### 学习检查清单

- [ ] 理解内存泄漏的定义
- [ ] 理解常见的内存泄漏类型
- [ ] 能够使用jmap生成堆转储
- [ ] 能够使用MAT分析堆转储
- [ ] 能够使用Arthas诊断内存泄漏
- [ ] 能够修复常见的内存泄漏

---

## 3.3 堆内存调优

### 调优目标

```
1. 减少Full GC频率
2. 降低GC停顿时间
3. 提高吞吐量
4. 避免内存泄漏
```

### 调优方法

#### 1. 堆大小调优
```
参数：
-Xms：初始堆大小
-Xmx：最大堆大小

建议：
- -Xms = -Xmx（避免动态扩展）
- 堆大小 = 峰值内存使用 * 1.5
- 不要超过物理内存的75%
```

#### 2. 新生代比例调优
```
参数：
-Xmn：新生代大小
-XX:NewRatio：老年代:新生代比例

建议：
- 新生代 = 1/3 ~ 1/2 堆大小
- 根据应用特点调整
- 监控GC日志，逐步优化
```

#### 3. Survivor比例调优
```
参数：
-XX:SurvivorRatio：Eden:Survivor比例

建议：
- 默认8:1
- 根据对象晋升速率调整
- 监控GC日志，逐步优化
```

#### 4. 晋升阈值调优
```
参数：
-XX:MaxTenuringThreshold：最大晋升阈值
-XX:TargetSurvivorRatio：目标Survivor使用率

建议：
- 默认15
- 根据对象晋升速率调整
- 监控GC日志，逐步优化
```

### 学习检查清单

- [ ] 理解堆大小对性能的影响
- [ ] 理解新生代比例对性能的影响
- [ ] 理解Survivor比例对性能的影响
- [ ] 理解晋升阈值对性能的影响
- [ ] 能够分析GC日志
- [ ] 能够制定调优方案

---

## 学习总结

### 核心要点
1. 堆内存分为新生代、老年代、元空间
2. 对象分配遵循特定的流程
3. 内存泄漏是常见的问题
4. 需要根据应用特点调整参数

### 下一步学习
- 学习堆外内存
- 学习性能调优
- 学习监控工具

### 推荐练习
1. 使用jmap生成堆转储
2. 使用MAT分析堆转储
3. 编写程序演示内存泄漏
4. 调整JVM参数观察内存变化

