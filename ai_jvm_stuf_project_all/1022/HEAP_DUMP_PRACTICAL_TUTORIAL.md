# 🎓 堆转储分析实践教程

## 📚 完整案例：分析缓存内存泄漏

### 场景描述

```
应用症状：
- 堆内存：2GB → 8GB（24小时）
- 应用响应时间：100ms → 3000ms+
- Full GC频率：1次/小时 → 1次/分钟
- 最终导致应用崩溃

问题代码：
public class CacheManager {
    private static Map<String, Data> cache = new HashMap<>();
    
    public void put(String key, Data data) {
        cache.put(key, data);  // 不断增加，从不删除
    }
}
```

---

## 🔧 第1步：生成堆转储

### 1.1 查找Java进程

```bash
# 查看所有Java进程
jps -l

# 输出示例：
# 12345 com.example.Application
# 12346 org.apache.catalina.startup.Bootstrap
```

### 1.2 生成堆转储

```bash
# 生成堆转储（只包含存活对象）
jmap -dump:live,format=b,file=heap.bin 12345

# 输出：
# Dumping heap to /path/to/heap.bin ...
# Heap dump file created [8589934592 bytes in 45.2 secs]
```

**说明**：
- 文件大小：8.5GB（与堆大小相同）
- 生成时间：45秒（可能很长）
- 期间应用会暂停

### 1.3 查看堆中对象统计

```bash
# 查看对象直方图
jmap -histo:live 12345

# 输出示例：
# num     #instances         #bytes  class name
# 1:       10000000      8000000000  java.util.HashMap$Node
# 2:        5000000      2000000000  com.example.Data
# 3:        1000000       100000000  java.lang.String
```

**分析**：
- HashMap$Node占用8GB（最多）
- Data对象占用2GB
- 这表明HashMap中存储了大量对象

---

## 📊 第2步：打开MAT分析

### 2.1 启动MAT

```bash
# 下载MAT
# https://www.eclipse.org/mat/

# 解压后运行
./MemoryAnalyzer

# 或在Eclipse中安装MAT插件
```

### 2.2 打开堆转储

```
操作步骤：
1. 启动MAT
2. File → Open Heap Dump
3. 选择heap.bin文件
4. 等待分析完成（可能需要5-10分钟）
5. 自动打开Overview页面
```

### 2.3 查看Overview页面

```
显示内容：
- 堆大小：8GB
- 对象数量：1000万+
- 类数量：5000+
- 可疑内存泄漏：1个

建议：
- 点击"Suspected Leaks"查看可疑泄漏
```

---

## 🔍 第3步：分析Dominator Tree

### 3.1 打开Dominator Tree

```
操作步骤：
1. 点击"Dominator Tree"标签
2. 等待生成树形结构
3. 按Retained Size排序
```

### 3.2 查看占用内存最多的对象

```
显示结果：
1. java.util.HashMap$Node[]  8.0GB (100%)
   ├─ java.util.HashMap$Node  7.9GB (99%)
   │  ├─ com.example.Data  7.8GB (98%)
   │  └─ java.lang.String  0.1GB (1%)
   └─ ...

分析：
- HashMap$Node占用8GB
- 这是HashMap的内部数组
- 存储了大量的键值对
```

### 3.3 选择HashMap进行分析

```
操作步骤：
1. 在Dominator Tree中找到HashMap
2. 右键 → Incoming References
3. 查看谁引用了HashMap
```

---

## 🔗 第4步：分析引用链

### 4.1 查看Incoming References

```
显示结果：
CacheManager.cache (static field)
  ↓
HashMap instance
  ↓
HashMap$Node[] array
  ↓
HashMap$Node objects
  ↓
Data objects
```

### 4.2 使用Path to GC Roots

```
操作步骤：
1. 选择HashMap对象
2. 右键 → Path to GC Roots
3. 查看完整引用链

显示结果：
GC Root (static field)
  ↓ (引用)
CacheManager.cache
  ↓ (引用)
HashMap instance
  ↓ (引用)
HashMap$Node[] array
  ↓ (引用)
HashMap$Node objects
```

### 4.3 理解引用链

```
关键点：
1. GC Root是static field
   - 这意味着HashMap永远不会被GC回收
   - 因为static字段是GC Root

2. HashMap不断增加
   - put()方法不断添加元素
   - 没有remove()方法

3. 对象无法被回收
   - HashMap引用了所有Data对象
   - Data对象无法被GC回收
```

---

## 🎯 第5步：定位泄漏代码

