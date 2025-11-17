# 📊 堆转储分析完整指南

## 🎯 什么是堆转储？

**堆转储（Heap Dump）**是JVM在某个时刻的内存快照，包含：
- 所有对象及其属性
- 对象之间的引用关系
- 对象占用的内存大小
- 对象的GC根引用

**文件格式**：`.bin` 或 `.hprof`

---

## 📝 第1步：生成堆转储

### 方法1：使用jmap（推荐）

```bash
# 生成堆转储（只包含存活对象）
jmap -dump:live,format=b,file=heap.bin <pid>

# 生成堆转储（包含所有对象）
jmap -dump:format=b,file=heap.bin <pid>

# 查看堆中对象统计
jmap -histo:live <pid>

# 查看堆配置
jmap -heap <pid>
```

**参数说明**：
- `live`：只转储存活对象（推荐）
- `format=b`：二进制格式
- `file=heap.bin`：输出文件名
- `<pid>`：Java进程ID

### 方法2：使用VisualVM

```
1. 启动VisualVM
   jvisualvm

2. 连接到Java进程
   右键 → 连接

3. 生成堆转储
   右键进程 → 堆转储

4. 自动打开分析
```

### 方法3：使用Arthas

```bash
# 启动Arthas
java -jar arthas-boot.jar

# 生成堆转储
arthas> dump

# 查看对象数量
arthas> vmtool --action getInstances --className java.util.HashMap
```

### 方法4：应用崩溃时自动生成

```bash
# 在JVM参数中添加
-XX:+HeapDumpOnOutOfMemoryError
-XX:HeapDumpPath=/path/to/dump

# 当OOM时自动生成堆转储
```

---

## 🔍 第2步：分析堆转储（使用MAT）

### 2.1 安装MAT

```bash
# 下载
https://www.eclipse.org/mat/

# 解压后直接运行
./MemoryAnalyzer
```

### 2.2 打开堆转储

```
1. 启动MAT
2. File → Open Heap Dump
3. 选择heap.bin文件
4. 等待分析完成（可能需要几分钟）
```

### 2.3 关键视图详解

#### 📊 Dominator Tree（支配树）
**用途**：找到占用内存最多的对象

```
显示内容：
- 对象类型
- 占用内存大小
- 对象数量
- 百分比

操作：
1. 打开Dominator Tree
2. 按内存大小排序
3. 找到占用最多的对象
4. 右键 → Show in Dominator Tree
```

**注意**：
- ✅ 优先查看占用内存最多的对象
- ✅ 关注集合类（HashMap、ArrayList等）
- ✅ 关注自定义类

#### 🔗 Outgoing References（出站引用）
**用途**：查看对象引用了什么

```
操作：
1. 选择对象
2. 右键 → Outgoing References
3. 查看该对象引用的其他对象
```

**用途**：
- 理解对象的依赖关系
- 找到引用链

#### 🔙 Incoming References（入站引用）
**用途**：查看什么引用了这个对象

```
操作：
1. 选择对象
2. 右键 → Incoming References
3. 查看引用该对象的其他对象
```

**用途**：
- 找到GC根
- 理解为什么对象无法被回收

#### 📈 Histogram（直方图）
**用途**：查看所有对象的统计信息

```
显示内容：
- 类名
- 对象数量
- 占用内存大小
- 百分比

操作：
1. 打开Histogram
2. 按内存大小排序
3. 找到占用最多的类
```

---

## 🎯 第3步：分析引用链

### 3.1 找到泄漏对象

```
步骤1：打开Dominator Tree
步骤2：找到占用内存最多的对象
步骤3：记下对象类型和大小
```

### 3.2 分析引用链

```
步骤1：选择泄漏对象
步骤2：右键 → Path to GC Roots
步骤3：查看引用链
步骤4：找到GC根
```

**引用链示例**：
```
HashMap (8GB)
  ↓ (引用)
ArrayList (8GB)
  ↓ (引用)
CacheManager (static)
  ↓ (引用)
GC Root (static field)
```

### 3.3 理解引用链

```
GC Root
  ↓
static field (静态字段)
  ↓
CacheManager instance
  ↓
HashMap instance
  ↓
Entry[] array
  ↓
Entry objects
  ↓
Key/Value objects
```

**关键点**：
- ✅ 找到GC Root
- ✅ 理解引用链
- ✅ 找到泄漏原因

---

## ⚠️ 第4步：注意事项

### 4.1 生成堆转储时的注意事项

```
❌ 不要做：
- 在生产环境高峰期生成
- 生成多个大堆转储
- 忘记删除堆转储文件

✅ 应该做：
- 在低峰期生成
- 生成一个堆转储即可
- 分析后及时删除
- 记录生成时间
```

### 4.2 分析堆转储时的注意事项

```
❌ 常见错误：
- 只看占用内存最多的对象
- 忽视引用链
- 不理解GC根
- 混淆对象大小和引用大小

✅ 正确做法：
- 分析引用链
- 找到GC根
- 理解为什么无法回收
- 区分Shallow Size和Retained Size
```

