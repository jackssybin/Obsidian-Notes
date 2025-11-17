# 📚 JDK8 JVM 学习资源索引

## 🎯 学习资源导航

本文档汇总了所有学习资源，帮助你快速找到需要的内容。

---

## 📖 官方文档和书籍

### 必读书籍
```
1. 《深入理解Java虚拟机》（第3版）
   - 作者：周志明
   - 内容：JVM原理、GC、性能调优
   - 推荐指数：⭐⭐⭐⭐⭐

2. 《Java并发编程的艺术》
   - 作者：方腾飞、魏晓成、程晓明
   - 内容：并发编程、锁、内存模型
   - 推荐指数：⭐⭐⭐⭐⭐

3. 《Effective Java》（第3版）
   - 作者：Joshua Bloch
   - 内容：Java最佳实践
   - 推荐指数：⭐⭐⭐⭐
```

### 官方文档
```
1. Java Virtual Machine Specification
   - 官方JVM规范
   - 权威性强

2. HotSpot Virtual Machine Performance Tuning Guide
   - HotSpot性能调优指南
   - 官方推荐

3. Java Platform, Standard Edition Troubleshooting Guide
   - Java故障排除指南
   - 实用性强
```

---

## 🛠️ 诊断工具资源

### 命令行工具
```
jps - Java Process Status
- 查看Java进程
- 官方工具

jstat - Java Statistics Monitoring Tool
- 查看GC统计
- 官方工具

jmap - Java Memory Map
- 生成堆转储
- 官方工具

jhat - Java Heap Analysis Tool
- 分析堆转储
- 官方工具

jstack - Java Stack Trace
- 生成线程转储
- 官方工具

jinfo - Java Configuration Info
- 查看JVM参数
- 官方工具
```

### 可视化工具
```
VisualVM
- 官方可视化监控工具
- 功能强大
- 下载：https://visualvm.github.io/

JConsole
- 官方JMX监控工具
- 简单易用
- 包含在JDK中

Arthas
- 阿里开源诊断工具
- 功能强大
- 下载：https://arthas.aliyun.com/
```

### 分析工具
```
MAT (Memory Analyzer Tool)
- 堆转储分析工具
- 功能强大
- 下载：https://www.eclipse.org/mat/

GCViewer
- GC日志分析工具
- 可视化展示
- 下载：https://github.com/chewiebug/GCViewer

GCEasy
- 在线GC日志分析
- 无需安装
- 网址：https://gceasy.io/
```

### 监控系统
```
Prometheus
- 时间序列数据库
- 开源监控系统
- 下载：https://prometheus.io/

Grafana
- 可视化仪表板
- 与Prometheus配合
- 下载：https://grafana.com/

ELK Stack
- Elasticsearch + Logstash + Kibana
- 日志分析系统
- 下载：https://www.elastic.co/
```

---

## 💻 代码示例资源

### 本学习计划中的代码示例
```
PRACTICE_CODE_EXAMPLES.md
- 10个完整代码示例
- 包含字节码分析
- 包含内存分析
- 包含GC演示
- 包含性能测试
```

### 开源项目参考
```
1. Spring Framework
   - 学习对象创建、依赖注入
   - 学习性能优化

2. Netty
   - 学习堆外内存使用
   - 学习高性能编程

3. Kafka
   - 学习GC调优
   - 学习高吞吐系统设计

4. Redis
   - 学习内存管理
   - 学习性能优化
```

---

## 📊 性能测试资源

### 本学习计划中的测试框架
```
PERFORMANCE_TEST_FRAMEWORK.md
- JMH框架
- 压力测试框架
- 内存测试框架
- 并发测试框架
```

### 开源测试工具
```
1. JMH (Java Microbenchmark Harness)
   - 官方性能测试框架
   - 下载：https://github.com/openjdk/jmh

2. Apache JMeter
   - 压力测试工具
   - 下载：https://jmeter.apache.org/

3. Gatling
   - 高性能压力测试工具
   - 下载：https://gatling.io/

4. Locust
   - Python压力测试工具
   - 下载：https://locust.io/
```

---

## 🎓 在线学习资源

### 视频教程
```
1. 尚硅谷JVM教程
   - B站视频
   - 讲解详细

2. 黑马程序员JVM教程
   - B站视频
   - 实战性强

3. 极客时间《深入浅出Java虚拟机》
   - 付费课程
   - 讲解深入
```

### 博客和文章
```
1. 美团技术博客
   - JVM调优案例
   - 实战经验

2. 阿里巴巴Java技术博客
   - JVM原理
   - 性能优化

3. 掘金社区
   - JVM相关文章
   - 社区讨论

4. 知乎
   - JVM问答
   - 经验分享
```

### 技术社区
```
1. Stack Overflow
   - 英文问答社区
   - 问题解答

2. GitHub
   - 开源项目
   - 代码参考

3. 掘金
   - 中文技术社区
   - 文章分享

4. 牛客网
   - 面试题库
   - 技术讨论
```

---

## 🔗 相关链接

### 官方网站
```
Java官网：https://www.java.com/
OpenJDK：https://openjdk.java.net/
Oracle JDK：https://www.oracle.com/java/
```

### 工具下载
```
VisualVM：https://visualvm.github.io/
Arthas：https://arthas.aliyun.com/
MAT：https://www.eclipse.org/mat/
GCViewer：https://github.com/chewiebug/GCViewer
```

### 在线工具
```
GCEasy：https://gceasy.io/
Compiler Explorer：https://godbolt.org/
```

---

## 📝 学习建议

### 推荐学习顺序
```
1. 阅读本学习计划的详细笔记
2. 运行代码示例
3. 使用诊断工具
4. 分析真实案例
5. 进行性能测试
6. 在项目中应用
```

### 推荐学习方式
```
1. 理论学习（50%）
   - 阅读详细笔记
   - 理解核心概念

2. 实践学习（30%）
   - 运行代码示例
   - 使用诊断工具

3. 案例学习（20%）
   - 学习调优案例
   - 分析问题诊断
```

### 推荐学习时间
```
快速入门：2-4周
深入学习：8-12周
系统学习：18-27周
```

---

## 🎯 学习目标

### 初级目标（1-2周）
```
- 理解JVM基本概念
- 理解内存结构
- 理解对象生命周期
```

### 中级目标（3-8周）
```
- 理解垃圾回收机制
- 理解内存泄漏诊断
- 能够使用诊断工具
```

### 高级目标（9-27周）
```
- 掌握性能调优方法
- 能够解决实际问题
- 成为JVM专家
```

---

**最后更新**：2025-10-22
