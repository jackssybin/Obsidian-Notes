# 第七阶段：高级主题 - 详细学习笔记

## 📚 学习笔记概览

本文档是第七阶段（2-3周）的详细学习笔记，包含：
- 类加载机制深度解析
- 字节码和JIT编译
- 并发优化
- 学习检查清单

---

## 7.1 类加载机制深度解析

### 类加载过程

#### 1. 加载（Loading）
```
过程：
1. 通过类的全限定名获取类的二进制字节流
2. 将字节流代表的静态存储结构转化为方法区的运行时数据结构
3. 在内存中生成一个代表这个类的java.lang.Class对象

类加载器：
- Bootstrap ClassLoader：加载JDK核心类
- Extension ClassLoader：加载扩展类
- Application ClassLoader：加载应用类
- 自定义ClassLoader：加载自定义类
```

#### 2. 链接（Linking）
```
包含三个步骤：

1. 验证（Verification）
   - 验证字节码的合法性
   - 检查是否符合JVM规范

2. 准备（Preparation）
   - 为类变量分配内存
   - 初始化为默认值

3. 解析（Resolution）
   - 将符号引用转换为直接引用
   - 解析类、字段、方法等
```

#### 3. 初始化（Initialization）
```
过程：
1. 执行类变量的赋值语句
2. 执行静态初始化块

触发条件：
- 创建类的实例
- 访问类的静态变量
- 调用类的静态方法
- 反射调用
- 初始化子类
```

### 类加载器

#### 双亲委派模型
```
工作流程：
1. 当ClassLoader加载一个类时
2. 首先委派给父ClassLoader加载
3. 如果父ClassLoader无法加载
4. 才由自己加载

优势：
- 避免类的重复加载
- 保证核心类的安全性
- 实现类的隔离
```

#### 自定义ClassLoader
```
场景：
- 加载非标准位置的类
- 实现类的热更新
- 实现类的隔离

实现：
public class CustomClassLoader extends ClassLoader {
    @Override
    protected Class<?> findClass(String name) throws ClassNotFoundException {
        // 从自定义位置加载类
        byte[] classData = loadClassData(name);
        return defineClass(name, classData, 0, classData.length);
    }
}
```

### 学习检查清单

- [ ] 理解类加载的三个阶段
- [ ] 理解类加载器的层次结构
- [ ] 理解双亲委派模型
- [ ] 能够实现自定义ClassLoader
- [ ] 理解类加载的性能影响

---

## 7.2 字节码和JIT编译

### 字节码指令

#### 常见指令
```
加载指令：
- aload：加载对象引用
- iload：加载整数
- lload：加载长整数
- fload：加载浮点数
- dload：加载双精度浮点数

存储指令：
- astore：存储对象引用
- istore：存储整数
- lstore：存储长整数
- fstore：存储浮点数
- dstore：存储双精度浮点数

方法调用指令：
- invokevirtual：调用实例方法
- invokespecial：调用特殊方法
- invokestatic：调用静态方法
- invokeinterface：调用接口方法
```

### JIT编译

#### 编译过程
```
1. 解释执行
   - JVM解释执行字节码
   - 速度较慢

2. 热点检测
   - 检测频繁执行的代码
   - 标记为热点代码

3. JIT编译
   - 将热点代码编译为机器码
   - 速度快

4. 执行机器码
   - 直接执行机器码
   - 性能最高
```

#### 编译阈值
```
参数：
-XX:CompileThreshold=<count>

含义：
- 方法被调用的次数超过阈值
- 就会被JIT编译

默认值：
- Client模式：1500
- Server模式：10000
```

#### 编译优化
```
1. 方法内联
   - 将方法调用替换为方法体
   - 减少方法调用开销

2. 逃逸分析
   - 分析对象的作用域
   - 如果对象不逃逸，可以在栈上分配

3. 死代码消除
   - 删除不可达的代码
   - 减少代码大小

4. 循环展开
   - 展开循环体
   - 减少循环开销
```

### 学习检查清单

- [ ] 理解常见的字节码指令
- [ ] 理解JIT编译的过程
- [ ] 理解编译阈值的影响
- [ ] 理解编译优化的方法
- [ ] 能够分析字节码

---

## 7.3 并发优化

### 锁优化

#### 1. 偏向锁
```
概念：
- 假设大多数情况下，锁不会被竞争
- 第一次获取锁时，记录获取锁的线程
- 后续该线程获取锁时，无需同步

优势：
- 减少同步开销
- 提高性能

参数：
-XX:+UseBiasedLocking
```

#### 2. 轻量级锁
```
概念：
- 当偏向锁失效时，升级为轻量级锁
- 使用CAS操作实现同步
- 避免重量级锁的开销

优势：
- 比重量级锁快
- 适合低竞争场景
```

#### 3. 重量级锁
```
概念：
- 当轻量级锁失效时，升级为重量级锁
- 使用操作系统的互斥量实现
- 性能最低

缺点：
- 性能最低
- 可能导致线程阻塞
```

### 并发数据结构

#### 1. ConcurrentHashMap
```
特点：
- 线程安全的HashMap
- 使用分段锁实现
- 性能比Hashtable高

使用：
Map<String, String> map = new ConcurrentHashMap<>();
```

#### 2. CopyOnWriteArrayList
```
特点：
- 线程安全的ArrayList
- 写操作时复制数组
- 适合读多写少的场景

使用：
List<String> list = new CopyOnWriteArrayList<>();
```

#### 3. BlockingQueue
```
特点：
- 线程安全的队列
- 支持阻塞操作
- 适合生产者-消费者模式

使用：
BlockingQueue<String> queue = new LinkedBlockingQueue<>();
```

### 学习检查清单

- [ ] 理解偏向锁、轻量级锁、重量级锁
- [ ] 理解锁升级的过程
- [ ] 理解ConcurrentHashMap的实现
- [ ] 理解CopyOnWriteArrayList的实现
- [ ] 理解BlockingQueue的使用
- [ ] 能够优化并发代码

---

## 学习总结

### 核心要点
1. 类加载是JVM的重要功能
2. JIT编译提高代码执行速度
3. 锁优化提高并发性能
4. 并发数据结构提高并发效率

### 下一步学习
- 学习综合项目
- 学习最佳实践
- 学习性能测试

### 推荐练习
1. 实现自定义ClassLoader
2. 分析字节码
3. 优化并发代码
4. 使用并发数据结构
5. 进行性能测试

