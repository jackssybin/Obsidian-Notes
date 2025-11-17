# 第五阶段：监控和诊断工具 - 详细学习笔记

## 📚 学习笔记概览

本文档是第五阶段（2周）的详细学习笔记，包含：
- 命令行工具详解
- 可视化工具详解
- 监控系统详解
- 学习检查清单

---

## 5.1 命令行工具详解

### jps - Java进程查看工具

```
功能：查看Java进程

基本用法：
jps [options] [hostid]

常用选项：
-l：显示完整的类名
-v：显示JVM参数
-m：显示main方法参数

示例：
jps -l -v
// 输出：
// 12345 com.example.Application -Xms2g -Xmx2g -XX:+UseG1GC
```

### jstat - GC统计工具

```
功能：查看GC统计信息

基本用法：
jstat -gc -h10 <pid> <interval> [count]

常用选项：
-gc：显示GC统计
-gccause：显示GC原因
-gcutil：显示GC使用率
-gcnew：显示新生代GC
-gcold：显示老年代GC

示例：
jstat -gc -h10 12345 1000 10
// 每秒输出一次，共10次

输出解析：
S0C：Survivor0容量
S1C：Survivor1容量
S0U：Survivor0使用量
S1U：Survivor1使用量
EC：Eden容量
EU：Eden使用量
OC：老年代容量
OU：老年代使用量
MC：元空间容量
MU：元空间使用量
CCSC：压缩类空间容量
CCSU：压缩类空间使用量
YGC：Young GC次数
YGCT：Young GC总时间
FGC：Full GC次数
FGCT：Full GC总时间
GCT：GC总时间
```

### jmap - 堆转储工具

```
功能：生成堆转储文件

基本用法：
jmap -dump:live,format=b,file=<filename> <pid>

常用选项：
-dump：生成堆转储
-heap：显示堆信息
-histo：显示对象直方图
-finalizerinfo：显示待回收对象

示例：
jmap -dump:live,format=b,file=heap.bin 12345
jmap -heap 12345
jmap -histo 12345

输出解析：
num：对象编号
#instances：对象数量
#bytes：对象占用字节数
class name：类名
```

### jhat - 堆分析工具

```
功能：分析堆转储文件

基本用法：
jhat -J-Xmx1g heap.bin

访问：
http://localhost:7000

功能：
- 查看对象信息
- 查看引用关系
- 查询对象
```

### jstack - 线程堆栈工具

```
功能：查看线程堆栈

基本用法：
jstack <pid> > threads.txt

输出解析：
- 线程名称
- 线程状态
- 堆栈信息
- 锁信息

常见线程状态：
RUNNABLE：运行中
WAITING：等待
TIMED_WAITING：超时等待
BLOCKED：阻塞
NEW：新建
TERMINATED：终止
```

### jinfo - JVM参数查看工具

```
功能：查看和修改JVM参数

基本用法：
jinfo <pid>
jinfo -flag <name> <pid>
jinfo -flag <name>=<value> <pid>

示例：
jinfo 12345
jinfo -flag MaxHeapSize 12345
jinfo -flag MaxHeapSize=4g 12345
```

### 学习检查清单

- [ ] 理解jps的用法
- [ ] 理解jstat的输出
- [ ] 能够生成堆转储
- [ ] 能够分析堆转储
- [ ] 能够查看线程堆栈
- [ ] 能够查看JVM参数

---

## 5.2 可视化工具详解

### VisualVM

```
功能：综合监控工具

安装：
1. 下载VisualVM
2. 解压到本地
3. 运行bin/visualvm

功能：
- 监控JVM进程
- 查看堆内存使用
- 查看GC情况
- 查看线程信息
- 生成堆转储
- 分析堆转储
- 性能分析

使用步骤：
1. 启动VisualVM
2. 选择要监控的进程
3. 查看各种监控信息
4. 生成堆转储
5. 分析堆转储
```

### JConsole

```
功能：基础监控工具

启动：
jconsole

功能：
- 监控JVM进程
- 查看堆内存使用
- 查看GC情况
- 查看线程信息
- 执行GC

使用步骤：
1. 启动JConsole
2. 选择要监控的进程
3. 查看各种监控信息
```

