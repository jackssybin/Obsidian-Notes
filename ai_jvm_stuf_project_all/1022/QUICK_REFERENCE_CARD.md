# JDK8 JVM 学习 - 快速参考卡片

## 🎯 8个阶段一览表

| 阶段 | 名称 | 时间 | 笔记 | 案例 | 关键知识点 |
|------|------|------|------|------|-----------|
| 1️⃣ | JVM基础概念 | 1-2周 | ✅ | - | JVM架构、内存结构、对象生命周期 |
| 2️⃣ | 垃圾回收机制 | 2-3周 | ✅ | ✅ | GC算法、GC器、GC调优 |
| 3️⃣ | 堆内存优化 | 2-3周 | ✅ | ✅ | 内存泄漏、堆内存调优 |
| 4️⃣ | 堆外内存 | 2-3周 | ✅ | ✅ | DirectByteBuffer、Unsafe |
| 5️⃣ | 监控工具 | 2周 | ✅ | ✅ | jstat、VisualVM、Arthas、MAT |
| 6️⃣ | 性能调优 | 3-4周 | ✅ | - | 调优方法论、性能问题诊断 |
| 7️⃣ | 高级主题 | 2-3周 | ✅ | - | 类加载、JIT、并发优化 |
| 8️⃣ | 综合项目 | 4-6周 | ✅ | - | 缓存系统、Web应用、数据处理 |

---

## 📁 文件快速查找

### 按阶段查找
```
第1阶段 → STAGE1_DETAILED_NOTES.md
第2阶段 → STAGE2_DETAILED_NOTES.md + STAGE2_CASES.md
第3阶段 → STAGE3_DETAILED_NOTES.md + STAGE3_CASES.md
第4阶段 → STAGE4_DETAILED_NOTES.md + STAGE4_CASES.md
第5阶段 → STAGE5_DETAILED_NOTES.md + STAGE5_CASES.md
第6阶段 → STAGE6_DETAILED_NOTES.md
第7阶段 → STAGE7_DETAILED_NOTES.md
第8阶段 → STAGE8_COMPREHENSIVE_PROJECTS.md
```

### 按问题查找
```
GC问题 → STAGE2_CASES.md
内存泄漏 → STAGE3_CASES.md
堆外内存泄漏 → STAGE4_CASES.md
性能问题 → STAGE5_CASES.md + STAGE6_DETAILED_NOTES.md
诊断问题 → STAGE5_DETAILED_NOTES.md + STAGE5_CASES.md
```

### 按需求查找
```
我想学习... → COMPLETE_LEARNING_GUIDE.md
我遇到了... → COMPLETE_LEARNING_GUIDE.md
我想快速入门 → QUICK_START.md
我想系统学习 → JDK8_JVM_Learning_Plan.md
```

---

## 🎓 核心知识点速记

### JVM内存结构
```
堆（Heap）
├─ 新生代（Young Generation）
│  ├─ Eden（80%）
│  ├─ Survivor0（10%）
│  └─ Survivor1（10%）
└─ 老年代（Old Generation）

栈（Stack）
├─ 虚拟机栈
├─ 本地方法栈
└─ 程序计数器

方法区/元空间（Method Area/Metaspace）
```

### GC算法
```
标记清除（Mark-Sweep）
- 标记存活对象
- 清除未标记对象
- 产生内存碎片

标记整理（Mark-Compact）
- 标记存活对象
- 整理存活对象
- 无内存碎片

复制（Copying）
- 分为两个区域
- 复制存活对象
- 无内存碎片
```

### GC器选择
```
Serial（单线程）
- 适合：单核、小堆

Parallel（多线程）
- 适合：多核、吞吐量优先

CMS（并发）
- 适合：低延迟、中等堆

G1（分代并发）
- 适合：大堆、低延迟
```

### 内存泄漏类型
```
1. 集合类内存泄漏
   - 对象添加到集合后未移除

2. 监听器内存泄漏
   - 注册监听器后未注销

3. 静态变量内存泄漏
   - 静态变量引用大对象

4. 线程内存泄漏
   - 线程未正确关闭
```

### 诊断工具
```
命令行工具
- jps：查看Java进程
- jstat：查看GC统计
- jmap：生成堆转储
- jstack：生成线程转储

可视化工具
- VisualVM：可视化监控
- JConsole：JMX监控
- Arthas：在线诊断

分析工具
- MAT：堆转储分析
- GCViewer：GC日志分析
- GCEasy：在线GC分析
```

---

## ⚡ 快速调优参数

### 堆大小设置
```
-Xms：初始堆大小
-Xmx：最大堆大小
-Xmn：新生代大小
-XX:NewRatio：老年代/新生代比例
-XX:SurvivorRatio：Eden/Survivor比例
```

