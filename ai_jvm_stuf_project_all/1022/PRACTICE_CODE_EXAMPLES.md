# JVM 实践代码示例集合

## 📚 代码示例概览

本文档包含10+个完整的实践代码示例，涵盖：
- 字节码分析
- 内存分析
- GC演示
- 性能测试
- 工具使用

---

## 示例1：字节码分析 - 简单方法

### 代码
```java
public class BytecodeExample {
    public static void main(String[] args) {
        int a = 1;
        int b = 2;
        int c = a + b;
        System.out.println(c);
    }
}
```

### 查看字节码
```bash
javac BytecodeExample.java
javap -c -v BytecodeExample.class
```

### 字节码解析
```
public static void main(java.lang.String[]);
  Code:
     0: iconst_1          // 将常数1压入操作数栈
     1: istore_1          // 弹出栈顶，存储到局部变量1（a）
     2: iconst_2          // 将常数2压入操作数栈
     3: istore_2          // 弹出栈顶，存储到局部变量2（b）
     4: iload_1           // 加载局部变量1（a）到操作数栈
     5: iload_2           // 加载局部变量2（b）到操作数栈
     6: iadd              // 弹出两个操作数，相加，结果压入栈
     7: istore_3          // 弹出栈顶，存储到局部变量3（c）
     8: getstatic         // 获取System.out
    11: iload_3           // 加载局部变量3（c）
    12: invokevirtual     // 调用println方法
    15: return            // 返回
```

---

## 示例2：对象内存布局分析

### 代码
```java
import org.openjdk.jol.info.ClassLayout;
import org.openjdk.jol.vm.VM;

public class ObjectLayoutExample {
    public static void main(String[] args) {
        // 打印VM信息
        System.out.println(VM.current().details());
        
        // 分析Object对象
        System.out.println(ClassLayout.parseInstance(new Object()).toPrintable());
        
        // 分析自定义对象
        System.out.println(ClassLayout.parseInstance(new Person("Tom", 25)).toPrintable());
    }
    
    static class Person {
        String name;
        int age;
        
        Person(String name, int age) {
            this.name = name;
            this.age = age;
        }
    }
}
```

### 输出示例
```
# Running 64-bit HotSpot VM.
# Using compressed object pointers (CoOps). 0% robust.
# Objects are 8 bytes aligned.

java.lang.Object object internals:
 OFFSET  SIZE   TYPE DESCRIPTION
      0     4        (object header)
      4     4        (object header)
      8     4        (object header)
     12     4        (alignment/padding)
Instance size: 16 bytes
```

### Maven依赖
```xml
<dependency>
    <groupId>org.openjdk.jol</groupId>
    <artifactId>jol-core</artifactId>
    <version>0.16</version>
</dependency>
```

---

## 示例3：GC演示 - 内存溢出

### 代码
```java
import java.util.ArrayList;
import java.util.List;

public class GCDemo {
    static class BigObject {
        byte[] data = new byte[1024 * 1024]; // 1MB
    }
    
    public static void main(String[] args) throws InterruptedException {
        List<BigObject> list = new ArrayList<>();
        
        for (int i = 0; i < 100; i++) {
            list.add(new BigObject());
            System.out.println("Created object " + i);
            Thread.sleep(100);
        }
    }
}
```

### 运行参数
```bash
java -Xms20m -Xmx20m \
     -XX:+PrintGCDetails \
     -XX:+PrintGCDateStamps \
     -Xloggc:gc.log \
     GCDemo
```

### 观察内容
- Minor GC频率
- Full GC触发时机
- 堆内存变化
- GC暂停时间

---

## 示例4：内存泄漏演示

### 代码
```java
import java.util.HashMap;
import java.util.Map;

public class MemoryLeakDemo {
    static class Key {
        Integer id;
        
        Key(Integer id) {
            this.id = id;
        }
        
        @Override
        public int hashCode() {
            return id.hashCode();
        }
        
        // 注意：没有重写equals方法！
    }
    
    public static void main(String[] args) {
        Map<Key, String> map = new HashMap<>();
        
        for (int i = 0; i < 1000000; i++) {
            Key key = new Key(i % 100);
            map.put(key, "value" + i);
        }
        
        System.out.println("Map size: " + map.size());
        // 预期：100，实际：1000000（内存泄漏）
    }
}
```

