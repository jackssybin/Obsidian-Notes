# 🛠️ 堆转储分析调试技巧

## 🎯 快速诊断技巧

### 技巧1：快速找到泄漏对象

**问题**：堆转储很大，如何快速找到泄漏对象？

**解决方案**：
```
步骤1：打开Dominator Tree
步骤2：按Retained Size排序（从大到小）
步骤3：查看前10个对象
步骤4：通常泄漏对象就在前3个中

原理：
- 泄漏对象占用内存最多
- 所以会排在最前面
```

### 技巧2：快速分析引用链

**问题**：引用链很长，如何快速理解？

**解决方案**：
```
步骤1：选择泄漏对象
步骤2：右键 → Path to GC Roots
步骤3：MAT自动显示最短路径
步骤4：沿着路径逐级查看

关键点：
- 找到GC Root
- 理解Root的类型
- 理解每一级的引用关系
```

### 技巧3：快速定位源代码

**问题**：知道是HashMap泄漏，但不知道在哪里创建的？

**解决方案**：
```
步骤1：在Dominator Tree中找到HashMap
步骤2：右键 → Incoming References
步骤3：查看谁引用了HashMap
步骤4：通常是static字段或某个对象
步骤5：根据字段名定位源代码

示例：
CacheManager.cache → 打开CacheManager.java
UserService.listeners → 打开UserService.java
```

---

## 🔍 深度分析技巧

### 技巧4：使用OQL查询

**什么是OQL？**
- Object Query Language
- 用于查询堆转储中的对象
- 类似SQL语法

**常用查询**：

```sql
-- 查找所有HashMap对象
SELECT * FROM java.util.HashMap

-- 查找大小超过1MB的对象
SELECT * FROM java.lang.Object WHERE (this.@retainedHeapSize > 1000000)

-- 查找特定类的所有对象
SELECT * FROM com.example.CacheManager

-- 查找所有String对象
SELECT * FROM java.lang.String

-- 查找引用了特定对象的所有对象
SELECT * FROM java.lang.Object WHERE (this.@referenceList.contains(obj))

-- 查找所有ArrayList对象
SELECT * FROM java.util.ArrayList

-- 查找大小超过100MB的对象
SELECT * FROM java.lang.Object WHERE (this.@retainedHeapSize > 100000000)
```

**使用步骤**：
```
1. 打开OQL Editor
   Window → Show View → OQL Editor

2. 编写查询语句
   SELECT * FROM java.util.HashMap

3. 点击Execute
   Ctrl+Enter

4. 查看结果
```

### 技巧5：分析对象大小

**理解Shallow Size和Retained Size**：

```
Shallow Size（浅大小）：
- 对象本身占用的内存
- 不包括引用的对象
- 例如：HashMap本身只占100KB

Retained Size（深大小）：
- 对象及其引用的所有对象占用的内存
- 如果删除该对象，能释放的内存
- 例如：HashMap及其引用的所有对象占8GB

关键区别：
- Shallow Size：对象本身
- Retained Size：对象及其依赖

应用：
- 找泄漏对象：看Retained Size
- 理解对象大小：看Shallow Size
```

### 技巧6：分析集合类

**问题**：HashMap占用8GB，但我不知道里面有什么？

**解决方案**：
```
步骤1：在Dominator Tree中找到HashMap
步骤2：右键 → Show in Histogram
步骤3：查看HashMap中的元素类型
步骤4：分析元素占用的内存

示例：
HashMap (8GB)
  ├─ HashMap$Node[] (7.9GB)
  │  ├─ HashMap$Node (7.8GB)
  │  │  ├─ Key: String (0.1GB)
  │  │  └─ Value: Data (7.7GB)
  │  └─ ...
  └─ ...
```

---

## ⚠️ 常见问题诊断

### 问题1：HashMap占用大量内存

**症状**：
```
- Dominator Tree中HashMap占用8GB
- 对象数量：1000万+
- 应用响应时间：3000ms+
```