### GC器选择
```
-XX:+UseSerialGC：Serial GC
-XX:+UseParallelGC：Parallel GC
-XX:+UseConcMarkSweepGC：CMS GC
-XX:+UseG1GC：G1 GC
```

### GC日志
```
-XX:+PrintGCDetails：打印GC详情
-XX:+PrintGCDateStamps：打印GC时间戳
-Xloggc:gc.log：GC日志文件
```

---

## 📊 性能指标

### 吞吐量（Throughput）
```
定义：应用运行时间 / (应用运行时间 + GC时间)
目标：>99%
```

### 延迟（Latency）
```
定义：请求响应时间
指标：P50、P95、P99
目标：<100ms
```

### GC停顿时间
```
定义：GC暂停应用的时间
目标：<100ms
```

### 内存占用
```
定义：应用使用的内存大小
目标：根据业务需求
```

---

## 🔍 问题诊断流程

### 1. 确定问题类型
```
应用卡顿？ → GC问题
内存持续增长？ → 内存泄漏
CPU占用高？ → 性能问题
```

### 2. 收集诊断信息
```
使用jstat查看GC统计
使用jmap生成堆转储
使用jstack生成线程转储
查看GC日志
```

### 3. 分析诊断信息
```
使用VisualVM分析
使用MAT分析堆转储
使用GCViewer分析GC日志
使用Arthas在线诊断
```

### 4. 制定优化方案
```
根据分析结果
制定调优参数
进行性能测试
验证优化效果
```

---

## 💡 调优最佳实践

### 1. 堆大小设置
```
-Xms = -Xmx（避免动态扩展）
堆大小 = 峰值内存 * 1.5
```

### 2. 新生代大小
```
新生代大小 = 堆大小 / 3 ~ 1/2
Eden:Survivor = 8:1
```

### 3. GC器选择
```
吞吐量优先 → Parallel GC
低延迟优先 → CMS GC 或 G1 GC
大堆 → G1 GC
```

### 4. 监控和告警
```
监控GC频率
监控GC停顿时间
监控内存占用
设置告警阈值
```

---

## 📚 学习路径

### 快速入门（2-4周）
```
Week 1-2: STAGE1 + STAGE2
Week 3-4: STAGE2_CASES
```

### 深入学习（8-12周）
```
Week 1-2: STAGE1
Week 3-4: STAGE2 + STAGE2_CASES
Week 5-6: STAGE3 + STAGE3_CASES
Week 7-8: STAGE4 + STAGE4_CASES
Week 9-10: STAGE5 + STAGE5_CASES
Week 11-12: STAGE6
```

### 系统学习（18-27周）
```
Week 1-2: STAGE1
Week 3-4: STAGE2 + STAGE2_CASES
Week 5-6: STAGE3 + STAGE3_CASES
Week 7-8: STAGE4 + STAGE4_CASES
Week 9-10: STAGE5 + STAGE5_CASES
Week 11-14: STAGE6
Week 15-17: STAGE7
Week 18-27: STAGE8
```

---

## 🎯 学习检查清单

### 第1阶段
- [ ] 理解JVM三层结构
- [ ] 理解堆的分代结构
- [ ] 理解对象创建5个步骤
- [ ] 理解4种引用类型

### 第2阶段
- [ ] 理解GC算法
- [ ] 理解GC器选择
- [ ] 学习4个GC案例
- [ ] 能够分析GC日志

### 第3阶段
- [ ] 理解内存泄漏类型
- [ ] 学习4个内存泄漏案例
- [ ] 能够诊断内存泄漏
- [ ] 能够修复内存泄漏

### 第4阶段
- [ ] 理解DirectByteBuffer
- [ ] 理解Unsafe
- [ ] 学习4个堆外内存案例
- [ ] 能够优化堆外内存

### 第5阶段
- [ ] 掌握6个命令行工具
- [ ] 掌握3个可视化工具
- [ ] 学习5个诊断案例
- [ ] 能够诊断性能问题

### 第6阶段
- [ ] 理解调优方法论
- [ ] 理解性能指标
- [ ] 学习调优案例
- [ ] 能够制定调优方案

### 第7阶段
- [ ] 理解类加载机制
- [ ] 理解JIT编译
- [ ] 理解并发优化
- [ ] 能够优化并发代码

### 第8阶段
- [ ] 完成缓存系统项目
- [ ] 完成Web应用项目
- [ ] 完成数据处理项目
- [ ] 能够进行性能测试

---

## 📞 需要帮助？

### 快速导航
👉 **COMPLETE_LEARNING_GUIDE.md** - 完整导航指南

### 按阶段学习
👉 **ALL_STAGES_SUMMARY.md** - 8个阶段总结

### 完成情况
👉 **STAGE_COMPLETION_REPORT.md** - 完成报告

### 核心学习资料
👉 **JDK8_JVM_Learning_Plan.md** - 核心学习计划

---

**最后更新**：2025-10-22
**版本**：3.0