### Arthas

```
功能：阿里诊断工具

安装：
curl -O https://arthas.aliyun.com/arthas-boot.jar
java -jar arthas-boot.jar

常用命令：
dashboard：显示仪表板
jad：反编译类
watch：监控方法
trace：追踪方法调用
tt：时间隧道
vmtool：虚拟机工具

示例：
dashboard
jad com.example.OrderService
watch com.example.OrderService createOrder '{params, returnObj}' -x 3
trace com.example.OrderService createOrder
```

### 学习检查清单

- [ ] 理解VisualVM的功能
- [ ] 能够使用VisualVM监控应用
- [ ] 理解JConsole的功能
- [ ] 能够使用JConsole监控应用
- [ ] 理解Arthas的功能
- [ ] 能够使用Arthas诊断问题

---

## 5.3 监控系统详解

### Prometheus + Grafana

```
功能：时间序列数据库 + 可视化

架构：
应用 → Prometheus → Grafana

安装：
1. 下载Prometheus
2. 下载Grafana
3. 配置Prometheus
4. 启动Prometheus和Grafana

配置示例：
global:
  scrape_interval: 15s

scrape_configs:
  - job_name: 'jvm'
    static_configs:
      - targets: ['localhost:9090']

使用步骤：
1. 启动Prometheus
2. 启动Grafana
3. 配置数据源
4. 创建仪表板
5. 查看监控数据
```

### ELK Stack

```
功能：日志分析系统

架构：
应用 → Logstash → Elasticsearch → Kibana

安装：
1. 下载Elasticsearch
2. 下载Logstash
3. 下载Kibana
4. 配置Logstash
5. 启动各组件

配置示例：
input {
  file {
    path => "/var/log/app.log"
  }
}

filter {
  grok {
    match => { "message" => "%{TIMESTAMP_ISO8601:timestamp} %{LOGLEVEL:level} %{DATA:logger} %{GREEDYDATA:message}" }
  }
}

output {
  elasticsearch {
    hosts => ["localhost:9200"]
  }
}

使用步骤：
1. 启动Elasticsearch
2. 启动Logstash
3. 启动Kibana
4. 查看日志
5. 分析日志
```

### 学习检查清单

- [ ] 理解Prometheus的功能
- [ ] 能够配置Prometheus
- [ ] 理解Grafana的功能
- [ ] 能够创建Grafana仪表板
- [ ] 理解ELK Stack的功能
- [ ] 能够配置ELK Stack

---

## 5.4 诊断工具详解

### GCViewer

```
功能：GC日志分析工具

下载：
https://github.com/chewiebug/GCViewer

使用：
java -jar gcviewer.jar gc.log

功能：
- 显示GC日志
- 分析GC趋势
- 计算GC统计
- 导出报告
```

### GCEasy

```
功能：在线GC分析工具

访问：
https://gceasy.io

使用：
1. 上传GC日志
2. 等待分析
3. 查看分析结果

功能：
- 分析GC趋势
- 计算GC统计
- 提供优化建议
```

### MAT（Memory Analyzer Tool）

```
功能：内存分析工具

下载：
https://www.eclipse.org/mat/

使用：
1. 启动MAT
2. 打开堆转储文件
3. 分析内存使用

功能：
- 查看对象信息
- 查看引用关系
- 分析内存泄漏
- 导出报告
```

### 学习检查清单

- [ ] 理解GCViewer的功能
- [ ] 能够使用GCViewer分析GC日志
- [ ] 理解GCEasy的功能
- [ ] 能够使用GCEasy分析GC日志
- [ ] 理解MAT的功能
- [ ] 能够使用MAT分析堆转储

---

## 学习总结

### 核心要点
1. 命令行工具用于快速诊断
2. 可视化工具用于实时监控
3. 监控系统用于长期监控
4. 诊断工具用于深入分析

### 下一步学习
- 学习性能调优
- 学习高级主题
- 学习综合项目

### 推荐练习
1. 使用jstat监控GC
2. 使用VisualVM监控应用
3. 使用Arthas诊断问题
4. 使用GCViewer分析GC日志
5. 使用MAT分析堆转储