**诊断步骤**：
```
1. 打开Dominator Tree
2. 找到HashMap
3. 右键 → Incoming References
4. 查看谁引用了HashMap
5. 通常是static字段或某个对象

原因分析：
- 缓存没有过期机制
- 集合不断增加
- 对象无法被GC回收
```

**修复方案**：
```java
// ❌ 错误
static Map<String, Data> cache = new HashMap<>();

// ✅ 正确
Cache<String, Data> cache = CacheBuilder.newBuilder()
    .maximumSize(10000)
    .expireAfterWrite(1, TimeUnit.HOURS)
    .build();
```

### 问题2：ArrayList占用大量内存

**症状**：
```
- Dominator Tree中ArrayList占用5GB
- 对象数量：500万+
```

**诊断步骤**：
```
1. 打开Dominator Tree
2. 找到ArrayList
3. 查看数组元素
4. 分析元素类型和数量

原因分析：
- 列表不断添加元素
- 从不删除元素
- 对象无法被GC回收
```

**修复方案**：
```java
// ❌ 错误
static List<Object> list = new ArrayList<>();
list.add(obj);  // 不断添加

// ✅ 正确
List<Object> list = new ArrayList<>();
if (list.size() > MAX_SIZE) {
    list.clear();
}
```

### 问题3：自定义对象占用大量内存

**症状**：
```
- Dominator Tree中自定义类占用3GB
- 对象数量：100万+
```

**诊断步骤**：
```
1. 打开Dominator Tree
2. 找到自定义类
3. 右键 → Incoming References
4. 查看引用链
5. 找到GC Root

原因分析：
- 对象被static字段引用
- 对象被监听器引用
- 对象被线程引用
```

**修复方案**：
```java
// ❌ 错误
static List<Object> list = new ArrayList<>();

// ✅ 正确
private List<Object> list = new ArrayList<>();
```

### 问题4：String占用大量内存

**症状**：
```
- Dominator Tree中String占用2GB
- 对象数量：1000万+
```

**诊断步骤**：
```
1. 打开Histogram
2. 找到String
3. 查看String的内容
4. 分析是否有重复的String

原因分析：
- 字符串常量池溢出
- 大量重复字符串
- 字符串没有被回收
```

**修复方案**：
```java
// ❌ 错误
String str = new String("key_" + i);  // 创建新String

// ✅ 正确
String str = "key_" + i;  // 使用字符串常量
```

---

## 🎯 分析技巧总结

### 快速分析流程

```
1. 生成堆转储
   jmap -dump:live,format=b,file=heap.bin <pid>

2. 打开MAT
   ./MemoryAnalyzer

3. 打开Dominator Tree
   按Retained Size排序

4. 找到占用最多的对象
   通常就是泄漏对象

5. 分析引用链
   右键 → Path to GC Roots

6. 定位源代码
   根据GC Root定位

7. 修复问题
   根据泄漏原因修复

8. 验证修复
   重新生成堆转储对比
```

### 关键指标

```
Retained Size > 100MB：
- 可能存在内存泄漏
- 需要进一步分析

对象数量 > 100万：
- 可能存在内存泄漏
- 需要检查是否有过期机制

Shallow Size << Retained Size：
- 对象本身很小
- 但引用的对象很大
- 需要分析引用的对象
```

### 常用工具

```
MAT：
- 最强大的堆转储分析工具
- 功能完整
- 支持OQL查询

VisualVM：
- 官方可视化工具
- 功能简单
- 易于使用

Arthas：
- 在线诊断工具
- 无需生成堆转储
- 实时分析
```

---

## 📋 分析检查清单

- [ ] 确认问题症状
- [ ] 生成堆转储
- [ ] 打开MAT
- [ ] 查看Dominator Tree
- [ ] 找到占用最多的对象
- [ ] 分析引用链
- [ ] 找到GC Root
- [ ] 定位源代码
- [ ] 确定泄漏原因
- [ ] 选择修复方案
- [ ] 修改代码
- [ ] 重新生成堆转储
- [ ] 对比修复效果
- [ ] 验证内存稳定

---

**最后更新**：2025-10-22