### 问题分析
- Key类没有重写equals方法
- 不同的Key对象即使id相同也不相等
- HashMap中存储了大量重复的Key
- 导致内存泄漏

### 解决方案
```java
@Override
public boolean equals(Object o) {
    if (this == o) return true;
    if (o == null || getClass() != o.getClass()) return false;
    Key key = (Key) o;
    return id.equals(key.id);
}
```

---

## 示例5：DirectByteBuffer使用

### 代码
```java
import java.nio.ByteBuffer;

public class DirectByteBufferExample {
    public static void main(String[] args) {
        // 堆内缓冲区
        ByteBuffer heapBuffer = ByteBuffer.allocate(1024);
        System.out.println("Heap buffer: " + heapBuffer.isDirect());
        
        // 堆外缓冲区
        ByteBuffer directBuffer = ByteBuffer.allocateDirect(1024);
        System.out.println("Direct buffer: " + directBuffer.isDirect());
        
        // 写入数据
        directBuffer.put("Hello DirectByteBuffer".getBytes());
        directBuffer.flip();
        
        // 读取数据
        byte[] data = new byte[22];
        directBuffer.get(data);
        System.out.println(new String(data));
        
        // 释放资源
        if (directBuffer instanceof sun.nio.ch.DirectBuffer) {
            ((sun.nio.ch.DirectBuffer) directBuffer).cleaner().clean();
        }
    }
}
```

### 运行参数
```bash
java -XX:+PrintNMTDetail \
     -XX:NativeMemoryTracking=detail \
     DirectByteBufferExample
```

### 查看堆外内存
```bash
jcmd <pid> VM.native_memory summary
```

---

## 示例6：JMH基准测试

### 代码
```java
import org.openjdk.jmh.annotations.*;
import org.openjdk.jmh.runner.Runner;
import org.openjdk.jmh.runner.RunnerException;
import org.openjdk.jmh.runner.options.Options;
import org.openjdk.jmh.runner.options.OptionsBuilder;
import java.util.concurrent.TimeUnit;

@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@State(Scope.Thread)
@Fork(1)
@Warmup(iterations = 3)
@Measurement(iterations = 5)
public class StringConcatBenchmark {
    private static final int ITERATIONS = 100;
    
    @Benchmark
    public String testStringConcat() {
        String result = "";
        for (int i = 0; i < ITERATIONS; i++) {
            result += i;
        }
        return result;
    }
    
    @Benchmark
    public String testStringBuilder() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < ITERATIONS; i++) {
            sb.append(i);
        }
        return sb.toString();
    }
    
    public static void main(String[] args) throws RunnerException {
        Options opt = new OptionsBuilder()
            .include(StringConcatBenchmark.class.getSimpleName())
            .build();
        new Runner(opt).run();
    }
}
```

### Maven依赖
```xml
<dependency>
    <groupId>org.openjdk.jmh</groupId>
    <artifactId>jmh-core</artifactId>
    <version>1.35</version>
</dependency>
<dependency>
    <groupId>org.openjdk.jmh</groupId>
    <artifactId>jmh-generator-annprocess</artifactId>
    <version>1.35</version>
</dependency>
```

---

## 示例7：引用类型演示

### 代码
```java
import java.lang.ref.*;

public class ReferenceTypeDemo {
    static class BigObject {
        byte[] data = new byte[1024 * 1024]; // 1MB
    }
    
    public static void main(String[] args) throws InterruptedException {
        // 强引用
        BigObject strongRef = new BigObject();
        System.out.println("Strong ref: " + (strongRef != null ? "存在" : "已回收"));
        
        // 软引用
        SoftReference<BigObject> softRef = new SoftReference<>(new BigObject());
        System.out.println("Soft ref: " + (softRef.get() != null ? "存在" : "已回收"));
        
        // 弱引用
        WeakReference<BigObject> weakRef = new WeakReference<>(new BigObject());
        System.out.println("Weak ref: " + (weakRef.get() != null ? "存在" : "已回收"));
        
        // 虚引用
        ReferenceQueue<BigObject> queue = new ReferenceQueue<>();
        PhantomReference<BigObject> phantomRef = new PhantomReference<>(new BigObject(), queue);
        System.out.println("Phantom ref: " + (phantomRef.get() != null ? "存在" : "已回收"));
        
        // 触发GC
        System.gc();
        Thread.sleep(100);
        
        System.out.println("\n--- 触发GC后 ---");
        System.out.println("Strong ref: " + (strongRef != null ? "存在" : "已回收"));
        System.out.println("Soft ref: " + (softRef.get() != null ? "存在" : "已回收"));
        System.out.println("Weak ref: " + (weakRef.get() != null ? "存在" : "已回收"));
        System.out.println("Phantom ref: " + (phantomRef.get() != null ? "存在" : "已回收"));
    }
}
```