### 4.3 内存大小的理解

```
Shallow Size（浅大小）：
- 对象本身占用的内存
- 不包括引用的对象

Retained Size（深大小）：
- 对象及其引用的所有对象占用的内存
- 如果删除该对象，能释放的内存

示例：
HashMap (Shallow: 100KB, Retained: 8GB)
- HashMap本身只占100KB
- 但引用的所有对象占8GB
- 删除HashMap可以释放8GB
```

---

## 🔧 第5步：调试技巧

### 5.1 快速定位泄漏对象

```
方法1：按内存大小排序
1. 打开Dominator Tree
2. 按Retained Size排序
3. 找到占用最多的对象

方法2：按对象数量排序
1. 打开Histogram
2. 按对象数量排序
3. 找到数量最多的对象

方法3：按类名搜索
1. 打开Histogram
2. 搜索特定类名
3. 查看该类的对象数量和大小
```

### 5.2 分析引用链的技巧

```
技巧1：使用Path to GC Roots
1. 选择对象
2. 右键 → Path to GC Roots
3. 自动显示引用链

技巧2：手动追踪引用
1. 选择对象
2. 右键 → Incoming References
3. 逐级查看引用者

技巧3：使用OQL查询
1. 打开OQL Editor
2. 编写查询语句
3. 查找特定对象
```

### 5.3 OQL查询示例

```sql
-- 查找所有HashMap对象
SELECT * FROM java.util.HashMap

-- 查找大小超过1MB的对象
SELECT * FROM java.lang.Object WHERE (this.@retainedHeapSize > 1000000)

-- 查找特定类的对象
SELECT * FROM com.example.CacheManager

-- 查找引用了特定对象的所有对象
SELECT * FROM java.lang.Object WHERE (this.@referenceList.contains(obj))
```

---

## 📋 第6步：常见问题诊断

### 问题1：HashMap占用大量内存

```
症状：
- Dominator Tree中HashMap占用8GB
- 对象数量：1000万+

诊断：
1. 打开Dominator Tree
2. 找到HashMap
3. 右键 → Incoming References
4. 查看谁引用了HashMap

原因：
- 缓存没有过期机制
- 集合不断增加

修复：
- 使用Guava Cache
- 定期清理集合
- 使用WeakHashMap
```

### 问题2：ArrayList占用大量内存

```
症状：
- Dominator Tree中ArrayList占用5GB
- 对象数量：500万+

诊断：
1. 打开Dominator Tree
2. 找到ArrayList
3. 查看数组元素
4. 分析元素类型

原因：
- 列表不断添加元素
- 从不删除元素

修复：
- 定期清理列表
- 使用LinkedList
- 使用Queue
```

### 问题3：自定义对象占用大量内存

```
症状：
- Dominator Tree中自定义类占用3GB
- 对象数量：100万+

诊断：
1. 打开Dominator Tree
2. 找到自定义类
3. 右键 → Incoming References
4. 查看引用链

原因：
- 对象被静态变量引用
- 对象被监听器引用
- 对象被线程引用

修复：
- 避免静态变量
- 实现unregister
- 关闭线程
```

---

## 🚀 完整分析流程

### 步骤1：生成堆转储
```bash
jmap -dump:live,format=b,file=heap.bin <pid>
```

### 步骤2：打开MAT
```bash
./MemoryAnalyzer
File → Open Heap Dump → heap.bin
```

### 步骤3：查看Dominator Tree
```
1. 打开Dominator Tree
2. 按Retained Size排序
3. 找到占用最多的对象
```

### 步骤4：分析引用链
```
1. 选择泄漏对象
2. 右键 → Path to GC Roots
3. 查看完整引用链
```

### 步骤5：定位泄漏代码
```
1. 根据引用链找到GC根
2. 查看GC根的类型
3. 定位代码位置
```

### 步骤6：修复问题
```
1. 根据泄漏原因选择修复方案
2. 修改代码
3. 重新测试
```

### 步骤7：验证修复
```bash
# 重新生成堆转储
jmap -dump:live,format=b,file=heap2.bin <pid>

# 对比两个堆转储
# 验证内存占用是否减少
```

---

## 📊 分析报告模板

```
堆转储分析报告
================

1. 基本信息
   - 生成时间：2025-10-22 10:00:00
   - 堆大小：8GB
   - 对象数量：1000万+

2. 主要问题
   - HashMap占用8GB（占比100%）
   - 对象数量：1000万+

3. 引用链
   GC Root (static field)
     ↓
   CacheManager.cache (HashMap)
     ↓
   Entry[] array
     ↓
   Entry objects

4. 根本原因
   - 缓存没有过期机制
   - HashMap不断增加

5. 修复方案
   - 使用Guava Cache
   - 设置过期时间

6. 预期效果
   - 内存占用：8GB → 2GB
   - 对象数量：1000万+ → 10000
```

---

**最后更新**：2025-10-22