### 5.1 分析GC Root

```
GC Root类型：
- static field：静态字段
- 线程栈：线程局部变量
- JNI引用：本地方法引用

本案例：
- 类型：static field
- 字段名：CacheManager.cache
- 字段类型：HashMap
```

### 5.2 查看源代码

```java
// 泄漏代码
public class CacheManager {
    private static Map<String, Data> cache = new HashMap<>();
    //     ↑
    //     这是GC Root
    
    public void put(String key, Data data) {
        cache.put(key, data);  // 不断增加
    }
    
    // 没有remove()方法！
}
```

### 5.3 确定泄漏原因

```
原因分析：
1. cache是static字段
   - 永远不会被GC回收
   - 是GC Root

2. HashMap不断增加
   - put()方法不断添加元素
   - 没有过期机制

3. 对象无法被回收
   - HashMap引用了所有对象
   - 对象无法被GC回收

结论：
- 这是一个集合类内存泄漏
- 原因：缓存没有过期机制
```

---

## 🔧 第6步：修复问题

### 6.1 修复代码

```java
// ✅ 修复方案1：使用Guava Cache
import com.google.common.cache.*;

public class CacheManager {
    private Cache<String, Data> cache = CacheBuilder.newBuilder()
        .maximumSize(10000)
        .expireAfterWrite(1, TimeUnit.HOURS)
        .build();
    
    public void put(String key, Data data) {
        cache.put(key, data);
    }
}

// ✅ 修复方案2：使用LinkedHashMap实现LRU
public class CacheManager {
    private Map<String, Data> cache = new LinkedHashMap<String, Data>(16, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry eldest) {
            return size() > 10000;
        }
    };
}

// ✅ 修复方案3：定期清理
public class CacheManager {
    private static Map<String, Data> cache = new HashMap<>();
    
    public void cleanup() {
        if (cache.size() > 10000) {
            cache.clear();
        }
    }
}
```

---

## ✅ 第7步：验证修复

### 7.1 重新生成堆转储

```bash
# 修复代码后，重新生成堆转储
jmap -dump:live,format=b,file=heap2.bin 12345
```

### 7.2 对比两个堆转储

```
修复前：
- 堆大小：8GB
- HashMap占用：8GB
- 对象数量：1000万+

修复后：
- 堆大小：2GB
- HashMap占用：100MB
- 对象数量：10000

改进：
- 内存占用：8GB → 2GB（75% ↓）
- 对象数量：1000万+ → 10000（99.9% ↓）
```

### 7.3 使用MAT对比

```
操作步骤：
1. 打开heap2.bin
2. 打开Dominator Tree
3. 对比HashMap占用的内存
4. 验证修复效果
```

---

## 📋 分析检查清单

### 生成堆转储前
- [ ] 确认Java进程ID
- [ ] 确认有足够的磁盘空间
- [ ] 选择低峰期生成
- [ ] 记录生成时间

### 分析堆转储时
- [ ] 打开Dominator Tree
- [ ] 按Retained Size排序
- [ ] 找到占用最多的对象
- [ ] 分析引用链
- [ ] 找到GC Root
- [ ] 定位源代码

### 修复问题后
- [ ] 修改代码
- [ ] 重新编译
- [ ] 重新部署
- [ ] 重新生成堆转储
- [ ] 对比修复效果
- [ ] 验证内存稳定

---

## 🚀 快速参考

### 常用命令

```bash
# 查看Java进程
jps -l

# 生成堆转储
jmap -dump:live,format=b,file=heap.bin <pid>

# 查看对象统计
jmap -histo:live <pid>

# 查看堆配置
jmap -heap <pid>

# 启动MAT
./MemoryAnalyzer
```

### MAT快捷键

```
Ctrl+H：打开Histogram
Ctrl+D：打开Dominator Tree
Ctrl+Q：打开OQL Editor
右键 → Incoming References：查看入站引用
右键 → Outgoing References：查看出站引用
右键 → Path to GC Roots：查看GC根路径
```

### 常见问题

```
Q: 堆转储文件太大怎么办？
A: 使用live选项只转储存活对象
   jmap -dump:live,format=b,file=heap.bin <pid>

Q: MAT打开堆转储很慢怎么办？
A: 增加MAT的内存
   编辑MemoryAnalyzer.ini
   -Xmx4g

Q: 如何快速找到泄漏对象？
A: 1. 打开Dominator Tree
   2. 按Retained Size排序
   3. 找到占用最多的对象
```

---

**最后更新**：2025-10-22