---

## 示例8：对象池实现

### 代码
```java
import java.util.concurrent.ConcurrentLinkedQueue;

public class ObjectPool<T> {
    private ConcurrentLinkedQueue<T> pool;
    private ObjectFactory<T> factory;
    private int maxSize;
    
    public interface ObjectFactory<T> {
        T create();
        void reset(T obj);
    }
    
    public ObjectPool(ObjectFactory<T> factory, int maxSize) {
        this.factory = factory;
        this.maxSize = maxSize;
        this.pool = new ConcurrentLinkedQueue<>();
        
        // 预创建对象
        for (int i = 0; i < maxSize; i++) {
            pool.offer(factory.create());
        }
    }
    
    public T borrow() {
        T obj = pool.poll();
        if (obj == null) {
            obj = factory.create();
        }
        return obj;
    }
    
    public void release(T obj) {
        if (pool.size() < maxSize) {
            factory.reset(obj);
            pool.offer(obj);
        }
    }
    
    public static void main(String[] args) {
        ObjectPool<StringBuilder> pool = new ObjectPool<>(
            new ObjectFactory<StringBuilder>() {
                @Override
                public StringBuilder create() {
                    return new StringBuilder();
                }
                
                @Override
                public void reset(StringBuilder obj) {
                    obj.setLength(0);
                }
            },
            10
        );
        
        // 使用对象池
        StringBuilder sb = pool.borrow();
        sb.append("Hello");
        System.out.println(sb.toString());
        pool.release(sb);
    }
}
```

---

## 示例9：类加载演示

### 代码
```java
public class ClassLoadingDemo {
    public static void main(String[] args) throws ClassNotFoundException {
        // 方式1：使用new关键字
        System.out.println("=== 方式1：new关键字 ===");
        MyClass obj1 = new MyClass();
        
        // 方式2：使用Class.forName
        System.out.println("\n=== 方式2：Class.forName ===");
        Class<?> clazz = Class.forName("MyClass");
        
        // 方式3：使用ClassLoader
        System.out.println("\n=== 方式3：ClassLoader ===");
        ClassLoader loader = ClassLoadingDemo.class.getClassLoader();
        Class<?> clazz2 = loader.loadClass("MyClass");
        
        // 查看类加载器
        System.out.println("\n=== 类加载器信息 ===");
        System.out.println("Bootstrap ClassLoader: " + String.class.getClassLoader());
        System.out.println("Extension ClassLoader: " + MyClass.class.getClassLoader());
        System.out.println("Application ClassLoader: " + ClassLoadingDemo.class.getClassLoader());
    }
}

class MyClass {
    static {
        System.out.println("MyClass 静态初始化块执行");
    }
    
    public MyClass() {
        System.out.println("MyClass 构造函数执行");
    }
}
```

---

## 示例10：线程本地分配缓冲区（TLAB）

### 代码
```java
public class TLABDemo {
    public static void main(String[] args) {
        // 启用TLAB统计
        // -XX:+PrintTLAB -XX:+PrintTLABExit
        
        for (int i = 0; i < 1000000; i++) {
            byte[] data = new byte[1024]; // 1KB
        }
        
        System.out.println("TLAB演示完成");
    }
}
```

### 运行参数
```bash
java -XX:+PrintTLAB \
     -XX:+PrintTLABExit \
     -XX:TLABSize=102400 \
     TLABDemo
```

---

## 总结

这些代码示例涵盖了JVM学习的核心内容：
- 字节码执行
- 内存布局
- GC过程
- 性能测试
- 引用类型
- 对象池
- 类加载
- 内存分配

建议逐个运行这些示例，理解JVM的工作原理。

